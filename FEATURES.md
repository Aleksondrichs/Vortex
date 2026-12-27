# Vortex feature tracker

[Current milestones](ROADMAP.md) · [Install and controls](INSTALL.md)

`[x]` verified at build or test level · `[~]` partial · `[ ]` pending · `[!]` blocked. The following is the original project brief. Exclusions remain exclusions.

I want you to develop a fully functional, production-quality Minecraft Java Edition client called Vortex Client.

Build the actual software, including the launcher, installer, Minecraft modifications, configuration system, and multiplayer features.

Do not stop after creating a prototype, UI mockup, project structure, or implementation plan. Implement working features, compile the project, resolve errors, and produce installable builds.

The project should be inspired by the customization and usability of established PvP clients such as Lunar Client, Feather Client and Badlion Client, while using original branding, interfaces, code and assets.

## 1. CORE REQUIREMENTS

Primary Minecraft version: 1.21.11
Mod loader: Fabric
Primary operating system: Windows 10/11 x64
Secondary operating system: Linux x64

Technology preferences:

- [x] Java 21 where supported by the target Minecraft version
- [x] Fabric Loader
- [x] Fabric API
- [x] Fabric Loom
- [ ] Gradle wrapper
- [ ] Mixins for client modifications
- [ ] Rust and Tauri for the launcher
- [ ] Lightweight frontend for launcher UI
- [ ] Native Minecraft rendering for in-game interfaces
- [ ] Local JSON configuration files
- [ ] SQLite where appropriate
- [x] GitHub Actions for automated builds

Verify all dependencies against Minecraft 1.21.11 before implementing them.

Use exact compatible versions and lock dependencies.

Avoid Electron.

The client must work without requiring me to operate a backend, website, database server or paid infrastructure.

Use legitimate Microsoft and Minecraft authentication. Never collect Microsoft passwords directly.

Do not redistribute proprietary Minecraft game files. Download required official files through authorized distribution mechanisms.

The client must support existing legitimate Minecraft accounts.

Do not include:

- [ ] Paid subscriptions
- [ ] Advertisements
- [ ] Cosmetic stores
- [ ] Custom capes
- [ ] Cosmetic wings
- [ ] Cosmetic hats
- [ ] Cosmetic companions
- [ ] Microtransactions
- [ ] Mandatory telemetry
- [ ] Cryptocurrency functionality
- [ ] Unnecessary background services
- [ ] Account authentication bypasses
- [ ] Cheats or anti-cheat bypasses

## 2. INSTALLER

Create a real Windows installer named:

VortexClient-Setup.exe

Include:

- [ ] Original application icon
- [ ] Welcome screen
- [ ] Installation directory selection
- [ ] Installation progress
- [ ] Optional desktop shortcut
- [ ] Start menu shortcut
- [ ] Automatic dependency installation
- [ ] Java detection
- [ ] Compatible Java runtime installation when required
- [ ] Launch after installation
- [ ] Repair installation
- [ ] Uninstaller
- [ ] Optional removal of user configuration during uninstall
- [ ] Existing installation detection
- [ ] Safe upgrade functionality
- [ ] Rollback when an update fails

The installer must never overwrite unrelated Minecraft installations, worlds, mods or configuration files.

Use a separate game directory by default.

Suggested directories:

%LOCALAPPDATA%\VortexClient\
%APPDATA%\VortexClient\

Create Linux builds where practical:

- [ ] AppImage
- [ ] Portable archive
- [ ] Desktop application entry

Provide build scripts:

- [ ] build.bat
- [ ] build.ps1
- [ ] build.sh
- [ ] package-installer.ps1

A non-programmer should be able to install the completed client by opening the installer.

## 3. CUSTOM LAUNCHER

Create a polished, lightweight standalone launcher.

Design:

- [ ] Dark charcoal background
- [ ] Electric violet accent color
- [ ] Rounded corners
- [ ] Subtle shadows
- [ ] Smooth animations
- [ ] Modern typography
- [ ] Original minimalist logo
- [ ] No advertisements
- [ ] No unnecessary visual clutter
- [ ] Adjustable accent colors
- [ ] Compact mode

Launcher pages:

- [ ] Home
- [ ] Play
- [ ] Accounts
- [ ] Versions
- [ ] Mod Manager
- [ ] Resource Packs
- [ ] Shaders
- [ ] Friends
- [ ] Settings
- [ ] Profiles
- [ ] Screenshots
- [ ] Logs

Launcher functionality:

- [ ] Microsoft authentication
- [ ] Multiple account management
- [ ] Secure OS credential storage
- [ ] Minecraft ownership verification
- [ ] Play button
- [ ] Version selection
- [ ] Minecraft installation management
- [ ] Fabric installation management
- [ ] Progress indicators
- [ ] Download speeds
- [ ] Pause and resume downloads where supported
- [ ] Corrupted file repair
- [ ] RAM allocation
- [ ] Java runtime selection
- [ ] Custom JVM arguments
- [ ] Resolution settings
- [ ] Fullscreen settings
- [ ] GPU selection guidance
- [ ] Game directory selection
- [ ] Crash log viewer
- [ ] Export diagnostic information
- [ ] Launch history
- [ ] Recently joined servers
- [ ] Favorite servers
- [ ] Server latency display
- [ ] Automatic launcher closing after game starts
- [ ] Option to minimize instead
- [ ] Reopen launcher after Minecraft closes
- [ ] Offline play for previously authenticated accounts where permitted

Support optional updates using manually configured GitHub Releases.

The launcher must remain functional without an update server.

## 4. IN-GAME MOD MENU

Default keybind: Right Shift

Build a custom in-game mod menu with a premium appearance.

Categories:

- [ ] All
- [ ] Favorites
- [ ] PvP
- [ ] HUD
- [ ] Movement
- [ ] Visuals
- [ ] Items
- [ ] Animations
- [ ] Performance
- [ ] Inventory
- [ ] Multiplayer
- [ ] Chat
- [ ] World
- [ ] Audio
- [ ] Accessibility
- [ ] Profiles
- [ ] Advanced

Every mod should have:

- [ ] Enable/disable toggle
- [ ] Individual settings page
- [ ] Description
- [ ] Configurable keybind
- [ ] Favorite button
- [ ] Reset to default
- [ ] Live preview where possible
- [ ] Searchable settings
- [ ] Tooltips explaining settings
- [ ] Expandable advanced settings
- [ ] Support for profiles
- [ ] Appropriate version compatibility checks

Include:

- [ ] Instant search
- [ ] Search across individual settings
- [ ] Recently modified settings
- [ ] Recently used mods
- [ ] Grid and list layouts
- [ ] Smooth scrolling
- [ ] Adjustable UI scale
- [ ] Keyboard navigation
- [ ] Original icons
- [ ] Configurable menu blur
- [ ] Optional reduced motion

Do not create fake buttons or settings that do nothing.

## 5. FIVE CUSTOM SETTINGS PROFILES

THIS IS A HIGH PRIORITY FEATURE.

Create exactly five main configuration slots.

Default names:

1. Profile 1
2. Profile 2
3. Profile 3
4. Profile 4
5. Profile 5

The user can rename every slot.

Example:

1. Sword PvP
2. Crystal PvP
3. Survival
4. Bedwars
5. Performance

Each slot must independently save every applicable client setting, including:

- [ ] Enabled mods
- [ ] Disabled mods
- [ ] Individual mod settings
- [~] HUD positions
- [ ] HUD sizes
- [ ] HUD colors
- [ ] Keybinds
- [~] Hand positions
- [~] Item sizes
- [~] Item textures
- [~] Enchantment glints
- [~] Damage colors
- [~] Crosshairs
- [ ] Animations
- [ ] Camera settings
- [ ] FOV
- [ ] Zoom
- [ ] Inventory settings
- [ ] Chat settings
- [ ] Sound settings
- [ ] Video settings
- [ ] Performance settings
- [ ] Resource pack selection
- [ ] Shader selection
- [ ] Custom texture mappings
- [ ] Vanilla Minecraft settings where technically appropriate

Account credentials, friends, installed files, worlds and installation paths must remain global.

Functionality:

- [ ] Instant profile switching
- [~] Rename profiles
- [ ] Profile icons
- [ ] Custom profile colors
- [ ] Duplicate profile into another slot
- [ ] Copy selected settings between profiles
- [ ] Reset individual profiles
- [ ] Import profiles
- [ ] Export profiles
- [~] Automatic saving
- [ ] Manual saving
- [ ] Undo recent profile changes
- [ ] Backup before overwriting
- [ ] Restore previous profile versions
- [ ] Optional profile switching keybinds
- [ ] Automatic profile selection per server
- [ ] Optional automatic selection per world
- [ ] Active profile notification
- [~] Remember last selected profile

