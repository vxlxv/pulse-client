# Task B: Visual modules

**Objective.** Implement 11 modules in `modules/visual` with mixins in `mixin/visual`:
1. `hitboxes` (category COMBAT) outlines of entity bounding boxes, exactly the vanilla size. Separate toggles for players, mobs, items, projectiles and others; colour, line width, optional eye line and look vector, max distance; optional colour when targeted. Depth-tested, never through walls; skips invisible entities and yourself in first person. Display only.
2. `crosshair` replaces the vanilla crosshair: shapes cross, dot, circle, cross+dot, T; size, gap, thickness, colour, outline; option to colour it while aiming at an entity within vanilla reach; hidden in third person like vanilla (option).
3. `zoom` hold-to-zoom while the bind is down (default key C, override onBindPressed/onBindReleased, enabled by default); smooth transition, configurable factor, optional scroll wheel adjustment and smooth camera; use FOVUpdate/EntityViewRender FOV events or a mixin; restores everything on release or disable.
4. `dynamic_lights` client-side block light around held torches, glowstone, lava buckets etc., dropped such items and burning entities. Do it by raising block light in the light lookup used for chunk rendering (e.g. World.getCombinedLight / ChunkCache) and re-rendering affected sections at a limited rate; configurable quality/update rate; restore on disable.
5. `fullbright` gamma raised through the lightmap (do not write the user's gamma to options.txt), smooth strength setting.
6. `particles` density slider and toggles per group (crits, potion, block break, explosion, other); multiplies crit particles is out of scope.
7. `weather_visuals` hide rain, snow, thunder sky darkening and lightning flash separately, visual only.
8. `low_fire` fire overlay height and opacity. 9. `pumpkin_overlay` hide it. 10. `reduced_nausea` strength of portal/nausea distortion. 11. `damage_tilt` strength 0-100 % of the hurt camera tilt.

**Dependencies.** Core framework only.
**May modify.** `modules/visual/**`, `mixin/visual/**`, `mixins.pulse.visual.json`, tests under `src/test/java/dev/pulse/client/modules/visual/**`.
**Must not modify.** Everything else.
**Interfaces.** `Module`, `Render2D`, Forge render events.
**Acceptance.** Each effect disappears completely when disabled; GL state restored; no measurable cost while disabled.
**Tests.** Pure logic: zoom easing, light falloff, density decision.
