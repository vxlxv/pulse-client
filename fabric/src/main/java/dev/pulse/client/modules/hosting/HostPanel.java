package dev.pulse.client.modules.hosting;

import dev.pulse.client.PulseClient;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.service.Privacy;
import dev.pulse.client.service.Tasks;
import dev.pulse.client.setting.Setting;
import dev.pulse.client.ui.MenuPage;
import dev.pulse.client.ui.Ui;
import org.apache.logging.log4j.LogManager;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.util.List;

/** Start, open and manage the own server. */
final class HostPanel implements MenuPage {
    private static final String EULA = "https://aka.ms/MinecraftEULA";
    private static final int CARD = 0xFF15151D;

    private final ServerHost host;
    private String name = "";
    private String command = "";
    private boolean confirming;

    HostPanel(ServerHost host) { this.host = host; }

    @Override public String title() { return "Servers"; }
    @Override public String icon() { return "server"; }
    @Override public void onClose() { confirming = false; }

    @Override public void draw(Ui ui, float x, float y, float w, float h) {
        Fonts.BOLD.draw("Servers", x, y, 13, Theme.TEXT);
        Fonts.REGULAR.draw("Host Minecraft " + HostGame.VERSION + " on this computer. It stops when you close the game", x, y + 18, 7, Theme.TEXT_FAINT);
        serverCard(ui, x, y + 32, w);
        publicCard(ui, x, y + 78, w);
        float top = y + 128;
        float height = h - 128;
        float left = w * 0.47f;
        settings(ui, x, top, left, height);
        players(ui, x + left + 10, top, w - left - 10, height);
    }

    private void serverCard(Ui ui, float x, float y, float w) {
        card(x, y, w, 40);
        ServerHost.State state = host.state();
        if (!host.eulaAccepted()) {
            Fonts.BOLD.draw("Set up your own server", x + 12, y + 8, 8.5f, Theme.TEXT);
            Fonts.REGULAR.draw("Uses the official server from Mojang. Starting it means you accept the Minecraft EULA", x + 12, y + 22, 6.5f, Theme.TEXT_MUTED);
            if (ui.button("host.eula", "Read EULA", null, x + w - 158, y + 10, 62, 20, Ui.Style.SECONDARY)) browse();
            if (ui.button("host.accept", "Accept and start", null, x + w - 92, y + 10, 84, 20, Ui.Style.PRIMARY)) {
                host.acceptEula();
                host.start();
            }
            return;
        }
        int color = state == ServerHost.State.RUNNING ? Theme.SUCCESS : state != ServerHost.State.OFF ? Theme.WARNING : host.problem().isEmpty() ? Theme.TEXT_FAINT : Theme.DANGER;
        Render2D.circle(x + 15, y + 13.5f, 3, color);
        Fonts.BOLD.draw(headline(state), x + 24, y + 8, 8.5f, Theme.TEXT);
        String detail = detail(state);
        Fonts.REGULAR.draw(Fonts.REGULAR.trim(detail, 7, w - 150), x + 24, y + 22, 7, state == ServerHost.State.OFF && !host.problem().isEmpty() ? Theme.DANGER : Theme.TEXT_MUTED);
        if (state == ServerHost.State.PREPARING) {
            Render2D.rounded(x + 24, y + 33, w - 160, 2.5f, 1.2f, 0xFF2B2B38);
            Render2D.horizontalGradient(x + 24, y + 33, Math.max(2.5f, (w - 160) * host.progress()), 2.5f, 1.2f, Theme.primary(), Theme.secondary());
        }
        if (state == ServerHost.State.OFF) {
            if (ui.button("host.start", "Start", "play", x + w - 74, y + 10, 66, 20, Ui.Style.PRIMARY)) host.start();
        } else if (state != ServerHost.State.STOPPING) {
            if (ui.button("host.stop", state == ServerHost.State.PREPARING ? "Cancel" : "Stop", "square", x + w - 64, y + 10, 56, 20, Ui.Style.DANGER)) host.stop();
            if (state == ServerHost.State.RUNNING && ui.button("host.join", "Join", null, x + w - 112, y + 10, 44, 20, Ui.Style.PRIMARY)) host.join();
        }
    }

    private String headline(ServerHost.State state) {
        switch (state) {
            case PREPARING: return "Downloading the server";
            case STARTING: return "Starting";
            case RUNNING:
                int count = host.players().size();
                return "Running with " + count + (count == 1 ? " player" : " players");
            case STOPPING: return "Saving the world";
            default: return host.problem().isEmpty() ? "Your server is off" : "The server is not running";
        }
    }

