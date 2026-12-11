# Design

## Context

See proposal.md for motivation. Verified current-state facts this design
builds on:

- Apply today is a single-agent sequential loop
  (`.agents/skills/openspec-apply-change/SKILL.md` steps 6-7): edit, tick the
  checkbox at the CLI-returned `sourcePath`/`line`, rerun
  `openspec instructions apply`, continue. Pausing on ambiguity/blockers is
  already specified (lines 122-127); orchestration must extend, not replace,
  that behaviour.
- `tasks.md` is plain checkboxes. The CLI parses id/description/done per line
  (`instructions apply` output); the displayed numbers (`1.1`, `2.3`) are
  prose, and file order is the only implicit dependency signal. This repo's
  tasks already embed verification clauses ("verify X succeeds") at the end
  of each task line.
- The durable injection channel is `openspec/config.yaml`:
  `operations.apply.guidance` surfaces in every apply run as
  `operationGuidance`, which the apply skill instructs the agent to follow
  where applicable and compatible (skill lines 74-84) — but explicitly as
  advisory prompt-level guidance, not an enforceable check (lines 201-204).
  `.agents/skills/**` are CLI-managed (`openspec update` regenerates them;
  skill headers carry the upstream author/version), so policy written there
  would be lost on update.
- Subagents in this harness (`explore`/`general`) run in the background in
  the same working tree and return results asynchronously; there is no
  worktree-per-agent and no patch queue. Concurrent direct edits therefore
  race on the tree, Gradle caches, and `tasks.md`.
- The tree is currently dirty with the in-flight `port-to-fabric-26-4`
  (~200 modified files), and verification runs share state: Citadel must
  build first (`../Citadel` sibling jar), Gradle daemon is off with a 3 GB
  cap, and `runServer`/`runGameTestServer`/RCON all share the `run/`
  directory and ports.

## Goals / Non-Goals

**Goals:** A sequential-by-default orchestration policy with safe, bounded
parallelism for independent research, review, disjoint-file implementation,
and independent tests; deterministic detection of dependency cycles and
shared-file conflicts before dispatch; orchestrator-owned integration with
verification-gated `tasks.md` updates; all recorded in project-owned files
that survive `openspec update`.

**Non-Goals:** Editing CLI-managed skills or the OpenSpec CLI/schema;
worktree-per-agent isolation; automated merging; retroactive annotation of
in-flight changes; wiring the audit into Gradle `check`; parallelizing for
agent-count's sake.

## Decisions

### D1: Policy lives in config guidance + AGENTS.md, not in skills

- `openspec/config.yaml` gains an `operations.apply.guidance` block (the
  policy, kept tight because it is injected into every apply run) and
  `rules.tasks` entries (annotation requirements for propose-time).
- `AGENTS.md` gains a short orchestrator section so a session that has not
  loaded config guidance still finds the policy, and so humans reviewing the
  repo see it next to the other workflow facts.
- `.agents/skills/**` and the CLI are untouched.

Alternatives considered: editing `openspec-apply-change` locally (most direct
control over the loop, but overwritten by `openspec update` and not
project-owned); guidance only in `AGENTS.md` (easily missed —
nothing injects it into apply runs, whereas `operationGuidance` is).

Honest limit: config guidance is advisory by the apply skill's own contract.
Enforcement therefore comes from D3's audit script (deterministic checks the
orchestrator runs and reports) plus orchestrator discipline (D4), not from
the CLI. The design does not pretend otherwise.

### D2: Task annotations are suffix metadata on the task line

New tasks annotate the existing checkbox line, after the description and its
verify clause, in a parseable suffix:

```
- [ ] 2.1 Add spawn egg entries ...; verify ... succeeds (depends: 1.1; files: src/main/java/.../AMItemRegistry.java, assets/alexsmobs/items/spawn_egg_*.json; kind: impl)
```

- `depends:` — comma-separated display numbers (`1.1`, `2.3`). Omitted on a
  fully annotated change means "no dependencies".
- `files:` — comma-separated repo-relative paths the task may touch; globs
  allowed. `files: none` marks read-only tasks (research/review/analysis
  reports). Omitted means ownership unknown.
- `kind:` — optional, one of `impl` (default), `research`, `review`, `test`.
  It lets the audit wave read-only and test tasks without prose sniffing.

Why a suffix on the same line: `openspec instructions apply` parses
checkbox lines by number/description/done from the CLI; a separate indented
metadata line per task would risk being missed by that parser and by humans
scanning the file, while suffix text is inert to it (descriptions in this
repo already carry long verify clauses). Separate-line annotations were
rejected for that parser risk; a YAML/JSON sidecar per change was rejected
as a second source of truth that drifts from `tasks.md`.

