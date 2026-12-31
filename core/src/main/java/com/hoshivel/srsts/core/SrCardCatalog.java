package com.hoshivel.srsts.core;

import com.hoshivel.srsts.core.TerrainReactions.TerrainType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pure Java 8 catalog containing all 36 Shattered Realms: Terrain Weaver v1.0.0 cards
 * organized across all 5 canonical Shattered Realms hero archetypes:
 * Hakuto (7), Sekien (7), Dark Shadow (7), Aoiro (7), and Ashen Alchemy (8).
 */
public final class SrCardCatalog {
    public static final String MOD_ID = "sr_sts";

    public enum HeroArchetype {
        /** Hakuto: Frost Control and 3-Stack Permafrost Shatter (7 cards). */
        HAKUTO,
        /** Sekien: Wildfire Burn and Phoenix Rebirth (7 cards). */
        SEKIEN,
        /** Dark Shadow: Rift Displacement, Cliff-Drop, and High-Ground Snipe (7 cards). */
        SHADOW,
        /** Aoiro: Briar Root, Sustain, and Thorn Bulwark (7 cards). */
        AOIRO,
        /** Ashen: Ash Alchemy, Steam/Storm Catalyst, and Shattered Realms Tree Convergence (8 cards). */
        ASHEN
    }

    public enum CardType {
        ATTACK,
        SKILL,
        POWER
    }

    public enum CardTarget {
        ENEMY,
        ALL_ENEMY,
        SELF
    }

    public enum CardRarity {
        BASIC,
        COMMON,
        UNCOMMON,
        RARE
    }

    /**
     * Immutable specification for a single card and its upgraded Card+ statistics.
     */
    public static final class CardDefinition {
        private final String id;
        private final String key;
        private final HeroArchetype archetype;
        private final int cost;
        private final int upgradedCost;
        private final CardType type;
        private final CardTarget target;
        private final CardRarity rarity;
        private final int baseDamage;
        private final int upgradedDamage;
        private final int baseBlock;
        private final int upgradedBlock;
        private final int baseMagic;
        private final int upgradedMagic;
        private final TerrainType terrainType;
        private final int pushDirection;
        private final int elevationDelta;
        private final List<String> keywords;
        private final String imagePath;

        CardDefinition(String key,
                       HeroArchetype archetype,
                       int cost,
                       int upgradedCost,
                       CardType type,
                       CardTarget target,
                       CardRarity rarity,
                       int baseDamage,
                       int upgradedDamage,
                       int baseBlock,
                       int upgradedBlock,
                       int baseMagic,
                       int upgradedMagic,
                       TerrainType terrainType,
                       int pushDirection,
                       int elevationDelta,
                       List<String> keywords,
                       String imagePath) {
            this.id = MOD_ID + ":" + key;
            this.key = key;
            this.archetype = archetype;
            this.cost = cost;
            this.upgradedCost = upgradedCost;
            this.type = type;
            this.target = target;
            this.rarity = rarity;
            this.baseDamage = baseDamage;
            this.upgradedDamage = upgradedDamage;
            this.baseBlock = baseBlock;
            this.upgradedBlock = upgradedBlock;
            this.baseMagic = baseMagic;
            this.upgradedMagic = upgradedMagic;
            this.terrainType = terrainType == null ? TerrainType.NONE : terrainType;
            this.pushDirection = pushDirection;
            this.elevationDelta = elevationDelta;
            this.keywords = Collections.unmodifiableList(new ArrayList<String>(keywords));
            this.imagePath = imagePath;
        }

        public String getId() {
            return id;
        }

        public String getKey() {
            return key;
        }

        public HeroArchetype getArchetype() {
            return archetype;
        }

        public int getCost() {
            return cost;
        }

        public int getUpgradedCost() {
            return upgradedCost;
        }

        public int getEffectiveCost(boolean upgraded) {
            return upgraded ? upgradedCost : cost;
        }

        public CardType getType() {
            return type;
        }

        public CardTarget getTarget() {
            return target;
        }

        public CardRarity getRarity() {
            return rarity;
        }

        public int getBaseDamage() {
            return baseDamage;
        }

        public int getUpgradedDamage() {
            return upgradedDamage;
        }

        public int getEffectiveDamage(boolean upgraded) {
            return upgraded ? upgradedDamage : baseDamage;
        }

        public int getBaseBlock() {
            return baseBlock;
        }

        public int getUpgradedBlock() {
            return upgradedBlock;
        }

