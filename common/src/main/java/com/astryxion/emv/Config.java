package com.astryxion.emv;

import com.astryxion.emv.platform.Services;

public final class Config {
    private Config() {}

    public static void loadCommon() {
        Services.CONFIG.loadCommon();
    }

    public static void loadClient() {
        Services.CONFIG.loadClient();
    }

    public static void reloadCommonIfChanged() {
        Services.CONFIG.reloadCommonIfChanged();
    }

    public static void reloadClientIfChanged() {
        Services.CONFIG.reloadClientIfChanged();
    }

    public static boolean enabled(VariantId id) {
        return Services.CONFIG.enabled(id);
    }

    public static boolean isUniform() {
        return Services.CONFIG.isUniform();
    }

    public static boolean spawnUsesClientToggles() {
        return Services.CONFIG.spawnUsesClientToggles();
    }
}
