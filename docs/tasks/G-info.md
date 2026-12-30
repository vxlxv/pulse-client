# Task G: Information modules

**Owned files:** `src/main/java/dev/pulse/client/modules/info/**`, `src/test/java/dev/pulse/client/modules/info/**`. Nothing else, no mixins. Read `AGENTS.md` first and follow all of it.

**Objective.** 15 HUD modules in `Category.HUD`, registered in `InfoModules`, all off by default. Use the `HudModule`/`TextHudModule` constructors **without** position: such elements place themselves. Read-only: no packets, no input, no web requests. Existing modules already show FPS, CPS, ping, coordinates, direction, biome, world time, speed, armour durability, held item, entity under the crosshair: do not repeat them.

1. `day_counter` Day Counter: number of the current Minecraft day; option to add the played time of the world.
2. `light_level` Light Level: block light and sky light at the feet, warning colour where monsters can spawn (block light below 8).
3. `chunk_info` Chunk Information: position inside the chunk and chunk coordinates; hidden when `Privacy.get().hideCoordinates()`.
4. `rotation` Rotation Display: yaw (-180..180) and pitch, 0 to 2 decimals.
5. `server_address` Server Display: address of the current server through `Privacy.get().server(...)`, with its icon if the server list has one (upload the texture once, free it in `onDisable`), "Singleplayer" otherwise.
6. `player_count` Player Count: entries in the tab list. Never NPC lines with empty names.
7. `inventory_space` Inventory Space: free slots of 36 as number and bar; warning colour at 3 or fewer.
8. `health_display` Health Display: health and absorption as a bar with number, in hearts or points; the bar colour follows the health.
9. `protection_display` Armor Protection: percentage of ordinary attack damage your armour absorbs, from armour points and Protection enchantments with the real 1.8.9 formulas (look at `ISpecialArmor`, `CombatRules` equivalents and `EnchantmentHelper.getEnchantmentModifierDamage` in the sources; the random part shown as its average). Formula in a tested class without Minecraft imports.
10. `xp_info` Experience Information: level, points to the next level, bar; formula from `EntityPlayer.xpBarCap`.
11. `real_time` Real-World Clock: 12 or 24 hours, optional seconds and date.
12. `target_block` Block Information: icon and name of the block under the crosshair, the tool type it needs, whether the held tool harvests it, and break progress as a bar while mining (`playerController` field access without mixin is not possible: use `RenderGlobal`/`DestroyBlockProgress` only if public, otherwise leave the progress out and say so in the report).
13. `fall_distance` Fall Distance: current fall and expected damage in hearts without armour (distance minus 3, Jump Boost considered); keeps the last value for 3 seconds. Hidden otherwise.
14. `mount_info` Mount Information: health, speed in blocks per second and jump height of a ridden horse, speed of boat or minecart. Hidden otherwise.
15. `weather_info` Weather and Moon: clear, rain or thunder and the moon phase, drawn as an icon with text.

**Tests.** Unit tests for every formula and format, with borders (level 15/16/30/31, midnight, negative chunk coordinates, yaw wrap).

**Acceptance.** `.\agent-build.cmd test` passes; every item above present. Write the report from AGENTS.md to `REPORT.md` in the worktree root.
