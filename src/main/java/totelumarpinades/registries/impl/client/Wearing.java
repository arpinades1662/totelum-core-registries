package totelumarpinades.registries.impl.client;

//? if >=1.15 {
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.texture.OverlayTexture;
//?} else {
/*import com.mojang.blaze3d.platform.GlStateManager;
*///?}
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import totelumarpinades.registries.api.Entry;
import totelumarpinades.registries.api.client.WearMesh;
import totelumarpinades.registries.impl.ItemImpl;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

//? if >=1.21.9 {
/*import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
*///?} elif >=1.21.2 {
/*import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
*///?} else {
import net.minecraft.world.entity.LivingEntity;
//?}

/** Clothes with their own geometry, on any body with the shape of a person: players, zombies, armor stands... */
public final class Wearing {
    private static final Map<Object, WearMesh> BY_ITEM = new ConcurrentHashMap<>();
    private static final float PIXEL = 1 / 16f;

    private Wearing() {
    }

    static void add(Entry<Object> item, WearMesh mesh) {
        item.whenReady(i -> BY_ITEM.put(i, mesh));
    }

    public static boolean has(ItemStack stack) {
        return BY_ITEM.containsKey(stack.getItem());
    }

    /** Whether its arms are a pixel thinner. */
    public static boolean slim(AbstractClientPlayer who) {
        //? if >=1.20.2 {
        /*return who.getSkin().model().name().equals("SLIM");
        *///?} else {
        return who.getModelName().equals("slim");
        //?}
    }

    /** With the model in the pose that it has just been drawn in. */
    //? if >=1.21.2 {
    /*public static void draw(HumanoidRenderState who, HumanoidModel<?> body, PoseStack pose, Sheets to, int light) {
        if (BY_ITEM.isEmpty() || who.isBaby) return;
        //? if >=1.21.9 {
        /^boolean slim = who instanceof AvatarRenderState a && a.skin.model().name().equals("SLIM");
        ^///?} else {
        boolean slim = who instanceof PlayerRenderState p && p.skin.model().name().equals("SLIM");
        //?}
        pose.pushPose();
        body.root().translateAndRotate(pose);
        //? if >=1.21.4 {
        whole(who.headEquipment, body, slim, pose, to, light);
        whole(who.chestEquipment, body, slim, pose, to, light);
        whole(who.legsEquipment, body, slim, pose, to, light);
        whole(who.feetEquipment, body, slim, pose, to, light);
        //?} else {
        /^whole(who.headItem, body, slim, pose, to, light);
        whole(who.chestItem, body, slim, pose, to, light);
        whole(who.legsItem, body, slim, pose, to, light);
        whole(who.feetItem, body, slim, pose, to, light);
        ^///?}
        pose.popPose();
    }
    *///?} elif <1.15 {
    /*public static void draw(LivingEntity who, HumanoidModel<?> body) {
        if (BY_ITEM.isEmpty() || body.young) return;
        boolean slim = who instanceof AbstractClientPlayer && slim((AbstractClientPlayer) who);
        GlStateManager.pushMatrix();
        // As the model of the body does.
        if (who.isVisuallySneaking()) GlStateManager.translatef(0, 0.2f, 0);
        whole(who.getItemBySlot(EquipmentSlot.HEAD), body, slim);
        whole(who.getItemBySlot(EquipmentSlot.CHEST), body, slim);
        whole(who.getItemBySlot(EquipmentSlot.LEGS), body, slim);
        whole(who.getItemBySlot(EquipmentSlot.FEET), body, slim);
        GlStateManager.popMatrix();
    }
    *///?} else {
    public static void draw(LivingEntity who, HumanoidModel<?> body, PoseStack pose, Sheets to, int light) {
        if (BY_ITEM.isEmpty() || body.young) return;
        boolean slim = who instanceof AbstractClientPlayer && slim((AbstractClientPlayer) who);
        whole(who.getItemBySlot(EquipmentSlot.HEAD), body, slim, pose, to, light);
        whole(who.getItemBySlot(EquipmentSlot.CHEST), body, slim, pose, to, light);
        whole(who.getItemBySlot(EquipmentSlot.LEGS), body, slim, pose, to, light);
        whole(who.getItemBySlot(EquipmentSlot.FEET), body, slim, pose, to, light);
    }
    //?}

