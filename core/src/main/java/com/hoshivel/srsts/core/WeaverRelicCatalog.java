package com.hoshivel.srsts.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pure Java 8 catalog containing all 4 Shattered Realms: Terrain Weaver relics
 * and deterministic combat hook helpers.
 */
public final class WeaverRelicCatalog {
    public static final String MOD_ID = "sr_sts";

    public static final String ASTROLABE_SHARD_ID = MOD_ID + ":AstrolabeShard";
    public static final String CINDER_LENS_ID = MOD_ID + ":CinderLens";
    public static final String GLACIAL_CORE_ID = MOD_ID + ":GlacialCore";
    public static final String SHATTERED_SEED_ID = MOD_ID + ":ShatteredSeed";

    public static final int ASTROLABE_FIRST_REACTION_BLOCK = 3;
    public static final int CINDER_LENS_BONUS_DAMAGE = 4;
    public static final int GLACIAL_CORE_SHATTER_BONUS = 5;
    public static final int SHATTERED_SEED_STEAM_BLOCK = 4;
    public static final int SHATTERED_SEED_RIFT_BONUS = 4;

    public enum RelicTier {
        STARTER,
        COMMON,
        UNCOMMON,
        RARE
    }

    /**
     * Immutable specification for a relic.
     */
    public static final class RelicDefinition {
        private final String id;
        private final String key;
        private final RelicTier tier;
        private final String imagePath;
        private final String outlinePath;

        RelicDefinition(String key, RelicTier tier, String imagePath, String outlinePath) {
            this.id = MOD_ID + ":" + key;
            this.key = key;
            this.tier = tier;
            this.imagePath = imagePath;
            this.outlinePath = outlinePath;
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
        List<RelicDefinition> list = new ArrayList<RelicDefinition>(4);
        list.add(new RelicDefinition(
                "AstrolabeShard",
                RelicTier.COMMON,
                "srsts/images/relics/astrolabe_shard.png",
                "srsts/images/relics/outline/astrolabe_shard.png"
        ));
        list.add(new RelicDefinition(
                "CinderLens",
                RelicTier.UNCOMMON,
                "srsts/images/relics/cinder_lens.png",
                "srsts/images/relics/outline/cinder_lens.png"
        ));
        list.add(new RelicDefinition(
                "GlacialCore",
                RelicTier.UNCOMMON,
                "srsts/images/relics/glacial_core.png",
                "srsts/images/relics/outline/glacial_core.png"
        ));
        list.add(new RelicDefinition(
                "ShatteredSeed",
                RelicTier.RARE,
                "srsts/images/relics/shattered_seed.png",
                "srsts/images/relics/outline/shattered_seed.png"
        ));

        ALL_RELICS = Collections.unmodifiableList(list);
        Map<String, RelicDefinition> byId = new LinkedHashMap<String, RelicDefinition>();
        for (RelicDefinition relic : list) {
            byId.put(relic.getId(), relic);
        }
        RELICS_BY_ID = Collections.unmodifiableMap(byId);
    }

    private WeaverRelicCatalog() {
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
     * Applies relic start-of-combat terrain and modifier hooks.
     *
     * @param relicId relic identifier
     * @param engine active terrain strip engine
     */
    public static void onBattleStart(String relicId, TerrainStripEngine engine) {
        if (engine == null) {
            throw new IllegalArgumentException("TerrainStripEngine must not be null");
        }
        getRelic(relicId);
        if (ASTROLABE_SHARD_ID.equals(relicId)) {
            engine.applyTerrain(TerrainStripEngine.CENTER_ZONE, TerrainStripEngine.TerrainType.VINE, 2);
        } else if (CINDER_LENS_ID.equals(relicId)) {
            engine.getModifiers().addCinderBonusDamage(CINDER_LENS_BONUS_DAMAGE);
        } else if (GLACIAL_CORE_ID.equals(relicId)) {
            engine.getModifiers().addFrostShatterBonus(GLACIAL_CORE_SHATTER_BONUS);
        } else if (SHATTERED_SEED_ID.equals(relicId)) {
            engine.getModifiers().addSteamBlockGain(SHATTERED_SEED_STEAM_BLOCK);
            engine.getModifiers().addRiftBonusDamage(SHATTERED_SEED_RIFT_BONUS);
        }
    }

    /**
     * Computes modified reaction damage for a given relic hook.
     *
     * @param relicId relic identifier
     * @param type reaction type
     * @param baseDamage base reaction damage before relic adjustment
     * @return adjusted damage
     */
    public static int modifyReactionDamage(String relicId,
                                           TerrainStripEngine.ReactionType type,
                                           int baseDamage) {
        getRelic(relicId);
        if (type == null || baseDamage < 0) {
            throw new IllegalArgumentException("Invalid reaction damage arguments");
        }
        if (CINDER_LENS_ID.equals(relicId)
                && (type == TerrainStripEngine.ReactionType.WILDFIRE_SPREAD
                || type == TerrainStripEngine.ReactionType.VINE_BURN_DETONATION)) {
            return baseDamage + CINDER_LENS_BONUS_DAMAGE;
        }
        if (GLACIAL_CORE_ID.equals(relicId)
                && type == TerrainStripEngine.ReactionType.FROST_FREEZE_SHATTER) {
            return baseDamage + GLACIAL_CORE_SHATTER_BONUS;
        }
        if (SHATTERED_SEED_ID.equals(relicId)
                && (type == TerrainStripEngine.ReactionType.RIFT_WALL_SLAM
                || type == TerrainStripEngine.ReactionType.RIFT_EDGE_FALL)) {
            return baseDamage + SHATTERED_SEED_RIFT_BONUS;
        }
        return baseDamage;
    }

    /**
     * Computes block granted when a reaction triggers.
     *
     * @param relicId relic identifier
     * @param type reaction type
     * @param reactionsThisTurn 1-based reaction count for the current turn
     * @return block gained from this relic hook
     */
    public static int onReactionTriggered(String relicId,
                                          TerrainStripEngine.ReactionType type,
                                          int reactionsThisTurn) {
        getRelic(relicId);
        if (type == null || reactionsThisTurn < 1) {
            return 0;
        }
        int gained = 0;
        if (ASTROLABE_SHARD_ID.equals(relicId) && reactionsThisTurn == 1) {
            gained += ASTROLABE_FIRST_REACTION_BLOCK;
        }
        if (SHATTERED_SEED_ID.equals(relicId)
                && type == TerrainStripEngine.ReactionType.STEAM_CLOUD) {
            gained += SHATTERED_SEED_STEAM_BLOCK;
        }
        return gained;
    }
}
