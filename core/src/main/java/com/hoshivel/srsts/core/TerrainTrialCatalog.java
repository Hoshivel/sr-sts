package com.hoshivel.srsts.core;

import com.hoshivel.srsts.core.TerrainBattlefield.EnemyState;
import com.hoshivel.srsts.core.TerrainReactions.ReactionEvent;
import com.hoshivel.srsts.core.TerrainReactions.ReactionType;
import com.hoshivel.srsts.core.TerrainReactions.TerrainType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 8-Stage Solvable Tactical Puzzle Trials embedded in {@code core/} for interactive
 * sandbox play inside the ModPanel and exhaustive DFS verification (24/24 stars,
 * zero sub-par shortcuts, zero reaction-bypass cheese, and AFK defeat guarantee).
 */
public final class TerrainTrialCatalog {
    public static final int STAGE_COUNT = 8;
    public static final int MAX_STARS_PER_STAGE = 3;
    public static final int TOTAL_MAX_STARS = STAGE_COUNT * MAX_STARS_PER_STAGE;

    /**
     * Initial zone configuration for a puzzle trial.
     */
    public static final class ZoneSetup {
        private final int zone;
        private final int elevation;
        private final TerrainType terrain;
        private final int duration;
        private final int steamTurns;

        public ZoneSetup(int zone, int elevation, TerrainType terrain, int duration, int steamTurns) {
            TerrainBattlefield.validateZone(zone);
            this.zone = zone;
            this.elevation = TerrainReactions.clampElevation(elevation);
            this.terrain = terrain == null ? TerrainType.NONE : terrain;
            this.duration = Math.max(0, duration);
            this.steamTurns = Math.max(0, steamTurns);
        }

        public int getZone() {
            return zone;
        }

        public int getElevation() {
            return elevation;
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
    }

    /**
     * Initial enemy setup for a puzzle trial.
     */
    public static final class TrialEnemySetup {
        private final String id;
        private final String name;
        private final int hp;
        private final int zone;
        private final int initialFrostStacks;
        private final int attackDamage;

        public TrialEnemySetup(String id, String name, int hp, int zone,
                               int initialFrostStacks, int attackDamage) {
            TerrainBattlefield.validateZone(zone);
            this.id = id;
            this.name = name;
            this.hp = hp;
            this.zone = zone;
            this.initialFrostStacks = Math.max(0, initialFrostStacks);
            this.attackDamage = Math.max(1, attackDamage);
        }

        public String getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public int getHp() {
            return hp;
        }

        public int getZone() {
            return zone;
        }

        public int getInitialFrostStacks() {
            return initialFrostStacks;
        }

        public int getAttackDamage() {
            return attackDamage;
        }
    }

    /**
     * Immutable specification for one of the 8 tactical puzzle trials.
     */
    public static final class TrialDefinition {
        private final int stageNumber;
        private final String id;
        private final String title;
        private final String objective;
        private final int playerHp;
        private final int startingEnergy;
        private final int parCards;
        private final List<ZoneSetup> zones;
        private final List<TrialEnemySetup> enemies;
        private final List<String> handCardIds;
        private final List<ReactionType> requiredReactions;
        private final boolean requireHighGround;
        private final boolean requireCliffDrop;

        TrialDefinition(int stageNumber,
                        String id,
                        String title,
                        String objective,
                        int playerHp,
                        int startingEnergy,
                        int parCards,
                        List<ZoneSetup> zones,
                        List<TrialEnemySetup> enemies,
                        List<String> handCardIds,
                        List<ReactionType> requiredReactions,
                        boolean requireHighGround,
                        boolean requireCliffDrop) {
            this.stageNumber = stageNumber;
            this.id = id;
            this.title = title;
            this.objective = objective;
            this.playerHp = playerHp;
            this.startingEnergy = startingEnergy;
            this.parCards = parCards;
            this.zones = Collections.unmodifiableList(new ArrayList<ZoneSetup>(zones));
            this.enemies = Collections.unmodifiableList(new ArrayList<TrialEnemySetup>(enemies));
            this.handCardIds = Collections.unmodifiableList(new ArrayList<String>(handCardIds));
            this.requiredReactions = Collections.unmodifiableList(new ArrayList<ReactionType>(requiredReactions));
            this.requireHighGround = requireHighGround;
            this.requireCliffDrop = requireCliffDrop;
        }

