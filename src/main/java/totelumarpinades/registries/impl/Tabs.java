package totelumarpinades.registries.impl;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import totelumarpinades.registries.api.Entry;
import totelumarpinades.registries.api.TabSpec;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

//? if fabric && <1.19.3 {
/*import net.fabricmc.fabric.api.client.itemgroup.FabricItemGroupBuilder;
*///?}
//? if fabric && >=1.19.3 && <1.20 {
/*import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
*///?}
//? if forge && >=1.19.3 && <1.20 {
/*import net.minecraftforge.event.CreativeModeTabEvent;
*///?}
//? if >=1.20 {
import totelumarpinades.registries.api.RegistryIds;
import totelumarpinades.registries.api.Totelum;
//?}

/** Creative tabs: an array up to 1.19.2, an event in 1.19.4 and a registry from 1.20. */
final class Tabs {
    private static final Map<String, TabSpec> SPECS = new ConcurrentHashMap<>();
    //? if <1.19.3 {
    /*private static final Map<String, CreativeModeTab> TABS = new ConcurrentHashMap<>();
    *///?}

    private Tabs() {
    }

    static void create(TabSpec spec) {
        if (SPECS.putIfAbsent(spec.id(), spec) != null) throw new IllegalStateException("Tab " + spec.id() + " already exists");
        //? if >=1.20 {
        Totelum.mod(spec.modId()).register(RegistryIds.CREATIVE_MODE_TAB, spec.name(), () -> {
            //? if fabric {
            CreativeModeTab.Builder b = CreativeModeTab.builder(null, -1);
            //?} else {
            /*CreativeModeTab.Builder b = CreativeModeTab.builder();
            *///?}
            return fill(b, spec).build();
        });
        //?} elif >=1.19.3 {
        /*//? if fabric {
        fill(FabricItemGroup.builder(Ids.of(spec.id())), spec).build();
        //?}
        *///?} else {
        /*//? if fabric {
        TABS.put(spec.id(), FabricItemGroupBuilder.create(Ids.of(spec.id())).icon(() -> icon(spec)).build());
        //?} else {
        /^// Forge grows a shared array here and mods load in parallel.
        synchronized (Tabs.class) {
            TABS.put(spec.id(), new CreativeModeTab(spec.modId() + "." + spec.name()) {
                @Override
                public ItemStack makeIcon() {
                    return icon(spec);
                }
            });
        }
        ^///?}
        *///?}
    }

    /** Up to 1.19.2 each item says which tab it belongs to. */
    static void assign(Item.Properties p, String modId, String tab) {
        //? if <1.19.3 {
        /*if (tab == null) return;
        CreativeModeTab found = TABS.get(modId + ":" + tab);
        if (found == null) throw new IllegalStateException("Register the tab " + modId + ":" + tab + " before its items");
        p.tab(found);
        *///?}
    }

    private static ItemStack icon(TabSpec spec) {
        Object item = spec.iconItem();
        return new ItemStack(item == null ? Items.STONE : (ItemLike) item);
    }

    //? if >=1.19.3 {
    private static CreativeModeTab.Builder fill(CreativeModeTab.Builder b, TabSpec spec) {
        return b.title(Texts.translated(spec.titleKey())).icon(() -> icon(spec)).displayItems((params, out/*? if <1.19.4 {*//*, operator*//*?}*/) -> {
            for (Entry<Object> e : spec.items()) out.accept((ItemLike) e.get());
        });
    }
    //?}

    //? if forge && >=1.19.3 && <1.20 {
    /*static void onTabs(CreativeModeTabEvent.Register event) {
        SPECS.values().forEach(s -> event.registerCreativeModeTab(Ids.of(s.id()), b -> fill(b, s)));
    }
    *///?}
}