# Pulse Client

A modern, fair-play client for **Minecraft 1.8.9**: customisable HUD, visual tweaks, quality-of-life tools, friends, and optional Spotify and Discord integrations. Built on Forge, so it runs alongside other Forge mods.

## Install

1. Install [Forge 1.8.9 (11.15.1.2318)](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.8.9.html) with the normal Minecraft launcher.
2. Copy `pulse-client-<version>.jar` into `.minecraft/mods`.
3. Start the Forge profile. Press **Right Shift** in game to open the menu.

Settings are stored in `.minecraft/pulse`.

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

[Installing](docs/INSTALL.md) · [Changelog](CHANGELOG.md) · [Dependencies](docs/DEPENDENCIES.md) · [Features and status](docs/FEATURES.md) · [Architecture](docs/ARCHITECTURE.md) · [Roadmap](docs/ROADMAP.md) · [Contributing](docs/CONTRIBUTING.md) · [Work split](docs/WORK_SPLIT.md)

Pulse Client is not affiliated with Mojang or Microsoft. Bundled: Inter (SIL OFL 1.1), Lucide icons (ISC), SpongePowered Mixin (MIT).
