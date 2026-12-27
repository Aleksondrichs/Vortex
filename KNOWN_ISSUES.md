# Preview limitations

- The mod browser is an initial implementation. Third-party mods execute code. Review the files and authors before approving. Matching release metadata does not guarantee compatibility. Required dependencies are followed, but existing dependency versions, conflicts, server-only classification on CurseForge and custom metadata need further testing. Managed performance mods must be selected via presets.
- No end-to-end live CurseForge test, real account login, full game session, world-specific wear comparison, resolution matrix or FPS benchmark yet. Offline launch tests use a process handoff callback.
- Mod Menu is optional via the browser. Last runtime is a historical snapshot, not an active-process monitor. A failed launch before Fabric startup can leave an older report.
- No complete update manager, loadout editor, bulk tools, download queue, reinstall history or automatic conflict repair. The browser checks a limited first page of releases. Do not edit files with Minecraft running.
- Style controls are partial. Full sidebar, global theme designer, typography, per-widget styles, animated textures and model-specific overrides remain open. Previewing a PNG applies it. Replaced files with the same name require Refresh.
- HUD damage values are from synchronized equipment. Mending and Unbreaking are not simulated. Individual armor positioning, advanced layouts and durability sounds remain open.
