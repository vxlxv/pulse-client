package dev.pulse.client.modules.social;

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

final class FriendsPage implements MenuPage {
    private static final float ROW = 36;

    private String query = "";
    private String category;
    private String name = "";
    private String note = "";
    private String group = "";
    /** Name of the friend being edited, or null while adding. */
    private String editing;

    @Override public String title() { return "Friends"; }
    @Override public String icon() { return "users"; }

    @Override public void draw(Ui ui, float x, float y, float w, float h) {
        FriendsStore friends = SocialModules.friends();
        Fonts.BOLD.draw("Friends", x, y, 13, Theme.TEXT);
        Fonts.REGULAR.draw("Saved on this computer. Shows who is on your current server; status elsewhere would need an online service.", x, y + 18, 7, Theme.TEXT_FAINT);
        query = ui.textField("friends.search", query, "Search\u2026", "search", 40, x + w - 130, y - 2, 130, 19);

        float fy = y + 34;
        editor(ui, friends, x, fy, w);
        float cy = categories(ui, friends, x, fy + 34, w);
        list(ui, friends.search(query, category), x, cy, w, y + h - cy);
    }

    private void editor(Ui ui, FriendsStore friends, float x, float y, float w) {
        float button = editing == null ? 56 : 108;
        float space = w - button - 18;
        if (editing == null) {
            name = ui.textField("friends.name", name, "Player name", "user-plus", 16, x, y, space * 0.32f, 21);
        } else {
            Fonts.BOLD.draw(shown(editing), x + 2, y + 5, 9, Theme.secondary());
        }
        note = ui.textField("friends.note", note, "Note", null, 100, x + space * 0.32f + 6, y, space * 0.42f, 21);
        group = ui.textField("friends.group", group, "Category", null, 24, x + space * 0.74f + 12, y, space * 0.26f, 21);
        boolean submit = ui.submitted("friends.name") || ui.submitted("friends.note") || ui.submitted("friends.group");
        if (ui.button("friends.save", editing == null ? "Add" : "Save", editing == null ? "plus" : "check", x + w - button, y, 56, 21, Ui.Style.PRIMARY) || submit) save(friends);
        if (editing != null && ui.button("friends.cancel", "Cancel", null, x + w - 48, y, 48, 21, Ui.Style.GHOST)) clear();
    }

    private void save(FriendsStore friends) {
        String target = editing == null ? name.trim() : editing;
        Friend existing = friends.get(target);
        if (editing == null && existing != null) {
            PulseClient.notifications().error("Already a friend", shown(target));
        } else if (friends.put(target, note, group, existing != null && existing.favorite)) {
            clear();
        } else {
            PulseClient.notifications().error("Not a player name", "Use 1-16 letters, digits or underscores");
        }
    }

    private void clear() {
        editing = null;
        name = note = group = "";
    }

    private float categories(Ui ui, FriendsStore friends, float x, float y, float w) {
        List<String> names = friends.categories();
        if (names.size() < 2) {
            category = null;
            return y;
        }
        names.add(0, "All");
        float cx = x;
        for (String label : names) {
            float cw = Fonts.MEDIUM.width(label, 7.5f) + 14;
            if (cx + cw > x + w) break;
            boolean on = label.equals("All") ? category == null : label.equalsIgnoreCase(category);
            Render2D.rounded(cx, y, cw, 16, 8, on ? Colors.withAlpha(Theme.primary(), 0xB0) : Theme.SURFACE);
            Fonts.MEDIUM.draw(label, cx + 7, y + 3.5f, 7.5f, on ? Theme.TEXT : Theme.TEXT_MUTED);
            if (ui.clicked(cx, y, cw, 16)) category = label.equals("All") ? null : label;
            cx += cw + 5;
        }
        return y + 23;
    }

    private void list(Ui ui, List<Friend> friends, float x, float y, float w, float h) {
        float start = ui.beginScroll("friends", x, y, w, h);
        if (friends.isEmpty()) {
            Fonts.MEDIUM.drawCentered(SocialModules.friends().all().isEmpty() ? "Add a player name above to start your list" : "Nobody matches", x + w / 2, y + h / 2 - 8, 9, Theme.TEXT_FAINT);
        }
        float ry = start;
        for (Friend friend : friends) {
            row(ui, friend, x, ry, w - 7);
            ry += ROW + 5;
        }
        ui.endScroll("friends", x, y, w, h, ry - start);
    }

    private void row(Ui ui, Friend friend, float x, float y, float w) {
        boolean here = isHere(friend.name);
        Render2D.rounded(x, y, w, ROW, 7, ui.hovered(x, y, w, ROW) ? 0xFF1D1D27 : 0xFF15151D);
        Render2D.horizontalGradient(x + 8, y + 8, 20, 20, 6, Theme.primary(), Theme.secondary());
        String label = shown(friend.name);
        Fonts.BOLD.drawCentered(label.substring(0, 1).toUpperCase(java.util.Locale.ROOT), x + 18, y + 11, 10, 0xFFFFFFFF);
        Fonts.BOLD.draw(label, x + 36, y + 7, 8.5f, Theme.TEXT);
        String details = friend.note.isEmpty() ? friend.category : friend.category + "  \u00b7  " + friend.note;
        Fonts.REGULAR.draw(Fonts.REGULAR.trim(details, 7, w - 210), x + 36, y + 20, 7, Theme.TEXT_MUTED);
        if (Minecraft.getMinecraft().thePlayer != null && !Minecraft.getMinecraft().isSingleplayer()) {
            Render2D.circle(x + w - 150, y + ROW / 2, 2.5f, here ? Theme.SUCCESS : 0xFF454552);
            Fonts.REGULAR.draw(here ? "On this server" : "Not on this server", x + w - 143, y + 13, 7, here ? Theme.SUCCESS : Theme.TEXT_FAINT);
        }
        float bx = x + w - 62;
        if (ui.iconButton("star:" + friend.name, "star", friend.favorite ? "Remove from favorites" : "Add to favorites", bx, y + 10, 16, friend.favorite ? Theme.WARNING : Theme.TEXT_FAINT)) {
            SocialModules.friends().put(friend.name, friend.note, friend.category, !friend.favorite);
        }
        if (ui.iconButton("edit:" + friend.name, "pencil", "Edit", bx + 19, y + 10, 16, Theme.TEXT_MUTED)) {
            editing = friend.name;
            note = friend.note;
            group = friend.category;
        }
        if (ui.iconButton("remove:" + friend.name, "trash-2", "Remove", bx + 38, y + 10, 16, Theme.DANGER)) {
            SocialModules.friends().remove(friend.name);
            if (friend.name.equals(editing)) clear();
        }
    }

    private static String shown(String name) { return Privacy.get().playerName(name); }

    private static boolean isHere(String name) {
        Minecraft mc = Minecraft.getMinecraft();
        return mc.thePlayer != null && mc.thePlayer.sendQueue.getPlayerInfo(name) != null;
    }

    @Override public void onClose() { clear(); }
}
