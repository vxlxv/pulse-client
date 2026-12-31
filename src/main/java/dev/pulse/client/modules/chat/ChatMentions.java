package dev.pulse.client.modules.chat;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.service.Privacy;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.TextSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.ResourceLocation;

import java.util.regex.Pattern;

public final class ChatMentions extends Module {
    private final TextSetting words = add(new TextSetting("words", "Other words", "Separate with ;   Your own name always counts", "", 200));
    private final BooleanSetting mark = add(new BooleanSetting("mark", "Mark the message", "A gold arrow in front of it", true));
    private final BooleanSetting sound = add(new BooleanSetting("sound", "Sound", "", true));
    private final BooleanSetting toast = add(new BooleanSetting("toast", "Notification", "", false));

    public ChatMentions() {
        super("chat_mentions", "Chat Mentions", "Tells you when another player writes your name in the chat", Category.SOCIAL, "at-sign");
    }

    /** Whether somebody else's chat message contains one of the words as a whole word. */
    static boolean mentions(String plain, String ownName, String words) {
        int split = separator(plain);
        if (split < 0 || contains(plain.substring(0, split), ownName)) return false;
        String text = plain.substring(split);
        if (contains(text, ownName)) return true;
        for (String word : words.split(";")) if (contains(text, word.trim())) return true;
        return false;
    }

    /** End of the sender's part in "<Name> text" or "[Rank] Name: text", or -1. */
    private static int separator(String plain) {
        if (plain.startsWith("<")) return plain.indexOf('>');
        int colon = plain.indexOf(": ");
        return colon > 0 && colon <= 60 ? colon : -1;
    }

    private static boolean contains(String text, String word) {
        if (word.isEmpty()) return false;
        return Pattern.compile("(?<![\\p{L}\\p{N}_])" + Pattern.quote(word) + "(?![\\p{L}\\p{N}_])", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE).matcher(text).find();
    }

    boolean matches(String plain) { return isEnabled() && mentions(plain, Minecraft.getMinecraft().getSession().getUsername(), words.get()); }

    boolean marks(String plain) { return mark.on() && matches(plain); }

    void arrived(String plain) {
        if (!matches(plain)) return;
        if (sound.on()) Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("note.pling"), 1.6f));
        if (toast.on()) PulseClient.notifications().info("at-sign", "You were mentioned", Privacy.get().text(plain));
    }
}