        public int getStageNumber() {
            return stageNumber;
        }

        public String getId() {
            return id;
        }

        public String getTitle() {
            return title;
        }

        public String getObjective() {
            return objective;
        }

        public int getPlayerHp() {
            return playerHp;
        }

        public int getStartingEnergy() {
            return startingEnergy;
        }

        public int getParCards() {
            return parCards;
        }

        public List<ZoneSetup> getZones() {
            return zones;
        }

        public List<TrialEnemySetup> getEnemies() {
            return enemies;
        }

        public List<String> getHandCardIds() {
            return handCardIds;
        }

        public List<ReactionType> getRequiredReactions() {
            return requiredReactions;
        }

        public boolean isRequireHighGround() {
            return requireHighGround;
        }

        public boolean isRequireCliffDrop() {
            return requireCliffDrop;
        }

        /**
         * Builds a fresh 5-zone {@link TerrainBattlefield} initialized to this trial's board state.
         */
        public TerrainBattlefield createBattlefield() {
            TerrainBattlefield bf = new TerrainBattlefield();
            for (ZoneSetup zs : zones) {
                bf.setZoneElevation(zs.getZone(), zs.getElevation());
                if (zs.getTerrain() != TerrainType.NONE && zs.getDuration() > 0) {
                    bf.applyTerrain(zs.getZone(), zs.getTerrain(), zs.getDuration());
                }
                if (zs.getSteamTurns() > 0) {
                    bf.setZoneSteam(zs.getZone(), zs.getSteamTurns());
                }
            }
            for (TrialEnemySetup es : enemies) {
                EnemyState enemy = bf.addEnemy(es.getId(), es.getName(), es.getHp(), es.getZone());
                if (es.getInitialFrostStacks() > 0) {
                    enemy.setFrostStacks(es.getInitialFrostStacks());
                }
            }
            bf.clearReactionLog();
            return bf;
        }
    }

    /**
     * Single deterministic card play step in a trial solution.
     */
    public static final class TrialStep {
        private final String cardId;
        private final String targetEnemyId;
        private final int targetZone;

        public TrialStep(String cardId, String targetEnemyId, int targetZone) {
            this.cardId = cardId;
            this.targetEnemyId = targetEnemyId;
            this.targetZone = targetZone;
        }

        public String getCardId() {
            return cardId;
        }

        public String getTargetEnemyId() {
            return targetEnemyId;
        }

        public int getTargetZone() {
            return targetZone;
        }

        @Override
        public String toString() {
            SrCardCatalog.CardDefinition def = SrCardCatalog.getCard(cardId);
            return def.getKey() + "@Z" + targetZone
                    + (targetEnemyId != null ? "(" + targetEnemyId + ")" : "");
        }
    }

    /**
     * Exhaustive DFS verification report for a single trial stage.
     */
    public static final class TrialSolveReport {
        private final int stageNumber;
        private final String trialId;
        private final boolean solvable;
        private final int optimalStars;
        private final int minWinningCards;
        private final int totalWinningLines;
        private final int subParShortcutCount;
        private final int reactionBypassWinCount;
        private final List<TrialStep> bestLine;
        private final Set<ReactionType> bestLineReactions;

        TrialSolveReport(int stageNumber,
                         String trialId,
                         boolean solvable,
                         int optimalStars,
                         int minWinningCards,
                         int totalWinningLines,
                         int subParShortcutCount,
                         int reactionBypassWinCount,
                         List<TrialStep> bestLine,
                         Set<ReactionType> bestLineReactions) {
            this.stageNumber = stageNumber;
            this.trialId = trialId;
            this.solvable = solvable;
            this.optimalStars = optimalStars;
            this.minWinningCards = minWinningCards;
            this.totalWinningLines = totalWinningLines;
            this.subParShortcutCount = subParShortcutCount;
            this.reactionBypassWinCount = reactionBypassWinCount;
            this.bestLine = Collections.unmodifiableList(new ArrayList<TrialStep>(bestLine));
            this.bestLineReactions = Collections.unmodifiableSet(new LinkedHashSet<ReactionType>(bestLineReactions));
        }

