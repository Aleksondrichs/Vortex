# Dependencies

The Vortex Windows installer includes the unmodified Fabric API JAR with its upstream license. Vortex downloads the unmodified [Prism Launcher 12.0.0 Windows portable distribution](https://github.com/PrismLauncher/PrismLauncher/releases/tag/12.0.0) at first use. Prism is a separate GPL-3.0-only application. [Source and license](https://github.com/PrismLauncher/PrismLauncher/tree/12.0.0). Prism manages Fabric Loader, Java and Minecraft. No Minecraft assets or game binaries are included.

- [Fabric Loader](https://github.com/FabricMC/fabric-loader), [Fabric API](https://github.com/FabricMC/fabric) and [Loom](https://github.com/FabricMC/fabric-loom) use Apache-2.0.
- [Yarn](https://github.com/FabricMC/yarn) mappings use CC0-1.0.
- Gson is provided by the game. [Gson](https://github.com/google/gson) is Apache-2.0.
- JUnit Jupiter is test-only under EPL-2.0.
- Gradle is a build tool under Apache-2.0. [License](https://github.com/gradle/gradle/blob/master/LICENSE).
- The Windows compiler is [Inno Setup](https://jrsoftware.org/isinfo.php), subject to its own terms.
