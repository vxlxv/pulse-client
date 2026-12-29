# Features

`[x]` implemented and tested in the game · `[/]` implemented, part of it not testable without a real server · `[!]` implemented, needs external access to be tested

## Core

| | Feature | What it does | Notes |
|---|---|---|---|
| [!] | Spotify | Shows what you are listening to and controls playback | Login, token refresh, errors and encrypted storage tested against a local stand-in for Spotify. Never tested with a real account: that needs your client ID, and Premium for the controls |
| [!] | Discord Rich Presence | Shows in Discord what you are playing | Protocol tested against a real Windows named pipe. Never tested with the Discord app: that needs your application ID |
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

## Setting up the integrations

Both are optional and off by default.

**Spotify.** Enable the module and open Pulse menu > Spotify; the page lists the steps. Create an app at developer.spotify.com/dashboard, register the redirect URI `http://127.0.0.1:43821/callback`, and paste the client ID. The login happens in your browser (OAuth with PKCE), so Pulse never sees your password and needs no client secret. The refresh token is stored in `pulse/spotify.token`, encrypted for your Windows user. Spotify restricts new apps to accounts that the app's owner has added.

**Discord.** Enable the module and open Pulse menu > Discord. Create an application at discord.com/developers/applications and paste its application ID. The server address is shown only if you turn that on, and never in Stream Mode.

## Known limits

- Stream Mode masks what the game draws as text. It cannot mask names inside images, resource packs or other programs.
- Encrypted storage exists only on Windows. Elsewhere the Spotify sign-in ends with the game.
- At 427x240 GUI units (854x480) the screen is too small for every HUD element at once.

## Deliberately not included

Aim assistance, KillAura, reach or knockback changes, X-ray, packet exploits, anti-cheat bypasses.
