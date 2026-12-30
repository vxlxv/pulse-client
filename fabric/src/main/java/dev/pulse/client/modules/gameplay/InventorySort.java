package dev.pulse.client.modules.gameplay;

import dev.pulse.client.PulseClient;
import dev.pulse.client.event.ScreenEvent;
import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.TickEvent;
import dev.pulse.client.input.Keyboard;
import dev.pulse.client.mixin.gameplay.RecipeBookAccessor;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.service.Stacks;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** Sorts with ordinary left clicks. Any key or mouse press by the player stops it. */
public final class InventorySort extends Module {
    private static final int HOTBAR_SIZE = 9;

    private final ModeSetting order = add(new ModeSetting("order", "Sort by", "", "Name", "Type", "Count"));
    private final NumberSetting delay = add(new NumberSetting("delay", "Delay", "Time between two clicks", 80, 50, 1000, 10, " ms"));
    private final BooleanSetting multiplayer = add(new BooleanSetting("multiplayer", "Allow in multiplayer", "Many servers forbid automatic inventory actions. Check the rules first", false));

    private final Deque<SortPlan.Step> steps = new ArrayDeque<>();
    private final Deque<Integer> clicks = new ArrayDeque<>();
    private List<Slot> slots;
    private AbstractContainerScreen<?> screen;
    private long nextClick;

    public InventorySort() {
        super("inventory_sort", "Inventory Sort", "Press the key in a chest or your inventory to sort it", Category.UTILITY, "arrow-down-a-z", Keyboard.KEY_R);
    }

    @Override public String[] keywords() { return new String[] {"chest", "organize"}; }

    /** The key works inside inventory screens only, where module keys are not dispatched. */
    @Override public void onBindPressed() { }

    @Override protected void onDisable() { stop(); }

    @SubscribeEvent public void onKey(ScreenEvent.Key event) {
        boolean running = isRunning();
        if (running) stop();
        if (event.repeat || !bind().isBound() || event.key != bind().key() || isTyping(event.gui)) return;
        if (!running && isSortable(event.gui)) start((AbstractContainerScreen<?>) event.gui);
    }

    @SubscribeEvent public void onMouse(ScreenEvent.Click event) {
        if (!event.pressed) return;
        if (isRunning()) stop();
        else if (bind().isBound() && event.button - 100 == bind().key() && isSortable(event.gui)) start((AbstractContainerScreen<?>) event.gui);
    }

    /** The key is a letter, so it must stay usable in the search field of the recipe book. */
    private static boolean isTyping(Screen gui) {
        for (GuiEventListener child : gui.children()) {
            if (!(child instanceof RecipeBookComponent<?>)) continue;
            EditBox search = ((RecipeBookAccessor) child).pulse$search();
            if (search != null && search.isFocused()) return true;
        }
        return false;
    }

    private static boolean isSortable(Screen gui) { return gui instanceof InventoryScreen || gui instanceof ContainerScreen || gui instanceof ShulkerBoxScreen; }

    private boolean isRunning() { return !steps.isEmpty() || !clicks.isEmpty(); }

    public void start(AbstractContainerScreen<?> gui) {
        Minecraft mc = Minecraft.getInstance();
        if (PulseClient.session().isMultiplayer() && !multiplayer.on()) {
            PulseClient.notifications().error(name(), "Turned off in multiplayer, see its settings");
            return;
        }
        if (!mc.player.containerMenu.getCarried().isEmpty()) return;
        screen = gui;
        slots = new ArrayList<>();
        for (Slot slot : gui.getMenu().slots) {
            boolean own = slot.container == mc.player.getInventory();
            if (!(gui instanceof InventoryScreen) ? !own : own && slot.getContainerSlot() >= HOTBAR_SIZE && slot.getContainerSlot() < 36) slots.add(slot);
        }
        steps.addAll(SortPlan.create(contents(), SortPlan.order(order.get())));
    }

    private List<SortPlan.Item> contents() {
        List<SortPlan.Item> items = new ArrayList<>();
        for (Slot slot : slots) items.add(describe(Stacks.orNull(slot.getItem())));
        return items;
    }

    private static SortPlan.Item describe(ItemStack stack) {
        if (stack == null) return null;
        int id = BuiltInRegistries.ITEM.getId(stack.getItem());
        String key = id + ":" + stack.getComponentsPatch();
        String name = ChatFormatting.stripFormatting(stack.getHoverName().getString());
        return new SortPlan.Item(key, name, id, stack.getMaxStackSize(), stack.getCount());
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !isRunning()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != screen || mc.player.containerMenu != screen.getMenu()) {
            // The server closed the container, which already returned or dropped whatever was held.
            steps.clear();
            clicks.clear();
            return;
        }
        if (System.currentTimeMillis() < nextClick) return;
        if (clicks.isEmpty()) {
            SortPlan.Step step = steps.poll();
            if (!mc.player.containerMenu.getCarried().isEmpty() || !step.before.equals(contents())) {
                steps.clear();
                PulseClient.notifications().info(icon(), "Sorting stopped", "The contents changed in the meantime");
                return;
            }
            for (int click : step.clicks) clicks.add(click);
        }
        click(clicks.poll());
        nextClick = System.currentTimeMillis() + delay.asInt();
    }

    private void click(int index) {
        Minecraft mc = Minecraft.getInstance();
        mc.gameMode.handleInventoryMouseClick(screen.getMenu().containerId, slots.get(index).index, 0, ClickType.PICKUP, mc.player);
    }

    /** Finishes the current group at once, so that no item stays on the cursor. */
    private void stop() {
        steps.clear();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && screen != null && mc.player.containerMenu == screen.getMenu()) {
            while (!clicks.isEmpty()) click(clicks.poll());
        }
        clicks.clear();
    }
}
