# Features

`[x]` implemented and tested in the game · `[/]` implemented, part of it not testable without a real server · `[!]` implemented, needs external access to be tested

## Core

| | Feature | What it does | Notes |
|---|---|---|---|
| [!] | Spotify | Shows what you are listening to and controls playback | Login, token refresh, errors and encrypted storage tested against a local stand-in for Spotify. Never tested with a real account: controls need Premium |
| [!] | Discord Rich Presence | Shows in Discord what you are playing | Protocol tested against a real Windows named pipe. Never tested with the Discord app: needs the app to be running |
| [x] | Auto Armor | Puts on better armour from your inventory | Off by default, and separately off in multiplayer |
| [x] | Hitboxes | Shows entity hitboxes at their real size, never through walls | Drawing only; size and reach are never changed |
| [x] | CPS Counter | Clicks per second for the left and right mouse button |  |
| [x] | FPS Counter | Frames per second, with optional average, minimum and maximum |  |
| [x] | Stream Mode | Hides names, addresses, coordinates and other private details while you stream or record | Name masking checked in game, address masking in unit tests |
| [x] | Friends | Local friends list with notes and colours. Online means "on your current server" and nothing else | Kept on this computer; there is no online service |

## Additional modules (50)

### HUD and information

| | Feature | What it does | Notes |
|---|---|---|---|
| [x] | Keystrokes | Shows your movement keys and mouse buttons as you press them |  |
| [/] | Ping Display | Network latency to the current server | Display tested; real latency needs a real server |
| [x] | Coordinates | Your X, Y and Z position |  |
| [x] | Direction Display | Compass with your current heading |  |
| [x] | Biome Display | The biome you are standing in |  |
| [x] | In-game Clock | The time of day in the current world |  |
| [x] | Armor Durability HUD | Your armour with its remaining durability |  |
| [x] | Potion Effects HUD | Active potion effects and their remaining time |  |
| [x] | Held Item Durability | How much is left of the tool or weapon in your hand |  |
| [x] | Speedometer | How fast you are moving |  |
| [x] | Item Counter | Totals of the held item and of items you choose |  |
| [x] | Item Cooldown Indicator | Bow draw and eating progress, plus personal pearl and apple timers |  |
| [x] | Entity Information | Name, health and distance of the entity you are looking at |  |
| [x] | Keybind Overlay | Lists your mod keybinds and which mods are on |  |
| [x] | Session Timer | How long you have been playing |  |
| [x] | Stopwatch | Stopwatch with laps; while enabled, the keybind starts and stops it |  |
| [x] | HUD Editor | Opens the HUD editor with its keybind to move, resize and restyle elements |  |
| [x] | UI Profiles | Switches to the next saved HUD layout with its keybind; save layouts in the HUD editor |  |

### Performance

| | Feature | What it does | Notes |
|---|---|---|---|
| [x] | Frametime Graph | Live graph of frame times with the average and 1% low FPS |  |
| [x] | Memory Monitor | How much of the game's memory is in use |  |
| [x] | Entity Counter | How many entities the server has loaded around you |  |
| [x] | Render Information | Chunks and entities being drawn, and the render distance |  |

### Visual

| | Feature | What it does | Notes |
|---|---|---|---|
| [x] | Crosshair | Replaces the crosshair with one you design yourself |  |
| [x] | Zoom | Hold a key to look closer | Default key C |
| [x] | Dynamic Lights | Torches and other glowing items light the area when held or dropped |  |
| [x] | Fullbright | Makes dark places bright |  |
| [x] | Particles | Reduces particles, or hides some kinds completely |  |
| [x] | Weather Visuals | Hides rain, snow, dark skies or lightning flashes |  |
| [x] | Low Fire | Lowers the flames that cover your view while burning |  |
| [x] | No Pumpkin Overlay | Removes the dark frame while wearing a pumpkin |  |
| [x] | Reduced Nausea | Weakens the wobbling view of nausea and portals |  |
| [x] | Damage Tilt | Changes how far the camera tilts when you are hurt |  |

### Chat and interface

| | Feature | What it does | Notes |
|---|---|---|---|
| [x] | Chat Tabs | Tabs below the open chat for player, system and direct messages, plus your own |  |
| [x] | Chat Timestamps | Shows when each chat message arrived |  |
| [x] | Chat Search | Search field below the open chat that filters earlier messages |  |
| [x] | Chat Copy and Export | Right click a message in the open chat to copy it, or save the whole history as a text file |  |
| [x] | Chat Styling | Background, colour, size and history length of the chat |  |
| [x] | Scoreboard Styling | Restyle, move, scale or hide the sidebar scoreboard |  |
| [x] | Boss Bar and Action Bar | Hide, move or scale the boss bar and the action bar |  |
| [x] | Tab List Enhancements | Numeric ping, highlighted friends and more players in the tab list | Tested with one player |
| [/] | Friend Join Notifications | Tells you when a friend joins or leaves the server you are on | Logic unit tested; not yet seen with a second real player |

### Quality of life

