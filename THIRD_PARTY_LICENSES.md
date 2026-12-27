# Dependencies

The Vortex Windows installer includes the unmodified Fabric API JAR with its upstream license. Vortex downloads the unmodified [Prism Launcher 12.0.0 Windows portable distribution](https://github.com/PrismLauncher/PrismLauncher/releases/tag/12.0.0) at first use. Prism is a separate GPL-3.0-only application. [Source and license](https://github.com/PrismLauncher/PrismLauncher/tree/12.0.0). Prism manages Fabric Loader, Java and Minecraft. No Minecraft assets or game binaries are included.

- [Fabric Loader](https://github.com/FabricMC/fabric-loader), [Fabric API](https://github.com/FabricMC/fabric) and [Loom](https://github.com/FabricMC/fabric-loom) use Apache-2.0.
- [Yarn](https://github.com/FabricMC/yarn) mappings use CC0-1.0.
- Gson is provided by the game. [Gson](https://github.com/google/gson) is Apache-2.0.
- JUnit Jupiter is test-only under EPL-2.0.
- Gradle is a build tool under Apache-2.0. [License](https://github.com/gradle/gradle/blob/master/LICENSE).
- The Windows compiler is [Inno Setup](https://jrsoftware.org/isinfo.php), subject to its own terms.

## Optional third-party downloads

Vortex fetches these releases directly from Modrinth on the user’s PC. The versions and SHA-512 digests are recorded in installer/performance.lock. Each project retains its own terms.

- [sodium mc1.21.11-0.8.15-fabric](https://modrinth.com/mod/sodium/version/YDluZZCl)
- [lithium mc1.21.11-0.21.4-fabric](https://modrinth.com/mod/lithium/version/Ow7wA0kG)
- [ferrite-core 8.2.0-fabric](https://modrinth.com/mod/ferrite-core/version/Ii0gP3D8)
- [immediatelyfast 1.14.4+1.21.11-fabric](https://modrinth.com/mod/immediatelyfast/version/H6kGSQ5g)
- [entityculling 1.12.3](https://modrinth.com/mod/entityculling/version/TEVSrwME)
- [dynamic-fps 3.11.6](https://modrinth.com/mod/dynamic-fps/version/Fab7e5Th)
- [cloth-config 21.11.169+fabric](https://modrinth.com/mod/cloth-config/version/H5PKdRcX)
- [moreculling 1.6.2](https://modrinth.com/mod/moreculling/version/wOzykoLV)
- [fastquit 3.1.3+mc1.21.11](https://modrinth.com/mod/fastquit/version/ip2tVKLp)
- [threadtweak 0.1.8](https://modrinth.com/mod/threadtweak/version/9t60vZ1h)

## 0.4 browser

The browser requests third-party releases directly from Modrinth or CurseForge. Individual projects retain their own licenses. [Mod Menu](https://modrinth.com/mod/modmenu) is optional and is not included in the installer.
