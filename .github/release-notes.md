## Alex's Mobs for Minecraft 26.4 (NeoForge)

The first stable release of the 26.4 port. Adds 80+ creatures, with all
entities, items, blocks, sounds, loot, recipes, advancements, and config
from the 1.20.1 release carried over, plus the attribute audit and
summon-all GameTest gates that keep every mob's attribute supplier complete.

### Download

Grab **both** jars from the assets below — they are always released together:

- `alexsmobs-<version>.jar` — the mod itself
- `citadel-26.4-2.7.1.jar` — **required** library mod (Alex's Mobs will not
  load without it; NeoForge will report the missing dependency)

### Installation

1. Install **Minecraft 26.4** and **NeoForge 26.4.0.4-beta**
   ([neoforged.net](https://neoforged.net/)) — run the NeoForge installer
   and select your Minecraft installation.
2. Download **both** jars listed above.
3. Put both jars into the `mods` folder of your NeoForge instance, e.g.:
   - Windows: `%APPDATA%\.minecraft\mods`
   - macOS: `~/Library/Application Support/minecraft/mods`
   - Linux: `~/.minecraft/mods`
   - Modpacks/launchers: the instance's `mods` folder
4. Launch the NeoForge profile. Alex's Mobs and Citadel should appear in
   the Mods list, and you can create a new world or load an existing one.

Do not rename the jars. Do not install this build on Minecraft 1.20.1 or
1.21.1 — use the `1.20` / `neoforge-1.21.1` branches for those versions.

### Compatibility

- Minecraft **26.4**, NeoForge **26.4.0.4-beta**, Java **25** (bundled with
  the launcher for this version; a separate JDK is only needed to build
  from source)
- Requires **Citadel 2.7.1** (26.4 build) — included in this release

### Known issues

- Cosmetic: some spawn eggs show the missing-texture (purple/black
  checkerboard) texture in creative inventory search. Spawning and ticking
  are unaffected; a fix is tracked for a follow-up release.
- Villager/wandering-trader offers and dispenser/composter behaviours are
  not ported yet. See the README's "Known limitations" for details.

### Credits

Huge shoutout to **Alex Mod Guy (Alexthe666)**, creator of the original
[Alex's Mobs](https://github.com/AlexModGuy/AlexsMobs) and
[Citadel](https://github.com/AlexModGuy/Citadel) — this 26.4 port stands
on his work. Additional thanks to Carro1001 and Paint_Ninja.

License: LGPL (see the mod metadata in the jar).
