# Changelog

## 1.6.0 (2027-01-01)

- **30 new modules**, 200 in total, for all three Minecraft versions
  - For building: circle guide, grid and mirror guide
  - Effects only you see: motion trail, landing ring, ambient particles, level effect, speed lines and colour filter
  - Displays: notes, sleep timer, daylight bar, height meter, jump counter, hit accuracy, health log, air timer, game information and watermark
  - Alerts: private messages, full inventory, low stack, nightfall, slow connection and an alarm clock
  - Chat: emotes such as :heart:, a quick message on a key, and no more join messages
  - Also a hotbar style with the key of each slot, and quieter sound while you use another window

## 1.5.0 (2026-12-31)

- **30 new modules**, 170 in total, for all three Minecraft versions: ruler, breadcrumbs, light overlay, item labels, particle aura, kill effect, rarity colours, durability numbers, night light, cinema bars, chat calculator, mentions, play time, CPS and speed graphs, spawn compass, countdown and more. All are listed in docs/FEATURES.md
- **One accent colour for everything:** choose it in the launcher or in the client, the other one follows. The launcher icon, in its window and on the desktop and start menu shortcuts, takes the colour too
- Fixed on 1.21.11 and 26.4.1: the setting that limits the FPS in the background had no effect

## 1.4.0 (2026-12-31)

- **Minecraft 26.4.1**, the newest version, with all 140 modules. The launcher marks it "(newest)" and chooses it for new players
- **Library** in the launcher: mods, texture packs and shaders from Modrinth for your version, with categories and sorting, installed with one click
- **New Minecraft versions by themselves:** every new version is built and tested automatically and appears in the launcher when all tests pass. Your settings, worlds and mods are taken over, the old version stays
- **Accent colour:** eight colour pairs or your own two colours, for the client (Settings > Interface) and for the launcher. HUD labels and other colours you have not changed follow it. The default is the look you know
- **Website** with the library: https://vxlxv.github.io/pulse-client/

## 1.3.0 (2026-12-31)

- **Cosmetics:** a new tab with 12 capes and 12 bandanas, all free. Bandanas are worn on the forehead or over the mouth. Other players cannot see them
- **Your own server:** the Servers tab hosts a Minecraft server on your computer. Invite players, use the console, and make it public with one button if your router supports UPnP. See docs/HOSTING.md
- Fixed on 1.8.9: joining a favourite server from a single-player world could freeze the game
- The launcher's own start of 1.8.9 closes the Log4Shell hole with Mojang's filter

## 1.2.0 (2026-12-30)

- **Minecraft 1.21.11** on Fabric, with all 139 modules, the same menus and automatic updates. Works with Sodium and Iris
- The launcher lets you choose between 1.8.9 and 1.21.11. Each has its own worlds, settings and mods, and the mod search follows the choice
- New for 1.21.11: the crosshair can show the attack cooldown. What differs between the versions is listed in docs/FEATURES.md

## 1.1.0 (2026-12-30)

- The launcher updates itself and the client when it starts. Launcher 1.0.0 cannot do this yet: run the new setup once
- The client also updates itself without the launcher, when the game closes. Can be switched off in the settings
- 50 new modules, 139 in total: block outline, time changer, capes, TNT timer, chunk borders, inventory search, drop protection, alerts, server TPS and many information displays
- New HUD elements look for a free place when you switch them on

## 1.0.0 (2026-12-30)

- Launcher with setup file: installs Java, Minecraft 1.8.9, Forge and Pulse, manages mods and keeps the client up to date
- 32 new modules: combat displays, 1.7 animations, item physics, motion blur, freelook, net graph and overlays for BedWars, SkyWars, UHC and Duels. 89 in total
- Statistics page for minigames, counted locally
- Spotify and Discord work without application IDs of your own

## 0.9.0 (2026-12-29)

First release, for Minecraft 1.8.9 with Forge.

- Main menu, mod menu with search, categories, favourites and recently used mods, HUD editor with saved layouts
- Profiles, server profiles, keybinds with conflict detection
- 57 modules and a friends list, see docs/FEATURES.md
- Optional Spotify and Discord integrations, which need your own application IDs
