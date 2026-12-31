# New Minecraft versions

The workflow [New Minecraft version](../.github/workflows/new-minecraft.yml) runs on GitHub twice a day:

1. It asks Mojang for the newest release. If that is not newer than the one in `latest/gradle.properties`, it ends.
2. It waits until Fabric and Fabric API support the version, usually a few hours to days.
3. `launcher/scripts/new-version.js` enters the new version, builds the client, and runs the unit tests. One of them compares every place where Pulse hooks into the game.
4. It starts the game without a screen and runs the whole test in it: every module is switched on and off, settings are saved, fights, inventory, the hosted server.
5. **Only if everything passes**, it adds the client and a new `versions.json` to the latest release and updates the website. Launchers show the version at their next start.
6. Otherwise nothing is published. The workflow opens an issue with the places that no longer fit, and players keep the version before.

Small updates often change nothing Pulse needs. Large ones rename or rebuild parts of the game; then somebody has to adapt `latest/` first. The tests see crashes and features that stop working, but not every wrong colour, so look at the pictures of the run after a new version.

## Adapting by hand

1. `node launcher/scripts/new-version.js`
2. In `latest/`: `./gradlew build`. Enter new names in `renames.txt`; put a class into `latest/src` only if more than names changed.
3. `./smoke.sh audit`, then `./smoke.sh hud world fight` and `./smoke.sh host`. Look at the pictures.
4. Push to `dev`; the same workflow tests it without publishing. After merging into `main`, make a [release](LAUNCHER.md#releasing).

GitHub stops scheduled workflows in repositories without any activity for 60 days and sends a mail; one click under Actions switches them on again.
