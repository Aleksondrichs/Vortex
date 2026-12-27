# Vortex Client • Windows x64

## First start

1. Download **Vortex-Windows** from a passing [GitHub Actions build](https://github.com/Aleksondrichs/Vortex/actions/workflows/build.yml) while signed into GitHub. Extract the ZIP and open **VortexClient-Setup.exe**. The preview is unsigned.
2. Open **Vortex Client** from your desktop or Start menu. Choose **Play online**. Keep the network connected for this first run. Vortex downloads and checks the portable Prism Launcher engine, then starts your isolated Vortex instance. No separate Minecraft Launcher, Java installation or Fabric installer is required.
3. Complete Prism's initial setup and sign in with the Microsoft account that owns Minecraft Java. Only enter credentials on Microsoft's own sign-in page. If the setup wizard returns to the launcher, select Play online again. Prism obtains Java, Minecraft 1.21.11 and Fabric Loader 0.18.6. Vortex and Fabric API 0.141.3 are included in setup.
4. After the first successful online game start, close Minecraft. For local singleplayer, choose **Play offline**. You can save the name in Options or confirm one when Prism prompts. Keep using the same name for consistent local player data. Offline play uses Prism's account checks and existing cached game files. Authenticated servers require online play.

## Updating

Close Minecraft, Prism and Vortex. Run the new setup over the existing installation. No sign-in or network is required to apply the downloaded update. An expired Microsoft session, deleted data or a new game version may still require an online launch. Account management is available through **Accounts**.

## Performance and server rules

**Base** runs Vortex with Fabric API and no managed extras. **Balanced** installs Sodium, Lithium, FerriteCore, ImmediatelyFast, EntityCulling and Dynamic FPS. **Performance** adds More Culling, FastQuit, ThreadTweak and Cloth Config. Choose a preset and press Play. Online launches allow optional downloads up to 4.5 seconds before continuing with available verified files. Late downloads are cached for next time while Vortex remains open. Offline launches use installed and cached mods without contacting Modrinth. Missing extras are skipped automatically, including any that need a missing Cloth Config. Neither mode changes your selected preset. The launcher preserves damaged Vortex-managed JARs with a .disabled suffix. This fallback does not replace the first online game installation or account verification. Avoid installing duplicate copies manually. Close the game before switching presets.

The separate **Vanilla** instance launches Minecraft 1.21.11 without Fabric, Vortex or the optional mods. Select it with the Instance button on Play. It keeps its worlds, settings and server list separate. Use it when the server does not allow mods. Always follow server requirements, including any required client.

## Mods and style

Open Mods in the launcher with Minecraft closed. Search Modrinth or select Mod Menu, review the dependency list and confirm the install. Restart Minecraft. Under Mods → Last runtime, check the date and IDs. Installed shows files on disk. Use the Performance page for managed extras. For CurseForge, enter your own authorized API key in the masked field in the Mods window. It stays in memory during the session. Do not put keys in chat, files or Git.

Right Shift → Style changes colors and opacity for the active profile. Right Shift → PvP cycles the durability display. See KNOWN_ISSUES.md before using this preview.

## Storage

The launcher lives under `%LOCALAPPDATA%\VortexClient`. Its dedicated Prism root is `data`. Game files are in `data\instances\Vortex\minecraft`. Open **Open game folder** for direct access. This launcher ignores official launcher profiles. If moving from the old mod-only build, close Minecraft and copy your own saves and config/vortex into this new instance. Do not copy old launcher credentials or duplicate mods.

## Controls
- Open a world and press Right Shift. Rebind the menu under Controls → Miscellaneous.
- **Slots** saves five independent Vortex configurations. Type a name to rename a slot and click the number to activate it. Escape saves. Minecraft's own video settings and keybinds stay global.
- **Hands** adjusts whichever hand you select. Per item creates or removes a separate override for the held item. Sizes and translations affect the hand and item together. Angles are in degrees. Use +/− or type a value. The left label resets to the minimum allowed nonnegative value.
- **Colors** accepts six-digit RGB values, e.g. A264FF. The glint is global within a slot and triggers a resource reload. The custom reticle replaces the vanilla first-person crosshair and its attack indicator.
- **HUD** moves the counters as one group. Click or drag and press Escape.
- **PvP** shows your equipment durability as a percent or remaining/max, damage taken, warnings, held items, movement keys, sprint state, session time and ping. Turn on Armor HUD if you previously disabled it. Set warning thresholds with the number controls. For a center dot and outline, also enable Reticle in Colors.

## Custom textures

Open **Options → Item PNGs → Browse items**. Choose an item. Open its folder and drop in square PNGs with distinct filenames, 16–1024 pixels in powers of two, up to 8 MiB each. Select **Browse PNGs** and click a filename next to its thumbnail. Use Restore default to remove the override. Standard flat textures work best.
- **Vortex Friends** on the title screen stores names and addresses locally. Use host:port. Click an entry to edit, Save to store, Join to connect. A changed nickname creates another entry. In singleplayer use Slots → Host LAN world to open Minecraft's LAN dialog. Anyone with network access may join a vanilla LAN game. Use a trusted network. No automatic port forwarding or relay.

## Data and removal
Back up config/vortex before experiments. Profiles live in profiles.json and profiles.bak. Imported PNGs remain under textures even after resetting a mapping. The generated resource pack is resourcepacks/Vortex-Local-Overrides.zip. Disable it in resource pack settings if removing the mod. Uninstall through Windows Settings. The game, cached engine and account state are preserved. Sign out in Accounts & settings before uninstalling on a shared machine.

## Build
Use JDK 21 and Gradle 9.2.1 for bootstrap, or extract the generated wrapper from the matching Fabric artifact into the project. Run build.bat or sh build.sh. Gradle downloads dependencies on the first run. Run gradlew.bat runClient or sh gradlew runClient for development. On Windows, install Inno Setup 6 and run ./package-installer.ps1 from PowerShell 7 after building. Outputs are build/libs/VortexClient-1.21.11.jar and dist/VortexClient-Setup.exe.
