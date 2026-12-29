# Task E: Spotify and Discord

**Objective.** Implement in `modules/integration`:
1. `discord_presence` over Discord's local IPC pipe (`\\.\pipe\discord-ipc-0..9`, Unix sockets are out of scope on Java 8 and must fail quietly). Handshake, SET_ACTIVITY, ping/pong, close, reconnect with backoff (15 s up to 5 min). Settings: application id (TextSetting, empty by default because it must be registered by the owner), show server (via Privacy), show singleplayer, show elapsed time. Update at most every 15 s and only on change. Blocking reads must never delay disable or shutdown.
2. `spotify` (HUD mini-player and page "Spotify") using the Web API with Authorization Code + PKCE, no secret. Client id is a TextSetting, empty by default. Loopback redirect `http://127.0.0.1:<port>/callback` with a fixed documented port, `state` check, 3 minute timeout, listener bound to loopback only. Scopes: user-read-playback-state, user-modify-playback-state, user-read-currently-playing. Play/pause, next, previous, progress, title, artist, album art (https only, size-limited, loaded off-thread, texture freed), device name, login, logout, reconnect. Handle 204, 401 with refresh, 403 (Premium required), 404 (no device), 429 with Retry-After. Poll every 3 s only while the HUD or page is visible, slower when paused.
   Tokens: never logged, never in the profile files. Store them in a separate file encrypted with Windows DPAPI if reachable without new dependencies (JNA ships with Minecraft 1.8.9; check whether Crypt32 is usable), otherwise keep them in memory only and say so in the UI.

Every state is shown honestly: not configured (with setup steps), signed out, connecting, no active device, playing, error. Neither integration may affect the game when the service is missing.

**Dependencies.** Core framework only.
**May modify.** `modules/integration/**` and tests under `src/test/java/dev/pulse/client/modules/integration/**`.
**Must not modify.** Everything else.
**Interfaces.** `HudModule`, `MenuPage`, `Tasks.network()`, `Privacy`, `Notifications`.
**Acceptance.** Both work without configuration by showing how to configure; no thread or socket remains after disable.
**Tests.** PKCE (RFC 7636 vector), callback parsing and state check, IPC framing against an in-memory stream, API response parsing, backoff.
