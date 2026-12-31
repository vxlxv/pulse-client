package dev.pulse.client.service;

import net.minecraft.ChatFormatting;
import net.minecraft.world.scores.TeamColor;

import java.util.Locale;

/** The sixteen named colours. They come first in ChatFormatting, in the order of their numbers. */
public final class GameColors {
    private static final int COUNT = 16;

    private GameColors() { }

    /** 0 to 15, or -1 for formatting that is not a colour. */
    public static int id(ChatFormatting format) { return format.ordinal() < COUNT ? format.ordinal() : -1; }

    public static boolean isColor(ChatFormatting format, int rgb) { return id(format) >= 0 && TeamColor.VALUES.get(id(format)).rgb() == rgb; }

    public static ChatFormatting byName(String name) { return ChatFormatting.valueOf(name.toUpperCase(Locale.ROOT)); }
}