        public int getStageNumber() {
            return stageNumber;
        }

        public String getTrialId() {
            return trialId;
        }

        public boolean isSolvable() {
            return solvable;
        }

        public int getOptimalStars() {
            return optimalStars;
        }

        public int getMinWinningCards() {
            return minWinningCards;
        }

        public int getTotalWinningLines() {
            return totalWinningLines;
        }

        public int getSubParShortcutCount() {
            return subParShortcutCount;
        }

        public int getReactionBypassWinCount() {
            return reactionBypassWinCount;
        }

        public List<TrialStep> getBestLine() {
            return bestLine;
        }

        public Set<ReactionType> getBestLineReactions() {
            return bestLineReactions;
        }

        public String formatSummary() {
            StringBuilder sb = new StringBuilder();
            sb.append("Stage ").append(stageNumber).append(" [")
                    .append(optimalStars).append("/3*]: ");
            for (int i = 0; i < bestLine.size(); i++) {
                if (i > 0) {
                    sb.append(" -> ");
                }
                sb.append(bestLine.get(i).toString());
            }
            return sb.toString();
        }
    }

    private static final List<TrialDefinition> ALL_TRIALS;
    private static final Map<String, TrialDefinition> TRIALS_BY_ID;

    static {
        List<TrialDefinition> list = new ArrayList<TrialDefinition>(STAGE_COUNT);

        // Stage 1: Wildfire Ignition (FLAME + VINE detonation & AoE spread)
        list.add(new TrialDefinition(
                1,
                "trial_01_wildfire",
                "Trial I: Wildfire Ignition",
                "Ignite Vine zones to chain Wildfire across Zones 1-2 in 2 cards.",
                12, 2, 2,
                Arrays.asList(
                        new ZoneSetup(1, 0, TerrainType.VINE, 2, 0),
                        new ZoneSetup(2, 0, TerrainType.VINE, 2, 0)
                ),
                Arrays.asList(
                        new TrialEnemySetup("e1", "Bramble Slime", 18, 1, 0, 14),
                        new TrialEnemySetup("e2", "Spore Stalker", 15, 2, 0, 14)
                ),
                Arrays.asList("sr_sts:SparkStrike", "sr_sts:CinderSweep"),
                Collections.singletonList(ReactionType.WILDFIRE),
                false, false
        ));

        // Stage 2: Permafrost Shatter (3-stack Frost -> Freeze + burst shatter)
        list.add(new TrialDefinition(
                2,
                "trial_02_permafrost",
                "Trial II: Permafrost Shatter",
                "Build 3 Frost stacks to trigger Freeze and Permafrost Shatter in 2 cards.",
                12, 2, 2,
                Collections.singletonList(new ZoneSetup(2, 0, TerrainType.FROST, 2, 0)),
                Collections.singletonList(new TrialEnemySetup("e1", "Frost Golem", 27, 2, 1, 16)),
                Arrays.asList("sr_sts:GlacialLance", "sr_sts:ShatterSpike", "sr_sts:FrostWard"),
                Collections.singletonList(ReactionType.PERMAFROST_SHATTER),
                false, false
        ));

        // Stage 3: Steam Meltdown (FLAME + FROST -> Steam Veil + Vulnerable sequencing)
        list.add(new TrialDefinition(
                3,
                "trial_03_steam_meltdown",
                "Trial III: Steam Meltdown",
                "Trigger Steam Meltdown first for Vulnerable, then finish with Flame Blade.",
                12, 3, 2,
                Collections.singletonList(new ZoneSetup(2, 0, TerrainType.FROST, 2, 0)),
                Collections.singletonList(new TrialEnemySetup("e1", "Steam Colossus", 28, 2, 0, 16)),
                Arrays.asList("sr_sts:SparkStrike", "sr_sts:FlameBladeDescent"),
                Collections.singletonList(ReactionType.STEAM_MELTDOWN),
                false, false
        ));

        // Stage 4: Briar Bind (Rift push into VINE -> Root + Bleed + Venom Pierce lethal)
        list.add(new TrialDefinition(
                4,
                "trial_04_briar_bind",
                "Trial IV: Briar Bind",
                "Rift-push into Vine for Briar Bind Root, then execute with Venom Pierce.",
                12, 2, 2,
                Collections.singletonList(new ZoneSetup(3, 0, TerrainType.VINE, 3, 0)),
                Collections.singletonList(new TrialEnemySetup("e1", "Iron Vanguard", 26, 2, 0, 16)),
                Arrays.asList("sr_sts:RiftShove", "sr_sts:VenomPierce"),
                Collections.singletonList(ReactionType.BRIAR_BIND),
                false, false
        ));

        // Stage 5: Wall Slam Ambush (Erect WALL -> Rift push -> Vulnerable Shadow Blade)
        list.add(new TrialDefinition(
                5,
                "trial_05_wall_slam",
                "Trial V: Wall Slam Ambush",
                "Raise a Stone Bulwark, slam the enemy into it, then finish with Shadow Blade.",
                12, 3, 3,
                Collections.<ZoneSetup>emptyList(),
                Collections.singletonList(new TrialEnemySetup("e1", "Spire Warden", 27, 2, 0, 16)),
                Arrays.asList("sr_sts:StoneBulwark", "sr_sts:RiftShove", "sr_sts:ShadowBlade"),
                Collections.singletonList(ReactionType.WALL_SLAM),
                false, false
        ));

        // Stage 6: Electrified Mist Chain (STORM + STEAM/FROST multi-zone lightning arc)
        list.add(new TrialDefinition(
                6,
                "trial_06_electrified_mist",
                "Trial VI: Electrified Mist",
                "Arc Electrified Mist across Frost and Steam zones to sweep all 3 foes in 2 cards.",
                12, 3, 2,
                Arrays.asList(
                        new ZoneSetup(1, 0, TerrainType.FROST, 2, 0),
                        new ZoneSetup(2, 0, TerrainType.NONE, 0, 2),
                        new ZoneSetup(3, 0, TerrainType.FROST, 2, 0)
                ),
                Arrays.asList(
                        new TrialEnemySetup("e1", "Mist Acolyte", 18, 1, 0, 14),
                        new TrialEnemySetup("e2", "Conduit Construct", 24, 2, 0, 14),
                        new TrialEnemySetup("e3", "Frost Acolyte", 18, 3, 0, 14)
                ),
                Arrays.asList("sr_sts:StormConduit", "sr_sts:TempestArc"),
                Collections.singletonList(ReactionType.ELECTRIFIED_MIST),
                false, false
        ));

        // Stage 7: High Ground & Chasm Cliff-Drop (Elevation +1 +25% & Chasm -1 hazard)
        list.add(new TrialDefinition(
                7,
                "trial_07_high_ground_chasm",
                "Trial VII: High Ground & Chasm",
                "Seize High Ground (+25%), shove target into the Chasm (-1), then Shadow Blade.",
                12, 3, 3,
                Arrays.asList(
                        new ZoneSetup(3, TerrainReactions.ELEVATION_CHASM, TerrainType.NONE, 0, 0),
                        new ZoneSetup(4, 0, TerrainType.WALL, 3, 0)
                ),
                Collections.singletonList(new TrialEnemySetup("e1", "Abyssal Sentinel", 36, 2, 0, 16)),
                Arrays.asList("sr_sts:VantageLeap", "sr_sts:RiftShove", "sr_sts:ShadowBlade"),
                Collections.<ReactionType>emptyList(),
                true, true
        ));

        // Stage 8: Shattered Realms Tree Convergence (Wildfire + Electrified Mist + Wall Slam)
        list.add(new TrialDefinition(
                8,
                "trial_08_world_tree_convergence",
                "Trial VIII: Shattered Realms Tree Convergence",
                "Chain Wildfire, Electrified Mist, and Wall Slam across all 5 zones in 3 cards.",
                12, 3, 3,
                Arrays.asList(
                        new ZoneSetup(1, 0, TerrainType.VINE, 2, 0),
                        new ZoneSetup(2, 0, TerrainType.FROST, 2, 0),
                        new ZoneSetup(3, 0, TerrainType.NONE, 0, 2),
                        new ZoneSetup(4, 0, TerrainType.WALL, 3, 0)
                ),
                Arrays.asList(
                        new TrialEnemySetup("e1", "Briar Fiend", 16, 1, 0, 14),
                        new TrialEnemySetup("e2", "Frost Sentinel", 9, 2, 0, 14),
                        new TrialEnemySetup("e3", "Storm Warden", 25, 3, 0, 14)
                ),
                Arrays.asList("sr_sts:SparkStrike", "sr_sts:StormConduit", "sr_sts:RiftShove"),
                Arrays.asList(ReactionType.WILDFIRE, ReactionType.ELECTRIFIED_MIST, ReactionType.WALL_SLAM),
                false, false
        ));

        ALL_TRIALS = Collections.unmodifiableList(list);
        Map<String, TrialDefinition> byId = new LinkedHashMap<String, TrialDefinition>();
        for (TrialDefinition def : list) {
            byId.put(def.getId(), def);
        }
        TRIALS_BY_ID = Collections.unmodifiableMap(byId);
    }

