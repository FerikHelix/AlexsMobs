## Multi-agent orchestration

- Orchestrator responsibilities: read the complete OpenSpec change; analyze
  task dependencies and shared-file conflicts; build the execution plan/waves;
  classify each task (sequential, parallel implementation, parallel research,
  parallel review, parallel testing); dispatch subagents with clearly scoped
  responsibilities; track progress and results; verify acceptance criteria;
  run integration checks at milestones; update `tasks.md` only after successful
  verification; report failures and request intervention when necessary.
- Classification: sequential is the default. Dependencies must be verified
  complete before dependents start. Parallel implementation only when
  `files:` ownership is isolated and there are no dependency conflicts.
  Hub files (registries, lang files, build files) and `tasks.md`
  (orchestrator-only) run sequentially. Unknown/uncertain ownership =>
  sequential.
- Plan first: `python scripts/orchestration_audit.py <change-name>` computes
  waves and fails on cycles/unknown dependencies/same-wave shared files.
  Unannotated legacy changes plan as the existing sequential order; the
  orchestrator may serialize further, never parallelize beyond the audit.
- Patch-return lifecycle: subagents return patches/reports only — no shared-tree
  edits, merge, integration, or `tasks.md` touches. Before a wave, snapshot
  `git status --porcelain` (the tree may carry large pre-existing unrelated
  changes — never revert or attribute them). Apply patches one by one; reject
  hunks outside declared `files:`; re-run integration checks; tick only after
  verification passes, confirming with `openspec instructions apply`.
- Testing boundary: Gradle/server runs are orchestrator-only and serialized
  (Citadel-first build order, daemon off, shared `run/`). Only read-only python
  audits may truly run in parallel.
- Parallel research/review: independent topics/concerns may run in parallel;
  the orchestrator consolidates and reconciles findings before any architectural
  decision or milestone declaration.
- Failure handling: subagent failure/timeout/out-of-scope patch, verification
  failure, or audit-detected cycle => task stays unchecked, dependents blocked,
  report with options; retry sequentially or escalate. Never silently
  skip/narrow/tick.
- Durable home: this policy lives beside this section in
  `openspec/config.yaml` (`operations.apply.guidance` + `rules.tasks`).
  `.agents/skills/**` are CLI-managed — do not edit them for this policy.
