package com.hoshivel.srsts.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Deterministic turn-by-turn combat simulator exercising TerrainStripEngine,
 * WeaverCardCatalog, and WeaverRelicCatalog without requiring Slay the Spire JARs.
 */
public class CombatSimulator {
    public static final int DEFAULT_PLAYER_MAX_HP = 70;
    public static final int DEFAULT_MAX_ENERGY = 3;
    public static final int HAND_DRAW_COUNT = 5;

    public enum Outcome {
        ONGOING,
        VICTORY,
        DEFEAT
    }

    /**
     * Immutable enemy spawn specification.
     */
    public static final class EnemyBlueprint {
        private final String id;
        private final String name;
        private final int maxHp;
        private final int zone;

        public EnemyBlueprint(String id, String name, int maxHp, int zone) {
            this.id = id;
            this.name = name;
            this.maxHp = maxHp;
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

        public int getZone() {
            return zone;
        }
    }

    private final TerrainStripEngine engine;
    private final List<String> drawPile;
    private final List<String> hand;
    private final List<String> discardPile;
    private final List<String> relics;
    private final List<String> events;

    private Random rng;
    private Outcome outcome;
    private int turn;
    private int playerMaxHp;
    private int playerHp;
    private int playerBlock;
    private int maxEnergy;
    private int energy;
    private int reactionsThisTurn;

    public CombatSimulator() {
        this.engine = new TerrainStripEngine();
        this.drawPile = new ArrayList<String>();
        this.hand = new ArrayList<String>();
        this.discardPile = new ArrayList<String>();
        this.relics = new ArrayList<String>();
        this.events = new ArrayList<String>();
        this.outcome = Outcome.ONGOING;
        this.playerMaxHp = DEFAULT_PLAYER_MAX_HP;
        this.playerHp = DEFAULT_PLAYER_MAX_HP;
        this.maxEnergy = DEFAULT_MAX_ENERGY;
        this.energy = DEFAULT_MAX_ENERGY;
        this.turn = 1;
    }

    /**
     * Starts a fresh deterministic combat encounter.
     *
     * @param seed deterministic PRNG seed used for Fisher-Yates shuffles
     * @param deckCardIds list of card IDs from {@link WeaverCardCatalog}
     * @param relicIds list of relic IDs from {@link WeaverRelicCatalog}
     * @param enemies list of enemy spawn blueprints
     */
    public void startCombat(long seed,
                            List<String> deckCardIds,
                            List<String> relicIds,
                            List<EnemyBlueprint> enemies) {
        if (deckCardIds == null || deckCardIds.isEmpty()) {
            throw new IllegalArgumentException("Deck must contain at least one card");
        }
        if (enemies == null || enemies.isEmpty()) {
            throw new IllegalArgumentException("Combat requires at least one enemy");
        }

        engine.reset();
        drawPile.clear();
        hand.clear();
        discardPile.clear();
        relics.clear();
        events.clear();

        this.rng = new Random(seed);
        this.outcome = Outcome.ONGOING;
        this.turn = 1;
        this.playerMaxHp = DEFAULT_PLAYER_MAX_HP;
        this.playerHp = DEFAULT_PLAYER_MAX_HP;
        this.playerBlock = 0;
        this.maxEnergy = DEFAULT_MAX_ENERGY;
        this.energy = DEFAULT_MAX_ENERGY;
        this.reactionsThisTurn = 0;

        for (String cardId : deckCardIds) {
            WeaverCardCatalog.getCard(cardId);
            drawPile.add(cardId);
        }
        shuffle(drawPile);

        for (EnemyBlueprint bp : enemies) {
            engine.addEnemy(bp.getId(), bp.getName(), bp.getMaxHp(), bp.getZone());
        }

        if (relicIds != null) {
            Set<String> uniqueRelics = new LinkedHashSet<String>(relicIds);
            for (String relicId : uniqueRelics) {
                WeaverRelicCatalog.onBattleStart(relicId, engine);
                relics.add(relicId);
            }
        }

        events.add("START:seed=" + seed + ",enemies=" + enemies.size() + ",relics=" + relics.size());
        drawCards(HAND_DRAW_COUNT);
    }