    private TerrainTrialCatalog() {
    }

    public static List<TrialDefinition> allTrials() {
        return ALL_TRIALS;
    }

    public static TrialDefinition getTrial(int stageNumber) {
        if (stageNumber < 1 || stageNumber > ALL_TRIALS.size()) {
            throw new IllegalArgumentException("Stage number out of range [1, 8]: " + stageNumber);
        }
        return ALL_TRIALS.get(stageNumber - 1);
    }

    public static TrialDefinition getById(String id) {
        TrialDefinition def = TRIALS_BY_ID.get(id);
        if (def == null) {
            throw new IllegalArgumentException("Unknown trial id: " + id);
        }
        return def;
    }

    /**
     * Simulates ending turn immediately (AFK) on a trial and verifies whether the player dies.
     *
     * @param trial trial definition
     * @return true if AFK loses (DEFEAT), false if player survives
     */
    public static boolean verifyAfkLoses(TrialDefinition trial) {
        CombatSimulator sim = new CombatSimulator();
        List<CombatSimulator.EnemyBlueprint> bps = new ArrayList<CombatSimulator.EnemyBlueprint>();
        for (TrialEnemySetup es : trial.getEnemies()) {
            bps.add(new CombatSimulator.EnemyBlueprint(
                    es.getId(), es.getName(), es.getHp(), es.getZone(), es.getAttackDamage()));
        }
        sim.startCombat(1L, trial.getPlayerHp(), trial.getStartingEnergy(),
                trial.getHandCardIds(), Collections.<String>emptyList(), bps);
        sim.endTurn();
        return sim.getOutcome() == CombatSimulator.Outcome.DEFEAT;
    }

