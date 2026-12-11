# Proposal

## Why

OpenSpec apply in this repo is a strictly sequential, single-agent loop
(`.agents/skills/openspec-apply-change/SKILL.md` steps 6-7): one agent works
task-by-task, edits, and ticks each checkbox immediately. There is no notion
of task dependencies beyond file order in `tasks.md`, no file-ownership or
shared-file conflict detection, no subagent dispatch for independent research,
review, or testing, and no integration step distinct from the edits themselves.
That is safe but wasteful: independent research topics, disjoint-file
implementation tasks, independent review concerns, and independent test suites
are serialized behind whichever single agent is driving, while genuinely
dependent or same-file tasks get no extra protection beyond "do them in order."

## What Changes

- Add a hybrid multi-agent orchestration policy for the OpenSpec apply
  workflow: the orchestrator (the driving agent) reads the whole change,
  analyzes dependencies and shared-file conflicts, builds an execution plan
  of waves, and classifies each task as sequential or parallel-eligible.
  Sequential execution remains the default and the degenerate case.
- Implementation parallelism is allowed only for tasks with isolated file
  ownership and no dependency conflict. Tasks that modify shared files MUST
  run sequentially. Parallel agents use patch-return: subagents return diffs
  or reports only and never edit the shared tree, merge, or tick tasks; the
  orchestrator applies patches one-by-one, verifies, resolves conflicts, and
  only then updates `tasks.md`.
- Research, code review, and testing MAY run in parallel across independent
  topics/concerns/suites, with findings consolidated by the orchestrator
  before any architectural decision, integration, or reliance on results.
  Tests sharing environment state (Gradle build order, `run/` server dirs,
  RCON ports) stay serialized.
- Introduce explicit task metadata in `tasks.md` for new changes —
  dependencies and owned files per task — with inference as a fallback:
  anything unannotated, ambiguous, or uncertain defaults to sequential.
  Legacy changes (e.g. `port-to-fabric-26-4`) need no annotation retroactively
  and simply remain sequential.
- Add `scripts/orchestration_audit.py`, following the repo's existing
  parity/attribute audit pattern, to parse task annotations, detect dependency
  cycles and same-wave file conflicts (including hub files and `tasks.md`
  itself), and print the execution waves for a change. It is advisory tooling
  for the orchestrator, not a change to the OpenSpec CLI or schema.
- Record the policy in the durable, project-owned locations: an
  `operations.apply` guidance block (and task-annotation rules) in
  `openspec/config.yaml`, injected into every apply run as
  `operationGuidance`, plus an orchestrator section in `AGENTS.md`.
  CLI-managed files under `.agents/skills/` are not edited (an
  `openspec update` would overwrite them), and the OpenSpec CLI/schema is
  unchanged.

Non-goals: no worktree-per-agent machinery, no new agent types, no automated
merging, no retroactive annotation of in-flight changes, no change to game
code or behaviour for any existing capability. Maximizing agent count is
explicitly not a goal; correctness and consistency outrank speed.

## Capabilities

### New Capabilities

- `multi-agent-orchestration`: the durable behaviour contract for how an
  OpenSpec change is executed by multiple agents — orchestration planning,
  sequential-by-default implementation, isolated-file parallel eligibility,
  patch-return integration owned by the orchestrator, parallel research/
  review/testing with consolidation, and verification-gated task completion,
  including failure handling.

### Modified Capabilities

None. Existing capabilities (`citadel-integration`, `content-parity`,
`entity-attributes`, `platform/neoforge-26-4`) describe game behaviour and are
unaffected; this change governs the development workflow that produces them.

## Impact

- `openspec/config.yaml`: `operations.apply.guidance` block carrying the
  orchestration policy into every apply run; `rules.tasks` entries requiring
  dependency/file annotations on new tasks.
- `AGENTS.md`: new orchestrator section summarizing responsibilities,
  classification rules, patch-return integration, and failure handling for
  future sessions that do not load the config guidance first.
- `scripts/orchestration_audit.py`: new stdlib-only audit in the style of
  `scripts/parity_audit.py` / `scripts/attribute_audit.py`. Parses `tasks.md`
  annotations, fails on cycles and same-wave shared-file conflicts, prints
  execution waves. No Gradle wiring unless the design finds it safe (the
  dirty-tree fabric port argues for advisory invocation, not a `check`
  dependency).
- Future `tasks.md` files (via propose-time rules): one-line metadata per
  task, e.g. `depends: 2.1`, `files: src/.../EntityFoo.java`. Existing
  checkboxes, numbering, and `openspec instructions apply` parsing are
  untouched — annotations are suffix metadata on the task line.
- Explicitly untouched: `.agents/skills/**` (CLI-managed), the OpenSpec
  CLI/schema, all game source and data, and both in-flight changes.

This change is non-breaking: with no annotations present, the orchestrator
plan degenerates to today's sequential loop.
