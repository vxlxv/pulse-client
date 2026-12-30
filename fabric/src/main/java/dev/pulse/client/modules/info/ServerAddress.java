package dev.pulse.client.modules.info;

import com.mojang.blaze3d.platform.NativeImage;
import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.service.Privacy;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.renderer.texture.DynamicTexture;

import java.io.IOException;

public final class ServerAddress extends HudModule {
    private DynamicTexture icon;
    private byte[] iconData;

    public ServerAddress() {
        super("server_address", "Server Display", "The current server address or Singleplayer", Category.HUD, "server");
    }

    @Override public boolean hasContent() { return mc.level != null; }

    @Override protected void onDisable() {
        clearIcon();
    }

    @Override public float width(boolean preview) {
        String text = address(preview);
        return textWidth(text) + (icon(preview) != null ? 25 : 0) + 12;
    }

    @Override public float height(boolean preview) { return 22; }

    @Override protected void draw(float partialTicks, boolean preview) {
        DynamicTexture texture = icon(preview);
        float x = 6;
        if (texture != null) {
            Render2D.image(texture, x, 3, 16, 16, 1);
            x += 20;
        }
        text(address(preview), x, 5.5f, textColor.argb());
    }

    private String address(boolean preview) {
        if (mc.level == null && preview) return "play.example.net";
        if (mc.isLocalServer() || mc.getCurrentServer() == null) return "Singleplayer";
        return Privacy.get().server(mc.getCurrentServer().ip);
    }

    private DynamicTexture icon(boolean preview) {
        if (preview && mc.level == null) return null;
        ServerData data = mc.getCurrentServer();
        if (data == null || data.getIconBytes() == null) return null;
        byte[] next = data.getIconBytes();
        if (next != iconData) upload(next);
        return icon;
    }

    private void upload(byte[] data) {
        clearIcon();
        iconData = data;
        try {
            NativeImage image = NativeImage.read(data);
            icon = new DynamicTexture(() -> "Pulse server icon", image);
        } catch (IOException | RuntimeException ignored) {
            icon = null;
        }
    }

    private void clearIcon() {
        if (icon != null) icon.close();
        icon = null;
        iconData = null;
    }
}
