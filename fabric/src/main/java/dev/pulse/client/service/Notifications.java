package dev.pulse.client.service;

import dev.pulse.client.PulseClient;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.Fonts;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Toasts in the top-right corner. Safe to call from any thread. */
public final class Notifications {
    private static final long LIFETIME_MS = 4000;
    private static final int MAX_VISIBLE = 4;
    private static final float W = 172;
    private static final float H = 32;

    private static final class Toast {
        String icon;
        String title;
        String message;
        int color;
        long shownAt;
        float y = -1;
    }

    private final List<Toast> toasts = new ArrayList<>();

    public void info(String icon, String title, String message) { push(icon, title, message, Theme.primary()); }
    public void success(String title, String message) { push("check", title, message, Theme.SUCCESS); }
    public void error(String title, String message) { push("triangle-alert", title, message, Theme.DANGER); }

    private void push(String icon, String title, String message, int color) {
        Toast toast = new Toast();
        toast.icon = icon;
        toast.title = title;
        toast.message = message;
        toast.color = color;
        synchronized (toasts) {
            toasts.add(toast);
        }
    }

    /** Draws in a canvas of the given width. */
    public void render(float canvasWidth) {
        synchronized (toasts) {
            if (toasts.isEmpty()) return;
            if (Privacy.get().hideNotifications() || !PulseClient.settings().notifications.on()) {
                toasts.clear();
                return;
            }
            long now = System.currentTimeMillis();
            int index = 0;
            for (Iterator<Toast> it = toasts.iterator(); it.hasNext() && index < MAX_VISIBLE; ) {
                Toast toast = it.next();
                if (toast.shownAt == 0) toast.shownAt = now;
                long age = now - toast.shownAt;
                if (age > LIFETIME_MS) {
                    it.remove();
                    continue;
                }
                float in = Math.min(1, age / 220f);
                float out = Math.min(1, (LIFETIME_MS - age) / 220f);
                float eased = 1 - (float) Math.pow(1 - Math.min(in, out), 3);
                float targetY = 8 + index * (H + 6);
                toast.y = toast.y < 0 ? targetY : toast.y + (targetY - toast.y) * 0.2f;
                draw(toast, canvasWidth - (W + 8) * eased, toast.y, eased, 1 - age / (float) LIFETIME_MS);
                index++;
            }
        }
    }

    private static void draw(Toast toast, float x, float y, float alpha, float remaining) {
        Render2D.shadow(x, y, W, H, 7, 8, Colors.alpha(0x90000000, alpha));
        Render2D.rounded(x, y, W, H, 7, Colors.alpha(Theme.PANEL, alpha));
        Render2D.outline(x, y, W, H, 7, 0.6f, Colors.alpha(Theme.BORDER, alpha));
        Render2D.rounded(x + 7, y + 7, 18, 18, 5, Colors.alpha(toast.color, alpha * 0.2));
        Fonts.icon(toast.icon, x + 11, y + 11, 10, Colors.alpha(toast.color, alpha));
        Fonts.BOLD.draw(Fonts.BOLD.trim(toast.title, 8, W - 40), x + 32, y + 6, 8, Colors.alpha(Theme.TEXT, alpha));
        Fonts.REGULAR.draw(Fonts.REGULAR.trim(toast.message, 7, W - 40), x + 32, y + 17, 7, Colors.alpha(Theme.TEXT_MUTED, alpha));
        Render2D.horizontalGradient(x + 7, y + H - 2, (W - 14) * remaining, 1, 0.5f,
                Colors.alpha(toast.color, alpha), Colors.alpha(Theme.secondary(), alpha));
    }
}
