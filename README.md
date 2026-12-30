# Pulse Client

A modern, fair-play client for **Minecraft 1.8.9**: customisable HUD, visual tweaks, quality-of-life tools, friends, and optional Spotify and Discord integrations. Built on Forge, so it runs alongside other Forge mods.

## Install

**[Download the setup for Windows](https://github.com/vxlxv/pulse-client/releases/latest/download/PulseClientSetup.exe)**, run it and press Play. It downloads Java, Minecraft 1.8.9, Forge and the client. You need an account that owns Minecraft: Java Edition and the official Minecraft Launcher, where you sign in.

Prefer your own Forge installation? Take the JAR from the [latest release](https://github.com/vxlxv/pulse-client/releases/latest), see [Installing](docs/INSTALL.md). Press **Right Shift** in game to open the menu.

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

## More

[Installing](docs/INSTALL.md) · [Changelog](CHANGELOG.md) · [Dependencies](docs/DEPENDENCIES.md) · [Features and status](docs/FEATURES.md) · [Launcher](docs/LAUNCHER.md) · [Architecture](docs/ARCHITECTURE.md) · [Roadmap](docs/ROADMAP.md) · [Contributing](docs/CONTRIBUTING.md) · [Work split](docs/WORK_SPLIT.md)

Pulse Client is not affiliated with Mojang or Microsoft. Bundled: Inter (SIL OFL 1.1), Lucide icons (ISC), SpongePowered Mixin (MIT).
