//? if <1.12 {
package totelumarpinades.registries.impl;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;
import totelumarpinades.registries.api.Totelum;

/** Goes after all the others. Until 1.12 Forge asks for the registrations before the mods start, or never: here every mod has already said what it wants. */
@Mod(modid = LastEntry.ID, name = "Totelum Core Registries (end)", version = "1", dependencies = "required-after:" + Totelum.ID + ";after:*",
        acceptedMinecraftVersions = "[1.12.2]", acceptableRemoteVersions = "*")
public final class LastEntry {
    static final String ID = "totelumregistriesend";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        Registrar.all();
        if (e.getSide() == Side.CLIENT) ForgeEntry.Client.models();
    }

    @Mod.EventHandler
    public void postInit(net.minecraftforge.fml.common.event.FMLPostInitializationEvent e) {
        Recipes.load();
    }

    //? if <1.8.9 {
    @Mod.EventHandler
    public void init(net.minecraftforge.fml.common.event.FMLInitializationEvent e) {
        if (e.getSide() == Side.CLIENT) totelumarpinades.registries.old.OnRenderingRegistry.make();
    }
    //?}
}
//?}
