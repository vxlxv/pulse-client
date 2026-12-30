# Task H: Unit tests of the 1.21.11 client

**Owned files:** `fabric/src/test/java/**`. Nothing else: if a production class is wrong, describe it in the report instead of changing it. Read the quality bar in `AGENTS.md`; Java 21 is allowed under `fabric/`, and names are Mojang mappings.

**Background.** `fabric/` is the Minecraft 1.21.11 client. Its logic was carried over from the 1.8.9 client in `src/`. Four test classes were carried over too (`config`, `hud`, `module`, `update`); these twelve are missing: `chat/ChatLogicTest`, `combat/CombatLogicTest`, `gameplay/GameplayLogicTest`, `hud/HudLogicTest`, `info/InfoLogicTest`, `integration/DiscordTest`, `integration/SpotifyTest`, `minigames/MinigamesLogicTest`, `scene/SceneLogicTest`, `screen/ScreenLogicTest`, `social/SocialLogicTest`, `visual/VisualLogicTest`, all below `dev/pulse/client/modules`.

**Do.**

1. Carry over all twelve with every test case that still has a counterpart. Do not weaken an assertion to make it pass. If a test fails, decide from the production code and the game source (`../mcsrc-1.21.11` beside the worktree) whether the rule changed since 1.8.9 or the port is wrong. In the first case adapt the expected value and say why in a short comment; in the second leave the test failing and report it.
2. Rules that did change, with the class that shows it: armour toughness and Protection (`CombatRules`), fall damage (`LivingEntity.calculateFallDamage`), monsters spawn at block light 0 (`Monster`), food saturation is an absolute value (`FoodProperties`). Compute expected values by hand from the game's formula, not by copying what the code returns.
3. New tests: `SoundFilter` patterns (use at least three real sound names per group, and names that must not match, such as `entity.player.hurt` for the mobs group; package-private access from the same package, adding a case for `entity.zombie.step`), `HitColor.pixel`, `EnchantmentGlint.tint`, `SkyColor.sky`/`fog` tinting maths where accessible, `MotionBlur.remaining`, `ArmorRating` with toughness.
4. No test may start Minecraft, need a window, or use the network beyond what the 1.8.9 tests already do on localhost.

**Run.** From `fabric/`: set `JAVA_HOME` to the JDK 21 below `%USERPROFILE%\.jdks`, then `.\gradlew.bat test --offline --console=plain`. One build at a time. Do not launch the game.

**Acceptance.** All tests compile; all pass except those that show a real error, which the report names. Write `REPORT-H.md` in the worktree root: files, number of tests, every changed expectation with its reason, every suspected error.
