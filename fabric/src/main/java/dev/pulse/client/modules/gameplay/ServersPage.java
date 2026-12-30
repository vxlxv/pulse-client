package dev.pulse.client.modules.gameplay;

import dev.pulse.client.PulseClient;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.FormattedText;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.service.Privacy;
import dev.pulse.client.service.Tasks;
import dev.pulse.client.service.Texts;
import dev.pulse.client.ui.MenuPage;
import dev.pulse.client.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerStatusPinger;
import net.minecraft.client.multiplayer.TransferState;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.network.EventLoopGroupHolder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class ServersPage implements MenuPage {
    private static final float ROW = 38;
    private static final long NOT_ANSWERED = -1;
    private static final long UNREACHABLE = -2;

    private final ServerFavorites module;
    private final ServerStatusPinger pinger = new ServerStatusPinger();
    private String name = "";
    private String address = "";

    ServersPage(ServerFavorites module) { this.module = module; }

    @Override public String title() { return "Servers"; }
    @Override public String icon() { return "server"; }
    @Override public boolean isAvailable() { return module.isEnabled(); }
    @Override public void onOpen() { for (ServerData server : module.servers()) ping(server); }
    @Override public void onClose() { pinger.removeAll(); }

    private void ping(ServerData server) {
        server.ping = NOT_ANSWERED;
        server.status = Component.empty();
        server.motd = Component.empty();
        Tasks.network().execute(() -> {
            try {
                pinger.pingServer(server, () -> { }, () -> { }, EventLoopGroupHolder.remote(Minecraft.getInstance().options.useNativeTransport()));
            } catch (Exception e) {
                // Unknown host, refused connection or an address that cannot be parsed all mean the same to the player.
                server.ping = UNREACHABLE;
            }
        });
    }

    @Override public void draw(Ui ui, float x, float y, float w, float h) {
        pinger.tick();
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
        ServerData server = new ServerData(name.trim().isEmpty() ? target : name.trim(), target, ServerData.Type.OTHER);
        module.servers().add(server);
        module.save();
        ping(server);
        name = address = "";
    }

    private void row(Ui ui, ServerData server, int index, int count, float x, float y, float w) {
        String id = "server" + index;
        Render2D.rounded(x, y, w, ROW, 7, ui.hovered(x, y, w, ROW) ? 0xFF1D1D27 : 0xFF15151D);
        Fonts.BOLD.draw(Fonts.BOLD.trim(Privacy.get().text(server.name), 8.5f, w - 200), x + 10, y + 7, 8.5f, Theme.TEXT);
        Fonts.REGULAR.draw(Fonts.REGULAR.trim(Privacy.get().server(server.ip), 7, w - 200), x + 10, y + 21, 7, Theme.TEXT_MUTED);
        status(server, x + w - 116, y);
        if (ui.button(id + ".join", Minecraft.getInstance().level == null ? "Join" : "Switch", null, x + w - 110, y + 10, 42, 18, Ui.Style.PRIMARY)) join(server);
        if (index > 0 && ui.iconButton(id + ".up", "chevron-up", "Move up", x + w - 62, y + 11, 16, Theme.TEXT_MUTED)) move(index, index - 1);
        if (index < count - 1 && ui.iconButton(id + ".down", "chevron-down", "Move down", x + w - 44, y + 11, 16, Theme.TEXT_MUTED)) move(index, index + 1);
        if (ui.iconButton(id + ".remove", "trash-2", "Remove", x + w - 22, y + 11, 16, Theme.DANGER)) {
            module.servers().remove(server);
            module.save();
        }
    }

    private static void status(ServerData server, float right, float y) {
        if (server.ping >= 0) {
            int color = server.ping < 80 ? Theme.SUCCESS : server.ping < 180 ? Theme.WARNING : Theme.DANGER;
            Fonts.MEDIUM.drawRight(server.ping + " ms", right, y + 8, 7.5f, color);
            String players = Texts.formatted(server.status);
            FormattedText.draw(players, right - FormattedText.width(players, 7), y + 20, 7, Theme.TEXT_MUTED);
        } else if (server.ping == UNREACHABLE || isUnreachable(server.motd)) {
            Fonts.MEDIUM.drawRight("Not reachable", right, y + 14, 7.5f, Theme.DANGER);
        } else {
            Fonts.MEDIUM.drawRight("Checking\u2026", right, y + 14, 7.5f, Theme.TEXT_FAINT);
        }
    }

    private void move(int from, int to) {
        Collections.swap(module.servers(), from, to);
        module.save();
    }

    /** The pinger reports failures as this message. */
    private static boolean isUnreachable(Component motd) {
        return motd != null && motd.getContents() instanceof TranslatableContents text && text.getKey().startsWith("multiplayer.status.cannot_");
    }

    private static void join(ServerData server) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) mc.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE);
        connect(new TitleScreen(), server);
    }

    static void connect(Screen parent, ServerData server) {
        ConnectScreen.startConnecting(parent, Minecraft.getInstance(), net.minecraft.client.multiplayer.resolver.ServerAddress.parseString(server.ip), server, false, (TransferState) null);
    }
}
