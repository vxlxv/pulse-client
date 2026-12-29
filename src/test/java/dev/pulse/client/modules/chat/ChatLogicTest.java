package dev.pulse.client.modules.chat;

import org.junit.jupiter.api.Test;

import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChatLogicTest {
    @Test void sortsChannels() {
        assertEquals(ChatChannel.PLAYERS, ChatChannel.of("<Steve> hello"));
        assertEquals(ChatChannel.PLAYERS, ChatChannel.of("[VIP+] Steve: hello"));
        assertEquals(ChatChannel.PLAYERS, ChatChannel.of("Guild > [MVP] Steve [Officer]: hello"));
        assertEquals(ChatChannel.DIRECT, ChatChannel.of("From [VIP] Steve: hey"));
        assertEquals(ChatChannel.DIRECT, ChatChannel.of("Steve whispers to you: hey"));
        assertEquals(ChatChannel.DIRECT, ChatChannel.of("[me -> Steve] hey"));
        assertEquals(ChatChannel.SYSTEM, ChatChannel.of("Steve joined the game"));
        assertEquals(ChatChannel.SYSTEM, ChatChannel.of("The game starts in 5 seconds!"));
    }

    @Test void parsesOwnTabs() {
        List<ChatFilter> filters = ChatFilter.parse("Guild = Guild >; Trade=/wts|wtb/; Bad=/(/; =x; Empty=; nonsense");
        assertEquals(2, filters.size());
        assertTrue(filters.get(0).accepts("guild > hi"));
        assertTrue(filters.get(1).accepts("WTB sword"));
        assertFalse(filters.get(1).accepts("hello"));
        StringBuilder huge = new StringBuilder("Big=/");
        for (int i = 0; i < ChatFilter.MAX_REGEX; i++) huge.append('a');
        assertTrue(ChatFilter.parse(huge.append('/').toString()).isEmpty());
    }

    @Test void formatsTimestamps() {
        long time = (13 * 60 + 5) * 60_000L + 9000;
        assertEquals("13:05", ChatTimestamps.format(time, ZoneOffset.UTC, false, false));
        assertEquals("1:05:09 PM", ChatTimestamps.format(time, ZoneOffset.UTC, true, true));
    }
}
