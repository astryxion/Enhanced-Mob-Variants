package com.astryxion.emv.platform.services;

import com.astryxion.emv.VariantId;
import net.minecraft.world.entity.Entity;

public interface IVariantAccess {
    void init();

    int get(Entity entity, VariantId id);

    void set(Entity entity, VariantId id, int variant);

    boolean has(Entity entity, VariantId id);
}
