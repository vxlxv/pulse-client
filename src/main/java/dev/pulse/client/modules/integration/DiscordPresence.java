package dev.pulse.client.modules.integration;

import com.google.gson.JsonObject;
import dev.pulse.client.PulseClient;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.service.Privacy;
import dev.pulse.client.service.Tasks;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.Setting;
import dev.pulse.client.setting.TextSetting;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public final class DiscordPresence extends Module {
    /** Pulse's own Discord application. The id is public. */
    private static final String PULSE_APP = "1587856791071359129";
    private static final String PIPE = "\\\\.\\pipe\\discord-ipc-";

    final TextSetting applicationId = add(new TextSetting("applicationId", "Application ID", "Leave empty to use Pulse's own", "", 24));
    private final BooleanSetting showServer = add(new BooleanSetting("showServer", "Show server address", "Everyone who can see your profile will see it", false));
    private final BooleanSetting showSingleplayer = add(new BooleanSetting("showSingleplayer", "Show singleplayer", "Otherwise nothing is shown in singleplayer", true));
    private final BooleanSetting showElapsed = add(new BooleanSetting("showElapsed", "Show elapsed time", "", true));

    private volatile String activity;
    private DiscordConnection connection;
    private ScheduledFuture<?> worker;
    private int ticks;

    public DiscordPresence() {
        super("discord_presence", "Discord Rich Presence", "Shows in Discord what you are playing", Category.INTEGRATIONS, "radio");
    }

    static boolean isValidId(String id) { return id.matches("\\d{17,20}"); }

    /** Null while no valid application id is entered. */
    DiscordConnection connection() { return connection; }

    @Override protected void onEnable() { start(); }
    @Override protected void onDisable() { stop(); }

    @Override protected void onSettingChanged(Setting<?> setting) {
        if (setting == applicationId && isEnabled()) start();
    }

    private void start() {
        stop();
        String id = applicationId.get().trim();
        if (id.isEmpty()) id = PULSE_APP;
        if (!isValidId(id)) return;
        DiscordConnection opened = new DiscordConnection(PIPE, id);
        connection = opened;
        worker = Tasks.network().scheduleWithFixedDelay(() -> opened.pump(activity, System.currentTimeMillis()), 0, 1, TimeUnit.SECONDS);
    }

    private void stop() {
        if (worker != null) worker.cancel(false);
        if (connection != null) Tasks.network().execute(connection::close);
        worker = null;
        connection = null;
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ticks++ % 20 != 0) return;
        boolean inWorld = PulseClient.session().inWorld();
        boolean multiplayer = PulseClient.session().isMultiplayer();
        if (inWorld && !multiplayer && !showSingleplayer.on()) {
            activity = null;
            return;
        }
        String server = multiplayer && showServer.on() ? PulseClient.session().server() : null;
        // Stream Mode replaces the address; a placeholder would only look odd here.
        if (server != null && !server.equals(Privacy.get().server(server))) server = null;
        long since = inWorld ? PulseClient.session().joinedAt() : PulseClient.session().clientStart();
        activity = describe(inWorld, multiplayer, server, showElapsed.on() ? since : 0);
    }

    /** @param since start time in milliseconds, or 0 to leave it out */
    static String describe(boolean inWorld, boolean multiplayer, String server, long since) {
        JsonObject json = new JsonObject();
        json.addProperty("details", "Minecraft 1.8.9 with Pulse Client");
        json.addProperty("state", !inWorld ? "In the menu" : !multiplayer ? "Singleplayer" : server == null ? "Multiplayer" : "Playing on " + server);
        if (since > 0) {
            JsonObject timestamps = new JsonObject();
            timestamps.addProperty("start", since / 1000);
            json.add("timestamps", timestamps);
        }
        return json.toString();
    }
}
