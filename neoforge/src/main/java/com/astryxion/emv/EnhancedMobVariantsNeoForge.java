package com.astryxion.emv;

import com.astryxion.emv.platform.NeoForgeEmvConfig;
import com.astryxion.emv.platform.NeoForgeVariantAccess;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;

@Mod(EnhancedMobVariants.MODID)
public class EnhancedMobVariantsNeoForge {
    public EnhancedMobVariantsNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        NeoForgeVariantAccess.ATTACHMENT_TYPES.register(modEventBus);
        Registration.init();

        modContainer.registerConfig(ModConfig.Type.CLIENT, NeoForgeEmvConfig.CLIENT_SPEC);
        modContainer.registerConfig(ModConfig.Type.LOCAL, NeoForgeEmvConfig.LOCAL_SPEC);

        NeoForge.EVENT_BUS.register(NeoForgeEventHandler.class);

        EnhancedMobVariants.LOGGER.info("Enhanced Mob Variants initialized with Mod ID: {}", EnhancedMobVariants.MODID);
    }
}
