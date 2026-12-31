package com.hoshivel.srsts.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Value types, constants, and preview structures for the 5-zone Shattered Realms
 * elemental terrain reaction system.
 */
public final class TerrainReactions {
    public static final int ELEVATION_CHASM = -1;
    public static final int ELEVATION_LOW = 0;
    public static final int ELEVATION_HIGH = 1;

    public static final int HIGH_GROUND_NUMERATOR = 5;
    public static final int HIGH_GROUND_DENOMINATOR = 4;

    public static final int FREEZE_STACK_THRESHOLD = 3;
    public static final int BASE_WILDFIRE_DETONATION_DAMAGE = 10;
    public static final int BASE_WILDFIRE_SPREAD_DAMAGE = 5;
    public static final int BASE_STEAM_MELTDOWN_DAMAGE = 4;
    public static final int BASE_STEAM_VEIL_TURNS = 2;
    public static final int BASE_STEAM_VULNERABLE_TURNS = 2;
    public static final int BASE_STEAM_WEAK_TURNS = 1;
    public static final int BASE_PERMAFROST_SHATTER_DAMAGE = 14;
    public static final int BASE_BRIAR_BIND_DAMAGE = 8;
    public static final int BASE_BRIAR_ROOT_TURNS = 2;
    public static final int BASE_BRIAR_BLEED_STACKS = 4;
    public static final int BASE_WALL_SLAM_DAMAGE = 10;
    public static final int BASE_WALL_SLAM_VULNERABLE_TURNS = 2;
    public static final int BASE_WALL_SLAM_STUN_TURNS = 1;
    public static final int BASE_CLIFF_DROP_DAMAGE = 12;
    public static final int BASE_ELECTRIFIED_MIST_DAMAGE = 9;
    public static final int BASE_WILDFIRE_TICK_DAMAGE = 3;
    public static final int BASE_BRIAR_BLEED_TICK_DAMAGE = 2;

    /**
     * Elemental or structural terrain occupying a tactical zone.
     */
    public enum TerrainType {
        NONE,
        FLAME,
        FROST,
        VINE,
        WALL,
        ASH,
        STORM
    }

    /**
     * Six canonical elemental and positional terrain reactions.
     */
    public enum ReactionType {
        /** Flame + Vine AoE detonation and spread across adjacent zones. */
        WILDFIRE,
        /** Flame + Frost collision creating a Steam Veil and inflicting Vulnerable/Weak. */
        STEAM_MELTDOWN,
        /** 3-stack Frost triggering Freeze and high-damage Permafrost Shatter burst. */
        PERMAFROST_SHATTER,
        /** Rift displacement into a Vine zone triggering Root and Briar Bleed. */
        BRIAR_BIND,
        /** Rift displacement into a Wall or Edge triggering Stun and heavy bonus damage. */
        WALL_SLAM,
        /** Storm or Ash meeting Steam or Frost, arcing lightning across connected zones. */
        ELECTRIFIED_MIST
    }

    /**
     * Immutable log entry describing a single triggered elemental reaction.
     *
     * <p>Tracks both {@code perTargetDamage} (single-target reaction power for game-engine
     * DamageAction mirroring) and {@code damageDealt} (summed actual HP loss in core simulation)
     * so multi-enemy zones never multiply reaction damage across targets.
     */
    public static final class ReactionEvent {
        private final ReactionType reaction;
        private final int sourceZone;
        private final int targetZone;
        private final String targetEnemyId;
        private final int perTargetDamage;
        private final int damageDealt;
        private final int blockGained;
        private final String note;

        public ReactionEvent(ReactionType reaction,
                             int sourceZone,
                             int targetZone,
                             String targetEnemyId,
                             int perTargetDamage,
                             int damageDealt,
                             int blockGained,
                             String note) {
            this.reaction = reaction;
            this.sourceZone = sourceZone;
            this.targetZone = targetZone;
            this.targetEnemyId = targetEnemyId;
            this.perTargetDamage = perTargetDamage;
            this.damageDealt = damageDealt;
            this.blockGained = blockGained;
            this.note = note == null ? "" : note;
        }

        public ReactionType getReaction() {
            return reaction;
        }

        public int getSourceZone() {
            return sourceZone;
        }

        public int getTargetZone() {
            return targetZone;
        }

        public int getZone() {
            return targetZone;
        }

        public String getTargetEnemyId() {
            return targetEnemyId;
        }

        /**
         * Returns the un-summed per-target reaction damage power for mirroring onto each
         * affected monster in Slay the Spire.
         */
        public int getPerTargetDamage() {
            return perTargetDamage;
        }

        /**
         * Returns total actual HP loss inflicted across all targets in the core simulation.
         */
        public int getDamageDealt() {
            return damageDealt;
        }

        public int getBlockGained() {
            return blockGained;
        }

        public String getNote() {
            return note;
        }

        @Override
        public String toString() {
            return reaction.name() + "@Z" + sourceZone + "->Z" + targetZone
                    + (targetEnemyId != null ? "(" + targetEnemyId + ")" : "")
                    + "[per=" + perTargetDamage
                    + ",dmg=" + damageDealt
                    + (blockGained > 0 ? ",blk=" + blockGained : "")
                    + (note.length() > 0 ? "," + note : "") + "]";
        }
    }

