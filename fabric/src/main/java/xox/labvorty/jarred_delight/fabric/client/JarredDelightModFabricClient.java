package xox.labvorty.jarred_delight.fabric.client;

import net.fabricmc.api.ClientModInitializer;
import xox.labvorty.jarred_delight.fabric.init.JarredDelightClient;

public final class JarredDelightModFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        JarredDelightClient.register();
    }
}
