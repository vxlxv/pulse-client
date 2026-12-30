package dev.pulse.client.service;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

import java.util.Optional;

/** Conversions between the game's text and plain strings. */
public final class Texts {
    private Texts() { }

    /** The text with formatting codes. Colours outside the sixteen named ones are written as a section sign and #rrggbb. */
    public static String formatted(Component text) {
        StringBuilder out = new StringBuilder();
        text.visit((style, part) -> {
            out.append(codes(style)).append(part);
            return Optional.empty();
        }, Style.EMPTY);
        return out.toString();
    }

    private static String codes(Style style) {
        StringBuilder out = new StringBuilder("\u00a7r");
        TextColor color = style.getColor();
        if (color != null) {
            ChatFormatting named = named(color);
            out.append(named != null ? named.toString() : String.format("\u00a7#%06x", color.getValue()));
        }
        if (style.isBold()) out.append(ChatFormatting.BOLD);
        if (style.isItalic()) out.append(ChatFormatting.ITALIC);
        if (style.isUnderlined()) out.append(ChatFormatting.UNDERLINE);
        if (style.isStrikethrough()) out.append(ChatFormatting.STRIKETHROUGH);
        return out.toString();
    }

    private static ChatFormatting named(TextColor color) {
        for (ChatFormatting format : ChatFormatting.values()) if (format.isColor() && format.getColor() == color.getValue()) return format;
        return null;
    }

    public static String plain(Component text) { return ChatFormatting.stripFormatting(text.getString()); }

    /** The account name of the player. */
    public static String ownName() { return Minecraft.getInstance().getUser().getName(); }

    public static void copy(String text) { Minecraft.getInstance().keyboardHandler.setClipboard(text); }
}
