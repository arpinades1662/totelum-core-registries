package totelumarpinades.registries.impl;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import totelumarpinades.registries.api.BlockSpec;
import totelumarpinades.registries.api.CreatureSpec;
import totelumarpinades.registries.api.Entry;
import totelumarpinades.registries.api.Gear;
import totelumarpinades.registries.api.ItemRef;
import totelumarpinades.registries.api.ItemSpec;
import totelumarpinades.registries.api.Platform;
import totelumarpinades.registries.api.TabSpec;
import totelumarpinades.registries.internal.Bridge;

import java.util.List;
import java.util.function.Supplier;

/** 1.12.2 side of the library. Loaded by name from {@link Bridge}. */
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
        Item item = spec.wearSlot() != null ? new ModWear(spec) : spec.nutrition() > 0 ? new ModFood(spec) : new ModItem(spec);
        item.setTranslationKey(spec.modId() + "." + spec.name());
        item.setMaxStackSize(spec.stackSize());
        if (spec.durability() > 0) item.setMaxDamage(spec.durability());
        Tabs.assign(item, spec.modId(), spec.tab());
        return item;
    }

    @Override
    public Object createBlock(BlockSpec spec) {
        return new ModBlock(spec);
    }

    @Override
    public Object createBlockItem(BlockSpec spec, Object block) {
        Item item = new ItemBlock((Block) block);
        Tabs.assign(item, spec.modId(), spec.tab());
        return item;
    }

    @Override
    public Object createCreature(CreatureSpec spec) {
        return CreatureTypes.create(spec);
    }

    @Override
    public Object createSound(String id) {
        return new SoundEvent(new ResourceLocation(id));
    }

    @Override
    public void createTab(TabSpec spec) {
        Tabs.create(spec);
    }

    @Override
    public ItemRef wrapStack(Object nativeStack) {
        return new ItemImpl((net.minecraft.item.ItemStack) nativeStack);
    }

    @Override
    public Gear gear(ItemRef stack) {
        return Fighting.gear((net.minecraft.item.ItemStack) stack.raw());
    }

    @Override
    public List<Gear> allGear() {
        return Fighting.allGear();
    }

    @Override
    public ItemRef newStack(String id, int count) {
        return ItemImpl.create(id, count);
    }

    @Override
    public void sendToServer(byte[] data) {
        Network.CHANNEL.sendToServer(new Network.Message(data));
    }

    @Override
    public void sendToPlayer(Object player, byte[] data) {
        Network.CHANNEL.sendTo(new Network.Message(data), (EntityPlayerMP) player);
    }
}