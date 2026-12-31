package com.hoshivel.srsts.core;

import com.hoshivel.srsts.core.TerrainReactions.ReactionEvent;
import com.hoshivel.srsts.core.TerrainReactions.TerrainType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pure Java 8 catalog of the 3 Shattered Realms elemental potions and deterministic execution logic.
 */
public final class SrPotionCatalog {
    public static final String MOD_ID = "sr_sts";

    public static final String FROSTBITE_DRAUGHT_ID = MOD_ID + ":FrostbiteDraught";
    public static final String WILDFIRE_FLASK_ID = MOD_ID + ":WildfireFlask";
    public static final String RIFT_SHIFT_TONIC_ID = MOD_ID + ":RiftShiftTonic";

    public enum PotionRarity {
        COMMON,
        UNCOMMON,
        RARE
    }

    /**
     * Immutable specification for an elemental potion.
     */
    public static final class PotionDefinition {
        private final String id;
        private final String key;
        private final PotionRarity rarity;
        private final boolean targetRequired;
        private final int basePotency;
        private final String imagePath;

        PotionDefinition(String key,
                         PotionRarity rarity,
                         boolean targetRequired,
                         int basePotency,
                         String imageSlug) {
            this.id = MOD_ID + ":" + key;
            this.key = key;
            this.rarity = rarity;
            this.targetRequired = targetRequired;
            this.basePotency = basePotency;
            this.imagePath = "srsts/images/potions/" + imageSlug + ".png";
        }

        public String getId() {
            return id;
        }

        public String getKey() {
            return key;
        }

        public PotionRarity getRarity() {
            return rarity;
        }

        public boolean isTargetRequired() {
            return targetRequired;
        }

        public int getBasePotency() {
            return basePotency;
        }

        public String getImagePath() {
            return imagePath;
        }
    }

    private static final List<PotionDefinition> ALL_POTIONS;
    private static final Map<String, PotionDefinition> POTIONS_BY_ID;

    static {
        List<PotionDefinition> list = new ArrayList<PotionDefinition>(3);
        list.add(new PotionDefinition("FrostbiteDraught", PotionRarity.UNCOMMON, true, 3, "frostbite_draught"));
        list.add(new PotionDefinition("WildfireFlask", PotionRarity.COMMON, false, 2, "wildfire_flask"));
        list.add(new PotionDefinition("RiftShiftTonic", PotionRarity.UNCOMMON, true, 2, "rift_shift_tonic"));

        ALL_POTIONS = Collections.unmodifiableList(list);
        Map<String, PotionDefinition> byId = new LinkedHashMap<String, PotionDefinition>();
        for (PotionDefinition p : list) {
            byId.put(p.getId(), p);
        }
        POTIONS_BY_ID = Collections.unmodifiableMap(byId);
    }

    private SrPotionCatalog() {
    }

    public static List<PotionDefinition> allPotions() {
        return ALL_POTIONS;
    }

    public static PotionDefinition getPotion(String id) {
        PotionDefinition def = POTIONS_BY_ID.get(id);
        if (def == null) {
            throw new IllegalArgumentException("Unknown potion id: " + id);
        }
        return def;
    }

    public static boolean contains(String id) {
        return id != null && POTIONS_BY_ID.containsKey(id);
    }

    /**
     * Executes an elemental potion deterministically on a {@link TerrainBattlefield}.
     *
     * @param potionId potion identifier
     * @param battlefield active battlefield
     * @param targetEnemyId optional enemy target ID
     * @param targetZone target zone (0..4)
     * @param potency effective potency (doubled by Sacred Bark in StS)
     * @return list of triggered reaction events
     */
    public static List<ReactionEvent> applyPotion(String potionId,
                                                  TerrainBattlefield battlefield,
                                                  String targetEnemyId,
                                                  int targetZone,
                                                  int potency) {
        if (battlefield == null) {
            throw new IllegalArgumentException("TerrainBattlefield must not be null");
        }
        getPotion(potionId);
        TerrainBattlefield.validateZone(targetZone);
        battlefield.clearActionCounters();
        int eff = Math.max(1, potency);
        List<ReactionEvent> triggered = new ArrayList<ReactionEvent>();

        if (FROSTBITE_DRAUGHT_ID.equals(potionId)) {
            triggered.addAll(battlefield.applyFrost(targetZone, 0, 2, eff));
        } else if (WILDFIRE_FLASK_ID.equals(potionId)) {
            int start = Math.max(0, targetZone - 1);
            int end = Math.min(TerrainBattlefield.FAR_RIGHT_ZONE, targetZone + 1);
            for (int z = start; z <= end; z++) {
                triggered.addAll(battlefield.applyTerrain(z, TerrainType.VINE, 1));
                triggered.addAll(battlefield.applyFlame(z, 0, eff));
            }
        } else if (RIFT_SHIFT_TONIC_ID.equals(potionId)) {
            int wallZone = Math.min(TerrainBattlefield.FAR_RIGHT_ZONE, targetZone + 1);
            if (wallZone != targetZone) {
                triggered.addAll(battlefield.applyTerrain(wallZone, TerrainType.WALL, 2));
            }
            if (targetEnemyId != null && battlefield.getEnemy(targetEnemyId) != null) {
                triggered.addAll(battlefield.pushEnemy(targetEnemyId, 1, eff));
            }
        }

        return triggered;
    }
}
