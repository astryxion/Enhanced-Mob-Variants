package com.astryxion.emv.platform;

import com.astryxion.emv.EnhancedMobVariants;
import com.astryxion.emv.VariantId;
import com.astryxion.emv.platform.services.IVariantAccess;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

import java.util.EnumMap;
import java.util.Map;

public class FabricVariantAccess implements IVariantAccess {
    private static final Map<VariantId, AttachmentType<Integer>> TYPES = new EnumMap<>(VariantId.class);

    @Override
    public void init() {
        for (VariantId id : VariantId.values()) {
            TYPES.put(id, variant(id.name().toLowerCase() + "_variant"));
        }
    }

    @Override
    public int get(Entity entity, VariantId id) {
        return entity.getAttachedOrElse(type(id), 0);
    }

    @Override
    public void set(Entity entity, VariantId id, int variant) {
        entity.setAttached(type(id), variant);
    }

    @Override
    public boolean has(Entity entity, VariantId id) {
        return entity.hasAttached(type(id));
    }

    private static AttachmentType<Integer> type(VariantId id) {
        AttachmentType<Integer> type = TYPES.get(id);
        if (type == null) {
            throw new IllegalStateException("Variant attachment " + id + " was not registered");
        }
        return type;
    }

    private static AttachmentType<Integer> variant(String name) {
        return AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(EnhancedMobVariants.MODID, name),
            builder -> builder
                .persistent(Codec.INT)
                .syncWith(ByteBufCodecs.VAR_INT, AttachmentSyncPredicate.all())
        );
    }
}
