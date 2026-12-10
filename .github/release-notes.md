## Alex's Mobs for Minecraft 26.4 — 1.22.10

Update release for the 26.4 port. Content from the 1.20.1 release is
carried over: entities, items, blocks, sounds, loot, recipes,
advancements, and config.

### What's fixed in 1.22.10

- Villager (Fisherman) and wandering trader offers are ported,
  including the `wanderingTraderOffers` master switch and the
  per-mob spawn-weight gates (cockroach, blobfish, crocodile).
- Dispensers fire the custom projectiles (ancient dart, shark tooth
  arrow, cockroach ootheca, emu egg, enderiophage rocket); fish
  buckets dispense back to a plain bucket.
- Composter accepts banana, banana peel, acacia blossom, and
  gongylidia.
- Mungus biome transformation (type 2) persists across restarts, and
  reverting with a poisonous potato is synced to clients.
- Lava Vision makes lava translucent at the configured opacity
  (`lavaVisionOpacity`) only while the effect is active.
- Spawn eggs render with their correct base/spot colours in
  creative inventory.
- Eight advancement icons use their custom fancy-item displays.
- Animal Dictionary book: fixed a crash when opening it, invisible
  page text, and lag on the index page.
- Fixed a client crash when an orca dries out, and an
  explosion crash in Mungus with no mushroom state.

### Files

Download both assets below. They belong together.

- `alexsmobs-1.22.10.jar`
- `citadel-26.4-2.7.2.jar`: required library mod. NeoForge will not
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
- Citadel 2.7.2 for 26.4, included in this release.

### Known limitations

Some visual approximations remain: armor glint, Farseer and Tiger
transparency, the rainbow nameplate layer, the Underminer crack
overlay, and baby scale handling. Patreon/Tetris rendering, post
effects, server day-time tick-rate scaling, and Tabula book rendering
were removed in the 26.4 port (Tabula is no loss for this mod: every
animal dictionary page carries an empty `tabula_renders` list and
illustrates through `entity_renders` instead). The full list is in
the README Known limitations section:
https://github.com/FerikHelix/AlexsMobs#known-limitations

### Credits

Original Alex's Mobs and Citadel by Alex Mod Guy (Alexthe666):
[AlexModGuy/AlexsMobs](https://github.com/AlexModGuy/AlexsMobs) and
[AlexModGuy/Citadel](https://github.com/AlexModGuy/Citadel).
Also Carro1001 and Paint_Ninja.

License: LGPL. See the mod metadata in the jar.
