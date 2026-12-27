package com.astryxion.emv.platform.services;

import com.astryxion.emv.VariantId;

public interface IEmvConfig {
    void loadCommon();

    void loadClient();

    void reloadCommonIfChanged();

    void reloadClientIfChanged();

    boolean enabled(VariantId id);

    boolean isUniform();

    /**
     * NeoForge spawn handling uses client visual toggles when assigning variants.
     * Fabric assigns variants independently of those client toggles.
     */
    boolean spawnUsesClientToggles();
}
