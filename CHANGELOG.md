# Vortex 0.4.0 preview

- Armor wear now uses the exact remaining/max ratio for the warning and bar. The PvP button cycles 0, 1, 2 and 3 decimals and remaining/max. New profiles use two decimals.
- Added a searchable item picker with item icons and a paged PNG browser with thumbnails. It checks for added or removed files while open. Refresh re-reads edited files. Clicking an image applies it to the active slot.
- Added a Style tab with separate panel and HUD background alpha, panel and accent RGB controls, three color presets and reset.
- Fabric records loaded IDs, names and versions at client startup. The desktop Mods window separates this dated report from current installed files.
- Added native Modrinth search, stable version and loader filtering, a Mod Menu shortcut, and optional session-key CurseForge search. Downloads use provider file hashes, required dependency review, staging and rollback of newly installed files on a failed move. Restart toggles are available for unmanaged JARs.
- Added startup checks for the two new screens, all ten performance package IDs, fractional durability and multiple PNGs. The Windows integration check requests current Mod Menu metadata. The development launcher captures two screens under Xvfb.
- Preserved the managed Prism backend, isolated Vanilla option, TLS defaults and offline fallback for missing extras.
