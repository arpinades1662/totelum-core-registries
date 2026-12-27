package totelumarpinades.registries.impl.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.Entity;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import totelumarpinades.registries.api.Entry;
import totelumarpinades.registries.api.client.ItemMesh;
import totelumarpinades.registries.api.client.WearMesh;
import totelumarpinades.registries.impl.ItemImpl;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Clothes with their own geometry, on any body with the shape of a person: players, zombies, armor stands... */
public final class Wearing {
    private static final Map<Object, WearMesh> BY_ITEM = new ConcurrentHashMap<>();
    private static final float PIXEL = 1 / 16f;
    private static final Worn WORN = new Worn();
    /** The game is drawing a whole player, and not only the arm that the player sees of itself. */
    static boolean whole;

    private Wearing() {
    }

    static void add(Entry<Object> item, WearMesh mesh) {
        item.whenReady(i -> BY_ITEM.put(i, mesh));
    }

    /** What the game has to draw as the armor. */
    public static ModelBiped model(ItemStack stack) {
        WORN.stack = stack;
        return WORN;
    }

    /** Whether its arms are a pixel thinner. */
    private static boolean slim(Object who) {
        return who instanceof AbstractClientPlayer && ((AbstractClientPlayer) who).getSkinType().equals("slim");
    }

    private static void part(WearMesh mesh, ItemStack stack, WearMesh.Part which, ModelRenderer part, boolean slim, ItemMesh.Layers to) {
        GlStateManager.pushMatrix();
        if (part != null) place(part);
        // The game has Y down and the front towards -Z: half a turn.
        GlStateManager.scale(PIXEL, -PIXEL, -PIXEL);
        mesh.draw(new ItemImpl(stack), which, slim, to);
        GlStateManager.popMatrix();
    }

    /** The part itself does not do it when it is hidden, as the arms of the armor stands. */
    private static void place(ModelRenderer p) {
        GlStateManager.translate(p.offsetX + p.rotationPointX * PIXEL, p.offsetY + p.rotationPointY * PIXEL, p.offsetZ + p.rotationPointZ * PIXEL);
        if (p.rotateAngleZ != 0) GlStateManager.rotate((float) Math.toDegrees(p.rotateAngleZ), 0, 0, 1);
        if (p.rotateAngleY != 0) GlStateManager.rotate((float) Math.toDegrees(p.rotateAngleY), 0, 1, 0);
        if (p.rotateAngleX != 0) GlStateManager.rotate((float) Math.toDegrees(p.rotateAngleX), 1, 0, 0);
    }

    /** It has the shape of an armor for the game, but it draws the mesh in the pose of the body that wears it. */
    private static final class Worn extends ModelBiped {
        private ItemStack stack = ItemStack.EMPTY;
        private ModelBiped body = this;
        private int times;

        @Override
        public void setModelAttributes(ModelBase model) {
            super.setModelAttributes(model);
            body = model instanceof ModelBiped ? (ModelBiped) model : this;
            times = 0;
        }

        /** The game calls it once and, if it is enchanted, twice more for the shine. */
        @Override
        public void render(Entity who, float swing, float amount, float age, float yaw, float pitch, float scale) {
            boolean shine = times++ > 0;
            WearMesh mesh = BY_ITEM.get(stack.getItem());
            if (mesh == null || isChild) return;
            ModelBiped b = body;
            if (b == this) setRotationAngles(swing, amount, age, yaw, pitch, scale, who);
            boolean slim = slim(who);
            Sheets to = new Sheets(false, PIXEL, true, shine);
            GlStateManager.pushMatrix();
            // As the model of the body does.
            if (who.isSneaking()) GlStateManager.translate(0, 0.2f, 0);
            part(mesh, stack, WearMesh.Part.HEAD, b.bipedHead, slim, to);
            part(mesh, stack, WearMesh.Part.BODY, b.bipedBody, slim, to);
            part(mesh, stack, WearMesh.Part.RIGHT_ARM, b.bipedRightArm, slim, to);
            part(mesh, stack, WearMesh.Part.LEFT_ARM, b.bipedLeftArm, slim, to);
            part(mesh, stack, WearMesh.Part.RIGHT_LEG, b.bipedRightLeg, slim, to);
            part(mesh, stack, WearMesh.Part.LEFT_LEG, b.bipedLeftLeg, slim, to);
            GlStateManager.popMatrix();
        }
    }

    /** Sews a sleeve to the arms of the models of the players. Other mods may change them at any time. */
    static void sew() {
        if (BY_ITEM.isEmpty()) return;
        for (RenderPlayer r : Minecraft.getMinecraft().getRenderManager().getSkinMap().values()) {
            ModelPlayer m = r.getMainModel();
            sew(m.bipedRightArm, true);
            sew(m.bipedLeftArm, false);
        }
    }

    private static void sew(ModelRenderer arm, boolean right) {
        if (arm.childModels != null) for (ModelRenderer c : arm.childModels) if (c instanceof Sleeve) return;
        arm.addChild(new Sleeve(right));
    }

    /** What the player sees on its own arm. It is drawn with it, already in its place. */
    private static final class Sleeve extends ModelRenderer {
        private final boolean right;

        Sleeve(boolean right) {
            // Not the model of the player: the game puts arrows in any of its pieces, and this one has no boxes.
            super(new ModelBase() {
            });
            this.right = right;
        }

        @Override
        public void render(float scale) {
            AbstractClientPlayer who = Minecraft.getMinecraft().player;
            if (whole || who == null) return;
            ItemStack stack = who.getItemStackFromSlot(EntityEquipmentSlot.CHEST);
            WearMesh mesh = BY_ITEM.get(stack.getItem());
            if (mesh == null) return;
            part(mesh, stack, right ? WearMesh.Part.RIGHT_ARM : WearMesh.Part.LEFT_ARM, null, slim(who), new Sheets(stack.hasEffect(), PIXEL, true, false));
            // The second layer of the skin comes now.
            Sheets.bind(who.getLocationSkin());
        }
    }
}
