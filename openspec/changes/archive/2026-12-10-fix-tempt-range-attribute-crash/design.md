# Design

## Context

See proposal.md for motivation. Facts from recon that shape the approach (vanilla refs are `build/moddev/artifacts/minecraft-patched-26.4.0.4-beta-sources.jar`):

- `Attributes.TEMPT_RANGE` (default 10.0) is supplied by `Animal.createAnimalAttributes()`, not by `Monster.createMonsterAttributes()` (which adds only `ATTACK_DAMAGE` over `Mob.createMobAttributes()` = Living attributes + `FOLLOW_RANGE`).
- Vanilla readers that throw `Can't find attribute …` on a missing supplier entry: `TemptGoal.canUse()` and `TemptingSensor` (`TEMPT_RANGE`), `FlyingMoveControl.tick()` (`FLYING_SPEED`), `Mob.doHurtTarget()` (`ATTACK_DAMAGE`). All go through `AttributeSupplier.getAttributeInstance()`, which throws exactly the reported message.
- Repo state: all ~120 `Entity*.java` files use the Monster base. 38 use vanilla `TemptGoal`, 1 uses `FlyingAITempt` (inherits vanilla `canUse()`), 5 use `TameableAITempt` (overrides `canUse()` with a hardcoded range — safe), 1 uses `AnimalAITemptDistance` (extends `Goal` directly — safe). 72 entities sit in the Animal/TamableAnimal/WaterAnimal hierarchy; zero register `TEMPT_RANGE`. Only `EntityFly` uses vanilla `FlyingMoveControl`, and it already registers `FLYING_SPEED`. Every `MeleeAttackGoal` user already adds `ATTACK_DAMAGE` explicitly. 96 LivingEntity types have suppliers in `AMEntityRegistry`; the 20 without are projectiles/effects. Citadel has no tempt-goal entities.
- Build state: no lint/CI/tests exist (`build.gradle` plugins: java-library/eclipse/idea/maven-publish/moddev only; `javac` gets `-Xmaxerrs` only). The `client`/`server` runs already set `neoforge.enabledGameTestNamespaces=alexsmobs`, but no GameTest classes exist. `scripts/parity_audit.py` is the established pattern for a stdlib Python audit with documented exceptions.

## Goals / Non-Goals

**Goals:**

- Eliminate the crash for all current tempt-goal mobs and make the whole Animal/TamableAnimal hierarchy tempt-safe by construction.
- Preserve every species' existing explicit attribute values (notably `ATTACK_DAMAGE`) verbatim through the base-class correction.
- Add two fail-fast checks (source audit + runtime GameTest) that encode the supplier-completeness contract in both directions — missing `TEMPT_RANGE` *and* missing `ATTACK_DAMAGE`/`FLYING_SPEED`.
- Keep verification cheap to run locally: seconds for the audit, one Gradle command for GameTests.

**Non-Goals:**

- General Java static analysis (Error Prone, SpotBugs, PMD, Checkstyle) and code formatting (Spotless): deferred to a follow-up change in warn-only/baseline mode. They cannot detect this contract anyway.
- Gameplay tuning: tempt range stays at the vanilla Animal default (10.0) except where a mob already tunes behaviour via a custom goal. No stat rebalancing.
- Any Citadel changes, registry/data format changes, or save migration.
- Fixing unrelated attribute-adjacent code (e.g. player `BLOCK_INTERACTION_RANGE` reads in `ServerEvents` — vanilla player suppliers cover it).

## Decisions

### D1: Supplier basis follows the vanilla hierarchy

- `extends Animal` / `TamableAnimal` → `Animal.createAnimalAttributes()` as the base call in `bakeAttributes()`; all existing chained `.add(...)` calls preserved character-for-character (this retains every explicit `ATTACK_DAMAGE`, `FLYING_SPEED`, etc.).
- `extends WaterAnimal` (vanilla `WaterAnimal extends PathfinderMob` has no attribute factory): keep the Monster base and append an explicit `TEMPT_RANGE, 10.0` **only** where a vanilla tempt path exists (catfish today). Rationale: there is no correct vanilla base to switch to, and non-tempt fish must not silently lose the Monster-supplied `ATTACK_DAMAGE` default some code may read.
- True monsters (`Monster`, `PathfinderMob`, `Mob`, `LivingEntity` hierarchies, including repo-internal chains like CentipedeTail → CentipedeBody → Mob): unchanged.
- Mechanical safety rule: each edited file changes the base-call expression only (plus the catfish append). No value edits — this makes `git diff` review trivial and preserves tuned stats by construction.

