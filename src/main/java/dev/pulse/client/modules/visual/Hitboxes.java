package dev.pulse.client.modules.visual;

import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.render.Theme;
import dev.pulse.client.setting.BooleanSetting;
import dev.pulse.client.setting.ColorSetting;
import dev.pulse.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

/** Outlines the real bounding boxes. Reads them only; sizes and hit detection stay untouched. */
public final class Hitboxes extends Module {
    private static final double LOOK_LENGTH = 2;
    private static final double EYE_BAND = 0.01;

    private final BooleanSetting players = add(new BooleanSetting("players", "Players", "", true));
    private final BooleanSetting mobs = add(new BooleanSetting("mobs", "Mobs", "Animals and monsters", true));
    private final BooleanSetting items = add(new BooleanSetting("items", "Dropped items", "", false));
    private final BooleanSetting projectiles = add(new BooleanSetting("projectiles", "Projectiles", "", true));
    private final BooleanSetting others = add(new BooleanSetting("others", "Other entities", "Armour stands, boats, item frames and so on", false));
    private final ColorSetting color = add(new ColorSetting("color", "Colour", "", 0xCC22D3EE));
    private final BooleanSetting highlight = add(new BooleanSetting("highlight", "Highlight target", "Use another colour for the entity you can hit", true));
    private final ColorSetting targetColor = add(new ColorSetting("targetColor", "Target colour", "", Theme.DANGER), highlight::on);
    private final NumberSetting lineWidth = add(new NumberSetting("lineWidth", "Line width", "", 1.5, 0.5, 5, 0.5, " px"));
    private final BooleanSetting eyeLine = add(new BooleanSetting("eyeLine", "Eye line", "Marks the eye height", false));
    private final BooleanSetting lookVector = add(new BooleanSetting("lookVector", "Look direction", "Shows where the entity is looking", false));
    private final NumberSetting distance = add(new NumberSetting("distance", "Maximum distance", "", 48, 4, 128, 4, " blocks"));

    public Hitboxes() {
        super("hitboxes", "Hitboxes", "Shows entity hitboxes at their real size, never through walls", Category.COMBAT, "box");
    }

    private boolean shows(Entity entity) {
        if (entity instanceof EntityPlayer) return players.on();
        if (entity instanceof EntityItem) return items.on();
        if (entity instanceof EntityArrow || entity instanceof EntityThrowable || entity instanceof EntityFireball || entity instanceof EntityFishHook) {
            return projectiles.on();
        }
        return entity instanceof EntityLivingBase && !(entity instanceof EntityArmorStand) ? mobs.on() : others.on();
    }

    @SubscribeEvent public void onRender(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        Entity viewer = mc.getRenderViewEntity();
        if (mc.theWorld == null || viewer == null) return;
        RenderManager camera = mc.getRenderManager();
        double limit = distance.get() * distance.get();
        Entity target = mc.objectMouseOver == null ? null : mc.objectMouseOver.entityHit;

        GlStateManager.enableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GL11.glLineWidth(lineWidth.asFloat());
        for (Entity entity : mc.theWorld.loadedEntityList) {
            if (entity == viewer && mc.gameSettings.thirdPersonView == 0 || entity.isInvisible() || !shows(entity)) continue;
            if (entity.getDistanceSqToEntity(viewer) > limit) continue;
            // Moves the box from its position at the last tick to where the entity is drawn, relative to the camera.
            double x = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * event.partialTicks - camera.viewerPosX;
            double y = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * event.partialTicks - camera.viewerPosY;
            double z = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * event.partialTicks - camera.viewerPosZ;
            AxisAlignedBB box = entity.getEntityBoundingBox().offset(x - entity.posX, y - entity.posY, z - entity.posZ);
            setColor(highlight.on() && entity == target ? targetColor.argb() : color.argb());
            RenderGlobal.drawSelectionBoundingBox(box);
            double eye = y + entity.getEyeHeight();
            if (eyeLine.on() && entity instanceof EntityLivingBase) {
                RenderGlobal.drawSelectionBoundingBox(new AxisAlignedBB(box.minX, eye - EYE_BAND, box.minZ, box.maxX, eye + EYE_BAND, box.maxZ));
            }
            if (lookVector.on() && entity instanceof EntityLivingBase) drawLook(x, eye, z, entity.getLook(event.partialTicks));
        }
        GL11.glLineWidth(1);
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.disableBlend();
        GlStateManager.enableTexture2D();
        GlStateManager.depthMask(true);
    }

    private static void setColor(int argb) {
        GlStateManager.color((argb >> 16 & 255) / 255f, (argb >> 8 & 255) / 255f, (argb & 255) / 255f, (argb >>> 24) / 255f);
    }

    private static void drawLook(double x, double y, double z, Vec3 look) {
        WorldRenderer buffer = Tessellator.getInstance().getWorldRenderer();
        buffer.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION);
        buffer.pos(x, y, z).endVertex();
        buffer.pos(x + look.xCoord * LOOK_LENGTH, y + look.yCoord * LOOK_LENGTH, z + look.zCoord * LOOK_LENGTH).endVertex();
        Tessellator.getInstance().draw();
    }
}
