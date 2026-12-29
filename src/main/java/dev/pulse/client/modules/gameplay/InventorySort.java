package dev.pulse.client.modules.gameplay;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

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
    private GuiContainer screen;
    private long nextClick;

    public InventorySort() {
        super("inventory_sort", "Inventory Sort", "Press the key in a chest or your inventory to sort it", Category.UTILITY, "arrow-down-a-z", Keyboard.KEY_R);
    }

    @Override public String[] keywords() { return new String[] {"chest", "organize"}; }

    /** The key works inside inventory screens only, where module keys are not dispatched. */
    @Override public void onBindPressed() { }

    @Override protected void onDisable() { stop(); }

    @SubscribeEvent public void onKey(GuiScreenEvent.KeyboardInputEvent.Pre event) {
        if (!Keyboard.getEventKeyState()) return;
        boolean running = isRunning();
        if (running) stop();
        if (Keyboard.isRepeatEvent() || Keyboard.getEventKey() != bind().key() || !bind().isBound()) return;
        if (!running && isSortable(event.gui)) start((GuiContainer) event.gui);
    }

    @SubscribeEvent public void onMouse(GuiScreenEvent.MouseInputEvent.Pre event) {
        if (Mouse.getEventButton() < 0 || !Mouse.getEventButtonState()) return;
        if (isRunning()) stop();
        else if (bind().isBound() && Mouse.getEventButton() - 100 == bind().key() && isSortable(event.gui)) start((GuiContainer) event.gui);
    }

    private static boolean isSortable(GuiScreen gui) { return gui instanceof GuiInventory || gui instanceof GuiChest; }

    private boolean isRunning() { return !steps.isEmpty() || !clicks.isEmpty(); }

    public void start(GuiContainer gui) {
        Minecraft mc = Minecraft.getMinecraft();
        if (PulseClient.session().isMultiplayer() && !multiplayer.on()) {
            PulseClient.notifications().error(name(), "Turned off in multiplayer, see its settings");
            return;
        }
        if (mc.thePlayer.inventory.getItemStack() != null) return;
        screen = gui;
        slots = new ArrayList<>();
        for (Slot slot : gui.inventorySlots.inventorySlots) {
            boolean own = slot.inventory == mc.thePlayer.inventory;
            if (gui instanceof GuiChest ? !own : own && slot.getSlotIndex() >= HOTBAR_SIZE && slot.getSlotIndex() < 36) slots.add(slot);
        }
        steps.addAll(SortPlan.create(contents(), SortPlan.order(order.get())));
    }

    private List<SortPlan.Item> contents() {
        List<SortPlan.Item> items = new ArrayList<>();
        for (Slot slot : slots) items.add(describe(slot.getStack()));
        return items;
    }

    private static SortPlan.Item describe(ItemStack stack) {
        if (stack == null) return null;
        int id = Item.getIdFromItem(stack.getItem());
        String key = id + ":" + stack.getMetadata() + ":" + stack.getTagCompound();
        String name = EnumChatFormatting.getTextWithoutFormattingCodes(stack.getDisplayName());
        return new SortPlan.Item(key, name, id, stack.getMaxStackSize(), stack.stackSize);
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !isRunning()) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.currentScreen != screen || mc.thePlayer.openContainer != screen.inventorySlots) {
            // The server closed the container, which already returned or dropped whatever was held.
            steps.clear();
            clicks.clear();
            return;
        }
        if (System.currentTimeMillis() < nextClick) return;
        if (clicks.isEmpty()) {
            SortPlan.Step step = steps.poll();
            if (mc.thePlayer.inventory.getItemStack() != null || !step.before.equals(contents())) {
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
        Minecraft mc = Minecraft.getMinecraft();
        mc.playerController.windowClick(screen.inventorySlots.windowId, slots.get(index).slotNumber, 0, 0, mc.thePlayer);
    }

    /** Finishes the current group at once, so that no item stays on the cursor. */
    private void stop() {
        steps.clear();
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null && screen != null && mc.thePlayer.openContainer == screen.inventorySlots) {
            while (!clicks.isEmpty()) click(clicks.poll());
        }
        clicks.clear();
    }
}
