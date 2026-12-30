package dev.pulse.client.modules.social;

import dev.pulse.client.PulseClient;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.service.Privacy;
import dev.pulse.client.service.Texts;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.Setting;
import dev.pulse.client.setting.TextSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** Hides identifying information everywhere the game draws text, so it is also absent from recordings and screenshots. */
public final class StreamMode extends Module implements Privacy.Policy {
    private static final Pattern POSITION = Pattern.compile("^(\u00a7.)*(XYZ:|Block:|Chunk:|Section-relative:|Chunk-relative:|Targeted )");
    private static volatile TextMasker active;
    private static StreamMode instance;

    private final BooleanSetting ownName = add(new BooleanSetting("ownName", "Hide your name", "Replace your username everywhere", true));
    private final TextSetting alias = add(new TextSetting("alias", "Shown instead", "Name to show in place of yours", "You", 16), ownName::on);
    private final BooleanSetting otherNames = add(new BooleanSetting("otherNames", "Hide other players", "Replace other usernames with numbered players", false));
    private final BooleanSetting addresses = add(new BooleanSetting("addresses", "Hide server address", "Replace the server's address and any IP address", true));
    private final BooleanSetting coordinates = add(new BooleanSetting("coordinates", "Hide coordinates", "Also removes them from the F3 screen", true));
    private final BooleanSetting chat = add(new BooleanSetting("chat", "Hide chat", "Do not draw the chat at all", false));
    private final BooleanSetting notifications = add(new BooleanSetting("notifications", "Hide notifications", "Suppress Pulse toasts", true));
    private final BooleanSetting music = add(new BooleanSetting("music", "Hide music", "Hide what you are listening to", false));

    private final Map<String, String> aliases = new LinkedHashMap<>();
    private String server;
    private int ticks;

    public StreamMode() {
        super("stream_mode", "Stream Mode", "Hides names, addresses, coordinates and other private details while you stream or record", Category.UTILITY, "video");
        instance = this;
    }

    @Override public String[] keywords() { return new String[] {"privacy", "streamer", "hide", "nick"}; }

    /** Called for every string the game draws. Costs one field read while Stream Mode is off. */
    public static boolean isMasking() { return active != null; }

    public static String filter(String text) {
        TextMasker masker = active;
        return masker == null ? text : masker.mask(text);
    }

    @Override protected void onEnable() {
        rebuild();
        Privacy.install(this);
    }

    @Override protected void onDisable() {
        active = null;
        aliases.clear();
        Privacy.install(null);
    }

    @Override protected void onSettingChanged(Setting<?> setting) {
        if (isEnabled()) rebuild();
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && ticks++ % 20 == 0 && namesChanged()) rebuild();
    }

    private static StreamMode running() { return instance != null && instance.isEnabled() ? instance : null; }

    public static boolean hidesChat() {
        StreamMode mode = running();
        return mode != null && mode.chat.on();
    }

    /** Lines of the F3 screen without the position. */
    public static List<String> debugLines(List<String> lines) {
        StreamMode mode = running();
        if (mode == null || !mode.coordinates.on()) return lines;
        return lines.stream().filter(line -> line == null || !POSITION.matcher(line).find()).toList();
    }

    /** The same text with names and addresses replaced. Formatting is kept where the length of a run did not change. */
    public static FormattedCharSequence filter(FormattedCharSequence text) {
        TextMasker masker = active;
        if (masker == null) return text;
        StringBuilder plain = new StringBuilder();
        List<Style> styles = new ArrayList<>();
        text.accept((index, style, code) -> {
            plain.appendCodePoint(code);
            for (int i = 0; i < Character.charCount(code); i++) styles.add(style);
            return true;
        });
        String before = plain.toString();
        String after = masker.mask(before);
        if (after.equals(before)) return text;
        // Characters keep the style of their counterpart, counted from the nearer end of the changed stretch.
        int same = 0;
        while (same < Math.min(before.length(), after.length()) && before.charAt(same) == after.charAt(same)) same++;
        List<FormattedCharSequence> parts = new ArrayList<>();
        for (int i = 0; i < after.length(); ) {
            int code = after.codePointAt(i);
            int from = i < same ? i : Math.max(same, before.length() - (after.length() - i));
            parts.add(FormattedCharSequence.codepoint(code, styles.get(Math.min(from, styles.size() - 1))));
            i += Character.charCount(code);
        }
        return FormattedCharSequence.composite(parts);
    }

    private static Collection<PlayerInfo> players() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player == null ? List.<PlayerInfo>of() : mc.player.connection.getOnlinePlayers();
    }

    private boolean namesChanged() {
        if (!java.util.Objects.equals(server, PulseClient.session().server())) return true;
        if (!otherNames.on()) return false;
        for (PlayerInfo info : players()) if (!aliases.containsKey(info.getProfile().name())) return true;
        return false;
    }

    private void rebuild() {
        String current = PulseClient.session().server();
        if (!java.util.Objects.equals(server, current) || !otherNames.on()) aliases.clear();
        server = current;
        String own = Texts.ownName();
        aliases.remove(own);
        // Numbers stay with a player until you leave, so viewers can still follow a conversation.
        if (otherNames.on()) {
            for (PlayerInfo info : players()) {
                String name = info.getProfile().name();
                if (name != null && !name.equals(own)) aliases.putIfAbsent(name, "Player" + (aliases.size() + 1));
            }
        }
        Map<String, String> all = new LinkedHashMap<>(aliases);
        if (ownName.on()) all.put(own, alias.get().isEmpty() ? "You" : alias.get());
        active = new TextMasker(all, server, addresses.on());
    }

    @Override public String playerName(String name) { return filter(name); }
    @Override public String server(String address) { return addresses.on() ? TextMasker.HIDDEN_ADDRESS : address; }
    @Override public String text(String text) { return filter(text); }
    @Override public boolean hideCoordinates() { return coordinates.on(); }
    @Override public boolean hideNotifications() { return notifications.on(); }
    @Override public boolean hideMusic() { return music.on(); }
}