Use atomic file writes and backup recovery.

Changes made in one profile must never leak into another profile.

If a setting requires a resource reload or game restart, display that clearly and apply it safely.

Implement profile files using a versioned configuration schema that supports future migrations.

## 6. FIRST-PERSON HAND AND ITEM CUSTOMIZATION

THIS IS ONE OF THE MOST IMPORTANT FEATURES.

Create a detailed Viewmodel Editor.

Allow independent customization of the main hand and offhand.

For each hand implement:

POSITION

- [~] X position
- [~] Y position
- [~] Z position
- [ ] Horizontal offset
- [ ] Vertical offset
- [ ] Distance from camera

ROTATION

- [~] Pitch
- [~] Yaw
- [~] Roll
- [ ] Rotation pivot

SCALE

- [ ] Overall item size
- [ ] Hand size
- [ ] Independent X scale
- [ ] Independent Y scale
- [ ] Independent Z scale
- [ ] Optional separate item and arm scaling

ANIMATION

- [ ] Swing speed
- [ ] Swing duration
- [ ] Swing angle
- [ ] Swing direction
- [ ] Swing intensity
- [ ] Equip animation speed
- [ ] Equip animation height
- [ ] Item switching animation
- [ ] Disable equip animation
- [ ] Disable swinging animation
- [ ] Walking bobbing
- [ ] Sprint bobbing
- [ ] Camera sway
- [ ] Smooth hand movement
- [ ] Item inertia
- [ ] Attack animation style
- [ ] Eating animation
- [ ] Drinking animation
- [ ] Bow animation
- [ ] Crossbow animation
- [ ] Shield animation
- [ ] Trident animation
- [ ] Spear animation
- [ ] Mace animation

Provide separate settings when:

- [ ] Standing
- [ ] Walking
- [ ] Sprinting
- [ ] Sneaking
- [ ] Attacking
- [ ] Blocking
- [ ] Eating
- [ ] Using an item
- [ ] Swimming
- [ ] Flying

Allow individual item configurations for:

- [ ] Swords
- [ ] Axes
- [ ] Pickaxes
- [ ] Shovels
- [ ] Hoes
- [ ] Shields
- [ ] Totems
- [ ] End crystals
- [ ] Respawn anchors
- [ ] Glowstone
- [ ] Golden apples
- [ ] Enchanted golden apples
- [ ] Potions
- [ ] Ender pearls
- [ ] Wind charges
- [ ] Bows
- [ ] Crossbows
- [ ] Tridents
- [ ] Maces
- [ ] Spears
- [ ] Blocks
- [ ] Food
- [ ] Maps
- [ ] Any other registered item

Allow users to search for any item and override its settings independently.

Support:

- [ ] Global defaults
- [ ] Item category overrides
- [x] Individual item overrides
- [~] Main-hand overrides
- [~] Offhand overrides
- [ ] Copy settings between items
- [ ] Reset individual transformations
- [ ] Numeric input fields
- [ ] Sliders
- [ ] Live 3D preview
- [ ] Drag-to-rotate preview
- [ ] Preview attacking and blocking
- [ ] Save presets

All modifications must be visual only.

Never change real attack speed, reach, cooldowns or server-side item usage.

## 7. IN-GAME CUSTOM ITEM TEXTURE EDITOR

THIS IS AN ESSENTIAL FEATURE.

Allow the user to replace Minecraft item textures directly inside the game without manually creating resource packs.

Create a dedicated Texture Studio menu.

Example workflow:

1. Open Vortex Client.
2. Open Texture Studio.
3. Search for Diamond Sword.
4. Select the item.
5. Press Import Texture.
6. Select a PNG file from the computer.
7. Display a live preview.
8. Press Apply.
9. Immediately see the new texture in game.
10. Save the texture mapping to the selected profile.

Features:

- [ ] Native file picker
- [~] Drag and drop PNG files
- [ ] Clipboard image import
- [ ] Searchable item registry
- [ ] Inventory item selector
- [ ] Select currently held item
- [ ] Recently edited items
- [ ] Favorite custom textures
- [ ] Before and after preview
- [ ] Undo and redo
- [~] Reset texture
- [ ] Restore vanilla texture
- [ ] Duplicate texture mappings
- [ ] Import multiple textures
- [ ] Export custom textures
- [~] Export as a valid Minecraft resource pack
- [ ] Import existing resource packs
- [ ] Preview textures from installed packs

Supported textures:

- [ ] 16x16
- [ ] 32x32
- [ ] 64x64
- [ ] 128x128
- [ ] 256x256
- [ ] 512x512
- [ ] Higher resolutions within configurable memory limits

Include a built-in pixel editor with:

- [ ] Pencil
- [ ] Eraser
- [ ] Fill tool
- [ ] Eyedropper
- [ ] Color picker
- [ ] Hex colors
- [ ] Transparency
- [ ] Brush size
- [ ] Grid
- [ ] Zoom
- [ ] Undo
- [ ] Redo
- [ ] Mirror horizontally
- [ ] Mirror vertically
- [ ] Rotate
- [ ] Brightness
- [ ] Contrast
- [ ] Hue
- [ ] Saturation
- [ ] Color replacement

Texture mapping options:

- [ ] All instances of an item
- [ ] Specific item material
- [ ] Specific custom item name
- [ ] Specific equipment slot
- [ ] First-person appearance
- [ ] Third-person appearance
- [ ] Inventory icon
- [ ] Dropped-item appearance
- [ ] Main hand
- [ ] Offhand

Advanced customization:

- [ ] Custom item models using supported Minecraft JSON formats
- [ ] Animated textures and animation metadata
- [ ] Texture interpolation settings
- [ ] Texture rotation
- [ ] Texture scaling
- [ ] Texture offsets
- [ ] Custom armor textures
- [ ] Custom shield textures
- [ ] Custom potion textures
- [ ] Custom particle textures
- [ ] Custom enchantment glint textures

Implement this using a runtime resource provider or another compatible rendering system.

Avoid unnecessary full resource reloads.

Cache unchanged textures.

Validate imported images and prevent excessive memory allocation.

Store imported textures in the client's own directory so deleting the original PNG does not break the customization.

Every profile can have completely different textures for the same item.

Respect mandatory server resource packs and multiplayer restrictions.

## 8. ENTITY DAMAGE COLOR CUSTOMIZATION

Create an advanced Hit Color mod.

Settings:

- [~] Custom RGB damage color
- [ ] Hex input
- [ ] Alpha/transparency
- [ ] Damage flash intensity
- [ ] Damage flash duration
- [ ] Fade-in duration
- [ ] Fade-out duration
- [ ] Smooth fading
- [ ] Color gradients
- [ ] Rainbow mode
- [ ] Rainbow speed
- [ ] Disable damage flash
- [ ] Preserve texture detail
- [ ] Damage tint blending modes

Independent configurations for:

- [ ] Players
- [ ] Friends
- [ ] Hostile mobs
- [ ] Passive mobs
- [ ] Bosses
- [ ] Local player

Allow armor to have separate damage tint settings where supported.

Include presets:

- [ ] Vanilla Red
- [ ] Purple
- [ ] Cyan
- [ ] Pink
- [ ] White
- [ ] Black
- [ ] Minimal
- [ ] Rainbow
- [ ] Custom

Provide a live entity preview.

The feature must only affect normally rendered entities and must never reveal hidden players.

## 9. ENCHANTMENT GLINT CUSTOMIZATION

Create an advanced Glint Editor.

Settings:

- [ ] Enable/disable glint rendering
- [~] Glint color
- [ ] Secondary glint color
- [ ] Opacity
- [ ] Brightness
- [ ] Saturation
- [ ] Animation speed
- [ ] Animation direction
- [ ] Animation angle
- [ ] Texture scale
- [~] Glint strength
- [ ] Blending
- [ ] Gradient glint
- [ ] Rainbow glint
- [ ] Rainbow speed
- [ ] Static glint
- [ ] Pulsating glint
- [ ] Custom glint texture
- [ ] Reverse animation

Independent customization for:

- [ ] Swords
- [ ] Tools
- [~] Armor
- [ ] Shields
- [ ] Bows
- [ ] Crossbows
- [ ] Potions
- [ ] Golden apples
- [ ] Elytra
- [ ] Maces
- [ ] Individual items

Independent glint visibility for:

- [ ] First person
- [ ] Third person
- [ ] Inventory
- [ ] Dropped items
- [~] Armor
- [ ] Other players

Include live previews and per-profile saving.

## 10. ADVANCED CROSSHAIR EDITOR

Implement:

- [ ] Crosshair presets
- [ ] Pixel editor
- [ ] Custom PNG crosshairs
- [ ] Crosshair import and export
- [ ] Width
- [ ] Height
- [ ] Thickness
- [ ] Gap
- [ ] Center dot
- [ ] Dot size
- [ ] Outline
- [ ] Outline thickness
- [ ] Rotation
- [ ] Opacity
- [ ] Custom colors
- [ ] Gradient colors
- [ ] Rainbow mode
- [ ] Dynamic crosshair
- [ ] Movement expansion
- [ ] Attack cooldown indicator
- [ ] Bow charge indicator
- [ ] Spear charge indicator
- [ ] Elytra indicator
- [ ] Target color change
- [ ] Friendly player color
- [ ] Hostile mob color
- [ ] Block targeting color
- [ ] Separate crosshairs per item
- [ ] Separate crosshairs per profile
- [ ] Third-person crosshair options
- [ ] Hitmarker on confirmed hits
- [ ] Custom hitmarker sounds

Only use legitimate client-visible targeting and confirmed game events.

## 11. PVP MODIFICATIONS

Implement working versions of:

- [ ] Combo Counter
- [ ] CPS Counter
- [ ] Right CPS Counter
- [ ] Average CPS
- [ ] Maximum CPS
- [ ] Keystrokes
- [ ] Mouse movement tracker
- [ ] Reach Display
- [ ] Hit Distance Display
- [ ] Attack Cooldown
- [ ] Attack Indicator
- [ ] Crit particle customization
- [~] Hit Color
- [ ] Hurt Cam
- [ ] Kill Sounds
- [ ] Hit Sounds
- [ ] Hitmarker
- [ ] Low Health Warning
- [ ] Damage Tint
- [ ] Damage feedback
- [~] Armor Status
- [ ] Durability Warnings
- [ ] Item Counter
- [ ] Potion Counter
- [ ] Potion Effects
- [ ] Effect duration bars
- [ ] Totem Counter
- [ ] Totem pop notifications
- [ ] Totem animation customization
- [ ] Shield status
- [ ] Shield cooldown
- [ ] Ender pearl cooldown
- [ ] Wind charge cooldown
- [ ] Item cooldown indicators
- [ ] TNT Countdown
- [ ] Knockback Trainer
- [ ] PvP statistics
- [ ] Session statistics
- [ ] Kill counter
- [ ] Death counter
- [ ] Kill/death ratio
- [ ] Killstreak counter
- [ ] Ping display
- [ ] Connection quality graph
- [ ] Server TPS estimate where available
- [ ] Practice session stopwatch

Additional visual PvP features:

- [ ] Low fire
- [ ] Adjustable fire height
- [ ] Fire opacity
- [ ] Reduced shield height
- [ ] Small totems
- [ ] Small crystals
- [ ] Small food
- [ ] Small potions
- [ ] Small tools
- [ ] Small swords
- [ ] Custom swing animations
- [ ] Legacy animations
- [ ] Minimal view bobbing
- [ ] Remove damage camera shake
- [ ] Custom particle amounts
- [ ] Custom particles
- [ ] Reduced explosion particles
- [ ] Reduced potion particles
- [ ] Reduced totem particles
- [ ] Custom block selection outline
- [ ] Adjustable hitbox appearance using normal debug visibility
- [ ] Hide arrows stuck in own player model
- [ ] Custom XP colors
- [ ] Custom fishing rod line
- [ ] Adjustable nametags
- [ ] Custom hotbar appearance
- [ ] Custom selected slot border

All PvP modifications must remain fair-play compatible.

Do not implement:

- [ ] Aim assist
- [ ] KillAura
- [ ] Reach extension
- [ ] Auto-clickers
- [ ] Triggerbots
- [ ] Auto-totem
- [ ] Automatic crystal placement
- [ ] Automatic inventory combat actions
- [ ] Velocity modification
- [ ] Packet manipulation for combat advantages
- [ ] X-ray
- [ ] Through-wall entity rendering
- [ ] Anti-cheat evasion

## 12. MOVEMENT AND CAMERA MODS

Implement:

- [ ] Toggle Sprint
- [ ] Toggle Sneak
- [ ] Sprint status indicator
- [ ] Sneak status indicator
- [ ] Smooth zoom
- [ ] Variable zoom
- [ ] Scroll wheel zoom
- [ ] Zoom sensitivity
- [ ] Zoom transitions
- [ ] Freelook where permitted
- [ ] Snaplook
- [ ] Singleplayer free camera
- [ ] Custom FOV
- [ ] Dynamic FOV
- [ ] Disable sprint FOV changes
- [ ] Disable potion FOV changes
- [ ] Separate FOV for bows
- [ ] Separate FOV for different movement states
- [ ] Custom third-person camera distance within normal visibility
- [ ] Camera smoothing
- [ ] Cinematic camera
- [ ] Movement speed HUD
- [ ] Momentum HUD
- [ ] View angles
- [ ] Elytra flight angles
- [ ] Altitude
- [ ] Flight speed

## 13. HUD EDITOR

Create a fully interactive HUD editor.

Features:

- [~] Drag and drop
- [ ] Resize from corners
- [ ] Multi-selection
- [ ] Alignment guides
- [ ] Snap to grid
- [ ] Snap to screen center
- [ ] Snap to screen edges
- [ ] Snap to nearby elements
- [ ] Group elements
- [ ] Lock elements
- [ ] Copy styling between elements
- [ ] Hide elements
- [ ] Reset positions
- [ ] Undo and redo
- [ ] Z-index ordering
- [ ] Different layouts for different resolutions
- [ ] Relative positioning
- [ ] Anchor points
- [ ] Responsive scaling
- [ ] Preview with simulated HUD data

Each HUD element should support:

- [ ] Font selection
- [ ] Font size
- [ ] Bold
- [ ] Italic
- [ ] Text shadow
- [ ] Text outline
- [ ] Background color
- [ ] Background opacity
- [ ] Background blur
- [ ] Rounded corners
- [ ] Border thickness
- [ ] Border color
- [ ] Padding
- [ ] Custom labels
- [ ] Gradient colors
- [ ] Rainbow colors
- [ ] Animation speed
- [ ] Visibility conditions

HUD modules:

- [~] FPS
- [ ] Frame time
- [ ] Frame time graph
- [ ] Ping
- [ ] Ping graph
- [~] CPS
- [ ] Keystrokes
- [ ] Mouse tracker
- [~] Coordinates
- [ ] Direction
- [ ] Biome
- [ ] Dimension
- [ ] Chunk coordinates
- [ ] Light level
- [ ] In-game time
- [ ] Real-world time
- [ ] Day counter
- [ ] Playtime
- [ ] Stopwatch
- [ ] Timers
- [ ] Server address
- [ ] Player count
- [ ] Memory usage
- [ ] CPU usage where supported
- [ ] GPU usage where supported
- [ ] GPU temperature where supported
- [~] Armor
- [ ] Inventory
- [ ] Held item
- [ ] Item durability
- [ ] Item counts
- [ ] Potion effects
- [ ] Saturation
- [ ] Hunger restoration
- [ ] Status indicators
- [ ] Resource pack display
- [ ] Scoreboard
- [ ] Boss bar
- [ ] Action bar
- [ ] Titles
- [ ] Custom text
- [ ] Sticky notes
- [ ] Media player
- [ ] Active profile name

Hardware monitoring must degrade gracefully when unavailable.

## 14. GRAPHICS AND VISUALS

Implement:

- [ ] Fullbright
- [ ] Adjustable brightness
- [ ] Gamma settings
- [ ] Color saturation
- [ ] Contrast
- [ ] Hue
- [ ] Grayscale
- [ ] Vibrance
- [ ] Colorblind accessibility filters
- [ ] Motion blur
- [ ] Menu blur
- [ ] Custom skies
- [ ] Fog customization
- [ ] Weather changer
- [ ] Time changer
- [ ] Custom sky colors
- [ ] Custom grass colors
- [ ] Custom foliage colors
- [ ] Custom water colors
- [ ] 3D skin layers
- [ ] 2D item rendering
- [ ] Item physics
- [ ] Block outlines
- [ ] Block overlay
- [ ] Custom block selection fill
- [ ] Adjustable block outline thickness
- [ ] Clear glass
- [ ] Glass border customization
- [ ] Adjustable entity shadows
- [ ] Custom particle colors
- [ ] Custom XP orb colors
- [ ] Adjustable XP bar
- [ ] Custom GUI colors
- [ ] Custom inventory background
- [ ] Custom hotbar
- [ ] Custom menu backgrounds
- [ ] Disable pumpkin overlay
- [ ] Disable freezing overlay
- [ ] Disable underwater distortion
- [ ] Disable nausea distortion
- [ ] Reduced screen flashes
- [ ] Adjustable vignette
- [ ] Custom panorama maker

