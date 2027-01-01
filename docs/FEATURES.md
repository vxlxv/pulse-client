# Features

All 200 modules exist for Minecraft 1.8.9, 1.21.11 and the newest version (26.4.1). Where they differ is listed under [Differences on newer versions](#differences-on-newer-versions).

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

### World and appearance (1.1)

| | Feature | What it does | Notes |
|---|---|---|---|
| [x] | Block Outline | Your own colours for the frame around the block you are looking at |  |
| [x] | Hand Position | Moves and resizes the item in your hand |  |
| [x] | Time Changer | Shows the world at a time of day you choose | Only for you, the server keeps its time |
| [x] | Sky Color | Gives the sky a colour of your choice |  |
| [x] | FOV Effects | Weakens the change of your field of view when you sprint, have speed or draw a bow |  |
| [x] | View Bobbing | Choose whether the camera, the hand or neither sways. Needs View Bobbing on in the video settings |  |
| [x] | Halo and Hat | Puts a glowing ring or a hat on your head in third person. Only you can see it |  |
| [x] | Own Nametag | Shows your own name above your head in third person |  |
| [x] | Nametag Style | Background, shadow and size of the names above players and mobs |  |
| [x] | TNT Timer | Shows above lit TNT how many seconds are left. Assumes the normal fuse of 4 seconds |  |
| [x] | Chunk Borders | Draws the borders of the chunk you are in |  |
| [x] | Dropped Item Size | Draws items on the ground larger or smaller |  |
| [x] | Hide Armor | Shows skins without the armour worn over them |  |
| [x] | Hide Stuck Arrows | Removes the arrows that stick in players after a hit |  |
| [x] | Entity Distance | Skips distant mobs, items and decorations for more FPS. Players are always drawn |  |
| [x] | Hide Beacon Beams | Removes the light beams of beacons, all of them or only near ones |  |
| [x] | Entity Shadows | Makes the round shadows under players, mobs and items weaker or darker |  |
| [x] | Hit Particles | Adds particles of your choice to everything you attack. Damage is not changed |  |

### Inventory, alerts and menus (1.1)

| | Feature | What it does | Notes |
|---|---|---|---|
| [x] | Paper Doll | A small picture of your player with armour and held item |  |
| [x] | Inventory HUD | Shows the 27 slots of your inventory without opening it |  |
| [x] | Inventory Search | Press Ctrl+F in a chest or inventory to find items. Everything else is darkened | Ctrl+F |
| [x] | Food Values | Tooltips of food show how much hunger and saturation it restores |  |
| [x] | Item Details | Adds durability, amounts and technical details to item tooltips |  |
| [x] | Block Counter | Next to the crosshair: how many blocks of the kind in your hand you have left |  |
| [x] | Armor Alert | Warns you before armour or the item in your hand breaks |  |
| [x] | Heartbeat | Plays a heartbeat while you are low on health, faster the fewer hearts are left |  |
| [x] | Potion Alert | Tells you when a potion effect is about to end |  |
| [x] | Pickup Log | Lists the items you just picked up |  |
| [x] | Menu Background | Colour and darkness behind inventories and menus in the game |  |
| [x] | Disconnect Confirmation | Asks for a second click before you leave a server |  |
| [x] | Drop Protection | Valuable items in your hand are dropped only if you press the key twice | Only holds back your own key press |
| [x] | Sound Filter | Silences the kinds of sounds you choose |  |
| [x] | Vanilla HUD | Hides parts of Minecraft's own display, for example when a Pulse element shows the same |  |
| [x] | Server TPS | How smoothly the server runs, estimated from its time updates. 20 is full speed | An estimate, tested in singleplayer |

### Information displays (1.1)

| | Feature | What it does | Notes |
|---|---|---|---|
| [x] | Day Counter | The current Minecraft day and optional world played time |  |
| [x] | Light Level | Block and sky light at your feet |  |
| [x] | Chunk Information | Your position inside and coordinates of the chunk | Hidden while coordinates are hidden |
| [x] | Rotation Display | Your yaw and pitch |  |
| [x] | Server Display | The current server address or Singleplayer | Hidden in Stream Mode |
| [x] | Player Count | The number of real entries in the tab list |  |
| [x] | Inventory Space | Free slots in your 36-slot inventory |  |
| [x] | Health Display | Health and absorption as a coloured bar |  |
| [x] | Armor Protection | Ordinary attack damage absorbed by armor |  |
| [x] | Experience Information | Level, points to next level and experience bar |  |
| [x] | Real-World Clock | Your computer's real-world time |  |
| [x] | Block Information | The block under the crosshair, the tool it needs and whether yours is right | Does not show mining progress |
| [x] | Fall Distance | Current fall distance and expected damage |  |
| [x] | Mount Information | Stats for a ridden horse, boat or minecart |  |
| [x] | Weather and Moon | Current weather and moon phase |  |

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

### New in 1.5

| | Feature | What it does | Notes |
|---|---|---|---|
| [x] | Step Particles | Particles behind your feet | Only you see them |
| [x] | Particle Aura | Particles around you: ring, spiral or crown | Only you see them |
| [x] | Item Labels | Names and amounts above dropped items | |
| [x] | Breadcrumbs | A line along the way you came | |
| [x] | Ruler | Measures between two blocks, with a key | |
| [x] | Light Overlay | Marks blocks around you where monsters can spawn | |
| [x] | Rarity Colors | Coloured slots behind rare items | |
| [x] | Vignette | Darker edges of the picture | |
| [x] | Night Light | Warmer colours, always or between two hours | |
| [x] | Cinema Bars | Black bars for a film format | |
| [x] | Photo Grid | Lines that help to compose screenshots | |
| [x] | Kill Effect | An effect where an opponent you hit dies | Only you see it |
| [x] | Durability Numbers | Remaining durability on the item | |
| [x] | Hunger Alert | Warns when you are hungry | The warning itself is not covered by the game test |
| [x] | Break Reminder | Reminds you of a break after some playing time | |
| [x] | Idle Saver | Fewer FPS while you do nothing | |
| [x] | Copy Coordinates | Copies your position with a key | |
| [x] | Compact Chat | Repeated messages become one with a counter | |
| [x] | Chat Word Filter | Hides messages with your words or patterns | |
| [x] | Chat Mentions | Marks messages with your name or your words, with a sound | |
| [x] | Chat Calculator | Type = and a sum in the chat to see the result | Nothing is sent until you press Enter |
| [x] | Play Time | Time in worlds and on servers, today and in total | Counts while it is switched on |
| [x] | Distance Travelled | Blocks moved in this session, by kind of movement | |
| [x] | Death Counter | Deaths in this session and time survived | |
| [x] | CPS Graph | Clicks per second over time | |
| [x] | Speed Graph | Your speed over time | |
| [x] | Spawn Compass | Arrow and distance to the world spawn | Overworld only, hidden while coordinates are hidden |
| [x] | Portal Coordinates | Matching coordinates in the Nether or Overworld | Hidden while coordinates are hidden |
| [x] | Enchantment Display | Enchantments of the held item | Curses are red on newer versions |
| [x] | Countdown | Counts down to a notification; its key starts, pauses and resets it | |

### New in 1.6

| | Feature | What it does | Notes |
|---|---|---|---|
| [x] | Circle Guide | Shows which blocks form a circle around a centre you set with its key |  |
| [x] | Build Grid | Lines on the ground every few blocks |  |
| [x] | Mirror Guide | Marks the mirrored place of the block you look at |  |
| [x] | Motion Trail | A ribbon of light behind you | Only you see it |
| [x] | Landing Ring | A ring on the ground where you land | Only you see it |
| [x] | Ambient Particles | Slow particles in the air around you | Only you see them |
| [x] | Level Effect | Particles and a note for a new experience level | Only you see them |
| [x] | Speed Lines | Lines at the edge of the picture while you move fast |  |
| [x] | Color Filter | A light tint over the picture |  |
| [x] | Hotbar Style | A frame around the selected slot and the key of each slot |  |
| [x] | Watermark | The Pulse logo and your own text on the screen |  |
| [x] | Inventory Full Alert | Tells you when no slot is free |  |
| [x] | Low Stack Alert | Warns when the item in your hand runs out | Counts the whole inventory |
| [x] | Night Alert | Tells you when night falls and ends |  |
| [x] | Alarm Clock | Reminds you every day at a set time | While the game runs |
| [/] | Background Mute | Lowers the sound while you use another window | Not covered by the game test |
| [/] | Ping Alert | Warns when the connection stays slow for three seconds | Needs a real server to test |
| [/] | Quick Message | Its key sends one message of your choice | Once per press. Not covered by the game test |
| [x] | Chat Emotes | Turns codes such as :heart: into symbols while you type | Some servers block symbols |
| [x] | Whisper Alert | Tells you about private messages | Knows the usual formats in English and German |
| [x] | Hide Join Messages | Leaves out lines about players who join or leave | Knows the usual formats in English and German |
| [x] | Notes | Up to four lines of your own text |  |
| [x] | Sleep Timer | Time until you can sleep |  |
| [x] | Daylight Bar | The Minecraft day as a bar with sun and moon | Overworld only |
| [x] | Height Meter | Your height between the build limits, with the sea level | Hidden while coordinates are hidden |
| [x] | Jump Counter | Your jumps in this session |  |
| [x] | Hit Accuracy | How many attack clicks hit something | Mining does not count |
| [x] | Health Log | The latest changes of your health |  |
| [x] | Air Timer | Seconds until you run out of breath | Longer with Respiration on newer versions |
| [x] | Game Information | Game mode and difficulty | Also hardcore on newer versions |

## Cosmetics (1.3)

All free, in the Cosmetics tab: one click puts a design on, another takes it off. Other players cannot see them, because their games do not know about them.

| | Feature | What it does | Notes |
|---|---|---|---|
| [x] | Pulse Cape | 11 designs, or a cape in your own colours | |
| [x] | Bandana | 11 designs or your own colours, on the forehead or over the mouth, with loose ends at the back | Hidden under a helmet |

## Your own server (1.3)

| | Feature | What it does | Notes |
|---|---|---|---|
| [x] | Hosting | Downloads Mojang's server, starts and stops it, with settings, invited players and a console | Tested with a real server in both versions, without a Minecraft account |
| [/] | Making it public | Asks your router to forward the port, and takes that back | Finding a real router tested; opening a port only against a stand-in |

How it works and what to know before you make it public: [Hosting](HOSTING.md).

## Differences on newer versions

| Module | On 1.21.11 and newer |
|---|---|
| 1.7 Animations | Swinging while using items, a steady hand that does not sink after an attack, red armour. No block hitting, because swords cannot block; sneaking is already smooth. The attack cooldown itself stays |
| Crosshair | Can show a bar until the next hit has full strength |
| Item Cooldown Indicator | Also shows the game's own item cooldowns |
| Light Level | Warns at block light 0, where monsters spawn since 1.18 |
| Armor Protection, Auto Armor | Count armour toughness; the protection depends on the damage of the hit, which is a setting |
| Fall Distance | Uses the game's attributes, so Jump Boost and enchantments count |
| TNT Timer | Knows the real fuse from the server |
| Waypoints | Work in every dimension, including those of data packs |
| Sound Filter | Same groups, modern sound names |
| Dynamic Lights, Fullbright, Block Outline, Hitboxes | Also work with Sodium and Iris. Not tested with a shader pack switched on |
| Toggle Sneak, Toggle Sprint | Step back when the game's own toggle option is on |

## Setting up the integrations

Both are optional and off by default.

**Spotify.** Enable the module, open Pulse menu > Spotify and sign in. The login happens in your browser (OAuth with PKCE), so Pulse never sees your password and needs no client secret. The refresh token is stored in `pulse/spotify.token`, encrypted for your Windows user. Pulse's Spotify app is in Spotify's development mode, which only admits accounts its owner has added. Everybody else can use an own app: create one at developer.spotify.com/dashboard, register the redirect URI `http://127.0.0.1:43821/callback`, and enter its client ID through "Use my own Spotify app".

**Discord.** Enable the module while the Discord app is running. The server address is shown only if you turn that on, and never in Stream Mode. Another application ID can be set to show another name.

## Automatic updates

Once per start the client asks GitHub for the latest release. A newer JAR is downloaded in the background, checked against its published checksum and installed when the game closes. Pulse menu > Settings > Automatic updates switches this off. Nothing about you is sent.

## Known limits

- Stream Mode masks what the game draws as text. It cannot mask names inside images, resource packs or other programs.
- Encrypted storage exists only on Windows. Elsewhere the Spotify sign-in ends with the game.
- At 427x240 GUI units (854x480) the screen is too small for every HUD element at once.

## Deliberately not included

Aim assistance, KillAura, reach or knockback changes, X-ray, packet exploits, anti-cheat bypasses.
