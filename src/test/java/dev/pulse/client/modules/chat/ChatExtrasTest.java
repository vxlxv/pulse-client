package dev.pulse.client.modules.chat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChatExtrasTest {
    @Test void calculatorFollowsTheUsualOrder() {
        assertEquals("= 14", ChatCalculator.answer("=2+3*4"));
        assertEquals("= 20", ChatCalculator.answer("= (2 + 3) * 4"));
        assertEquals("= 512", ChatCalculator.answer("=2^3^2"));
        assertEquals("= -4", ChatCalculator.answer("=-2^2"));
        assertEquals("= 2.5", ChatCalculator.answer("=5/2"));
        assertEquals("= 0.3", ChatCalculator.answer("=0.1+0.2"));
        assertEquals("= 204", ChatCalculator.answer("=3s+12"));
        assertEquals("= 1500", ChatCalculator.answer("=1,5k"));
        assertEquals("= 100", ChatCalculator.answer("=100"));
    }

    @Test void calculatorStaysSilentWithoutACompleteSum() {
        for (String typed : new String[] {"", "2+2", "=", "=2+", "=(2", "=2)", "=abc", "=1/0", "=0/0", "=1..2", "=2 3 x"}) assertEquals("", ChatCalculator.answer(typed), typed);
        StringBuilder deep = new StringBuilder("=");
        for (int i = 0; i < 5000; i++) deep.append('(');
        assertEquals("", ChatCalculator.answer(deep.toString()));
        assertEquals("", ChatCalculator.answer(deep.toString().replace('(', '-')));
    }

    @Test void onlyOthersCanMentionYou() {
        assertTrue(ChatMentions.mentions("<Alex> hi steve!", "Steve", ""));
        assertTrue(ChatMentions.mentions("[VIP] Alex: Steve, come", "Steve", ""));
        assertFalse(ChatMentions.mentions("<Steve> I am Steve", "Steve", ""));
        assertFalse(ChatMentions.mentions("[VIP] Steve: hello", "Steve", ""));
        assertFalse(ChatMentions.mentions("Steve joined the game", "Steve", ""));
        assertFalse(ChatMentions.mentions("<Alex> Steven is here", "Steve", ""));
        assertFalse(ChatMentions.mentions("<Alex> Steve_2 is here", "Steve", ""));
        assertTrue(ChatMentions.mentions("<Alex> anyone trading?", "Steve", "party; trading"));
        assertFalse(ChatMentions.mentions("<Alex> hello", "Steve", " ; "));
    }

    @Test void repeatedMessagesAreCounted() {
        CompactChat compact = new CompactChat();
        assertEquals(1, compact.arrived("a", 1000));
        assertEquals(2, compact.arrived("a", 2000));
        assertEquals(3, compact.arrived("a", 61_000));
        assertEquals(1, compact.arrived("b", 61_500));
        assertEquals(1, compact.arrived("a", 62_000));
        assertEquals(1, compact.arrived("a", 200_000));
        assertEquals(1, compact.arrived(" ", 200_001));
        assertEquals(1, compact.arrived(" ", 200_002));
    }

    @Test void wordFilterReadsWordsAndPatterns() {
        assertEquals(2, ChatWordFilter.parse("buy now; /free (coins|gems)/ ; ; /broken(/").size());
        assertTrue(ChatWordFilter.parse("buy now").get(0).test("BUY NOW at my shop"));
        assertTrue(ChatWordFilter.parse("/free (coins|gems)/").get(0).test("Free gems here"));
        assertTrue(ChatWordFilter.parse("").isEmpty());
    }
}
