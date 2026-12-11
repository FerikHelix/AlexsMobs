# multi-agent-orchestration Specification

## Purpose

Defines how an OpenSpec change is executed when more than one agent is
involved: the orchestrator plans execution waves from task dependencies and
file ownership, defaults to sequential implementation, permits parallelism
only where it is provably safe, and owns integration and verification.

## Requirements

### Requirement: Orchestration plan before execution

Before editing code or dispatching any subagent for a change, the orchestrator
SHALL read the complete change (proposal, specs, design, tasks) and produce an
execution plan classifying each task by strategy: sequential, parallel
implementation, parallel research, parallel review, or parallel testing.

#### Scenario: Ordinary apply start

- **WHEN** apply begins for a change with annotated tasks
- **THEN** the orchestrator states the waves and classifications before the first edit or dispatch

#### Scenario: Unannotated legacy change

- **WHEN** apply begins for a change whose tasks carry no dependency or file annotations
- **THEN** the plan is the existing sequential task order and apply proceeds without requiring annotations

### Requirement: Sequential default and dependency precedence

Implementation SHALL default to sequential execution. A task MUST NOT start
until every task it depends on is verified complete, and any task whose
dependencies or file ownership are unknown or uncertain SHALL be treated as
sequential.

#### Scenario: Dependent task waits for prerequisite

- **WHEN** task B declares a dependency on task A and A is not yet verified complete
- **THEN** B does not start, even if agents are idle

#### Scenario: Uncertain ownership stays sequential

- **WHEN** a task's owned files cannot be determined from its annotation or text
- **THEN** the task is classified sequential rather than guessed parallel-eligible

### Requirement: Shared-file conflicts serialize tasks

Tasks that modify the same file MUST NOT execute in parallel. This includes
hub files edited by many tasks (registries, language files, build files) and
`tasks.md` itself, which only the orchestrator edits.

#### Scenario: Two tasks name the same file

- **WHEN** two implementation tasks both list the same owned file
- **THEN** the plan places them in different waves or sequences them, never in one parallel wave

#### Scenario: Subagent scope creep

- **WHEN** a returned patch touches a file outside the task's declared ownership
- **THEN** the orchestrator rejects that hunk, keeps the task unchecked, and requests a corrected patch or does the work itself sequentially

### Requirement: Parallel implementation is patch-return only

Parallel implementation SHALL be used only when file ownership is isolated and
no dependency conflicts exist. Subagents in a parallel wave return patches or
reports only; they MUST NOT edit the shared tree, merge, integrate, or update
`tasks.md`. The orchestrator applies patches sequentially and owns integration.

#### Scenario: Disjoint tasks run as a patch-return wave

- **WHEN** two implementation tasks have disjoint owned files and no dependency between them
- **THEN** both may be dispatched concurrently and the orchestrator applies and verifies each returned patch one at a time

#### Scenario: Subagent never merges

- **WHEN** a subagent finishes its scoped work
- **THEN** its result is a patch or report for the orchestrator, with no direct tree edits and no merge performed by the subagent

### Requirement: Parallel research consolidates before decisions

Independent research topics MAY be assigned to parallel agents. The
orchestrator SHALL consolidate and reconcile their findings before any
architectural decision relies on them.

#### Scenario: Independent research topics

- **WHEN** a change needs findings on two unrelated questions
- **THEN** both research agents run concurrently and no design decision is taken until both results are consolidated

#### Scenario: Conflicting findings

- **WHEN** parallel research agents report contradictory findings
- **THEN** the orchestrator resolves the conflict from evidence or escalates it before proceeding, rather than relying on either result unchecked

### Requirement: Parallel review consolidates through the orchestrator

Independent review concerns (correctness, architecture, security,
maintainability) MAY be reviewed by parallel agents. The orchestrator SHALL
consolidate findings, deduplicate them, and decide which are acted on; review
agents MUST NOT integrate fixes on their own.

