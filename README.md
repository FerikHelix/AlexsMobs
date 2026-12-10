# AlexsMobs

Minecraft mod that adds 80+ new creatures to the game.

**Compatible with Minecraft 26.4 · NeoForge 26.4.0.0-beta · Java 25** (this branch
tracks the first 26.4 beta until a non-beta build lands — see below).

## Building from a clean checkout

Alex's Mobs depends on the Citadel library mod at compile time and at runtime
(>= 2.7.1). The 26.4 port is built from a sibling Citadel checkout — there is no
published 26.4 Citadel jar yet, so build Citadel first, then this mod.

Prerequisites: JDK 25 and network access (the first build downloads
Minecraft/NeoForge artifacts).

```powershell
# 1. Check out Citadel next to this repo (branch neoforge-26.4)
git clone https://github.com/Alex-the-666/Citadel.git
cd Citadel
git checkout neoforge-26.4

# 2. Build Citadel (produces ../Citadel/build/libs/citadel-26.4-2.7.1.jar
#    relative to the AlexsMobs checkout; the build wires this exact path)
.\gradlew.bat build

# 3. Back in the AlexsMobs checkout, build
cd ..\AlexsMobs
.\gradlew.bat build
```

On Unix use `./gradlew` in both checkouts. If you move the Citadel checkout,
update the `implementation files('../Citadel/build/libs/citadel-26.4-2.7.1.jar')`
line in `build.gradle` to match.

Pinned versions (see `gradle.properties` / `port-status.md` in the OpenSpec
change for the full matrix):

| Component    | Version                                  |
|--------------|------------------------------------------|
| Minecraft    | 26.4                                     |
| NeoForge     | 26.4.0.0-beta                            |
| Citadel      | 2.7.1 (sibling `neoforge-26.4` checkout) |
| Java         | 25                                       |
| Gradle       | 9.9.3 (wrapper)                          |
| ModDevGradle | 2.0.150                                  |

Beta-pin policy: the NeoForge pin stays on `26.4.0.0-beta` until the first
non-beta 26.4 build is published and verified. On bump, rebuild Citadel against
the new NeoForge, update `neo_version` in `gradle.properties`, then re-run
`gradlew build`, the server/client smoke tests, and
`python scripts/parity_audit.py`.

Run the dev client/server with `gradlew.bat runClient` / `runServer`. The built
mod jar is `build/libs/alexsmobs-<version>.jar`; drop it together with the
Citadel jar into a NeoForge 26.4 `mods/` folder.
