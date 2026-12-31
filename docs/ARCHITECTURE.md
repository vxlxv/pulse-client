# Architecture

## Platform

This file describes the 1.8.9 client; the newer ones have their own sections.

Minecraft 1.8.9, Forge 11.15.1.2318, Java 8, MCP stable_22, Mixin 0.7.11 (shaded into the JAR). Built with Essential's Loom 0.10 on Gradle 8.8. 1.8.9 is the standard PvP version and Forge its best-supported loader.

## Packages (`dev.pulse.client`)

| Package | Responsibility |
|---|---|
| `PulseClient` | Entry point; access to shared services |
| `setting` | Typed settings and `SettingGroup`. No Minecraft dependency |
| `module` | `Module`, `ModuleManager`, `Category` |
| `config` | Profiles, server bindings, client-wide settings, migrations, crash-safe JSON files |
| `hud` | HUD element base classes, renderer, saved layouts |
| `render` | Shapes (one signed-distance shader), TrueType fonts, icons, palette |
| `ui`, `ui.screen` | Immediate-mode widgets, base screen, main menu, Pulse menu, HUD editor |
| `service` | Keybinds, notifications, session, privacy policy, background threads |
| `modules.*` | The features, one registrar per area |
| `modules.hosting` | The hosted server. `HostRunner` runs in the server's own process, everything else in the game |
| `mixin.*` | One Mixin config per area |
| `smoke` | In-client test driver, active only with `-Dpulse.smoke=true` |

## Decisions

- **Events:** Forge's event bus is the event system. `ModuleManager` subscribes a module only while it is enabled, so disabled modules cost nothing. Mixins are used only where Forge has no event.
- **Failure isolation:** a module that throws while enabling, or a HUD element that throws while drawing, is switched off with a notification.
- **Configuration:** changes mark the config dirty; it is saved 1.5 s after the last change and on exit. Files are written to a temp file and moved into place. Unreadable files are kept as `.broken`; a single invalid value falls back to its default.
- **UI:** immediate mode on a virtual canvas of at least 640x360 units, so screens look the same at every resolution and GUI scale. Fonts are rasterised at the physical pixel size.
- **HUD positions:** anchor plus offset, so layouts survive resolution changes.
- **Privacy:** everything identifying passes through `Privacy.get()`; Stream Mode installs the policy.
- **Hosted server:** Mojang's unchanged server in a process of its own, downloaded from Mojang and checked. `HostRunner` starts it and types `stop` when the game is gone, even after a crash, so no server is left behind.
- **Threads:** `Tasks.io()` (one, ordered) and `Tasks.network()` (two). Nothing else creates threads without cleaning up.

## The 1.21.11 client

`fabric/` is a separate project with the same packages and class names: Fabric Loader, Fabric API, Mojang mappings, Java 21. The two do not share source files, because 1.8.9 needs Java 8 and nearly every class outside `setting`, `config` and the pure logic touches the game. A fix in one usually belongs into the other too.

- **Events:** a small event bus of its own with the events the modules know; `event/GameEvents` feeds it from Fabric's callbacks, mixins do the rest.
- **Drawing:** the game collects the interface first and draws it later, so there are no direct OpenGL calls. Shapes in the world go through `render/WorldShapes`.
- **Light, sky and weather** act on the client's own copy of the environment attributes; the server's values stay untouched.

## The client for the newest Minecraft

`latest/` has no copy of the client. Its build takes the sources of `fabric/`, applies the renames in `renames.txt` (names that only changed in Minecraft), and replaces the files that also exist in `latest/src`. Mixins that are not listed in its own `pulse.core.mixins.json` are left out.

- **What differs a lot** between Minecraft versions sits in small classes of its own (`render/HurtOverlay`, `modules/visual/MotionBlurPass`, `smoke/SmokeGame`), so that `latest/` replaces little.
- **`MixinTargetsTest`** compares every mixin with the classes of the game and names each place that no longer fits. The test part `audit` does the same inside the running game.
- `gradle.properties` holds everything that belongs to one Minecraft version. [New Minecraft versions](NEW_VERSIONS.md) describes how it changes.

## Performance

Measured by `./smoke.sh release` (frame limit off, 854x480, superflat world, Intel HD 530): median frame time 6.7 ms with all modules off, 6.7 ms with the defaults, 8.1 ms with every module on. With OptiFine: 4.9, 4.8 and 6.2 ms. Differences below about 0.3 ms are noise.

1.21.11, measured by `./smoke.sh speed` in `fabric/` on the same computer, development client: about 5 ms with all modules off and with the defaults, 8.2 ms with every module on.

## Integrations

- **Spotify:** `SpotifyClient` (state, polling, commands) on `SpotifyApi` (HTTP, token refresh), `LoginListener` (loopback redirect) and `TokenStore` (DPAPI). Polls only while the HUD element or the page is visible.
- **Discord:** `DiscordConnection` runs on one worker and checks how much data is available before it reads. Windows serialises operations on a pipe handle, so a blocking read would also block writes and closing.
