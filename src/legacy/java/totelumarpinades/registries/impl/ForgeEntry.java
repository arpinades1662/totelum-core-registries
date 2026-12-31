package totelumarpinades.registries.impl;

//? if >=1.8 {
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
//?}
import net.minecraft.item.Item;
//? if >=1.12 {
import net.minecraftforge.client.event.ModelRegistryEvent;
//?}
//? if >=1.8 {
import net.minecraftforge.client.model.ModelLoader;
//?}
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLConstructionEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkCheckHandler;
import net.minecraftforge.fml.common.versioning.DefaultArtifactVersion;
import net.minecraftforge.fml.relauncher.Side;
import totelumarpinades.registries.api.CommandSpec;
import totelumarpinades.registries.api.Events;
import totelumarpinades.registries.api.RegistryIds;
import totelumarpinades.registries.api.Totelum;
import totelumarpinades.registries.internal.ClientBridge;
import totelumarpinades.registries.impl.client.Creatures;

import java.util.Map;

/** Entry point for 1.12.2. The version comes from mcmod.info. */
@Mod(modid = Totelum.ID, acceptedMinecraftVersions = "[1.12.2]")
public final class ForgeEntry {
    /**
     * Whether to play with someone that has these mods. The versions of the library get along from 1.2.0 on, and a client can do without
     * it if no mod has registered anything. A client without Forge has no mods: Forge asks about it before anyone can register.
     */
    @NetworkCheckHandler
    public static boolean accepts(Map<String, String> mods, Side side) {
        String version = mods.get(Totelum.ID);
        if (version != null) return new DefaultArtifactVersion(version).compareTo(new DefaultArtifactVersion("1.2.0")) >= 0;
        return side == Side.SERVER || !mods.isEmpty() && !Registrar.used();
    }

    @Mod.EventHandler
    public void construct(FMLConstructionEvent e) {
        Network.init();
        MinecraftForge.EVENT_BUS.register(new Registrar());
        MinecraftForge.EVENT_BUS.register(new Hooks());
        MinecraftForge.EVENT_BUS.register(new EntityHooks());
    }

    /** The events of the client come from there, also for a mod that asks for nothing else. */
    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        if (e.getSide() == Side.CLIENT) ClientBridge.get();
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
        Hooks.joined = false;
        EntityHooks.forget();
    }

    /** In 1.12.2 each item has to ask for its model; from 1.13 the game does it. */
    /*? if >=1.12 {*/@Mod.EventBusSubscriber(modid = Totelum.ID, value = Side.CLIENT)/*?}*/
    public static final class Client {
        /*? if >=1.12 {*/@SubscribeEvent/*?}*/
        public static void models(/*? if >=1.12 {*/ModelRegistryEvent e/*?}*/) {
            //? if >=1.8 {
            Registrar.registered(RegistryIds.ITEM).forEach(o -> ModelLoader.setCustomModelResourceLocation((Item) o, 0,
                    new ModelResourceLocation(((Item) o).getRegistryName(), "inventory")));
            //?}
            Creatures.register();
        }
    }
}