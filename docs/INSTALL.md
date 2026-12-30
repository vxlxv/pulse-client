# Installing Pulse Client

## With the setup file (Windows)

1. Download [PulseClientSetup.exe](https://github.com/vxlxv/pulse-client/releases/latest/download/PulseClientSetup.exe) and run it. The file is not signed, so Windows may warn about an unknown publisher: "More info", then "Run anyway".
2. Choose **1.8.9** or **1.21.11** and press **Play**. The launcher downloads Java, Minecraft, Forge or Fabric, and the client from their official sources and checks each file.
3. The Minecraft Launcher opens. Sign in with your Minecraft account, choose the installation **Pulse Client** (1.8.9) or **Pulse Client 1.21.11** and press Play. You need the [Minecraft Launcher](https://www.minecraft.net/download) and an account that owns Minecraft: Java Edition.

Other mods can be added on the Mods page of the launcher. Each version has its own worlds, settings and mods. Everything is in `%APPDATA%\PulseClient`; uninstalling the launcher keeps that folder.

## By hand, 1.8.9

1. Start Minecraft 1.8.9 once with the normal launcher, then close it.
2. Download the Forge **11.15.1.2318** installer for 1.8.9 from files.minecraftforge.net, run it and choose "Install client".
3. Copy `pulse-client-1.2.0.jar` into the `mods` folder of your Minecraft directory (`%APPDATA%\.minecraft\mods` on Windows). Create the folder if it is missing.
4. Choose the Forge profile in the launcher and press Play.

## By hand, 1.21.11

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) 0.20.1 or newer for 1.21.11.
2. Copy [Fabric API](https://modrinth.com/mod/fabric-api) for 1.21.11 and `pulse-client-mc1.21.11-1.2.0.jar` into the `mods` folder.
3. Choose the Fabric profile in the launcher and press Play.

**Right Shift** opens the Pulse menu in the game.

**Shaders and performance on 1.21.11:** Sodium and Iris work; search for them on the Mods page.

**OptiFine on 1.8.9:** HD U M5 works. Add it on the Mods page, or put it into the `mods` folder.

**Update:** automatic, both with the launcher and with your own installation, where a new version is installed when you close the game. Launcher 1.0.0 has to be replaced once by running the new setup.

**Problems:** in the launcher, Settings > Last game log, or `logs/fml-client-latest.log` (1.8.9) or `logs/latest.log` (1.21.11) in the game folder. A module that fails switches itself off and tells you.
