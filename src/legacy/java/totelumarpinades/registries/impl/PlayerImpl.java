package totelumarpinades.registries.impl;

//? if >=1.12 {
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.PlayerAdvancements;
//?}
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.SPacketSoundEffect;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.ForgeEventFactory;
import totelumarpinades.registries.api.EntityRef;
import totelumarpinades.registries.api.ItemRef;
import totelumarpinades.registries.api.Line;
import totelumarpinades.registries.api.PlayerRef;
import totelumarpinades.registries.api.WearSlot;

import java.util.UUID;
import java.util.function.Predicate;

public final class PlayerImpl implements PlayerRef {
    /** Hotbar and backpack, without armor or off hand. */
    private static final int MAIN_SLOTS = 36;

    private final EntityPlayer player;

    public PlayerImpl(EntityPlayer player) {
        this.player = player;
    }

    @Override
    public String name() {
        return player.getName();
    }

    @Override
    public UUID uuid() {
        return player.getUniqueID();
    }

    @Override
    public void sendMessage(String text) {
        player.sendMessage(new TextComponentString(text));
    }

    @Override
    public void sendTranslated(String key, Object... args) {
        player.sendMessage(translated(key, args));
    }

    @Override
    public void sendHint(String key, Object... args) {
        player.sendStatusMessage(translated(key, args), true);
    }

    private static TextComponentTranslation translated(String key, Object... args) {
        Object[] a = args.clone();
        for (int i = 0; i < a.length; i++) if (a[i] instanceof Line) a[i] = translated(((Line) a[i]).key, ((Line) a[i]).args);
        return new TextComponentTranslation(key, a);
    }

    private InventoryPlayer inventory() {
        return player.inventory;
    }

    @Override
    public ItemRef mainHand() {
        return new ItemImpl(player.getHeldItemMainhand());
    }

    @Override
    public ItemRef offHand() {
        return new ItemImpl(player.getHeldItemOffhand());
    }

    @Override
    public ItemRef hotbar(int place) {
        return new ItemImpl(place < 0 || place > 8 ? ItemStack.EMPTY : inventory().getStackInSlot(place));
    }

    @Override
    public long playedTicks() {
        return player instanceof EntityPlayerMP ? Fighting.playedTicks((EntityPlayerMP) player) : 0;
    }

    @Override
    public ItemRef inUse() {
        return new ItemImpl(player.isHandActive() ? player.getActiveItemStack() : ItemStack.EMPTY);
    }

    @Override
    public ItemRef worn(WearSlot slot) {
        return new ItemImpl(player.getItemStackFromSlot(EntityEquipmentSlot.valueOf(slot.name())));
    }

    @Override
    public void damageMainHand(int uses) {
        ItemStack s = player.getHeldItemMainhand(), was = s.copy();
        if (!(player instanceof EntityPlayerMP) || s.isEmpty()) return;
        s.damageItem(uses, player);
        if (!s.isEmpty()) return;
        player.setHeldItem(EnumHand.MAIN_HAND, ItemStack.EMPTY);
        ForgeEventFactory.onPlayerDestroyItem(player, was, EnumHand.MAIN_HAND);
        // The game counts on the computer of the player having broken it too, and does not tell.
        ((EntityPlayerMP) player).connection.sendPacket(new SPacketSoundEffect(/*? if >=1.9 {*/SoundEvents.ENTITY_ITEM_BREAK, player.getSoundCategory()/*?} else {*//*SoundEvents.ENTITY_ITEM_BREAK.getSoundName().toString()*//*?}*/, player.posX, player.posY, player.posZ,
                0.8f, 0.8f + 0.4f * player.getRNG().nextFloat()));
        ((WorldServer) player.world).spawnParticle(EnumParticleTypes.ITEM_CRACK, player.posX, player.posY + player.getEyeHeight() - 0.3, player.posZ, 5, 0.1, 0.1, 0.1, 0.05,
                new int[]{Item.getIdFromItem(was.getItem()), was.getMetadata()});
    }

    @Override
    public boolean hasInfiniteItems() {
        return player.capabilities.isCreativeMode;
    }

    @Override
    public boolean isSpectator() {
        return player.isSpectator();
    }

    @Override
    public boolean award(String advancement) {
        //? if <1.12 {
        /*return false;
        *///?} else {
        if (!(player instanceof EntityPlayerMP)) return false;
        PlayerAdvancements own = ((EntityPlayerMP) player).getAdvancements();
        Advancement a = ((EntityPlayerMP) player).server.getAdvancementManager().getAdvancement(new ResourceLocation(advancement));
        AdvancementProgress done = a == null ? null : own.getProgress(a);
        if (done == null || done.isDone()) return false;
        for (String c : done.getRemaningCriteria()) own.grantCriterion(a, c);
        return true;
        //?}
    }

    @Override
    public EntityRef entity() {
        return new EntityImpl(player);
    }

    @Override
    public int countItems(Predicate<String> ids) {
        int total = 0;
        for (int i = 0; i < MAIN_SLOTS; i++) {
            ItemStack s = inventory().getStackInSlot(i);
            if (!s.isEmpty() && ids.test(ItemImpl.idOf(s))) total += s.getCount();
        }
        return total;
    }

    @Override
    public boolean takeItems(Predicate<String> ids, int amount) {
        if (countItems(ids) < amount) return false;
        for (int i = 0; i < MAIN_SLOTS && amount > 0; i++) {
            ItemStack s = inventory().getStackInSlot(i);
            if (s.isEmpty() || !ids.test(ItemImpl.idOf(s))) continue;
            int taken = Math.min(amount, s.getCount());
            s.shrink(taken);
            /*? if <1.11 {*//*if (s.isEmpty()) inventory().setInventorySlotContents(i, ItemStack.EMPTY);*//*?}*/
            amount -= taken;
        }
        return true;
    }

    @Override
    public void give(ItemRef stack) {
        ItemStack all = (ItemStack) stack.raw();
        /*? if >=1.12 {*/player.addItemStackToInventory(all);/*?} else {*//*player.inventory.addItemStackToInventory(all);*//*?}*/
        while (!all.isEmpty()) player.dropItem(all.splitStack(all.getMaxStackSize()), false);
    }

    @Override
    public Object raw() {
        return player;
    }
}