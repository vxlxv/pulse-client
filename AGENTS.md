# Rules for agents working on Pulse Client

Minecraft 1.8.9, Forge 11.15.1.2318, MCP stable_22 names, Mixin 0.7.11, **Java 8** (no `var`, `List.of`, `HttpClient`, `String.isBlank`).

- `fabric/` is the 1.21.11 client: Java 21, Mojang names, sources in `../mcsrc-1.21.11`, own `gradlew`. `latest/` is the newest Minecraft (Java 25) and compiles the same sources through `renames.txt`; see docs/ARCHITECTURE.md. The rules below apply there too.
- Decompiled Minecraft and Forge sources: `../mcsrc` beside the worktree. Check every signature there instead of guessing.
- Compile with `.\agent-build.cmd compileJava`, test with `.\agent-build.cmd test`. Each takes about a minute; allow 5. Run one build at a time. Do not launch the game; the lead runs the smoke test.
- Touch only the files your task owns. If you need a change elsewhere, describe it in your report. Do not commit; the lead commits.
- No fake features, no TODOs, no placeholder UI. If something is impossible on 1.8.9, implement the honest nearest behaviour and say so.
- Fair play: no combat automation, reach, velocity, x-ray, crafted or suppressed packets. Inventory actions go through `mc.playerController.windowClick` at human pace. Anything automated has an "Allow in multiplayer" setting that defaults to off.

## Quality bar

An earlier delivery was rejected for these reasons, so check your work against them:

- Every item and option in the brief is mandatory. "Remaining incomplete" in the report means you are not finished: keep going.
- Graphics mean graphics. A keystrokes display is drawn as keys, a graph as a graph, an item as its icon. Do not substitute text.
- One top-level class per file, one statement per line, 4 spaces, lines up to about 150 characters, imports instead of qualified names. Follow the style of `modules/hud/ArmorHud.java` and `modules/hud/Keystrokes.java`.
- No statics that tie two modules together, no helper classes that only forward calls.

## Framework

Read these first: `module/Module.java`, `hud/HudModule.java`, `hud/TextHudModule.java`, `modules/hud/FpsCounter.java`, `modules/hud/CpsCounter.java`, `ui/Ui.java`, `ui/MenuPage.java`, `ui/screen/ModsPage.java`, `PulseClient.java`, `service/*`.

- Subclass `Module` or `HudModule`/`TextHudModule`; declare settings as `public final` or `private final` fields with `add(new XSetting(...))`. Register in your area's `XModules.register`.
- Enabled modules are on the Forge bus automatically. Never register yourself. Undo everything in `onDisable()`.
- Ids are snake_case and permanent. Descriptions are one plain sentence. Icons are Lucide names; verify each exists in `src/main/resources/assets/pulse/fonts/lucide.json`.
- Colours come from `render/Theme`; drawing goes through `render/Render2D` and `render/Fonts`. A HUD element draws at (0,0) in its own unscaled units and must have sample content when `preview` is true. `width`, `height` and `draw` may run while `mc.thePlayer` is null.
- HUD default positions must not overlap those of other elements in your task. Default-on is reserved for things most players want.
- Mixins: put the class in your area's `mixin/<area>` package and list it in `mixins.pulse.<area>.json`. Prefer Forge events when they suffice. Prefix handlers with `pulse$`. Use small `@Inject`/`@ModifyArg`/`@Redirect`, never `@Overwrite`. A mixin must do nothing while its module is disabled: check via a static `isActive()`-style accessor that tolerates the client not being initialised yet.
- Network, IPC and disk work runs on `Tasks.network()` or `Tasks.io()`; return to the game with `Tasks.onMainThread`. Polling stops in `onDisable()`.
- Anything identifying (names, addresses, coordinates, music) goes through `Privacy.get()` before it is drawn.
- Extra data files live under `PulseClient.config().root()` and use `JsonFiles` (atomic, corruption-safe).
- Keep logic that does not need Minecraft in small package-private classes and unit-test it with JUnit 5.

## Report

End with: files changed, how each feature works, what you tested and the actual result, known limitations, and any change you need outside your files.
