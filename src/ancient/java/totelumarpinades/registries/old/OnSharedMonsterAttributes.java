//? if <1.9.4 {
package totelumarpinades.registries.old;

import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.RangedAttribute;

public final class OnSharedMonsterAttributes {
    private OnSharedMonsterAttributes() {
    }

    // Nobody has it: whoever asks for it gets what it would be without it.
    private static final IAttribute TOUGHNESS = new RangedAttribute(/*? if >=1.8 {*/null, /*?}*/"generic.armorToughness", 0, 0, 20);
    //? if <1.9 {
    // EntityHooks gives this one to everybody and makes it count.
    private static final IAttribute ARMOR = new RangedAttribute(/*? if >=1.8 {*/null, /*?}*/"generic.armor", 0, 0, 30).setShouldWatch(true);
    private static final IAttribute SPEED = new RangedAttribute(/*? if >=1.8 {*/null, /*?}*/"generic.attackSpeed", 4, 0, 1024);

    public static IAttribute ARMOR() {
        return ARMOR;
    }

    public static IAttribute ATTACK_SPEED() {
        return SPEED;
    }
    //?}

    public static IAttribute ARMOR_TOUGHNESS() {
        return TOUGHNESS;
    }
}
//?}
