package com.hoshivel.srsts.mod;

import com.evacipated.cardcrawl.modthespire.lib.SpireConfig;

import java.io.IOException;
import java.util.Properties;

/**
 * SpireConfig-backed user preferences for Shattered Realms: Terrain Weaver (sr_sts).
 */
public final class SrStsConfig {
    private static final String CONFIG_MOD_NAME = "sr_sts";
    private static final String CONFIG_FILE_NAME = "sr_sts_config";

    private static final String KEY_ENABLE_SHARED_POOL = "enableSharedPool";
    private static final String KEY_SHOW_TERRAIN_HUD = "showTerrainHud";
    private static final String KEY_ENABLE_POTIONS = "enablePotions";

    private static SpireConfig config;
    private static boolean enableSharedPool = true;
    private static boolean showTerrainHud = true;
    private static boolean enablePotions = true;
    private static boolean loaded = false;

    private SrStsConfig() {
    }

    /**
     * Loads persisted ModPanel toggle values from disk (idempotent and fault-tolerant).
     */
    public static void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        Properties defaults = new Properties();
        defaults.setProperty(KEY_ENABLE_SHARED_POOL, Boolean.TRUE.toString());
        defaults.setProperty(KEY_SHOW_TERRAIN_HUD, Boolean.TRUE.toString());
        defaults.setProperty(KEY_ENABLE_POTIONS, Boolean.TRUE.toString());

        try {
            config = new SpireConfig(CONFIG_MOD_NAME, CONFIG_FILE_NAME, defaults);
            config.load();
            enableSharedPool = config.getBool(KEY_ENABLE_SHARED_POOL);
            showTerrainHud = config.getBool(KEY_SHOW_TERRAIN_HUD);
            enablePotions = config.getBool(KEY_ENABLE_POTIONS);
        } catch (IOException ignored) {
            enableSharedPool = true;
            showTerrainHud = true;
            enablePotions = true;
        }
    }

    public static boolean isEnableSharedPool() {
        return enableSharedPool;
    }

    public static void setEnableSharedPool(boolean enabled) {
        enableSharedPool = enabled;
        persist(KEY_ENABLE_SHARED_POOL, enabled);
    }

    public static boolean isShowTerrainHud() {
        return showTerrainHud;
    }

    public static void setShowTerrainHud(boolean enabled) {
        showTerrainHud = enabled;
        persist(KEY_SHOW_TERRAIN_HUD, enabled);
    }

    public static boolean isEnablePotions() {
        return enablePotions;
    }

    public static void setEnablePotions(boolean enabled) {
        enablePotions = enabled;
        persist(KEY_ENABLE_POTIONS, enabled);
    }

    private static void persist(String key, boolean value) {
        if (config == null) {
            return;
        }
        config.setBool(key, value);
        try {
            config.save();
        } catch (IOException ignored) {
            // Keep in-memory state if config directory is read-only.
        }
    }
}
