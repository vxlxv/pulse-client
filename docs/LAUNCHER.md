# Launcher

Electron app in `launcher/`, without runtime dependencies. `src/main.js` is the main process, `ui/` the window, which reaches the main process only through the calls in `src/preload.js`.

```
cd launcher
npm ci
npm test
npm start          # needs both client JARs: gradlew build here above and in ../fabric
npm run dist       # dist/PulseClientSetup.exe
```

`src/forge.js` and `src/fabric.js` describe the two Minecraft versions; `src/game.js` does the work for both. Libraries and assets are shared, while Java, worlds and mods are separate: `game` for 1.8.9, `game-1.21.11` for 1.21.11.

Everything downloaded is checked: Minecraft, its assets and its log settings against Mojang's checksums, Forge libraries against `src/forge-libraries.json` (written by `scripts/pin-forge.js`), Fabric libraries against `src/fabric-profile.json`, Fabric API, Java, mods and client updates against the checksums of their publishers.

## Signing in with Microsoft

Without `microsoftClientId` in `config.json`, Play opens the official Minecraft Launcher, where the player signs in. For a sign-in inside this launcher, its owner has to:

1. Register an application in the [Azure portal](https://portal.azure.com) under "App registrations", for personal Microsoft accounts, and allow public client flows.
2. Request access to the Minecraft API for its ID at https://aka.ms/mce-reviewappid. Until it is approved, Minecraft refuses the login.
3. Put the application (client) ID into `config.json` and build a new setup.

No secret is involved. The launcher shows a code to enter on Microsoft's page and never sees the password. Tokens are stored encrypted for the Windows user.

## Releasing

Raise `version` in `gradle.properties` and `fabric/gradle.properties`, build both JARs, and create a GitHub release with `pulse-client-<version>.jar`, `pulse-client-mc1.21.11-<version>.jar` and `PulseClientSetup.exe`. `scripts/prepare.js` gives the launcher the same version. When a launcher starts, it compares its version with the latest release. If that is newer, it downloads `PulseClientSetup.exe`, checks its checksum, installs it silently and starts again; otherwise it only updates the client. It waits while the game runs, tries each version once a day at most, and changes nothing without a connection.
