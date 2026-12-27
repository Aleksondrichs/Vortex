# Vortex • Fabric preview
This preview runs in Minecraft Java Edition 1.21.11. Use a separate test instance. The launcher, account login and Java runtime are supplied by your existing Minecraft installation.

## Install
1. Create a 1.21.11 instance with Java 21 and [Fabric Loader](https://fabricmc.net/use/installer/) 0.18.6. Open its game folder. Close Minecraft.
2. Install [Fabric API 0.141.3 for 1.21.11](https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/0.141.3+1.21.11/fabric-api-0.141.3+1.21.11.jar) in the instance's mods directory.
3. Download a passing [Actions build](https://github.com/Aleksondrichs/Vortex/actions/workflows/build.yml) while signed into GitHub. Extract the artifact before running it.
4. Either run the unsigned Windows mod installer and choose the game folder containing mods, or copy build/libs/VortexClient-1.21.11.jar from Vortex-Fabric to mods. Use only one copy. Start the Fabric instance.

## Controls
- Open a world and press Right Shift. Rebind the menu under Controls → Miscellaneous.
- **Slots** saves five independent Vortex configurations. Type a name to rename a slot and click the number to activate it. Escape saves. Minecraft's own video settings and keybinds stay global.
- **Hands** adjusts whichever hand you select. Per item creates or removes a separate override for the held item. Sizes and translations affect the hand and item together. Angles are in degrees. Use +/− or type a value. The left label resets to the minimum allowed nonnegative value.
- **Colors** accepts six-digit RGB values, e.g. A264FF. The glint is global within a slot and triggers a resource reload. The custom reticle replaces the vanilla first-person crosshair and its attack indicator.
- **HUD** moves the counters as one group. Click or drag and press Escape.
- **Textures** accepts a vanilla item ID such as diamond_sword. Drag one square power-of-two PNG (16–1024 pixels, up to 8 MiB) onto the game window. Wait for the reload. Standard flat textures work best. Items with multiple sprites, block models or custom renderers may require other texture paths. This does not edit the source PNG.
- **Vortex Friends** on the title screen stores names and addresses locally. Use host:port. Click an entry to edit, Save to store, Join to connect. A changed nickname creates another entry. In singleplayer use Slots → Host LAN world to open Minecraft's LAN dialog. Anyone with network access may join a vanilla LAN game. Use a trusted network. No automatic port forwarding or relay.

## Data and removal
Back up config/vortex before experiments. Profiles live in profiles.json and profiles.bak. Imported PNGs remain under textures even after resetting a mapping. The generated resource pack is resourcepacks/Vortex-Local-Overrides.zip. Disable it in resource pack settings if removing the mod. Use the Windows uninstaller or remove only the Vortex JAR. User data is preserved.

## Build
Use JDK 21 and Gradle 9.2.1 for bootstrap, or extract the generated wrapper from the matching Fabric artifact into the project. Run build.bat or sh build.sh. Gradle downloads dependencies on the first run. Run gradlew.bat runClient or sh gradlew runClient for development. On Windows, install Inno Setup 6 and run ./package-installer.ps1 from PowerShell after building. Outputs are build/libs/VortexClient-1.21.11.jar and dist/VortexClient-Setup.exe.
