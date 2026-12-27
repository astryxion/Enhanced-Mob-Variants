package com.astryxion.emv.client;

import com.astryxion.emv.Config;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class FabricClientHandler implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.loadClient();
        ClientTickEvents.END_CLIENT_TICK.register(client -> Config.reloadClientIfChanged());
    }
}
