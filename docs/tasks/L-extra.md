# Task L: More displays

**Owned files:** in both `src/` (1.8.9) and `fabric/src/` (1.21.11): `main/java/dev/pulse/client/modules/extra/**` and `test/java/dev/pulse/client/modules/extra/**`. Nothing else, no mixins. `ExtraModules` is given and already called; register your modules there. Read `AGENTS.md` first and follow all of it, especially the quality bar.

**Objective.** The same 9 HUD modules in both clients, `Category.HUD`, off by default, with the `HudModule`/`TextHudModule` constructors **without** position. Read-only: no packets, no input, no web requests. Same ids, names, descriptions, settings and looks in both. Look at `modules/track/*` and `modules/info/*` in each tree for the style and for how the two differ. Classes without Minecraft imports must be byte-identical in both trees.

What had to be corrected last time, so check it yourself: colours come from `Theme.primary()`/`Theme.secondary()` or a `ColorSetting`, never from the constants `Theme.PURPLE`/`Theme.CYAN` (except as the default of a `ColorSetting`); no fully qualified class names in code, use imports; nothing counts while there is no world; a computer that slept is not a long tick; preview values are in the same format as real ones; no unused fields or methods; boundary values (0, empty, missing) behave sensibly.

1. `notes` Notes (icon `notebook-pen`, or an existing icon if the font lacks it): up to four lines of the player's own text, each a `TextSetting`; empty lines take no place; without any text it is hidden.
2. `sleep_timer` Sleep Timer (`bed`): time until beds can be used, as m:ss, or "Now" while they can. Clear weather: day time 12542 to 23459; rain: 12010 to 23991; thunder: always. Overworld only. Hidden if the server stopped the daylight cycle and it is not time to sleep (the day time did not change for 5 seconds).
3. `daylight_bar` Daylight Bar (`sun`): a horizontal bar for the whole Minecraft day with the night part darker, and a marker for now (sun by day, moon by night, drawn with `Render2D`). Overworld only.
4. `height_meter` Height Meter (`mountain`): a vertical bar from the lowest to the highest build height of this dimension with a marker at the player's height, the number beside it and a line at sea level. Hidden when `Privacy.get().hideCoordinates()`.
5. `jump_counter` Jump Counter (`arrow-up`): own jumps in this session. A jump is leaving the ground upwards (upward speed of a jump) while the jump key is held; stepping up stairs, knockback, swimming, ladders and flying do not count.
6. `hit_accuracy` Hit Accuracy (`crosshair`): of the attack clicks in this session, how many hit an entity, as per cent and "hits / clicks". A click on a block counts as neither (mining). Uses the same events as `CpsCounter` and `AttackEntityEvent`; one click is at most one hit. Shows a dash before the first click. Counts clicks in the world only, not in screens.
7. `health_log` Health Log (`heart-pulse`): the last 3 to 8 changes of the own health in hearts, newest first, e.g. "-2.5" in `Theme.DANGER` and "+1" in `Theme.SUCCESS`; entries disappear after a chosen time (5 to 60 s). Absorption counts as health. Joining a world and respawning are not entries.
8. `air_timer` Air Timer (`waves`): remaining breath under water in seconds with a bar; hidden above water with full air and while water breathing makes it pointless. On 1.21.11 Respiration makes air last longer; say "at least" in the description instead of guessing.
9. `game_info` Game Information (`gamepad-2`): own game mode, difficulty and, on 1.21.11, whether it is hardcore; each line can be hidden.

**Tests.** JUnit 5 in both trees for everything that is logic: sleep times at the borders and across the end of the day, jump recognition, accuracy with more hits than clicks and zero clicks, health changes, height scale with negative heights, breath. Move such logic into small package-private classes.

**Build and test.** 1.8.9: `.\agent-build.cmd test`. 1.21.11: from `fabric/`: `.\gradlew.bat test --offline --console=plain`. One build at a time.

**Acceptance.** Both builds pass; every item above is present in both trees. Write the report from AGENTS.md to `REPORT-L.md` in the worktree root.