#### Scenario: Multi-concern review wave

- **WHEN** a completed wave is ready for review
- **THEN** reviewers may examine different concerns concurrently and the orchestrator presents one consolidated, triaged finding list

### Requirement: Parallel testing respects shared environment

Independent test suites MAY run in parallel. Tests sharing environment state
— Gradle build order and caches, `run/` server directories, RCON ports, the
sibling Citadel jar — SHALL be serialized, and results consolidated before the
orchestrator proceeds.

#### Scenario: Independent audits in parallel

- **WHEN** two read-only audit scripts check different properties
- **THEN** they may run concurrently and both results are collected before the milestone is declared passed

#### Scenario: Shared server state serializes

- **WHEN** two tests would both drive a dedicated server from the same `run/` directory
- **THEN** they run sequentially despite being logically independent

### Requirement: Verification-gated task completion

The orchestrator SHALL update `tasks.md` only after a task's acceptance is
verified (its specified verification passes on the integrated result). A task
whose verification fails or is incomplete MUST remain unchecked and its
dependents MUST remain blocked.

#### Scenario: Verified task is ticked

- **WHEN** a patch is integrated and the task's verification passes
- **THEN** the orchestrator ticks exactly that task's checkbox and unblocks its dependents

#### Scenario: Failed verification blocks dependents

- **WHEN** integration or verification of a task fails
- **THEN** the task stays unchecked, dependents do not start, and the failure is reported before any retry

### Requirement: Failure handling and intervention

When a subagent fails, times out, or returns out-of-scope work, the
orchestrator SHALL report the failure, keep the affected task unchecked, and
either retry it sequentially or request user intervention. Failures MUST NOT
be silently skipped, narrowed, or ticked. Cyclic dependencies MUST be reported
and the plan refused until the cycle is resolved.

#### Scenario: Subagent failure mid-wave

- **WHEN** one agent in a parallel wave fails or times out
- **THEN** completed sibling results are held unintegrated-or-integrated per their own verification, the failed task stays unchecked, and its dependents stay blocked

#### Scenario: Cyclic dependencies

- **WHEN** task annotations form a dependency cycle
- **THEN** no execution plan is produced and the cycle is reported for correction in the change artifacts

### Requirement: Orchestration audit reports waves and conflicts

New tasks SHOULD declare dependencies and owned files in `tasks.md`. The
orchestration audit SHALL parse those annotations, report execution waves,
fail on dependency cycles and same-wave shared-file conflicts, and treat
unannotated tasks as sequential without failing legacy changes.

#### Scenario: Clean annotated change

- **WHEN** the audit runs on a change with valid annotations and no conflicts
- **THEN** it prints the waves, exits zero, and no two tasks in a wave share a file

#### Scenario: Conflict detected

- **WHEN** the audit finds a cycle or two same-wave tasks sharing a file
- **THEN** it exits non-zero naming the tasks and files involved

#### Scenario: Legacy unannotated change

- **WHEN** the audit runs on a change with no annotations
- **THEN** it reports a single sequential order and exits zero

### Requirement: Existing OpenSpec workflow is preserved

Orchestration SHALL operate inside the existing OpenSpec workflow: CLI
blocked/ready/all-done states, missing-artifact handling, and checkbox
semantics are unchanged, and an unannotated plan degenerates to the previous
sequential apply loop. The policy lives in project-owned configuration and
docs, not in CLI-managed skill files.

#### Scenario: Blocked change stays blocked

- **WHEN** `openspec instructions apply` reports a change blocked by missing artifacts
- **THEN** orchestration does not start implementation or dispatch agents

#### Scenario: Skill regeneration does not lose the policy

- **WHEN** `openspec update` regenerates the CLI-managed skills under `.agents/skills/`
- **THEN** the orchestration policy remains in force via `openspec/config.yaml` guidance and `AGENTS.md`
