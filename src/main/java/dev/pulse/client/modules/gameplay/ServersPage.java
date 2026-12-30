package dev.pulse.client.modules.gameplay;

import dev.pulse.client.PulseClient;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.FormattedText;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.service.Privacy;
import dev.pulse.client.service.Tasks;
import dev.pulse.client.ui.MenuPage;
import dev.pulse.client.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.multiplayer.GuiConnecting;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.network.OldServerPinger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


final class ServersPage implements MenuPage {
    private static final float ROW = 38;
    private static final long NOT_ANSWERED = -1;
    private static final long UNREACHABLE = -2;

    private final ServerFavorites module;
    private final OldServerPinger pinger = new OldServerPinger();
    private String name = "";
    private String address = "";

    ServersPage(ServerFavorites module) { this.module = module; }

    @Override public String title() { return "Servers"; }
    @Override public String icon() { return "server"; }
    @Override public boolean isAvailable() { return module.isEnabled(); }
    @Override public void onOpen() { for (ServerData server : module.servers()) ping(server); }
    @Override public void onClose() { pinger.clearPendingNetworks(); }

    private void ping(ServerData server) {
        server.pingToServer = NOT_ANSWERED;
        server.populationInfo = "";
        server.serverMOTD = "";
        Tasks.network().execute(() -> {
            try {
                pinger.ping(server);
            } catch (Exception e) {
                // Unknown host, refused connection or an address that cannot be parsed all mean the same to the player.
                server.pingToServer = UNREACHABLE;
            }
        });
    }

    @Override public void draw(Ui ui, float x, float y, float w, float h) {
        pinger.pingPendingNetworks();
        Fonts.BOLD.draw("Servers", x, y, 13, Theme.TEXT);
        Fonts.REGULAR.draw("Your favourites, checked when you open this page", x, y + 18, 7, Theme.TEXT_FAINT);
        if (ui.button("servers.refresh", "Refresh", "refresh-cw", x + w - 72, y, 72, 20, Ui.Style.SECONDARY)) onOpen();
        float field = (w - 64 - 6) / 2;
        name = ui.textField("servers.name", name, "Name", null, 32, x, y + 34, field, 21);
        address = ui.textField("servers.address", address, "Address", null, 128, x + field + 6, y + 34, field, 21);
        boolean submit = ui.submitted("servers.name") || ui.submitted("servers.address");
        if (ui.button("servers.add", "Add", "plus", x + w - 58, y + 34, 58, 21, Ui.Style.PRIMARY) || submit) add();

        float top = y + 64;
        float height = h - 64;
        float start = ui.beginScroll("servers", x, top, w, height);
        if (module.servers().isEmpty()) Fonts.MEDIUM.drawCentered("Add a server above", x + w / 2, top + height / 2 - 8, 9, Theme.TEXT_FAINT);
        float ry = start;
        List<ServerData> shown = new ArrayList<>(module.servers());
        for (int i = 0; i < shown.size(); i++) {
            row(ui, shown.get(i), i, shown.size(), x, ry, w - 7);
            ry += ROW + 5;
        }
        ui.endScroll("servers", x, top, w, height, ry - start);
    }

    private void add() {
        String target = address.trim();
        if (target.isEmpty() || target.contains(" ")) {
            PulseClient.notifications().error("Address needed", "For example play.example.net");
            return;
        }
        ServerData server = new ServerData(name.trim().isEmpty() ? target : name.trim(), target, false);
        module.servers().add(server);
        module.save();
        ping(server);
        name = address = "";
    }

    private void row(Ui ui, ServerData server, int index, int count, float x, float y, float w) {
        String id = "server" + index;
        Render2D.rounded(x, y, w, ROW, 7, ui.hovered(x, y, w, ROW) ? 0xFF1D1D27 : 0xFF15151D);
        Fonts.BOLD.draw(Fonts.BOLD.trim(Privacy.get().text(server.serverName), 8.5f, w - 200), x + 10, y + 7, 8.5f, Theme.TEXT);
        Fonts.REGULAR.draw(Fonts.REGULAR.trim(Privacy.get().server(server.serverIP), 7, w - 200), x + 10, y + 21, 7, Theme.TEXT_MUTED);
        status(server, x + w - 116, y);
        if (ui.button(id + ".join", Minecraft.getMinecraft().theWorld == null ? "Join" : "Switch", null, x + w - 110, y + 10, 42, 18, Ui.Style.PRIMARY)) join(server);
        if (index > 0 && ui.iconButton(id + ".up", "chevron-up", "Move up", x + w - 62, y + 11, 16, Theme.TEXT_MUTED)) move(index, index - 1);
        if (index < count - 1 && ui.iconButton(id + ".down", "chevron-down", "Move down", x + w - 44, y + 11, 16, Theme.TEXT_MUTED)) move(index, index + 1);
        if (ui.iconButton(id + ".remove", "trash-2", "Remove", x + w - 22, y + 11, 16, Theme.DANGER)) {
            module.servers().remove(server);
            module.save();
        }
    }

    private static void status(ServerData server, float right, float y) {
        if (server.pingToServer >= 0) {
            int color = server.pingToServer < 80 ? Theme.SUCCESS : server.pingToServer < 180 ? Theme.WARNING : Theme.DANGER;
            Fonts.MEDIUM.drawRight(server.pingToServer + " ms", right, y + 8, 7.5f, color);
            String players = server.populationInfo == null ? "" : server.populationInfo;
            FormattedText.draw(players, right - FormattedText.width(players, 7), y + 20, 7, Theme.TEXT_MUTED);
        } else if (server.pingToServer == UNREACHABLE || server.serverMOTD != null && server.serverMOTD.contains("Can't connect")) {
            Fonts.MEDIUM.drawRight("Not reachable", right, y + 14, 7.5f, Theme.DANGER);
        } else {
            Fonts.MEDIUM.drawRight("Checking\u2026", right, y + 14, 7.5f, Theme.TEXT_FAINT);
        }
    }

    private void move(int from, int to) {
        Collections.swap(module.servers(), from, to);
        module.save();
    }

    private static void join(ServerData server) {
        Minecraft mc = Minecraft.getMinecraft();
        // GuiConnecting closes a single-player world itself. Logging out first can freeze the game, see HostGame.join.
        if (mc.theWorld != null && !mc.isIntegratedServerRunning()) mc.theWorld.sendQuittingDisconnectingPacket();
        mc.displayGuiScreen(new GuiConnecting(new GuiMainMenu(), mc, server));
    }
}
