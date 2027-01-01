package dev.pulse.client.modules.chat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MessagesTest {
    @Test void emotesAreReplaced() {
        assertEquals("I \u2764 this \u2605\u2605", ChatEmotes.replace("I :heart: this :star::star:"));
        assertEquals("10:30:15 :unknown:", ChatEmotes.replace("10:30:15 :unknown:"));
        assertEquals(ChatEmotes.replace(":shrug:"), ChatEmotes.replace(ChatEmotes.replace(":shrug:")));
    }

    @Test void privateMessagesAreRecognised() {
        assertEquals("Alex", WhisperAlert.sender("Alex whispers to you: hi"));
        assertEquals("Alex", WhisperAlert.sender("From [MVP+] Alex: hi"));
        assertEquals("Alex", WhisperAlert.sender("From Alex: hi"));
        assertEquals("Alex", WhisperAlert.sender("[Alex -> me] hi"));
        assertEquals("Alex", WhisperAlert.sender("Alex fl\u00fcstert dir zu: hi"));
        for (String other : new String[] {"<Alex> From Steve: hi", "To Alex: hi", "You whisper to Alex: hi", "[me -> Alex] hi", "Alex: whispers to you: hi", ""}) assertNull(WhisperAlert.sender(other), other);
    }

    @Test void joinMessagesAreRecognised() {
        for (String join : new String[] {"Alex joined the game", "Alex left the game", "[MVP+] Alex joined the lobby!", "[+] Alex", "[-] [VIP] Alex", "Alex hat das Spiel verlassen"}) assertTrue(HideJoinMessages.isJoinMessage(join), join);
        for (String other : new String[] {"<Alex> Steve joined the game", "Alex: I left the game", "Alex has joined (5/16)!", "[+] 5 coins for Alex", "You joined the game as a guest"}) assertFalse(HideJoinMessages.isJoinMessage(other), other);
    }
}