    /**
     * Runs an exhaustive deterministic DFS over ALL legal card play orders and targets
     * for the given trial, returning optimal stars (0..3), minimum winning cards,
     * sub-par shortcut count, and reaction-bypass win count.
     *
     * @param trial trial specification
     * @return exhaustive verification report
     */
    public static TrialSolveReport solveTrial(TrialDefinition trial) {
        TerrainBattlefield initial = trial.createBattlefield();
        List<String> hand = new ArrayList<String>(trial.getHandCardIds());
        SearchAccumulator acc = new SearchAccumulator();
        dfs(trial, initial, hand, trial.getStartingEnergy(),
                new ArrayList<TrialStep>(), new LinkedHashSet<ReactionType>(),
                false, false, acc);

        return new TrialSolveReport(
                trial.getStageNumber(),
                trial.getId(),
                acc.totalWinningLines > 0,
                acc.bestStars,
                acc.minWinningCards == Integer.MAX_VALUE ? -1 : acc.minWinningCards,
                acc.totalWinningLines,
                acc.subParShortcuts,
                acc.reactionBypassWins,
                acc.bestLine,
                acc.bestLineReactions
        );
    }

    private static final class SearchAccumulator {
        int bestStars = 0;
        int minWinningCards = Integer.MAX_VALUE;
        int totalWinningLines = 0;
        int subParShortcuts = 0;
        int reactionBypassWins = 0;
        List<TrialStep> bestLine = new ArrayList<TrialStep>();
        Set<ReactionType> bestLineReactions = new LinkedHashSet<ReactionType>();
    }

