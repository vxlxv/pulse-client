package dev.pulse.client.modules.chat;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.Setting;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class ChatTimestamps extends Module {
    private final ModeSetting format = add(new ModeSetting("format", "Format", "", "24 hours", "12 hours"));
    private final BooleanSetting seconds = add(new BooleanSetting("seconds", "Seconds", "", false));
    private final ModeSetting color = add(new ModeSetting("color", "Colour", "Chat supports Minecraft's own colours", "Gray", "Dark gray", "White", "Aqua", "Light purple", "Gold"));

    public ChatTimestamps() {
        super("chat_timestamps", "Chat Timestamps", "Shows when each chat message arrived", Category.SOCIAL, "clock");
    }

    @Override protected void onEnable() { ChatState.refresh(); }
    @Override protected void onDisable() { ChatState.refresh(); }

    @Override protected void onSettingChanged(Setting<?> setting) {
        if (isEnabled() && setting != bind()) ChatState.refresh();
    }

    IChatComponent prefix(long time) {
        String text = "[" + format(time, ZoneId.systemDefault(), format.is("12 hours"), seconds.on()) + "] ";
        EnumChatFormatting formatting = EnumChatFormatting.getValueByName(color.get().toLowerCase(Locale.ROOT).replace(' ', '_'));
        return new ChatComponentText(text).setChatStyle(new ChatStyle().setColor(formatting));
    }

    static String format(long time, ZoneId zone, boolean twelveHour, boolean seconds) {
        String pattern = (twelveHour ? "h:mm" : "HH:mm") + (seconds ? ":ss" : "") + (twelveHour ? " a" : "");
        return DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH).format(Instant.ofEpochMilli(time).atZone(zone));
    }
}
