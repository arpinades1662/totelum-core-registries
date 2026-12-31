//? if >=1.8 {
package totelumarpinades.registries.impl.client;

import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Until 1.12.1 there is one special renderer for all the items: here it asks that of each one, and the one that was there does the rest. */
public final class Drawers extends TileEntityItemStackRenderer {
    private static final Map<Item, TileEntityItemStackRenderer> BY_ITEM = new ConcurrentHashMap<>();

    private final TileEntityItemStackRenderer rest;

    private Drawers(TileEntityItemStackRenderer rest) {
        this.rest = rest;
    }

    public static void add(Item item, TileEntityItemStackRenderer renderer) {
        BY_ITEM.put(item, renderer);
    }

    /** When the models are made: before that, the game may not have put its own yet. */
    static void place() {
        if (!(TileEntityItemStackRenderer.instance instanceof Drawers)) TileEntityItemStackRenderer.instance = new Drawers(TileEntityItemStackRenderer.instance);
    }

    @Override
    /*? if >=1.12 {*/public void renderByItem(ItemStack stack, float partialTick)/*?} else {*//*public void renderByItem(ItemStack stack)*//*?}*/ {
        TileEntityItemStackRenderer own = BY_ITEM.getOrDefault(stack.getItem(), rest);
        if (own != null) own.renderByItem(stack/*? if >=1.12 {*/, partialTick/*?}*/);
    }
}
//?}
