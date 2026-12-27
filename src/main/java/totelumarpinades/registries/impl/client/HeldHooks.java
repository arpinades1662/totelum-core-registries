package totelumarpinades.registries.impl.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import totelumarpinades.registries.api.client.Client;
import totelumarpinades.registries.api.client.HeldControl;
import totelumarpinades.registries.impl.ItemImpl;
import totelumarpinades.registries.impl.ModBlock;

/** What the mixins ask about the items that handle the mouse by themselves. */
public final class HeldHooks {
    private HeldHooks() {
    }

    private static HeldControl current() {
        Player p = Minecraft.getInstance().player;
        return p == null ? null : Client.controlOf(new ItemImpl(p.getMainHandItem()));
    }

    public static boolean takesClicks() {
        return current() != null;
    }

    /** Tables and the like open even with one of these items in the hand. */
    public static boolean takesUse() {
        return takesClicks() && !looksAtUsable();
    }

    private static boolean looksAtUsable() {
        Minecraft mc = Minecraft.getInstance();
        HitResult h = mc.hitResult;
        if (mc.level == null || h == null || h.getType() != HitResult.Type.BLOCK) return false;
        Block b = mc.level.getBlockState(((BlockHitResult) h).getBlockPos()).getBlock();
        return b instanceof ModBlock && ((ModBlock) b).isUsable();
    }

    /** Leaves the block that was being broken with the previous item. */
    public static void stopBreaking() {
        if (Minecraft.getInstance().gameMode != null) Minecraft.getInstance().gameMode.stopDestroyBlock();
    }

    public static boolean hidesCrosshair() {
        HeldControl c = current();
        return c != null && c.hidesCrosshair();
    }

    public static float zoom(float normal) {
        HeldControl c = current();
        return c == null ? normal : c.zoom();
    }

    public static float sensitivity() {
        HeldControl c = current();
        return c == null ? 1 : c.sensitivity();
    }

    /** If the item keeps the wheel for itself. */
    public static boolean scroll(double amount) {
        HeldControl c = current();
        return c != null && Client.isPlaying() && c.scroll(amount);
    }

    public static HeldControl.Movement movement() {
        HeldControl c = current();
        return c == null ? HeldControl.Movement.FREE : c.movement();
    }

    /** If the game may see this movement key as pressed. */
    public static boolean allows(KeyMapping key) {
        HeldControl.Movement m = movement();
        if (m == HeldControl.Movement.FREE) return true;
        Options o = Minecraft.getInstance().options;
        if (key == o.keySprint) return false;
        return m != HeldControl.Movement.STILL || key == o.keyJump || key == o.keyShift;
    }

    public static boolean isLocal(Object who) {
        return who == Minecraft.getInstance().player;
    }

    public static float bobbing() {
        HeldControl c = current();
        return c == null ? 1 : Math.max(0, Math.min(1, c.bobbing()));
    }

    /** At the end of the tick: what is changed here is smoothed by the game until the next one. */
    static void steady() {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null) return;
        float b = bobbing();
        if (b >= 1) return;
        //? if <1.21.9 {
        p.bob *= b;
        //?}
        //? if >=1.17 {
        p.xBob += (p.getXRot() - p.xBob) * (1 - b);
        p.yBob += (p.getYRot() - p.yBob) * (1 - b);
        //?} else {
        /*p.xBob += (p.xRot - p.xBob) * (1 - b);
        p.yBob += (p.yRot - p.yBob) * (1 - b);
        *///?}
    }

    public static boolean twoHanded(ItemStack stack) {
        return Client.controlOf(new ItemImpl(stack)) != null;
    }

    /** How the item in the main hand places the arms, or null. */
    public static float[] arms(LivingEntity who) {
        if (who.getMainArm() != HumanoidArm.RIGHT) return null;
        ItemImpl stack = new ItemImpl(who.getMainHandItem());
        HeldControl c = Client.controlOf(stack);
        return c == null ? null : c.arms(stack);
    }

    public static void place(HumanoidModel<?> model, float[] a) {
        if (a == null || a[6] <= 0) return;
        place(model.rightArm, a, 0);
        place(model.leftArm, a, 3);
    }

    private static void place(ModelPart arm, float[] a, int i) {
        arm.xRot += (a[i] - arm.xRot) * a[6];
        arm.yRot += (a[i + 1] - arm.yRot) * a[6];
        arm.zRot += (a[i + 2] - arm.zRot) * a[6];
    }

    /** The stack to show in the hand, or null to let the game animate the change. */
    public static ItemStack sameItem(ItemStack shown) {
        Player p = Minecraft.getInstance().player;
        if (p == null || shown.isEmpty()) return null;
        ItemStack now = p.getMainHandItem();
        return now != shown && now.getItem() == shown.getItem() && twoHanded(now) ? now : null;
    }
}