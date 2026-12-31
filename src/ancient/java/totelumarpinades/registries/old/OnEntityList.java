//? if <1.11 {
package totelumarpinades.registries.old;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;

// The names of 1.11 for the creatures. Before, they were others, and some of those that are apart now were variants of another one.
public final class OnEntityList {
    private static final Map<String, String> OLD = new HashMap<>(), NEW = new HashMap<>();
    // What makes a variant of its creature, as it is saved: the name of the number and the number.
    private static final Map<String, String[]> VARIANTS = new HashMap<>();

    static {
        String[] w = ("area_effect_cloud AreaEffectCloud armor_stand ArmorStand arrow Arrow bat Bat blaze Blaze boat Boat cave_spider CaveSpider chicken Chicken cow Cow creeper Creeper "
                + "dragon_fireball DragonFireball egg ThrownEgg ender_crystal EnderCrystal ender_dragon EnderDragon ender_pearl ThrownEnderpearl enderman Enderman endermite Endermite "
                + "eye_of_ender_signal EyeOfEnderSignal falling_block FallingSand fireball Fireball fireworks_rocket FireworksRocketEntity ghast Ghast giant Giant guardian Guardian horse EntityHorse "
                + "item Item item_frame ItemFrame leash_knot LeashKnot magma_cube LavaSlime mooshroom MushroomCow ocelot Ozelot painting Painting pig Pig polar_bear PolarBear potion ThrownPotion "
                + "rabbit Rabbit sheep Sheep shulker Shulker shulker_bullet ShulkerBullet silverfish Silverfish skeleton Skeleton slime Slime small_fireball SmallFireball snowball Snowball "
                + "snowman SnowMan spectral_arrow SpectralArrow spider Spider squid Squid tnt PrimedTnt villager Villager villager_golem VillagerGolem witch Witch wither WitherBoss "
                + "wither_skull WitherSkull wolf Wolf xp_bottle ThrownExpBottle xp_orb XPOrb zombie Zombie zombie_pigman PigZombie minecart MinecartRideable chest_minecart MinecartChest "
                + "furnace_minecart MinecartFurnace tnt_minecart MinecartTNT hopper_minecart MinecartHopper spawner_minecart MinecartSpawner commandblock_minecart MinecartCommandBlock").split(" ");
        for (int i = 0; i < w.length; i += 2) {
            OLD.put(w[i], w[i + 1]);
            NEW.put(w[i + 1], w[i]);
        }
        //? if >=1.10 {
        variant("zombie_villager", "Zombie", "ZombieType", 1);
        variant("husk", "Zombie", "ZombieType", 6);
        variant("stray", "Skeleton", "SkeletonType", 2);
        //?} else {
        variant("zombie_villager", "Zombie", "IsVillager", 1);
        //?}
        variant("wither_skeleton", "Skeleton", "SkeletonType", 1);
        variant("elder_guardian", "Guardian", "Elder", 1);
        variant("donkey", "EntityHorse", "Type", 1);
        variant("mule", "EntityHorse", "Type", 2);
        variant("zombie_horse", "EntityHorse", "Type", 3);
        variant("skeleton_horse", "EntityHorse", "Type", 4);
    }

    private OnEntityList() {
    }

    private static void variant(String name, String of, String key, int value) {
        OLD.put(name, of);
        VARIANTS.put(name, new String[]{key, String.valueOf(value)});
    }

    /** "Zombie" or "mod.name", as this version saves them. */
    private static String old(String id) {
        int cut = id.indexOf(':');
        String name = id.substring(cut + 1);
        return cut > 0 && !id.startsWith("minecraft:") ? id.substring(0, cut) + "." + name : OLD.getOrDefault(name, name);
    }

    private static ResourceLocation modern(String old) {
        if (old == null) return null;
        String known = NEW.get(old);
        int cut = old.indexOf('.');
        return known != null ? new ResourceLocation(known) : cut > 0 ? new ResourceLocation(old.substring(0, cut), old.substring(cut + 1)) : new ResourceLocation(old);
    }

