package dev.pulse.client.modules.social;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SocialLogicTest {
    @Test void masksWholeNamesEvenAfterFormattingCodes() {
        Map<String, String> names = new HashMap<>();
        names.put("Alice", "You");
        names.put("Bob_1", "Player1");
        TextMasker masker = new TextMasker(names, null, false);
        assertEquals("\u00a7aYou\u00a7r hit Player1", masker.mask("\u00a7aAlice\u00a7r hit bob_1"));
        assertEquals("Alice2 MyAlice", masker.mask("Alice2 MyAlice"));
        assertEquals("<You> hi", masker.mask("<Alice> hi"));
        assertEquals("10.0.0.1", masker.mask("10.0.0.1"));
    }

    @Test void masksAddresses() {
        TextMasker masker = new TextMasker(Collections.<String, String>emptyMap(), "mc.example.net:25565", true);
        String hidden = TextMasker.HIDDEN_ADDRESS;
        assertEquals("join " + hidden + " now", masker.mask("join 192.168.0.12:25565 now"));
        assertEquals(hidden, masker.mask("play.Example.net"));
        assertEquals("\u00a7e" + hidden, masker.mask("\u00a7ewww.exam\u00a7eple.net"));
        assertEquals("version 1.8.9", masker.mask("version 1.8.9"));
    }

    @Test void findsBaseDomain() {
        assertEquals("example.net", TextMasker.baseDomain("a.b.example.net"));
        assertEquals("example.co.uk", TextMasker.baseDomain("mc.example.co.uk"));
        assertNull(TextMasker.baseDomain("127.0.0.1:25565"));
        assertNull(TextMasker.baseDomain("localhost"));
    }

    @Test void friendsPersistAndSort(@TempDir Path dir) {
        FriendsStore store = new FriendsStore(dir.resolve("friends.json"), Runnable::run);
        assertTrue(store.put("Zoe", "builder", "Guild", true));
        assertTrue(store.put("adam", "", " ", false));
        assertFalse(store.put("not a name", "", "", false));
        assertTrue(store.put("ZOE", "miner", "Guild", true));
        FriendsStore reopened = new FriendsStore(dir.resolve("friends.json"), Runnable::run);
        assertEquals(2, reopened.all().size());
        assertEquals("ZOE", reopened.search("", null).get(0).name);
        assertEquals("miner", reopened.get("zoe").note);
        assertEquals(FriendsStore.DEFAULT_CATEGORY, reopened.get("Adam").category);
        assertEquals(1, reopened.search("MINER", "guild").size());
        reopened.remove("Zoe");
        assertFalse(reopened.contains("zoe"));
    }

    @Test void presenceIsQuietWhileJoining() {
        PresenceTracker tracker = new PresenceTracker();
        tracker.reset(1000);
        tracker.update(new HashSet<>(Collections.singleton("A")), 500);
        assertTrue(tracker.joined().isEmpty());
        tracker.update(new HashSet<>(Collections.singleton("B")), 1500);
        assertEquals(Collections.singleton("B"), tracker.joined());
        assertEquals(Collections.singleton("A"), tracker.left());
        tracker.update(new HashSet<>(Collections.singleton("B")), 2000);
        assertTrue(tracker.joined().isEmpty() && tracker.left().isEmpty());
    }
}
