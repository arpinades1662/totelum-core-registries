package totelumarpinades.registries.impl.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import totelumarpinades.registries.api.client.Brush;
import totelumarpinades.registries.api.client.ItemMesh;

import java.util.function.Consumer;

/** Where the meshes of the items and of the clothes go: right to the screen. */
final class Sheets implements ItemMesh.Layers {
    private static final ResourceLocation GLINT = new ResourceLocation("textures/misc/enchanted_item_glint.png");

    private final boolean shiny;
    private final float unit;
    private final boolean cloth;
    private final boolean shine;

    /**
     * @param shiny it is enchanted
     * @param unit  size of a unit of the mesh in blocks, or 0 if it is right in front of the player
     * @param cloth both sides of everything are seen
     * @param shine the game is only drawing the shine over what is already there, with its own colors
     */
    Sheets(boolean shiny, float unit, boolean cloth, boolean shine) {
        this.shiny = shiny;
        this.unit = unit;
        this.cloth = cloth;
        this.shine = shine;
    }

    @Override
    public void draw(String texture, boolean glowing, Consumer<Brush> painter) {
        if (glowing) glow(Meshes.texture(texture), painter);
        else if (cloth) drawBothSides(texture, painter);
        else paint(Meshes.texture(texture), false, painter);
    }

    @Override
    public void drawBothSides(String texture, Consumer<Brush> painter) {
        paint(Meshes.smooth(texture), true, painter);
    }

    @Override
    public float distance() {
        return unit == 0 ? 0 : Lens.distance(unit);
    }

    private void paint(ResourceLocation texture, boolean both, Consumer<Brush> painter) {
        Corners.begin();
        painter.accept(new Paint());
        if (shine) {
            Corners.draw(false, false);
            return;
        }
        boolean blend = GL11.glIsEnabled(GL11.GL_BLEND), cull = both && GL11.glIsEnabled(GL11.GL_CULL_FACE);
        bind(texture);
        GlStateManager.disableBlend();
        if (cull) GlStateManager.disableCull();
        GlStateManager.shadeModel(GL11.GL_SMOOTH);
        Corners.draw(true, false);
        if (shiny) glint();
        GlStateManager.shadeModel(GL11.GL_FLAT);
        if (cull) GlStateManager.enableCull();
        if (blend) GlStateManager.enableBlend();
    }

    /** For sights, lasers and flashes: soft transparency and no shading. */
    private void glow(ResourceLocation texture, Consumer<Brush> painter) {
        if (shine) return;
        Corners.begin();
        painter.accept((x, y, z, u, v, nx, ny, nz) -> Corners.add(x, y, z, -1, u, v, 0, nx, ny, nz));
        boolean blend = GL11.glIsEnabled(GL11.GL_BLEND), cull = GL11.glIsEnabled(GL11.GL_CULL_FACE), lighting = GL11.glIsEnabled(GL11.GL_LIGHTING);
        float x = OpenGlHelper.lastBrightnessX, y = OpenGlHelper.lastBrightnessY;
        bind(texture);
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.enableBlend();
        usualBlend();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
        Corners.draw(true, false);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, x, y);
        if (!blend) GlStateManager.disableBlend();
        if (cull) GlStateManager.enableCull();
        if (lighting) GlStateManager.enableLighting();
    }

    /** What has just been drawn, again and only where it is seen, as the game does with the armor. */
    private static void glint() {
        // The texture goes round in fifty ticks.
        float time = Minecraft.getSystemTime() % 2500 / 50f;
        boolean lighting = GL11.glIsEnabled(GL11.GL_LIGHTING);
        bind(GLINT);
        Minecraft.getMinecraft().entityRenderer.setupFogColor(true);
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(/*? if >=1.9 {*/GlStateManager.SourceFactor.SRC_COLOR, GlStateManager.DestFactor.ONE/*?} else {*//*GL11.GL_SRC_COLOR, GL11.GL_ONE*//*?}*/);
        GlStateManager.depthFunc(GL11.GL_EQUAL);
        GlStateManager.depthMask(false);
        GlStateManager.color(0.38f, 0.19f, 0.608f, 1);
        for (int i = 0; i < 2; i++) {
            GlStateManager.matrixMode(GL11.GL_TEXTURE);
            GlStateManager.pushMatrix();
            GlStateManager.loadIdentity();
            GlStateManager.scale(1 / 3f, 1 / 3f, 1 / 3f);
            GlStateManager.rotate(30 - i * 60, 0, 0, 1);
            GlStateManager.translate(0, time * (0.001f + i * 0.003f) * 20, 0);
            GlStateManager.matrixMode(GL11.GL_MODELVIEW);
            Corners.draw(false, false);
            GlStateManager.matrixMode(GL11.GL_TEXTURE);
            GlStateManager.popMatrix();
        }
        GlStateManager.matrixMode(GL11.GL_MODELVIEW);
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.depthMask(true);
        GlStateManager.depthFunc(GL11.GL_LEQUAL);
        usualBlend();
        GlStateManager.disableBlend();
        if (lighting) GlStateManager.enableLighting();
        Minecraft.getMinecraft().entityRenderer.setupFogColor(false);
    }

    static void usualBlend() {
        GlStateManager.tryBlendFuncSeparate(/*? if >=1.9 {*/GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO/*?} else {*//*GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO*//*?}*/);
    }

    static void bind(ResourceLocation texture) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
    }

    /** The brush of everything that does not glow. */
    private static final class Paint implements Brush {
        private int color = -1;

        @Override
        public void color(int argb) {
            color = argb;
        }

        @Override
        public void vertex(float x, float y, float z, float u, float v, float nx, float ny, float nz) {
            Corners.add(x, y, z, color, u, v, 0, nx, ny, nz);
        }
    }
}
