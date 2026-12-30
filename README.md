# Pulse Client

A modern, fair-play client for **Minecraft 1.8.9 and 1.21.11**: customisable HUD, visual tweaks, quality-of-life tools, free capes and bandanas, a server of your own for friends, and optional Spotify and Discord integrations. Built on Forge (1.8.9) and Fabric (1.21.11), so it runs alongside other mods, including Sodium and Iris.

## Install

**[Download the setup for Windows](https://github.com/vxlxv/pulse-client/releases/latest/download/PulseClientSetup.exe)**, run it, choose the version and press Play. It downloads Java, Minecraft, Forge or Fabric, and the client. You need an account that owns Minecraft: Java Edition and the official Minecraft Launcher, where you sign in.

Prefer your own Forge or Fabric installation? Take the JAR from the [latest release](https://github.com/vxlxv/pulse-client/releases/latest), see [Installing](docs/INSTALL.md). Press **Right Shift** in game to open the menu.

![Main menu](docs/images/main-menu.png)

Settings are stored in the `pulse` folder of the game folder.

## Build

Needs JDK 21 to run Gradle; the Java 8 toolchain is found or downloaded automatically.

```
./gradlew build          # JAR in build/libs, runs the unit tests
./gradlew playClient     # development client
./gradlew playRelease    # the built JAR on real, obfuscated Forge
./smoke.sh [release]     # automated in-client test
./gradlew releaseDir     # release folder in release/
```

The 1.21.11 client is a project of its own in `fabric/`:

```
cd fabric
./gradlew build          # JAR in fabric/build/libs, runs the unit tests
./gradlew runClient      # development client
./smoke.sh               # automated in-client test, results in fabric/build/smoke
```

## More

[Installing](docs/INSTALL.md) · [Changelog](CHANGELOG.md) · [Dependencies](docs/DEPENDENCIES.md) · [Features and status](docs/FEATURES.md) · [Hosting a server](docs/HOSTING.md) · [Launcher](docs/LAUNCHER.md) · [Architecture](docs/ARCHITECTURE.md) · [Roadmap](docs/ROADMAP.md) · [Contributing](docs/CONTRIBUTING.md) · [Work split](docs/WORK_SPLIT.md)

Pulse Client is not affiliated with Mojang or Microsoft. Bundled: Inter (SIL OFL 1.1), Lucide icons (ISC), SpongePowered Mixin (MIT).