        public int getEffectiveBlock(boolean upgraded) {
            return upgraded ? upgradedBlock : baseBlock;
        }

        public int getBaseMagic() {
            return baseMagic;
        }

        public int getUpgradedMagic() {
            return upgradedMagic;
        }

        public int getEffectiveMagic(boolean upgraded) {
            return upgraded ? upgradedMagic : baseMagic;
        }

        public TerrainType getTerrainType() {
            return terrainType;
        }

        public int getPushDirection() {
            return pushDirection;
        }

        public int getElevationDelta() {
            return elevationDelta;
        }

        public List<String> getKeywords() {
            return keywords;
        }

        public String getImagePath() {
            return imagePath;
        }
    }

    private static final List<CardDefinition> ALL_CARDS;
    private static final Map<String, CardDefinition> CARDS_BY_ID;

    static {
        List<CardDefinition> list = new ArrayList<CardDefinition>(36);

        // =====================================================================
        // Archetype 1: HAKUTO (Frost Control & 3-Stack Permafrost Shatter) - 7
        // =====================================================================
        list.add(def("FrostWard", HeroArchetype.HAKUTO, 1, 1,
                CardType.SKILL, CardTarget.SELF, CardRarity.BASIC,
                0, 0, 6, 9, 2, 3, TerrainType.FROST, 0, 0,
                Arrays.asList("frost", "permafrost_shatter"), "srsts/images/cards/frost_ward.png"));
        list.add(def("GlacialLance", HeroArchetype.HAKUTO, 1, 1,
                CardType.ATTACK, CardTarget.ENEMY, CardRarity.COMMON,
                7, 10, 0, 0, 1, 2, TerrainType.FROST, 0, 0,
                Arrays.asList("frost", "permafrost_shatter"), "srsts/images/cards/glacial_lance.png"));
        list.add(def("BlizzardApproaches", HeroArchetype.HAKUTO, 1, 1,
                CardType.SKILL, CardTarget.ENEMY, CardRarity.COMMON,
                0, 0, 4, 6, 1, 2, TerrainType.FROST, 0, 0,
                Arrays.asList("frost", "permafrost_shatter"), "srsts/images/cards/blizzard_approaches.png"));
        list.add(def("CrystalGuard", HeroArchetype.HAKUTO, 1, 1,
                CardType.SKILL, CardTarget.SELF, CardRarity.COMMON,
                0, 0, 7, 10, 3, 4, TerrainType.FROST, 0, 0,
                Arrays.asList("frost"), "srsts/images/cards/crystal_guard.png"));
        list.add(def("ShatterSpike", HeroArchetype.HAKUTO, 1, 1,
                CardType.ATTACK, CardTarget.ENEMY, CardRarity.UNCOMMON,
                6, 9, 0, 0, 14, 20, TerrainType.FROST, 0, 0,
                Arrays.asList("frost", "permafrost_shatter"), "srsts/images/cards/shatter_spike.png"));
        list.add(def("WhiteLotusHymn", HeroArchetype.HAKUTO, 1, 0,
                CardType.SKILL, CardTarget.SELF, CardRarity.UNCOMMON,
                0, 0, 7, 10, 2, 3, TerrainType.FROST, 0, 0,
                Arrays.asList("frost"), "srsts/images/cards/white_lotus_hymn.png"));
        list.add(def("EternalFrost", HeroArchetype.HAKUTO, 2, 1,
                CardType.POWER, CardTarget.SELF, CardRarity.RARE,
                0, 0, 0, 0, 5, 8, TerrainType.FROST, 0, 0,
                Arrays.asList("frost", "permafrost_shatter"), "srsts/images/cards/eternal_frost.png"));

        // =====================================================================
        // Archetype 2: SEKIEN (Wildfire Burn & Phoenix Rebirth) - 7
        // =====================================================================
        list.add(def("SparkStrike", HeroArchetype.SEKIEN, 1, 1,
                CardType.ATTACK, CardTarget.ENEMY, CardRarity.BASIC,
                6, 9, 0, 0, 2, 3, TerrainType.FLAME, 0, 0,
                Arrays.asList("flame", "wildfire"), "srsts/images/cards/spark_strike.png"));
        list.add(def("CinderSweep", HeroArchetype.SEKIEN, 1, 1,
                CardType.ATTACK, CardTarget.ENEMY, CardRarity.COMMON,
                5, 8, 0, 0, 2, 3, TerrainType.FLAME, 0, 0,
                Arrays.asList("flame", "wildfire"), "srsts/images/cards/cinder_sweep.png"));
        list.add(def("BlazingStarlance", HeroArchetype.SEKIEN, 1, 1,
                CardType.ATTACK, CardTarget.ENEMY, CardRarity.COMMON,
                8, 11, 0, 0, 2, 3, TerrainType.FLAME, 0, 0,
                Arrays.asList("flame", "wildfire"), "srsts/images/cards/blazing_starlance.png"));
        list.add(def("EmberReclaim", HeroArchetype.SEKIEN, 1, 0,
                CardType.SKILL, CardTarget.SELF, CardRarity.COMMON,
                0, 0, 5, 8, 2, 3, TerrainType.FLAME, 0, 0,
                Arrays.asList("flame", "wildfire"), "srsts/images/cards/ember_reclaim.png"));
        list.add(def("WildfireArc", HeroArchetype.SEKIEN, 2, 2,
                CardType.ATTACK, CardTarget.ALL_ENEMY, CardRarity.UNCOMMON,
                10, 14, 0, 0, 3, 4, TerrainType.FLAME, 0, 0,
                Arrays.asList("flame", "wildfire"), "srsts/images/cards/wildfire_arc.png"));
        list.add(def("FlameBladeDescent", HeroArchetype.SEKIEN, 2, 1,
                CardType.ATTACK, CardTarget.ENEMY, CardRarity.UNCOMMON,
                12, 16, 0, 0, 2, 3, TerrainType.FLAME, 0, 0,
                Arrays.asList("flame", "wildfire", "phoenix_ember"), "srsts/images/cards/flame_blade_descent.png"));
        list.add(def("PhoenixAscension", HeroArchetype.SEKIEN, 2, 1,
                CardType.POWER, CardTarget.SELF, CardRarity.RARE,
                0, 0, 0, 0, 4, 6, TerrainType.FLAME, 0, 0,
                Arrays.asList("flame", "wildfire", "phoenix_ember"), "srsts/images/cards/phoenix_ascension.png"));

        // =====================================================================
        // Archetype 3: SHADOW (Rift Displacement, Cliff-Drop & High-Ground) - 7
        // =====================================================================
        list.add(def("RiftShove", HeroArchetype.SHADOW, 1, 1,
                CardType.ATTACK, CardTarget.ENEMY, CardRarity.BASIC,
                5, 8, 0, 0, 1, 2, TerrainType.NONE, 1, 0,
                Arrays.asList("rift", "wall_slam", "briar_bind"), "srsts/images/cards/rift_shove.png"));
        list.add(def("GalePulseLeft", HeroArchetype.SHADOW, 1, 1,
                CardType.ATTACK, CardTarget.ENEMY, CardRarity.COMMON,
                5, 8, 0, 0, 1, 2, TerrainType.NONE, -1, 0,
                Arrays.asList("rift", "wall_slam", "briar_bind"), "srsts/images/cards/gale_pulse_left.png"));
        list.add(def("VantageLeap", HeroArchetype.SHADOW, 1, 0,
                CardType.SKILL, CardTarget.SELF, CardRarity.COMMON,
                0, 0, 5, 8, 2, 3, TerrainType.NONE, 0, 1,
                Arrays.asList("high_ground"), "srsts/images/cards/vantage_leap.png"));
        list.add(def("ShadowBlade", HeroArchetype.SHADOW, 1, 1,
                CardType.ATTACK, CardTarget.ENEMY, CardRarity.COMMON,
                8, 12, 0, 0, 1, 2, TerrainType.NONE, 0, 0,
                Arrays.asList("high_ground"), "srsts/images/cards/shadow_blade.png"));
        list.add(def("RiftRam", HeroArchetype.SHADOW, 2, 1,
                CardType.ATTACK, CardTarget.ENEMY, CardRarity.UNCOMMON,
                9, 12, 0, 0, 2, 3, TerrainType.WALL, 1, 0,
                Arrays.asList("wall", "rift", "wall_slam"), "srsts/images/cards/rift_ram.png"));
        list.add(def("AbyssalSnipe", HeroArchetype.SHADOW, 1, 1,
                CardType.ATTACK, CardTarget.ENEMY, CardRarity.UNCOMMON,
                7, 10, 0, 0, 1, 2, TerrainType.NONE, 1, -1,
                Arrays.asList("chasm", "rift", "high_ground"), "srsts/images/cards/abyssal_snipe.png"));
        list.add(def("AllShadowsAsOne", HeroArchetype.SHADOW, 2, 2,
                CardType.ATTACK, CardTarget.ALL_ENEMY, CardRarity.RARE,
                11, 15, 0, 0, 2, 3, TerrainType.NONE, 1, 0,
                Arrays.asList("rift", "wall_slam", "chasm"), "srsts/images/cards/all_shadows_as_one.png"));

        // =====================================================================
        // Archetype 4: AOIRO (Briar Root, Sustain & Thorn Bulwark) - 7
        // =====================================================================
        list.add(def("ThornSprout", HeroArchetype.AOIRO, 1, 1,
                CardType.SKILL, CardTarget.ENEMY, CardRarity.BASIC,
                0, 0, 4, 6, 2, 3, TerrainType.VINE, 0, 0,
                Arrays.asList("vine", "briar_bind"), "srsts/images/cards/thorn_sprout.png"));
        list.add(def("BriarSnare", HeroArchetype.AOIRO, 1, 1,
                CardType.SKILL, CardTarget.ENEMY, CardRarity.COMMON,
                0, 0, 5, 8, 3, 4, TerrainType.VINE, 0, 0,
                Arrays.asList("vine", "briar_bind"), "srsts/images/cards/briar_snare.png"));
        list.add(def("StoneBulwark", HeroArchetype.AOIRO, 1, 1,
                CardType.SKILL, CardTarget.ENEMY, CardRarity.COMMON,
                0, 0, 8, 11, 2, 3, TerrainType.WALL, 0, 0,
                Arrays.asList("wall", "wall_slam"), "srsts/images/cards/stone_bulwark.png"));
        list.add(def("VenomPierce", HeroArchetype.AOIRO, 1, 1,
                CardType.ATTACK, CardTarget.ENEMY, CardRarity.COMMON,
                6, 9, 0, 0, 4, 6, TerrainType.NONE, 0, 0,
                Arrays.asList("vine", "briar_bind"), "srsts/images/cards/venom_pierce.png"));
        list.add(def("ParasiticSpread", HeroArchetype.AOIRO, 1, 1,
                CardType.SKILL, CardTarget.ENEMY, CardRarity.UNCOMMON,
                0, 0, 4, 6, 2, 3, TerrainType.VINE, 0, 0,
                Arrays.asList("vine", "briar_bind"), "srsts/images/cards/parasitic_spread.png"));
        list.add(def("ThornBulwark", HeroArchetype.AOIRO, 1, 0,
                CardType.POWER, CardTarget.SELF, CardRarity.UNCOMMON,
                0, 0, 0, 0, 3, 5, TerrainType.VINE, 0, 0,
                Arrays.asList("vine", "briar_bind"), "srsts/images/cards/thorn_bulwark.png"));
        list.add(def("StarDevouringBramble", HeroArchetype.AOIRO, 2, 2,
                CardType.ATTACK, CardTarget.ALL_ENEMY, CardRarity.RARE,
                10, 14, 0, 0, 3, 5, TerrainType.VINE, 0, 0,
                Arrays.asList("vine", "briar_bind"), "srsts/images/cards/star_devouring_bramble.png"));

        // =====================================================================
        // Archetype 5: ASHEN (Ash Alchemy, Steam/Storm Catalyst & Convergence) - 8
        // =====================================================================
        list.add(def("AshCatalyst", HeroArchetype.ASHEN, 1, 0,
                CardType.SKILL, CardTarget.ENEMY, CardRarity.COMMON,
                0, 0, 4, 6, 2, 3, TerrainType.ASH, 0, 0,
                Arrays.asList("ash", "electrified_mist"), "srsts/images/cards/ash_catalyst.png"));
        list.add(def("StormConduit", HeroArchetype.ASHEN, 1, 1,
                CardType.ATTACK, CardTarget.ENEMY, CardRarity.COMMON,
                6, 9, 0, 0, 2, 3, TerrainType.STORM, 0, 0,
                Arrays.asList("storm", "electrified_mist"), "srsts/images/cards/storm_conduit.png"));
        list.add(def("MistVeil", HeroArchetype.ASHEN, 1, 1,
                CardType.SKILL, CardTarget.SELF, CardRarity.UNCOMMON,
                0, 0, 8, 11, 2, 3, TerrainType.FROST, 0, 0,
                Arrays.asList("steam_meltdown", "flame", "frost"), "srsts/images/cards/mist_veil.png"));
        list.add(def("CinderMistAlchemy", HeroArchetype.ASHEN, 1, 1,
                CardType.SKILL, CardTarget.ALL_ENEMY, CardRarity.UNCOMMON,
                0, 0, 6, 9, 2, 3, TerrainType.ASH, 0, 0,
                Arrays.asList("steam_meltdown", "ash", "electrified_mist"), "srsts/images/cards/cinder_mist_alchemy.png"));
        list.add(def("TempestArc", HeroArchetype.ASHEN, 2, 1,
                CardType.ATTACK, CardTarget.ALL_ENEMY, CardRarity.UNCOMMON,
                9, 12, 0, 0, 3, 4, TerrainType.STORM, 0, 0,
                Arrays.asList("storm", "electrified_mist"), "srsts/images/cards/tempest_arc.png"));
        list.add(def("SolarCataclysm", HeroArchetype.ASHEN, 2, 2,
                CardType.ATTACK, CardTarget.ALL_ENEMY, CardRarity.RARE,
                12, 16, 0, 0, 3, 4, TerrainType.FLAME, 0, 0,
                Arrays.asList("flame", "vine", "wildfire"), "srsts/images/cards/solar_cataclysm.png"));
        list.add(def("ShatteredConvergence", HeroArchetype.ASHEN, 3, 2,
                CardType.SKILL, CardTarget.ALL_ENEMY, CardRarity.RARE,
                0, 0, 12, 16, 3, 4, TerrainType.WALL, 1, 0,
                Arrays.asList("wall", "flame", "frost", "rift"), "srsts/images/cards/shattered_convergence.png"));
        list.add(def("WorldTreeSanctuary", HeroArchetype.ASHEN, 2, 1,
                CardType.POWER, CardTarget.SELF, CardRarity.RARE,
                0, 0, 0, 0, 4, 6, TerrainType.NONE, 0, 1,
                Arrays.asList("high_ground", "wildfire", "permafrost_shatter"), "srsts/images/cards/world_tree_sanctuary.png"));

        ALL_CARDS = Collections.unmodifiableList(list);
        Map<String, CardDefinition> byId = new LinkedHashMap<String, CardDefinition>();
        for (CardDefinition card : list) {
            byId.put(card.getId(), card);
        }
        CARDS_BY_ID = Collections.unmodifiableMap(byId);
    }

