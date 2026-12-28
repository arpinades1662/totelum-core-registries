package totelumarpinades.registries.internal;

import totelumarpinades.registries.api.BlockSpec;
import totelumarpinades.registries.api.CreatureSpec;
import totelumarpinades.registries.api.Entry;
import totelumarpinades.registries.api.Gear;
import totelumarpinades.registries.api.GearSlot;
import totelumarpinades.registries.api.ItemRef;
import totelumarpinades.registries.api.ItemSpec;
import totelumarpinades.registries.api.Platform;
import totelumarpinades.registries.api.TabSpec;

import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/** What each Minecraft version and loader has to provide. */
public interface Bridge {
    static Bridge get() {
        return Holder.INSTANCE;
    }

    Platform platform();

    <T> void register(Entry<T> entry, Supplier<? extends T> factory);

    Object createItem(ItemSpec spec);

    Object createBlock(BlockSpec spec);

    Object createBlockItem(BlockSpec spec, Object block);

    Object createSound(String id);

    Object createCreature(CreatureSpec spec);

    void createTab(TabSpec spec);

    ItemRef newStack(String id, int count);

    ItemRef wrapStack(Object nativeStack);

    default Gear gear(ItemRef stack) {
        return new Gear(stack.id(), Gear.Kind.OTHER, GearSlot.MAINHAND, 0, 0, 0, 4, "", 0, false);
    }

    default List<Gear> allGear() {
        return Collections.emptyList();
    }

    void sendToServer(byte[] data);

    void sendToPlayer(Object player, byte[] data);

    /** Loaded on first use, so it does not matter which mod starts first. */
    final class Holder {
        private static final Bridge INSTANCE = load();

        private Holder() {
        }

        private static Bridge load() {
            try {
                return (Bridge) Class.forName("totelumarpinades.registries.impl.BridgeImpl").getDeclaredConstructor().newInstance();
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Totelum Core Registries is not installed correctly", e);
            }
        }
    }
}