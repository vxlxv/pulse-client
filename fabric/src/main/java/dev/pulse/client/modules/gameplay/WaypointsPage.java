package dev.pulse.client.modules.gameplay;

import dev.pulse.client.PulseClient;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.service.Privacy;
import dev.pulse.client.ui.MenuPage;
import dev.pulse.client.ui.Ui;
import net.minecraft.client.Minecraft;

import java.util.List;

final class WaypointsPage implements MenuPage {
    private static final float ROW = 30;

    private final Waypoints module;
    private Waypoint editing;
    private String name = "";
    private String x = "";
    private String y = "";
    private String z = "";
    private int color = Waypoints.PALETTE[0];

    WaypointsPage(Waypoints module) { this.module = module; }

    @Override public String title() { return "Waypoints"; }
    @Override public String icon() { return "map-pin"; }
    @Override public boolean isAvailable() { return module.isEnabled(); }
    @Override public void onOpen() { clear(); }

    @Override public void draw(Ui ui, float px, float py, float w, float h) {
        Fonts.BOLD.draw("Waypoints", px, py, 13, Theme.TEXT);
        String place = module.place();
        if (place == null || Minecraft.getInstance().player == null) {
            message("Join a world to see its waypoints", px, py, w, h);
            return;
        }
        if (Privacy.get().hideCoordinates()) {
            message("Hidden while Stream Mode hides coordinates", px, py, w, h);
            return;
        }
        Fonts.REGULAR.draw(place.startsWith("world/") ? "In this world" : "On " + Privacy.get().server(place), px, py + 18, 7, Theme.TEXT_FAINT);
        editor(ui, px, py + 34, w);
        list(ui, module.store().in(place), px, py + 90, w, h - 90);
    }

    private static void message(String text, float x, float y, float w, float h) { Fonts.MEDIUM.drawCentered(text, x + w / 2, y + h / 2 - 8, 9, Theme.TEXT_FAINT); }

    private void editor(Ui ui, float px, float py, float w) {
        float field = 48;
        float nameWidth = w - (field + 5) * 3;
        name = ui.textField("wp.name", name, "Name", null, 32, px, py, nameWidth, 20);
        x = ui.textField("wp.x", x, "X", null, 9, px + nameWidth + 5, py, field, 20);
        y = ui.textField("wp.y", y, "Y", null, 4, px + nameWidth + 10 + field, py, field, 20);
        z = ui.textField("wp.z", z, "Z", null, 9, px + nameWidth + 15 + field * 2, py, field, 20);
        for (int i = 0; i < Waypoints.PALETTE.length; i++) {
            float cx = px + 8 + i * 18;
            if (color == Waypoints.PALETTE[i]) Render2D.outline(cx - 7, py + 28, 14, 14, 7, 1, Theme.TEXT);
            Render2D.circle(cx, py + 35, 5, Waypoints.PALETTE[i]);
            if (ui.clicked(cx - 8, py + 27, 16, 16)) color = Waypoints.PALETTE[i];
        }
        if (ui.button("wp.save", editing == null ? "Add" : "Save", editing == null ? "plus" : "check", px + w - 58, py + 26, 58, 20, Ui.Style.PRIMARY)) save();
        if (editing != null) {
            if (ui.button("wp.cancel", "Cancel", null, px + w - 114, py + 26, 52, 20, Ui.Style.GHOST)) clear();
        } else if (ui.button("wp.here", "Use my position", "locate-fixed", px + w - 156, py + 26, 94, 20, Ui.Style.SECONDARY)) {
            fill(module.here(name, color));
        }
    }

    private void fill(Waypoint waypoint) {
        name = waypoint.name;
        x = String.valueOf(waypoint.x);
        y = String.valueOf(waypoint.y);
        z = String.valueOf(waypoint.z);
        color = waypoint.color;
    }

    private void clear() {
        editing = null;
        name = x = y = z = "";
    }

    private void save() {
        int px;
        int py;
        int pz;
        try {
            px = Integer.parseInt(x.trim());
            py = Integer.parseInt(y.trim());
            pz = Integer.parseInt(z.trim());
        } catch (NumberFormatException e) {
            PulseClient.notifications().error("Coordinates needed", "Enter whole numbers for X, Y and Z");
            return;
        }
        Waypoint waypoint = editing;
        if (waypoint == null) {
            waypoint = module.here("", color);
            module.store().add(waypoint);
        }
        waypoint.name = name.trim().isEmpty() ? module.store().freeName(waypoint.place) : name.trim();
        waypoint.x = px;
        waypoint.y = py;
        waypoint.z = pz;
        waypoint.color = color;
        module.save();
        clear();
    }

    private void list(Ui ui, List<Waypoint> waypoints, float px, float py, float w, float h) {
        float start = ui.beginScroll("waypoints", px, py, w, h);
        if (waypoints.isEmpty()) Fonts.MEDIUM.drawCentered("No waypoints here yet", px + w / 2, py + h / 2 - 8, 9, Theme.TEXT_FAINT);
        float ry = start;
        int index = 0;
        for (Waypoint waypoint : waypoints) {
            row(ui, waypoint, "wp" + index++, px, ry, w - 7);
            ry += ROW + 5;
        }
        ui.endScroll("waypoints", px, py, w, h, ry - start);
    }

    private void row(Ui ui, Waypoint waypoint, String id, float px, float py, float w) {
        Render2D.rounded(px, py, w, ROW, 7, ui.hovered(px, py, w, ROW) ? 0xFF1D1D27 : 0xFF15151D);
        Render2D.rounded(px + 8, py + 7, 3, ROW - 14, 1.5f, Colors.alpha(waypoint.color, waypoint.visible ? 1 : 0.35));
        Fonts.BOLD.draw(Fonts.BOLD.trim(Privacy.get().text(waypoint.name), 8.5f, w - 110), px + 18, py + 4.5f, 8.5f, waypoint.visible ? Theme.TEXT : Theme.TEXT_FAINT);
        String details = waypoint.x + ", " + waypoint.y + ", " + waypoint.z + "  \u00b7  " + dimension(waypoint.dimension);
        if (waypoint.dimension.equals(module.dimension())) {
            details += "  \u00b7  " + Waypoints.distanceText(Math.sqrt(Minecraft.getInstance().player.distanceToSqr(waypoint.x + 0.5, waypoint.y, waypoint.z + 0.5)));
        }
        Fonts.REGULAR.draw(details, px + 18, py + 17, 7, Theme.TEXT_MUTED);
        if (ui.toggle(id + ".on", waypoint.visible, px + w - 72, py + 9)) {
            waypoint.visible = !waypoint.visible;
            module.save();
        }
        if (ui.iconButton(id + ".edit", "pencil", "Edit", px + w - 42, py + 7, 16, Theme.TEXT_MUTED)) {
            editing = waypoint;
            fill(waypoint);
        }
        if (ui.iconButton(id + ".delete", "trash-2", "Delete", px + w - 22, py + 7, 16, Theme.DANGER)) {
            module.store().remove(waypoint);
            module.save();
            if (editing == waypoint) clear();
        }
    }

    private static String dimension(String id) {
        return switch (id) {
            case "minecraft:overworld" -> "Overworld";
            case "minecraft:the_nether" -> "Nether";
            case "minecraft:the_end" -> "The End";
            default -> id;
        };
    }
}
