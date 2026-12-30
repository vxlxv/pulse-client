package dev.pulse.client.modules.info;

import dev.pulse.client.hud.HudModule;
import dev.pulse.client.module.Category;
import dev.pulse.client.render.Render2D;
import dev.pulse.client.service.Privacy;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.renderer.texture.DynamicTexture;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.util.Base64;

public final class ServerAddress extends HudModule {
    private DynamicTexture icon;
    private String iconData;

    public ServerAddress() {
        super("server_address", "Server Display", "The current server address or Singleplayer", Category.HUD, "server");
    }

    @Override public boolean hasContent() { return mc.theWorld != null || preview(); }

    private boolean preview() { return false; }

    @Override protected void onDisable() {
        clearIcon();
    }

    @Override public float width(boolean preview) {
        String text = address(preview);
        return textWidth(text) + (icon(preview) >= 0 ? 25 : 0) + 12;
    }

    @Override public float height(boolean preview) { return 22; }

    @Override protected void draw(float partialTicks, boolean preview) {
        int texture = icon(preview);
        float x = 6;
        if (texture >= 0) {
            Render2D.image(texture, x, 3, 16, 16, 1);
            x += 20;
        }
        text(address(preview), x, 5.5f, textColor.argb());
    }

    private String address(boolean preview) {
        if (mc.theWorld == null && preview) return "play.example.net";
        if (mc.isSingleplayer() || mc.getCurrentServerData() == null) return "Singleplayer";
        return Privacy.get().server(mc.getCurrentServerData().serverIP);
    }

    private int icon(boolean preview) {
        if (preview && mc.theWorld == null) return -1;
        ServerData data = mc.getCurrentServerData();
        if (data == null || data.getBase64EncodedIconData() == null) return -1;
        String next = data.getBase64EncodedIconData();
        if (!next.equals(iconData)) upload(next);
        return icon == null ? -1 : icon.getGlTextureId();
    }

    private void upload(String data) {
        clearIcon();
        iconData = data;
        try {
            byte[] bytes = Base64.getDecoder().decode(data);
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(bytes));
            if (image != null && image.getWidth() == 64 && image.getHeight() == 64) icon = new DynamicTexture(image);
        } catch (RuntimeException | java.io.IOException ignored) {
            icon = null;
        }
    }

    private void clearIcon() {
        if (icon != null) icon.deleteGlTexture();
        icon = null;
        iconData = null;
    }
}
