package dev.pulse.client.modules.chat;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.service.Privacy;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.ResourceLocation;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class WhisperAlert extends Module {
    private static final Pattern WHISPER = Pattern.compile("^(?:\\[?(?:From|Von) (?:\\[[^\\]]*\\] ?)?(\\w{1,16})\\]?: |(?:\\[[^\\]]*\\] ?)?(\\w{1,16}) (?:whispers to you|fl\u00fcstert dir zu|fl\u00fcstert dir): |\\[(?:\\[[^\\]]*\\] ?)?(\\w{1,16}) -> (?:me|you|mir|dir)\\] ).*");

    private final BooleanSetting sound = add(new BooleanSetting("sound", "Sound", "", true));
    private final BooleanSetting toast = add(new BooleanSetting("toast", "Notification", "Hidden text in Stream Mode", true));

    public WhisperAlert() {
        super("whisper_alert", "Whisper Alert", "Tells you when somebody sends you a private message", Category.SOCIAL, "message-circle");
    }

    /** Who sent the private message, or null if it is none. */
    static String sender(String plain) {
        Matcher matcher = WHISPER.matcher(plain);
        if (!matcher.matches()) return null;
        for (int group = 1; group <= 3; group++) if (matcher.group(group) != null) return matcher.group(group);
        return null;
    }

    void arrived(String plain) {
        String sender = isEnabled() ? sender(plain) : null;
        if (sender == null) return;
        if (sound.on()) Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("random.orb"), 0.8f));
        if (toast.on()) PulseClient.notifications().info("message-circle", "Private message", Privacy.get().text("From " + sender));
    }
}
