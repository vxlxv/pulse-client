package dev.pulse.client.modules.screen;

import dev.pulse.client.event.GuiOpenEvent;
import dev.pulse.client.event.ScreenEvent;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.input.Keyboard;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Gfx;
import dev.pulse.client.setting.BooleanSetting;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;
import java.util.Locale;

public final class InventorySearch extends Module {
    private static final int WIDTH = 120;
    private static InventorySearch instance;

    private final BooleanSetting lore = add(new BooleanSetting("lore", "Search descriptions", "Also match enchantments and other lines of the tooltip", true));

    private EditBox field;
    private Screen owner;

    public InventorySearch() {
        super("inventory_search", "Inventory Search", "Press Ctrl+F in a chest or inventory to find items. Everything else is darkened", Category.UTILITY, "search");
        instance = this;
    }

    @Override protected void onDisable() { close(); }

    private void close() {
        field = null;
        owner = null;
    }

    @SubscribeEvent public void onKey(ScreenEvent.Key event) {
        if (!(event.gui instanceof AbstractContainerScreen)) return;
        if (event.key == Keyboard.KEY_F && Keyboard.isCtrlDown()) {
            open(event.gui, "");
            event.setCanceled(true);
        } else if (field != null && owner == event.gui) {
            if (event.key == Keyboard.KEY_ESCAPE) close();
            else field.keyPressed(event.input);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent public void onTyped(ScreenEvent.Typed event) {
        if (field == null || owner != event.gui) return;
        // Ctrl+F itself does not type anything.
        field.insertText(String.valueOf(event.character));
        event.setCanceled(true);
    }

    /** Shows the search field on a container screen. */
    public static void open(Screen screen, String text) {
        EditBox field = new EditBox(Minecraft.getInstance().font, (screen.width - WIDTH) / 2, 8, WIDTH, 16, Component.literal("Search"));
        field.setMaxLength(50);
        field.setFocused(true);
        field.setValue(text);
        instance.field = field;
        instance.owner = screen;
    }

    @SubscribeEvent public void onScreen(GuiOpenEvent event) { close(); }

    @SubscribeEvent public void onDraw(ScreenEvent.Draw event) {
        if (field == null || owner != event.gui) return;
        field.render(Gfx.graphics(), 0, 0, 0);
    }

    static boolean matches(String query, List<String> lines) {
        for (String line : lines) if (ChatFormatting.stripFormatting(line).toLowerCase(Locale.ROOT).contains(query)) return true;
        return false;
    }

    /** Called after a container has drawn a slot. */
    public static void drawOver(GuiGraphics graphics, ItemStack stack, int x, int y) {
        if (instance == null || instance.field == null || instance.owner != Minecraft.getInstance().screen) return;
        String query = instance.field.getValue().trim().toLowerCase(Locale.ROOT);
        if (query.isEmpty() || !stack.isEmpty() && matches(query, instance.lines(stack))) return;
        graphics.fill(x, y, x + 16, y + 16, 0xB0101016);
    }

    private List<String> lines(ItemStack stack) {
        if (!lore.on()) return List.of(stack.getHoverName().getString());
        Minecraft mc = Minecraft.getInstance();
        return stack.getTooltipLines(Item.TooltipContext.of(mc.level), mc.player, TooltipFlag.NORMAL).stream().map(Component::getString).toList();
    }
}
