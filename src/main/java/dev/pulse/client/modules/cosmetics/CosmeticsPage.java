package dev.pulse.client.modules.cosmetics;

import dev.pulse.client.module.Module;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.KeySetting;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.Setting;
import dev.pulse.client.ui.MenuPage;
import dev.pulse.client.ui.Ui;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/** Every cape and bandana to try on with one click. All of them are free. */
public final class CosmeticsPage implements MenuPage {
    private static final float DOLL = 92;
    private static final float GAP = 6;
    private static final int COLUMNS = 6;

    private final Cape cape;
    private final Bandana bandana;
    private final Map<String, Picture> pictures = new HashMap<>();
    /** The own colours may change while the page is open, so their pictures are painted again. */
    private String colors = "";

    public CosmeticsPage(Cape cape, Bandana bandana) {
        this.cape = cape;
        this.bandana = bandana;
    }

    @Override public String title() { return "Cosmetics"; }
    @Override public String icon() { return "shirt"; }
    @Override public void onOpen() { }

    @Override public void onClose() {
        for (Picture picture : pictures.values()) picture.close();
        pictures.clear();
    }

    @Override public void draw(Ui ui, float x, float y, float w, float h) {
        Fonts.BOLD.draw("Cosmetics", x, y, 13, Theme.TEXT);
        Fonts.REGULAR.draw("All free. Only you can see them, because other players' games do not know about them", x, y + 18, 7, Theme.TEXT_FAINT);
        refreshOwnColors();

        float top = y + 34;
        float height = h - 34;
        Render2D.rounded(x, top, DOLL, height, 7, 0xFF15151D);
        if (Picture.hasPlayer()) {
            Picture.player(ui, x + 6, top + 8, DOLL - 12, height * 0.5f - 12, false);
            Picture.player(ui, x + 6, top + height * 0.5f, DOLL - 12, height * 0.5f - 12, true);
        } else {
            Fonts.icon("shirt", x + DOLL / 2 - 10, top + height / 2 - 24, 20, Theme.TEXT_FAINT);
            Fonts.REGULAR.drawCentered("Join a world", x + DOLL / 2, top + height / 2 + 2, 7, Theme.TEXT_FAINT);
            Fonts.REGULAR.drawCentered("to see yourself", x + DOLL / 2, top + height / 2 + 12, 7, Theme.TEXT_FAINT);
        }

        float lx = x + DOLL + 12;
        float lw = w - DOLL - 12;
        float start = ui.beginScroll("cosmetics", lx, top, lw, height);
        float cy = start;
        cy = section(ui, "Capes", cape, cape.design, CosmeticArt.CAPES, 1.6f, name -> cape.preview(name), lx, cy, lw - 9);
        cy = section(ui, "Bandanas", bandana, bandana.design, CosmeticArt.BANDANAS, 0.5f, name -> bandana.preview(name), lx, cy, lw - 9);
        ui.endScroll("cosmetics", lx, top, lw, height, cy - start);
    }

    private void refreshOwnColors() {
        String now = cape.ownColors() + bandana.ownColors();
        if (now.equals(colors)) return;
        colors = now;
        for (String kind : new String[] {"Capes", "Bandanas"}) {
            Picture old = pictures.remove(kind + CosmeticArt.CUSTOM);
            if (old != null) old.close();
        }
    }

    private float section(Ui ui, String title, Module module, ModeSetting design, String[] names, float shape, Function<String, BufferedImage> painter, float x, float y, float w) {
        Fonts.BOLD.draw(title, x, y, 9, Theme.TEXT);
        if (module.isEnabled() && ui.button("cosmetics.off." + title, "Take off", null, x + w - 50, y - 2, 50, 15, Ui.Style.SECONDARY)) module.setEnabled(false);
        float tile = (w - GAP * (COLUMNS - 1)) / COLUMNS;
        float picture = tile - 12;
        float tileHeight = picture * shape + 24;
        float ty = y + 17;
        for (int i = 0; i < names.length; i++) {
            float tx = x + i % COLUMNS * (tile + GAP);
            if (i > 0 && i % COLUMNS == 0) ty += tileHeight + GAP;
            String name = names[i];
            boolean worn = module.isEnabled() && design.is(name);
            boolean hover = ui.hovered(tx, ty, tile, tileHeight);
            Render2D.rounded(tx, ty, tile, tileHeight, 6, hover ? 0xFF23232F : 0xFF15151D);
            if (worn) Render2D.outlineGradient(tx, ty, tile, tileHeight, 6, 1.2f, Theme.primary(), Theme.secondary());
            pictures.computeIfAbsent(title + name, key -> new Picture(painter.apply(name))).draw(tx + 6, ty + 6, picture, picture * shape);
            String label = name.equals(CosmeticArt.CUSTOM) ? "Own colours" : name;
            Fonts.MEDIUM.drawCentered(Fonts.MEDIUM.trim(label, 6.5f, tile - 4), tx + tile / 2, ty + tileHeight - 13, 6.5f, worn ? Theme.TEXT : Theme.TEXT_MUTED);
            if (ui.clicked(tx, ty, tile, tileHeight)) {
                design.set(name);
                module.setEnabled(!worn);
            }
        }
        ty += tileHeight + 4;
        // The remaining options, such as the own colours, once something is worn.
        if (module.isEnabled()) for (Setting<?> setting : module.settings()) if (setting != design && !(setting instanceof KeySetting) && setting.isVisible()) ty += ui.setting("cosmetics." + module.id(), setting, x, ty, w);
        return ty + 10;
    }
}
