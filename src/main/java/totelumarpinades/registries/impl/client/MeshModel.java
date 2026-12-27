//? if >=1.21.4 {
/*package totelumarpinades.registries.impl.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import totelumarpinades.registries.api.client.ItemMesh;

import java.util.Set;
import java.util.function.Consumer;

//? if <1.21.9 {
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
//?} else {
/^import net.minecraft.client.renderer.SubmitNodeCollector;
^///?}
//? if >=1.21.11 {
/^import org.joml.Vector3fc;
^///?}

// "totelumregistries:mesh" in the items folder of the resources.
public final class MeshModel implements SpecialModelRenderer<MeshModel.Drawn> {
    // Where the next item is drawn. The game says it when choosing the model, right before asking for the argument.
    private static String view = "";

    public static void next(ItemDisplayContext context) {
        view = context.name();
    }

    // Two equal arguments let the inventory reuse the icon it has already drawn.
    public record Drawn(ItemStack stack, ItemMesh.View view, int looks) {
        @Override
        public boolean equals(Object o) {
            return o instanceof Drawn d && d.view == view && d.looks == looks && ItemStack.isSameItemSameComponents(d.stack, stack);
        }

        @Override
        public int hashCode() {
            return 31 * ItemStack.hashItemAndComponents(stack) + view.hashCode();
        }
    }

    //? if >=26.1 {
    /^public record Unbaked() implements SpecialModelRenderer.Unbaked<Drawn> {
    ^///?} else {
    public record Unbaked() implements SpecialModelRenderer.Unbaked {
    //?}
        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(new Unbaked());

        //? if >=26.1 {
        /^@Override
        public SpecialModelRenderer<Drawn> bake(SpecialModelRenderer.BakingContext context) {
            return new MeshModel();
        }
        ^///?} elif >=1.21.9 {
        /^@Override
        public SpecialModelRenderer<?> bake(SpecialModelRenderer.BakingContext context) {
            return new MeshModel();
        }
        ^///?} else {
        @Override
        public SpecialModelRenderer<?> bake(EntityModelSet models) {
            return new MeshModel();
        }
        //?}

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }

    @Override
    public Drawn extractArgument(ItemStack stack) {
        return new Drawn(stack.copy(), Meshes.view(view), Meshes.looks(stack));
    }

    //? if <1.21.9 {
    @Override
    public void render(Drawn d, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay, boolean foil) {
        send(d, pose, new Sheets(buffers), light, overlay, foil);
    }
    //?} elif <26.1 {
    /^@Override
    public void submit(Drawn d, ItemDisplayContext context, PoseStack pose, SubmitNodeCollector nodes, int light, int overlay, boolean foil, int outline) {
        send(d, pose, new Sheets(nodes), light, overlay, foil);
    }
    ^///?} else {
    /^@Override
    public void submit(Drawn d, PoseStack pose, SubmitNodeCollector nodes, int light, int overlay, boolean foil, int outline) {
        send(d, pose, new Sheets(nodes), light, overlay, foil);
    }
    ^///?}

    private static void send(Drawn d, PoseStack pose, Sheets to, int light, int overlay, boolean foil) {
        ItemMesh mesh = d == null ? null : Meshes.of(d.stack);
        if (mesh != null) Meshes.draw(mesh, d.stack, d.view, foil, pose, to, light, overlay);
    }

    // Meshes fit in one block: it only decides how the icon is framed.
    //? if >=1.21.11 {
    /^@Override
    public void getExtents(Consumer<Vector3fc> out) {
        out.accept(new Vector3f(0, 0, 0));
        out.accept(new Vector3f(1, 1, 1));
    }
    ^///?} elif >=1.21.6 {
    /^@Override
    public void getExtents(Set<Vector3f> out) {
        out.add(new Vector3f(0, 0, 0));
        out.add(new Vector3f(1, 1, 1));
    }
    ^///?}
}
*///?}
