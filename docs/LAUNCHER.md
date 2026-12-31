# Launcher

Electron app in `launcher/`, without runtime dependencies. `src/main.js` is the main process, `ui/` the window, which reaches the main process only through the calls in `src/preload.js`.

```
cd launcher
npm ci
npm test
npm start          # needs all client JARs: gradlew build here above, in ../fabric and in ../latest
npm run dist       # dist/PulseClientSetup.exe
```

`src/forge.js` describes 1.8.9. Every version with Fabric is a file in `src/versions/`, written by `scripts/describe.js`; `src/game.js` does the work for all. Libraries and assets are shared, while worlds, settings and mods are separate: `game` for 1.8.9, `game-<version>` for the others.

**New versions without a new launcher:** each release has a `versions.json` with the same descriptions and the client for each. At the start the launcher adds the versions it does not know. It only accepts the addresses of Mojang, Fabric, Modrinth and this project's releases, and only with checksums. Who plays the newest version stays on the newest version. When a version is started for the first time, `src/takeover.js` copies settings, packs, servers and worlds from the version before it and installs the same mods for it; the old version keeps everything.

**Library:** `src/library.js` finds mods, texture packs and shaders through Modrinth's official interface, for exactly the chosen version. It installs what a mod needs, and Iris with the first shader. `library.json` in the game folder remembers what came from where.

Everything downloaded is checked: Minecraft and its assets against Mojang's checksums, Forge libraries against `src/forge-libraries.json` (written by `scripts/pin-forge.js`), Fabric libraries and Fabric API against `src/versions/`, Java, mods and client updates against the checksums of their publishers.

## Signing in with Microsoft

Without `microsoftClientId` in `config.json`, Play opens the official Minecraft Launcher, where the player signs in. For a sign-in inside this launcher, its owner has to:

1. Register an application in the [Azure portal](https://portal.azure.com) under "App registrations", for personal Microsoft accounts, and allow public client flows.
2. Request access to the Minecraft API for its ID at https://aka.ms/mce-reviewappid. Until it is approved, Minecraft refuses the login.
3. Put the application (client) ID into `config.json` and build a new setup.

No secret is involved. The launcher shows a code to enter on Microsoft's page and never sees the password. Tokens are stored encrypted for the Windows user.

## Releasing

Raise `version` in `gradle.properties`, `fabric/gradle.properties` and `latest/gradle.properties`, and build all three JARs. `node scripts/release.js v<version> versions.json <versions.json of the last release>` writes the list of versions. Create a GitHub release with the JARs, `versions.json` and `PulseClientSetup.exe`. `scripts/prepare.js` gives the launcher the same version. When a launcher starts, it compares its version with the latest release. If that is newer, it downloads `PulseClientSetup.exe`, checks its checksum, installs it silently and starts again; otherwise it only updates the client. It waits while the game runs, tries each version once a day at most, and changes nothing without a connection.
