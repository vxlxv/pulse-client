# Work split

Claude owns architecture, `module`, `setting`, `config`, `render`, `ui`, `hud`, `service`, `mixin/core`, `modules/core`, the build, integration, reviews and the smoke test. Codex implements the tasks below, each in its own git worktree with the file ownership stated in its brief.

| Task | Brief | Branch | Status |
|---|---|---|---|
| A HUD modules | [A-hud](tasks/A-hud.md) | codex/a-hud | [/] |
| B Visual modules | [B-visual](tasks/B-visual.md) | codex/b-visual | [/] |
| C Gameplay | [C-gameplay](tasks/C-gameplay.md) | codex/c-gameplay | [/] |
| D Social and chat | [D-social-chat](tasks/D-social-chat.md) | codex/d-social | [/] |
| E Integrations | [E-integrations](tasks/E-integrations.md) | codex/e-integrations | [/] |

## Integration checklist, per task

1. Read the whole diff; confirm that only owned files changed.
2. Merge into `dev`, then `./gradlew build`.
3. `./smoke.sh`: opens every screen, toggles every module in a real world, checks persistence, takes screenshots.
4. Look at the screenshots and update `FEATURES.md`.