Implement server-sensitive features only where permitted.

## 15. INVENTORY AND SURVIVAL

Implement:

- [ ] Inventory search
- [ ] Search item descriptions
- [ ] Search operators
- [ ] Inventory HUD
- [ ] Hotbar keybind indicators
- [ ] Inventory slot locking
- [ ] Cursor position saving
- [ ] Item pickup notifications
- [ ] Item drop notifications
- [ ] Durability percentage
- [ ] Low durability alerts
- [ ] Shulker box preview
- [ ] Bundle preview
- [ ] Ender Chest preview using legitimately cached contents
- [ ] Scrollable tooltips
- [ ] Adjustable tooltip size
- [ ] Potion strength indicators
- [ ] Food saturation preview
- [ ] Hunger restoration preview
- [ ] Horse statistics
- [ ] Light overlay
- [ ] Chunk borders
- [ ] Height limit indicator
- [ ] WAILA-style targeted block information
- [ ] Targeted block coordinates
- [ ] Correct mining tool indicator
- [ ] Estimated block breaking time
- [ ] Waypoints
- [ ] Death waypoints
- [ ] Waypoint categories
- [ ] Waypoint import/export
- [ ] Minimap using legitimately available terrain
- [ ] Map zoom
- [ ] Map rotation
- [ ] Map export
- [ ] WorldEdit selection visualization

## 16. CHAT MOD

Implement:

- [ ] Extended chat history
- [ ] Search chat history
- [ ] Chat timestamps
- [ ] Custom timestamp formats
- [ ] Duplicate message stacking
- [ ] Chat copying
- [ ] Right-click message menu
- [ ] Chat heads
- [ ] Chat emoji picker
- [ ] Favorite emojis
- [ ] Smooth chat scrolling
- [ ] Chat animations
- [ ] Custom chat font
- [ ] Custom chat opacity
- [ ] Chat background customization
- [ ] Chat width and height
- [ ] Chat preview
- [ ] Mention notifications
- [ ] Custom mention sounds
- [ ] Chat tabs
- [ ] Message filtering
- [ ] Ignore list
- [ ] Hide server announcements
- [ ] Chat Peek
- [ ] Nick Hider
- [ ] Streamer mode
- [ ] Configurable text shortcuts
- [ ] Command history
- [ ] Optional local chat logging

Preserve Minecraft secure chat functionality.

Do not fetch remote images automatically without user consent.

## 17. LOCAL FRIENDS AND MULTIPLAYER

THIS IS A HIGH PRIORITY FEATURE.

I want a Lunar-style friends interface without needing to host a dedicated backend.

Build a local-first peer-to-peer friends system.

Features:

- [ ] Add friend
- [ ] Remove friend
- [ ] Block friend
- [ ] Friend requests
- [ ] Accept requests
- [ ] Decline requests
- [~] Rename friends locally
- [ ] Favorite friends
- [ ] Friend notes
- [ ] Profile pictures using Minecraft skins
- [ ] Online status when reachable
- [ ] Away status
- [ ] Busy status
- [ ] Invisible status
- [ ] Current server sharing with permission
- [~] Join friend
- [ ] Invite friend
- [ ] Direct messages
- [ ] Chat history stored locally
- [ ] Group conversations where practical
- [ ] Join notifications
- [ ] Leave notifications
- [ ] Friend request notifications
- [ ] Do not disturb
- [ ] Privacy settings

NETWORK ARCHITECTURE

Use:

- [ ] Local SQLite database
- [ ] Local network discovery using mDNS
- [ ] Direct peer-to-peer connections
- [ ] User-generated friend invitation files or codes
- [ ] Established secure transport libraries
- [ ] Persistent device identities
- [ ] Explicit device pairing and verification
- [ ] Optional direct IP connections
- [ ] Optional compatibility with Tailscale, ZeroTier or similar private networks

Do not require a centralized account system operated by me.

Do not embed private credentials or fixed shared secrets.

Do not automatically expose ports to the internet.

HOST A WORLD

Add a Host World button to the singleplayer pause menu.

Features:

- [ ] Open integrated Minecraft world to invited friends
- [~] Local LAN hosting
- [~] Direct connection IP and port
- [ ] Copy invitation
- [ ] Friend whitelist
- [ ] Kick players
- [ ] Manage permissions
- [ ] Choose maximum players
- [ ] Stop hosting
- [ ] Hide world from discovery
- [ ] Display connection quality
- [ ] Show connected players
- [ ] Support compatible Fabric modded worlds
- [ ] Check version compatibility

The host's computer runs the world while hosting.

Implement local and direct-connect multiplayer first.

Internet connections may require an existing VPN, manual port forwarding, or optional external relay infrastructure.

Do not pretend NAT traversal, global username search, offline messaging or worldwide presence can work universally without infrastructure.

Clearly show when a friend is unreachable.

Never silently route player traffic through third-party servers.

## 18. AUDIO

Implement:

- [ ] Individual sound volume control
- [ ] Custom hit sounds
- [ ] Custom kill sounds
- [ ] Custom notification sounds
- [ ] Custom low-health sounds
- [ ] Custom armor break sounds
- [ ] Custom totem sounds
- [ ] Custom click sounds
- [ ] Sound preview
- [ ] Sound import
- [ ] Mute specific sounds
- [ ] Separate player sound controls where possible
- [ ] Reduced explosion sounds
- [ ] Reduced weather sounds
- [ ] Reduced portal sounds
- [ ] Reduced ambient sounds
- [ ] Mumble Link integration
- [ ] Operating system media player controls
- [ ] Current song HUD
- [ ] Album cover
- [ ] Playback progress
- [ ] Play/pause
- [ ] Previous/next track

Use user-provided audio files for custom sounds.

## 19. REPLAY AND SCREENSHOTS

Implement or integrate compatible open-source solutions for:

- [ ] Replay recording
- [ ] Replay browser
- [ ] Replay playback
- [ ] Playback speed
- [ ] Camera paths
- [ ] Keyframes
- [ ] Timeline
- [ ] Automatic event markers
- [ ] Replay trimming
- [ ] Camera smoothing
- [ ] Video export
- [ ] Screenshot gallery
- [ ] Screenshot preview
- [ ] Copy screenshot to clipboard
- [ ] Screenshot renaming
- [ ] Screenshot organization
- [ ] Open screenshot folder

Do not require cloud uploads.

Support local FFmpeg installation for video exporting where appropriate.

## 20. HYPIXEL FEATURES

Add a dedicated optional Hypixel category.

Include permitted features:

- [ ] AutoGG
- [ ] LevelHead
- [ ] Quickplay
- [ ] Party chat customization
- [ ] Guild chat customization
- [ ] Join message filtering
- [ ] Leave message filtering
- [ ] Bed Wars statistics
- [ ] SkyWars statistics
- [ ] Duels statistics
- [ ] Murder Mystery statistics
- [ ] Colored beds
- [ ] Trap notification customization
- [ ] Bed Wars HUD customization
- [ ] Session statistics
- [ ] SkyBlock HUD
- [ ] SkyBlock item protection
- [ ] SkyBlock timers
- [ ] Dungeon information
- [ ] Dungeon map where permitted
- [ ] Storage previews
- [ ] Bazaar profit calculations
- [ ] Dungeon reward calculations

Respect current Hypixel rules and API requirements.

Do not embed a shared Hypixel API key.

Allow optional user-provided API credentials when appropriate.

Disable unsupported functionality gracefully.

## 21. PERFORMANCE OPTIMIZATION

Performance is extremely important.

My target hardware includes:

- [ ] MSI gaming laptop
- [ ] NVIDIA GTX 1050 Ti
- [ ] Older Intel mobile processor
- [ ] Limited system memory
- [ ] Firefox potentially running in the background

Prioritize stable FPS, low frame times, low RAM consumption and low CPU overhead.

Investigate compatibility with open-source optimization mods such as:

- [ ] Sodium
- [ ] Lithium
- [ ] FerriteCore
- [ ] ImmediatelyFast
- [ ] EntityCulling
- [ ] MoreCulling
- [ ] ModernFix
- [ ] Dynamic FPS
- [ ] Noisium
- [ ] Krypton
- [ ] Iris
- [ ] Enhanced Block Entities

Only install compatible releases for Minecraft 1.21.11.

Do not blindly bundle every optimization mod.

Check licensing, compatibility and overlapping functionality.

CUSTOM OPTIMIZATIONS

- [ ] Disable rendering work for disabled modules
- [ ] Avoid unnecessary per-frame allocations
- [ ] Cache text measurements
- [ ] Cache HUD layouts
- [ ] Cache texture data
- [ ] Batch UI rendering
- [ ] Avoid unnecessary resource reloads
- [ ] Asynchronous file operations
- [ ] Asynchronous texture decoding
- [ ] Lazy-load previews
- [ ] Background FPS limiter
- [ ] Unfocused window FPS limiter
- [ ] Reduced menu GPU usage
- [ ] Particle distance controls
- [ ] Particle amount controls
- [ ] Entity rendering distance controls
- [ ] Block entity rendering distance controls
- [ ] Adjustable animation distance
- [ ] Optimized font rendering
- [ ] Optimized configuration saving
- [ ] Configurable memory limits
- [ ] Release unused GPU textures
- [ ] Prevent texture editor memory leaks
- [ ] Avoid permanent background polling

Create performance presets:

1. Maximum FPS
2. Competitive
3. Balanced
4. Quality
5. Custom

The performance presets are separate from the five user configuration slots.

Add a benchmark and diagnostics page showing:

- [ ] Average FPS
- [ ] 1% lows
- [ ] Frame time
- [ ] Frame time graph
- [ ] Memory usage
- [ ] Garbage collection activity
- [ ] Loaded mods
- [ ] Rendering settings
- [ ] Active optimizations

Measure actual results.

Never fabricate benchmark statistics.

## 22. MOD MANAGER

Allow users to install additional Fabric mods.

Features:

- [ ] Drag and drop JAR files
- [ ] Enable and disable mods
- [ ] Search installed mods
- [ ] Dependency detection
- [ ] Incompatible mod warnings
- [ ] Duplicate mod detection
- [ ] Version compatibility checks
- [ ] Mod information
- [ ] Open mod folder
- [ ] Mod updates
- [ ] Modrinth integration where permitted
- [ ] Resource pack management
- [ ] Shader pack management
- [ ] Safe mode when Minecraft crashes
- [ ] Restore last working mod configuration

Treat third-party mods as executable code.

Require explicit confirmation before installing downloaded mods.

## 23. PROJECT STRUCTURE

Organize the repository cleanly.

Suggested structure:

VortexClient/
  launcher/
  minecraft-mod/
  installer/
  shared/
  assets/
  scripts/
  tests/
  docs/
  .github/workflows/
  README.md
  ROADMAP.md
  FEATURES.md
  CHANGELOG.md
  THIRD_PARTY_LICENSES.md
  build.bat
  build.ps1
  build.sh

Separate systems for:

- [ ] Module management
- [ ] Event handling
- [ ] Rendering
- [ ] Configuration
- [~] Profile management
- [ ] Texture management
- [ ] Networking
- [ ] Authentication
- [ ] HUD editing
- [ ] Multiplayer
- [ ] Performance monitoring
- [ ] Launcher communication

Each mod should be independently maintainable.

Use a modular architecture that allows future Minecraft versions to be supported without rewriting the entire client.

## 24. TESTING AND QUALITY CONTROL

Create automated tests for:

- [x] Configuration saving
- [x] Configuration recovery
- [x] All five independent profiles
- [x] Profile switching
- [x] Profile renaming
- [ ] Profile duplication
- [x] Texture importing
- [x] Invalid texture handling
- [x] Texture persistence
- [ ] Resource reloads
- [x] Individual item overrides
- [x] Main-hand/offhand separation
- [ ] HUD position persistence
- [ ] Keybind conflict detection
- [ ] Friend pairing
- [ ] LAN discovery
- [ ] Connection failure handling
- [ ] Launcher installation
- [ ] Dependency management
- [ ] Installer upgrades
- [x] Safe uninstall

Manually test where the execution environment permits:

- [x] Launch Minecraft 1.21.11
- [ ] Join a singleplayer world
- [ ] Join a multiplayer server
- [ ] Open the mod menu
- [ ] Change sword size
- [ ] Move the offhand
- [ ] Change entity damage color
- [ ] Change enchantment glint
- [ ] Import a custom sword texture
- [~] Switch profiles
- [ ] Confirm previous settings return
- [ ] Verify settings after restarting
- [~] Host a LAN world
- [ ] Connect a second client
- [ ] Check for rendering errors
- [ ] Test performance

Do not claim a test passed unless you actually ran it.

## 25. DEVELOPMENT ORDER

This is a large project. Work in functional milestones.

MILESTONE 1

- [ ] Repository setup
- [ ] Minecraft 1.21.11 Fabric project
- [ ] Working in-game mod menu
- [~] Module framework
- [x] Configuration saving
- [~] Five independent profiles
- [~] Basic HUD editor
- [x] First successful Minecraft launch

MILESTONE 2

- [ ] Viewmodel Editor
- [ ] Hand position
- [ ] Item scaling
- [ ] Entity damage colors
- [ ] Enchantment glint customization
- [ ] Crosshair editor
- [ ] Animation customization

MILESTONE 3

- [~] Texture Studio
- [~] PNG importing
- [~] Runtime texture replacement
- [ ] Pixel editor
- [~] Per-profile texture storage

MILESTONE 4

- [ ] Complete PvP mod suite
- [ ] HUD modules
- [ ] Graphics customization
- [ ] Inventory improvements
- [ ] Chat improvements

MILESTONE 5

- [ ] Performance optimization
- [ ] Compatible optimization mods
- [ ] Benchmarking
- [ ] Memory usage improvements

MILESTONE 6

- [ ] Standalone launcher
- [ ] Microsoft authentication
- [ ] Game installation
- [ ] Mod management
- [ ] Settings management

MILESTONE 7

- [ ] Local friends system
- [ ] LAN discovery
- [ ] Direct messaging
- [ ] Host world
- [ ] Friend invitations

MILESTONE 8

- [ ] Replay features
- [ ] Additional survival features
- [ ] Hypixel integrations
- [ ] Audio customization
- [ ] Remaining client features

MILESTONE 9

- [ ] Production installer
- [ ] Automated builds
- [ ] Clean installation testing
- [ ] Packaging
- [ ] Documentation
- [ ] Final quality assurance


## 0.4 development brief

Develop Vortex Client 0.4 — The Overhaul Update.

Repository: Aleksondrichs/Vortex
Target Minecraft version: 1.21.11
Mod loader: Fabric
Current version: 0.3.1

Continue developing the existing project. Inspect the repository, existing architecture, previous updates, and bug fixes before making changes.

Preserve existing functionality, user configurations, authentication, installed worlds, and the previous SSL/TLS fixes.

This update must prioritize functionality, accuracy, customization, performance and a genuinely polished user experience.

Do not create another proof of concept. Implement working features and produce an updated Windows installer.

==================================================
1. FIX ARMOR DURABILITY — CRITICAL
==================================================

The current armor durability display is inaccurate and sometimes displays misleading information.

Investigate the actual cause instead of making superficial changes.

Read durability directly from the equipped Minecraft ItemStack.

Use the equivalent of:

- [ ] ItemStack.getMaxDamage()
- [ ] ItemStack.getDamage()
- [ ] ItemStack.isDamageable()

Calculate:

Remaining durability = Maximum durability - Current damage

Percentage = Remaining durability / Maximum durability * 100

Use floating-point calculations.

Do not artificially round percentages down.
Do not artificially force durability to 1% or 99%.
Do not estimate durability from armor protection values.
Do not calculate durability based on received damage.
Do not simulate durability loss.

The display must reflect actual synchronized item durability.

Implement display modes:

- [ ] Exact remaining durability (1523/1561)
- [ ] Percentage (97.57%)
- [ ] Remaining durability only
- [ ] Damage taken
- [ ] Percentage and remaining durability
- [ ] Durability bar only
- [ ] Icon only
- [ ] Fully customizable display

Allow decimal precision:

- [ ] 0 decimal places
- [ ] 1 decimal place
- [ ] 2 decimal places
- [ ] 3 decimal places

Default to two decimal places.

Handle correctly:

- [ ] Unbreaking enchantment
- [ ] Mending
- [ ] Unbreakable items
- [ ] Creative mode
- [ ] Custom maximum durability
- [ ] Armor swapping
- [ ] Armor breaking
- [ ] Elytra
- [ ] Damaged tools
- [ ] Offhand items
- [ ] Server synchronization
- [ ] Items without durability
- [ ] Custom server items

Never display fake information when durability is unavailable.

Additional settings:

- [ ] Individual armor piece positioning
- [ ] Horizontal and vertical layouts
- [ ] Armor icon size
- [ ] Text position
- [ ] Durability bar thickness
- [ ] Durability bar colors
- [ ] Warning thresholds
- [ ] Critical durability warnings
- [ ] Optional warning sounds
- [ ] Hide empty armor slots
- [ ] Hide undamaged items
- [ ] Display enchantments
- [ ] Display item names

Test boundary cases, including full durability, one damage point, one remaining durability point, and zero durability.

Compare the displayed values against Minecraft's advanced tooltips.

==================================================
2. COMPLETE TEXTURE STUDIO REDESIGN
==================================================

The current texture replacement system is too difficult to use.

Replace it with a proper graphical texture management system accessible from Minecraft Options.

Menu location:

Options → Vortex Settings → Texture Studio

Also provide a dedicated Texture Studio button directly on the Minecraft Options screen where space permits.

Do not require the user to type Minecraft item IDs manually.

Create a searchable visual inventory containing every registered Minecraft item.

Categories:

- [ ] All items
- [ ] Favorites
- [ ] Recently edited
- [ ] Custom textures
- [ ] Swords
- [ ] Axes
- [ ] Maces
- [ ] Spears
- [ ] Tools
- [ ] Armor
- [ ] Shields
- [ ] Totems
- [ ] End crystals
- [ ] Potions
- [ ] Food
- [ ] Blocks
- [ ] Projectiles
- [ ] Miscellaneous

Every item should have its actual Minecraft icon and name displayed.

When selecting an item, display:

- [ ] Original texture
- [ ] Currently applied texture
- [ ] All available custom textures
- [ ] Live item preview
- [ ] Texture resolution
- [ ] File name
- [ ] File size
- [ ] Selected texture indicator
- [ ] Reset to vanilla button
- [ ] Open corresponding folder button
- [ ] Import texture button
- [ ] Refresh button

IMPORTANT:

Every item must support multiple PNG files inside its corresponding folder.

Example:

config/vortex/items/slot-1/diamond_sword/

    default.png
    purple.png
    short-sword.png
    long-sword.png
    blue-sword.png
    custom-1.png

All six PNGs must appear inside the game's Texture Studio as selectable thumbnails.

Remove the existing restriction requiring exactly one PNG per folder.

The user must be able to:

1. Select Diamond Sword from a visual item list.
2. Open its corresponding folder.
3. Drag as many PNG files as desired into it.
4. Return to Minecraft.
5. Immediately see all imported textures.
6. Click any texture to preview it.
7. Click Apply.
8. Instantly use the selected texture.

There should be no requirement to restart Minecraft.

Implement:

- [ ] Automatic folder monitoring using WatchService or equivalent
- [ ] Automatic texture refresh
- [ ] Debounced file change detection
- [ ] Direct drag-and-drop onto the Texture Studio
- [ ] Multiple simultaneous PNG imports
- [ ] Native file picker
- [ ] Filename search
- [ ] Texture favorites
- [ ] Texture renaming
- [ ] Texture duplication
- [ ] Delete with confirmation
- [ ] Undo last selection
- [ ] Before/after comparison
- [ ] Zoomable texture previews
- [ ] First-person preview
- [ ] Inventory preview
- [ ] Third-person preview where supported

Support:

- [ ] 16x16
- [ ] 32x32
- [ ] 64x64
- [ ] 128x128
- [ ] 256x256
- [ ] 512x512
- [ ] 1024x1024
- [ ] Animated textures with valid metadata

Allow additional rendering options:

- [ ] Apply in first person only
- [ ] Apply in third person only
- [ ] Apply in inventory only
- [ ] Apply everywhere
- [ ] Apply to main hand
- [ ] Apply to offhand
- [ ] Custom texture tint
- [ ] Custom glint texture
- [ ] Custom glint color

Ensure texture selections are independent across all five configuration profiles.

Preserve previously imported user textures.

Implement efficient texture caching and release unused GPU resources.

Never repeatedly reload the entire resource pack system every frame.

==================================================
3. COMPLETE IN-GAME UI REDESIGN
==================================================

The current Minecraft interface is too basic and ugly.

Replace the existing collection of standard Minecraft buttons with an original, polished, modern client interface.

Take inspiration from the usability and quality of premium Minecraft PvP clients.

Use original graphics, icons and layouts.

Visual direction:

- [ ] Clean dark interface
- [ ] Rounded corners
- [ ] Subtle shadows
- [ ] Smooth transitions
- [ ] High-quality typography
- [ ] Modern icons
- [ ] Consistent spacing
- [ ] Proper visual hierarchy
- [ ] Custom switches
- [ ] Custom sliders
- [ ] Custom dropdown menus
- [ ] Color pickers
- [ ] Interactive previews
- [ ] Responsive layouts
- [ ] Optional background blur
- [ ] Optional glass-like appearance

Avoid unnecessary neon effects, excessive gradients and oversized buttons.

Default keybind: Right Shift

Create a proper sidebar with:

- [ ] Home
- [ ] All Mods
- [ ] Favorites
- [ ] PvP
- [ ] HUD
- [ ] Visuals
- [ ] Items
- [ ] Animations
- [ ] Performance
- [ ] Inventory
- [ ] Multiplayer
- [ ] Audio
- [ ] Profiles
- [ ] Appearance
- [ ] Settings

The main area should display a searchable grid of mod cards.

Each card includes:

- [ ] Original mod icon
- [ ] Mod name
- [ ] Short description
- [ ] Enable/disable switch
- [ ] Settings button
- [ ] Favorite button
- [ ] Keybind indicator

Clicking a mod should open its detailed settings panel.

Include:

- [ ] Instant search
- [ ] Recently used mods
- [ ] Recently changed settings
- [ ] Sort alphabetically
- [ ] Sort enabled first
- [ ] Grid layout
- [ ] List layout
- [ ] Compact layout
- [ ] Smooth scrolling
- [ ] Keyboard navigation
- [ ] Tooltips
- [ ] Breadcrumb navigation
- [ ] Reset individual settings
- [ ] Reset entire mod
- [ ] Undo and redo

==================================================
4. FULL UI CUSTOMIZATION
==================================================

Create an Appearance section where users can customize practically every visual element of the client.

GLOBAL APPEARANCE

- [ ] Primary color
- [ ] Secondary color
- [ ] Accent color
- [ ] Background color
- [ ] Panel color
- [ ] Sidebar color
- [ ] Button color
- [ ] Enabled switch color
- [ ] Disabled switch color
- [ ] Text color
- [ ] Secondary text color
- [ ] Border color
- [ ] Hover color
- [ ] Selected element color
- [ ] Warning color
- [ ] Error color
- [ ] Shadow color

TRANSPARENCY

- [ ] Overall UI opacity
- [ ] Background opacity
- [ ] Mod menu opacity
- [ ] Individual panel opacity
- [ ] Button opacity
- [ ] Sidebar opacity
- [ ] HUD opacity
- [ ] Border opacity
- [ ] Shadow opacity
- [ ] Tooltip opacity
- [ ] Notification opacity

All opacity settings should use sliders from 0% to 100%.

Prevent configurations that permanently make the menu inaccessible.

CUSTOMIZATION

- [ ] Corner radius
- [ ] Border thickness
- [ ] Shadow intensity
- [ ] Shadow distance
- [ ] Blur intensity
- [ ] UI scale
- [ ] Element spacing
- [ ] Panel padding
- [ ] Animation duration
- [ ] Animation type
- [ ] Scrolling speed
- [ ] Font selection
- [ ] Font size
- [ ] Custom TTF and OTF fonts
- [ ] Bold text
- [ ] Italic text
- [ ] Text shadows
- [ ] Text outlines
- [ ] Icon size
- [ ] Background image import
- [ ] Background image opacity
- [ ] Background image scaling

COLOR PICKER

- [ ] RGB
- [ ] HSV
- [ ] HEX
- [ ] Alpha
- [ ] Color wheel
- [ ] Gradient editor
- [ ] Recently used colors
- [ ] Favorite colors
- [ ] Copy and paste colors
- [ ] Optional rainbow mode
- [ ] Rainbow speed
- [ ] Color presets

