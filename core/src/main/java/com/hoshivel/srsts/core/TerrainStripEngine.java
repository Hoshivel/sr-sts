package com.hoshivel.srsts.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Deterministic 3-zone elemental terrain strip engine for Shattered Realms: Terrain Weaver.
 *
 * <p>Zones are indexed from left to right: {@code 0} (Left), {@code 1} (Center), {@code 2} (Right).
 * Supports five terrain states ({@link TerrainType}) and six elemental/positional reactions
 * ({@link ReactionType}).
 */
public class TerrainStripEngine {
    public static final int ZONE_COUNT = 3;
    public static final int LEFT_ZONE = 0;
    public static final int CENTER_ZONE = 1;
    public static final int RIGHT_ZONE = 2;

    public static final int FREEZE_STACK_THRESHOLD = 2;
    public static final int BASE_VINE_DETONATION_DAMAGE = 10;
    public static final int BASE_WILDFIRE_SPREAD_DAMAGE = 4;
    public static final int BASE_FROST_SHATTER_DAMAGE = 8;
    public static final int BASE_RIFT_WALL_SLAM_DAMAGE = 6;
    public static final int BASE_RIFT_EDGE_FALL_DAMAGE = 6;
    public static final int BASE_STEAM_TURNS = 2;
    public static final int BASE_STEAM_WEAK_TURNS = 2;
    public static final int BASE_WALL_SLAM_VULNERABLE_TURNS = 2;
    public static final int BURN_TICK_DAMAGE = 3;
    public static final int VINE_TICK_DAMAGE = 2;

    /**
     * Elemental or structural terrain occupying a zone.
     */
    public enum TerrainType {
        NONE,
        FLAME,
        FROST,
        WALL,
        VINE
    }

    /**
     * Six supported terrain and displacement reactions.
     */
    public enum ReactionType {
        WILDFIRE_SPREAD,
        VINE_BURN_DETONATION,
        FROST_FREEZE_SHATTER,
        STEAM_CLOUD,
        RIFT_WALL_SLAM,
        RIFT_EDGE_FALL
    }

    /**
     * Mutable state of a single zone slot on the 3-zone strip.
     */
    public static final class ZoneState {
        private final int index;
        private TerrainType terrain;
        private int duration;
        private int steamTurns;

        ZoneState(int index) {
            this.index = index;
            this.terrain = TerrainType.NONE;
            this.duration = 0;
            this.steamTurns = 0;
        }

        public int getIndex() {
            return index;
        }

        public TerrainType getTerrain() {
            return terrain;
        }

        public int getDuration() {
            return duration;
        }

        public int getSteamTurns() {
            return steamTurns;
        }

        public boolean hasSteam() {
            return steamTurns > 0;
        }

        void clearTerrain() {
            this.terrain = TerrainType.NONE;
            this.duration = 0;
        }

        void setTerrain(TerrainType type, int turns) {
            if (type == TerrainType.NONE || turns <= 0) {
                clearTerrain();
            } else {
                this.terrain = type;
                this.duration = turns;
            }
        }
    }

    /**
     * Tracked enemy state positioned on a strip zone.
     */
    public static final class EnemyState {
        private final String id;
        private final String name;
        private final int maxHp;
        private int hp;
        private int block;
        private int zone;
        private int frostStacks;
        private boolean frozen;
        private int burningTurns;
        private int vineTurns;
        private int vulnerableTurns;
        private int weakTurns;

        EnemyState(String id, String name, int maxHp, int zone) {
            this.id = id;
            this.name = name;
            this.maxHp = maxHp;
            this.hp = maxHp;
            this.block = 0;
            this.zone = zone;
        }

        public String getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public int getMaxHp() {
            return maxHp;
        }

        public int getHp() {
            return hp;
        }

        public int getBlock() {
            return block;
        }

        public int getZone() {
            return zone;
        }

        public int getFrostStacks() {
            return frostStacks;
        }

        public boolean isFrozen() {
            return frozen;
        }

        public int getBurningTurns() {
            return burningTurns;
        }

        public int getVineTurns() {
            return vineTurns;
        }

        public int getVulnerableTurns() {
            return vulnerableTurns;
        }

