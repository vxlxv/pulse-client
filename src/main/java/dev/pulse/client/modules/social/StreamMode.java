package dev.pulse.client.modules.social;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.service.Privacy;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.Setting;
import dev.pulse.client.setting.TextSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/** Hides identifying information everywhere the game draws text, so it is also absent from recordings and screenshots. */
public final class StreamMode extends Module implements Privacy.Policy {
    private static volatile TextMasker active;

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
    }

    @Override public String[] keywords() { return new String[] {"privacy", "streamer", "hide", "nick"}; }

    /** Called for every string the game draws. Costs one field read while Stream Mode is off. */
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

    @SubscribeEvent public void onChat(RenderGameOverlayEvent.Chat event) {
        if (chat.on()) event.setCanceled(true);
    }

    @SubscribeEvent public void onDebugText(RenderGameOverlayEvent.Text event) {
        if (!coordinates.on()) return;
        event.left.removeIf(line -> line != null && (line.startsWith("XYZ:") || line.startsWith("Block:") || line.startsWith("Chunk:")));
        event.right.removeIf(line -> line != null && line.startsWith("Looking at:"));
    }

    private static Collection<NetworkPlayerInfo> players() {
        Minecraft mc = Minecraft.getMinecraft();
        return mc.thePlayer == null ? java.util.Collections.<NetworkPlayerInfo>emptyList() : mc.thePlayer.sendQueue.getPlayerInfoMap();
    }

    private boolean namesChanged() {
        if (!java.util.Objects.equals(server, PulseClient.session().server())) return true;
        if (!otherNames.on()) return false;
        for (NetworkPlayerInfo info : players()) if (!aliases.containsKey(info.getGameProfile().getName())) return true;
        return false;
    }

    private void rebuild() {
        String current = PulseClient.session().server();
        if (!java.util.Objects.equals(server, current) || !otherNames.on()) aliases.clear();
        server = current;
        String own = Minecraft.getMinecraft().getSession().getUsername();
        aliases.remove(own);
        // Numbers stay with a player until you leave, so viewers can still follow a conversation.
        if (otherNames.on()) {
            for (NetworkPlayerInfo info : players()) {
                String name = info.getGameProfile().getName();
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
