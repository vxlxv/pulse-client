package dev.pulse.client.modules.info;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;

public final class InventorySpace extends HudModule {
    private static final int SIZE = 36;

    public InventorySpace() {
        super("inventory_space", "Inventory Space", "Free slots in your 36-slot inventory", Category.HUD, "package");
    }

    @Override public boolean hasContent() { return mc.thePlayer != null || previewContent(); }

    private boolean previewContent() { return false; }

    @Override public float width(boolean preview) { return 82; }
    @Override public float height(boolean preview) { return 23; }

    @Override protected void draw(float partialTicks, boolean preview) {
        int free = preview ? 12 : freeSlots();
        String label = free + " free";
        text(label, 6, 4, free <= 3 ? Theme.WARNING : textColor.argb());
        float fraction = SIZE == 0 ? 0 : (float) free / SIZE;
        Render2D.rounded(6, 16, 70, 3, 1.5f, 0x80000000);
        Render2D.rounded(6, 16, 70 * fraction, 3, 1.5f, free <= 3 ? Theme.WARNING : Theme.SUCCESS);
    }

    private int freeSlots() {
        int free = 0;
        for (int i = 0; i < SIZE; i++) if (mc.thePlayer.inventory.mainInventory[i] == null) free++;
        return free;
    }
}
