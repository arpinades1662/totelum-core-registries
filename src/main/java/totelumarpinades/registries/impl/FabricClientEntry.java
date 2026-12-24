//? if fabric {
package totelumarpinades.registries.impl;

import net.fabricmc.api.ClientModInitializer;

public final class FabricClientEntry implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Network.initClient();
    }
}
//?}