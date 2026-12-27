# Vortex implementation state

Read [INSTALL.md](INSTALL.md) for running the Fabric preview. See [FEATURES.md](FEATURES.md) for individual requirements. Checkmarks refer to tests or directly checked build outputs. Tildes denote partial coverage.

| Milestone | State | Next concrete check |
| --- | --- | --- |
| 1 · Fabric core | Partial | Launch an actual world, press Right Shift, move HUD, exercise five slots and verify persistence after exit. |
| 2 · Combat visuals | Partial | Visually check both hands, per-item transforms, damage alpha, reticle and glints. Add independent arm transforms and swing curves. |
| 3 · Texture Studio | Partial | Test diamond_sword PNG, switching slots and disk reload in game. Extend to nonstandard model paths, picker, preview and pixel editing. |
| 4 · Modules | Partial | Add a module registry, favorites and search. Split counters into independent anchors. |
| 5 · Performance | Pending | Profile with and without Vortex on the same instance and world. |
| 6 · Standalone launcher | Pending | Bootstrap Rust/Tauri and register an authorized OAuth public client before account integration. |
| 7 · Local connections | Partial | Test saved addresses with two clients. LAN shortcut has vanilla trust boundaries. Design device pairing before presence and messaging. |
| 8 · Other modules | Pending | Inventory, audio, replay and optional network-specific tools. |
| 9 · Packaging | Partial | Clean VM install, upgrade, removal and standalone dependency handling. |

## Guardrails for continuation
Keep the game folder separate. Never stage game files, tokens, local addresses or imported art. Preserve the existing README introduction. Keep the mod usable independently of the launcher. Settings outside Vortex remain global. No remote service is required for the local address book.