Fallback rule (from the approved decision): a task with no `depends:` or no
`files:` is *unannotated* and sequential-only. Mixed changes are fine —
annotated tasks parallelize around unannotated barriers.

### D3: `scripts/orchestration_audit.py` computes waves and rejects conflicts

Stdlib-only, in the style of `scripts/parity_audit.py` /
`scripts/attribute_audit.py`, invoked as
`python scripts/orchestration_audit.py <change-name-or-tasks.md-path>`:

1. Parse checkbox lines: display number, done state, `depends:`, `files:`,
   `kind:` via regex on the suffix.
2. Validate: unknown dependency id ⇒ error naming it (typo protection);
   dependency cycle ⇒ error printing the cycle path (Kahn/DFS).
3. Effective dependencies: declared `depends:` if the task is annotated;
   otherwise the previous task in file order — so a fully unannotated legacy
   change degenerates to today's total order and exits zero.
4. Waves: longest-path layering over effective dependencies. Unannotated
   tasks and `files:`-omitted tasks are forced into a wave of one.
5. Conflicts: within any wave, pairwise file-set intersection after path
   normalisation (forward slashes, strip leading `./`) ⇒ error. Glob entries
   conflict when the patterns are equal or a pattern `fnmatch`es the other's
   literal path — conservative in the safe direction. `tasks.md` needs no
   special case for subagent waves (patch-return agents never own it), but
   two tasks both listing it is still caught by the same intersection rule.
6. Output: waves with task ids/kinds, plus a sequential-only list; exit 0
   clean, non-zero on cycle/unknown-dep/same-wave conflict.

The script is advisory orchestrator tooling, run at plan time and re-run
after any plan change; it is deliberately *not* wired into Gradle `check`
(D6). Its wave computation is a floor for safety, not a scheduler that
overrides orchestrator judgement: the orchestrator may always serialize
further, never parallelize beyond what the audit allows.

### D4: Execution lifecycle — plan, dispatch, patch-return, integrate, verify, tick

```
apply start (CLI state ready / not blocked)
  -> orchestrator reads all contextFiles
  -> run orchestration_audit.py; announce waves + classifications
  -> snapshot dirty baseline (git status --porcelain)   [attribution anchor]
  per wave:
    sequential task:  orchestrator implements directly (existing loop)
    parallel wave:    dispatch scoped subagents concurrently
                        impl    -> returns patch text only, NO tree edits
                        research/review -> returns report only
                        test (read-only audits) -> returns results only
    orchestrator consolidates findings / applies impl patches ONE BY ONE
      (reject hunks touching undeclared files; re-dispatch or do sequentially)
    integration checks for the wave's verify clauses (compile/audits/smoke
      as the tasks specify; Gradle/server runs orchestrator-only, serialized)
    tick verified tasks in tasks.md; rerun instructions apply to confirm
  failures: task stays unchecked, dependents blocked, report + options
    (existing apply pause format); retry sequentially or escalate to user
```

Subagent dispatch prompts must state: the exact task id and acceptance text,
the owned-file list as an exclusive boundary, "return a unified diff / report;
do not edit files, do not merge, do not touch tasks.md", and what evidence to
return. Dispatch uses this harness's background subagents; results arrive
asynchronously and are consolidated when they return — the orchestrator does
not poll, and independent sequential work may proceed meanwhile only if it
does not depend on the pending wave.

Patch application discipline: before applying a wave's first patch, record
`git status --porcelain` (the baseline already dirty with unrelated work).
Apply patches sequentially; after each, `git diff --name-only` additions
relative to baseline must be a subset of the task's declared `files:` —
anything else is scope creep: reject that hunk, keep the task unchecked.
A patch that no longer applies cleanly after a sibling patch integrated is
re-driven against the new tree (re-dispatch with updated context or
sequential implementation), never force-applied.

Testing parallelism boundary (repo-specific): read-only python audits
(parity/attribute/orchestration) may run truly concurrently. Anything invoking
Gradle, `runClient`/`runServer`/`runGameTestServer`, or RCON is
orchestrator-run and serialized — daemon-off + 3 GB cap, Citadel-first build
order, and shared `run/` state make concurrent runs unsafe, and two agents
building at once would contend rather than parallelize.

### D5: Failure handling reuses the existing pause contract

The apply skill already pauses with options on ambiguity, design issues,
scope creep beyond spec, and blockers. Orchestration adds subagent-specific
triggers to the same pause: agent failure/timeout with partial or no result,
patch rejected for out-of-scope files twice, verification failure after
integration, or an audit-detected cycle. In all cases: affected task
unchecked, dependents blocked, sibling wave results only integrated if their
own verification passes, and the user gets the existing issue/options report.
Silently narrowing or skipping a task to fit the plan is prohibited (existing
guardrail), now explicitly including "drop this parallel task to sequential
is fine; drop the task is not".

