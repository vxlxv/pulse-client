# Task J: Website

**Owned files:** everything in `site/` except `site/img/` and `site/fonts/`, which are given. Nothing else. No build step, no framework, no external scripts, fonts, analytics or cookies: plain HTML, CSS and JavaScript that GitHub Pages serves from `https://vxlxv.github.io/pulse-client/` (all links relative).

**Pages.**

1. `index.html`: name, one sentence, the button **Download for Windows** (`https://github.com/vxlxv/pulse-client/releases/latest/download/PulseClientSetup.exe`), screenshots from `site/img`, features, versions, how to install in three steps, questions, footer.
2. `library.html`: a library of **mods**, **texture packs** and **shaders** from Modrinth's public API (`https://api.modrinth.com/v2`), which allows browser requests. Read `launcher/src/mods.js` for the calls.
   - Tabs for the three types; select for the Minecraft version (from `versions.json`, see below), select for sorting (relevance, downloads, follows, newest, updated), select for categories (`/tag/category`, filtered by `project_type`), search field with 350 ms delay, "Load more" (offset, 20 per page).
   - Mods are filtered by loader too (`categories:fabric`, or `categories:forge` for 1.8.9). Texture packs and shaders are not.
   - Each card: icon, title, author, summary, downloads, link to its Modrinth page, and **Download**, which asks `/project/{id}/version` for that game version (and loader), takes the newest version's primary file and downloads it. Accept only `https://cdn.modrinth.com/` URLs. If there are required dependencies, show their names with their own download buttons.
   - Loading, empty, error and rate-limit (429) states. The address bar keeps type, version, query and sorting, so results can be linked. A slow older answer must never replace a newer one.
   - Say clearly that the library shows projects by their own authors, hosted by Modrinth, and that the launcher installs them with one click.
3. `versions.json` (given format, create it): `[{"id":"26.4.1","loader":"fabric","newest":true},{"id":"1.21.11","loader":"fabric"},{"id":"1.8.9","loader":"forge"}]`. The home page and the library read it.

**Truth.** Facts come only from `README.md`, `docs/FEATURES.md`, `docs/HOSTING.md`, `docs/INSTALL.md`, `docs/LAUNCHER.md`. No invented numbers, users, ratings, quotes or partners. State: the setup is not signed, so Windows may warn; an account that owns Minecraft: Java Edition is needed; cosmetics are seen only by yourself; not affiliated with Mojang or Microsoft. Do not copy names, texts, artwork or layouts of other clients.

**Design.** Same look as the launcher (`launcher/ui/style.css`): background `#0b0b10`, violet `#8b5cff`, cyan `#22d3ee`, Inter, the pulse logo (copy the SVG from `launcher/ui/index.html`). Calm and precise: no emoji, no gradient text, no fake statistics, no scroll hijacking. Works from 360 px to 1920 px, by keyboard, with visible focus, `prefers-reduced-motion`, WCAG AA contrast, alt texts, width and height on images, lazy loading below the fold.

**Safety.** Everything from the API is untrusted: `textContent` only, never `innerHTML`; check URL prefixes before using them. Each page has a Content-Security-Policy meta tag: `default-src 'none'`, own scripts, styles, fonts and images, `connect-src 'self' https://api.modrinth.com`, `img-src 'self' https://cdn.modrinth.com`. External links use `rel="noopener noreferrer"`.

**Code.** `app.css`, `library.js`, `home.js`; small functions, one statement per line, no dead code. Pure logic (search URL, picking a file, parsing the address) goes into `logic.js` as an ES module, tested in `site/test/logic.test.mjs` with `node --test`.

**Finish.** Run the tests and `python -m http.server` with a request for each file. Write `REPORT-J.md`: files, what you ran with the real result, limits.