Provide built-in themes:

- [ ] Vortex Dark
- [ ] Midnight
- [ ] AMOLED Black
- [ ] Arctic White
- [ ] Violet
- [ ] Ocean Blue
- [ ] Crimson
- [ ] Emerald
- [ ] Minimal
- [ ] Transparent
- [ ] Custom

Allow users to:

- [ ] Create themes
- [ ] Save themes
- [ ] Rename themes
- [ ] Duplicate themes
- [ ] Export themes
- [ ] Import themes
- [ ] Reset themes
- [ ] Preview changes instantly

Appearance settings must support the five existing configuration profiles.

Add an emergency reset appearance keybind in case the user makes the UI unreadable.

==================================================
5. FIX PERFORMANCE MOD INSTALLATION
==================================================

The previous update claimed performance modifications were available, but users cannot reliably see or verify that they are installed and running.

Investigate the entire mod installation and loading pipeline.

Do not assume that a downloaded JAR means the mod loaded.

Implement actual runtime verification using Fabric Loader APIs.

For every performance mod display:

- [ ] Mod icon
- [ ] Mod name
- [ ] Installed version
- [ ] Available version
- [ ] Installation location
- [ ] File size
- [ ] Compatibility status
- [ ] Enabled status
- [ ] Actual runtime loading status
- [ ] Configuration button
- [ ] Update button
- [ ] Reinstall button
- [ ] Remove button
- [ ] Description

Possible statuses:

- [ ] Not installed
- [ ] Downloading
- [ ] Installed
- [ ] Enabled
- [ ] Disabled
- [ ] Loaded
- [ ] Requires restart
- [ ] Missing dependency
- [ ] Incompatible
- [ ] Download failed
- [ ] Corrupted
- [ ] Failed to load
- [ ] Unknown

Never display "Loaded" unless Fabric confirms the mod is actually loaded.

Investigate and implement compatible versions of:

- [ ] Sodium
- [ ] Lithium
- [ ] FerriteCore
- [ ] ImmediatelyFast
- [ ] EntityCulling
- [ ] More Culling
- [ ] Dynamic FPS
- [ ] FastQuit
- [ ] ThreadTweak
- [ ] Enhanced Block Entities
- [ ] ScalableLux
- [ ] Noisium
- [ ] ModernFix
- [ ] C2ME
- [ ] Sodium Extra
- [ ] Reese's Sodium Options
- [ ] Krypton
- [ ] Memory Leak Fix
- [ ] Debugify
- [ ] Cloth Config
- [ ] YetAnotherConfigLib
- [ ] Mod Menu
- [ ] Iris (optional)
- [ ] Fabric Language Kotlin when required

Verify the current availability and compatibility of each mod with Minecraft 1.21.11 and Fabric.

Some of these mods may be unavailable, unnecessary or incompatible.

Do not install an incompatible mod simply because it appears on this list.

Previous versions experienced problems with BadOptimizations and Sodium Extra. Investigate these properly before considering them again.

Do not automatically install experimental performance mods.

Check:

- [ ] Minecraft version compatibility
- [ ] Fabric Loader version compatibility
- [ ] Fabric API compatibility
- [ ] Java version compatibility
- [ ] Required dependencies
- [ ] Optional dependencies
- [ ] Mod conflicts
- [ ] Duplicate mods
- [ ] Rendering compatibility
- [ ] Known incompatibilities

Create performance presets:

1. Base
2. Balanced
3. Competitive PvP
4. Maximum FPS
5. High Quality
6. Custom

Allow individual modification selection.

My primary hardware target:

- [ ] MSI gaming laptop
- [ ] NVIDIA GTX 1050 Ti
- [ ] Older Intel mobile CPU
- [ ] Limited RAM
- [ ] Firefox running in the background

Prioritize stable frame times, reduced CPU usage, reduced memory usage and minimal input latency.

Do not force excessive RAM allocation.

==================================================
6. ACTUAL MOD MENU IN MINECRAFT
==================================================

Integrate the compatible open-source Mod Menu project by TerraformersMC where available.

Also create a Vortex-specific mod management screen.

Add a Mods button to:

- [ ] Minecraft main menu
- [ ] Pause menu
- [ ] Vortex client menu
- [ ] Minecraft Options menu where appropriate

Display every loaded Fabric mod, including third-party mods.

Information:

- [ ] Mod name
- [ ] Icon
- [ ] Version
- [ ] Author
- [ ] Description
- [ ] Mod ID
- [ ] Dependencies
- [ ] License
- [ ] Configuration availability
- [ ] Runtime status
- [ ] File location

Features:

- [ ] Search mods
- [ ] Sort mods
- [ ] Filter by category
- [ ] Filter enabled and disabled mods
- [ ] Filter optimization mods
- [ ] Open mod configuration
- [ ] Open mods directory
- [ ] Enable on next launch
- [ ] Disable on next launch
- [ ] Update on next launch
- [ ] Identify missing dependencies
- [ ] Identify conflicting mods

Clearly distinguish Vortex built-in modules from external Fabric mods.

Do not pretend that Fabric mods can be safely unloaded while Minecraft is running.

Queue changes that require restarting Minecraft.

==================================================
7. BUILT-IN LAUNCHER MOD STORE
==================================================

THIS IS A MAJOR PRIORITY.

Create a complete mod browser and installer directly inside the Vortex desktop launcher.

The user must be able to discover, download, install, update and remove modifications without opening a web browser.

Integrate official APIs from:

- [ ] Modrinth
- [ ] CurseForge

Use their supported public interfaces and follow their distribution requirements.

Never scrape protected download pages or bypass API restrictions.

Use legitimate CurseForge API access. If an API key is required, provide a secure configuration mechanism and clearly explain this dependency.

Never hardcode private API credentials into the repository or distributable launcher.

The Modrinth integration must work independently of CurseForge availability.

STRICT COMPATIBILITY FILTER

Only display mods with an available compatible release for:

Minecraft: 1.21.11
Loader: Fabric

Do not display:

- [ ] Forge-only mods
- [ ] NeoForge-only mods
- [ ] Quilt-only mods
- [ ] Bedrock modifications
- [ ] Mods without a compatible 1.21.11 Fabric release
- [ ] Server-only mods in the default client browser

Do not rely only on project tags.

Verify the actual downloadable file's supported Minecraft versions and mod loaders.

MOD BROWSER LAYOUT

Create a dedicated Mods page with tabs:

- [ ] Discover
- [ ] Installed
- [ ] Updates
- [ ] Performance
- [ ] Favorites
- [ ] Downloads
- [ ] Disabled
- [ ] Local Mods

Include a provider selector:

- [ ] All available providers
- [ ] Modrinth
- [ ] CurseForge

Show mod cards containing:

- [ ] Mod icon
- [ ] Name
- [ ] Author
- [ ] Short description
- [ ] Download count
- [ ] Latest compatible version
- [ ] Last updated date
- [ ] Provider
- [ ] Compatibility badge
- [ ] Install button
- [ ] Favorite button

Provide categories:

- [ ] Optimization
- [ ] PvP
- [ ] HUD
- [ ] Visual
- [ ] Audio
- [ ] Inventory
- [ ] Utility
- [ ] Adventure
- [ ] Building
- [ ] World generation
- [ ] Technology
- [ ] Social
- [ ] Accessibility
- [ ] Libraries
- [ ] Quality of life

Search functionality:

- [ ] Instant search
- [ ] Search suggestions
- [ ] Search history
- [ ] Recently viewed
- [ ] Search by author
- [ ] Search by mod ID
- [ ] Search by keyword

Sorting:

- [ ] Most downloaded
- [ ] Most popular
- [ ] Recently updated
- [ ] Newest
- [ ] Alphabetical
- [ ] Relevance

MOD DETAILS PAGE

Clicking a mod should open an internal details page containing:

- [ ] Large icon
- [ ] Full description
- [ ] Screenshots
- [ ] Author information
- [ ] Compatible versions
- [ ] Changelog
- [ ] Dependencies
- [ ] Known incompatibilities
- [ ] License
- [ ] Download count
- [ ] File size
- [ ] Install button
- [ ] Version selector
- [ ] Favorite button

Keep the user inside the launcher throughout the installation process.

==================================================
8. ONE-CLICK MOD INSTALLATION
==================================================

Example workflow:

