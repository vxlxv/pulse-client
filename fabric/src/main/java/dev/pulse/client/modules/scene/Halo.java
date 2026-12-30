package dev.pulse.client.modules.scene;

import dev.pulse.client.event.SubscribeEvent;
import dev.pulse.client.event.WorldRenderEvent;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Colors;
import dev.pulse.client.render.WorldShapes;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.ModeSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/** A ring or hat over the own player in third person. Nobody else sees it. */
public final class Halo extends Module {
    private static final int SEGMENTS = 48;

    private final ModeSetting style = add(new ModeSetting("style", "Style", "", "Halo", "Hat"));
    private final ColorSetting first = add(new ColorSetting("first", "First colour", "", 0xD08B5CFF));
    private final ColorSetting second = add(new ColorSetting("second", "Second colour", "", 0xD022D3EE));
    private final NumberSetting size = add(new NumberSetting("size", "Size", "", 1, 0.5, 2, 0.1, "x"));

    public Halo() {
        super("halo", "Halo and Hat", "Puts a glowing ring or a hat on your head in third person. Only you can see it", Category.VISUAL, "circle-dashed");
    }

    @SubscribeEvent public void onRender(WorldRenderEvent event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.options.getCameraType().isFirstPerson() || player.isInvisible() || player.isSpectator()) return;
        boolean hat = style.is("Hat");
        float radius = (hat ? 0.6f : 0.3f) * size.asFloat();
        Vec3 center = WorldShapes.position(player, event.partialTicks).add(0, player.getBbHeight() + 0.1 + (hat ? 0 : 0.12), 0);
        Vec3 tip = center.add(0, 0.3 * size.asFloat(), 0);
        for (int i = 0; i < SEGMENTS; i++) {
            double from = Math.PI * 2 * i / SEGMENTS;
            double to = Math.PI * 2 * (i + 1) / SEGMENTS;
            int argb = Colors.mix(first.argb(), second.argb(), (float) (1 - Math.cos(from)) / 2);
            Vec3 a = center.add(Math.cos(from) * radius, 0, Math.sin(from) * radius);
            Vec3 b = center.add(Math.cos(to) * radius, 0, Math.sin(to) * radius);
            if (hat) WorldShapes.quad(a, b, tip, tip, argb);
            else WorldShapes.quad(a, b, center.lerp(b, 0.8), center.lerp(a, 0.8), argb);
        }
    }
}
