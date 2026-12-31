//? if forge && <1.15.2 {
/*package totelumarpinades.registries.impl.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.block.model.ItemTransforms;
//? if >=1.14
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import totelumarpinades.registries.api.client.HeldControl;

import java.util.concurrent.CompletableFuture;
//? if >=1.15 {
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
//?}

// The ones of Grafts that only a client has.
public final class ClientGrafts {
    private ClientGrafts() {
    }

    public static boolean sprints(LivingEntity e) {
        return !HeldHooks.isLocal(e) || HeldHooks.movement() == HeldControl.Movement.FREE;
    }

    public static CompletableFuture<Void> reloaded(CompletableFuture<Void> all) {
        all.thenRun(ClientHooks::reloaded);
        return all;
    }

    public static boolean breaking() {
        if (!HeldHooks.takesClicks()) return false;
        HeldHooks.stopBreaking();
        return true;
    }

    public static ItemStack keep(ItemStack shown) {
        ItemStack now = HeldHooks.sameItem(shown);
        return now != null ? now : shown;
    }

    public static boolean down(KeyMapping key) {
        return key.isDown() && HeldHooks.allows(key);
    }

    public static boolean wheel(long window, double sideways, double amount) {
        return HeldHooks.scroll(amount);
    }

    public static double slow(double turn) {
        return turn * HeldHooks.sensitivity();
    }

    public static void inventory(InventoryScreen screen, float partial, int mouseX, int mouseY) {
        ClientHooks.inventory(new CanvasImpl(), screen.getGuiLeft(), screen.getGuiTop(), mouseX, mouseY);
    }

    public static void tooltip(int mouseX, int mouseY, float partial) {
        CanvasImpl.late(mouseX, mouseY);
    }

    public static ResourceLocation golem(IronGolem golem) {
        return Textures.ofGolem(golem);
    }

    public static HumanoidModel.ArmPose pose(AbstractClientPlayer who, ItemStack main, ItemStack off, InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND && HeldHooks.twoHanded(who.getMainHandItem()) ? HumanoidModel.ArmPose.BOW_AND_ARROW : null;
    }

    public static void gui() {
        Meshes.place = "GUI";
    }

    public static void ground() {
        Meshes.place = "GROUND";
    }

    private static void arms(HumanoidModel<?> model, LivingEntity who) {
        if (who instanceof Player) HeldHooks.place(model, HeldHooks.arms(who));
    }

    //? if >=1.15 {
    public static void arms(HumanoidModel<?> model, LivingEntity who, float swing, float amount, float age, float yaw, float pitch) {
        arms(model, who);
    }

    public static void wear(HumanoidArmorLayer<?, ?, ?> layer, PoseStack pose, MultiBufferSource buffers, int light, LivingEntity who, float swing, float amount, float partial, float age, float yaw, float pitch) {
        EntityModel<?> body = layer.getParentModel();
        if (body instanceof HumanoidModel) Wearing.draw(who, (HumanoidModel<?>) body, pose, new Sheets(buffers), light);
    }

    public static boolean plain(PoseStack pose, MultiBufferSource buffers, LivingEntity who, float swing, float amount, float partial, float age, float yaw, float pitch, EquipmentSlot slot, int light) {
        return Wearing.has(who.getItemBySlot(slot));
    }

    public static void sleeve(PlayerRenderer all, PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer who, ModelPart arm, ModelPart sleeve) {
        Wearing.arm(who, arm, arm == all.getModel().rightArm, pose, new Sheets(buffers), light);
    }

    public static void place(ItemStack stack, ItemTransforms.TransformType view, boolean left, PoseStack pose, MultiBufferSource buffers, int light, int overlay, BakedModel model) {
        Meshes.place = view.name();
    }

    public static boolean mesh(ItemStack stack, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        return Meshes.draw(stack, Meshes.place, pose, buffers, light, overlay);
    }
    //?} elif <1.14 {
    /^public static void arms(HumanoidModel model, float swing, float amount, float age, float yaw, float pitch, float scale, net.minecraft.world.entity.Entity who) {
        if (who instanceof LivingEntity) arms(model, (LivingEntity) who);
    }

    public static void wear(LivingEntity who, float swing, float amount, float partial, float age, float yaw, float pitch, float scale) {
        Object all = net.minecraft.client.Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(who);
        EntityModel body = all instanceof net.minecraft.client.renderer.entity.LivingEntityRenderer ? ((net.minecraft.client.renderer.entity.LivingEntityRenderer) all).getMainModel() : null;
        if (body instanceof HumanoidModel) Wearing.draw(who, (HumanoidModel) body);
    }

    public static boolean plain(LivingEntity who, float swing, float amount, float partial, float age, float yaw, float pitch, float scale, EquipmentSlot slot) {
        return Wearing.has(who.getItemBySlot(slot));
    }

    public static void right(PlayerRenderer all, AbstractClientPlayer who) {
        Wearing.arm(who, all.getMainModel().rightArm, true);
    }

    public static void left(PlayerRenderer all, AbstractClientPlayer who) {
        Wearing.arm(who, all.getMainModel().leftArm, false);
    }

    public static void place(ItemStack stack, BakedModel model, ItemTransforms.TransformType view, boolean left) {
        Meshes.place = view.name();
    }

    public static HumanoidModel.ArmPose pose(AbstractClientPlayer who, ItemStack stack) {
        return stack == who.getMainHandItem() && HeldHooks.twoHanded(stack) ? HumanoidModel.ArmPose.BOW_AND_ARROW : null;
    }

    // The camera is not a thing of its own yet.
    static net.minecraft.world.phys.Vec3 eye() {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        net.minecraft.world.entity.Entity who = mc.getCameraEntity();
        return who == null ? net.minecraft.world.phys.Vec3.ZERO : net.minecraft.client.Camera.projectViewFromEntity(who, mc.getFrameTime());
    }

    static float yaw() {
        return net.minecraft.client.Minecraft.getInstance().getEntityRenderDispatcher().playerRotY;
    }

    static float pitch() {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        float down = mc.getEntityRenderDispatcher().playerRotX;
        return mc.options.thirdPersonView == 2 ? -down : down;
    }

    // Everything is drawn from the feet of whoever looks, and the puffs come from its eyes.
    static void puffs(boolean lit) {
        net.minecraft.world.phys.Vec3 c = eye();
        net.minecraft.client.renderer.entity.EntityRenderDispatcher from = net.minecraft.client.Minecraft.getInstance().getEntityRenderDispatcher();
        net.minecraft.client.renderer.GlStateManager.pushMatrix();
        net.minecraft.client.renderer.GlStateManager.translated(c.x - from.viewerPosX, c.y - from.viewerPosY, c.z - from.viewerPosZ);
        Corners.draw(true, lit);
        net.minecraft.client.renderer.GlStateManager.popMatrix();
    }

    static double mouseX() {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        return mc.mouseHandler.xpos() * mc.window.getGuiScaledWidth() / mc.window.getScreenWidth();
    }

    static double mouseY() {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        return mc.mouseHandler.ypos() * mc.window.getGuiScaledHeight() / mc.window.getScreenHeight();
    }
    ^///?} else {
    /^public static void arms(HumanoidModel<?> model, LivingEntity who, float swing, float amount, float age, float yaw, float pitch, float scale) {
        arms(model, who);
    }

    public static void wear(HumanoidArmorLayer<?, ?, ?> layer, LivingEntity who, float swing, float amount, float partial, float age, float yaw, float pitch, float scale) {
        EntityModel<?> body = layer.getParentModel();
        if (body instanceof HumanoidModel) Wearing.draw(who, (HumanoidModel<?>) body);
    }

    public static boolean plain(LivingEntity who, float swing, float amount, float partial, float age, float yaw, float pitch, float scale, EquipmentSlot slot) {
        return Wearing.has(who.getItemBySlot(slot));
    }

    public static void right(PlayerRenderer all, AbstractClientPlayer who) {
        Wearing.arm(who, all.getModel().rightArm, true);
    }

    public static void left(PlayerRenderer all, AbstractClientPlayer who) {
        Wearing.arm(who, all.getModel().leftArm, false);
    }

    public static void place(ItemStack stack, BakedModel model, ItemTransforms.TransformType view, boolean left) {
        Meshes.place = view.name();
    }
    ^///?}
}
*///?}