    public static ResourceLocation getKey(Class<? extends Entity> type) {
        return modern(/*? if >=1.9 {*/EntityList.getEntityStringFromClass(type)/*?} else {*//*(String) EntityList.classToStringMapping.get(type)*//*?}*/);
    }

    public static ResourceLocation getKey(Entity e) {
        String name = EntityList.getEntityString(e), as = null;
        if ("Zombie".equals(name)) {
            EntityZombie z = (EntityZombie) e;
            if (z.isVillager()) as = "zombie_villager";
            /*? if >=1.10 {*/else if (z.getZombieType() == net.minecraft.entity.monster.ZombieType.HUSK) as = "husk";/*?}*/
        } else if ("Skeleton".equals(name)) {
            int type = ((EntitySkeleton) e).getSkeletonType()/*? if >=1.10 {*/.getId()/*?}*/;
            as = type == 1 ? "wither_skeleton" : type == 2 ? "stray" : null;
        } else if ("EntityHorse".equals(name)) {
            int type = ((EntityHorse) e)./*? if >=1.9 {*/getType().getOrdinal()/*?} else {*//*getHorseType()*//*?}*/;
            as = type == 1 ? "donkey" : type == 2 ? "mule" : type == 3 ? "zombie_horse" : type == 4 ? "skeleton_horse" : null;
        }
        /*? if >=1.8 {*/else if ("Guardian".equals(name) && ((net.minecraft.entity.monster.EntityGuardian) e).isElder()) as = "elder_guardian";/*?}*/
        return as == null ? modern(name) : new ResourceLocation(as);
    }

    @SuppressWarnings("unchecked")
    public static Class<? extends Entity> getClass(ResourceLocation id) {
        return (Class<? extends Entity>) EntityList./*? if >=1.9 {*/NAME_TO_CLASS/*?} else {*//*stringToClassMapping*//*?}*/.get(old(id.toString()));
    }

    /** As this version saves it: its old name and, if it is a variant of another one, which. */
    public static NBTTagCompound saved(ResourceLocation id) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("id", old(id.toString()));
        String[] as = id.getNamespace().equals("minecraft") ? VARIANTS.get(id.getPath()) : null;
        if (as != null) tag.setInteger(as[0], Integer.parseInt(as[1]));
        return tag;
    }

    public static boolean isRegistered(ResourceLocation id) {
        return getClass(id) != null;
    }

    public static Entity createEntityByIDFromName(ResourceLocation id, World world) {
        String[] as = id.getNamespace().equals("minecraft") ? VARIANTS.get(id.getPath()) : null;
        if (as == null) return EntityList.createEntityByName(old(id.toString()), world);
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("id", id.toString());
        return createEntityFromNBT(tag, world);
    }

    public static Entity createEntityFromNBT(NBTTagCompound tag, World world) {
        String id = tag.getString("id");
        if (OLD.containsKey(id) || id.indexOf(':') > 0) {
            tag = (NBTTagCompound) tag.copy();
            tag.setString("id", old(id));
            String[] as = VARIANTS.get(id.replace("minecraft:", ""));
            if (as != null) tag.setInteger(as[0], Integer.parseInt(as[1]));
        }
        return EntityList.createEntityFromNBT(tag, world);
    }

    /** The first steps of a creature choose the variant by chance: this one had already been chosen. */
    public static void settle(Entity e, ResourceLocation asked) {
        String name = asked.getPath();
        String[] as = VARIANTS.get(name);
        if (as == null && !name.equals("horse") || getKey(e).equals(asked)) return;
        NBTTagCompound tag = new NBTTagCompound();
        e.writeToNBT(tag);
        if (as == null) tag.setInteger("Type", 0);
        else tag.setInteger(as[0], Integer.parseInt(as[1]));
        e.readFromNBT(tag);
    }
}
//?}