Alternatives considered: (a) Monster base + explicit `TEMPT_RANGE` everywhere — rejected per user decision for the correct hierarchy; it would also leave Animal mobs with a semantically wrong base. (b) Centralised injection in `AMEntityRegistry.initializeAttributes` (wrap every supplier and add missing attributes) — rejected: hides each mob's real contract, makes the audit meaningless, and diverges from how vanilla mods declare attributes.

### D2: `scripts/attribute_audit.py` mirrors `parity_audit.py`

Stdlib-only Python, same conventions (argparse, exit 1 on failure, `EXCEPTIONS` dict with reasons for intentional non-coverage). Rules, all source-level:

1. **Registration**: every entity type whose class hierarchy (resolved transitively through repo classes + known vanilla LivingEntity branches) reaches `LivingEntity` without passing through `PartEntity` must have an `event.put(...)` in `AMEntityRegistry`.
2. **Tempt**: an entity must supply `TEMPT_RANGE` (via Animal/TamableAnimal base or explicit `.add`) if it *extends* Animal/TamableAnimal, **or** its file constructs `TemptGoal`/`FlyingAITempt` (subclasses inheriting vanilla `canUse()`), **or** any repo AI class it instantiates extends `TemptGoal` without overriding `canUse()` (the audit encodes the known-safe overrides `TameableAITempt`; `FlyingAITempt` is treated as vanilla).
3. **Attack**: an entity must explicitly `.add(Attributes.ATTACK_DAMAGE, …)` if its file or any AI class it instantiates reads `ATTACK_DAMAGE` (`getAttributeValue`/`getAttribute`), calls `doHurtTarget`, or constructs `MeleeAttackGoal`. (Post-fix the Monster default no longer masks omissions for Animal-base mobs, so explicitness is required.)
4. **Flying**: an entity constructing vanilla `FlyingMoveControl` must explicitly add `FLYING_SPEED`. (Custom `FlightMoveController` does not read the attribute and is exempt.)

Wiring: a Gradle `Exec` task `attributeAudit` (Python executable from `PYTHON` env/property, default `python`, matching how `parity_audit.py` is invoked today) depended on by `check`, so `gradlew build` fails on incompleteness — the user chose fail-immediately. The script also remains directly runnable like `parity_audit.py`.

### D3: One summon-all GameTest, attribute-first assertions

A single server-side GameTest (main source set, no client-only imports) that:

1. Iterates every `EntityType` in `AMEntityRegistry` whose class is a non-part `LivingEntity` (projectiles/effects/parts excluded by construction, matching rule D2.1's exemption),
2. For each, asserts via `hasAttribute` the required set computed from the same contract as the audit (base attributes for all; `TEMPT_RANGE` for animal-hierarchy/tempt mobs; `ATTACK_DAMAGE` for melee readers; `FLYING_SPEED` for FlyingMoveControl users),
3. Spawns each mob in the test structure, ticks briefly so real goal selectors evaluate (this is what throws today — `TemptGoal.canUse()` reads the attribute before any player test), and collects per-type failures instead of aborting at the first,
4. Succeeds only if every applicable type passes; failure output names type + missing attribute.

Rationale for one looping test over per-entity test methods: annotation-based GameTest discovery cannot generate methods per entity without codegen; a loop keeps the 26.4 API surface tiny (spawn / wait ticks / succeed-fail) and produces a complete failure list in one run. Attribute assertions are environment-independent (air template, drowning, etc. cannot mask them); ticking is secondary smoke. A test-only deliberate-failure sanity check (temporary broken assertion in a scratch run, not committed) proves the harness can fail.

The exact 26.4 registration API (vanilla `GameTest`/`GameTestHelper` vs NeoForge test-framework annotations, empty-template mechanism, and the ModDevGradle `gameTestServer` run DSL spelling) is verified against the 26.4.0.4-beta sources jar as the first implementation task — docs for neighbouring versions differ enough that guessing would waste cycles. The design assumes only that *some* supported registration + `runGameTestServer` path exists in 26.4 (NeoForge docs for 26.1/latest confirm the run config and namespace property already used by this project's other runs).

### D4: Verification sequence

Citadel must be built first (`..\Citadel\gradlew.bat -p ..\Citadel build`, per AGENTS.md) whenever its jar is stale. Then: `attribute_audit.py` (fast fail) → `gradlew build` → `gradlew runGameTestServer` → `python scripts/parity_audit.py` (must still PASS; no registry/data changes expected) → `runServer` smoke: fresh world creation (the original crash), summon sample tempt/flying/melee mobs (e.g. bison, bluejay, catfish, baldeagle, fly), tick, confirm clean log; also load the pre-existing `run/world` once to confirm migrated suppliers apply on loaded entities. `AGENTS.md` verify section updated with the new commands.

## Risks / Trade-offs

- **[Animal-base entities silently relied on Monster's default `ATTACK_DAMAGE` (2.0) via a reader the audit misses]** → Audit rule D2.3 scans the entity file *and* the `entity/ai` package for readers; D1's mechanical base-swap keeps all explicit adds; GameTest asserts `ATTACK_DAMAGE` presence for flagged types. Residual risk accepted and detectable by the smoke melee check.
- **[Repo-internal inheritance chains misclassified by the audit]** → Hierarchy resolution is transitive through repo classes (e.g. CentipedeTail, MurmurHead); the audit lists each entity's resolved branch in its report for eyeballing during implementation.
- **[26.4 GameTest API differs from documented neighbouring versions]** → First task verifies against the shipped sources jar before writing test code; design depends only on minimal spawn/tick/succeed surface. If code-registered empty templates are unavailable, fall back to the smallest datapack structure the framework supports in 26.4.
- **[Summon-all flakiness: water/boss/special-condition mobs misbehave in an empty template]** → Primary assertions are `hasAttribute` (deterministic); tick window is short; any type that demonstrably cannot spawn in the template gets a documented exclusion with reason (same pattern as parity-audit `EXCEPTIONS`), never a silent skip.
- **[Python availability for the Gradle Exec audit on other machines]** → `PYTHON` override (env/property); script remains manually runnable like `parity_audit.py`. GameTest path needs no Python.
- **[Existing worlds behave differently with new supplier defaults]** → Adding `TEMPT_RANGE` only widens goal targeting to the vanilla default; loaded entities rebuild attributes from the supplier. Verified explicitly in D4 instead of assumed.

## Migration Plan

No data migration. Ship as a normal mod build: updated jar only. Rollback = revert the entity base-call edits + delete audit/GameTest additions; saves remain readable either way (suppliers are code-side). If GameTest registration proves unavailable in 26.4.0.4-beta, fall back to audit + `runServer` summon-all smoke driven over RCON (already used in this project's port testing) and record the deviation in tasks.

## Open Questions

- Exact 26.4 GameTest registration API + ModDevGradle `gameTestServer` run DSL spelling, and whether the run needs the `neoforge.enabledGameTestNamespaces` system property like the client/server runs — **RESOLVED (task 1.1, by sources-jar inspection):** vanilla `@GameTest` annotation and NeoForge testframework-as-main-source-set are gone in 26.4. Registration is `RegisterGameTestsEvent` (mod bus, fired from patched `RegistryDataLoader` when `GameTestHooks.isGametestEnabled()`): `event.registerEnvironment(Identifier)` (zero varargs = empty `AllOf`, mirroring `minecraft:default`) + `event.registerTest(Identifier, GameTestInstance)`. Implementation uses a direct `GameTestInstance` subclass (avoiding the `TEST_FUNCTION` registry bootstrap-order gamble of `FunctionGameTestInstance` + `TestFunctionLoader`) with `TestData(env, minecraft:empty, maxTicks, setupTicks, required)` and an honest `MapCodec` built from `TestData.CODEC`; helper surface is `spawn(EntityType, BlockPos)`, `succeed()`, `fail(...)`, `runAfterDelay`/`onEachTick`, `absolutePos`. ModDevGradle 2.0.150 has no `gameTestServer()` convenience method — the run is declared as `runs { gameTestServer { type.set("gameTestServer") } }` (type key from NeoForge's moddev-config `runs`, main `net.neoforged.fml.startup.GameTestServer`), generating `runGameTestServer`. The legacy `neoforge.enabledGameTestNamespaces` property is not read by 26.4's `GameTestHooks` and is not needed.
