package com.astryxion.emv.platform;

import com.astryxion.emv.EnhancedMobVariants;
import com.astryxion.emv.VariantId;
import com.astryxion.emv.platform.services.IEmvConfig;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FabricEmvConfig implements IEmvConfig {
    public enum SpawnMode {
        RANDOM,
        UNIFORM
    }

    private static final Pattern ENTRY = Pattern.compile("^\\s*([A-Za-z0-9_]+)\\s*=\\s*(.+?)\\s*$");
    private final Map<VariantId, Boolean> flags = new EnumMap<>(VariantId.class);
    private SpawnMode spawnMode = SpawnMode.RANDOM;
    private boolean commonLoaded;
    private boolean clientLoaded;
    private long clientMtime = Long.MIN_VALUE;
    private long commonMtime = Long.MIN_VALUE;

    public FabricEmvConfig() {
        for (VariantId id : VariantId.values()) {
            flags.put(id, true);
        }
    }

    @Override
    public void loadCommon() {
        Path toml = configDir().resolve("emv-common.toml");
        Path json = configDir().resolve("emv-common.json");
        Map<String, String> values;
        if (!Files.isRegularFile(toml) && Files.isRegularFile(json)) {
            values = loadLegacyJson(json);
            spawnMode = parseSpawnMode(values.get("spawn_mode"));
            writeCommon(toml, spawnMode);
            deleteQuietly(json);
        } else {
            values = loadToml(toml, "emv-common.toml");
            spawnMode = parseSpawnMode(values.get("spawn_mode"));
            if (!Files.isRegularFile(toml)) {
                writeCommon(toml, spawnMode);
            }
        }
        commonLoaded = true;
        commonMtime = readMtime(toml, commonMtime);
    }

    @Override
    public void reloadCommonIfChanged() {
        if (!commonLoaded) {
            return;
        }
        Path toml = configDir().resolve("emv-common.toml");
        long mtime = readMtime(toml, commonMtime);
        if (mtime == commonMtime) {
            return;
        }
        commonMtime = mtime;
        if (mtime < 0) {
            return;
        }
        spawnMode = parseSpawnMode(loadToml(toml, "emv-common.toml").get("spawn_mode"));
        EnhancedMobVariants.LOGGER.info("Reloaded emv-common.toml ({})", spawnMode);
    }

    @Override
    public void loadClient() {
        Path toml = configDir().resolve("emv-client.toml");
        Path json = configDir().resolve("emv-client.json");
        Map<String, String> values;
        if (!Files.isRegularFile(toml) && Files.isRegularFile(json)) {
            values = loadLegacyJson(json);
            applyClient(values);
            writeClient(toml);
            deleteQuietly(json);
        } else {
            values = loadToml(toml, "emv-client.toml");
            applyClient(values);
            if (!Files.isRegularFile(toml)) {
                writeClient(toml);
            }
        }
        clientLoaded = true;
        clientMtime = readMtime(toml, clientMtime);
    }

    @Override
    public void reloadClientIfChanged() {
        if (!clientLoaded) {
            return;
        }
        Path toml = configDir().resolve("emv-client.toml");
        long mtime = readMtime(toml, clientMtime);
        if (mtime == clientMtime) {
            return;
        }
        clientMtime = mtime;
        if (mtime < 0) {
            return;
        }
        applyClient(loadToml(toml, "emv-client.toml"));
        EnhancedMobVariants.LOGGER.info("Reloaded emv-client.toml");
    }

    @Override
    public boolean enabled(VariantId id) {
        return !clientLoaded || flags.getOrDefault(id, true);
    }

    @Override
    public boolean isUniform() {
        return commonLoaded && spawnMode == SpawnMode.UNIFORM;
    }

    @Override
    public boolean spawnUsesClientToggles() {
        return false;
    }

    private void applyClient(Map<String, String> values) {
        for (VariantId id : VariantId.values()) {
            String raw = values.get(id.name().toLowerCase(Locale.ROOT));
            if (raw != null) {
                flags.put(id, Boolean.parseBoolean(raw));
            }
        }
    }

    private static SpawnMode parseSpawnMode(String raw) {
        if (raw == null || raw.isBlank()) {
            return SpawnMode.RANDOM;
        }
        try {
            return SpawnMode.valueOf(unquote(raw).trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return SpawnMode.RANDOM;
        }
    }

    private static Map<String, String> loadToml(Path path, String classpathDefault) {
        String text = "";
        if (Files.isRegularFile(path)) {
            try {
                text = Files.readString(path);
            } catch (IOException e) {
                EnhancedMobVariants.LOGGER.warn("Failed to read {}", path, e);
            }
        } else {
            text = readClasspath(classpathDefault);
        }
        return parseToml(text);
    }

    private static Map<String, String> parseToml(String text) {
        Map<String, String> values = new LinkedHashMap<>();
        for (String line : text.split("\\R")) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            Matcher matcher = ENTRY.matcher(trimmed);
            if (matcher.matches()) {
                values.put(matcher.group(1), unquote(matcher.group(2)));
            }
        }
        return values;
    }

    private static Map<String, String> loadLegacyJson(Path path) {
        Map<String, String> values = new LinkedHashMap<>();
        try {
            for (String line : Files.readString(path).split("\\R")) {
                Matcher matcher = Pattern.compile("\"([A-Za-z0-9_]+)\"\\s*:\\s*(\"[^\"]+\"|true|false)").matcher(line);
                if (matcher.find()) {
                    values.put(matcher.group(1), unquote(matcher.group(2)));
                }
            }
        } catch (IOException e) {
            EnhancedMobVariants.LOGGER.warn("Failed to read legacy config {}", path, e);
        }
        return values;
    }

    private void writeClient(Path path) {
        StringBuilder out = new StringBuilder();
        out.append("# Enhanced Mob Variants - client visual toggles\n");
        out.append("# Turn a mob off to hide its custom textures on this client.\n");
        out.append("# Saving this file while the game is running applies immediately.\n\n");
        for (VariantId id : VariantId.values()) {
            String key = id.name().toLowerCase(Locale.ROOT);
            out.append("# Turn custom ").append(key).append(" variants on or off.\n");
            out.append(key).append(" = ").append(flags.get(id)).append("\n\n");
        }
        write(path, out.toString());
    }

    private static void writeCommon(Path path, SpawnMode mode) {
        String text = """
            # Enhanced Mob Variants - spawning
            # This file is used by the server / singleplayer world.

            # RANDOM: each mob can roll any texture. A spawn cluster can mix variants, and breeding can produce any texture.
            # UNIFORM: mobs that spawn in the same group share one texture, and babies inherit that same texture.
            # Saving this file applies to new spawns. Existing mobs keep the texture they already have.
            spawn_mode = "%s"
            """.formatted(mode.name());
        write(path, text);
    }

    private static void write(Path path, String text) {
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, text.stripTrailing() + "\n");
        } catch (IOException e) {
            EnhancedMobVariants.LOGGER.warn("Failed to write {}", path, e);
        }
    }

    private static String readClasspath(String name) {
        try (InputStream in = FabricEmvConfig.class.getClassLoader().getResourceAsStream(name)) {
            if (in == null) {
                return "";
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return "";
        }
    }

    private static Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    private static long readMtime(Path path, long fallback) {
        try {
            if (!Files.isRegularFile(path)) {
                return -1;
            }
            return Files.getLastModifiedTime(path).toMillis();
        } catch (IOException e) {
            return fallback;
        }
    }

    private static String unquote(String raw) {
        String value = raw.trim();
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
            return value.substring(1, value.length() - 1);
        }
        return value;
    }

    private static void deleteQuietly(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
        }
    }
}
