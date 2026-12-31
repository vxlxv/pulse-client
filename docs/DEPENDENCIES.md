# Dependencies

## Needed to play

| | 1.8.9 | 1.21.11 | 26.4.1 | Source |
|---|---|---|---|---|
| Mod loader | Forge 11.15.1.2318 | Fabric Loader 0.20.1 | Fabric Loader 0.20.1 | files.minecraftforge.net, fabricmc.net |
| Library | | Fabric API 0.141.7 | Fabric API 0.170.1 | modrinth.com |
| Java | 8 | 21 | 25 | Comes with the launcher |

## Inside the JAR

| | Version | Licence |
|---|---|---|
| SpongePowered Mixin (only 1.8.9) | 0.7.11-SNAPSHOT | MIT, `LICENSE.txt` |
| Inter | | SIL OFL 1.1, `assets/pulse/licenses/Inter-OFL.txt` |
| Lucide icons | | ISC, `assets/pulse/licenses/Lucide-ISC.txt` |

The hosted server is downloaded from Mojang when a player accepts the EULA. It is not part of Pulse.

Gson, Netty, Guava, log4j, LWJGL and JNA come with Minecraft and are not bundled.

## Only for building

Gradle 8.8 (wrapper), Essential Loom 0.10.0, Architectury Pack200 0.1.3, Shadow 8.1.1, MCP stable_22, Mixin annotation processor 0.8.5, JUnit 5. JDK 21 runs Gradle, JDK 8 compiles. For 1.21.11: Gradle 9.2.1, Fabric Loom 1.14.10, the official Mojang mappings, JDK 21. For the newest Minecraft: Gradle 9.9.4, Fabric Loom 1.20, JDK 25.

## Launcher

Electron 45.8.3 (MIT) is part of the setup file; electron-builder 26.18.0 (MIT) only builds it. The launcher downloads Eclipse Temurin JRE 8, 21 and 25, Minecraft, Forge, Fabric and Fabric API from their own servers; none of them is redistributed.
