package totelumarpinades.registries.impl;

import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.network.chat.Component;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import totelumarpinades.registries.api.EntityRef;
import totelumarpinades.registries.api.ItemRef;
import totelumarpinades.registries.api.PlayerRef;
import totelumarpinades.registries.api.WearSlot;

import java.util.UUID;
import java.util.function.Predicate;

public final class PlayerImpl implements PlayerRef {
    /** Hotbar and backpack, without armor or off hand. */
    private static final int MAIN_SLOTS = 36;

    private final Player player;

    public PlayerImpl(Player player) {
        this.player = player;
    }

    @Override
    public String name() {
        return player.getScoreboardName();
    }

    @Override
    public UUID uuid() {
        return player.getUUID();
    }

    @Override
    public void sendMessage(String text) {
        send(Texts.plain(text));
    }

    @Override
    public void sendTranslated(String key, Object... args) {
        send(Texts.translated(key, args));
    }

    @Override
    public void sendHint(String key, Object... args) {
        //? if >=26.1 {
        /*player.sendOverlayMessage(Texts.translated(key, args));
        *///?} else {
        player.displayClientMessage(Texts.translated(key, args), true);
        //?}
    }

    private void send(Component text) {
        //? if >=26.1 {
        /*player.sendSystemMessage(text);
        *///?} else {
        player.displayClientMessage(text, false);
        //?}
    }

    private Inventory inventory() {
        //? if >=1.17 {
        return player.getInventory();
        //?} else {
        /*return player.inventory;
        *///?}
    }

    @Override
    public ItemRef mainHand() {
        return new ItemImpl(player.getMainHandItem());
    }

    @Override
    public ItemRef offHand() {
        return new ItemImpl(player.getOffhandItem());
    }

    @Override
    public ItemRef hotbar(int place) {
        return new ItemImpl(place < 0 || place > 8 ? ItemStack.EMPTY : inventory().getItem(place));
    }

    @Override
    public long playedTicks() {
        return player instanceof ServerPlayer ? Fighting.playedTicks((ServerPlayer) player) : 0;
    }

    @Override
    public ItemRef inUse() {
        return new ItemImpl(player.isUsingItem() ? player.getUseItem() : ItemStack.EMPTY);
    }

    @Override
    public ItemRef worn(WearSlot slot) {
        return new ItemImpl(player.getItemBySlot(EquipmentSlot.valueOf(slot.name())));
    }

    @Override
    public void damageMainHand(int uses) {
        //? if >=1.20.5 {
        /*player.getMainHandItem().hurtAndBreak(uses, player, EquipmentSlot.MAINHAND);
        *///?} else {
        player.getMainHandItem().hurtAndBreak(uses, player, p -> p.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        //?}
    }

    @Override
    public boolean hasInfiniteItems() {
        //? if >=1.20.5 {
        /*return player.hasInfiniteMaterials();
        *///?} elif >=1.17 {
        return player.getAbilities().instabuild;
        //?} else {
        /*return player.abilities.instabuild;
        *///?}
    }

    @Override
    public boolean isSpectator() {
        return player.isSpectator();
    }

    @Override
    public boolean award(String advancement) {
        if (!(player instanceof ServerPlayer)) return false;
        ServerAdvancementManager all = ((ServerLevel) WorldImpl.of(player)).getServer().getAdvancements();
        PlayerAdvancements own = ((ServerPlayer) player).getAdvancements();
        //? if >=1.20.2 {
        /*net.minecraft.advancements.AdvancementHolder a = all.get(Ids.of(advancement));
        *///?} else {
        net.minecraft.advancements.Advancement a = all.getAdvancement(Ids.of(advancement));
        //?}
        AdvancementProgress done = a == null ? null : own.getOrStartProgress(a);
        if (done == null || done.isDone()) return false;
        for (String c : done.getRemainingCriteria()) own.award(a, c);
        return true;
    }

    @Override
    public EntityRef entity() {
        return new EntityImpl(player);
    }

    @Override
    public int countItems(Predicate<String> ids) {
        int total = 0;
        for (int i = 0; i < MAIN_SLOTS; i++) {
            ItemStack s = inventory().getItem(i);
            if (!s.isEmpty() && ids.test(ItemImpl.idOf(s))) total += s.getCount();
        }
        return total;
    }

    @Override
    public boolean takeItems(Predicate<String> ids, int amount) {
        if (countItems(ids) < amount) return false;
        for (int i = 0; i < MAIN_SLOTS && amount > 0; i++) {
            ItemStack s = inventory().getItem(i);
            if (s.isEmpty() || !ids.test(ItemImpl.idOf(s))) continue;
            int taken = Math.min(amount, s.getCount());
            s.shrink(taken);
            amount -= taken;
        }
        return true;
    }

    @Override
    public void give(ItemRef stack) {
        ItemStack all = (ItemStack) stack.raw();
        player.addItem(all);
        while (!all.isEmpty()) {
            ItemStack s = all.split(all.getMaxStackSize());
            //? if >=26.3 {
            /*player.drop(s, false, net.minecraft.util.Prediction.SERVER_ONLY);
            *///?} else {
            player.drop(s, false);
            //?}
        }
    }

    @Override
    public Object raw() {
        return player;
    }
}