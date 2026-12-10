# Tasks

## 1. Preflight: pin the 26.4 contract and reproduce the crash

- [x] 1.1 Inspect `build/moddev/artifacts/minecraft-patched-26.4.0.4-beta-sources.jar` for the GameTest framework surface actually present in 26.4 (registration annotations/classes, helper spawn/tick/succeed-fail methods, empty-template mechanism) and confirm the ModDevGradle `gameTestServer` run DSL spelling; verify by listing the relevant class names/signatures from the jar and recording the exact API to use in this change
- [x] 1.2 Reproduce the crash on the unfixed tree (fresh `runServer` world or summon a vanilla-`TemptGoal` mob such as `alexsmobs:bison` and tick); verify the log contains `Can't find attribute minecraft:tempt_range` before any fix is applied

## 2. Attribute supplier fix

- [x] 2.1 Switch `bakeAttributes()` in every `Animal`/`TamableAnimal` entity from `Monster.createMonsterAttributes()` to `Animal.createAnimalAttributes()`, preserving all chained `.add(...)` calls (including every explicit `ATTACK_DAMAGE`/`FLYING_SPEED`) character-for-character; verify `git diff` shows base-call-only changes in those files and `gradlew build` passes (JDK 25 via `JAVA_HOME`; rebuild Citadel sibling jar first if stale)
- [x] 2.2 Append explicit `.add(Attributes.TEMPT_RANGE, 10.0)` to `EntityCatfish` (WaterAnimal tempt user, no vanilla Animal factory to switch to), leaving its Monster base and other adds unchanged; verify the diff touches only that append and the attribute is present in `bakeAttributes()`
- [x] 2.3 Prove no `ATTACK_DAMAGE` regression from the base switch: confirm every entity whose file or instantiated AI classes read `ATTACK_DAMAGE`, call `doHurtTarget`, or construct `MeleeAttackGoal` still explicitly adds `ATTACK_DAMAGE`; verify with a grep/python scan over `entity/` + `entity/ai/` reporting zero flagged entities

## 3. Attribute audit script and build wiring

- [x] 3.1 Create `scripts/attribute_audit.py` (stdlib only, `parity_audit.py` conventions, documented `EXCEPTIONS`) implementing design rules D2.1–D2.4 (supplier registration, tempt, attack, flying); verify it exits 0 on the fixed tree and exits non-zero naming mob type + missing attribute when one entity (e.g. BlueJay/FlyingAITempt) is temporarily reverted in a scratch copy, then passes again after restore
- [x] 3.2 Add Gradle `attributeAudit` Exec task (Python via `PYTHON` env/property, default `python`) and make `check` depend on it so `gradlew build` fails on incompleteness; verify the task runs as part of `check`, fails with a deliberately broken supplier, and passes once restored
- [x] 3.3 Document `python scripts/attribute_audit.py` in the `AGENTS.md` verify section; verify the command exactly as documented runs and exits 0

## 4. GameTest summon-all suite

- [x] 4.1 Add the `gameTestServer` run configuration (DSL/API from task 1.1) and a server-side summon-all GameTest per design D3: `hasAttribute` assertions for the audit-required set per mob type, brief real ticks to exercise goal selectors, collected per-type failures naming type + attribute, documented exclusions only for part/projectile/effect types and demonstrably unspawnable types; verify `gradlew runGameTestServer` passes against the fixed tree
- [x] 4.2 Negative proof: temporarily break one supplier (scratch edit, not committed) and re-run `runGameTestServer`; verify it fails naming that mob type and the missing attribute, then restore and verify it passes again
- [x] 4.3 Document `gradlew runGameTestServer` in the `AGENTS.md` verify section alongside the audit command; verify the documented command runs as written

## 5. Integration verification

- [x] 5.1 Run the full sequence in order (Citadel build first if its jar is stale): `attribute_audit.py` → `gradlew build` → `runGameTestServer` → `python scripts/parity_audit.py`; verify every step passes, parity audit still PASS with no new unexplained exceptions
- [x] 5.2 Runtime smoke on the original failure scenario: `runServer` fresh-world creation ticks clean, summon sample tempt/flying/melee mobs (at minimum bison, bluejay, catfish, baldeagle, fly) and tick them with no `Can't find attribute` in the log, then load the pre-existing `run/world` once to confirm migrated suppliers apply to loaded entities; verify a clean server log across all three checks

## Workflow follow-up

- Archive the change after the project's review requirements are satisfied.
- Consider a follow-up change for warn-only Error Prone + SpotBugs adoption (Java-25-compatible versions, baseline/suppressions); explicitly not part of this change.
