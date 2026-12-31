package totelumarpinades.registries.old;

//? if >=1.8 {
import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
//?}
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
//? if >=1.8 {
import totelumarpinades.registries.impl.client.Drawers;
//?}

/** What the class of its name does not have in this version, or does in another way. The build sends the calls here. */
public final class OnItem {
    private OnItem() {
    }

    //? if >=1.8 {
    @SideOnly(Side.CLIENT)
    public static void setTileEntityItemStackRenderer(Item item, TileEntityItemStackRenderer renderer) {
        Drawers.add(item, renderer);
    }
    //?}

    //? if <1.9 {
    public static ResourceLocation getRegistryName(Item item) {
        Object name = Item.REGISTRY.getNameForObject(item);
        return name == null ? null : new ResourceLocation(name.toString());
    }
    //?}
}
