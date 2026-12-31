package com.hoshivel.srsts.core;

import com.hoshivel.srsts.core.TerrainReactions.ChainArc;
import com.hoshivel.srsts.core.TerrainReactions.ReactionEvent;
import com.hoshivel.srsts.core.TerrainReactions.ReactionPreview;
import com.hoshivel.srsts.core.TerrainReactions.ReactionType;
import com.hoshivel.srsts.core.TerrainReactions.TerrainType;
import com.hoshivel.srsts.core.TerrainReactions.TurnTickEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Deterministic 5-zone interactive elemental terrain battlefield engine for
 * Shattered Realms: Terrain Weaver v1.0.0.
 *
 * <p>Zones are indexed left-to-right: {@code 0} (Far Left), {@code 1} (Left Flank),
 * {@code 2} (Center), {@code 3} (Right Flank), {@code 4} (Far Right).
 * Each zone carries an elevation ({@code -1} Chasm, {@code 0} Low, {@code 1} High Ground),
 * an elemental terrain ({@link TerrainType}), and an optional Steam Veil overlay.
 *
 * <p>Provides a non-mutating live {@link #previewCardPlay} engine so the combat HUD
 * displays exact projected chain reactions and damage deltas before the player drops a card.
 */
public class TerrainBattlefield {
    public static final int ZONE_COUNT = 5;
    public static final int FAR_LEFT_ZONE = 0;
    public static final int LEFT_FLANK_ZONE = 1;
    public static final int CENTER_ZONE = 2;
    public static final int RIGHT_FLANK_ZONE = 3;
    public static final int FAR_RIGHT_ZONE = 4;

    /**
     * Mutable state of a single tactical zone on the 5-zone battlefield.
     */
    public static final class ZoneState {
        private final int index;
        private int elevation;
        private TerrainType terrain;
        private int duration;
        private int steamTurns;

        ZoneState(int index) {
            this.index = index;
            this.elevation = TerrainReactions.ELEVATION_LOW;
            this.terrain = TerrainType.NONE;
            this.duration = 0;
            this.steamTurns = 0;
        }

        ZoneState copy() {
            ZoneState clone = new ZoneState(this.index);
            clone.elevation = this.elevation;
            clone.terrain = this.terrain;
            clone.duration = this.duration;
            clone.steamTurns = this.steamTurns;
            return clone;
        }

        public int getIndex() {
            return index;
        }

        public int getElevation() {
            return elevation;
        }

        public boolean isHighGround() {
            return elevation == TerrainReactions.ELEVATION_HIGH;
        }

        public boolean isChasm() {
            return elevation == TerrainReactions.ELEVATION_CHASM;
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

        void setElevation(int elevation) {
            this.elevation = TerrainReactions.clampElevation(elevation);
        }

        void clearTerrain() {
            this.terrain = TerrainType.NONE;
            this.duration = 0;
        }

        void setTerrain(TerrainType type, int turns) {
            if (type == null || type == TerrainType.NONE || turns <= 0) {
                clearTerrain();
            } else {
                this.terrain = type;
                this.duration = turns;
            }
        }

        void setSteamTurns(int turns) {
            this.steamTurns = Math.max(0, turns);
        }
    }

    /**
     * Tracked enemy state positioned on one of the 5 battlefield zones.
     */
    public static final class EnemyState {
        private final String id;
        private final String name;
        private final int maxHp;
        private int hp;
        private int block;
        private int zone;
        private int frostStacks;
        private int frozenTurns;
        private int wildfireStacks;
        private int briarRootTurns;
        private int bleedStacks;
        private int vulnerableTurns;
        private int weakTurns;
        private int stunnedTurns;

        EnemyState(String id, String name, int maxHp, int zone) {
            this.id = id;
            this.name = name;
            this.maxHp = maxHp;
            this.hp = maxHp;
            this.block = 0;
            this.zone = zone;
        }

        EnemyState copy() {
            EnemyState clone = new EnemyState(this.id, this.name, this.maxHp, this.zone);
            clone.hp = this.hp;
            clone.block = this.block;
            clone.frostStacks = this.frostStacks;
            clone.frozenTurns = this.frozenTurns;
            clone.wildfireStacks = this.wildfireStacks;
            clone.briarRootTurns = this.briarRootTurns;
            clone.bleedStacks = this.bleedStacks;
            clone.vulnerableTurns = this.vulnerableTurns;
            clone.weakTurns = this.weakTurns;
            clone.stunnedTurns = this.stunnedTurns;
            return clone;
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

        public int getFrozenTurns() {
            return frozenTurns;
        }

        public boolean isFrozen() {
            return frozenTurns > 0;
        }

        public int getWildfireStacks() {
            return wildfireStacks;
        }

        public int getBriarRootTurns() {
            return briarRootTurns;
        }

        public int getBleedStacks() {
            return bleedStacks;
        }

        public int getVulnerableTurns() {
            return vulnerableTurns;
        }

        public int getWeakTurns() {
            return weakTurns;
        }

        public int getStunnedTurns() {
            return stunnedTurns;
        }

        public boolean isStunned() {
            return stunnedTurns > 0;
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

        public void setFrostStacks(int stacks) {
            this.frostStacks = Math.max(0, stacks);
        }

        public void applyWildfire(int stacks) {
            if (stacks > 0) {
                this.wildfireStacks += stacks;
            }
        }

        public void applyBriarRoot(int turns, int bleed) {
            if (turns > this.briarRootTurns) {
                this.briarRootTurns = turns;
            }
            if (bleed > 0) {
                this.bleedStacks += bleed;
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

        public void applyStun(int turns) {
            if (turns > this.stunnedTurns) {
                this.stunnedTurns = turns;
            }
        }
    }

    /**
     * Active Shattered Realms power state tracked on the player side.
     */
    public static final class PlayerPowerState {
        private int highGroundTurns;
        private int phoenixEmberStacks;
        private boolean phoenixRebirthUsed;
        private int thornBulwarkStacks;
        private int eternalFrostStacks;
        private int worldTreeStacks;

        PlayerPowerState copy() {
            PlayerPowerState clone = new PlayerPowerState();
            clone.highGroundTurns = this.highGroundTurns;
            clone.phoenixEmberStacks = this.phoenixEmberStacks;
            clone.phoenixRebirthUsed = this.phoenixRebirthUsed;
            clone.thornBulwarkStacks = this.thornBulwarkStacks;
            clone.eternalFrostStacks = this.eternalFrostStacks;
            clone.worldTreeStacks = this.worldTreeStacks;
            return clone;
        }

        public int getHighGroundTurns() {
            return highGroundTurns;
        }

        public int getPhoenixEmberStacks() {
            return phoenixEmberStacks;
        }

        public boolean isPhoenixRebirthUsed() {
            return phoenixRebirthUsed;
        }

        public int getThornBulwarkStacks() {
            return thornBulwarkStacks;
        }

        public int getEternalFrostStacks() {
            return eternalFrostStacks;
        }

        public int getWorldTreeStacks() {
            return worldTreeStacks;
        }

        public void addHighGroundTurns(int turns) {
            if (turns > 0) {
                this.highGroundTurns += turns;
            }
        }

        public void addPhoenixEmberStacks(int stacks) {
            if (stacks > 0) {
                this.phoenixEmberStacks += stacks;
            }
        }

        public void addThornBulwarkStacks(int stacks) {
            if (stacks > 0) {
                this.thornBulwarkStacks += stacks;
            }
        }

        public void addEternalFrostStacks(int stacks) {
            if (stacks > 0) {
                this.eternalFrostStacks += stacks;
            }
        }

        public void addWorldTreeStacks(int stacks) {
            if (stacks > 0) {
                this.worldTreeStacks += stacks;
            }
        }

        public void reset() {
            this.highGroundTurns = 0;
            this.phoenixEmberStacks = 0;
            this.phoenixRebirthUsed = false;
            this.thornBulwarkStacks = 0;
            this.eternalFrostStacks = 0;
            this.worldTreeStacks = 0;
        }
    }

    /**
     * Additive reaction modifiers supplied by relics and powers.
     */
    public static final class ModifierState {
        private int wildfireBonusDamage;
        private int shatterBonusDamage;
        private int briarBonusDamage;
        private int wallSlamBonusDamage;
        private int electrifiedMistBonusDamage;
        private int electrifiedMistExtraRange;
        private int allReactionBonusDamage;
        private int steamBlockGain;
        private int briarBlockGain;
        private int firstReactionBlock;
        private int turnStartBonusEnergy;
        private boolean glacialCoreWeak;
        private boolean astralCrucibleEnabled;

        ModifierState copy() {
            ModifierState clone = new ModifierState();
            clone.wildfireBonusDamage = this.wildfireBonusDamage;
            clone.shatterBonusDamage = this.shatterBonusDamage;
            clone.briarBonusDamage = this.briarBonusDamage;
            clone.wallSlamBonusDamage = this.wallSlamBonusDamage;
            clone.electrifiedMistBonusDamage = this.electrifiedMistBonusDamage;
            clone.electrifiedMistExtraRange = this.electrifiedMistExtraRange;
            clone.allReactionBonusDamage = this.allReactionBonusDamage;
            clone.steamBlockGain = this.steamBlockGain;
            clone.briarBlockGain = this.briarBlockGain;
            clone.firstReactionBlock = this.firstReactionBlock;
            clone.turnStartBonusEnergy = this.turnStartBonusEnergy;
            clone.glacialCoreWeak = this.glacialCoreWeak;
            clone.astralCrucibleEnabled = this.astralCrucibleEnabled;
            return clone;
        }

        public int getWildfireBonusDamage() {
            return wildfireBonusDamage;
        }

        public int getShatterBonusDamage() {
            return shatterBonusDamage;
        }

        public int getBriarBonusDamage() {
            return briarBonusDamage;
        }

        public int getWallSlamBonusDamage() {
            return wallSlamBonusDamage;
        }

        public int getElectrifiedMistBonusDamage() {
            return electrifiedMistBonusDamage;
        }

        public int getElectrifiedMistExtraRange() {
            return electrifiedMistExtraRange;
        }

        public int getAllReactionBonusDamage() {
            return allReactionBonusDamage;
        }

        public int getSteamBlockGain() {
            return steamBlockGain;
        }

        public int getBriarBlockGain() {
            return briarBlockGain;
        }

        public int getFirstReactionBlock() {
            return firstReactionBlock;
        }

        public int getTurnStartBonusEnergy() {
            return turnStartBonusEnergy;
        }

        public boolean isGlacialCoreWeak() {
            return glacialCoreWeak;
        }

        public boolean isAstralCrucibleEnabled() {
            return astralCrucibleEnabled;
        }

        public void addWildfireBonusDamage(int delta) {
            this.wildfireBonusDamage += delta;
        }

        public void addShatterBonusDamage(int delta) {
            this.shatterBonusDamage += delta;
        }

        public void addBriarBonusDamage(int delta) {
            this.briarBonusDamage += delta;
        }

        public void addWallSlamBonusDamage(int delta) {
            this.wallSlamBonusDamage += delta;
        }

        public void addElectrifiedMistBonusDamage(int delta) {
            this.electrifiedMistBonusDamage += delta;
        }

        public void addElectrifiedMistExtraRange(int delta) {
            this.electrifiedMistExtraRange += delta;
        }

        public void addAllReactionBonusDamage(int delta) {
            this.allReactionBonusDamage += delta;
        }

        public void addSteamBlockGain(int delta) {
            this.steamBlockGain += delta;
        }

        public void addBriarBlockGain(int delta) {
            this.briarBlockGain += delta;
        }

        public void addFirstReactionBlock(int delta) {
            this.firstReactionBlock += delta;
        }

        public void addTurnStartBonusEnergy(int delta) {
            this.turnStartBonusEnergy += delta;
        }

        public void setGlacialCoreWeak(boolean enabled) {
            this.glacialCoreWeak = enabled;
        }

        public void setAstralCrucibleEnabled(boolean enabled) {
            this.astralCrucibleEnabled = enabled;
        }

        public void reset() {
            this.wildfireBonusDamage = 0;
            this.shatterBonusDamage = 0;
            this.briarBonusDamage = 0;
            this.wallSlamBonusDamage = 0;
            this.electrifiedMistBonusDamage = 0;
            this.electrifiedMistExtraRange = 0;
            this.allReactionBonusDamage = 0;
            this.steamBlockGain = 0;
            this.briarBlockGain = 0;
            this.firstReactionBlock = 0;
            this.turnStartBonusEnergy = 0;
            this.glacialCoreWeak = false;
            this.astralCrucibleEnabled = false;
        }
    }

    private final ZoneState[] zones;
    private final Map<String, EnemyState> enemies;
    private final List<ReactionEvent> reactionLog;
    private final PlayerPowerState playerPowers;
    private final ModifierState modifiers;
    private final Set<ReactionType> distinctReactionsThisTurn;
    private final List<String> lastCliffDropEnemyIds;
    private final List<ReactionEvent> lastTurnStartReactions;
    private final List<ReactionEvent> lastRebirthReactions;

    private int playerZone;
    private int reactionsThisTurn;
    private boolean crucibleTriggeredThisTurn;
    private int lastBlockGained;
    private int lastEnergyGained;
    private int lastCardsDrawn;
    private int lastHealGained;
    private int lastCliffDropDamage;

    public TerrainBattlefield() {
        this.zones = new ZoneState[ZONE_COUNT];
        for (int i = 0; i < ZONE_COUNT; i++) {
            this.zones[i] = new ZoneState(i);
        }
        this.enemies = new LinkedHashMap<String, EnemyState>();
        this.reactionLog = new ArrayList<ReactionEvent>();
        this.playerPowers = new PlayerPowerState();
        this.modifiers = new ModifierState();
        this.distinctReactionsThisTurn = new LinkedHashSet<ReactionType>();
        this.lastCliffDropEnemyIds = new ArrayList<String>();
        this.lastTurnStartReactions = new ArrayList<ReactionEvent>();
        this.lastRebirthReactions = new ArrayList<ReactionEvent>();
        this.playerZone = CENTER_ZONE;
    }

    /**
     * Produces a deep deterministic clone of this battlefield for non-mutating
     * live reaction previews and puzzle trial DFS verification.
     *
     * @return independent deep copy
     */
    public TerrainBattlefield copy() {
        TerrainBattlefield clone = new TerrainBattlefield();
        for (int i = 0; i < ZONE_COUNT; i++) {
            clone.zones[i] = this.zones[i].copy();
        }
        for (Map.Entry<String, EnemyState> entry : this.enemies.entrySet()) {
            clone.enemies.put(entry.getKey(), entry.getValue().copy());
        }
        clone.reactionLog.addAll(this.reactionLog);
        clone.playerPowers.highGroundTurns = this.playerPowers.highGroundTurns;
        clone.playerPowers.phoenixEmberStacks = this.playerPowers.phoenixEmberStacks;
        clone.playerPowers.phoenixRebirthUsed = this.playerPowers.phoenixRebirthUsed;
        clone.playerPowers.thornBulwarkStacks = this.playerPowers.thornBulwarkStacks;
        clone.playerPowers.eternalFrostStacks = this.playerPowers.eternalFrostStacks;
        clone.playerPowers.worldTreeStacks = this.playerPowers.worldTreeStacks;

        clone.modifiers.wildfireBonusDamage = this.modifiers.wildfireBonusDamage;
        clone.modifiers.shatterBonusDamage = this.modifiers.shatterBonusDamage;
        clone.modifiers.briarBonusDamage = this.modifiers.briarBonusDamage;
        clone.modifiers.wallSlamBonusDamage = this.modifiers.wallSlamBonusDamage;
        clone.modifiers.electrifiedMistBonusDamage = this.modifiers.electrifiedMistBonusDamage;
        clone.modifiers.electrifiedMistExtraRange = this.modifiers.electrifiedMistExtraRange;
        clone.modifiers.allReactionBonusDamage = this.modifiers.allReactionBonusDamage;
        clone.modifiers.steamBlockGain = this.modifiers.steamBlockGain;
        clone.modifiers.briarBlockGain = this.modifiers.briarBlockGain;
        clone.modifiers.firstReactionBlock = this.modifiers.firstReactionBlock;
        clone.modifiers.turnStartBonusEnergy = this.modifiers.turnStartBonusEnergy;
        clone.modifiers.glacialCoreWeak = this.modifiers.glacialCoreWeak;
        clone.modifiers.astralCrucibleEnabled = this.modifiers.astralCrucibleEnabled;

        clone.distinctReactionsThisTurn.addAll(this.distinctReactionsThisTurn);
        clone.lastCliffDropEnemyIds.addAll(this.lastCliffDropEnemyIds);
        clone.lastTurnStartReactions.addAll(this.lastTurnStartReactions);
        clone.lastRebirthReactions.addAll(this.lastRebirthReactions);
        clone.playerZone = this.playerZone;
        clone.reactionsThisTurn = this.reactionsThisTurn;
        clone.crucibleTriggeredThisTurn = this.crucibleTriggeredThisTurn;
        clone.lastBlockGained = this.lastBlockGained;
        clone.lastEnergyGained = this.lastEnergyGained;
        clone.lastCardsDrawn = this.lastCardsDrawn;
        clone.lastHealGained = this.lastHealGained;
        clone.lastCliffDropDamage = this.lastCliffDropDamage;
        return clone;
    }

    public static void validateZone(int zone) {
        if (zone < 0 || zone >= ZONE_COUNT) {
            throw new IllegalArgumentException("Zone index out of range [0, 4]: " + zone);
        }
    }

    /**
     * Computes a deterministic spawn zone that places solo enemies (including bosses and elites)
     * in Center Zone 2 and small packs in interior zones 1..3 to prevent Turn-1 cliff-drop cheese.
     *
     * @param enemyIndex 0-based index of the enemy in the encounter
     * @param totalEnemies total number of living enemies spawning
     * @return tactical zone index in [0, 4]
     */
    public static int defaultSpawnZone(int enemyIndex, int totalEnemies) {
        int idx = Math.max(0, enemyIndex);
        if (totalEnemies <= 1) {
            return CENTER_ZONE;
        }
        if (totalEnemies == 2) {
            return idx == 0 ? LEFT_FLANK_ZONE : RIGHT_FLANK_ZONE;
        }
        if (totalEnemies == 3) {
            int[] interior = new int[]{LEFT_FLANK_ZONE, CENTER_ZONE, RIGHT_FLANK_ZONE};
            return interior[idx % interior.length];
        }
        int[] spread = new int[]{LEFT_FLANK_ZONE, CENTER_ZONE, RIGHT_FLANK_ZONE, FAR_LEFT_ZONE, FAR_RIGHT_ZONE};
        return spread[idx % spread.length];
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
     * Resets all zones, elevations, enemies, powers, modifiers, and reaction logs.
     */
    public void reset() {
        for (int i = 0; i < ZONE_COUNT; i++) {
            zones[i].setElevation(TerrainReactions.ELEVATION_LOW);
            zones[i].clearTerrain();
            zones[i].setSteamTurns(0);
        }
        enemies.clear();
        reactionLog.clear();
        playerPowers.reset();
        modifiers.reset();
        distinctReactionsThisTurn.clear();
        lastTurnStartReactions.clear();
        lastRebirthReactions.clear();
        playerZone = CENTER_ZONE;
        reactionsThisTurn = 0;
        crucibleTriggeredThisTurn = false;
        clearActionCounters();
    }

    void clearActionCounters() {
        lastBlockGained = 0;
        lastEnergyGained = 0;
        lastCardsDrawn = 0;
        lastHealGained = 0;
        lastCliffDropDamage = 0;
        lastCliffDropEnemyIds.clear();
    }

    public ZoneState getZone(int zone) {
        validateZone(zone);
        return zones[zone];
    }

    public void setZoneElevation(int zone, int elevation) {
        validateZone(zone);
        zones[zone].setElevation(elevation);
    }

    public void setZoneSteam(int zone, int turns) {
        validateZone(zone);
        zones[zone].setSteamTurns(turns);
    }

    public int getPlayerZone() {
        return playerZone;
    }

    public void setPlayerZone(int zone) {
        validateZone(zone);
        this.playerZone = zone;
    }

    public PlayerPowerState getPlayerPowers() {
        return playerPowers;
    }

    public ModifierState getModifiers() {
        return modifiers;
    }

    public int getReactionsThisTurn() {
        return reactionsThisTurn;
    }

    public int getLastBlockGained() {
        return lastBlockGained;
    }

    public int getLastEnergyGained() {
        return lastEnergyGained;
    }

    public int getLastCardsDrawn() {
        return lastCardsDrawn;
    }

    public int getLastHealGained() {
        return lastHealGained;
    }

    public int getLastCliffDropDamage() {
        return lastCliffDropDamage;
    }

    public List<String> getLastCliffDropEnemyIds() {
        return Collections.unmodifiableList(new ArrayList<String>(lastCliffDropEnemyIds));
    }

    public List<ReactionEvent> getLastTurnStartReactions() {
        return Collections.unmodifiableList(new ArrayList<ReactionEvent>(lastTurnStartReactions));
    }

    public List<ReactionEvent> getLastRebirthReactions() {
        return Collections.unmodifiableList(new ArrayList<ReactionEvent>(lastRebirthReactions));
    }

    public boolean canTriggerPhoenixRebirth() {
        return playerPowers.getPhoenixEmberStacks() > 0 && !playerPowers.isPhoenixRebirthUsed();
    }

    /**
     * Checks whether the player currently holds High-Ground advantage (+25% attack damage)
     * against an enemy in {@code targetZone}.
     *
     * @param targetZone target zone index (0..4)
     * @return true when High Ground applies
     */
    public boolean hasHighGroundAdvantage(int targetZone) {
        validateZone(targetZone);
        if (playerPowers.getHighGroundTurns() > 0) {
            return true;
        }
        int playerElev = zones[playerZone].getElevation();
        int targetElev = zones[targetZone].getElevation();
        return playerElev == TerrainReactions.ELEVATION_HIGH || playerElev > targetElev;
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
            enemy.applyBriarRoot(Math.max(1, zones[zone].getDuration()), 1);
        }
        return enemy;
    }

    /**
     * Synchronizes a live host-engine enemy's current HP and Block into this battlefield
     * so shadow enemy state never silently dies out of sync with Slay the Spire.
     *
     * @param id enemy identifier
     * @param hp current live HP
     * @param block current live Block
     */
    public void syncEnemyVitals(String id, int hp, int block) {
        validateEnemyId(id);
        EnemyState enemy = enemies.get(id);
        if (enemy == null) {
            return;
        }
        enemy.hp = Math.max(0, hp);
        enemy.block = Math.max(0, block);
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

    public int countZonesWithTerrain(TerrainType type) {
        int count = 0;
        for (int i = 0; i < ZONE_COUNT; i++) {
            if (zones[i].getTerrain() == type) {
                count++;
            }
        }
        return count;
    }

    public List<ReactionEvent> getReactionLog() {
        return Collections.unmodifiableList(new ArrayList<ReactionEvent>(reactionLog));
    }

    public void clearReactionLog() {
        reactionLog.clear();
    }

    /**
     * Evaluates playing a card on a deep copy without mutating this battlefield,
     * returning exact projected chain reactions, chain arcs, and per-enemy damage deltas.
     *
     * @param card card definition from {@link SrCardCatalog}
     * @param upgraded whether the card is upgraded (Card+)
     * @param targetEnemyId optional target enemy ID
     * @param targetZone target zone index (0..4)
     * @return immutable {@link ReactionPreview}
     */
    public ReactionPreview previewCardPlay(SrCardCatalog.CardDefinition card,
                                           boolean upgraded,
                                           String targetEnemyId,
                                           int targetZone) {
        if (card == null) {
            throw new IllegalArgumentException("CardDefinition must not be null");
        }
        validateZone(targetZone);

        Map<String, Integer> hpBefore = new LinkedHashMap<String, Integer>();
        for (EnemyState enemy : enemies.values()) {
            hpBefore.put(enemy.getId(), Integer.valueOf(enemy.getHp()));
        }

        TerrainBattlefield sim = this.copy();
        boolean highGround = sim.hasHighGroundAdvantage(targetZone)
                || card.getElevationDelta() > 0;
        List<ReactionEvent> events = sim.playCard(card, upgraded, targetEnemyId, targetZone);

        Map<String, Integer> deltas = new LinkedHashMap<String, Integer>();
        int totalDamage = 0;
        boolean anyLethal = false;
        boolean allLethal = !enemies.isEmpty();
        for (Map.Entry<String, Integer> entry : hpBefore.entrySet()) {
            String eid = entry.getKey();
            int before = entry.getValue().intValue();
            EnemyState after = sim.getEnemy(eid);
            int afterHp = after == null ? 0 : after.getHp();
            int dealt = Math.max(0, before - afterHp);
            if (dealt > 0) {
                deltas.put(eid, Integer.valueOf(dealt));
                totalDamage += dealt;
            }
            if (before > 0 && afterHp == 0) {
                anyLethal = true;
            }
            if (afterHp > 0) {
                allLethal = false;
            }
        }

        List<ChainArc> arcs = new ArrayList<ChainArc>();
        Set<Integer> affected = new LinkedHashSet<Integer>();
        affected.add(Integer.valueOf(targetZone));
        for (ReactionEvent ev : events) {
            affected.add(Integer.valueOf(ev.getSourceZone()));
            affected.add(Integer.valueOf(ev.getTargetZone()));
            arcs.add(new ChainArc(ev.getSourceZone(), ev.getTargetZone(), ev.getReaction(), ev.getDamageDealt()));
        }

        return new ReactionPreview(
                events,
                arcs,
                deltas,
                totalDamage,
                sim.getLastBlockGained(),
                new ArrayList<Integer>(affected),
                highGround,
                sim.getLastCliffDropDamage(),
                anyLethal,
                allLethal
        );
    }

    /**
     * Executes any of the 36 {@link SrCardCatalog} cards deterministically against this battlefield.
     *
     * @param card card definition
     * @param upgraded whether card is upgraded
     * @param targetEnemyId target enemy id (may be null for SELF/ALL_ENEMY cards)
     * @param targetZone target zone index (0..4)
     * @return ordered list of reactions triggered by this card play
     */
    public List<ReactionEvent> playCard(SrCardCatalog.CardDefinition card,
                                        boolean upgraded,
                                        String targetEnemyId,
                                        int targetZone) {
        if (card == null) {
            throw new IllegalArgumentException("CardDefinition must not be null");
        }
        validateZone(targetZone);
        clearActionCounters();

        int dmg = card.getEffectiveDamage(upgraded);
        int blk = card.getEffectiveBlock(upgraded);
        int magic = card.getEffectiveMagic(upgraded);
        String key = card.getKey();

        if (blk > 0) {
            lastBlockGained += blk;
        }

        List<ReactionEvent> triggered = new ArrayList<ReactionEvent>();

        // --- HAKUTO (Frost Control & 3-Stack Permafrost Shatter) ---
        if ("FrostWard".equals(key)) {
            triggered.addAll(applyFrost(targetZone, 0, magic, 1));
        } else if ("GlacialLance".equals(key)) {
            if (targetEnemyId != null) {
                dealAttackDamageToEnemy(targetEnemyId, dmg, false);
            }
            triggered.addAll(applyFrost(targetZone, 0, 2, magic));
        } else if ("BlizzardApproaches".equals(key)) {
            for (int z = Math.max(0, targetZone - 1); z <= Math.min(FAR_RIGHT_ZONE, targetZone + 1); z++) {
                triggered.addAll(applyFrost(z, 0, 2, magic));
            }
        } else if ("CrystalGuard".equals(key)) {
            triggered.addAll(applyTerrain(targetZone, TerrainType.FROST, 2));
            int frostZones = countZonesWithTerrain(TerrainType.FROST);
            lastBlockGained += frostZones * magic;
        } else if ("ShatterSpike".equals(key)) {
            if (targetEnemyId != null) {
                dealAttackDamageToEnemy(targetEnemyId, dmg, false);
            }
            triggered.addAll(shatterZone(targetZone, 0, magic));
        } else if ("WhiteLotusHymn".equals(key)) {
            if (countZonesWithTerrain(TerrainType.FROST) > 0) {
                lastHealGained += magic;
            }
            for (int z = 0; z < ZONE_COUNT; z++) {
                if (zones[z].getTerrain() == TerrainType.FROST) {
                    triggered.addAll(applyFrost(z, 0, 2, 1));
                }
            }
        } else if ("EternalFrost".equals(key)) {
            playerPowers.addEternalFrostStacks(1);
            modifiers.addShatterBonusDamage(magic);
            for (int z = 0; z < ZONE_COUNT; z++) {
                triggered.addAll(applyFrost(z, 0, 3, 1));
            }

            // --- SEKIEN (Wildfire Burn & Phoenix Rebirth) ---
        } else if ("SparkStrike".equals(key)) {
            if (targetEnemyId != null) {
                dealAttackDamageToEnemy(targetEnemyId, dmg, false);
            }
            triggered.addAll(applyFlame(targetZone, 0, magic));
        } else if ("CinderSweep".equals(key)) {
            for (int z = Math.max(0, targetZone - 1); z <= Math.min(FAR_RIGHT_ZONE, targetZone + 1); z++) {
                triggered.addAll(applyFlame(z, dmg, magic));
            }
        } else if ("BlazingStarlance".equals(key)) {
            if (targetEnemyId != null) {
                dealAttackDamageToEnemy(targetEnemyId, dmg, false);
            }
            triggered.addAll(applyFlame(targetZone, 0, magic));
            if (targetZone + 1 < ZONE_COUNT) {
                triggered.addAll(applyFlame(targetZone + 1, 0, magic));
            }
        } else if ("EmberReclaim".equals(key)) {
            if (countZonesWithTerrain(TerrainType.FLAME) > 0) {
                lastEnergyGained += 1;
            }
            for (EnemyState enemy : getEnemiesInZone(targetZone)) {
                enemy.applyWildfire(magic);
            }
            triggered.addAll(applyFlame(targetZone, 0, 2));
        } else if ("WildfireArc".equals(key)) {
            for (int z = 0; z < ZONE_COUNT; z++) {
                triggered.addAll(applyFlame(z, dmg, magic));
            }
        } else if ("FlameBladeDescent".equals(key)) {
            boolean bonusIgnite = zones[targetZone].getTerrain() == TerrainType.FLAME;
            if (targetEnemyId != null) {
                EnemyState target = getEnemy(targetEnemyId);
                if (target != null && target.getWildfireStacks() > 0) {
                    bonusIgnite = true;
                }
                dealAttackDamageToEnemy(targetEnemyId, dmg, false);
            }
            playerPowers.addPhoenixEmberStacks(magic);
            triggered.addAll(applyFlame(targetZone, 0, 2));
            if (bonusIgnite) {
                spreadWildfire(targetZone, 2, triggered);
            }
        } else if ("PhoenixAscension".equals(key)) {
            playerPowers.addPhoenixEmberStacks(magic);
            modifiers.addWildfireBonusDamage(magic);
            triggered.addAll(applyFlame(targetZone, 0, 3));

            // --- SHADOW (Rift Displacement, Cliff-Drop & High-Ground Snipe) ---
        } else if ("RiftShove".equals(key) || "GalePulseLeft".equals(key)) {
            if (targetEnemyId != null) {
                dealAttackDamageToEnemy(targetEnemyId, dmg, false);
                triggered.addAll(pushEnemy(targetEnemyId, card.getPushDirection(), magic));
            }
        } else if ("VantageLeap".equals(key)) {
            setZoneElevation(targetZone, TerrainReactions.ELEVATION_HIGH);
            setPlayerZone(targetZone);
            playerPowers.addHighGroundTurns(magic);
        } else if ("ShadowBlade".equals(key)) {
            if (targetEnemyId != null) {
                dealAttackDamageToEnemy(targetEnemyId, dmg, true);
            }
        } else if ("RiftRam".equals(key)) {
            int wallZone = Math.min(FAR_RIGHT_ZONE, targetZone + 1);
            if (wallZone != targetZone) {
                triggered.addAll(applyTerrain(wallZone, TerrainType.WALL, magic));
            }
            if (targetEnemyId != null) {
                dealAttackDamageToEnemy(targetEnemyId, dmg, false);
                triggered.addAll(pushEnemy(targetEnemyId, card.getPushDirection(), 1));
            }
        } else if ("AbyssalSnipe".equals(key)) {
            int chasmZone = Math.min(FAR_RIGHT_ZONE, targetZone + 1);
            if (chasmZone != targetZone) {
                setZoneElevation(chasmZone, TerrainReactions.ELEVATION_CHASM);
            }
            if (targetEnemyId != null) {
                dealAttackDamageToEnemy(targetEnemyId, dmg, false);
                triggered.addAll(pushEnemy(targetEnemyId, 1, magic));
            }
        } else if ("AllShadowsAsOne".equals(key)) {
            List<EnemyState> snapshot = getLivingEnemies();
            for (EnemyState enemy : snapshot) {
                dealAttackDamageToEnemy(enemy.getId(), dmg, false);
                if (enemy.isAlive()) {
                    int dir = enemy.getZone() < CENTER_ZONE ? -1 : 1;
                    triggered.addAll(pushEnemy(enemy.getId(), dir, magic));
                }
            }

            // --- AOIRO (Briar Root, Sustain & Thorn Bulwark) ---
        } else if ("ThornSprout".equals(key) || "BriarSnare".equals(key)) {
            triggered.addAll(applyTerrain(targetZone, TerrainType.VINE, magic));
            if (targetEnemyId != null) {
                EnemyState target = getEnemy(targetEnemyId);
                if (target != null && target.isAlive()) {
                    target.applyBriarRoot(magic, "BriarSnare".equals(key) ? 2 : 1);
                    if ("BriarSnare".equals(key)) {
                        target.applyWeak(1);
                    }
                }
            }
        } else if ("StoneBulwark".equals(key)) {
            int wallZone = targetZone < FAR_RIGHT_ZONE ? targetZone + 1 : targetZone - 1;
            triggered.addAll(applyTerrain(wallZone, TerrainType.WALL, magic));
        } else if ("VenomPierce".equals(key)) {
            int vineCount = countZonesWithTerrain(TerrainType.VINE);
            int totalDmg = dmg + vineCount * magic;
            if (targetEnemyId != null) {
                EnemyState target = getEnemy(targetEnemyId);
                if (target != null && target.isAlive() && target.getBriarRootTurns() > 0) {
                    totalDmg += magic;
                }
                dealAttackDamageToEnemy(targetEnemyId, totalDmg, false);
            }
        } else if ("ParasiticSpread".equals(key)) {
            for (int z = Math.max(0, targetZone - 1); z <= Math.min(FAR_RIGHT_ZONE, targetZone + 1); z++) {
                triggered.addAll(applyTerrain(z, TerrainType.VINE, magic));
            }
        } else if ("ThornBulwark".equals(key)) {
            playerPowers.addThornBulwarkStacks(magic);
            triggered.addAll(applyTerrain(CENTER_ZONE, TerrainType.VINE, 2));
        } else if ("StarDevouringBramble".equals(key)) {
            for (int z = 0; z < ZONE_COUNT; z++) {
                if (zones[z].getTerrain() == TerrainType.NONE) {
                    triggered.addAll(applyTerrain(z, TerrainType.VINE, 2));
                }
            }
            int bonus = countZonesWithTerrain(TerrainType.VINE) * magic;
            for (EnemyState enemy : getLivingEnemies()) {
                enemy.applyBriarRoot(2, 2);
                dealAttackDamageToEnemy(enemy.getId(), dmg + bonus, false);
            }

            // --- ASHEN (Ash Alchemy, Steam/Storm Catalyst & Shattered Realms Tree Convergence) ---
        } else if ("AshCatalyst".equals(key)) {
            triggered.addAll(applyAshOrStorm(targetZone, TerrainType.ASH, 0, magic));
        } else if ("StormConduit".equals(key)) {
            if (targetEnemyId != null) {
                dealAttackDamageToEnemy(targetEnemyId, dmg, false);
            }
            triggered.addAll(applyAshOrStorm(targetZone, TerrainType.STORM, 0, magic));
        } else if ("MistVeil".equals(key)) {
            if (zones[targetZone].getTerrain() == TerrainType.FROST) {
                triggered.addAll(applyFlame(targetZone, 0, 1));
            } else {
                triggered.addAll(applyTerrain(targetZone, TerrainType.FLAME, 1));
                triggered.addAll(applyTerrain(targetZone, TerrainType.FROST, magic));
            }
        } else if ("CinderMistAlchemy".equals(key)) {
            for (int z = Math.max(0, targetZone - 1); z <= Math.min(FAR_RIGHT_ZONE, targetZone + 1); z++) {
                zones[z].setSteamTurns(Math.max(zones[z].getSteamTurns(), magic));
            }
            triggered.addAll(applyAshOrStorm(targetZone, TerrainType.ASH, 0, magic));
        } else if ("TempestArc".equals(key)) {
            for (EnemyState enemy : getLivingEnemies()) {
                dealAttackDamageToEnemy(enemy.getId(), dmg, false);
            }
            boolean triggeredAny = false;
            for (int z = 0; z < ZONE_COUNT; z++) {
                if (zones[z].hasSteam() || zones[z].getTerrain() == TerrainType.FROST) {
                    triggered.addAll(applyAshOrStorm(z, TerrainType.STORM, 0, magic));
                    triggeredAny = true;
                    break;
                }
            }
            if (!triggeredAny) {
                triggered.addAll(applyAshOrStorm(targetZone, TerrainType.STORM, 0, magic));
            }
        } else if ("SolarCataclysm".equals(key)) {
            for (int z = 0; z < ZONE_COUNT; z++) {
                triggered.addAll(applyTerrain(z, TerrainType.VINE, 1));
                triggered.addAll(applyFlame(z, dmg, magic));
            }
        } else if ("ShatteredConvergence".equals(key)) {
            triggered.addAll(applyTerrain(FAR_RIGHT_ZONE, TerrainType.WALL, magic));
            triggered.addAll(applyTerrain(FAR_LEFT_ZONE, TerrainType.FROST, magic));
            triggered.addAll(applyFlame(CENTER_ZONE, 0, magic));
            for (EnemyState enemy : getLivingEnemies()) {
                triggered.addAll(pushEnemy(enemy.getId(), 1, 1));
            }
        } else if ("WorldTreeSanctuary".equals(key)) {
            playerPowers.addWorldTreeStacks(magic);
            modifiers.addAllReactionBonusDamage(magic);
            setZoneElevation(CENTER_ZONE, TerrainReactions.ELEVATION_HIGH);
            playerPowers.addHighGroundTurns(2);
        }

        return triggered;
    }

    /**
     * Applies terrain to a zone and resolves immediate elemental collisions.
     *
     * @param zone target zone index (0..4)
     * @param type terrain type to apply
     * @param duration duration in turns
     * @return list of reactions triggered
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

    private void applyTerrainInternal(int zone,
                                      TerrainType type,
                                      int duration,
                                      List<ReactionEvent> triggered,
                                      boolean allowSpread) {
        ZoneState state = zones[zone];
        TerrainType existing = state.getTerrain();

        if (type == TerrainType.FLAME) {
            if (existing == TerrainType.FROST) {
                triggerSteamMeltdown(zone, triggered);
                return;
            }
            if (existing == TerrainType.VINE) {
                triggerWildfireDetonation(zone, duration, triggered, allowSpread);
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
                triggerSteamMeltdown(zone, triggered);
                return;
            }
            if (existing == TerrainType.STORM || existing == TerrainType.ASH) {
                state.setTerrain(TerrainType.FROST, duration);
                triggerElectrifiedMist(zone, triggered);
                return;
            }
            state.setTerrain(TerrainType.FROST,
                    Math.max(existing == TerrainType.FROST ? state.getDuration() : 0, duration));
            return;
        }

        if (type == TerrainType.VINE) {
            if (existing == TerrainType.FLAME) {
                triggerWildfireDetonation(zone, Math.max(state.getDuration(), 2), triggered, allowSpread);
                return;
            }
            state.setTerrain(TerrainType.VINE,
                    Math.max(existing == TerrainType.VINE ? state.getDuration() : 0, duration));
            for (EnemyState enemy : getEnemiesInZone(zone)) {
                enemy.applyBriarRoot(duration, 1);
            }
            return;
        }

        if (type == TerrainType.WALL) {
            state.setTerrain(TerrainType.WALL,
                    Math.max(existing == TerrainType.WALL ? state.getDuration() : 0, duration));
            return;
        }

        if (type == TerrainType.ASH || type == TerrainType.STORM) {
            boolean conductive = state.hasSteam() || existing == TerrainType.FROST;
            state.setTerrain(type, Math.max(existing == type ? state.getDuration() : 0, duration));
            if (conductive) {
                triggerElectrifiedMist(zone, triggered);
            }
        }
    }

    /**
     * Applies Flame attack damage, Wildfire stacks, enemy-vine detonation, and terrain collision.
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
                dealAttackDamageToEnemy(enemy.getId(), baseDamage, false);
            }
            if (!enemy.isAlive()) {
                continue;
            }
            enemy.applyWildfire(effectiveDuration);
            if (enemy.briarRootTurns > 0 && zones[zone].getTerrain() != TerrainType.VINE) {
                int bonus = TerrainReactions.BASE_WILDFIRE_DETONATION_DAMAGE
                        + modifiers.getWildfireBonusDamage()
                        + modifiers.getAllReactionBonusDamage();
                int dealt = dealDamageInternal(enemy, bonus);
                enemy.briarRootTurns = 0;
                int blk = computeWildfireBonusBlock();
                recordReaction(new ReactionEvent(
                        ReactionType.WILDFIRE, zone, zone, enemy.getId(), bonus, dealt, blk, "enemy_briar=true"
                ), triggered);
            }
        }
        applyTerrainInternal(zone, TerrainType.FLAME, effectiveDuration, triggered, true);
        return triggered;
    }

    /**
     * Applies Frost damage, terrain interaction, and 3-stack Permafrost Shatter resolution.
     */
    public List<ReactionEvent> applyFrost(int zone, int baseDamage, int duration, int frostStacks) {
        validateZone(zone);
        if (baseDamage < 0 || frostStacks < 0) {
            throw new IllegalArgumentException("Damage and frost stacks must not be negative");
        }
        validateDuration(duration);
        int effectiveDuration = Math.max(1, duration);
        List<ReactionEvent> triggered = new ArrayList<ReactionEvent>();
        applyTerrainInternal(zone, TerrainType.FROST, effectiveDuration, triggered, false);
        for (EnemyState enemy : getEnemiesInZone(zone)) {
            if (baseDamage > 0) {
                dealAttackDamageToEnemy(enemy.getId(), baseDamage, false);
            }
            if (!enemy.isAlive()) {
                continue;
            }
            for (int s = 0; s < frostStacks && enemy.isAlive(); s++) {
                applyFrostStackToEnemy(enemy, zone, triggered, TerrainReactions.BASE_PERMAFROST_SHATTER_DAMAGE);
            }
        }
        return triggered;
    }

    /**
     * Applies 1 Frost stack and prematurely triggers Permafrost Shatter if the enemy has
     * at least 2 Frost stacks or is currently Frozen.
     */
    public List<ReactionEvent> shatterZone(int zone, int baseDamage, int shatterBaseDamage) {
        validateZone(zone);
        if (baseDamage < 0 || shatterBaseDamage < 0) {
            throw new IllegalArgumentException("Damage values must not be negative");
        }
        List<ReactionEvent> triggered = new ArrayList<ReactionEvent>();
        for (EnemyState enemy : getEnemiesInZone(zone)) {
            if (baseDamage > 0) {
                dealAttackDamageToEnemy(enemy.getId(), baseDamage, false);
            }
            if (!enemy.isAlive()) {
                continue;
            }
            int beforeCount = triggered.size();
            applyFrostStackToEnemy(enemy, zone, triggered, shatterBaseDamage);
            if (enemy.isAlive() && triggered.size() == beforeCount
                    && (enemy.isFrozen() || enemy.getFrostStacks() >= 2)) {
                triggerPermafrostShatter(enemy, zone, shatterBaseDamage, triggered);
            }
        }
        return triggered;
    }

    /**
     * Applies Ash or Storm terrain to a zone, triggering Electrified Mist if conductive.
     */
    public List<ReactionEvent> applyAshOrStorm(int zone, TerrainType type, int baseDamage, int duration) {
        validateZone(zone);
        if (type != TerrainType.ASH && type != TerrainType.STORM) {
            throw new IllegalArgumentException("Expected ASH or STORM terrain type: " + type);
        }
        if (baseDamage < 0) {
            throw new IllegalArgumentException("Base damage must not be negative");
        }
        validateDuration(duration);
        List<ReactionEvent> triggered = new ArrayList<ReactionEvent>();
        for (EnemyState enemy : getEnemiesInZone(zone)) {
            if (baseDamage > 0) {
                dealAttackDamageToEnemy(enemy.getId(), baseDamage, false);
            }
        }
        applyTerrainInternal(zone, type, Math.max(1, duration), triggered, false);
        return triggered;
    }

    private void applyFrostStackToEnemy(EnemyState enemy,
                                        int zone,
                                        List<ReactionEvent> triggered,
                                        int shatterBaseDamage) {
        enemy.frostStacks += 1;
        if (enemy.frostStacks >= TerrainReactions.FREEZE_STACK_THRESHOLD) {
            triggerPermafrostShatter(enemy, zone, shatterBaseDamage, triggered);
        }
    }

    private void triggerPermafrostShatter(EnemyState enemy,
                                          int zone,
                                          int shatterBaseDamage,
                                          List<ReactionEvent> triggered) {
        int power = shatterBaseDamage
                + modifiers.getShatterBonusDamage()
                + modifiers.getAllReactionBonusDamage();
        enemy.frozenTurns = Math.max(enemy.frozenTurns, 1);
        enemy.frostStacks = 0;
        if (modifiers.isGlacialCoreWeak()) {
            enemy.applyWeak(1);
        }
        int dealt = dealDamageInternal(enemy, power);
        recordReaction(new ReactionEvent(
                ReactionType.PERMAFROST_SHATTER,
                zone,
                zone,
                enemy.getId(),
                power,
                dealt,
                0,
                "freeze=1,power=" + power
        ), triggered);
    }

    private void triggerSteamMeltdown(int zone, List<ReactionEvent> triggered) {
        ZoneState state = zones[zone];
        state.clearTerrain();
        state.setSteamTurns(Math.max(state.getSteamTurns(), TerrainReactions.BASE_STEAM_VEIL_TURNS));
        int scaldPower = TerrainReactions.BASE_STEAM_MELTDOWN_DAMAGE + modifiers.getAllReactionBonusDamage();
        int totalDealt = 0;
        for (EnemyState enemy : getEnemiesInZone(zone)) {
            totalDealt += dealDamageInternal(enemy, scaldPower);
            if (enemy.isAlive()) {
                enemy.applyVulnerable(TerrainReactions.BASE_STEAM_VULNERABLE_TURNS);
                enemy.applyWeak(TerrainReactions.BASE_STEAM_WEAK_TURNS);
            }
        }
        int blockBonus = modifiers.getSteamBlockGain();
        recordReaction(new ReactionEvent(
                ReactionType.STEAM_MELTDOWN,
                zone,
                zone,
                null,
                scaldPower,
                totalDealt,
                blockBonus,
                "steam_turns=" + state.getSteamTurns() + ",vuln=" + TerrainReactions.BASE_STEAM_VULNERABLE_TURNS
        ), triggered);
    }

    private void triggerWildfireDetonation(int zone,
                                           int flameDuration,
                                           List<ReactionEvent> triggered,
                                           boolean allowSpread) {
        ZoneState state = zones[zone];
        int power = TerrainReactions.BASE_WILDFIRE_DETONATION_DAMAGE
                + modifiers.getWildfireBonusDamage()
                + modifiers.getAllReactionBonusDamage();
        int totalDealt = 0;
        for (EnemyState enemy : getEnemiesInZone(zone)) {
            totalDealt += dealDamageInternal(enemy, power);
            if (enemy.isAlive()) {
                enemy.briarRootTurns = 0;
                enemy.applyWildfire(2);
            }
        }
        state.setTerrain(TerrainType.FLAME, Math.max(1, flameDuration));
        int blk = computeWildfireBonusBlock();
        recordReaction(new ReactionEvent(
                ReactionType.WILDFIRE,
                zone,
                zone,
                null,
                power,
                totalDealt,
                blk,
                "detonation=true,power=" + power
        ), triggered);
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
                int spreadPower = TerrainReactions.BASE_WILDFIRE_SPREAD_DAMAGE
                        + modifiers.getWildfireBonusDamage()
                        + modifiers.getAllReactionBonusDamage();
                int totalDealt = 0;
                for (EnemyState enemy : getEnemiesInZone(n)) {
                    totalDealt += dealDamageInternal(enemy, spreadPower);
                    if (enemy.isAlive()) {
                        enemy.applyWildfire(1);
                    }
                }
                int blk = computeWildfireBonusBlock();
                recordReaction(new ReactionEvent(
                        ReactionType.WILDFIRE,
                        sourceZone,
                        n,
                        null,
                        spreadPower,
                        totalDealt,
                        blk,
                        "spread=true"
                ), triggered);
                if (neighborTerrain == TerrainType.VINE) {
                    triggerWildfireDetonation(n, duration, triggered, false);
                } else {
                    zones[n].setTerrain(TerrainType.FLAME, duration);
                }
            }
        }
    }

    private int computeWildfireBonusBlock() {
        return playerPowers.getPhoenixEmberStacks() > 0 ? 3 : 0;
    }

    private void triggerElectrifiedMist(int originZone, List<ReactionEvent> triggered) {
        int power = TerrainReactions.BASE_ELECTRIFIED_MIST_DAMAGE
                + modifiers.getElectrifiedMistBonusDamage()
                + modifiers.getAllReactionBonusDamage();

        // Discover contiguous conductive zones (STEAM, FROST, ASH, STORM) spreading out from originZone.
        List<Integer> chainOrder = new ArrayList<Integer>();
        int[] prevByZone = new int[ZONE_COUNT];
        for (int i = 0; i < ZONE_COUNT; i++) {
            prevByZone[i] = originZone;
        }
        chainOrder.add(Integer.valueOf(originZone));

        int leftBound = originZone;
        while (leftBound - 1 >= 0 && isConductiveZone(leftBound - 1)) {
            prevByZone[leftBound - 1] = leftBound;
            leftBound--;
            chainOrder.add(Integer.valueOf(leftBound));
        }
        if (modifiers.getElectrifiedMistExtraRange() > 0 && leftBound - 1 >= 0) {
            prevByZone[leftBound - 1] = leftBound;
            leftBound--;
            chainOrder.add(Integer.valueOf(leftBound));
        }

        int rightBound = originZone;
        while (rightBound + 1 < ZONE_COUNT && isConductiveZone(rightBound + 1)) {
            prevByZone[rightBound + 1] = rightBound;
            rightBound++;
            chainOrder.add(Integer.valueOf(rightBound));
        }
        if (modifiers.getElectrifiedMistExtraRange() > 0 && rightBound + 1 < ZONE_COUNT) {
            prevByZone[rightBound + 1] = rightBound;
            rightBound++;
            chainOrder.add(Integer.valueOf(rightBound));
        }

        for (Integer zObj : chainOrder) {
            int z = zObj.intValue();
            int totalDealt = 0;
            for (EnemyState enemy : getEnemiesInZone(z)) {
                totalDealt += dealDamageInternal(enemy, power);
            }
            if (zones[z].hasSteam()) {
                zones[z].setSteamTurns(0);
            }
            recordReaction(new ReactionEvent(
                    ReactionType.ELECTRIFIED_MIST,
                    prevByZone[z],
                    z,
                    null,
                    power,
                    totalDealt,
                    0,
                    "chain_size=" + chainOrder.size()
            ), triggered);
        }
    }

    private boolean isConductiveZone(int zone) {
        ZoneState s = zones[zone];
        TerrainType t = s.getTerrain();
        return s.hasSteam() || t == TerrainType.FROST || t == TerrainType.STORM || t == TerrainType.ASH;
    }

    /**
     * Pushes an enemy left ({@code -1}) or right ({@code +1}) by one zone.
     */
    public List<ReactionEvent> pushEnemy(String enemyId, int direction) {
        return pushEnemy(enemyId, direction, 1);
    }

    /**
     * Pushes an enemy left ({@code -1}) or right ({@code +1}) up to {@code steps} zones,
     * resolving Wall Slam (Wall/Edge), Briar Bind (Vine), and Cliff-Drop (Chasm -1).
     *
     * @param enemyId target enemy identifier
     * @param direction {@code -1} (left) or {@code +1} (right)
     * @param steps positive number of push steps
     * @return list of triggered reaction events
     */
    public List<ReactionEvent> pushEnemy(String enemyId, int direction, int steps) {
        if (direction != -1 && direction != 1) {
            throw new IllegalArgumentException("Push direction must be -1 or +1: " + direction);
        }
        if (steps <= 0) {
            throw new IllegalArgumentException("Push steps must be positive: " + steps);
        }
        EnemyState enemy = requireEnemy(enemyId);
        List<ReactionEvent> triggered = new ArrayList<ReactionEvent>();
        if (!enemy.isAlive()) {
            return triggered;
        }

        for (int s = 0; s < steps && enemy.isAlive(); s++) {
            int currentZone = enemy.getZone();
            int targetZone = currentZone + direction;

            // Edge impact triggers Wall Slam (boundary impact + stun).
            if (targetZone < 0 || targetZone >= ZONE_COUNT) {
                int power = TerrainReactions.BASE_WALL_SLAM_DAMAGE
                        + modifiers.getWallSlamBonusDamage()
                        + modifiers.getAllReactionBonusDamage();
                int dealt = dealDamageInternal(enemy, power);
                if (enemy.isAlive()) {
                    enemy.applyStun(TerrainReactions.BASE_WALL_SLAM_STUN_TURNS);
                    enemy.applyVulnerable(TerrainReactions.BASE_WALL_SLAM_VULNERABLE_TURNS);
                }
                recordReaction(new ReactionEvent(
                        ReactionType.WALL_SLAM,
                        currentZone,
                        currentZone,
                        enemy.getId(),
                        power,
                        dealt,
                        0,
                        "edge=true,dir=" + direction
                ), triggered);
                break;
            }

            // Wall collision keeps enemy in currentZone and triggers Wall Slam + Stun + Vulnerable.
            if (zones[targetZone].getTerrain() == TerrainType.WALL) {
                int power = TerrainReactions.BASE_WALL_SLAM_DAMAGE
                        + modifiers.getWallSlamBonusDamage()
                        + modifiers.getAllReactionBonusDamage();
                int dealt = dealDamageInternal(enemy, power);
                if (enemy.isAlive()) {
                    enemy.applyStun(TerrainReactions.BASE_WALL_SLAM_STUN_TURNS);
                    enemy.applyVulnerable(TerrainReactions.BASE_WALL_SLAM_VULNERABLE_TURNS);
                }
                recordReaction(new ReactionEvent(
                        ReactionType.WALL_SLAM,
                        currentZone,
                        targetZone,
                        enemy.getId(),
                        power,
                        dealt,
                        0,
                        "wall_zone=" + targetZone
                ), triggered);
                break;
            }

            // Move enemy into targetZone.
            enemy.zone = targetZone;

            // Chasm (-1) cliff-drop hazard inflicts heavy plunge damage and Vulnerable.
            if (zones[targetZone].isChasm()) {
                int dropPower = TerrainReactions.BASE_CLIFF_DROP_DAMAGE + modifiers.getWallSlamBonusDamage();
                int dropDealt = dealDamageInternal(enemy, dropPower);
                lastCliffDropDamage += dropDealt;
                lastCliffDropEnemyIds.add(enemy.getId());
                if (enemy.isAlive()) {
                    enemy.applyVulnerable(2);
                }
            }

            // Pushing into VINE triggers Briar Bind (Root + Bleed) and halts displacement.
            if (enemy.isAlive() && zones[targetZone].getTerrain() == TerrainType.VINE) {
                int power = TerrainReactions.BASE_BRIAR_BIND_DAMAGE
                        + modifiers.getBriarBonusDamage()
                        + modifiers.getAllReactionBonusDamage();
                int dealt = dealDamageInternal(enemy, power);
                if (enemy.isAlive()) {
                    enemy.applyBriarRoot(TerrainReactions.BASE_BRIAR_ROOT_TURNS,
                            TerrainReactions.BASE_BRIAR_BLEED_STACKS);
                }
                int blk = modifiers.getBriarBlockGain() + playerPowers.getThornBulwarkStacks();
                recordReaction(new ReactionEvent(
                        ReactionType.BRIAR_BIND,
                        currentZone,
                        targetZone,
                        enemy.getId(),
                        power,
                        dealt,
                        blk,
                        "root=" + TerrainReactions.BASE_BRIAR_ROOT_TURNS
                ), triggered);
                break;
            }
        }
        return triggered;
    }

    /**
     * Moves an enemy directly to a valid zone without triggering push impact reactions.
     */
    public void moveEnemy(String enemyId, int targetZone) {
        validateZone(targetZone);
        EnemyState enemy = requireEnemy(enemyId);
        enemy.zone = targetZone;
        if (zones[targetZone].getTerrain() == TerrainType.VINE) {
            enemy.applyBriarRoot(Math.max(1, zones[targetZone].getDuration()), 1);
        }
    }

    /**
     * Deals direct attack damage respecting High Ground (+25%, or +50% for ShadowBlade),
     * Vulnerable (+50% floor), and Block.
     */
    public int dealAttackDamageToEnemy(String enemyId, int baseDamage, boolean doubleHighGround) {
        EnemyState enemy = requireEnemy(enemyId);
        if (baseDamage < 0) {
            throw new IllegalArgumentException("Damage must not be negative: " + baseDamage);
        }
        if (baseDamage == 0 || !enemy.isAlive()) {
            return 0;
        }
        int scaled = baseDamage;
        if (hasHighGroundAdvantage(enemy.getZone())) {
            scaled = doubleHighGround
                    ? (scaled * 3) / 2
                    : TerrainReactions.applyHighGroundBonus(scaled);
        }
        return dealDamageInternal(enemy, scaled);
    }

    /**
     * Deals raw non-elevation-scaled damage respecting Vulnerable (+50% floor) and Block.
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
     * Checks whether Phoenix Ember saves the player from a lethal blow, consuming stacks once per combat.
     *
     * @param incomingHpAfterBlow player HP after taking damage (<= 0 means lethal)
     * @return revived HP (> 0) if Phoenix Rebirth triggered, or {@code incomingHpAfterBlow} unchanged
     */
    public int triggerPhoenixRebirthIfLethal(int incomingHpAfterBlow) {
        lastRebirthReactions.clear();
        if (incomingHpAfterBlow <= 0
                && playerPowers.getPhoenixEmberStacks() > 0
                && !playerPowers.isPhoenixRebirthUsed()) {
            int reviveHp = Math.max(8, playerPowers.getPhoenixEmberStacks() * 3);
            playerPowers.phoenixRebirthUsed = true;
            playerPowers.phoenixEmberStacks = 0;
            for (int z = 0; z < ZONE_COUNT; z++) {
                lastRebirthReactions.addAll(applyFlame(z, 6, 2));
            }
            return reviveHp;
        }
        return incomingHpAfterBlow;
    }

    /**
     * Advances turn counters for statuses, powers, terrains, and steam clouds.
     */
    public void advanceTurn() {
        advanceTurnWithEvents();
    }

    /**
     * Advances turn counters and returns per-turn Wildfire burn and Briar bleed damage events.
     * Also captures any turn-start reactions (such as Eternal Frost) into {@link #getLastTurnStartReactions()}.
     */
    public List<TurnTickEvent> advanceTurnWithEvents() {
        clearActionCounters();
        lastTurnStartReactions.clear();
        List<TurnTickEvent> ticks = new ArrayList<TurnTickEvent>();
        for (EnemyState enemy : enemies.values()) {
            if (!enemy.isAlive()) {
                continue;
            }
            if (enemy.wildfireStacks > 0) {
                int dealt = dealDamageInternal(enemy, TerrainReactions.BASE_WILDFIRE_TICK_DAMAGE);
                if (dealt > 0) {
                    ticks.add(new TurnTickEvent(enemy.getId(), enemy.getZone(), dealt, "WILDFIRE"));
                }
                enemy.wildfireStacks -= 1;
            }
            if (enemy.isAlive() && enemy.bleedStacks > 0) {
                int dealt = dealDamageInternal(enemy, TerrainReactions.BASE_BRIAR_BLEED_TICK_DAMAGE);
                if (dealt > 0) {
                    ticks.add(new TurnTickEvent(enemy.getId(), enemy.getZone(), dealt, "BRIAR_BLEED"));
                    if (playerPowers.getThornBulwarkStacks() > 0) {
                        lastBlockGained += playerPowers.getThornBulwarkStacks();
                    }
                }
                enemy.bleedStacks -= 1;
            }
            if (enemy.briarRootTurns > 0) {
                enemy.briarRootTurns -= 1;
            }
            if (enemy.frozenTurns > 0) {
                enemy.frozenTurns -= 1;
            }
            if (enemy.stunnedTurns > 0) {
                enemy.stunnedTurns -= 1;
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

        if (playerPowers.highGroundTurns > 0) {
            playerPowers.highGroundTurns -= 1;
        }

        // Reset per-turn reaction tracking before new turn-start triggers resolve.
        reactionsThisTurn = 0;
        distinctReactionsThisTurn.clear();
        crucibleTriggeredThisTurn = false;

        if (playerPowers.eternalFrostStacks > 0) {
            Set<Integer> occupiedZones = new LinkedHashSet<Integer>();
            for (EnemyState enemy : getLivingEnemies()) {
                occupiedZones.add(Integer.valueOf(enemy.getZone()));
            }
            for (Integer zObj : occupiedZones) {
                lastTurnStartReactions.addAll(applyFrost(zObj.intValue(), 0, 2, playerPowers.eternalFrostStacks));
            }
        }
        if (playerPowers.thornBulwarkStacks > 0 && zones[CENTER_ZONE].getTerrain() == TerrainType.NONE) {
            zones[CENTER_ZONE].setTerrain(TerrainType.VINE, 2);
        }

        return ticks;
    }

    private void recordReaction(ReactionEvent event, List<ReactionEvent> triggered) {
        reactionsThisTurn += 1;
        distinctReactionsThisTurn.add(event.getReaction());

        int extraBlock = event.getBlockGained();
        if (reactionsThisTurn == 1 && modifiers.getFirstReactionBlock() > 0) {
            extraBlock += modifiers.getFirstReactionBlock();
        }
        if (playerPowers.getWorldTreeStacks() > 0) {
            extraBlock += playerPowers.getWorldTreeStacks();
        }
        if (extraBlock > 0) {
            lastBlockGained += extraBlock;
        }
        if (modifiers.isAstralCrucibleEnabled()
                && !crucibleTriggeredThisTurn
                && distinctReactionsThisTurn.size() >= 2) {
            crucibleTriggeredThisTurn = true;
            lastEnergyGained += 1;
            lastCardsDrawn += 1;
        }

        ReactionEvent enriched = extraBlock == event.getBlockGained()
                ? event
                : new ReactionEvent(event.getReaction(), event.getSourceZone(), event.getTargetZone(),
                        event.getTargetEnemyId(), event.getPerTargetDamage(), event.getDamageDealt(),
                        extraBlock, event.getNote());
        reactionLog.add(enriched);
        triggered.add(enriched);
    }
}
