package dev.pulse.client.modules.hud;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.ColorSetting;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;

public final class NetGraph extends HudModule {
    private static final int SAMPLES = 60;
    private static final int TICKS_PER_SAMPLE = 5;
    private static final float GRAPH = 20;
    private static final AtomicInteger RECEIVED = new AtomicInteger();
    private static final AtomicInteger SENT = new AtomicInteger();

    private final ColorSetting inColor = add(new ColorSetting("inColor", "Colour of received packets", "", Theme.CYAN));
    private final ColorSetting outColor = add(new ColorSetting("outColor", "Colour of sent packets", "", Theme.PURPLE));

    private final int[] in = new int[SAMPLES];
    private final int[] out = new int[SAMPLES];
    private int next;
    private int ticks;
    private long lastPacket;

    public NetGraph() {
        super("net_graph", "Net Graph", "Packets per second in both directions, your ping and pauses in the connection", Category.PERFORMANCE, "network", 0, 0, 120, 62);
    }

    /** Called on network threads. */
    public static void received() { RECEIVED.incrementAndGet(); }
    public static void sent() { SENT.incrementAndGet(); }

    @Override protected void onEnable() {
        RECEIVED.set(0);
        SENT.set(0);
        Arrays.fill(in, 0);
        Arrays.fill(out, 0);
        lastPacket = System.currentTimeMillis();
    }

    @SubscribeEvent public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (RECEIVED.get() != in[next]) lastPacket = System.currentTimeMillis();
        in[next] = RECEIVED.get();
        out[next] = SENT.get();
        if (++ticks % TICKS_PER_SAMPLE != 0) return;
        RECEIVED.addAndGet(-in[next]);
        SENT.addAndGet(-out[next]);
        next = (next + 1) % SAMPLES;
        in[next] = 0;
        out[next] = 0;
    }

    private static int perSecond(int[] samples, int next) {
        int sum = 0;
        for (int i = 1; i <= 4; i++) sum += samples[Math.floorMod(next - i, SAMPLES)];
        return sum;
    }

    private static String ping() {
        NetworkPlayerInfo info = mc.thePlayer == null || mc.isSingleplayer() ? null : mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
        return info == null ? "local" : info.getResponseTime() + " ms";
    }

    @Override public float width(boolean preview) { return SAMPLES * 2 + 12; }
    @Override public float height(boolean preview) { return GRAPH + 20; }

    @Override protected void draw(float partialTicks, boolean preview) {
        long quiet = System.currentTimeMillis() - lastPacket;
        text(quiet > 1000 && mc.thePlayer != null ? "no data " + quiet / 1000 + " s" : ping(), 6, 3, quiet > 1000 ? Theme.DANGER : textColor.argb());
        String rates = perSecond(in, next) + " / " + perSecond(out, next);
        text(rates, width(preview) - 6 - textWidth(rates), 3, Theme.TEXT_MUTED);
        int top = 5;
        for (int i = 0; i < SAMPLES; i++) top = Math.max(top, Math.max(in[i], out[i]));
        float bottom = 15 + GRAPH;
        Render2D.rect(6, bottom, SAMPLES * 2, 0.5f, 0x40FFFFFF);
        for (int i = 1; i < SAMPLES; i++) {
            int sample = (next + i) % SAMPLES;
            bar(5 + i * 2, bottom, GRAPH * in[sample] / top, inColor.argb());
            bar(6 + i * 2, bottom, GRAPH * out[sample] / top, outColor.argb());
        }
    }

    private static void bar(float x, float bottom, float height, int color) { if (height > 0) Render2D.rect(x, bottom - height, 1, height, color); }
}