1. Open Vortex Launcher.
2. Open Mods.
3. Search for Sodium.
4. Select Sodium.
5. Click Install.
6. Automatically resolve dependencies.
7. Download the compatible version.
8. Verify the file.
9. Install it into the correct Vortex instance.
10. Show Installed.
11. Launch Minecraft.
12. Confirm through Fabric Loader that Sodium loaded.

No manual JAR downloading.
No manually opening folders.
No requirement to visit Modrinth or CurseForge websites.
No unnecessary installation steps.

Implement:

- [ ] Automatic dependency resolution
- [ ] Dependency version selection
- [ ] Duplicate detection
- [ ] Circular dependency detection
- [ ] Conflict detection
- [ ] File integrity verification
- [ ] Download progress
- [ ] Download speed
- [ ] Download queue
- [ ] Pause and resume where supported
- [ ] Retry failed downloads
- [ ] Cancel downloads
- [ ] Download history
- [ ] Automatic rollback
- [ ] Previous version restoration
- [ ] Safe installation transactions
- [ ] Automatic backups

Use the provider's published file hashes where available.

JAR files contain executable code. Clearly display the selected mod and any additional dependencies before installation.

Never silently install unrelated software.

If a provider restricts third-party downloading, display an honest unavailable status rather than silently redirecting the user elsewhere.

==================================================
9. INSTALLED MOD MANAGEMENT
==================================================

Add a complete installed mods manager.

Features:

- [ ] Individual enable/disable switches
- [ ] Enable all compatible mods
- [ ] Disable all optional mods
- [ ] Bulk updates
- [ ] Update selected mods
- [ ] Reinstall mods
- [ ] Remove mods
- [ ] Lock specific versions
- [ ] Restore previous versions
- [ ] Automatically check for updates
- [ ] Optional automatic updates
- [ ] Import local JAR files
- [ ] Drag-and-drop installation
- [ ] Open mods directory
- [ ] Dependency tree
- [ ] Mod conflict details
- [ ] Missing dependency repair
- [ ] Mod load failure detection

Allow custom mod loadouts:

- [ ] Vanilla
- [ ] Competitive PvP
- [ ] Survival
- [ ] Maximum FPS
- [ ] Custom

Mod loadouts should be separate from the five existing in-game settings profiles.

Allow linking a mod loadout to a settings profile.

Do not delete user-installed mods when switching loadouts.

Preserve disabled mods outside the active loading directory or use a reliable disabled-file mechanism.

==================================================
10. LAUNCHER UI IMPROVEMENTS
==================================================

Continue improving the existing Vortex launcher.

Make it look and behave like a professionally developed Minecraft launcher.

Navigation:

- [ ] Home
- [ ] Play
- [ ] Mods
- [ ] Resource Packs
- [ ] Shaders
- [ ] Performance
- [ ] Instances
- [ ] Accounts
- [ ] Settings
- [ ] Downloads

Home page:

- [ ] Large original Minecraft-inspired landscape artwork
- [ ] Account information
- [ ] Selected Minecraft version
- [ ] Selected mod loader
- [ ] Selected instance
- [ ] Active performance preset
- [ ] Active mod loadout
- [ ] Installed mod count
- [ ] Prominent Play button
- [ ] Download progress
- [ ] Recent activity
- [ ] Update information
- [ ] Quick settings

Launcher appearance customization:

- [ ] Accent color
- [ ] Background image
- [ ] Background darkness
- [ ] Transparency
- [ ] Font size
- [ ] Window size
- [ ] Compact mode
- [ ] Reduced animations
- [ ] Custom themes

Support window resizing and high-DPI displays.

Prevent clipped text, overlapping buttons and incorrectly scaled components.

Ensure the interface remains responsive while downloading mods.

Do not use Electron.

Preserve a lightweight architecture.

==================================================
11. LAUNCH RELIABILITY
==================================================

Preserve the previous 0.3.1 SSL and offline fixes.

The game must never refuse to launch solely because an optional performance modification is missing.

Requirements:

- [ ] Missing Sodium must not prevent launching.
- [ ] Optional download failures must not prevent launching.
- [ ] Offline mode must not contact mod providers.
- [ ] Existing verified mods should be reused.
- [ ] Previously authenticated offline play should remain available.
- [ ] Updating Vortex must not erase authentication.
- [ ] Updating Vortex must not reset profiles.
- [ ] Updating Vortex must not delete user mods.
- [ ] Do not require the official Minecraft Launcher.

Add recovery features:

- [ ] Launch in safe mode
- [ ] Launch without optional mods
- [ ] Restore last working mod configuration
- [ ] Repair missing game dependencies
- [ ] View crash reports
- [ ] Open latest.log
- [ ] Identify suspected incompatible mods
- [ ] Copy diagnostic information

Never disable TLS certificate validation to work around network errors.

==================================================
12. SERVER COMPLIANCE
==================================================

All built-in PvP modifications must be designed for legitimate gameplay.

Do not implement:

- [ ] Aim assistance
- [ ] Automated attacks
- [ ] Auto-clickers
- [ ] Reach modification
- [ ] Auto-totem
- [ ] X-ray
- [ ] Through-wall rendering
- [ ] Automated inventory combat actions
- [ ] Velocity manipulation
- [ ] Combat packet manipulation
- [ ] Anti-cheat evasion

Provide a strict multiplayer preset that disables potentially restricted gameplay modifications.

Keep the separate Vanilla instance completely free of Fabric and Vortex modifications.

Do not claim universal server approval.

Third-party mods downloaded from the browser must not automatically be labeled as server-safe.

==================================================
13. TESTING REQUIREMENTS
==================================================

Complete automated tests for:

ARMOR

- [ ] Exact durability calculation
- [ ] Percentage precision
- [ ] Enchanted armor
- [ ] Mending repairs
- [ ] Armor swapping
- [ ] Broken armor
- [ ] Unbreakable items
- [ ] Custom durability values

TEXTURES

- [ ] Multiple PNGs in one folder
- [ ] Switching between textures
- [ ] Adding textures while Minecraft runs
- [ ] Removing textures
- [ ] Invalid PNGs
- [ ] Texture persistence
- [ ] Independent texture profiles
- [ ] Resource reloads
- [ ] Texture memory cleanup

USER INTERFACE

- [ ] Button overlap detection
- [ ] Different GUI scales
- [ ] 1280x720
- [ ] 1366x768- 1920x1080
- [ ] 2560x1440
- [ ] 4K scaling
- [ ] Transparency settings
- [ ] Theme persistence
- [ ] Invalid theme recovery

MOD MANAGER

- [ ] Modrinth search
- [ ] CurseForge search when credentials are available
- [ ] Compatible file filtering
- [ ] Incompatible mod rejection
- [ ] Dependency downloading
- [ ] Mod installation
- [ ] Mod updates
- [ ] Mod disabling
- [ ] Mod removal
- [ ] Duplicate detection
- [ ] Hash verification
- [ ] Download interruption
- [ ] Rollback
- [ ] Missing dependency recovery
- [ ] Actual Fabric runtime verification

LAUNCHER

- [ ] Fresh installation
- [ ] Upgrade from 0.3.1
- [ ] Offline launch
- [ ] Online launch
- [ ] Missing Sodium
- [ ] Missing performance cache
- [ ] Simulated TLS failure
- [ ] Unreachable Modrinth
- [ ] Unreachable CurseForge
- [ ] Configuration preservation
- [ ] Account preservation
- [ ] Uninstallation
- [ ] Vanilla instance isolation

Launch Minecraft in automated testing and verify that the expected mod IDs appear in Fabric Loader's actual loaded mod list.

Do not consider a mod successfully integrated simply because its file exists.

==================================================
14. DEVELOPMENT PRIORITIES
==================================================

Work in this order:

Phase 1:
- [ ] Fix armor durability accuracy.
- [ ] Fix missing performance mods.
- [ ] Implement actual loaded mod detection.
- [ ] Integrate Mod Menu.

Phase 2:
- [ ] Implement the Modrinth browser.
- [ ] Implement one-click installation.
- [ ] Implement dependency resolution.
- [ ] Implement installed mod management.
- [ ] Integrate CurseForge where authorized.

Phase 3:
- [ ] Redesign Texture Studio.
- [ ] Add multiple texture thumbnails.
- [ ] Add folder monitoring.
- [ ] Add live texture switching.

Phase 4:
- [ ] Redesign in-game UI.
- [ ] Add appearance customization.
- [ ] Add theme editor.
- [ ] Improve HUD customization.

Phase 5:
- [ ] Improve launcher design.
- [ ] Add mod loadouts.
- [ ] Complete testing.
- [ ] Package installer.

==================================================
