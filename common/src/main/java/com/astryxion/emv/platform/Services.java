package com.astryxion.emv.platform;

import com.astryxion.emv.EnhancedMobVariants;
import com.astryxion.emv.platform.services.IEmvConfig;
import com.astryxion.emv.platform.services.IPlatformHelper;
import com.astryxion.emv.platform.services.IVariantAccess;

import java.util.ServiceLoader;

public class Services {
    public static final IPlatformHelper PLATFORM = load(IPlatformHelper.class);
    public static final IVariantAccess VARIANTS = load(IVariantAccess.class);
    public static final IEmvConfig CONFIG = load(IEmvConfig.class);

    public static <T> T load(Class<T> clazz) {
        final T loadedService = ServiceLoader.load(clazz, Services.class.getClassLoader())
            .findFirst()
            .orElseThrow(() -> new NullPointerException("Failed to load service for " + clazz.getName()));
        EnhancedMobVariants.LOGGER.debug("Loaded {} for service {}", loadedService, clazz);
        return loadedService;
    }
}
