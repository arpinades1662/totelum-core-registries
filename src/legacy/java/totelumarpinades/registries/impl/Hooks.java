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
    static String dimension(World world) {
        switch (world.provider.getDimension()) {
            case 0: return "minecraft:overworld";
            case -1: return "minecraft:the_nether";
            case 1: return "minecraft:the_end";
            default: return "dimension:" + world.provider.getDimension();
        }
    }

    static BlockRef ref(World world, BlockPos pos, IBlockState state) {
        return new BlockRef(dimension(world), pos.getX(), pos.getY(), pos.getZ(), String.valueOf(state.getBlock().getRegistryName()));
    }

    @SubscribeEvent
    public void onTick(TickEvent.ServerTickEvent e) {
        if (e.phase == TickEvent.Phase.END) Events.SERVER_TICK.fire(Runnable::run);
    }

    @SubscribeEvent
    public void onJoin(PlayerEvent.PlayerLoggedInEvent e) {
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