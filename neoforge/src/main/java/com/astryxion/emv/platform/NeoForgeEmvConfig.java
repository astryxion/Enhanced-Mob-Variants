package com.astryxion.emv.platform;

import com.astryxion.emv.VariantId;
import com.astryxion.emv.platform.services.IEmvConfig;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.TranslatableEnum;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

public class NeoForgeEmvConfig implements IEmvConfig {
    public enum SpawnMode implements TranslatableEnum {
        RANDOM,
        UNIFORM;

        @Override
        public Component getTranslatedName() {
            return Component.translatable("emv.configuration.spawn_mode." + name().toLowerCase(Locale.ROOT));
        }
    }

    private static final ModConfigSpec.Builder CLIENT_BUILDER = new ModConfigSpec.Builder();
    private static final Map<VariantId, ModConfigSpec.BooleanValue> CLIENT_FLAGS = new EnumMap<>(VariantId.class);

    static {
        for (VariantId id : VariantId.values()) {
            CLIENT_FLAGS.put(id, toggle(id));
        }
    }

    public static final ModConfigSpec CLIENT_SPEC = CLIENT_BUILDER.build();

    private static final ModConfigSpec.Builder LOCAL_BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.EnumValue<SpawnMode> SPAWN_MODE = LOCAL_BUILDER
        .comment(
            "Random: each mob can roll any texture. A spawn cluster can mix variants, and breeding can produce any texture.",
            "Uniform: mobs that spawn in the same group share one texture, and babies inherit that same texture."
        )
        .translation("emv.configuration.spawn_mode")
        .defineEnum("spawn_mode", SpawnMode.RANDOM);

    public static final ModConfigSpec LOCAL_SPEC = LOCAL_BUILDER.build();

    private static ModConfigSpec.BooleanValue toggle(VariantId id) {
        String key = id.name().toLowerCase(Locale.ROOT);
        return CLIENT_BUILDER
            .comment("Show custom " + key + " variants.")
            .translation("emv.configuration." + key)
            .define(key, true);
    }

    @Override
    public void loadCommon() {
        // NeoForge loads LOCAL config through ModConfigSpec.
    }

    @Override
    public void loadClient() {
        // NeoForge loads CLIENT config through ModConfigSpec.
    }

    @Override
    public void reloadCommonIfChanged() {
        // NeoForge reloads config through its config events.
    }

    @Override
    public void reloadClientIfChanged() {
        // NeoForge reloads config through its config events.
    }

    @Override
    public boolean enabled(VariantId id) {
        return !CLIENT_SPEC.isLoaded() || CLIENT_FLAGS.get(id).get();
    }

    @Override
    public boolean isUniform() {
        return LOCAL_SPEC.isLoaded() && SPAWN_MODE.get() == SpawnMode.UNIFORM;
    }

    @Override
    public boolean spawnUsesClientToggles() {
        return true;
    }
}
