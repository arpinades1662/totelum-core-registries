package totelumarpinades.registries.impl.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import org.apache.commons.lang3.tuple.Pair;
import org.lwjgl.opengl.GL11;
import totelumarpinades.registries.api.Entry;
import totelumarpinades.registries.api.client.ItemMesh;
import totelumarpinades.registries.impl.ItemImpl;

import javax.vecmath.Matrix4f;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Items that draw themselves, through the special renderer of 1.12.2. */
final class Meshes extends TileEntityItemStackRenderer {
    private static final Map<Item, ItemMesh> BY_ITEM = new ConcurrentHashMap<>();
    private static final Meshes RENDERER = new Meshes();
    /** The special renderer is not told where it draws: the model writes it here just before. */
    private static ItemMesh.View view = ItemMesh.View.OTHER;

    private Meshes() {
    }

    static void add(Entry<Object> item, ItemMesh mesh) {
        item.whenReady(o -> {
            BY_ITEM.put((Item) o, mesh);
            ((Item) o).setTileEntityItemStackRenderer(RENDERER);
        });
    }

    static void bake(ModelBakeEvent e) {
        for (Item item : BY_ITEM.keySet()) {
            ModelResourceLocation name = new ModelResourceLocation(item.getRegistryName(), "inventory");
            IBakedModel model = e.getModelRegistry().getObject(name);
            if (model != null) e.getModelRegistry().putObject(name, new WithView(model));
        }
    }

    private static final class WithView extends BakedModelWrapper<IBakedModel> {
        WithView(IBakedModel model) {
            super(model);
        }

        @Override
        public Pair<? extends IBakedModel, Matrix4f> handlePerspective(ItemCameraTransforms.TransformType type) {
            view = view(type);
            return Pair.of(this, super.handlePerspective(type).getRight());
        }
    }

    private static ItemMesh.View view(ItemCameraTransforms.TransformType type) {
        switch (type) {
            case FIRST_PERSON_RIGHT_HAND: return ItemMesh.View.FIRST_PERSON_RIGHT;
            case FIRST_PERSON_LEFT_HAND: return ItemMesh.View.FIRST_PERSON_LEFT;
            case THIRD_PERSON_RIGHT_HAND: return ItemMesh.View.THIRD_PERSON_RIGHT;
            case THIRD_PERSON_LEFT_HAND: return ItemMesh.View.THIRD_PERSON_LEFT;
            case GUI: return ItemMesh.View.GUI;
            case GROUND: return ItemMesh.View.GROUND;
            case FIXED: return ItemMesh.View.FIXED;
            case HEAD: return ItemMesh.View.HEAD;
            default: return ItemMesh.View.OTHER;
        }
    }

    @Override
    public void renderByItem(ItemStack stack, float partialTick) {
        ItemMesh mesh = BY_ITEM.get(stack.getItem());
        if (mesh == null) return;
        mesh.draw(new ItemImpl(stack), view, (texture, glowing, painter) -> {
            Minecraft.getMinecraft().getTextureManager().bindTexture(new ResourceLocation(texture));
            float x = OpenGlHelper.lastBrightnessX, y = OpenGlHelper.lastBrightnessY;
            if (glowing) {
                GlStateManager.disableLighting();
                OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
            }
            Tessellator t = Tessellator.getInstance();
            BufferBuilder b = t.getBuffer();
            b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_NORMAL);
            painter.accept((px, py, pz, u, v, nx, ny, nz) -> b.pos(px, py, pz).tex(u, v).normal(nx, ny, nz).endVertex());
            t.draw();
            if (glowing) {
                OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, x, y);
                GlStateManager.enableLighting();
            }
        });
    }
}