        public int getWeakTurns() {
            return weakTurns;
        }

        public boolean isAlive() {
            return hp > 0;
        }

        public void addBlock(int amount) {
            if (amount > 0) {
                this.block += amount;
            }
        }

        public void clearBlock() {
            this.block = 0;
        }

        public void applyBurning(int turns) {
            if (turns > this.burningTurns) {
                this.burningTurns = turns;
            }
        }

        public void applyVine(int turns) {
            if (turns > this.vineTurns) {
                this.vineTurns = turns;
            }
        }

        public void applyVulnerable(int turns) {
            if (turns > 0) {
                this.vulnerableTurns += turns;
            }
        }

        public void applyWeak(int turns) {
            if (turns > 0) {
                this.weakTurns += turns;
            }
        }
    }

    /**
     * Additive reaction modifiers supplied by relics or powers.
     */
    public static final class ModifierState {
        private int cinderBonusDamage;
        private int frostShatterBonus;
        private int steamBlockGain;
        private int riftBonusDamage;

        public int getCinderBonusDamage() {
            return cinderBonusDamage;
        }

        public int getFrostShatterBonus() {
            return frostShatterBonus;
        }

        public int getSteamBlockGain() {
            return steamBlockGain;
        }

        public int getRiftBonusDamage() {
            return riftBonusDamage;
        }

        public void addCinderBonusDamage(int delta) {
            this.cinderBonusDamage += delta;
        }

        public void addFrostShatterBonus(int delta) {
            this.frostShatterBonus += delta;
        }

        public void addSteamBlockGain(int delta) {
            this.steamBlockGain += delta;
        }

        public void addRiftBonusDamage(int delta) {
            this.riftBonusDamage += delta;
        }

        public void reset() {
            this.cinderBonusDamage = 0;
            this.frostShatterBonus = 0;
            this.steamBlockGain = 0;
            this.riftBonusDamage = 0;
        }
    }

    /**
     * Immutable log entry describing a triggered reaction.
     */
    public static final class ReactionEvent {
        private final ReactionType reaction;
        private final int zone;
        private final String sourceEnemyId;
        private final int damageDealt;
        private final String note;

        public ReactionEvent(ReactionType reaction, int zone, String sourceEnemyId,
                             int damageDealt, String note) {
            this.reaction = reaction;
            this.zone = zone;
            this.sourceEnemyId = sourceEnemyId;
            this.damageDealt = damageDealt;
            this.note = note == null ? "" : note;
        }

        public ReactionType getReaction() {
            return reaction;
        }

        public int getZone() {
            return zone;
        }

        public String getSourceEnemyId() {
            return sourceEnemyId;
        }

        public int getDamageDealt() {
            return damageDealt;
        }

        public String getNote() {
            return note;
        }

        @Override
        public String toString() {
            return reaction.name() + "@Z" + zone
                    + (sourceEnemyId != null ? "(" + sourceEnemyId + ")" : "")
                    + "[dmg=" + damageDealt
                    + (note.length() > 0 ? "," + note : "") + "]";
        }
    }

    /**
     * Immutable log entry describing per-turn Burn or Vine damage inflicted on an enemy.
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

        public boolean isBurn() {
            return "BURN".equals(source);
        }
    }

    private final ZoneState[] zones;
    private final Map<String, EnemyState> enemies;
    private final List<ReactionEvent> reactionLog;
    private final ModifierState modifiers;
    private int lastSteamBlockBonus;

    public TerrainStripEngine() {
        this.zones = new ZoneState[ZONE_COUNT];
        for (int i = 0; i < ZONE_COUNT; i++) {
            this.zones[i] = new ZoneState(i);
        }
        this.enemies = new LinkedHashMap<String, EnemyState>();
        this.reactionLog = new ArrayList<ReactionEvent>();
        this.modifiers = new ModifierState();
        this.lastSteamBlockBonus = 0;
    }

    public static void validateZone(int zone) {
        if (zone < 0 || zone >= ZONE_COUNT) {
            throw new IllegalArgumentException("Zone index out of range [0, 2]: " + zone);
        }
    }

    private static void validateDuration(int duration) {
        if (duration < 0) {
            throw new IllegalArgumentException("Duration must not be negative: " + duration);
        }
    }

    private static void validateEnemyId(String enemyId) {
        if (enemyId == null || enemyId.trim().length() == 0) {
            throw new IllegalArgumentException("Enemy id must not be null or empty");
        }
    }

    /**
     * Clears all zones, enemies, modifiers, and reaction logs.
     */
    public void reset() {
        for (int i = 0; i < ZONE_COUNT; i++) {
            zones[i].clearTerrain();
            zones[i].steamTurns = 0;
        }
        enemies.clear();
        reactionLog.clear();
        modifiers.reset();
        lastSteamBlockBonus = 0;
    }

