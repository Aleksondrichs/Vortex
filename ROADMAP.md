# Vortex implementation state

Read [INSTALL.md](INSTALL.md) for running the Fabric preview. See [FEATURES.md](FEATURES.md) for individual requirements. Checkmarks refer to tests or directly checked build outputs. Tildes denote partial coverage.

| Milestone | State | Next concrete check |
| --- | --- | --- |
| 1 · Fabric core | Partial | Launch an actual world, press Right Shift, move HUD, exercise five slots and verify persistence after exit. |
| 2 · Combat visuals | Partial | Visually check both hands, per-item transforms, damage alpha, reticle and glints. Add independent arm transforms and swing curves. |
| 3 · Texture Studio | Partial | Test diamond_sword PNG, switching slots and disk reload in game. Extend to nonstandard model paths, picker, preview and pixel editing. |
| 4 · Modules | Partial | Add a module registry, favorites and search. Split counters into independent anchors. |
| 5 · Performance | Partial | Profile with and without Vortex on the same instance and world. |
| 6 · Standalone launcher | Partial | Native Windows C# UI and portable Prism backend. Test a real licensed online launch and cached offline world on the same PC. No user login required for installer upgrades. |
| 7 · Local connections | Partial | Test saved addresses with two clients. LAN shortcut has vanilla trust boundaries. Design device pairing before presence and messaging. |
| 8 · Other modules | Pending | Inventory, audio, replay and optional network-specific tools. |
| 9 · Packaging | Partial | Clean VM install, upgrade, removal and standalone dependency handling. |

## Guardrails for continuation
Keep the game folder separate. Never stage game files, tokens, local addresses or imported art. Preserve the existing README introduction. Keep the mod usable independently of the launcher. Settings outside Vortex remain global. No remote service is required for the local address book.

## Verified checkpoint · [Build 6](https://github.com/Aleksondrichs/Vortex/actions/runs/52042448941)

Commit ed8dbe88d336481bc411af0b6daa51a0e01beb2b supersedes the broken startup in build 5. All three jobs passed. The Fabric package built, five profile and texture tests passed, Minecraft reached AccessibilityOnboardingScreen on a Linux virtual display and exited on request. The runner lacked a sound device. A disposable Windows install verified JAR identity and removal while preserving an unrelated file. The Windows test did not launch the game.

Next session should exercise a world and verify the controls visually, including replacement textures and glint after profile changes. No two-client LAN test, signed standalone launcher, FPS measurement or on-device verification yet. Run all three jobs again after code changes.

## Windows launcher 0.2 · [Installer build](https://github.com/Aleksondrichs/Vortex/actions/runs/52121013807)

The native desktop app and new installer supersede the earlier mod-only installer. Verified the launcher GUI by rendering it locally, saved a RAM value and checked offline command generation. The Windows job exercised the setup executable, downloaded and checked the portable engine, ran its version command, reinstalled and removed the app with sentinel data preserved. No account data was used in CI. A signed-in game launch and offline re-launch still need a real account. The separate Linux smoke test exercises the Fabric mod only.

## Vortex 0.3 · [Verified build](https://github.com/Aleksondrichs/Vortex/actions/runs/52125063749)

The Windows installer, core tests and two Minecraft startup jobs passed. In both Base and Performance, the test opened Slots, Hands, Colors, HUD, PvP and Item PNGs for five ticks each and checked the widget rectangles. The Windows job exercised downloads, SHA-512 validation, cached preset switching, the isolated vanilla manifest, reinstall and removal. Excluded Sodium Extra due to loader requirements and BadOptimizations after startup failure. Prior trial builds should not be used.

Next, measure FPS and frame time on the same world with each preset, test item replacement and wear in-world, verify HUD dragging across UI scales, and join a server using the separate vanilla profile. No server-wide compatibility or FPS guarantee.

## 0.3.1 · Launcher reliability

Configure Windows TLS defaults before the engine fast path. Do not fetch optional extras offline. Use the existing verified JAR or cached copy, skip unavailable dependencies and retry on future online starts. The launch regression harness substitutes a process handoff callback and simulates missing Sodium, a secure-channel failure, a slow CDN and a damaged managed JAR. The separate Windows installer test runs the actual downloader in a second process after Prism is installed. A live signed-in world launch remains a user-device test.

## 0.4 development branch

See CHANGELOG.md for delivered changes and KNOWN_ISSUES.md for remaining work. Prioritize live mod installation tests, dependency conflict checks and a world-based armor test before broadening the UI.
