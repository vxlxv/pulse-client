# Task F: Minigame modules

**Owned files:** `src/main/java/dev/pulse/client/modules/minigames/**`, `src/test/java/dev/pulse/client/modules/minigames/**`. Nothing else. Read `AGENTS.md` first and follow all of it.

**Objective.** 13 modules in `Category.MINIGAMES`, registered in `MinigameModules`. All off by default. They use only what the player's own client already shows: chat (`ClientChatReceivedEvent`, type 0 and 1), sidebar scoreboard, titles, opened containers, own actions. No packets, no automatic chat messages or commands, no web requests. In particular **no Hypixel API**: its policy forbids API keys in public mods. Stats are therefore counted locally from the player's own games, and the module descriptions must say so ("Counted from the games you play with Pulse").

1. `bedwars_overlay` BedWars Overlay: during a BedWars game, one row per team from the sidebar: colour, name, bed alive / destroyed / players left, own team marked, plus the player's own kills, final kills and beds this game. Drawn as a small panel with coloured markers, not as plain text lines.
2. `bedwars_generators` Generator Timer: countdown to the next diamond/emerald tier and events (tier II, III, bed destruction, sudden death) read from the sidebar's timer line; continue it smoothly between updates.
3. `bedwars_upgrades` Upgrade Tracker: team upgrades and traps bought ("<name> purchased <upgrade>" team messages), trap removed when it triggers. Draw item icons.
4. `bedwars_final_kills` Final Kill Counter: own final kills and per team totals this game ("FINAL KILL!").
5. `bedwars_stats` BedWars Stats: games, wins, losses, kills, deaths, final kills, final deaths, beds broken, current winstreak, K/D, FKDR, W/L. Setting: this session or all time. Setting to choose the lines shown.
6. `skywars_refill` SkyWars Refill Timer: countdown to the next chest refill from the sidebar's "Next Event" lines.
7. `chest_tracker` Chest Tracker: marks chests **the player has opened** in this game with a coloured outline (own `RenderWorldLastEvent`, depth test ON, never through walls, never unopened chests). Resets on refill and on world change. Works in any game; setting to restrict it to SkyWars. Look at `modules/visual/Hitboxes.java` for GL state handling.
8. `skywars_stats` SkyWars Stats: like 5, with games, wins, losses, kills, deaths, winstreak, K/D, W/L.
9. `uhc_overlay` UHC Overlay: players left, own kills, distance to the world border (`mc.theWorld.getWorldBorder()`), own height, golden apples and heads in the inventory.
10. `uhc_episodes` UHC Episode Timer: episode number and time left, configurable length (default 20 min), start detected from chat or by keybind.
11. `uhc_border` UHC Border Timer: from `WorldBorder` (`getTimeUntilTarget`, `getTargetSize`, `getDiameter`): shrinking or not, time left, current and final size; warning colour when the player is outside the target size.
12. `duels_winstreak` Duels Winstreak Tracker: current and best streak, optionally per duel mode (mode from the sidebar).
13. `duels_stats` Duels Stats: like 8.

**Architecture.** A single package-private `GameTracker` service, owned by the registrar, that detects the current game (sidebar title stripped of colour codes: BED WARS, SKYWARS, UHC, DUELS), parses chat into typed events and keeps per-game and stored totals. It must receive events while at least one of the modules is enabled; `modules/social` and `modules/chat` show how other areas share state. Parsing lives in classes without Minecraft imports, taking plain strings. The language is English Hypixel wording; keep the patterns in one table so other wordings can be added. A chat line written by a player ("[MVP+] Name: FINAL KILL!") must never count. Totals go to `minigame-stats.json` through `JsonFiles.writeLater`; one game counts once, even if modules are toggled during it or the player reconnects; leaving before the end counts as a loss only if the game had started. Offer a "Reset statistics" keybind-free way: a `BooleanSetting` that switches itself off again after resetting is not acceptable, so add one `MenuPage` "Statistics" (icon `trophy`, available while one of the modules is enabled) that shows totals for all games as cards and has a reset button that needs a second click to confirm.

**HUD defaults** in 640x360 units, must not overlap each other or existing elements. Free area: left column x 4..120 between y 190 and 250 is taken; use anchors centre-left (x 120..230, y 150..330) and centre-right (x 400..530, y 100..330).

**Tests.** Unit tests for every parser with realistic lines, including spoofed player messages, colour codes, the invisible characters Hypixel puts into sidebar lines, a complete game per mode, reconnect and double-win cases.

**Acceptance.** `cmd /c agent-build.cmd test` passes; every item above present. Write the report from AGENTS.md to `REPORT.md` in the worktree root.
