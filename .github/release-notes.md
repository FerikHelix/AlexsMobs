## Alex's Mobs for Minecraft 26.4

Stable release of the 26.4 port. Content from the 1.20.1 release is
carried over: entities, items, blocks, sounds, loot, recipes,
advancements, and config.

### Files

Download both assets below. They belong together.

- `alexsmobs-<version>.jar`
- `citadel-26.4-2.7.1.jar`: required library mod. NeoForge will not
  load Alex's Mobs without it.

### Install

1. Install Minecraft 26.4 and NeoForge 26.4.0.4-beta from
   [neoforged.net](https://neoforged.net/). Run the installer and
   select your Minecraft installation.
2. Download both jars listed above.
3. Copy both jars into the `mods` folder of your NeoForge instance:
   - Windows: `%APPDATA%\.minecraft\mods`
   - macOS: `~/Library/Application Support/minecraft/mods`
   - Linux: `~/.minecraft/mods`
   - Modpacks and other launchers: the instance `mods` folder
4. Start the NeoForge profile. Both mods should appear in the Mods
   list. Then create a new world or load an existing one.

Keep the jar file names unchanged. Do not use this build with
Minecraft 1.20.1 or 1.21.1. Use the `1.20` branch for 1.20.1 and the
`neoforge-1.21.1` branch for 1.21.1.

### Compatibility

- Minecraft 26.4, NeoForge 26.4.0.4-beta, Java 25. The launcher
  provides the right Java for this version.
- Citadel 2.7.1 for 26.4, included in this release.

### Known issues

- Some spawn eggs show the missing texture checkerboard (purple and
  black) in creative inventory search. This is cosmetic only. The mob
  still spawns and ticks normally. A fix is planned for a later release.
- Villager and wandering trader offers are not ported yet. Dispenser
  and composter behaviours also still need data components. The full
  list is in the README Known limitations section:
  https://github.com/FerikHelix/AlexsMobs#known-limitations

### Credits

Original Alex's Mobs and Citadel by Alex Mod Guy (Alexthe666):
[AlexModGuy/AlexsMobs](https://github.com/AlexModGuy/AlexsMobs) and
[AlexModGuy/Citadel](https://github.com/AlexModGuy/Citadel).
Also Carro1001 and Paint_Ninja.

License: LGPL. See the mod metadata in the jar.
