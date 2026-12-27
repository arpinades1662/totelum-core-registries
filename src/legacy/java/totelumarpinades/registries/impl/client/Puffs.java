package totelumarpinades.registries.impl.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;
import totelumarpinades.registries.api.client.Puff;
import totelumarpinades.registries.internal.PuffField;

/** Every {@link Puff}, all of them at once, when the game has finished the world: after everything solid and after the water. */
final class Puffs {
    private static final String IMAGE = "totelumregistries:textures/misc/puffs.png";
    private static final PuffField FIELD = new PuffField();
    private static float[] bent = new float[0];
    private static World world;
    private static int skipped;

    private Puffs() {
    }

    static void add(Puff p) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null || !wanted(mc.gameSettings.particleSetting)) return;
        if (mc.world != world) {
            FIELD.clear();
            world = mc.world;
        }
        int light = Lens.light(world, new BlockPos(p.x, p.y + 0.3, p.z));
        float block = (light >> 4 & 15) / 15f, sky = (light >> 20 & 15) / 15f;
        FIELD.add(p, 0.04f + 0.96f * Math.max(block / (4 - 3 * block), sky / (4 - 3 * sky) * Lens.sky(1)), light);
    }

    /** What the player has chosen for the particles: 0 is all of them, 1 less and 2 hardly any. */
    private static boolean wanted(int setting) {
        return setting == 0 || setting == 1 && (skipped++ & 1) == 0;
    }

    static void tick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world != world) {
            FIELD.clear();
            world = null;
        } else if (!mc.isGamePaused()) {
            FIELD.tick(0.05f);
        }
    }

    /** From the last event of the world, with its matrices. */
    static void draw(float partial) {
        if (FIELD.count() == 0) return;
        ResourceLocation image = SmoothTexture.over(IMAGE, false, 512);
        if (image == null) return;
        boolean lit = !Lens.shaded();
        if (bent.length < FIELD.room()) bent = new float[FIELD.room() * 3 / 2];
        float[] b = bent, turn = Lens.angles();
        Vec3d c = Lens.at(), out = ActiveRenderInfo.getCameraPosition();
        int n = FIELD.build(c.x, c.y, c.z, turn[0], turn[1], partial, lit, b);
        if (n == 0) return;
        Corners.begin();
        for (int i = 0, end = n * PuffField.VERTEX; i < end; i += PuffField.VERTEX) {
            int argb = (int) (b[i + 8] * 255) << 24 | (int) (b[i + 5] * 255) << 16 | (int) (b[i + 6] * 255) << 8 | (int) (b[i + 7] * 255);
            Corners.add(b[i], b[i + 1], b[i + 2], argb, b[i + 3], b[i + 4], (int) b[i + 9], 0, 1, 0);
        }
        // Their light is already in their color, unless a shader pack puts its own.
        boolean had = lightmap(!lit);
        // The game has just turned it off, but its numbers are still there.
        GlStateManager.enableFog();
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.disableAlpha();
        GlStateManager.enableBlend();
        Sheets.usualBlend();
        GlStateManager.depthMask(false);
        GlStateManager.shadeModel(GL11.GL_SMOOTH);
        GlStateManager.pushMatrix();
        // The middle of the world is at the feet of whoever looks.
        GlStateManager.translate(out.x, out.y, out.z);
        Sheets.bind(image);
        Corners.draw(true, !lit);
        GlStateManager.popMatrix();
        GlStateManager.shadeModel(GL11.GL_FLAT);
        GlStateManager.depthMask(true);
        GlStateManager.disableBlend();
        GlStateManager.enableAlpha();
        GlStateManager.enableCull();
        GlStateManager.disableFog();
        lightmap(had);
    }

    /** @return how it was */
    private static boolean lightmap(boolean on) {
        GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        boolean was = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);
        if (on) GlStateManager.enableTexture2D();
        else GlStateManager.disableTexture2D();
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
        return was;
    }
}
