package com.astryxion.emv;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

public class EnhancedMobVariantsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Config.loadCommon();
        Registration.init();
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> EventHandler.onEntityLoad(entity));
        ServerLifecycleEvents.SERVER_STARTING.register(server -> Config.reloadCommonIfChanged());
        ServerTickEvents.END_SERVER_TICK.register(server -> EventHandler.endServerTick());
        EnhancedMobVariants.LOGGER.info("Enhanced Mob Variants initialized with Mod ID: {}", EnhancedMobVariants.MODID);
    }
}
