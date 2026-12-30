package dev.pulse.client.modules.chat;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.NumberSetting;
import dev.pulse.client.setting.Setting;

/** Values read by ChatComponentMixin while enabled. */
public final class ChatStyle extends Module {
    public final ColorSetting background = add(new ColorSetting("background", "Background", "Includes opacity", 0x80000000));
    public final ColorSetting text = add(new ColorSetting("text", "Default text colour", "For text the server did not colour", 0xFFFFFFFF));
    public final BooleanSetting shadow = add(new BooleanSetting("shadow", "Text shadow", "", true));
    public final NumberSetting scale = add(new NumberSetting("scale", "Scale", "", 1, 0.5, 1.5, 0.05, "x"));
    public final NumberSetting width = add(new NumberSetting("width", "Width", "Vanilla allows up to 320", 320, 120, 600, 10, " px"));
    public final NumberSetting history = add(new NumberSetting("history", "History", "Messages to keep; vanilla keeps 100", 500, 100, 1000, 50));
    public final BooleanSetting keep = add(new BooleanSetting("keep", "Keep after disconnecting", "Do not clear the chat when you leave a server", false));

    public ChatStyle() {
        super("chat_style", "Chat Styling", "Background, colour, size and history length of the chat", Category.SOCIAL, "palette");
    }

    @Override protected void onEnable() { ChatState.refresh(); }
    @Override protected void onDisable() { ChatState.refresh(); }

    @Override protected void onSettingChanged(Setting<?> setting) {
        if (isEnabled() && setting != history && setting != keep && setting != background) ChatState.refresh();
    }
}
