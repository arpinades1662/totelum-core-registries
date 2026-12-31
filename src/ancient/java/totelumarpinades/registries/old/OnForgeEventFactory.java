package totelumarpinades.registries.old;

import net.minecraft.entity.EntityLiving;
//? if <1.9 {
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerDestroyItemEvent;
//?}
import net.minecraft.tileentity.MobSpawnerBaseLogic;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.fml.common.eventhandler.Event;

public final class OnForgeEventFactory {
    private OnForgeEventFactory() {
    }

    public static boolean doSpecialSpawn(EntityLiving who, World world, float x, float y, float z, MobSpawnerBaseLogic spawner) {
        return ForgeEventFactory.doSpecialSpawn(who, world, x, y, z);
    }

    public static Event.Result canEntitySpawn(EntityLiving who, World world, float x, float y, float z, MobSpawnerBaseLogic spawner) {
        return ForgeEventFactory.canEntitySpawn(who, world, x, y, z/*? if >=1.12 {*/, spawner != null/*?}*/);
    }

    //? if <1.9 {
    public static void onPlayerDestroyItem(EntityPlayer who, ItemStack was, EnumHand hand) {
        MinecraftForge.EVENT_BUS.post(new PlayerDestroyItemEvent(who, was));
    }
    //?}
}