    public ModifierState getModifiers() {
        return modifiers;
    }

    public int getLastSteamBlockBonus() {
        return lastSteamBlockBonus;
    }

    public ZoneState getZone(int zone) {
        validateZone(zone);
        return zones[zone];
    }

    public EnemyState addEnemy(String id, String name, int maxHp, int zone) {
        validateEnemyId(id);
        validateZone(zone);
        if (maxHp <= 0) {
            throw new IllegalArgumentException("Enemy maxHp must be positive: " + maxHp);
        }
        String displayName = (name == null || name.trim().length() == 0) ? id : name;
        EnemyState enemy = new EnemyState(id, displayName, maxHp, zone);
        enemies.put(id, enemy);
        if (zones[zone].getTerrain() == TerrainType.VINE) {
            enemy.applyVine(Math.max(1, zones[zone].getDuration()));
        }
        return enemy;
    }

    public void removeEnemy(String id) {
        validateEnemyId(id);
        enemies.remove(id);
    }

    public EnemyState getEnemy(String id) {
        validateEnemyId(id);
        return enemies.get(id);
    }

    public EnemyState requireEnemy(String id) {
        EnemyState enemy = getEnemy(id);
        if (enemy == null) {
            throw new IllegalArgumentException("Unknown enemy id: " + id);
        }
        return enemy;
    }

    public Map<String, EnemyState> getEnemies() {
        return Collections.unmodifiableMap(enemies);
    }

    public List<EnemyState> getLivingEnemies() {
        List<EnemyState> result = new ArrayList<EnemyState>();
        for (EnemyState enemy : enemies.values()) {
            if (enemy.isAlive()) {
                result.add(enemy);
            }
        }
        return result;
    }

    public List<EnemyState> getEnemiesInZone(int zone) {
        validateZone(zone);
        List<EnemyState> result = new ArrayList<EnemyState>();
        for (EnemyState enemy : enemies.values()) {
            if (enemy.isAlive() && enemy.getZone() == zone) {
                result.add(enemy);
            }
        }
        return result;
    }

    public List<ReactionEvent> getReactionLog() {
        return Collections.unmodifiableList(new ArrayList<ReactionEvent>(reactionLog));
    }

    public void clearReactionLog() {
        reactionLog.clear();
    }

    /**
     * Applies terrain to a zone and resolves immediate elemental collisions.
     *
     * @param zone target zone index (0..2)
     * @param type terrain type to apply (non-null)
     * @param duration duration in turns (>= 0)
     * @return list of reaction events triggered by this call
     */
    public List<ReactionEvent> applyTerrain(int zone, TerrainType type, int duration) {
        validateZone(zone);
        if (type == null) {
            throw new IllegalArgumentException("TerrainType must not be null");
        }
        validateDuration(duration);
        List<ReactionEvent> triggered = new ArrayList<ReactionEvent>();
        if (type == TerrainType.NONE || duration == 0) {
            zones[zone].clearTerrain();
            return triggered;
        }
        applyTerrainInternal(zone, type, duration, triggered, true);
        return triggered;
    }

