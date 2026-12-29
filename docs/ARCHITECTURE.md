# Architecture

## Platform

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
| `mixin.*` | One Mixin config per area |
| `smoke` | In-client test driver, active only with `-Dpulse.smoke=true` |

## Decisions

- **Events:** Forge's event bus is the event system. `ModuleManager` subscribes a module only while it is enabled, so disabled modules cost nothing. Mixins are used only where Forge has no event.
- **Failure isolation:** a module that throws while enabling, or a HUD element that throws while drawing, is switched off with a notification.
- **Configuration:** changes mark the config dirty; it is saved 1.5 s after the last change and on exit. Files are written to a temp file and moved into place. Unreadable files are kept as `.broken`; a single invalid value falls back to its default.
- **UI:** immediate mode on a virtual canvas of at least 640x360 units, so screens look the same at every resolution and GUI scale. Fonts are rasterised at the physical pixel size.
- **HUD positions:** anchor plus offset, so layouts survive resolution changes.
- **Privacy:** everything identifying passes through `Privacy.get()`; Stream Mode installs the policy.
- **Threads:** `Tasks.io()` (one, ordered) and `Tasks.network()` (two). Nothing else creates threads without cleaning up.

## Porting to another Minecraft version

`setting`, `module`, `config` and most of `ui` do not depend on the game version. `render`, `hud`, `service`, the mixins and individual modules do. A port replaces those behind the same class names.
