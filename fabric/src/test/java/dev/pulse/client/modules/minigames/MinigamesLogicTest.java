package dev.pulse.client.modules.minigames;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class MinigamesLogicTest {
    @Test
    void stripsFormattingAndHypixelInvisibleCharacters() {
        assertEquals("BED WARS", MinigameParser.strip("\u00a7l\u00a7cBED \u00a7fWARS\u200b\u2800"));
        assertEquals("SKYWARS ✓ ✗ ✘ ⚑", MinigameParser.strip("\u00a7kSKYWARS ✓ ✗ ✘ ⚑"));
        assertEquals("BEDWARS", MinigameParser.gameMode("\u00a7lBED WARS"));
        assertEquals("SKYWARS", MinigameParser.gameMode("\u00a7kSkyWars"));
    }

    @Test
    void parsesOwnKillDeathBedUpgradeAndTrapEvents() {
        MinigameParser.ChatEvent killed = MinigameParser.parseChat("Victim was killed by Alice.", "Alice");
        assertTrue(killed.isKillBy("Alice"));
        assertFalse(killed.isDeathOf("Alice"));
        assertTrue(killed.isDeathOf("Victim"));

        MinigameParser.ChatEvent finalKill = MinigameParser.parseChat(
                "Victim was knocked into the void by Alice. FINAL KILL!", "Alice");
        assertTrue(finalKill.finalEvent);
        assertTrue(finalKill.isKillBy("Alice"));

        MinigameParser.ChatEvent finalDeath = MinigameParser.parseChat(
                "Alice was killed by Victim. FINAL KILL!", "Alice");
        assertTrue(finalDeath.isDeathOf("Alice"));

        MinigameParser.ChatEvent fall = MinigameParser.parseChat("Alice fell into the void.", "Alice");
        assertTrue(fall.isDeathOf("Alice"));

        MinigameParser.ChatEvent bed = MinigameParser.parseChat(
                "BED DESTRUCTION > Red Bed was destroyed by Alice!", "Alice");
        assertEquals(MinigameParser.ChatEvent.Type.BED_BROKEN, bed.type);
        assertEquals("Alice", bed.attacker);
        assertEquals("Red", bed.team);

        MinigameParser.ChatEvent ownBed = MinigameParser.parseChat("Your Bed was destroyed by Bob!", "Alice");
        assertEquals(MinigameParser.ChatEvent.Type.BED_DESTROYED, ownBed.type);

        MinigameParser.ChatEvent upgrade = MinigameParser.parseChat("Alice purchased Sharpened Swords", "Alice");
        assertEquals("Sharpened Swords", upgrade.name);
        assertEquals(MinigameParser.ChatEvent.Type.TEAM_UPGRADE, upgrade.type);

        MinigameParser.ChatEvent trap = MinigameParser.parseChat("Alarm trap was set off!", "Alice");
        assertEquals(MinigameParser.ChatEvent.Type.TRAP_TRIGGERED, trap.type);
        assertEquals("Alarm", trap.name);
    }

    @Test
    void ignoresSpoofedChatAndDoesNotMatchNamesBySubstring() {
        MinigameParser.ChatEvent spoof = MinigameParser.parseChat(
                "[MVP+] Name: Victim was killed by You. FINAL KILL!", "You");
        assertEquals(MinigameParser.ChatEvent.Type.NONE, spoof.type);

        MinigameParser.ChatEvent nameOverlap = MinigameParser.parseChat("NotYou fell into the void.", "You");
        assertFalse(nameOverlap.isDeathOf("You"));
        MinigameParser.ChatEvent attackerOverlap = MinigameParser.parseChat("Victim was killed by Younger.", "You");
        assertFalse(attackerOverlap.isKillBy("You"));
        assertFalse(MinigameParser.containsWholeName("NotYou: 1", "You"));
        assertTrue(MinigameParser.containsWholeName("Red: You", "You"));
    }

    @Test
    void recognizesOnlyRunningGameSidebarLines() {
        assertFalse(MinigameParser.hasRunningLines("BEDWARS", Collections.singletonList("Waiting...")));
        assertFalse(MinigameParser.hasRunningLines("BEDWARS", Collections.singletonList("Starting in 5")));
        assertFalse(MinigameParser.hasRunningLines("BEDWARS", Collections.singletonList("BED WARS")));
        assertTrue(MinigameParser.hasRunningLines("BEDWARS", Collections.singletonList("R Red: ✓ YOU")));
        assertTrue(MinigameParser.hasRunningLines("SKYWARS", Collections.singletonList("Players left: 8")));
        assertTrue(MinigameParser.hasRunningLines("DUELS", Arrays.asList("Opponent: Alex", "Time: 00:42")));
        assertTrue(MinigameParser.hasRunningLines("UHC", Arrays.asList("Border: 1000", "Players Left: 20")));
    }

    @Test
    void parsesTimersWithTierAndMinuteFormats() {
        assertEquals(323, MinigameParser.parseSeconds("Diamond II in 5:23"));
        assertEquals(70, MinigameParser.parseSeconds("Emerald III in 1:10"));
        assertEquals(180, MinigameParser.parseSeconds("Bed gone in 3:00"));
        assertEquals(150, MinigameParser.parseSeconds("Refill 2m30s"));
        assertEquals(45, MinigameParser.parseSeconds("Sudden Death in 45s"));
    }

    @Test
    void countsACompleteGameOfEachModeAndIgnoresDuplicateOutcomes() {
        String[] modes = {"BEDWARS", "SKYWARS", "UHC", "DUELS"};
        for (String mode : modes) {
            GameLifecycle game = new GameLifecycle();
            game.observeSidebar(mode, true, 1000);
            game.chat(MinigameParser.parseChat("Alice fell into the void.", "Alice"), "Alice");
            game.chat(MinigameParser.parseChat("Victim was killed by Alice. FINAL KILL!", "Alice"), "Alice");
            game.chat(MinigameParser.parseChat("Alice was killed by Victim. FINAL KILL!", "Alice"), "Alice");
            game.chat(MinigameParser.parseChat("VICTORY!", "Alice"), "Alice");
            game.chat(MinigameParser.parseChat("GAME OVER!", "Alice"), "Alice");
            assertEquals(1, game.stats(mode).games, mode);
            assertEquals(1, game.stats(mode).wins, mode);
            assertEquals(1, game.stats(mode).kills, mode);
            assertEquals(2, game.stats(mode).deaths, mode);
            assertEquals(1, game.stats(mode).finalKills, mode);
            assertEquals(1, game.stats(mode).finalDeaths, mode);
        }
    }

    @Test
    void lobbyDoesNotCountAndTwoSameModeGamesStartSeparately() {
        GameLifecycle game = new GameLifecycle();
        game.observeSidebar("SKYWARS", false, 0);
        game.chat(MinigameParser.parseChat("GAME OVER!", "Alice"), "Alice");
        assertEquals(0, game.stats("SKYWARS").games);

        game.observeSidebar("SKYWARS", true, 1);
        game.chat(MinigameParser.parseChat("VICTORY!", "Alice"), "Alice");
        game.observeSidebar("SKYWARS", false, 2);
        game.observeSidebar("SKYWARS", true, 3);
        game.chat(MinigameParser.parseChat("GAME OVER!", "Alice"), "Alice");
        assertEquals(2, game.stats("SKYWARS").games);
        assertEquals(1, game.stats("SKYWARS").wins);
        assertEquals(1, game.stats("SKYWARS").losses);
    }

    @Test
    void reconnectWithinThreeMinutesContinuesAndLaterLeaveCountsOnce() {
        GameLifecycle game = new GameLifecycle();
        game.observeSidebar("DUELS", true, 1000);
        game.chat(MinigameParser.parseChat("Opponent was killed by Alice.", "Alice"), "Alice");
        game.pause(2000);
        game.observeSidebar("DUELS", true, 180000);
        assertEquals(0, game.stats("DUELS").games);
        assertTrue(game.started());
        game.chat(MinigameParser.parseChat("Alice was killed by Opponent.", "Alice"), "Alice");
        game.pause(190000);
        assertTrue(game.tick(190001 + GameLifecycle.RECONNECT_GRACE_MILLIS));
        assertEquals(1, game.stats("DUELS").games);
        assertEquals(1, game.stats("DUELS").losses);
        assertEquals(1, game.stats("DUELS").kills);
        assertEquals(1, game.stats("DUELS").deaths);
        assertFalse(game.tick(190002 + GameLifecycle.RECONNECT_GRACE_MILLIS));
    }

    @Test
    void shutdownStylePendingLeaveRemainsUndecidedWithoutTimeoutTick() {
        GameLifecycle game = new GameLifecycle();
        game.observeSidebar("UHC", true, 100);
        game.pause(200);
        assertEquals(0, game.stats("UHC").games);
        assertEquals(0, game.stats("UHC").losses);
    }

    @Test
    void separatesOwnPurchasesAndEveryFormOfPlayerChat() {
        assertEquals(MinigameParser.ChatEvent.Type.NONE, MinigameParser.parseChat("You purchased Wool", "Alice").type);
        for (String line : new String[] {"[123\u272b] [MVP++] Bob: Episode 3", "Party > [VIP] Bob: Alarm trap was set off!", "<Bob> Episode 3", "Guild > Bob [GM]: Episode 3"}) {
            assertEquals(MinigameParser.ChatEvent.Type.NONE, MinigameParser.parseChat(line, "Alice").type, line);
        }
        assertEquals(MinigameParser.ChatEvent.Type.EPISODE, MinigameParser.parseChat("--- Episode 3 ---", "Alice").type);
        assertEquals("Red", MinigameParser.parseChat("BED DESTRUCTION > Red Bed was deep fried by Alice!", "Alice").team);
        assertTrue(MinigameParser.parseChat("Alice died.", "Alice").isDeathOf("Alice"));
    }

    @Test
    void bedWarsGoesOnWhenNoBedIsLeft() {
        assertTrue(MinigameParser.hasRunningLines("BEDWARS", Arrays.asList("R Red: 2 YOU", "B Blue: 1")));
        assertFalse(MinigameParser.isTeamRow("Map: Lighthouse"));
    }

    @Test
    void waitingForAnotherGameEndsTheOneThatWasLeft() {
        GameLifecycle game = new GameLifecycle();
        game.observeSidebar("BEDWARS", true, 0);
        game.chat(MinigameParser.parseChat("Bob was killed by Alice.", "Alice"), "Alice");
        game.pause(1000);
        assertNull(game.visibleMode());
        game.waitingRoom();
        assertEquals(1, game.stats("BEDWARS").losses);
        game.observeSidebar("BEDWARS", true, 2000);
        assertEquals(0, game.kills());
        assertEquals("BEDWARS", game.visibleMode());
    }
}