    private void applyTerrainInternal(int zone, TerrainType type, int duration,
                                      List<ReactionEvent> triggered, boolean allowSpread) {
        ZoneState state = zones[zone];
        TerrainType existing = state.getTerrain();

        if (type == TerrainType.FLAME) {
            if (existing == TerrainType.FROST) {
                triggerSteamCloud(zone, triggered);
                return;
            }
            if (existing == TerrainType.VINE) {
                triggerVineDetonation(zone, duration, triggered, allowSpread);
                return;
            }
            if (existing == TerrainType.FLAME) {
                state.setTerrain(TerrainType.FLAME, Math.max(state.getDuration(), duration));
                if (allowSpread) {
                    spreadWildfire(zone, duration, triggered);
                }
                return;
            }
            state.setTerrain(TerrainType.FLAME, duration);
            return;
        }

        if (type == TerrainType.FROST) {
            if (existing == TerrainType.FLAME) {
                triggerSteamCloud(zone, triggered);
                return;
            }
            state.setTerrain(TerrainType.FROST, Math.max(existing == TerrainType.FROST ? state.getDuration() : 0, duration));
            return;
        }

        if (type == TerrainType.VINE) {
            if (existing == TerrainType.FLAME) {
                triggerVineDetonation(zone, Math.max(state.getDuration(), 2), triggered, allowSpread);
                return;
            }
            state.setTerrain(TerrainType.VINE, Math.max(existing == TerrainType.VINE ? state.getDuration() : 0, duration));
            for (EnemyState enemy : getEnemiesInZone(zone)) {
                enemy.applyVine(duration);
            }
            return;
        }

        if (type == TerrainType.WALL) {
            state.setTerrain(TerrainType.WALL, Math.max(existing == TerrainType.WALL ? state.getDuration() : 0, duration));
        }
    }

    private void triggerSteamCloud(int zone, List<ReactionEvent> triggered) {
        ZoneState state = zones[zone];
        state.clearTerrain();
        state.steamTurns = Math.max(state.steamTurns, BASE_STEAM_TURNS);
        for (EnemyState enemy : getEnemiesInZone(zone)) {
            enemy.applyWeak(BASE_STEAM_WEAK_TURNS);
        }
        lastSteamBlockBonus = modifiers.getSteamBlockGain();
        ReactionEvent event = new ReactionEvent(
                ReactionType.STEAM_CLOUD,
                zone,
                null,
                0,
                "steam_turns=" + state.steamTurns + ",steam_block=" + lastSteamBlockBonus
        );
        recordEvent(event, triggered);
    }

    private void triggerVineDetonation(int zone, int flameDuration,
                                       List<ReactionEvent> triggered, boolean allowSpread) {
        ZoneState state = zones[zone];
        int bonusDamage = BASE_VINE_DETONATION_DAMAGE + modifiers.getCinderBonusDamage();
        int totalDealt = 0;
        for (EnemyState enemy : getEnemiesInZone(zone)) {
            totalDealt += dealDamageInternal(enemy, bonusDamage);
            enemy.vineTurns = 0;
            enemy.applyBurning(2);
        }
        state.setTerrain(TerrainType.FLAME, Math.max(1, flameDuration));
        ReactionEvent event = new ReactionEvent(
                ReactionType.VINE_BURN_DETONATION,
                zone,
                null,
                totalDealt,
                "detonation_power=" + bonusDamage
        );
        recordEvent(event, triggered);
        if (allowSpread) {
            spreadWildfire(zone, Math.max(1, flameDuration - 1), triggered);
        }
    }

    private void spreadWildfire(int sourceZone, int spreadDuration, List<ReactionEvent> triggered) {
        int duration = Math.max(1, spreadDuration);
        int[] neighbors = new int[]{sourceZone - 1, sourceZone + 1};
        for (int n : neighbors) {
            if (n < 0 || n >= ZONE_COUNT) {
                continue;
            }
            TerrainType neighborTerrain = zones[n].getTerrain();
            if (neighborTerrain == TerrainType.NONE || neighborTerrain == TerrainType.VINE) {
                int spreadDamage = BASE_WILDFIRE_SPREAD_DAMAGE + modifiers.getCinderBonusDamage();
                int totalDealt = 0;
                for (EnemyState enemy : getEnemiesInZone(n)) {
                    totalDealt += dealDamageInternal(enemy, spreadDamage);
                    enemy.applyBurning(1);
                }
                ReactionEvent spreadEvent = new ReactionEvent(
                        ReactionType.WILDFIRE_SPREAD,
                        n,
                        null,
                        totalDealt,
                        "from_zone=" + sourceZone
                );
                recordEvent(spreadEvent, triggered);
                if (neighborTerrain == TerrainType.VINE) {
                    triggerVineDetonation(n, duration, triggered, false);
                } else {
                    zones[n].setTerrain(TerrainType.FLAME, duration);
                }
            }
        }
    }