    private String detail(ServerHost.State state) {
        switch (state) {
            case PREPARING: return "From Mojang, only the first time";
            case STARTING: return "The first start creates the world. If Windows asks, allow Java in the firewall";
            case RUNNING: return "In your home network: " + Privacy.get().server(host.localAddress());
            case STOPPING: return "One moment";
            default: return host.problem().isEmpty() ? "Press Start, then invite your friends" : host.problem();
        }
    }

    private void publicCard(Ui ui, float x, float y, float w) {
        card(x, y, w, 42);
        boolean running = host.state() == ServerHost.State.RUNNING;
        ServerHost.Reach reach = host.reach();
        Fonts.icon("globe", x + 11, y + 9, 9, reach == ServerHost.Reach.PUBLIC ? Theme.SUCCESS : Theme.TEXT_MUTED);
        if (!running) confirming = false;
        if (confirming && reach == ServerHost.Reach.PRIVATE) {
            Fonts.BOLD.draw("Open your server to the internet?", x + 26, y + 8, 8.5f, Theme.TEXT);
            Fonts.REGULAR.draw("Everyone you give the address to learns the internet address of your home.", x + 26, y + 20, 6.5f, Theme.WARNING);
            Fonts.REGULAR.draw(host.settings().invitedOnly.on() ? "Only invited players can join." : "Anyone who finds it can join. Consider inviting players instead.", x + 26, y + 29, 6.5f, Theme.WARNING);
            if (ui.button("host.cancel", "Cancel", null, x + w - 126, y + 11, 48, 20, Ui.Style.SECONDARY)) confirming = false;
            if (ui.button("host.confirm", "Make public", null, x + w - 74, y + 11, 66, 20, Ui.Style.PRIMARY)) {
                confirming = false;
                host.openToInternet();
            }
            return;
        }
        String title = "Public";
        String first = "Lets friends join from anywhere, through a port your router opens";
        String second = "";
        int color = Theme.TEXT_MUTED;
        if (!running) first = "Start the server first. Then friends can join from anywhere";
        else if (reach == ServerHost.Reach.OPENING) first = "Asking your router\u2026";
        else if (reach == ServerHost.Reach.PUBLIC) {
            title = "Public at " + Privacy.get().server(host.publicAddress());
            first = "Send this address to your friends. It can change when your router reconnects";
        } else if (reach == ServerHost.Reach.BLOCKED) {
            title = "Not reachable from the internet";
            color = Theme.WARNING;
            String[] lines = wrap(host.reachProblem(), 6.5f, w - 110);
            first = lines[0];
            second = lines[1];
        }
        Fonts.BOLD.draw(title, x + 26, y + 8, 8.5f, Theme.TEXT);
        Fonts.REGULAR.draw(first, x + 26, y + 20, 6.5f, color);
        Fonts.REGULAR.draw(second, x + 26, y + 29, 6.5f, color);
        if (!running) return;
        if (reach == ServerHost.Reach.PUBLIC) {
            if (ui.iconButton("host.copy", "copy", "Copy the address", x + w - 88, y + 13, 16, Theme.TEXT_MUTED)) {
                HostGame.copy(host.publicAddress());
                PulseClient.notifications().success("Address copied", "Send it to your friends");
            }
            if (ui.button("host.private", "Make private", null, x + w - 70, y + 11, 62, 20, Ui.Style.SECONDARY)) host.closeToInternet();
        } else if (reach == ServerHost.Reach.PRIVATE) {
            if (ui.button("host.public", "Make public", null, x + w - 74, y + 11, 66, 20, Ui.Style.SECONDARY)) confirming = true;
        } else if (reach == ServerHost.Reach.BLOCKED && ui.button("host.again", "Try again", null, x + w - 66, y + 11, 58, 20, Ui.Style.SECONDARY)) {
            host.openToInternet();
        }
    }

    /** Two lines at most; the second is cut if the text is longer. */
    private static String[] wrap(String text, float size, float width) {
        int split = text.length();
        while (split > 0 && Fonts.REGULAR.width(text.substring(0, split), size) > width) split = text.lastIndexOf(' ', split - 1);
        if (split <= 0 || split == text.length()) return new String[] {text, ""};
        return new String[] {text.substring(0, split), Fonts.REGULAR.trim(text.substring(split + 1), size, width)};
    }

