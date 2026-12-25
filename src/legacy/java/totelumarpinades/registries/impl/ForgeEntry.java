package totelumarpinades.registries.impl;

import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLConstructionEvent;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import totelumarpinades.registries.api.CommandSpec;
import totelumarpinades.registries.api.Events;
import totelumarpinades.registries.api.RegistryIds;
import totelumarpinades.registries.api.Totelum;

/** Entry point for 1.12.2. The version comes from mcmod.info. */
@Mod(modid = Totelum.ID, acceptedMinecraftVersions = "[1.12.2]")
public final class ForgeEntry {
    @Mod.EventHandler
    public void construct(FMLConstructionEvent e) {
        Network.init();
        MinecraftForge.EVENT_BUS.register(new Registrar());
        MinecraftForge.EVENT_BUS.register(new Hooks());
        MinecraftForge.EVENT_BUS.register(new EntityHooks());
    }

    @Mod.EventHandler
    public void starting(FMLServerStartingEvent e) {
        CommandSpec.all().forEach(c -> e.registerServerCommand(new ServerCommand(c)));
    }

    @Mod.EventHandler
    public void started(FMLServerStartedEvent e) {
        for (String name : Registrar.forgotten()) {
            Totelum.mod(Totelum.ID).log().error("Never registered: {}. Is the registry id right, and was it done during mod loading?", name);
        }
        Events.SERVER_STARTED.fire(Runnable::run);
    }

    @Mod.EventHandler
    public void stopping(FMLServerStoppingEvent e) {
        Events.SERVER_STOPPING.fire(Runnable::run);
    }

    /** In 1.12.2 each item has to ask for its model; from 1.13 the game does it. */
    @Mod.EventBusSubscriber(modid = Totelum.ID, value = Side.CLIENT)
    public static final class Client {
        @SubscribeEvent
        public static void models(ModelRegistryEvent e) {
            Registrar.registered(RegistryIds.ITEM).forEach(o -> ModelLoader.setCustomModelResourceLocation((Item) o, 0,
                    new ModelResourceLocation(((Item) o).getRegistryName(), "inventory")));
        }
    }
}