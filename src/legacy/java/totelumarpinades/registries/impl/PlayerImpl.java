package totelumarpinades.registries.impl;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import totelumarpinades.registries.api.EntityRef;
import totelumarpinades.registries.api.ItemRef;
import totelumarpinades.registries.api.PlayerRef;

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
        player.sendMessage(new TextComponentTranslation(key, args));
    }

    private InventoryPlayer inventory() {
        return player.inventory;
    }

    @Override
    public ItemRef mainHand() {
        return new ItemImpl(player.getHeldItemMainhand());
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
            amount -= taken;
        }
        return true;
    }

    @Override
    public void give(ItemRef stack) {
        ItemStack s = (ItemStack) stack.raw();
        if (!player.addItemStackToInventory(s) && !s.isEmpty()) player.dropItem(s, false);
    }

    @Override
    public Object raw() {
        return player;
    }
}