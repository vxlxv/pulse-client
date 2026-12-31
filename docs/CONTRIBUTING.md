# Contributing

The binding rules for code are in [AGENTS.md](../AGENTS.md); they apply to people too.

1. Work on a branch, within one area.
2. New feature: subclass `Module`, `HudModule` or `TextHudModule` and register it in the area's registrar. The menu, keybinds, persistence and HUD editor then work without further code.
3. Changing the stored format of settings: append a step to `ConfigMigrations`.
4. Before merging: `./gradlew build`, `./smoke.sh` and `./smoke.sh release`. Look at the screenshots. For the newer versions the same in `fabric/` and `latest/`: `./gradlew build` and `./smoke.sh`.
5. Update `docs/FEATURES.md`. `[x]` means implemented **and** tested in the game.
