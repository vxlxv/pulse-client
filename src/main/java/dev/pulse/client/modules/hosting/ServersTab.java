package dev.pulse.client.modules.hosting;

import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.ui.MenuPage;
import dev.pulse.client.ui.Ui;

/** One page for both: the own server, and the favourites while their module is on. */
public final class ServersTab implements MenuPage {
    private final MenuPage own;
    private final MenuPage favourites;
    private MenuPage current;

    public ServersTab(ServerHost host, MenuPage favourites) {
        this.own = new HostPanel(host);
        this.favourites = favourites;
        this.current = own;
    }

    @Override public String title() { return "Servers"; }
    @Override public String icon() { return "server"; }
    @Override public void onOpen() { current.onOpen(); }
    @Override public void onClose() { current.onClose(); }

    @Override public void draw(Ui ui, float x, float y, float w, float h) {
        if (current == favourites && !favourites.isAvailable()) show(own);
        current.draw(ui, x, y, w, h);
        if (!favourites.isAvailable()) return;
        choice(ui, own, "My server", x + 62, y - 1);
        choice(ui, favourites, "Favourites", x + 122, y - 1);
    }

    private void choice(Ui ui, MenuPage page, String label, float x, float y) {
        boolean selected = page == current;
        float t = ui.animate("servers:" + label, selected ? 1 : ui.hovered(x, y, 56, 16) ? 0.4f : 0, 14);
        Render2D.rounded(x, y, 56, 16, 5, Colors.alpha(Theme.primary(), 0.32 * t));
        Fonts.MEDIUM.drawCentered(label, x + 28, y + 3.5f, 7.5f, Colors.mix(Theme.TEXT_MUTED, Theme.TEXT, t));
        if (!selected && ui.clicked(x, y, 56, 16)) show(page);
    }

    /** For the in-client test, too. */
    public void show(MenuPage page) {
        current.onClose();
        current = page;
        current.onOpen();
    }
}