    /**
     * Applies flame damage and terrain interaction to a zone with default duration 2.
     *
     * @param zone target zone index (0..2)
     * @param baseDamage base hit damage applied to each living enemy in the zone
     * @return list of reaction events triggered
     */
    public List<ReactionEvent> applyFlame(int zone, int baseDamage) {
        return applyFlame(zone, baseDamage, 2);
    }

    /**
     * Applies flame damage, burning status, enemy-vine detonation, and terrain interaction
     * with an explicit flame duration.
     *
     * @param zone target zone index (0..2)
     * @param baseDamage base hit damage applied to each living enemy in the zone
     * @param duration flame terrain and burning duration in turns
     * @return list of reaction events triggered
     */
    public List<ReactionEvent> applyFlame(int zone, int baseDamage, int duration) {
        validateZone(zone);
        if (baseDamage < 0) {
            throw new IllegalArgumentException("Base damage must not be negative: " + baseDamage);
        }
        validateDuration(duration);
        int effectiveDuration = Math.max(1, duration);
        List<ReactionEvent> triggered = new ArrayList<ReactionEvent>();
        for (EnemyState enemy : getEnemiesInZone(zone)) {
            if (baseDamage > 0) {
                dealDamageInternal(enemy, baseDamage);
            }
            if (!enemy.isAlive()) {
                continue;
            }
            enemy.applyBurning(effectiveDuration);
            // Detonate enemy-borne vine status even when baseDamage is 0 (e.g., StS bridge cards).
            if (enemy.vineTurns > 0 && zones[zone].getTerrain() != TerrainType.VINE) {
                int bonus = BASE_VINE_DETONATION_DAMAGE + modifiers.getCinderBonusDamage();
                int dealt = dealDamageInternal(enemy, bonus);
                enemy.vineTurns = 0;
                recordEvent(new ReactionEvent(
                        ReactionType.VINE_BURN_DETONATION,
                        zone,
                        enemy.getId(),
                        dealt,
                        "enemy_vine=true"
                ), triggered);
            }
        }
        applyTerrainInternal(zone, TerrainType.FLAME, effectiveDuration, triggered, true);
        return triggered;
    }

    /**
     * Applies frost damage, terrain interaction, and frost stacking/shatter with default duration 2.
     *
     * @param zone target zone index (0..2)
     * @param baseDamage base hit damage applied to each living enemy in the zone
     * @return list of reaction events triggered
     */
    public List<ReactionEvent> applyFrost(int zone, int baseDamage) {
        return applyFrost(zone, baseDamage, 2);
    }

    /**
     * Applies frost damage, terrain interaction, and frost stacking/shatter with an explicit duration.
     *
     * @param zone target zone index (0..2)
     * @param baseDamage base hit damage applied to each living enemy in the zone
     * @param duration frost terrain duration in turns
     * @return list of reaction events triggered
     */
    public List<ReactionEvent> applyFrost(int zone, int baseDamage, int duration) {
        validateZone(zone);
        if (baseDamage < 0) {
            throw new IllegalArgumentException("Base damage must not be negative: " + baseDamage);
        }
        validateDuration(duration);
        int effectiveDuration = Math.max(1, duration);
        List<ReactionEvent> triggered = new ArrayList<ReactionEvent>();
        applyTerrainInternal(zone, TerrainType.FROST, effectiveDuration, triggered, false);
        for (EnemyState enemy : getEnemiesInZone(zone)) {
            if (baseDamage > 0) {
                dealDamageInternal(enemy, baseDamage);
            }
            if (!enemy.isAlive()) {
                continue;
            }
            applyFrostStackToEnemy(enemy, zone, triggered, BASE_FROST_SHATTER_DAMAGE);
        }
        return triggered;
    }