    private static void dfs(TrialDefinition trial,
                            TerrainBattlefield state,
                            List<String> remainingHand,
                            int remainingEnergy,
                            List<TrialStep> path,
                            Set<ReactionType> seenReactions,
                            boolean usedHighGround,
                            boolean usedCliffDrop,
                            SearchAccumulator acc) {
        if (state.getLivingEnemies().isEmpty()) {
            acc.totalWinningLines++;
            int cardsUsed = path.size();
            if (cardsUsed < acc.minWinningCards) {
                acc.minWinningCards = cardsUsed;
            }
            if (cardsUsed < trial.getParCards()) {
                acc.subParShortcuts++;
            }

            boolean metMechanics = seenReactions.containsAll(trial.getRequiredReactions())
                    && (!trial.isRequireHighGround() || usedHighGround)
                    && (!trial.isRequireCliffDrop() || usedCliffDrop);
            if (!metMechanics) {
                acc.reactionBypassWins++;
            }

            int stars = 1;
            if (metMechanics) {
                stars = cardsUsed <= trial.getParCards() ? 3 : 2;
            }
            if (stars > acc.bestStars || (stars == acc.bestStars && cardsUsed < acc.bestLine.size())) {
                acc.bestStars = stars;
                acc.bestLine = new ArrayList<TrialStep>(path);
                acc.bestLineReactions = new LinkedHashSet<ReactionType>(seenReactions);
            }
            return;
        }

        if (remainingHand.isEmpty() || remainingEnergy < 0) {
            return;
        }

        List<EnemyState> living = state.getLivingEnemies();
        for (int i = 0; i < remainingHand.size(); i++) {
            String cardId = remainingHand.get(i);
            SrCardCatalog.CardDefinition card = SrCardCatalog.getCard(cardId);
            int cost = card.getCost();
            if (cost > remainingEnergy) {
                continue;
            }

            List<String> nextHand = new ArrayList<String>(remainingHand);
            nextHand.remove(i);

            if (card.getTarget() == SrCardCatalog.CardTarget.ENEMY) {
                for (EnemyState enemy : living) {
                    executeBranch(trial, state, card, nextHand, remainingEnergy - cost,
                            enemy.getId(), enemy.getZone(), path, seenReactions,
                            usedHighGround, usedCliffDrop, acc);
                }
            } else {
                for (int z = 0; z < TerrainBattlefield.ZONE_COUNT; z++) {
                    executeBranch(trial, state, card, nextHand, remainingEnergy - cost,
                            null, z, path, seenReactions,
                            usedHighGround, usedCliffDrop, acc);
                }
            }
        }
    }

    private static void executeBranch(TrialDefinition trial,
                                      TerrainBattlefield state,
                                      SrCardCatalog.CardDefinition card,
                                      List<String> nextHand,
                                      int nextEnergy,
                                      String targetEnemyId,
                                      int targetZone,
                                      List<TrialStep> path,
                                      Set<ReactionType> seenReactions,
                                      boolean usedHighGround,
                                      boolean usedCliffDrop,
                                      SearchAccumulator acc) {
        TerrainBattlefield next = state.copy();
        boolean hgNow = usedHighGround
                || (card.getType() == SrCardCatalog.CardType.ATTACK && next.hasHighGroundAdvantage(targetZone));
        List<ReactionEvent> events = next.playCard(card, false, targetEnemyId, targetZone);
        int gainedEnergy = next.getLastEnergyGained();
        boolean cliffNow = usedCliffDrop || next.getLastCliffDropDamage() > 0;

        Set<ReactionType> nextReactions = new LinkedHashSet<ReactionType>(seenReactions);
        for (ReactionEvent ev : events) {
            nextReactions.add(ev.getReaction());
        }

        path.add(new TrialStep(card.getId(), targetEnemyId, targetZone));
        dfs(trial, next, nextHand, nextEnergy + gainedEnergy, path, nextReactions, hgNow, cliffNow, acc);
        path.remove(path.size() - 1);
    }
}
