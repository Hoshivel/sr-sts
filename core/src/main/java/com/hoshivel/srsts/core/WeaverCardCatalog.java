package com.hoshivel.srsts.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pure Java 8 catalog containing all 16 Shattered Realms: Terrain Weaver cards.
 */
public final class WeaverCardCatalog {
    public static final String MOD_ID = "sr_sts";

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
     * Immutable specification for a single card and its upgraded values.
     */
    public static final class CardDefinition {
        private final String id;
        private final String key;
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
        private final TerrainStripEngine.TerrainType terrainType;
        private final int pushDirection;
        private final List<String> keywords;
        private final String imagePath;

        CardDefinition(String key,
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
                       TerrainStripEngine.TerrainType terrainType,
                       int pushDirection,
                       List<String> keywords,
                       String imagePath) {
            this.id = MOD_ID + ":" + key;
            this.key = key;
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
            this.terrainType = terrainType == null ? TerrainStripEngine.TerrainType.NONE : terrainType;
            this.pushDirection = pushDirection;
            this.keywords = Collections.unmodifiableList(new ArrayList<String>(keywords));
            this.imagePath = imagePath;
        }

        public String getId() {
            return id;
        }

        public String getKey() {
            return key;
        }

        public int getCost() {
            return cost;
        }

        public int getUpgradedCost() {
            return upgradedCost;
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

        public int getBaseBlock() {
            return baseBlock;
        }

        public int getUpgradedBlock() {
            return upgradedBlock;
        }

        public int getBaseMagic() {
            return baseMagic;
        }

        public int getUpgradedMagic() {
            return upgradedMagic;
        }

        public TerrainStripEngine.TerrainType getTerrainType() {
            return terrainType;
        }

        public int getPushDirection() {
            return pushDirection;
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
        List<CardDefinition> list = new ArrayList<CardDefinition>(16);
        // BASIC (4 starter cards)
        list.add(def("SparkStrike", 1, 1, CardType.ATTACK, CardTarget.ENEMY, CardRarity.BASIC,
                6, 9, 0, 0, 2, 3, TerrainStripEngine.TerrainType.FLAME, 0,
                Arrays.asList("flame", "wildfire"), "srsts/images/cards/spark_strike.png"));
        list.add(def("FrostWard", 1, 1, CardType.SKILL, CardTarget.SELF, CardRarity.BASIC,
                0, 0, 5, 8, 2, 3, TerrainStripEngine.TerrainType.FROST, 0,
                Arrays.asList("frost", "steam"), "srsts/images/cards/frost_ward.png"));
        list.add(def("RiftShove", 1, 1, CardType.ATTACK, CardTarget.ENEMY, CardRarity.BASIC,
                4, 7, 0, 0, 1, 2, TerrainStripEngine.TerrainType.NONE, 1,
                Arrays.asList("rift", "wall"), "srsts/images/cards/rift_shove.png"));
        list.add(def("ThornSprout", 1, 1, CardType.SKILL, CardTarget.ENEMY, CardRarity.BASIC,
                0, 0, 3, 5, 2, 3, TerrainStripEngine.TerrainType.VINE, 0,
                Arrays.asList("vine", "detonation"), "srsts/images/cards/thorn_sprout.png"));

        // COMMON (5 cards)
        list.add(def("CinderSweep", 1, 1, CardType.ATTACK, CardTarget.ALL_ENEMY, CardRarity.COMMON,
                5, 8, 0, 0, 2, 3, TerrainStripEngine.TerrainType.FLAME, 0,
                Arrays.asList("flame", "wildfire"), "srsts/images/cards/cinder_sweep.png"));
        list.add(def("GlacialLance", 1, 1, CardType.ATTACK, CardTarget.ENEMY, CardRarity.COMMON,
                7, 10, 0, 0, 2, 3, TerrainStripEngine.TerrainType.FROST, 0,
                Arrays.asList("frost", "shatter"), "srsts/images/cards/glacial_lance.png"));
        list.add(def("StoneBulwark", 1, 1, CardType.SKILL, CardTarget.SELF, CardRarity.COMMON,
                0, 0, 7, 10, 2, 3, TerrainStripEngine.TerrainType.WALL, 0,
                Arrays.asList("wall", "rift"), "srsts/images/cards/stone_bulwark.png"));
        list.add(def("GalePulseLeft", 1, 1, CardType.ATTACK, CardTarget.ENEMY, CardRarity.COMMON,
                5, 8, 0, 0, 1, 2, TerrainStripEngine.TerrainType.NONE, -1,
                Arrays.asList("rift", "wall"), "srsts/images/cards/gale_pulse_left.png"));
        list.add(def("BriarSnare", 1, 1, CardType.SKILL, CardTarget.ENEMY, CardRarity.COMMON,
                0, 0, 4, 6, 2, 3, TerrainStripEngine.TerrainType.VINE, 0,
                Arrays.asList("vine", "detonation"), "srsts/images/cards/briar_snare.png"));

        // UNCOMMON (4 cards)
        list.add(def("WildfireArc", 2, 2, CardType.ATTACK, CardTarget.ALL_ENEMY, CardRarity.UNCOMMON,
                10, 14, 0, 0, 2, 3, TerrainStripEngine.TerrainType.FLAME, 0,
                Arrays.asList("flame", "wildfire"), "srsts/images/cards/wildfire_arc.png"));
        list.add(def("MistVeil", 1, 1, CardType.SKILL, CardTarget.SELF, CardRarity.UNCOMMON,
                0, 0, 8, 11, 2, 3, TerrainStripEngine.TerrainType.FROST, 0,
                Arrays.asList("steam", "frost", "flame"), "srsts/images/cards/mist_veil.png"));
        list.add(def("RiftRam", 2, 1, CardType.ATTACK, CardTarget.ENEMY, CardRarity.UNCOMMON,
                9, 12, 0, 0, 2, 3, TerrainStripEngine.TerrainType.WALL, 1,
                Arrays.asList("wall", "rift"), "srsts/images/cards/rift_ram.png"));
        list.add(def("ShatterSpike", 1, 1, CardType.ATTACK, CardTarget.ENEMY, CardRarity.UNCOMMON,
                6, 9, 0, 0, 8, 12, TerrainStripEngine.TerrainType.FROST, 0,
                Arrays.asList("frost", "shatter"), "srsts/images/cards/shatter_spike.png"));

        // RARE (3 cards)
        list.add(def("SolarCataclysm", 2, 2, CardType.ATTACK, CardTarget.ALL_ENEMY, CardRarity.RARE,
                12, 16, 0, 0, 3, 4, TerrainStripEngine.TerrainType.FLAME, 0,
                Arrays.asList("flame", "vine", "detonation"), "srsts/images/cards/solar_cataclysm.png"));
        list.add(def("PermafrostCore", 2, 1, CardType.POWER, CardTarget.SELF, CardRarity.RARE,
                0, 0, 0, 0, 4, 6, TerrainStripEngine.TerrainType.FROST, 0,
                Arrays.asList("frost", "shatter"), "srsts/images/cards/permafrost_core.png"));
        list.add(def("ShatteredConvergence", 3, 2, CardType.SKILL, CardTarget.ALL_ENEMY, CardRarity.RARE,
                0, 0, 10, 14, 2, 3, TerrainStripEngine.TerrainType.WALL, 1,
                Arrays.asList("wall", "flame", "rift"), "srsts/images/cards/shattered_convergence.png"));

        ALL_CARDS = Collections.unmodifiableList(list);
        Map<String, CardDefinition> byId = new LinkedHashMap<String, CardDefinition>();
        for (CardDefinition card : list) {
            byId.put(card.getId(), card);
        }
        CARDS_BY_ID = Collections.unmodifiableMap(byId);
    }

    private WeaverCardCatalog() {
    }

    private static CardDefinition def(String key,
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
                                      TerrainStripEngine.TerrainType terrainType,
                                      int pushDirection,
                                      List<String> keywords,
                                      String imagePath) {
        return new CardDefinition(key, cost, upgradedCost, type, target, rarity,
                baseDamage, upgradedDamage, baseBlock, upgradedBlock, baseMagic, upgradedMagic,
                terrainType, pushDirection, keywords, imagePath);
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
