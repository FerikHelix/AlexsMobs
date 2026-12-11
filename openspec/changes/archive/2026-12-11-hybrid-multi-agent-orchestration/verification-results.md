# Verification results — hybrid-multi-agent-orchestration

Recorded during apply (tasks 1.1-2.3). Commands run from repo root, JDK/python
environment as-is; no Gradle build involved (this change touches no `src/`).

## Audit fixtures (task 1.3)

`python scripts/orchestration_audit.py scripts/fixtures/orchestration_audit/<case>/tasks.md`

| Case | Expected | Actual |
|---|---|---|
| `clean-disjoint` | exit 0; Wave 1: 1.1+1.2 parallel, Wave 2: 1.3 | exit 0; exactly those waves |
| `cycle` | exit 1 naming cycle | exit 1: `dependency cycle: 1.1 -> 1.2 -> 1.1` |
| `shared-file` | exit 1 naming tasks+file | exit 1: `tasks 1.1 and 1.2 share file src/main/java/com/example/Shared.java in the same wave` |
| `unknown-dep` | exit 1 naming unknown id | exit 1: `task 1.1 depends on unknown task 9.9` |
| `unannotated` | exit 0; remaining tasks sequential singletons (done task excluded) | exit 0; Waves 1-3 = 1.1, 1.2, 1.4; Sequential-only lists all three |

Additional temp-dir samples during 1.1/1.2 development (not checked in):
clean chain exit 0; glob overlap (`assets/*.json` vs `assets/x.json`) exit 1
naming `assets/x.json`.

## This change, annotated (task 2.3)

`python scripts/orchestration_audit.py hybrid-multi-agent-orchestration`
(run with 1.1, 1.2, 1.3, 2.1, 2.2 ticked) — exit 0:

```
Tasks: 7 total, 5 done, 2 remaining
Wave 1: 2.3 (test)
Wave 2: 3.1 (test)
```

2.3 and 3.1 both own `verification-results.md` and are separated into
different waves by the `depends:` edge — the shared-file rule working as
specified. (At plan time, before any ticks, the same audit grouped the
disjoint Wave-1 trio 1.1/2.1/2.2, which is how this apply actually ran:
2.1/2.2 as patch-return subagent waves, 1.1 by the orchestrator.)

## Legacy unannotated change (tasks 1.3/2.3)

`python scripts/orchestration_audit.py port-to-fabric-26-4` — exit 0:

```
Tasks: 43 total, 4 done, 39 remaining
Sequential-only: 2.1 ... 12.4   (all 39 remaining tasks)
Wave 1: 2.1 (impl)
...
Wave 39: 12.4 (impl)
```

39 sequential singleton waves in file order: the degenerate sequential case,
no annotation retrofit required.

## Dry-run classification: fix-known-limitations (task 2.3)

A temp annotated copy of its `tasks.md` was generated (annotations inferred
from task text; checkboxes reset to `[ ]` in the copy only) and audited —
exit 0. The original change directory was not edited
(`git status --porcelain -- openspec/changes/fix-known-limitations` empty):

```
Wave 1: 1.1 (impl), 2.1 (impl), 3.1 (impl), 4.1 (impl), 5.1 (impl), 6.1 (impl)
Wave 2: 1.2 (impl), 2.2 (impl), 3.2 (impl)
Wave 3: 1.3 (impl), 7.1 (impl)
Wave 4: 8.1 (impl)
Wave 5: 8.2 (impl)
Wave 6: 8.3 (impl)
Wave 7: 8.4 (impl)
```

Classification matches the spec scenarios: the Citadel foundation chain
(1.1→1.2→1.3) gates its consumers (7.1, then the 8.x integration tail), while
the disjoint AM feature tasks (trades data, dispenser spike, Mungus, lava
vision, spawn eggs) parallelize in Wave 1 instead of the original strict
sequence — with same-file serialization preserved (3.2 after 3.1).

## Durable guidance channel (tasks 2.1/2.2)

- `openspec instructions apply --change hybrid-multi-agent-orchestration --json`
  (rerun after 2.1): `operationGuidance` present as a 10-entry list containing
  the orchestration policy (`orchestration_audit` and sequential-default
  entries verified by substring check); no `context` field. This run's own
  ticks were confirmed the same way (progress 1/7 → 4/7 → 5/7 …).
- `openspec validate hybrid-multi-agent-orchestration` — "is valid".
- `git diff --numstat -- AGENTS.md openspec/config.yaml` at that point:
  `39 0 AGENTS.md` (orchestrator section only; no game-behaviour docs altered),
  config.yaml +23/-17 (commented examples replaced by the real `rules.tasks`
  and `operations.apply.guidance` blocks).
- Patch-return compliance: both Wave-1 subagent patches were applied by the
  orchestrator (`git apply` for AGENTS.md; direct edits for config.yaml after
  the reconstructed patch file proved corrupt on hunk counts — same reviewed
  content, verified by diff). Scoped `git status` before/after showed the
  subagents made no tree edits.

## Final gates (task 3.1)

Scoped `git status --porcelain -- scripts openspec/config.yaml AGENTS.md
openspec/changes/hybrid-multi-agent-orchestration .agents/skills`:

```
 M AGENTS.md
 M openspec/config.yaml
?? openspec/changes/hybrid-multi-agent-orchestration/
?? scripts/fixtures/
?? scripts/orchestration_audit.py
```

Nothing under `.agents/skills/`; every `src/` entry in the full status is
pre-existing fabric-port baseline (present before this apply began).
Attribution arithmetic: 293 dirty entries at apply start + 2 tracked
modified by this change (AGENTS.md, config.yaml) + 2 new untracked entries
(`scripts/orchestration_audit.py`, `scripts/fixtures/`) = 297 at end —
fully accounted, nothing else touched.

This change's files: `openspec/config.yaml`, `AGENTS.md`,
`scripts/orchestration_audit.py`,
`scripts/fixtures/orchestration_audit/{clean-disjoint,cycle,shared-file,unknown-dep,unannotated}/tasks.md`,
and `openspec/changes/hybrid-multi-agent-orchestration/`
(.openspec.yaml, proposal.md, design.md, tasks.md, verification-results.md,
specs/multi-agent-orchestration/spec.md).

- `openspec validate hybrid-multi-agent-orchestration` — "is valid"
  (also passed `--strict` during planning).
- `openspec status --change hybrid-multi-agent-orchestration` — 4/4
  artifacts complete, all planning artifacts complete.
- No Gradle build run or required: no `src/` changes (design D7).
