package dev.pulse.client.modules.hosting;

import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.NumberSetting;
import dev.pulse.client.setting.SettingGroup;
import dev.pulse.client.setting.TextSetting;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Options of the own server. Whether it is public is not remembered: each start begins private. */
public final class HostSettings extends SettingGroup {
    static final int DEFAULT_PORT = 25565;
    private static final Pattern PLAYER = Pattern.compile("\\w{1,16}");

    final TextSetting motd = add(new TextSetting("motd", "Name", "Shown in the server list", "A Pulse server", 59));
    final ModeSetting gameMode = add(new ModeSetting("gameMode", "Game mode", "For players who join for the first time", "Survival", "Creative", "Adventure"));
    final ModeSetting difficulty = add(new ModeSetting("difficulty", "Difficulty", "", "Normal", "Easy", "Hard", "Peaceful"));
    final BooleanSetting pvp = add(new BooleanSetting("pvp", "Players can fight", "", true));
    final NumberSetting slots = add(new NumberSetting("slots", "Places", "Most players at the same time", 10, 2, 50, 1));
    final NumberSetting distance = add(new NumberSetting("distance", "View distance", "In chunks. Less is easier on your computer", 8, 4, 16, 1));
    final NumberSetting memory = add(new NumberSetting("memory", "Memory", "On top of what the game itself uses", 2, 1, 8, 0.5, " GB"));
    final TextSetting port = add(new TextSetting("port", "Port", "Leave 25565 unless something else uses it", String.valueOf(DEFAULT_PORT), 5));
    final BooleanSetting invitedOnly = add(new BooleanSetting("invitedOnly", "Only invited players", "Off: anyone who knows the address can join", true), () -> false);
    private final TextSetting invited = add(new TextSetting("invited", "Invited", "", "", 4000), () -> false);

    public HostSettings() { super("hosting", "Own server", "The server you host on this computer"); }

    /** The port, or -1 if the text is not a usable one. Below 1024 other systems need special rights. */
    int port() {
        try {
            int number = Integer.parseInt(port.get().trim());
            return number >= 1024 && number <= 65535 ? number : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    List<String> invited() {
        List<String> names = new ArrayList<>();
        for (String name : invited.get().split(",")) if (isPlayerName(name)) names.add(name);
        return names;
    }

    /** False if the name is not valid or already invited. */
    boolean invite(String name) {
        List<String> names = invited();
        if (!isPlayerName(name)) return false;
        for (String known : names) if (known.equalsIgnoreCase(name)) return false;
        names.add(name);
        invited.set(String.join(",", names));
        return true;
    }

    void uninvite(String name) {
        List<String> names = invited();
        names.remove(name);
        invited.set(String.join(",", names));
    }

    /** Names end up in console commands, so nothing else may pass. */
    static boolean isPlayerName(String name) { return PLAYER.matcher(name).matches(); }
}
