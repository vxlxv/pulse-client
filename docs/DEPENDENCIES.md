# Dependencies

## Needed to play

| | Version | Source |
|---|---|---|
| Minecraft | 1.8.9 | Official launcher |
| Forge | 11.15.1.2318 | files.minecraftforge.net |
| Java | 8 | Comes with the launcher |

## Inside the JAR

| | Version | Licence |
|---|---|---|
| SpongePowered Mixin | 0.7.11-SNAPSHOT | MIT, `LICENSE.txt` |
| Inter | | SIL OFL 1.1, `assets/pulse/licenses/Inter-OFL.txt` |
| Lucide icons | | ISC, `assets/pulse/licenses/Lucide-ISC.txt` |

Gson, Netty, Guava, log4j, LWJGL and JNA come with Minecraft and are not bundled.

## Only for building

Gradle 8.8 (wrapper), Essential Loom 0.10.0, Architectury Pack200 0.1.3, Shadow 8.1.1, MCP stable_22, Mixin annotation processor 0.8.5, JUnit 5. JDK 21 runs Gradle, JDK 8 compiles.

## Launcher

Electron 45.8.3 (MIT) is part of the setup file; electron-builder 26.18.0 (MIT) only builds it. The launcher downloads Eclipse Temurin JRE 8, Minecraft and Forge from their own servers; none of them is redistributed.
