package totelumarpinades.registries.impl.client;

import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import org.apache.commons.lang3.tuple.Pair;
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
        //? if <1.12.2 {
        /*Drawers.place();
        *///?}
        //? if >=1.9 {
        for (Item item : BY_ITEM.keySet()) {
            ModelResourceLocation name = new ModelResourceLocation(item.getRegistryName(), "inventory");
            IBakedModel model = e.getModelRegistry().getObject(name);
            if (model != null) e.getModelRegistry().putObject(name, new WithView(model));
        }
        //?} else {
        /*// Here also those without a mesh: the game does not know how the models of the later versions have to be held.
        JsonModel.forget();
        for (Object o : totelumarpinades.registries.impl.Registrar.registered(totelumarpinades.registries.api.RegistryIds.ITEM)) {
            ResourceLocation id = ((Item) o).getRegistryName();
            ModelResourceLocation name = new ModelResourceLocation(id, "inventory");
            IBakedModel model = e.getModelRegistry().getObject(name);
            JsonModel json = model == null ? null : JsonModel.of((Item) o);
            if (json != null) e.getModelRegistry().putObject(name, new WithView(model, json));
        }
        JsonModel.forget();
        *///?}
    }

    private static final class WithView extends BakedModelWrapper<IBakedModel> {
        //? if >=1.9 {
        WithView(IBakedModel model) {
            super(model);
        }
        //?} else {
        /*private final JsonModel json;

        WithView(IBakedModel model, JsonModel json) {
            super(model);
            this.json = json;
        }
        *///?}

        @Override
        //? if >=1.9 {
        public Pair<? extends IBakedModel, Matrix4f> handlePerspective(ItemCameraTransforms.TransformType type) {
            view = view(type);
            return Pair.of(this, super.handlePerspective(type).getRight());
        }
        //?} else {
        /*protected Matrix4f matrix(ItemCameraTransforms.TransformType type) {
            view = view(type);
            return json.stands() ? Stands.matrix(json, type, isGui3d(), isBuiltInRenderer()) : super.matrix(type);
        }
        *///?}
    }

    private static ItemMesh.View view(ItemCameraTransforms.TransformType type) {
        switch (type) {
            //? if >=1.9 {
            case FIRST_PERSON_RIGHT_HAND: return ItemMesh.View.FIRST_PERSON_RIGHT;
            case FIRST_PERSON_LEFT_HAND: return ItemMesh.View.FIRST_PERSON_LEFT;
            case THIRD_PERSON_RIGHT_HAND: return ItemMesh.View.THIRD_PERSON_RIGHT;
            case THIRD_PERSON_LEFT_HAND: return ItemMesh.View.THIRD_PERSON_LEFT;
            //?} else {
            /*case FIRST_PERSON: return ItemMesh.View.FIRST_PERSON_RIGHT;
            case THIRD_PERSON: return ItemMesh.View.THIRD_PERSON_RIGHT;
            *///?}
            case GUI: return ItemMesh.View.GUI;
            //? if >=1.8.8 {
            case GROUND: return ItemMesh.View.GROUND;
            case FIXED: return ItemMesh.View.FIXED;
            //?}
            case HEAD: return ItemMesh.View.HEAD;
            /*? if =1.8 {*//*case NONE: return ItemMesh.View.FIXED;*//*?}*/
            default: return ItemMesh.View.OTHER;
        }
    }

    @Override
    /*? if >=1.12 {*/public void renderByItem(ItemStack stack, float partialTick)/*?} else {*//*public void renderByItem(ItemStack stack)*//*?}*/ {
        ItemMesh mesh = BY_ITEM.get(stack.getItem());
        if (mesh == null) return;
        //? if =1.8 {
        /*// It says nothing of those on the ground: they get here without their place.
        if (view == null) Stands.ground(stack);
        *///?}
        boolean near = /*? if =1.8 {*//*view != null && *//*?}*/view.isFirstPerson() || view == ItemMesh.View.GUI;
        mesh.draw(new ItemImpl(stack), /*? if =1.8 {*//*view == null ? ItemMesh.View.GROUND : *//*?}*/view, new Sheets(stack.hasEffect(), near ? 0 : 1, false, false));
        /*? if =1.8 {*//*view = null;*//*?}*/
    }

    /** JPG images are read by {@link SmoothTexture}, with their smaller versions; the game reads the rest as they are. */
    static ResourceLocation texture(String id) {
        return id.endsWith(".jpg") ? SmoothTexture.of(id) : new ResourceLocation(id);
    }

    /** Fur and skin of high resolution, always with mipmaps. */
    static ResourceLocation smooth(String id) {
        return id.startsWith("minecraft:") ? new ResourceLocation(id) : SmoothTexture.of(id);
    }
}
