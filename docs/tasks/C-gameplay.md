# Task C: Gameplay and quality of life

**Objective.** Implement 10 modules in `modules/gameplay`, plus menu pages where they need management UI (implement `MenuPage`, add in `GameplayModules.register` through `PulseClient.pages()`):
1. `auto_armor` equips strictly better armour from the inventory using `windowClick`, configurable delay (min 100 ms) and "only while inventory is open"; compares protection, enchantments, then durability; never swaps worse in; stops when the cursor holds an item or another container is open.
2. `inventory_sort` bind sorts the main inventory (not hotbar) or open chest through real clicks at a configurable delay; by name/type/count; aborts cleanly if the screen closes or contents change; never leaves an item on the cursor.
3. `auto_tool` switches to the best hotbar tool while mining, optional switch back; not for attacking.
4. `auto_reconnect` countdown on the disconnected screen with cancel, delay and max attempts; never after a ban or whitelist message.
5. `waypoints` per server/world and dimension, stored in `waypoints.json`; in-world beam and label with distance, optional death waypoint, bind creates one at the current position; page "Waypoints" to add, edit, recolour, toggle, delete; hidden while coordinates are hidden.
6. `toggle_sprint` and 7. `toggle_sneak` (category MOVEMENT) through the vanilla key bindings' pressed state only, with an optional small HUD status label; no flight or omnidirectional sprint.
8. `screenshot_manager` page "Screenshots": thumbnails loaded off-thread, textures freed on close, open, copy to clipboard, delete with confirmation, open folder.
9. `pack_profiles` save, name, apply and delete resource pack selections, page "Packs".
10. `server_favorites` page "Servers": add/remove/reorder favourites, connect, async ping status; addresses through Privacy.

**Dependencies.** Core framework only.
**May modify.** `modules/gameplay/**`, `mixin/gameplay/**`, `mixins.pulse.gameplay.json`, tests under `src/test/java/dev/pulse/client/modules/gameplay/**`.
**Must not modify.** Everything else.
**Interfaces.** `Module`, `MenuPage`, `Ui`, `JsonFiles`, `Tasks`, `Session`, `Privacy`.
**Acceptance.** 1-3 obey "Allow in multiplayer" (default off; `PulseClient.session().isMultiplayer()`). Pages look like `ModsPage`, scroll, show an empty state, and work both in game and from the title screen.
**Tests.** Armour scoring, sort order and click planning (simulate a container), waypoint storage, ban detection.
