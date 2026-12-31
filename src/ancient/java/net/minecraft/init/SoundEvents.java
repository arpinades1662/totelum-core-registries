//? if <1.9 {
package net.minecraft.init;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;

public final class SoundEvents {
    public static final SoundEvent ITEM_ARMOR_EQUIP_LEATHER = get("item.armor.equip_leather");
    public static final SoundEvent ENTITY_ITEM_BREAK = get("entity.item.break");

    private SoundEvents() {
    }

    private static SoundEvent get(String name) {
        return SoundEvent.REGISTRY.getObject(new ResourceLocation(name));
    }
}
//?}
