package org.embeddedt.antimony.config;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import java.io.File;

/**
 * Small, reloadable configuration for Antimony's 1.12.2 renderer optimizations.
 */
public final class AntimonyConfig {
    private static Configuration config;

    public static boolean fastChunkCache = true;
    public static boolean fastChunkMeshing = true;
    public static boolean entityCulling = true;
    public static boolean particleCulling = true;
    public static boolean leavesCulling = false;
    public static int chunkBuilderThreads = 0;

    private AntimonyConfig() {
    }

    public static void load(File configDir) {
        if (config == null) {
            config = new Configuration(new File(configDir, "antimony.cfg"));
        }
        config.load();
        syncFromConfig();
        config.save();
    }

    public static void reload() {
        if (config == null) {
            return;
        }
        config.load();
        syncFromConfig();
        config.save();
    }

    private static void syncFromConfig() {
        fastChunkCache = booleanProperty("fastChunkCache", "rendering", true,
                "Cache the 18x18x18 block and light data used while meshing a chunk.");
        fastChunkMeshing = booleanProperty("fastChunkMeshing", "rendering", true,
                "Use Antimony's allocation-light chunk rebuild path.");
        entityCulling = booleanProperty("entityCulling", "rendering", true,
                "Skip entities whose chunk section is not visible in the current frame.");
        particleCulling = booleanProperty("particleCulling", "rendering", true,
                "Skip particles whose chunk section is not visible in the current frame.");
        leavesCulling = booleanProperty("leavesCulling", "rendering", false,
                "Cull leaf faces that touch another leaf block. Requires Fancy leaves to be visible.");
        chunkBuilderThreads = intProperty("chunkBuilderThreads", "performance", 0, 0, 32,
                "Number of chunk builder threads. 0 uses Minecraft's automatic value.");
    }

    private static boolean booleanProperty(String name, String category, boolean defaultValue, String comment) {
        Property property = config.get(category, name, defaultValue, comment);
        property.setLanguageKey("antimony.config." + name);
        return property.getBoolean();
    }

    private static int intProperty(String name, String category, int defaultValue, int min, int max, String comment) {
        Property property = config.get(category, name, defaultValue, comment);
        property.setLanguageKey("antimony.config." + name);
        property.setMinValue(min);
        property.setMaxValue(max);
        return property.getInt();
    }

    public static boolean toggle(String key) {
        if (config == null) {
            return false;
        }
        Property property = findProperty(key);
        if (property == null) {
            return false;
        }
        if ("chunkBuilderThreads".equals(key)) {
            return false;
        }
        property.set(!property.getBoolean());
        config.save();
        syncFromConfig();
        return true;
    }

    public static boolean setBoolean(String key, boolean value) {
        if (config == null || "chunkBuilderThreads".equals(key)) {
            return false;
        }
        Property property = findProperty(key);
        if (property == null) {
            return false;
        }
        property.set(value);
        config.save();
        syncFromConfig();
        return true;
    }

    public static boolean setInt(String key, int value) {
        if (config == null || !"chunkBuilderThreads".equals(key)) {
            return false;
        }
        Property property = findProperty(key);
        if (property == null) {
            return false;
        }
        property.set(Math.max(0, Math.min(32, value)));
        config.save();
        syncFromConfig();
        return true;
    }

    private static Property findProperty(String key) {
        if ("fastChunkCache".equals(key)) return config.get("rendering", "fastChunkCache", true);
        if ("fastChunkMeshing".equals(key)) return config.get("rendering", "fastChunkMeshing", true);
        if ("entityCulling".equals(key)) return config.get("rendering", "entityCulling", true);
        if ("particleCulling".equals(key)) return config.get("rendering", "particleCulling", true);
        if ("leavesCulling".equals(key)) return config.get("rendering", "leavesCulling", false);
        if ("chunkBuilderThreads".equals(key)) return config.get("performance", "chunkBuilderThreads", 0);
        return null;
    }

    /**
     * Resolves the worker count for {@code ChunkRenderDispatcher}. A value of zero keeps vanilla's calculation.
     */
    public static int resolveChunkBuilderThreads(int availableProcessors, int vanillaValue, int vanillaMax) {
        int maximum = Math.max(1, vanillaMax);
        if (chunkBuilderThreads <= 0) {
            return vanillaValue;
        }
        return Math.max(1, Math.min(chunkBuilderThreads, maximum));
    }
}
