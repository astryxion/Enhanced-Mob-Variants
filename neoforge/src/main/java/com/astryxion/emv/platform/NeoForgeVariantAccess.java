package com.astryxion.emv.platform;

import com.astryxion.emv.EnhancedMobVariants;
import com.astryxion.emv.VariantId;
import com.astryxion.emv.platform.services.IVariantAccess;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

public class NeoForgeVariantAccess implements IVariantAccess {
    private static final MapCodec<Integer> INT_ATTACHMENT_CODEC = Codec.INT.fieldOf("value");

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
        DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EnhancedMobVariants.MODID);

    private static final Map<VariantId, Supplier<AttachmentType<Integer>>> TYPES = new EnumMap<>(VariantId.class);

    static {
        for (VariantId id : VariantId.values()) {
            TYPES.put(id, variant(id.name().toLowerCase() + "_variant"));
        }
    }

    @Override
    public void init() {
        // Attachments register through the NeoForge deferred register on the mod bus.
    }

    @Override
    public int get(Entity entity, VariantId id) {
        return entity.getData(type(id));
    }

    @Override
    public void set(Entity entity, VariantId id, int variant) {
        entity.setData(type(id), variant);
    }

    @Override
    public boolean has(Entity entity, VariantId id) {
        return entity.hasData(type(id));
    }

    private static AttachmentType<Integer> type(VariantId id) {
        return TYPES.get(id).get();
    }

    private static Supplier<AttachmentType<Integer>> variant(String name) {
        return ATTACHMENT_TYPES.register(name, () -> AttachmentType.builder(() -> 0)
            .serialize(INT_ATTACHMENT_CODEC)
            .sync(ByteBufCodecs.VAR_INT)
            .build());
    }
}
