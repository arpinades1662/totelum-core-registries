package totelumarpinades.registries.impl;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import totelumarpinades.registries.api.BlockRef;
import totelumarpinades.registries.api.Events;

public final class Hooks {
    /** Someone has come in since the server started. As in the later versions, the worlds count from then on. */
    static boolean joined;

    static String dimension(World world) {
        switch (world.provider.getDimension()) {
            case 0: return "minecraft:overworld";
            case -1: return "minecraft:the_nether";
            case 1: return "minecraft:the_end";
            default: return "dimension:" + world.provider.getDimension();
        }
    }

    static BlockRef ref(World world, BlockPos pos, IBlockState state) {
        return new BlockRef(dimension(world), pos.getX(), pos.getY(), pos.getZ(), OldBlocks.name(world, pos, state));
    }

    @SubscribeEvent
    public void onTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) {
            /*? if <1.8 {*//*Network.now(net.minecraftforge.fml.relauncher.Side.SERVER);*//*?}*/
            return;
        }
        EntityHooks.appeared();
        Events.SERVER_TICK.fire(Runnable::run);
        net.minecraft.server.MinecraftServer server = net.minecraftforge.fml.common.FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server == null || !joined) return;
        for (net.minecraft.world.WorldServer w : server.worlds) Events.WORLD_TICK.fire(x -> x.accept(new WorldImpl(w)));
    }

    //? if <1.11 {
    /*// Until 1.11 a stack with nothing left stayed in its place, as a zero, unless somebody took it away.
    @SubscribeEvent
    public void onPlayer(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        net.minecraft.entity.player.InventoryPlayer all = e.player.inventory;
        for (int i = 0; i < all.getSizeInventory(); i++) {
            net.minecraft.item.ItemStack s = all.getStackInSlot(i);
            if (s != null && s.isEmpty()) all.setInventorySlotContents(i, net.minecraft.item.ItemStack.EMPTY);
        }
    }
    *///?}

    @SubscribeEvent
    public void onJoin(PlayerEvent.PlayerLoggedInEvent e) {
        joined = true;
        Events.PLAYER_JOIN.fire(l -> l.accept(new PlayerImpl(e.player)));
    }

    @SubscribeEvent
    public void onLeave(PlayerEvent.PlayerLoggedOutEvent e) {
        Events.PLAYER_LEAVE.fire(l -> l.accept(new PlayerImpl(e.player)));
    }

    @SubscribeEvent
    public void onPlace(BlockEvent.PlaceEvent e) {
        if (e.getWorld().isRemote || e.getPlayer() == null) return;
        Events.BLOCK_PLACE.fire(l -> l.accept(new PlayerImpl(e.getPlayer()), ref(e.getWorld(), e.getPos(), e.getPlacedBlock())));
    }

    @SubscribeEvent
    public void onBreak(BlockEvent.BreakEvent e) {
        if (e.getWorld().isRemote) return;
        BlockRef block = ref(e.getWorld(), e.getPos(), e.getState());
        if (!Events.BLOCK_BREAK.allows(l -> l.allow(new PlayerImpl(e.getPlayer()), block))) e.setCanceled(true);
    }
}