    //? if >=1.15 {
    private static void whole(ItemStack stack, HumanoidModel<?> body, boolean slim, PoseStack pose, Sheets to, int light) {
        WearMesh mesh = BY_ITEM.get(stack.getItem());
        if (mesh == null) return;
        part(mesh, stack, WearMesh.Part.HEAD, body.head, slim, pose, to, light);
        part(mesh, stack, WearMesh.Part.BODY, body.body, slim, pose, to, light);
        part(mesh, stack, WearMesh.Part.RIGHT_ARM, body.rightArm, slim, pose, to, light);
        part(mesh, stack, WearMesh.Part.LEFT_ARM, body.leftArm, slim, pose, to, light);
        part(mesh, stack, WearMesh.Part.RIGHT_LEG, body.rightLeg, slim, pose, to, light);
        part(mesh, stack, WearMesh.Part.LEFT_LEG, body.leftLeg, slim, pose, to, light);
    }

    /** The sleeve on the arm that the player sees of itself. */
    public static void arm(AbstractClientPlayer who, ModelPart arm, boolean right, PoseStack pose, Sheets to, int light) {
        if (who == null) return;
        ItemStack stack = who.getItemBySlot(EquipmentSlot.CHEST);
        WearMesh mesh = BY_ITEM.get(stack.getItem());
        if (mesh != null) part(mesh, stack, right ? WearMesh.Part.RIGHT_ARM : WearMesh.Part.LEFT_ARM, arm, slim(who), pose, to, light);
    }

    private static void part(WearMesh mesh, ItemStack stack, WearMesh.Part which, ModelPart part, boolean slim, PoseStack pose, Sheets to, int light) {
        pose.pushPose();
        part.translateAndRotate(pose);
        // The game has Y down and the front towards -Z: half a turn.
        pose.scale(PIXEL, -PIXEL, -PIXEL);
        mesh.draw(new ItemImpl(stack), which, slim, to.layers(stack, stack.hasFoil(), pose, light, OverlayTexture.NO_OVERLAY, PIXEL, true));
        pose.popPose();
    }
    //?} else {
    /*private static void whole(ItemStack stack, HumanoidModel<?> body, boolean slim) {
        WearMesh mesh = BY_ITEM.get(stack.getItem());
        if (mesh == null) return;
        part(mesh, stack, WearMesh.Part.HEAD, body.head, slim);
        part(mesh, stack, WearMesh.Part.BODY, body.body, slim);
        part(mesh, stack, WearMesh.Part.RIGHT_ARM, body.rightArm, slim);
        part(mesh, stack, WearMesh.Part.LEFT_ARM, body.leftArm, slim);
        part(mesh, stack, WearMesh.Part.RIGHT_LEG, body.rightLeg, slim);
        part(mesh, stack, WearMesh.Part.LEFT_LEG, body.leftLeg, slim);
    }

    // The sleeve on the arm that the player sees of itself.
    public static void arm(AbstractClientPlayer who, ModelPart arm, boolean right) {
        if (who == null) return;
        ItemStack stack = who.getItemBySlot(EquipmentSlot.CHEST);
        WearMesh mesh = BY_ITEM.get(stack.getItem());
        if (mesh == null) return;
        part(mesh, stack, right ? WearMesh.Part.RIGHT_ARM : WearMesh.Part.LEFT_ARM, arm, slim(who));
        // The other hand may come now.
        Sheets.bind(who.getSkinTextureLocation());
    }

    private static void part(WearMesh mesh, ItemStack stack, WearMesh.Part which, ModelPart p, boolean slim) {
        GlStateManager.pushMatrix();
        // The part itself does not do it when it is hidden, as the arms of the armor stands.
        GlStateManager.translatef(p.translateX + p.x * PIXEL, p.translateY + p.y * PIXEL, p.translateZ + p.z * PIXEL);
        if (p.zRot != 0) GlStateManager.rotatef((float) Math.toDegrees(p.zRot), 0, 0, 1);
        if (p.yRot != 0) GlStateManager.rotatef((float) Math.toDegrees(p.yRot), 0, 1, 0);
        if (p.xRot != 0) GlStateManager.rotatef((float) Math.toDegrees(p.xRot), 1, 0, 0);
        // The game has Y down and the front towards -Z: half a turn.
        GlStateManager.scalef(PIXEL, -PIXEL, -PIXEL);
        GlStateManager.enableRescaleNormal();
        mesh.draw(new ItemImpl(stack), which, slim, new Sheets(stack, PIXEL, true));
        GlStateManager.popMatrix();
    }
    *///?}
}