| | Feature | What it does | Notes |
|---|---|---|---|
| [x] | Toggle Sprint | Tap the sprint key once to keep sprinting |  |
| [x] | Toggle Sneak | Tap the sneak key once to keep sneaking |  |
| [x] | Auto Tool | Selects the fastest hotbar tool for the block you are mining | Off in multiplayer unless allowed |
| [x] | Inventory Sort | Press the key in a chest or your inventory to sort it | Default key R, off in multiplayer unless allowed |
| [/] | Auto Reconnect | Reconnects after a lost connection, but never after a ban | Countdown and ban detection tested; an actual reconnect needs a real server |
| [x] | Waypoints | Marks places in the world. Its key adds one where you stand |  |
| [x] | Screenshot Manager | Browse, copy and delete your screenshots in the Pulse menu |  |
| [x] | Resource Pack Profiles | Save resource pack combinations and switch between them |  |
| [/] | Server Favorites | Join your favourite servers from the Pulse menu | Page tested; ping and joining need a real server |

## Added in 1.0 (32)

### Combat

| | Feature | What it does | Notes |
|---|---|---|---|
| [x] | Reach Display | Distance to the target of your last attack; your reach stays unchanged | Only measures; reach is never changed |
| [x] | Combo Counter | Counts your hits in a row until you are hit yourself |  |
| [x] | Hit Sound | Plays a sound only you can hear when your attack does damage |  |
| [x] | Hit Marker | Marks the crosshair when your attack does damage |  |
| [x] | Hit Color | Changes the red colour of entities that were just hurt |  |
| [x] | Bow Charge Indicator | Shows how far your bow is drawn and when it is at full power |  |
| [x] | Rod Cast Indicator | Shows whether your fishing rod is cast, how far, and if it caught something |  |
| [x] | Projectile Trails | Draws a fading line behind flying arrows and thrown items |  |
| [x] | Freelook | Hold the key to look around yourself without turning | Default key Left Alt. Off in multiplayer unless allowed, because some servers forbid it |
| [x] | Snaplook | Hold the key to switch to third person, let go to switch back | Default key V |
| [x] | Damage Tint | Tints the edges of the screen when you are hurt or low on health |  |

### More visuals

| | Feature | What it does | Notes |
|---|---|---|---|
| [x] | 1.7 Animations | Brings back the look of 1.7: block hitting, red armour and smooth sneaking |  |
| [x] | Item Physics | Dropped items tumble as they fall and lie flat on the ground |  |
| [x] | 2D Items | Dropped items are flat pictures that face you; wins over Item Physics |  |
| [x] | Potion Highlight | Colours the slots of potions so you find the right one quickly |  |
| [x] | Motion Blur | Lets movements leave a soft trail |  |
| [x] | Custom Enchantment Glint | Changes the colour of the shimmer on enchanted items and armour |  |

### More information

| | Feature | What it does | Notes |
|---|---|---|---|
| [x] | Net Graph | Packets per second in both directions, your ping and pauses in the connection | Tested in singleplayer |
| [x] | Saturation HUD | Shows your hidden saturation, which decides when you get hungry |  |

### Minigames

| | Feature | What it does | Notes |
|---|---|---|---|
| [/] | BedWars Overlay | Shows BedWars team beds and players, with local game counters |  |
| [/] | Generator Timer | Counts down BedWars diamond and emerald tiers and game events | Next diamond, emerald and bed events from the sidebar |
| [/] | Upgrade Tracker | Tracks BedWars team upgrades and purchased traps with item icons |  |
| [/] | Final Kill Counter | Shows local BedWars final kills for you and each team |  |
| [/] | BedWars Stats | Counted from the games you play with Pulse |  |
| [/] | SkyWars Refill Timer | Counts down SkyWars chest refills from the sidebar |  |
| [x] | Chest Tracker | Marks chests that you open, never unopened chests or blocks through walls | Only chests you opened yourself, never through walls |
| [/] | SkyWars Stats | Counted from the games you play with Pulse |  |
| [/] | UHC Overlay | Shows UHC players, own kills, border distance, height and healing items |  |
| [/] | UHC Episode Timer | Shows UHC episode number and time left, started from chat or the keybind |  |
| [/] | UHC Border Timer | Shows UHC border size and shrink timing from WorldBorder |  |
| [/] | Duels Winstreak Tracker | Tracks local Duels winstreaks, optionally per mode |  |
| [/] | Duels Stats | Counted from the games you play with Pulse |  |

The minigame displays read the English sidebar and chat wording used by Hypixel. They were tested in the game against imitated sidebars and chat lines, not on a real server; other wording is not recognised. Statistics count only games played with Pulse, because Hypixel does not allow API keys in public mods. A game you leave counts as lost after three minutes or when you join the next one.

## Setting up the integrations

Both are optional and off by default.

**Spotify.** Enable the module, open Pulse menu > Spotify and sign in. The login happens in your browser (OAuth with PKCE), so Pulse never sees your password and needs no client secret. The refresh token is stored in `pulse/spotify.token`, encrypted for your Windows user. Pulse's Spotify app is in Spotify's development mode, which only admits accounts its owner has added. Everybody else can use an own app: create one at developer.spotify.com/dashboard, register the redirect URI `http://127.0.0.1:43821/callback`, and enter its client ID through "Use my own Spotify app".

**Discord.** Enable the module while the Discord app is running. The server address is shown only if you turn that on, and never in Stream Mode. Another application ID can be set to show another name.

## Known limits

- Stream Mode masks what the game draws as text. It cannot mask names inside images, resource packs or other programs.
- Encrypted storage exists only on Windows. Elsewhere the Spotify sign-in ends with the game.
- At 427x240 GUI units (854x480) the screen is too small for every HUD element at once.

## Deliberately not included

Aim assistance, KillAura, reach or knockback changes, X-ray, packet exploits, anti-cheat bypasses.
