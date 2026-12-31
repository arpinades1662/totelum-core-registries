//? if <1.12 {
package totelumarpinades.registries.impl;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.GameRegistry;
//? if >=1.9 {
import net.minecraftforge.registries.IForgeRegistryEntry;
//?} else {
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.SoundEvent;
//?}
//? if =1.8 {
import net.minecraftforge.fml.common.registry.GameData;
//?}

/** Puts each thing in the registry of the game that it belongs to. */
final class Shelf {
    private Shelf() {
    }

    //? if >=1.9 {
    @SuppressWarnings({"unchecked", "rawtypes"})
    static void put(Object object, String id) {
        IForgeRegistryEntry entry = (IForgeRegistryEntry) object;
        if (entry.getRegistryName() == null) entry.setRegistryName(new ResourceLocation(id));
        GameRegistry.register(entry);
    }
    //?} else {
    /** The effects, the enchantments and the biomes already go into theirs when they are made. */
    static void put(Object object, String id) {
        // Forge puts the mod in front of it.
        String name = id.substring(id.indexOf(':') + 1);
        if (object instanceof Block) {
            GameRegistry.registerBlock((Block) object, null, name);
        } else if (object instanceof Item) {
            GameRegistry.registerItem((Item) object, name);
            /*? if =1.8 {*/if (object instanceof ItemBlock) GameData.getBlockItemMap().put(((ItemBlock) object).getBlock(), (Item) object);/*?}*/
        } else if (object instanceof SoundEvent) {
            SoundEvent.REGISTRY.add(id, (SoundEvent) object);
        }
    }
    //?}
}
//?}