    /**
     * Immediately shatters any frozen enemy in the zone, or applies a frost stack otherwise.
     *
     * @param zone target zone index (0..2)
     * @param baseDamage direct damage dealt before shatter check
     * @param shatterBaseDamage shatter burst damage when enemy is frozen
     * @return list of reaction events triggered
     */
    public List<ReactionEvent> shatterZone(int zone, int baseDamage, int shatterBaseDamage) {
        validateZone(zone);
        if (baseDamage < 0 || shatterBaseDamage < 0) {
            throw new IllegalArgumentException("Damage values must not be negative");
        }
        List<ReactionEvent> triggered = new ArrayList<ReactionEvent>();
        for (EnemyState enemy : getEnemiesInZone(zone)) {
            if (baseDamage > 0) {
                dealDamageInternal(enemy, baseDamage);
            }
            if (!enemy.isAlive()) {
                continue;
            }
            if (enemy.isFrozen()) {
                triggerShatterOnEnemy(enemy, zone, shatterBaseDamage, triggered);
            } else {
                applyFrostStackToEnemy(enemy, zone, triggered, shatterBaseDamage);
            }
        }
        return triggered;
    }

    private void applyFrostStackToEnemy(EnemyState enemy, int zone,
                                        List<ReactionEvent> triggered, int shatterBaseDamage) {
        if (enemy.isFrozen()) {
            triggerShatterOnEnemy(enemy, zone, shatterBaseDamage, triggered);
            return;
        }
        enemy.frostStacks += 1;
        if (enemy.frostStacks >= FREEZE_STACK_THRESHOLD) {
            enemy.frozen = true;
        }
    }

    private void triggerShatterOnEnemy(EnemyState enemy, int zone,
                                        int shatterBaseDamage, List<ReactionEvent> triggered) {
        int bonus = shatterBaseDamage + modifiers.getFrostShatterBonus();
        int dealt = dealDamageInternal(enemy, bonus);
        enemy.frozen = false;
        enemy.frostStacks = 0;
        recordEvent(new ReactionEvent(
                ReactionType.FROST_FREEZE_SHATTER,
                zone,
                enemy.getId(),
                dealt,
                "shatter_power=" + bonus
        ), triggered);
    }

    /**
     * Pushes an enemy left ({@code -1}) or right ({@code +1}) along the strip.
     *
     * <p>Pushing past Zone 0 or Zone 2 triggers {@link ReactionType#RIFT_EDGE_FALL}.
     * Pushing into a zone containing {@link TerrainType#WALL} triggers
     * {@link ReactionType#RIFT_WALL_SLAM} and keeps the enemy in its current zone.
     *
     * @param enemyId target enemy identifier
     * @param direction push direction ({@code -1} or {@code +1})
     * @return list of reaction events triggered
     */
    public List<ReactionEvent> pushEnemy(String enemyId, int direction) {
        if (direction != -1 && direction != 1) {
            throw new IllegalArgumentException("Push direction must be -1 or +1: " + direction);
        }
        EnemyState enemy = requireEnemy(enemyId);
        List<ReactionEvent> triggered = new ArrayList<ReactionEvent>();
        if (!enemy.isAlive()) {
            return triggered;
        }

        int currentZone = enemy.getZone();
        int targetZone = currentZone + direction;

        if (targetZone < 0 || targetZone >= ZONE_COUNT) {
            int bonus = BASE_RIFT_EDGE_FALL_DAMAGE + modifiers.getRiftBonusDamage();
            int dealt = dealDamageInternal(enemy, bonus);
            recordEvent(new ReactionEvent(
                    ReactionType.RIFT_EDGE_FALL,
                    currentZone,
                    enemy.getId(),
                    dealt,
                    "direction=" + direction
            ), triggered);
            return triggered;
        }

        if (zones[targetZone].getTerrain() == TerrainType.WALL) {
            int bonus = BASE_RIFT_WALL_SLAM_DAMAGE + modifiers.getRiftBonusDamage();
            int dealt = dealDamageInternal(enemy, bonus);
            enemy.applyVulnerable(BASE_WALL_SLAM_VULNERABLE_TURNS);
            recordEvent(new ReactionEvent(
                    ReactionType.RIFT_WALL_SLAM,
                    currentZone,
                    enemy.getId(),
                    dealt,
                    "wall_zone=" + targetZone
            ), triggered);
            return triggered;
        }

        enemy.zone = targetZone;
        if (zones[targetZone].getTerrain() == TerrainType.VINE) {
            enemy.applyVine(Math.max(1, zones[targetZone].getDuration()));
        }
        return triggered;
    }

