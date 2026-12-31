package com.hoshivel.srsts.core;

import com.hoshivel.srsts.core.TerrainReactions.ReactionType;
import com.hoshivel.srsts.core.TerrainReactions.TerrainType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pure Java 8 catalog containing all 10 Shattered Realms: Terrain Weaver v1.0.0 relics
 * (1 Starter, 3 Common, 2 Uncommon, 2 Rare, 1 Boss, 1 Shop) and deterministic battle hooks.
 */
public final class SrRelicCatalog {
    public static final String MOD_ID = "sr_sts";

    // Starter (1)
    public static final String ASTROLABE_SHARD_ID = MOD_ID + ":AstrolabeShard";
    // Common (3)
    public static final String FROSTPLUM_HAIRPIN_ID = MOD_ID + ":FrostplumHairpin";
    public static final String EMBER_FLINT_ID = MOD_ID + ":EmberFlint";
    public static final String BRAMBLE_SIGNET_ID = MOD_ID + ":BrambleSignet";
    // Uncommon (2)
    public static final String CINDER_LENS_ID = MOD_ID + ":CinderLens";
    public static final String GLACIAL_CORE_ID = MOD_ID + ":GlacialCore";
    // Rare (2)
    public static final String SHATTERED_SEED_ID = MOD_ID + ":ShatteredSeed";
    public static final String STORM_COMPASS_ID = MOD_ID + ":StormCompass";
    // Boss (1)
    public static final String SHATTERED_REALMS_CROWN_ID = MOD_ID + ":ShatteredRealmsCrown";
    // Shop (1)
    public static final String ASTRAL_CRUCIBLE_ID = MOD_ID + ":AstralCrucible";

    public static final int ASTROLABE_FIRST_REACTION_BLOCK = 4;
    public static final int EMBER_FLINT_WILDFIRE_BONUS = 3;
    public static final int BRAMBLE_SIGNET_BRIAR_BONUS = 4;
    public static final int BRAMBLE_SIGNET_BRIAR_BLOCK = 3;
    public static final int CINDER_LENS_WILDFIRE_BONUS = 5;
    public static final int GLACIAL_CORE_SHATTER_BONUS = 6;
    public static final int SHATTERED_SEED_STEAM_BLOCK = 5;
    public static final int SHATTERED_SEED_WALL_SLAM_BONUS = 5;
    public static final int STORM_COMPASS_MIST_BONUS = 5;
    public static final int CROWN_ALL_REACTION_BONUS = 3;

    public enum RelicTier {
        STARTER,
        COMMON,
        UNCOMMON,
        RARE,
        BOSS,
        SHOP
    }

    /**
     * Immutable specification for a mechanical relic.
     */
    public static final class RelicDefinition {
        private final String id;
        private final String key;
        private final RelicTier tier;
        private final String imagePath;
        private final String outlinePath;

        RelicDefinition(String key, RelicTier tier, String imageSlug) {
            this.id = MOD_ID + ":" + key;
            this.key = key;
            this.tier = tier;
            this.imagePath = "srsts/images/relics/" + imageSlug + ".png";
            this.outlinePath = "srsts/images/relics/outline/" + imageSlug + ".png";
        }

        public String getId() {
            return id;
        }

        public String getKey() {
            return key;
        }

        public RelicTier getTier() {
            return tier;
        }

        public String getImagePath() {
            return imagePath;
        }

        public String getOutlinePath() {
            return outlinePath;
        }
    }

    private static final List<RelicDefinition> ALL_RELICS;
    private static final Map<String, RelicDefinition> RELICS_BY_ID;

    static {
        List<RelicDefinition> list = new ArrayList<RelicDefinition>(10);
        // Starter (1)
        list.add(new RelicDefinition("AstrolabeShard", RelicTier.STARTER, "astrolabe_shard"));
        // Common (3)
        list.add(new RelicDefinition("FrostplumHairpin", RelicTier.COMMON, "frostplum_hairpin"));
        list.add(new RelicDefinition("EmberFlint", RelicTier.COMMON, "ember_flint"));
        list.add(new RelicDefinition("BrambleSignet", RelicTier.COMMON, "bramble_signet"));
        // Uncommon (2)
        list.add(new RelicDefinition("CinderLens", RelicTier.UNCOMMON, "cinder_lens"));
        list.add(new RelicDefinition("GlacialCore", RelicTier.UNCOMMON, "glacial_core"));
        // Rare (2)
        list.add(new RelicDefinition("ShatteredSeed", RelicTier.RARE, "shattered_seed"));
        list.add(new RelicDefinition("StormCompass", RelicTier.RARE, "storm_compass"));
        // Boss (1)
        list.add(new RelicDefinition("ShatteredRealmsCrown", RelicTier.BOSS, "shattered_realms_crown"));
        // Shop (1)
        list.add(new RelicDefinition("AstralCrucible", RelicTier.SHOP, "astral_crucible"));

        ALL_RELICS = Collections.unmodifiableList(list);
        Map<String, RelicDefinition> byId = new LinkedHashMap<String, RelicDefinition>();
        for (RelicDefinition relic : list) {
            byId.put(relic.getId(), relic);
        }
        RELICS_BY_ID = Collections.unmodifiableMap(byId);
    }

    private SrRelicCatalog() {
    }

    public static List<RelicDefinition> allRelics() {
        return ALL_RELICS;
    }