    private SrCardCatalog() {
    }

    private static CardDefinition def(String key,
                                      HeroArchetype archetype,
                                      int cost,
                                      int upgradedCost,
                                      CardType type,
                                      CardTarget target,
                                      CardRarity rarity,
                                      int baseDamage,
                                      int upgradedDamage,
                                      int baseBlock,
                                      int upgradedBlock,
                                      int baseMagic,
                                      int upgradedMagic,
                                      TerrainType terrainType,
                                      int pushDirection,
                                      int elevationDelta,
                                      List<String> keywords,
                                      String imagePath) {
        return new CardDefinition(key, archetype, cost, upgradedCost, type, target, rarity,
                baseDamage, upgradedDamage, baseBlock, upgradedBlock, baseMagic, upgradedMagic,
                terrainType, pushDirection, elevationDelta, keywords, imagePath);
    }

    public static List<CardDefinition> allCards() {
        return ALL_CARDS;
    }

    public static CardDefinition getCard(String id) {
        CardDefinition def = CARDS_BY_ID.get(id);
        if (def == null) {
            throw new IllegalArgumentException("Unknown card id: " + id);
        }
        return def;
    }

    public static CardDefinition getByKey(String key) {
        return getCard(MOD_ID + ":" + key);
    }

    public static boolean contains(String id) {
        return id != null && CARDS_BY_ID.containsKey(id);
    }

    public static List<CardDefinition> cardsForArchetype(HeroArchetype archetype) {
        List<CardDefinition> out = new ArrayList<CardDefinition>();
        for (CardDefinition def : ALL_CARDS) {
            if (def.getArchetype() == archetype) {
                out.add(def);
            }
        }
        return Collections.unmodifiableList(out);
    }

    public static List<String> starterDeckIds() {
        return Arrays.asList(
                MOD_ID + ":SparkStrike",
                MOD_ID + ":SparkStrike",
                MOD_ID + ":FrostWard",
                MOD_ID + ":FrostWard",
                MOD_ID + ":RiftShove",
                MOD_ID + ":ThornSprout"
        );
    }
}
