package com.astryxion.emv;

import com.astryxion.emv.platform.Services;
import net.minecraft.world.entity.Entity;

public final class Registration {
    private Registration() {}

    public static void init() {
        Services.VARIANTS.init();
    }

    public static int get(Entity entity, VariantId id) {
        return Services.VARIANTS.get(entity, id);
    }

    public static void set(Entity entity, VariantId id, int variant) {
        Services.VARIANTS.set(entity, id, variant);
    }

    public static boolean has(Entity entity, VariantId id) {
        return Services.VARIANTS.has(entity, id);
    }
}