    /**
     * Moves an enemy directly to a valid zone without triggering push impact reactions.
     *
     * @param enemyId target enemy identifier
     * @param targetZone destination zone index (0..2)
     */
    public void moveEnemy(String enemyId, int targetZone) {
        validateZone(targetZone);
        EnemyState enemy = requireEnemy(enemyId);
        enemy.zone = targetZone;
        if (zones[targetZone].getTerrain() == TerrainType.VINE) {
            enemy.applyVine(Math.max(1, zones[targetZone].getDuration()));
        }
    }

    /**
     * Deals damage to an enemy respecting Vulnerable (+50% floor) and Block.
     *
     * @param enemyId target enemy identifier
     * @param rawDamage unmitigated incoming damage
     * @return actual HP loss inflicted
     */
    public int dealDamageToEnemy(String enemyId, int rawDamage) {
        EnemyState enemy = requireEnemy(enemyId);
        if (rawDamage < 0) {
            throw new IllegalArgumentException("Damage must not be negative: " + rawDamage);
        }
        return dealDamageInternal(enemy, rawDamage);
    }

    private int dealDamageInternal(EnemyState enemy, int rawDamage) {
        if (!enemy.isAlive() || rawDamage <= 0) {
            return 0;
        }
        int adjusted = rawDamage;
        if (enemy.vulnerableTurns > 0) {
            adjusted = (adjusted * 3) / 2;
        }
        int absorbed = Math.min(enemy.block, adjusted);
        enemy.block -= absorbed;
        int hpLoss = Math.min(enemy.hp, adjusted - absorbed);
        enemy.hp -= hpLoss;
        return hpLoss;
    }

    /**
     * Advances turn counters for enemy statuses, terrain durations, and steam clouds.
     */
    public void advanceTurn() {
        advanceTurnWithEvents();
    }

    /**
     * Advances turn counters and returns per-turn Burn and Vine tick damage events
     * so game bridges can mirror exact damage actions.
     *
     * @return list of tick damage events inflicted this turn transition
     */
    public List<TurnTickEvent> advanceTurnWithEvents() {
        List<TurnTickEvent> ticks = new ArrayList<TurnTickEvent>();
        for (EnemyState enemy : enemies.values()) {
            if (!enemy.isAlive()) {
                continue;
            }
            if (enemy.burningTurns > 0) {
                int dealt = dealDamageInternal(enemy, BURN_TICK_DAMAGE);
                if (dealt > 0) {
                    ticks.add(new TurnTickEvent(enemy.getId(), enemy.getZone(), dealt, "BURN"));
                }
                enemy.burningTurns -= 1;
            }
            if (enemy.isAlive() && enemy.vineTurns > 0) {
                int dealt = dealDamageInternal(enemy, VINE_TICK_DAMAGE);
                if (dealt > 0) {
                    ticks.add(new TurnTickEvent(enemy.getId(), enemy.getZone(), dealt, "VINE"));
                }
                enemy.vineTurns -= 1;
            }
            if (enemy.vulnerableTurns > 0) {
                enemy.vulnerableTurns -= 1;
            }
            if (enemy.weakTurns > 0) {
                enemy.weakTurns -= 1;
            }
        }

        for (int i = 0; i < ZONE_COUNT; i++) {
            ZoneState state = zones[i];
            if (state.duration > 0) {
                state.duration -= 1;
                if (state.duration == 0) {
                    state.terrain = TerrainType.NONE;
                }
            }
            if (state.steamTurns > 0) {
                state.steamTurns -= 1;
            }
        }
        return ticks;
    }

    private void recordEvent(ReactionEvent event, List<ReactionEvent> triggered) {
        reactionLog.add(event);
        triggered.add(event);
    }
}
