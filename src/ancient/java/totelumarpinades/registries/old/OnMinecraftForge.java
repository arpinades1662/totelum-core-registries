//? if <1.8.8 {
package totelumarpinades.registries.old;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventBus;

public final class OnMinecraftForge {
    // The ticks, the keys and the players that come and go had another one of their own.
    private static final EventBus BOTH = new EventBus() {
        @Override
        public void register(Object target) {
            MinecraftForge.EVENT_BUS.register(target);
            FMLCommonHandler.instance().bus().register(target);
        }

        @Override
        public void unregister(Object target) {
            MinecraftForge.EVENT_BUS.unregister(target);
            FMLCommonHandler.instance().bus().unregister(target);
        }

        @Override
        public boolean post(Event event) {
            return MinecraftForge.EVENT_BUS.post(event);
        }
    };

    private OnMinecraftForge() {
    }

    public static EventBus EVENT_BUS() {
        return BOTH;
    }
}
//?}