    /**
     * Plays a card from the player's hand onto the specified enemy and/or zone.
     *
     * @param handIndex index into current hand
     * @param targetEnemyId target enemy ID (may be null for SELF/ALL_ENEMY cards)
     * @param targetZone target zone (0..2)
     * @return true if the card was played; false if combat ended or energy was insufficient
     */
    public boolean playCard(int handIndex, String targetEnemyId, int targetZone) {
        TerrainStripEngine.validateZone(targetZone);
        if (outcome != Outcome.ONGOING) {
            return false;
        }
        if (handIndex < 0 || handIndex >= hand.size()) {
            throw new IllegalArgumentException("Invalid hand index: " + handIndex);
        }

        String cardId = hand.get(handIndex);
        WeaverCardCatalog.CardDefinition card = WeaverCardCatalog.getCard(cardId);
        if (energy < card.getCost()) {
            return false;
        }

        energy -= card.getCost();
        hand.remove(handIndex);
        discardPile.add(cardId);

        if (card.getBaseBlock() > 0) {
            playerBlock += card.getBaseBlock();
        }

        List<TerrainStripEngine.ReactionEvent> triggered = new ArrayList<TerrainStripEngine.ReactionEvent>();
        resolveCardEffect(card, targetEnemyId, targetZone, triggered);

        for (TerrainStripEngine.ReactionEvent ev : triggered) {
            reactionsThisTurn += 1;
            int relicBlock = 0;
            for (String relicId : relics) {
                relicBlock += WeaverRelicCatalog.onReactionTriggered(
                        relicId, ev.getReaction(), reactionsThisTurn);
            }
            if (relicBlock > 0) {
                playerBlock += relicBlock;
            }
            events.add("REACTION:T" + turn + ":" + ev.toString() + ",relicBlock=" + relicBlock);
        }

        events.add("PLAY:T" + turn + ":" + card.getKey() + "@Z" + targetZone
                + (targetEnemyId != null ? "(" + targetEnemyId + ")" : "")
                + ",energy=" + energy + ",block=" + playerBlock);

        updateOutcome();
        return true;
    }

    private void resolveCardEffect(WeaverCardCatalog.CardDefinition card,
                                   String targetEnemyId,
                                   int targetZone,
                                   List<TerrainStripEngine.ReactionEvent> triggered) {
        String key = card.getKey();

        if ("SparkStrike".equals(key)) {
            if (targetEnemyId != null) {
                engine.dealDamageToEnemy(targetEnemyId, card.getBaseDamage());
            }
            triggered.addAll(engine.applyFlame(targetZone, 0, card.getBaseMagic()));
        } else if ("FrostWard".equals(key)) {
            triggered.addAll(engine.applyFrost(targetZone, 0, card.getBaseMagic()));
        } else if ("RiftShove".equals(key) || "GalePulseLeft".equals(key)) {
            if (targetEnemyId != null) {
                engine.dealDamageToEnemy(targetEnemyId, card.getBaseDamage());
                triggered.addAll(engine.pushEnemy(targetEnemyId, card.getPushDirection()));
            }
        } else if ("ThornSprout".equals(key) || "BriarSnare".equals(key)) {
            triggered.addAll(engine.applyTerrain(targetZone, TerrainStripEngine.TerrainType.VINE, card.getBaseMagic()));
            if (targetEnemyId != null) {
                TerrainStripEngine.EnemyState target = engine.getEnemy(targetEnemyId);
                if (target != null && target.isAlive()) {
                    target.applyVine(card.getBaseMagic());
                }
            }
        } else if ("CinderSweep".equals(key) || "WildfireArc".equals(key)) {
            for (int z = 0; z < TerrainStripEngine.ZONE_COUNT; z++) {
                triggered.addAll(engine.applyFlame(z, card.getBaseDamage(), card.getBaseMagic()));
            }
        } else if ("GlacialLance".equals(key)) {
            triggered.addAll(engine.applyFrost(targetZone, card.getBaseDamage(), card.getBaseMagic()));
        } else if ("StoneBulwark".equals(key)) {
            triggered.addAll(engine.applyTerrain(targetZone, TerrainStripEngine.TerrainType.WALL, card.getBaseMagic()));
        } else if ("MistVeil".equals(key)) {
            if (engine.getZone(targetZone).getTerrain() == TerrainStripEngine.TerrainType.FROST) {
                triggered.addAll(engine.applyFlame(targetZone, 0, 1));
            } else {
                triggered.addAll(engine.applyTerrain(targetZone, TerrainStripEngine.TerrainType.FLAME, 1));
                triggered.addAll(engine.applyTerrain(targetZone, TerrainStripEngine.TerrainType.FROST, card.getBaseMagic()));
            }
        } else if ("RiftRam".equals(key)) {
            int wallZone = Math.min(TerrainStripEngine.RIGHT_ZONE, targetZone + 1);
            if (wallZone != targetZone) {
                triggered.addAll(engine.applyTerrain(wallZone, TerrainStripEngine.TerrainType.WALL, card.getBaseMagic()));
            }
            if (targetEnemyId != null) {
                engine.dealDamageToEnemy(targetEnemyId, card.getBaseDamage());
                triggered.addAll(engine.pushEnemy(targetEnemyId, card.getPushDirection()));
            }
        } else if ("ShatterSpike".equals(key)) {
            triggered.addAll(engine.shatterZone(targetZone, card.getBaseDamage(), card.getBaseMagic()));
        } else if ("SolarCataclysm".equals(key)) {
            for (int z = 0; z < TerrainStripEngine.ZONE_COUNT; z++) {
                triggered.addAll(engine.applyTerrain(z, TerrainStripEngine.TerrainType.VINE, 1));
                triggered.addAll(engine.applyFlame(z, card.getBaseDamage(), card.getBaseMagic()));
            }
        } else if ("PermafrostCore".equals(key)) {
            engine.getModifiers().addFrostShatterBonus(card.getBaseMagic());
            for (int z = 0; z < TerrainStripEngine.ZONE_COUNT; z++) {
                triggered.addAll(engine.applyFrost(z, 0, 2));
            }
        } else if ("ShatteredConvergence".equals(key)) {
            triggered.addAll(engine.applyTerrain(TerrainStripEngine.RIGHT_ZONE, TerrainStripEngine.TerrainType.WALL, card.getBaseMagic()));
            triggered.addAll(engine.applyFlame(TerrainStripEngine.CENTER_ZONE, 0, card.getBaseMagic()));
            for (TerrainStripEngine.EnemyState enemy : engine.getLivingEnemies()) {
                triggered.addAll(engine.pushEnemy(enemy.getId(), card.getPushDirection()));
            }
        }
    }

