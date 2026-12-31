//? if <1.8 {
package net.minecraft.util;

/** Those of 1.8. Until then they were only names, and these are those names. */
public enum EnumParticleTypes {
    EXPLOSION_NORMAL("explode", 0),
    EXPLOSION_LARGE("largeexplode", 0),
    EXPLOSION_HUGE("hugeexplosion", 0),
    FIREWORKS_SPARK("fireworksSpark", 0),
    WATER_BUBBLE("bubble", 0),
    WATER_SPLASH("splash", 0),
    WATER_WAKE("wake", 0),
    SUSPENDED("suspended", 0),
    SUSPENDED_DEPTH("depthsuspend", 0),
    CRIT("crit", 0),
    CRIT_MAGIC("magicCrit", 0),
    SMOKE_NORMAL("smoke", 0),
    SMOKE_LARGE("largesmoke", 0),
    SPELL("spell", 0),
    SPELL_INSTANT("instantSpell", 0),
    SPELL_MOB("mobSpell", 0),
    SPELL_MOB_AMBIENT("mobSpellAmbient", 0),
    SPELL_WITCH("witchMagic", 0),
    DRIP_WATER("dripWater", 0),
    DRIP_LAVA("dripLava", 0),
    VILLAGER_ANGRY("angryVillager", 0),
    VILLAGER_HAPPY("happyVillager", 0),
    TOWN_AURA("townaura", 0),
    NOTE("note", 0),
    PORTAL("portal", 0),
    ENCHANTMENT_TABLE("enchantmenttable", 0),
    FLAME("flame", 0),
    LAVA("lava", 0),
    FOOTSTEP("footstep", 0),
    CLOUD("cloud", 0),
    REDSTONE("reddust", 0),
    SNOWBALL("snowballpoof", 0),
    SNOW_SHOVEL("snowshovel", 0),
    SLIME("slime", 0),
    HEART("heart", 0),
    BARRIER("barrier", 0),
    ITEM_CRACK("iconcrack_", 2),
    BLOCK_CRACK("blockcrack_", 1),
    BLOCK_DUST("blockdust_", 1),
    WATER_DROP("droplet", 0),
    ITEM_TAKE("take", 0),
    MOB_APPEARANCE("mobappearance", 0);

    private final String name;
    private final int arguments;

    EnumParticleTypes(String name, int arguments) {
        this.name = name;
        this.arguments = arguments;
    }

    /** With "_" at the end if a number has to follow. */
    public String getParticleName() {
        return name;
    }

    public int getParticleID() {
        return ordinal();
    }

    public int getArgumentCount() {
        return arguments;
    }

    public boolean hasArguments() {
        return arguments > 0;
    }

    public static EnumParticleTypes getByName(String name) {
        for (EnumParticleTypes t : values()) if (t.name.equals(name) || t.name.equals(name + "_")) return t;
        return null;
    }
}
//?}
