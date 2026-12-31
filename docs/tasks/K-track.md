# Task K: Tracking modules

**Owned files:** in both `src/` (1.8.9) and `fabric/src/` (1.21.11): `main/java/dev/pulse/client/modules/track/**` and `test/java/dev/pulse/client/modules/track/**`. Nothing else, no mixins. `TrackModules` is given and already called; register your modules there. Read `AGENTS.md` first and follow all of it, especially the quality bar.

**Objective.** The same 9 HUD modules in both clients, `Category.HUD`, off by default, with the `HudModule`/`TextHudModule` constructors **without** position. Read-only: no packets, no input, no web requests. Same ids, names, descriptions, settings and looks in both. Look at `modules/info/*`, `modules/hud/NetGraph.java`, `modules/hud/CpsCounter.java` and `modules/hud/PotionHud.java` in each tree for the style and for how the two differ. Classes without Minecraft imports must be byte-identical in both trees.

1. `play_time` Play Time (icon `calendar-days`): time in worlds and on servers today and in total, across restarts. Kept in `play-time.json` below `PulseClient.config().root()` with `JsonFiles`, at most the last 30 days plus the total; written once a minute on `Tasks.io()` and in `onDisable()`. A new day starts at local midnight, also while playing. Time in menus without a world and while the single-player game is paused does not count. Counts only while enabled; say so in the description.
2. `distance_travelled` Distance Travelled (`footprints`): blocks moved this session, split into on foot, in the air or gliding/flying, swimming, riding; each line can be hidden, plus the sum. Teleports (more than 10 blocks in one tick) and changing worlds do not count. Shown as m below 1000, otherwise km with two decimals.
3. `death_counter` Death Counter (`skull`): deaths this session and time survived since the last one. One death counts once, although the death screen lasts many ticks and respawning replaces the player object.
4. `cps_graph` CPS Graph (`chart-line`): left and right clicks per second over the last 5 to 30 seconds as a drawn line or bars, two `ColorSetting`s, with the highest value of the shown time. Reuse the click events the CPS counter uses; do not change it.
5. `speed_graph` Speed Graph (`activity`): horizontal speed in blocks per second over the last 5 to 30 seconds as a drawn graph with current and highest value. Teleports do not spike it.
6. `spawn_compass` Spawn Compass (`compass`): an arrow that turns to the world spawn relative to where you look, with the distance; only in dimensions that have one (Overworld), otherwise hidden. Hidden when `Privacy.get().hideCoordinates()`.
7. `portal_coordinates` Portal Coordinates (`flame-kindling`): in the Overworld the matching Nether position (x and z divided by 8, floored), in the Nether the matching Overworld position (times 8). Hidden elsewhere and when coordinates are hidden.
8. `enchantment_display` Enchantment Display (`book-open`): enchantments of the held item with levels as Roman numerals (plain number above 10), curses in `Theme.DANGER`; option to show the item icon; hidden without enchantments.
9. `countdown` Countdown (`hourglass`): counts down from a chosen time (minutes 0 to 180, seconds 0 to 59) with a bar. While enabled its key starts, pauses and, once finished, resets it (`onBindPressed`, as `Stopwatch` does). At zero one notification and one sound only the player hears. Independent of the frame rate; changing the time resets it.

**Tests.** JUnit 5 in both trees for everything that is logic: midnight, teleports, death counted once, Nether division for negative numbers, Roman numerals, angle wrap, pausing the countdown, graph windows. Move such logic into small package-private classes.

**Build and test.** 1.8.9: `.\agent-build.cmd test`. 1.21.11: from `fabric/` with `JAVA_HOME` set to the JDK 21 below `%USERPROFILE%\.jdks`: `.\gradlew.bat test --offline --console=plain`. One build at a time.

**Acceptance.** Both builds pass; every item above is present in both trees. Write the report from AGENTS.md to `REPORT-K.md` in the worktree root.
