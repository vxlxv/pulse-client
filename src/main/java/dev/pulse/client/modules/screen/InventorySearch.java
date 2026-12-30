package dev.pulse.client.modules.screen;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StringUtils;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Keyboard;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class InventorySearch extends Module {
    private static final int WIDTH = 120;
    private static InventorySearch instance;

    private final BooleanSetting lore = add(new BooleanSetting("lore", "Search descriptions", "Also match enchantments and other lines of the tooltip", true));

    private GuiTextField field;
    private GuiScreen owner;

    public InventorySearch() {
        super("inventory_search", "Inventory Search", "Press Ctrl+F in a chest or inventory to find items. Everything else is darkened", Category.UTILITY, "search");
        instance = this;
    }

    @Override protected void onDisable() { close(); }

    private void close() {
        if (field != null) Keyboard.enableRepeatEvents(false);
        field = null;
        owner = null;
    }

    @SubscribeEvent public void onKey(GuiScreenEvent.KeyboardInputEvent.Pre event) {
        if (!(event.gui instanceof GuiContainer) || !Keyboard.getEventKeyState()) return;
        int key = Keyboard.getEventKey();
        if (key == Keyboard.KEY_F && GuiScreen.isCtrlKeyDown()) {
            open(event.gui, "");
            event.setCanceled(true);
        } else if (field != null && owner == event.gui) {
            if (key == Keyboard.KEY_ESCAPE) close();
            else field.textboxKeyTyped(Keyboard.getEventCharacter(), key);
            event.setCanceled(true);
        }
    }

    /** Shows the search field on a container screen. */
    public static void open(GuiScreen screen, String text) {
        GuiTextField field = new GuiTextField(0, Minecraft.getMinecraft().fontRendererObj, (screen.width - WIDTH) / 2, 8, WIDTH, 16);
        field.setMaxStringLength(50);
        field.setFocused(true);
        field.setText(text);
        instance.field = field;
        instance.owner = screen;
        Keyboard.enableRepeatEvents(true);
    }

    @SubscribeEvent public void onScreen(GuiOpenEvent event) { close(); }

    @SubscribeEvent public void onDraw(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (field == null || owner != event.gui) return;
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
        field.drawTextBox();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableDepth();
    }

    static boolean matches(String query, List<String> lines) {
        for (String line : lines) if (StringUtils.stripControlCodes(line).toLowerCase(Locale.ROOT).contains(query)) return true;
        return false;
    }

    /** Called after a container has drawn a slot. */
    public static void drawOver(ItemStack stack, int x, int y) {
        if (instance == null || instance.field == null || instance.owner != Minecraft.getMinecraft().currentScreen) return;
        String query = instance.field.getText().trim().toLowerCase(Locale.ROOT);
        if (query.isEmpty()) return;
        List<String> lines = Collections.emptyList();
        if (stack != null) lines = instance.lore.on() ? stack.getTooltip(Minecraft.getMinecraft().thePlayer, false) : Collections.singletonList(stack.getDisplayName());
        if (matches(query, lines)) return;
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
        Gui.drawRect(x, y, x + 16, y + 16, 0xB0101016);
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableDepth();
        GlStateManager.enableLighting();
    }
}
