# Vortex Client • Windows x64

## First start

1. Download **Vortex-Windows** from a passing [GitHub Actions build](https://github.com/Aleksondrichs/Vortex/actions/workflows/build.yml) while signed into GitHub. Extract the ZIP and open **VortexClient-Setup.exe**. The preview is unsigned.
2. Open **Vortex Client** from your desktop or Start menu. Choose **Play online**. Keep the network connected for this first run. Vortex downloads and checks the portable Prism Launcher engine, then starts your isolated Vortex instance. No separate Minecraft Launcher, Java installation or Fabric installer is required.
3. Complete Prism's initial setup and sign in with the Microsoft account that owns Minecraft Java. Only enter credentials on Microsoft's own sign-in page. If the setup wizard returns to the launcher, select Play online again. Prism obtains Java, Minecraft 1.21.11 and Fabric Loader 0.18.6. Vortex and Fabric API 0.141.3 are included in setup.
4. After the first successful online game start, close Minecraft. For local singleplayer, enter your Minecraft name and choose **Play offline**. Keep using the same name for consistent local player data. Offline play uses Prism's account checks and existing cached game files. Authenticated servers require online play.

## Updating

Close Minecraft, Prism and Vortex. Run the new setup over the existing installation. No sign-in or network is required to apply the downloaded update. An expired Microsoft session, deleted data or a new game version may still require an online launch. Account management is available through **Accounts & settings**.

## Storage

The launcher lives under `%LOCALAPPDATA%\VortexClient`. Its dedicated Prism root is `data`. Game files are in `data\instances\Vortex\minecraft`. Open **Game files** for direct access. This launcher ignores official launcher profiles. If moving from the old mod-only build, close Minecraft and copy your own saves and config/vortex into this new instance. Do not copy old launcher credentials or duplicate mods.

## Controls
- Open a world and press Right Shift. Rebind the menu under Controls → Miscellaneous.
- **Slots** saves five independent Vortex configurations. Type a name to rename a slot and click the number to activate it. Escape saves. Minecraft's own video settings and keybinds stay global.
- **Hands** adjusts whichever hand you select. Per item creates or removes a separate override for the held item. Sizes and translations affect the hand and item together. Angles are in degrees. Use +/− or type a value. The left label resets to the minimum allowed nonnegative value.
- **Colors** accepts six-digit RGB values, e.g. A264FF. The glint is global within a slot and triggers a resource reload. The custom reticle replaces the vanilla first-person crosshair and its attack indicator.
- **HUD** moves the counters as one group. Click or drag and press Escape.
- **Textures** accepts a vanilla item ID such as diamond_sword. Drag one square power-of-two PNG (16–1024 pixels, up to 8 MiB) onto the game window. Wait for the reload. Standard flat textures work best. Items with multiple sprites, block models or custom renderers may require other texture paths. This does not edit the source PNG.
- **Vortex Friends** on the title screen stores names and addresses locally. Use host:port. Click an entry to edit, Save to store, Join to connect. A changed nickname creates another entry. In singleplayer use Slots → Host LAN world to open Minecraft's LAN dialog. Anyone with network access may join a vanilla LAN game. Use a trusted network. No automatic port forwarding or relay.

## Data and removal
Back up config/vortex before experiments. Profiles live in profiles.json and profiles.bak. Imported PNGs remain under textures even after resetting a mapping. The generated resource pack is resourcepacks/Vortex-Local-Overrides.zip. Disable it in resource pack settings if removing the mod. Uninstall through Windows Settings. The game, cached engine and account state are preserved. Sign out in Accounts & settings before uninstalling on a shared machine.

## Build
Use JDK 21 and Gradle 9.2.1 for bootstrap, or extract the generated wrapper from the matching Fabric artifact into the project. Run build.bat or sh build.sh. Gradle downloads dependencies on the first run. Run gradlew.bat runClient or sh gradlew runClient for development. On Windows, install Inno Setup 6 and run ./package-installer.ps1 from PowerShell 7 after building. Outputs are build/libs/VortexClient-1.21.11.jar and dist/VortexClient-Setup.exe.
