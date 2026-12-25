//? if fabric {
package totelumarpinades.registries.impl;

import net.fabricmc.api.ClientModInitializer;
import totelumarpinades.registries.impl.client.FabricClient;

public final class FabricClientEntry implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Network.initClient();
        FabricClient.init();
    }
}
//?}