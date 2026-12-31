package totelumarpinades.registries.impl;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import totelumarpinades.registries.api.TabSpec;

import java.util.HashMap;
import java.util.Map;

final class Tabs {
    private static final Map<String, CreativeTabs> TABS = new HashMap<>();

    private Tabs() {
    }

    static void create(TabSpec spec) {
        if (TABS.containsKey(spec.id())) throw new IllegalStateException("Tab " + spec.id() + " already exists");
        TABS.put(spec.id(), new CreativeTabs(spec.modId() + "." + spec.name()) {
            @Override
            //? if >=1.11 {
            public ItemStack createIcon() {
                Object item = spec.iconItem();
                return item instanceof Block ? new ItemStack((Block) item) : new ItemStack(item == null ? Items.APPLE : (Item) item);
            }
            //?} else {
            /*public Item createIcon() {
                Object item = spec.iconItem();
                return item instanceof Block ? Item.getItemFromBlock((Block) item) : item == null ? Items.APPLE : (Item) item;
            }
            *///?}
        });
    }

    static void assign(Item item, String modId, String tab) {
        if (tab == null) return;
        CreativeTabs found = TABS.get(modId + ":" + tab);
        if (found == null) throw new IllegalStateException("Register the tab " + modId + ":" + tab + " before its items");
        item.setCreativeTab(found);
    }
}