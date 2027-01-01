# Work split

Claude owns the architecture, reviews and integration. OpenAI Codex received five tasks, each with a brief and its own git worktree and branch. **No Codex code was merged**: what it delivered did not pass review, or was not finished.

| Task | Brief | Outcome |
|---|---|---|
| A HUD modules | [A-hud](tasks/A-hud.md) | Delivered. Rewritten by Claude |
| B Visual modules | [B-visual](tasks/B-visual.md) | Rejected: entity list read from chunk threads (crash risk), particle groups found by obfuscated class names, wrong damage tilt hook, nausea effect unchanged. Rewritten by Claude |
| C Gameplay | [C-gameplay](tasks/C-gameplay.md) | Unfinished, Codex usage limit reached. Written by Claude |
| D Social and chat | [D-social-chat](tasks/D-social-chat.md) | Delivered. Rewritten by Claude |
| E Integrations | [E-integrations](tasks/E-integrations.md) | Unfinished, Codex usage limit reached. The Discord part could hang, because it read and wrote one pipe from two threads. Written by Claude |

## 1.0

GitHub Copilot wrote the 13 minigame modules and their statistics page ([brief](tasks/F-minigames.md)), 13 of the 32 new modules. The first round was sent back with 16 points. The second was merged, after which Claude corrected the recognition of own purchases, teams without a bed, leaving and rejoining, forged chat lines and displays outside a game. Claude wrote the other 19 modules, the launcher and the setup.

## 1.1

GitHub Copilot wrote the 15 information modules ([brief](tasks/G-info.md)), 15 of the 50 new modules. In review Claude corrected the horse jump height, the Protection formula, the mount speed, blocks without an item, and rewrote Block Information. Claude wrote the other 35 modules and both updaters.

## 1.2

Claude wrote the 1.21.11 client and the version choice in the launcher. GitHub Copilot carried over the unit tests of the modules ([brief](tasks/H-fabric-tests.md)), 12 test classes with about 1100 lines. In review Claude removed two tests that checked nothing and corrected the inputs for fall damage, saturation and render statistics.

## 1.3

GitHub Copilot wrote the class that asks the router to forward a port, and its tests ([brief](tasks/I-port-mapper.md)). **It was not merged**, and Claude rewrote both: the search gave up before slow routers answer, one unusable network adapter ended it, and an error without a number counted as success. Claude wrote the cosmetics, the hosting and everything else. The delivered state is on the branch `copilot/i-port-mapper`.

## 1.4

GitHub Copilot wrote the website with its library ([brief](tasks/J-website.md)). Before merging, Claude cut the requests to Modrinth from one per card to one per download, fixed categories that mixed when changing tabs quickly, and updated the texts. Claude wrote the client for 26.4.1, the library in the launcher and the automatic support for new versions.

## 1.5

GitHub Copilot wrote the nine tracking modules ([brief](tasks/K-track.md)), 9 of the 30 new modules. In review Claude corrected the spawn compass, which pointed the wrong way, the graphs, which showed old values again after 30 seconds, the play time, which counted the time a computer slept and could fail on a damaged file, the death counter, which counted time in the main menu, a countdown of zero, and colours that did not follow the accent. Claude wrote the other 21 modules, the shared accent colour and the icon.

## 1.6

GitHub Copilot wrote nine more displays ([brief](tasks/L-extra.md)), 9 of the 30 new modules. In review Claude corrected the jump counter, which never counted a jump, the hit accuracy, which ignored every miss on newer versions, the air timer, which showed in shallow water, and the health log, which took joining a world for a change. Claude wrote the other 21 modules.

The delivered state of the Codex tasks is kept on the branches `codex/*`.

## Integration checklist, per task

1. Read the whole diff; confirm that only owned files changed.
2. Merge into `dev`, then `./gradlew build`.
3. `./smoke.sh` and `./smoke.sh release`: opens every screen, toggles every module in a real world, checks behaviour and persistence, takes screenshots.
4. Look at the screenshots and update `FEATURES.md`.
