//? if >=1.21.4 {
/*package totelumarpinades.registries.impl.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import totelumarpinades.registries.api.client.ItemMesh;
import totelumarpinades.registries.impl.Ids;
import totelumarpinades.registries.impl.ItemImpl;

import java.util.Set;
import java.util.function.Consumer;

//? if <1.21.9 {
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
//?} else {
/^import net.minecraft.client.renderer.SubmitNodeCollector;
^///?}
//? if >=1.21.11 {
/^import net.minecraft.client.renderer.rendertype.RenderTypes;
import org.joml.Vector3fc;
^///?} else {
import net.minecraft.client.renderer.RenderType;
//?}

// "totelumregistries:mesh" in the items folder of the resources.
public final class MeshModel implements SpecialModelRenderer<MeshModel.Drawn> {
    // Where the next item is drawn. The game says it when choosing the model, right before asking for the argument.
    private static String view = "";

    public static void next(ItemDisplayContext context) {
        view = context.name();
    }

    // Two equal arguments let the inventory reuse the icon it has already drawn.
    public record Drawn(ItemStack stack, ItemMesh.View view) {
        @Override
        public boolean equals(Object o) {
            return o instanceof Drawn d && d.view == view && ItemStack.isSameItemSameComponents(d.stack, stack);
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
        return new Drawn(stack.copy(), Meshes.view(view));
    }

    //? if <1.21.9 {
    @Override
    public void render(Drawn d, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay, boolean foil) {
        ItemMesh mesh = d == null ? null : Meshes.of(d.stack);
        if (mesh == null) return;
        PoseStack.Pose at = pose.last();
        mesh.draw(new ItemImpl(d.stack), d.view, (texture, glowing, painter) -> {
            if (glowing) {
                painter.accept(Meshes.glow(at, buffers.getBuffer(RenderType.text(Ids.of(texture)))));
                return;
            }
            var out = ItemRenderer.getFoilBuffer(buffers, RenderType.entityCutout(Ids.of(texture)), false, foil);
            painter.accept((x, y, z, u, v, nx, ny, nz) -> Meshes.vertex(at, out, light, overlay, x, y, z, u, v, nx, ny, nz));
        });
    }
    //?} elif <26.1 {
    /^@Override
    public void submit(Drawn d, ItemDisplayContext context, PoseStack pose, SubmitNodeCollector nodes, int light, int overlay, boolean foil, int outline) {
        send(d, pose, nodes, light, overlay);
    }
    ^///?} else {
    /^@Override
    public void submit(Drawn d, PoseStack pose, SubmitNodeCollector nodes, int light, int overlay, boolean foil, int outline) {
        send(d, pose, nodes, light, overlay);
    }
    ^///?}

    //? if >=1.21.9 {
    /^private static void send(Drawn d, PoseStack pose, SubmitNodeCollector nodes, int light, int overlay) {
        ItemMesh mesh = d == null ? null : Meshes.of(d.stack);
        if (mesh == null) return;
        mesh.draw(new ItemImpl(d.stack), d.view, (texture, glowing, painter) -> {
            //? if >=1.21.11 {
            /^¹var type = glowing ? RenderTypes.text(Ids.of(texture)) : RenderTypes.entityCutout(Ids.of(texture));
            ¹^///?} else {
            var type = glowing ? RenderType.text(Ids.of(texture)) : RenderType.entityCutout(Ids.of(texture));
            //?}
            nodes.submitCustomGeometry(pose, type, (at, out) -> painter.accept(glowing ? Meshes.glow(at, out)
                    : (x, y, z, u, v, nx, ny, nz) -> Meshes.vertex(at, out, light, overlay, x, y, z, u, v, nx, ny, nz)));
        });
    }
    ^///?}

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