# Task A: HUD information modules

**Objective.** Implement 20 HUD modules in `modules/hud`:
1. `keystrokes` WASD, space, LMB/RMB with optional CPS on the mouse keys; pressed state animates; colours configurable.
2. `ping` latency from the player's NetworkPlayerInfo, coloured by quality; "Singleplayer" shows as 0 ms or hides.
3. `coordinates` XYZ, optional chunk position and decimals; hidden when `Privacy.get().hideCoordinates()`.
4. `direction` compass strip with N/NE/E... plus degrees; text mode as an option.
5. `biome` 6. `clock` in-game time (12/24 h) with optional real time.
7. `armor_hud` item icons with durability as number, percent or bar; horizontal/vertical; optional held item.
8. `potion_hud` icon, name, level, remaining time; blinks when about to expire; option to hide the vanilla inventory shift is out of scope.
9. `held_durability` 10. `speedometer` blocks/s horizontally, smoothed.
11. `frametime_graph` real frame times measured per RenderTickEvent, with average and 1% low.
12. `memory` 13. `entity_counter` total/players/mobs/items nearby (cache, recount at most 4 times a second).
14. `render_info` loaded/visible chunks, render distance, rendered entities.
15. `session_timer` from `PulseClient.session()`. 16. `stopwatch` start/stop with the module bind, lap and reset with two extra KeySettings; last laps shown.
17. `keybind_overlay` enabled modules that have a bind. 18. `item_cooldown`: 1.8.9 has no cooldown mechanic, so show the use progress of the held item (eating, bow draw) and optional, clearly labelled client-side timers after ender pearl or golden apple use with a configurable length.
19. `item_counter` counts of the held stack plus configurable presets (arrows, golden apples, pearls, potions, blocks) with icons.
20. `entity_info` name, health and distance of the entity under the vanilla crosshair (`mc.objectMouseOver`, vanilla reach only); never reveals invisible entities; names via Privacy.

**Dependencies.** Core framework only.
**May modify.** `src/main/java/dev/pulse/client/modules/hud/**`, `src/test/java/dev/pulse/client/modules/hud/**`.
**Must not modify.** Everything else.
**Interfaces.** `HudModule`, `TextHudModule`, `RollingStats`, `ClickCounter`, `Privacy`.
**Acceptance.** All 20 registered, no per-frame allocation-heavy scans, correct GL state after drawing item icons (lighting, depth, colour, blend restored), sensible non-overlapping default positions around the screen edges.
**Tests.** Pure logic: formatting of time, direction maths, 1% low, stopwatch, counters.