    /**
     * Directed visual arc connecting two tactical zones during a reaction chain preview.
     */
    public static final class ChainArc {
        private final int fromZone;
        private final int toZone;
        private final ReactionType reaction;
        private final int projectedDamage;

        public ChainArc(int fromZone, int toZone, ReactionType reaction, int projectedDamage) {
            this.fromZone = fromZone;
            this.toZone = toZone;
            this.reaction = reaction;
            this.projectedDamage = projectedDamage;
        }

        public int getFromZone() {
            return fromZone;
        }

        public int getToZone() {
            return toZone;
        }

        public ReactionType getReaction() {
            return reaction;
        }

        public int getProjectedDamage() {
            return projectedDamage;
        }
    }

    /**
     * Immutable live preview returned before the player drops a card onto the 5-zone battlefield.
     */
    public static final class ReactionPreview {
        private final List<ReactionEvent> projectedReactions;
        private final List<ChainArc> chainArcs;
        private final Map<String, Integer> enemyDamageDeltas;
        private final int totalProjectedDamage;
        private final int projectedBlockGain;
        private final List<Integer> affectedZones;
        private final boolean highGroundActive;
        private final int cliffDropDamage;
        private final boolean anyEnemyLethal;
        private final boolean allEnemiesLethal;

        public ReactionPreview(List<ReactionEvent> projectedReactions,
                               List<ChainArc> chainArcs,
                               Map<String, Integer> enemyDamageDeltas,
                               int totalProjectedDamage,
                               int projectedBlockGain,
                               List<Integer> affectedZones,
                               boolean highGroundActive,
                               int cliffDropDamage,
                               boolean anyEnemyLethal,
                               boolean allEnemiesLethal) {
            this.projectedReactions = Collections.unmodifiableList(new ArrayList<ReactionEvent>(projectedReactions));
            this.chainArcs = Collections.unmodifiableList(new ArrayList<ChainArc>(chainArcs));
            this.enemyDamageDeltas = Collections.unmodifiableMap(new LinkedHashMap<String, Integer>(enemyDamageDeltas));
            this.totalProjectedDamage = totalProjectedDamage;
            this.projectedBlockGain = projectedBlockGain;
            this.affectedZones = Collections.unmodifiableList(new ArrayList<Integer>(affectedZones));
            this.highGroundActive = highGroundActive;
            this.cliffDropDamage = cliffDropDamage;
            this.anyEnemyLethal = anyEnemyLethal;
            this.allEnemiesLethal = allEnemiesLethal;
        }

        public List<ReactionEvent> getProjectedReactions() {
            return projectedReactions;
        }

        public List<ChainArc> getChainArcs() {
            return chainArcs;
        }

        public Map<String, Integer> getEnemyDamageDeltas() {
            return enemyDamageDeltas;
        }

        public int getTotalProjectedDamage() {
            return totalProjectedDamage;
        }

        public int getProjectedBlockGain() {
            return projectedBlockGain;
        }

        public List<Integer> getAffectedZones() {
            return affectedZones;
        }

        public boolean isHighGroundActive() {
            return highGroundActive;
        }

        public int getCliffDropDamage() {
            return cliffDropDamage;
        }

        public boolean isAnyEnemyLethal() {
            return anyEnemyLethal;
        }

        public boolean isAllEnemiesLethal() {
            return allEnemiesLethal;
        }
    }

    /**
     * Immutable log entry describing per-turn Wildfire burn or Briar bleed tick damage.
     */
    public static final class TurnTickEvent {
        private final String enemyId;
        private final int zone;
        private final int damageDealt;
        private final String source;

        public TurnTickEvent(String enemyId, int zone, int damageDealt, String source) {
            this.enemyId = enemyId;
            this.zone = zone;
            this.damageDealt = damageDealt;
            this.source = source;
        }

        public String getEnemyId() {
            return enemyId;
        }

        public int getZone() {
            return zone;
        }

        public int getDamageDealt() {
            return damageDealt;
        }

        public String getSource() {
            return source;
        }

        public boolean isWildfire() {
            return "WILDFIRE".equals(source);
        }

        public boolean isBriarBleed() {
            return "BRIAR_BLEED".equals(source);
        }
    }

    private TerrainReactions() {
    }

    /**
     * Applies High-Ground (+25% integer-scaled) amplification to base attack damage.
     *
     * @param baseDamage unamplified attack damage
     * @return amplified damage (floor of 125%)
     */
    public static int applyHighGroundBonus(int baseDamage) {
        if (baseDamage <= 0) {
            return 0;
        }
        return (baseDamage * HIGH_GROUND_NUMERATOR) / HIGH_GROUND_DENOMINATOR;
    }

    /**
     * Clamps a zone elevation value to the legal range [-1, 1].
     *
     * @param elevation candidate elevation
     * @return clamped elevation in {-1, 0, 1}
     */
    public static int clampElevation(int elevation) {
        if (elevation < ELEVATION_CHASM) {
            return ELEVATION_CHASM;
        }
        if (elevation > ELEVATION_HIGH) {
            return ELEVATION_HIGH;
        }
        return elevation;
    }
}