    private void settings(Ui ui, float x, float y, float w, float h) {
        boolean running = host.state() != ServerHost.State.OFF;
        Fonts.MEDIUM.draw(running ? "Settings, for the next start" : "Settings", x, y, 7.5f, Theme.TEXT_MUTED);
        float top = y + 13;
        float start = ui.beginScroll("host.settings", x, top, w, h - 13);
        float sy = start;
        for (Setting<?> setting : host.settings().settings()) if (setting.isVisible()) sy += ui.setting("host", setting, x, sy, w - 8);
        ui.endScroll("host.settings", x, top, w, h - 13, sy - start);
    }

    private void players(Ui ui, float x, float y, float w, float h) {
        HostSettings settings = host.settings();
        boolean invitedOnly = settings.invitedOnly.on();
        Fonts.MEDIUM.draw("Only invited players can join", x, y + 1, 8, Theme.TEXT);
        if (ui.toggle("host.invitedOnly", invitedOnly, x + w - 22, y)) host.setInvitedOnly(!invitedOnly);
        float py = y + 17;
        if (invitedOnly) {
            name = ui.textField("host.name", name, "Player name", "user-plus", 16, x, py, w - 50, 18);
            boolean submit = ui.submitted("host.name");
            if ((ui.button("host.invite", "Invite", null, x + w - 46, py, 46, 18, Ui.Style.PRIMARY) || submit) && !name.trim().isEmpty()) {
                if (host.invite(name.trim())) name = "";
                else PulseClient.notifications().error("Not added", "Already invited, or not a Minecraft name");
            }
            py += 22;
            py += names(ui, settings.invited(), x, py, w) + 4;
        }
        console(ui, x, py, w, y + h - py);
    }

    /** Names in rows, green while they are playing. Returns the height. */
    private float names(Ui ui, List<String> names, float x, float y, float w) {
        if (names.isEmpty()) {
            Fonts.REGULAR.draw("Nobody yet. You can always join yourself", x, y + 2, 6.5f, Theme.TEXT_FAINT);
            return 12;
        }
        List<String> online = host.players();
        float height = 28;
        float start = ui.beginScroll("host.names", x, y, w, height);
        float nx = x;
        float ny = start;
        for (String player : names) {
            String shown = Privacy.get().playerName(player);
            float width = Fonts.MEDIUM.width(shown, 6.5f) + 22;
            if (nx + width > x + w - 8 && nx > x) {
                nx = x;
                ny += 14;
            }
            Render2D.rounded(nx, ny, width, 12, 6, 0xFF1D1D27);
            Fonts.MEDIUM.draw(shown, nx + 6, ny + 2, 6.5f, online.contains(player) ? Theme.SUCCESS : Theme.TEXT);
            if (ui.iconButton("host.remove." + player, "x", "Remove", nx + width - 12, ny + 1, 10, Theme.TEXT_FAINT)) host.uninvite(player);
            nx += width + 4;
        }
        ui.endScroll("host.names", x, y, w, height, ny + 14 - start);
        return height;
    }

    private void console(Ui ui, float x, float y, float w, float h) {
        boolean running = host.state() == ServerHost.State.RUNNING;
        float text = running ? h - 21 : h;
        Render2D.rounded(x, y, w, text, 6, 0xFF0B0B10);
        List<String> lines = host.log().last((int) ((text - 6) / 8.5f));
        if (lines.isEmpty()) Fonts.REGULAR.draw("Server messages appear here", x + 7, y + 5, 6.5f, Theme.TEXT_FAINT);
        float ly = y + 4;
        for (String line : lines) {
            Fonts.REGULAR.draw(Fonts.REGULAR.trim(Privacy.get().text(line), 6.5f, w - 14), x + 7, ly, 6.5f, Theme.TEXT_MUTED);
            ly += 8.5f;
        }
        if (!running) return;
        command = ui.textField("host.command", command, "Command, for example time set day", "terminal", 200, x, y + h - 18, w, 18);
        if (ui.submitted("host.command") && !command.trim().isEmpty()) {
            host.command(command.trim());
            command = "";
        }
    }

    private static void card(float x, float y, float w, float h) {
        Render2D.rounded(x, y, w, h, 7, CARD);
        Render2D.outline(x, y, w, h, 7, 0.6f, Colors.alpha(Theme.BORDER, 0.7));
    }

    private static void browse() {
        Tasks.network().execute(() -> {
            try {
                Desktop.getDesktop().browse(URI.create(EULA));
            } catch (IOException | UnsupportedOperationException e) {
                LogManager.getLogger("Pulse/Host").warn("No browser: {}", e.toString());
                Tasks.onMainThread(() -> HostGame.copy(EULA));
                PulseClient.notifications().info("copy", "No browser found", "The address of the EULA is copied");
            }
        });
    }
}
