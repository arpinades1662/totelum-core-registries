//? if <1.21.2 {
package totelumarpinades.registries.impl;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import totelumarpinades.registries.api.ItemSpec;

import java.util.List;
import java.util.stream.Stream;

//? if >=1.20.5 {
/*import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.Collections;
*///?}

/** Something to wear. The game only draws, wears out and enchants as armor what is an ArmorItem; its look is a mesh of its own. */
final class ModWear extends ArmorItem {
    private final ItemSpec spec;

    ModWear(ItemSpec spec) {
        //? if >=1.20.5 {
        /*super(Holder.direct(material(spec)), type(spec), ModItem.properties(spec));
        *///?} else {
        super(new Material(spec), type(spec), ModItem.properties(spec));
        //?}
        this.spec = spec;
    }

    //? if >=1.19.4 {
    private static ArmorItem.Type type(ItemSpec s) {
        switch (s.wearSlot()) {
            case HEAD: return ArmorItem.Type.HELMET;
            case CHEST: return ArmorItem.Type.CHESTPLATE;
            case LEGS: return ArmorItem.Type.LEGGINGS;
            default: return ArmorItem.Type.BOOTS;
        }
    }
    //?} else {
    /*private static EquipmentSlot type(ItemSpec s) {
        return EquipmentSlot.valueOf(s.wearSlot().name());
    }
    *///?}

    //? if <1.16 {
    /*boolean isFireproof() {
        return spec.isFireproof();
    }
    *///?}

    private static Ingredient repair(ItemSpec s) {
        //? if >=1.16 {
        return s.repair() == null ? Ingredient.EMPTY : Ingredient.of(Stream.of((ItemStack) ItemImpl.create(s.repair(), 1).raw()));
        //?} else {
        /*return s.repair() == null ? Ingredient.EMPTY : Ingredient.of(((ItemStack) ItemImpl.create(s.repair(), 1).raw()).getItem());
        *///?}
    }

    //? if >=1.20.5 {
    /*private static ArmorMaterial material(ItemSpec s) {
        SoundEvent sound = (SoundEvent) Ids.find("minecraft:sound_event", s.wearSound());
        // Without layers the game draws nothing: Client.wear does.
        return new ArmorMaterial(Collections.singletonMap(type(s), s.protection()), ModItem.WORN_ENCHANTMENT, sound == null ? SoundEvents.ARMOR_EQUIP_LEATHER : BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), () -> repair(s), Collections.emptyList(), 0, 0);
    }
    *///?} else {
    private static final class Material implements ArmorMaterial {
        private final ItemSpec spec;

        Material(ItemSpec spec) {
            this.spec = spec;
        }

        //? if >=1.19.4 {
        @Override
        public int getDurabilityForType(ArmorItem.Type type) {
            return spec.durability();
        }

        @Override
        public int getDefenseForType(ArmorItem.Type type) {
            return spec.protection();
        }
        //?} else {
        /*@Override
        public int getDurabilityForSlot(EquipmentSlot slot) {
            return spec.durability();
        }

        @Override
        public int getDefenseForSlot(EquipmentSlot slot) {
            return spec.protection();
        }
        *///?}

        @Override
        public int getEnchantmentValue() {
            return ModItem.WORN_ENCHANTMENT;
        }

        @Override
        public SoundEvent getEquipSound() {
            SoundEvent sound = (SoundEvent) Ids.find("minecraft:sound_event", spec.wearSound());
            return sound == null ? SoundEvents.ARMOR_EQUIP_LEATHER : sound;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return repair(spec);
        }

        @Override
        public String getName() {
            return spec.modId() + ":" + spec.name();
        }

        @Override
        public float getToughness() {
            return 0;
        }

        //? if >=1.16
        @Override
        public float getKnockbackResistance() {
            return 0;
        }
    }
    //?}

    @Override
    public boolean isFoil(ItemStack stack) {
        return spec.glint() != null && spec.glint().test(new ItemImpl(stack)) || super.isFoil(stack);
    }

    //? if >=1.20.5 {
    /*@Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> out, TooltipFlag flag) {
        ModItem.lines(spec, stack, out::add);
    }
    *///?} else {
    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> out, TooltipFlag flag) {
        ModItem.lines(spec, stack, out::add);
    }
    //?}
}
//?}
