package totelumarpinades.registries.impl;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import totelumarpinades.registries.api.BlockSpec;
import totelumarpinades.registries.api.CreatureSpec;
import totelumarpinades.registries.api.Entry;
import totelumarpinades.registries.api.ItemRef;
import totelumarpinades.registries.api.ItemSpec;
import totelumarpinades.registries.api.Platform;
import totelumarpinades.registries.api.TabSpec;
import totelumarpinades.registries.internal.Bridge;

import java.util.function.Supplier;

/** Loaded by name from {@link Bridge}. */
public final class BridgeImpl implements Bridge {
    private final Platform platform = new PlatformImpl();

    @Override
    public Platform platform() {
        return platform;
    }

    @Override
    public <T> void register(Entry<T> entry, Supplier<? extends T> factory) {
        Registrar.add(entry, factory);
    }

    @Override
    public Object createItem(ItemSpec spec) {
        //? if <1.21.2 {
        if (spec.wearSlot() != null) return new ModWear(spec);
        //?}
        return new ModItem(spec);
    }

    @Override
    public Object createBlock(BlockSpec spec) {
        return new ModBlock(spec);
    }

    @Override
    public Object createBlockItem(BlockSpec spec, Object block) {
        Item.Properties p = ModItem.base(spec.modId(), spec.name(), spec.tab());
        //? if >=1.21.2 {
        /*p.useBlockDescriptionPrefix();
        *///?}
        return new BlockItem((Block) block, p);
    }

    @Override
    public Object createSound(String id) {
        //? if >=1.19.3 {
        return SoundEvent.createVariableRangeEvent(Ids.of(id));
        //?} else {
        /*return new SoundEvent(Ids.of(id));
        *///?}
    }

    @Override
    public Object createCreature(CreatureSpec spec) {
        return ModCreature.create(spec);
    }

    @Override
    public void createTab(TabSpec spec) {
        Tabs.create(spec);
    }

    @Override
    public ItemRef wrapStack(Object nativeStack) {
        return new ItemImpl((net.minecraft.world.item.ItemStack) nativeStack);
    }

    @Override
    public ItemRef newStack(String id, int count) {
        return ItemImpl.create(id, count);
    }

    @Override
    public totelumarpinades.registries.api.Gear gear(ItemRef stack) {
        return Fighting.gear((net.minecraft.world.item.ItemStack) stack.raw());
    }

    @Override
    public java.util.List<totelumarpinades.registries.api.Gear> allGear() {
        return Fighting.allGear();
    }

    @Override
    public void sendToServer(byte[] data) {
        Network.toServer(data);
    }

    @Override
    public void sendToPlayer(Object player, byte[] data) {
        Network.toPlayer((ServerPlayer) player, data);
    }
}