    /**
     * Ends the player turn, resolves enemy intents, advances terrain durations,
     * discards the remaining hand, and starts the next player turn.
     */
    public void endTurn() {
        if (outcome != Outcome.ONGOING) {
            return;
        }
        updateOutcome();
        if (outcome != Outcome.ONGOING) {
            return;
        }

        // Resolve deterministic enemy attacks against the player.
        for (TerrainStripEngine.EnemyState enemy : engine.getLivingEnemies()) {
            int attack = 6 + (turn % 3);
            if (enemy.getWeakTurns() > 0) {
                attack = (attack * 3) / 4;
            }
            int absorbed = Math.min(playerBlock, attack);
            playerBlock -= absorbed;
            int hpLoss = Math.min(playerHp, attack - absorbed);
            playerHp -= hpLoss;
            events.add("ENEMY_ATK:T" + turn + ":" + enemy.getId() + ",dmg=" + attack
                    + ",hpLoss=" + hpLoss + ",playerHp=" + playerHp);
            if (playerHp <= 0) {
                outcome = Outcome.DEFEAT;
                events.add("OUTCOME:DEFEAT:T" + turn);
                return;
            }
        }

        engine.advanceTurn();
        updateOutcome();
        if (outcome != Outcome.ONGOING) {
            return;
        }

        discardPile.addAll(hand);
        hand.clear();

        turn += 1;
        playerBlock = 0;
        energy = maxEnergy;
        reactionsThisTurn = 0;
        drawCards(HAND_DRAW_COUNT);
        events.add("TURN_START:T" + turn + ",hand=" + hand.size());
    }

    private void drawCards(int count) {
        for (int i = 0; i < count; i++) {
            if (drawPile.isEmpty()) {
                if (discardPile.isEmpty()) {
                    return;
                }
                drawPile.addAll(discardPile);
                discardPile.clear();
                shuffle(drawPile);
            }
            hand.add(drawPile.remove(drawPile.size() - 1));
        }
    }

    private void shuffle(List<String> list) {
        for (int i = list.size() - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            String tmp = list.get(i);
            list.set(i, list.get(j));
            list.set(j, tmp);
        }
    }

    private void updateOutcome() {
        if (playerHp <= 0) {
            outcome = Outcome.DEFEAT;
            events.add("OUTCOME:DEFEAT:T" + turn);
        } else if (engine.getLivingEnemies().isEmpty()) {
            outcome = Outcome.VICTORY;
            events.add("OUTCOME:VICTORY:T" + turn);
        }
    }

    public TerrainStripEngine getEngine() {
        return engine;
    }

    public Outcome getOutcome() {
        return outcome;
    }

    public int getTurn() {
        return turn;
    }

    public int getPlayerMaxHp() {
        return playerMaxHp;
    }

    public int getPlayerHp() {
        return playerHp;
    }

    public int getPlayerBlock() {
        return playerBlock;
    }

    public int getEnergy() {
        return energy;
    }

    public int getMaxEnergy() {
        return maxEnergy;
    }

    public int getReactionsThisTurn() {
        return reactionsThisTurn;
    }

    public List<String> getHand() {
        return Collections.unmodifiableList(new ArrayList<String>(hand));
    }

    public List<String> getDrawPile() {
        return Collections.unmodifiableList(new ArrayList<String>(drawPile));
    }

    public List<String> getDiscardPile() {
        return Collections.unmodifiableList(new ArrayList<String>(discardPile));
    }

    public List<String> getRelics() {
        return Collections.unmodifiableList(new ArrayList<String>(relics));
    }

    public List<String> getEvents() {
        return Collections.unmodifiableList(new ArrayList<String>(events));
    }
}
