package dev.pulse.client.modules.gameplay;

import dev.pulse.client.PulseClient;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.ui.MenuPage;
import dev.pulse.client.ui.Ui;
import net.minecraft.util.EnumChatFormatting;

import java.util.ArrayList;
import java.util.List;


final class PacksPage implements MenuPage {
    private static final float ROW = 34;

    private final PackProfiles module;
    private String name = "";

    PacksPage(PackProfiles module) { this.module = module; }

    @Override public String title() { return "Packs"; }
    @Override public String icon() { return "package"; }
    @Override public boolean isAvailable() { return module.isEnabled(); }

    @Override public void draw(Ui ui, float x, float y, float w, float h) {
        Fonts.BOLD.draw("Resource pack profiles", x, y, 13, Theme.TEXT);
        List<String> current = PackProfiles.current();
        Fonts.REGULAR.draw(Fonts.REGULAR.trim("Active now: " + describe(current), 7, w), x, y + 18, 7, Theme.TEXT_FAINT);
        name = ui.textField("packs.name", name, "Name for the active selection", null, 32, x, y + 34, w - 64, 21);
        if (ui.button("packs.save", "Save", "plus", x + w - 58, y + 34, 58, 21, Ui.Style.PRIMARY) || ui.submitted("packs.name")) save();

        float top = y + 64;
        float height = h - 64;
        float start = ui.beginScroll("packs", x, top, w, height);
        if (module.profiles().isEmpty()) {
            Fonts.MEDIUM.drawCentered("Choose packs in the game options, then save them here", x + w / 2, top + height / 2 - 8, 9, Theme.TEXT_FAINT);
        }
        float ry = start;
        for (String profile : new ArrayList<>(module.profiles().keySet())) {
            row(ui, profile, module.profiles().get(profile), current, x, ry, w - 7);
            ry += ROW + 5;
        }
        ui.endScroll("packs", x, top, w, height, ry - start);
    }

    private void save() {
        if (name.trim().isEmpty()) {
            PulseClient.notifications().error("Name needed", "Enter a name for this selection");
            return;
        }
        module.put(name.trim());
        name = "";
    }

    private void row(Ui ui, String profile, List<String> packs, List<String> current, float x, float y, float w) {
        boolean active = packs.equals(current);
        Render2D.rounded(x, y, w, ROW, 7, ui.hovered(x, y, w, ROW) ? 0xFF1D1D27 : 0xFF15151D);
        Fonts.BOLD.draw(profile, x + 10, y + 6, 8.5f, Theme.TEXT);
        Fonts.REGULAR.draw(Fonts.REGULAR.trim(describe(packs), 7, w - 110), x + 10, y + 19, 7, Theme.TEXT_MUTED);
        if (active) Fonts.MEDIUM.drawRight("Active", x + w - 34, y + 12, 7.5f, Theme.SUCCESS);
        else if (ui.button("apply." + profile, "Apply", null, x + w - 78, y + 8, 48, 18, Ui.Style.SECONDARY)) module.apply(profile);
        if (ui.iconButton("remove." + profile, "trash-2", "Delete this profile, not the packs", x + w - 24, y + 9, 16, Theme.DANGER)) module.remove(profile);
    }

    private static String describe(List<String> packs) {
        if (packs.isEmpty()) return "Default textures";
        List<String> names = new ArrayList<>();
        // Highest priority first, as in the vanilla screen.
        for (int i = packs.size() - 1; i >= 0; i--) names.add(EnumChatFormatting.getTextWithoutFormattingCodes(packs.get(i)).replace(".zip", ""));
        return String.join(", ", names);
    }
}