    public static RelicDefinition getRelic(String id) {
        RelicDefinition def = RELICS_BY_ID.get(id);
        if (def == null) {
            throw new IllegalArgumentException("Unknown relic id: " + id);
        }
        return def;
    }

    public static RelicDefinition getByKey(String key) {
        return getRelic(MOD_ID + ":" + key);
    }

    public static boolean contains(String id) {
        return id != null && RELICS_BY_ID.containsKey(id);
    }

    /**
     * Applies deterministic start-of-combat terrain and modifier hooks for a relic.
     *
     * @param relicId relic identifier
     * @param battlefield active 5-zone terrain battlefield
     */
    public static void onBattleStart(String relicId, TerrainBattlefield battlefield) {
        if (battlefield == null) {
            throw new IllegalArgumentException("TerrainBattlefield must not be null");
        }
        getRelic(relicId);

        if (ASTROLABE_SHARD_ID.equals(relicId)) {
            battlefield.setZoneElevation(TerrainBattlefield.CENTER_ZONE, TerrainReactions.ELEVATION_HIGH);
            battlefield.applyTerrain(TerrainBattlefield.CENTER_ZONE, TerrainType.VINE, 2);
            battlefield.getModifiers().addFirstReactionBlock(ASTROLABE_FIRST_REACTION_BLOCK);
        } else if (FROSTPLUM_HAIRPIN_ID.equals(relicId)) {
            battlefield.applyFrost(TerrainBattlefield.FAR_LEFT_ZONE, 0, 2, 1);
        } else if (EMBER_FLINT_ID.equals(relicId)) {
            battlefield.applyTerrain(TerrainBattlefield.FAR_RIGHT_ZONE, TerrainType.FLAME, 2);
            battlefield.getModifiers().addWildfireBonusDamage(EMBER_FLINT_WILDFIRE_BONUS);
        } else if (BRAMBLE_SIGNET_ID.equals(relicId)) {
            battlefield.getModifiers().addBriarBonusDamage(BRAMBLE_SIGNET_BRIAR_BONUS);
            battlefield.getModifiers().addBriarBlockGain(BRAMBLE_SIGNET_BRIAR_BLOCK);
        } else if (CINDER_LENS_ID.equals(relicId)) {
            battlefield.getModifiers().addWildfireBonusDamage(CINDER_LENS_WILDFIRE_BONUS);
        } else if (GLACIAL_CORE_ID.equals(relicId)) {
            battlefield.getModifiers().addShatterBonusDamage(GLACIAL_CORE_SHATTER_BONUS);
            battlefield.getModifiers().setGlacialCoreWeak(true);
        } else if (SHATTERED_SEED_ID.equals(relicId)) {
            battlefield.getModifiers().addSteamBlockGain(SHATTERED_SEED_STEAM_BLOCK);
            battlefield.getModifiers().addWallSlamBonusDamage(SHATTERED_SEED_WALL_SLAM_BONUS);
        } else if (STORM_COMPASS_ID.equals(relicId)) {
            battlefield.getModifiers().addElectrifiedMistBonusDamage(STORM_COMPASS_MIST_BONUS);
            battlefield.getModifiers().addElectrifiedMistExtraRange(1);
        } else if (SHATTERED_REALMS_CROWN_ID.equals(relicId)) {
            battlefield.getModifiers().addTurnStartBonusEnergy(1);
            battlefield.getModifiers().addAllReactionBonusDamage(CROWN_ALL_REACTION_BONUS);
            battlefield.getPlayerPowers().addHighGroundTurns(2);
        } else if (ASTRAL_CRUCIBLE_ID.equals(relicId)) {
            battlefield.getModifiers().setAstralCrucibleEnabled(true);
        }
    }

    /**
     * Computes standalone reaction damage adjustment for a relic.
     */
    public static int modifyReactionDamage(String relicId, ReactionType type, int baseDamage) {
        getRelic(relicId);
        if (type == null || baseDamage < 0) {
            throw new IllegalArgumentException("Invalid reaction damage arguments");
        }
        int adjusted = baseDamage;
        if (EMBER_FLINT_ID.equals(relicId) && type == ReactionType.WILDFIRE) {
            adjusted += EMBER_FLINT_WILDFIRE_BONUS;
        } else if (BRAMBLE_SIGNET_ID.equals(relicId) && type == ReactionType.BRIAR_BIND) {
            adjusted += BRAMBLE_SIGNET_BRIAR_BONUS;
        } else if (CINDER_LENS_ID.equals(relicId) && type == ReactionType.WILDFIRE) {
            adjusted += CINDER_LENS_WILDFIRE_BONUS;
        } else if (GLACIAL_CORE_ID.equals(relicId) && type == ReactionType.PERMAFROST_SHATTER) {
            adjusted += GLACIAL_CORE_SHATTER_BONUS;
        } else if (SHATTERED_SEED_ID.equals(relicId) && type == ReactionType.WALL_SLAM) {
            adjusted += SHATTERED_SEED_WALL_SLAM_BONUS;
        } else if (STORM_COMPASS_ID.equals(relicId) && type == ReactionType.ELECTRIFIED_MIST) {
            adjusted += STORM_COMPASS_MIST_BONUS;
        } else if (SHATTERED_REALMS_CROWN_ID.equals(relicId)) {
            adjusted += CROWN_ALL_REACTION_BONUS;
        }
        return adjusted;
    }
}