### D6: No Gradle `check` wiring for the orchestration audit

`attributeAudit` belongs in `check` because an incomplete attribute supplier
is a code invariant true of every build. The orchestration audit instead
checks one named change's planning artifacts: wiring it into `check` would
fail unrelated builds for another change's annotations and would need a
"which change" answer the build does not have. It stays an explicit,
orchestrator-invoked step (like `parity_audit.py` documentation runs).

Revisit after several annotated changes exist; the spec's audit requirement
does not mandate a build gate.

### D7: Verification of this change itself

This change adds no game code, so its verification is: (a) the audit script
run against fixture/annotation cases — annotated clean change (waves printed,
exit 0), cyclic change (non-zero, cycle named), same-wave shared file
(non-zero, file named), unknown dependency (non-zero), and the real legacy
`port-to-fabric-26-4/tasks.md` (single sequential order, exit 0, proving the
degenerate case); fixtures live as small sample `tasks.md` files the script's
self-check or the task's verify step generates in a temp dir, not as permanent
repo clutter, unless implementation finds a checked-in fixture clearer.
(b) `openspec validate hybrid-multi-agent-orchestration` passes.
(c) `openspec instructions apply` on this change returns the new guidance in
`operationGuidance` (proves the durable channel works), and a dry-run plan
against `fix-known-limitations` (retrospectively annotated in-memory only, not
edited) classifies its known sequential chain sanely. No Gradle build is
required beyond confirming nothing in `src/` changed.

## Risks / Trade-offs

- [Guidance is advisory; a future agent ignores it] → The audit script makes
  the safe plan one command away and its conflicts are hard errors the
  orchestrator must report; `AGENTS.md` repeats the policy for sessions that
  skip config. Accepted: true enforcement would require CLI/schema changes,
  explicitly out of scope.
- [Annotation becomes stale as implementation discovers real file sets] →
  The audit re-runs whenever the plan changes; scope creep beyond declared
  files is caught at patch-application time against the dirty baseline, and
  the fix is to update the annotation in `tasks.md` (orchestrator-only edit)
  before re-dispatch. Stale annotations degrade to sequential, never to
  unsafe parallel.
- [Two tasks' globs overlap without sharing a literal] → `fnmatch` both ways
  plus equal-pattern check is conservative; residual risk accepted because
  patch-return means the orchestrator applies patches sequentially and
  re-checks the diff names against declarations anyway.
- [Subagent edits the tree despite patch-return instructions] → Baseline
  diff attribution detects unexpected files before the orchestrator ticks
  anything; out-of-scope hunks are rejected and the work re-driven. (The
  harness cannot sandbox a subagent's tools; the prompt contract + diff
  check is the control available.)
- [`depends:` omitted meaning "none" on annotated changes could under-
  serialize a task whose real prerequisite the author forgot] → Authors are
  told in `rules.tasks` to declare deps explicitly; the verify clauses and
  file-conflict check still catch the common cases, and sequential remains
  the fallback whenever the orchestrator is unsure. Residual risk accepted
  and recorded here rather than solved with mandatory annotations on every
  legacy task.
- [Dirty tree (fabric port) pollutes attribution] → Baseline snapshot per
  wave (D4); `${porcelain}` output is evidence, and no agent ever reverts or
  "cleans" files it did not create in this change.
- [Parallel test agents contend on Gradle/`run/`] → D4 boundary: only
  read-only audits parallel; all Gradle/server execution is orchestrator-
  serialized.

Edge cases explicitly handled by the above: unannotated legacy change
(sequential total order, audit exit 0); partially annotated change
(unannotated tasks are single-task barriers); cyclic or mistyped dependencies
(audit refuses the plan); same hub file in two tasks (different waves);
subagent failure/timeout or out-of-scope patch (task unchecked, dependents
blocked, retry sequential or escalate); patch invalidated by a sibling patch
(re-drive against current tree); blocked CLI apply state (orchestration never
starts); pre-existing dirty files (baseline attribution, never touched).

## Migration Plan

No migration: existing changes keep working unannotated (sequential
degenerate case). Adoption is forward-only via `rules.tasks` for new
changes. Rollback is reverting the `openspec/config.yaml`, `AGENTS.md`, and
`scripts/orchestration_audit.py` edits; any `depends:`/`files:` suffixes
already written into future `tasks.md` files are inert prose to the CLI and
can stay or be stripped during the revert. Archive syncs the
`multi-agent-orchestration` spec into `openspec/specs/` as the durable record.
