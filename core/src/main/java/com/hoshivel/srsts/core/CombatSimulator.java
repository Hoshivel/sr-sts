package com.hoshivel.srsts.core;

import com.hoshivel.srsts.core.TerrainBattlefield.EnemyState;
import com.hoshivel.srsts.core.TerrainReactions.ReactionEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Deterministic turn-by-turn 5-zone combat simulator exercising {@link TerrainBattlefield},
 * {@link SrCardCatalog}, {@link SrRelicCatalog}, and {@link SrPotionCatalog} without requiring
 * Slay the Spire JARs.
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
        private final int attackDamage;

        public EnemyBlueprint(String id, String name, int maxHp, int zone) {
            this(id, name, maxHp, zone, 7);
        }

        public EnemyBlueprint(String id, String name, int maxHp, int zone, int attackDamage) {
            this.id = id;
            this.name = name;
            this.maxHp = maxHp;
            this.zone = zone;
            this.attackDamage = Math.max(1, attackDamage);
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

        public int getAttackDamage() {
            return attackDamage;
        }
    }

    private final TerrainBattlefield battlefield;
    private final List<String> drawPile;
    private final List<String> hand;
    private final List<String> discardPile;
    private final List<String> relics;
    private final List<String> events;
    private final java.util.Map<String, Integer> enemyAttackById;

    private Random rng;
    private Outcome outcome;
    private int turn;
    private int playerMaxHp;
    private int playerHp;
    private int playerBlock;
    private int maxEnergy;
    private int energy;

    public CombatSimulator() {
        this.battlefield = new TerrainBattlefield();
        this.drawPile = new ArrayList<String>();
        this.hand = new ArrayList<String>();
        this.discardPile = new ArrayList<String>();
        this.relics = new ArrayList<String>();
        this.events = new ArrayList<String>();
        this.enemyAttackById = new java.util.LinkedHashMap<String, Integer>();
        this.outcome = Outcome.ONGOING;
        this.playerMaxHp = DEFAULT_PLAYER_MAX_HP;
        this.playerHp = DEFAULT_PLAYER_MAX_HP;
        this.maxEnergy = DEFAULT_MAX_ENERGY;
        this.energy = DEFAULT_MAX_ENERGY;
        this.turn = 1;
    }

    /**
     * Starts a fresh deterministic combat encounter on the 5-zone battlefield.
     */
    public void startCombat(long seed,
                            List<String> deckCardIds,
                            List<String> relicIds,
                            List<EnemyBlueprint> enemies) {
        startCombat(seed, DEFAULT_PLAYER_MAX_HP, DEFAULT_MAX_ENERGY, deckCardIds, relicIds, enemies);
    }

    /**
     * Starts a deterministic combat encounter with custom player HP and starting energy.
     */
    public void startCombat(long seed,
                            int startPlayerHp,
                            int startMaxEnergy,
                            List<String> deckCardIds,
                            List<String> relicIds,
                            List<EnemyBlueprint> enemies) {
        if (deckCardIds == null || deckCardIds.isEmpty()) {
            throw new IllegalArgumentException("Deck must contain at least one card");
        }
        if (enemies == null || enemies.isEmpty()) {
            throw new IllegalArgumentException("Combat requires at least one enemy");
        }

        battlefield.reset();
        drawPile.clear();
        hand.clear();
        discardPile.clear();
        relics.clear();
        events.clear();
        enemyAttackById.clear();

        this.rng = new Random(seed);
        this.outcome = Outcome.ONGOING;
        this.turn = 1;
        this.playerMaxHp = Math.max(1, startPlayerHp);
        this.playerHp = this.playerMaxHp;
        this.playerBlock = 0;
        this.maxEnergy = Math.max(1, startMaxEnergy);

        for (String cardId : deckCardIds) {
            SrCardCatalog.getCard(cardId);
            drawPile.add(cardId);
        }
        shuffle(drawPile);

        for (EnemyBlueprint bp : enemies) {
            battlefield.addEnemy(bp.getId(), bp.getName(), bp.getMaxHp(), bp.getZone());
            enemyAttackById.put(bp.getId(), Integer.valueOf(bp.getAttackDamage()));
        }

        if (relicIds != null) {
            Set<String> uniqueRelics = new LinkedHashSet<String>(relicIds);
            for (String relicId : uniqueRelics) {
                SrRelicCatalog.onBattleStart(relicId, battlefield);
                relics.add(relicId);
            }
        }

        this.energy = this.maxEnergy + battlefield.getModifiers().getTurnStartBonusEnergy();
        events.add("START:seed=" + seed + ",enemies=" + enemies.size() + ",relics=" + relics.size());
        drawCards(HAND_DRAW_COUNT);
    }

    /**
     * Plays an unupgraded card from the player's hand onto the specified enemy and/or zone.
     */
    public boolean playCard(int handIndex, String targetEnemyId, int targetZone) {
        return playCard(handIndex, false, targetEnemyId, targetZone);
    }

    /**
     * Plays a card (base or upgraded) from the player's hand onto the specified enemy and/or zone.
     */
    public boolean playCard(int handIndex, boolean upgraded, String targetEnemyId, int targetZone) {
        TerrainBattlefield.validateZone(targetZone);
        if (outcome != Outcome.ONGOING) {
            return false;
        }
        if (handIndex < 0 || handIndex >= hand.size()) {
            throw new IllegalArgumentException("Invalid hand index: " + handIndex);
        }

        String cardId = hand.get(handIndex);
        SrCardCatalog.CardDefinition card = SrCardCatalog.getCard(cardId);
        int effectiveCost = card.getEffectiveCost(upgraded);
        if (energy < effectiveCost) {
            return false;
        }

        energy -= effectiveCost;
        hand.remove(handIndex);
        if (card.getType() != SrCardCatalog.CardType.POWER) {
            discardPile.add(cardId);
        }

        List<ReactionEvent> triggered = battlefield.playCard(card, upgraded, targetEnemyId, targetZone);
        applySideEffectsFromBattlefield(triggered);

        events.add("PLAY:T" + turn + ":" + card.getKey() + (upgraded ? "+" : "")
                + "@Z" + targetZone
                + (targetEnemyId != null ? "(" + targetEnemyId + ")" : "")
                + ",energy=" + energy + ",block=" + playerBlock);

        updateOutcome();
        return true;
    }

    /**
     * Uses an elemental potion from {@link SrPotionCatalog} during active combat.
     */
    public boolean usePotion(String potionId, String targetEnemyId, int targetZone, int potency) {
        if (outcome != Outcome.ONGOING) {
            return false;
        }
        List<ReactionEvent> triggered = SrPotionCatalog.applyPotion(
                potionId, battlefield, targetEnemyId, targetZone, potency);
        applySideEffectsFromBattlefield(triggered);
        events.add("POTION:T" + turn + ":" + potionId + "@Z" + targetZone);
        updateOutcome();
        return true;
    }

    private void applySideEffectsFromBattlefield(List<ReactionEvent> triggered) {
        if (battlefield.getLastBlockGained() > 0) {
            playerBlock += battlefield.getLastBlockGained();
        }
        if (battlefield.getLastEnergyGained() > 0) {
            energy += battlefield.getLastEnergyGained();
        }
        if (battlefield.getLastHealGained() > 0) {
            playerHp = Math.min(playerMaxHp, playerHp + battlefield.getLastHealGained());
        }
        if (battlefield.getLastCardsDrawn() > 0) {
            drawCards(battlefield.getLastCardsDrawn());
        }
        for (ReactionEvent ev : triggered) {
            events.add("REACTION:T" + turn + ":" + ev.toString());
        }
    }

    /**
     * Ends the player turn, resolves enemy intents (respecting Freeze, Stun, Weak, and Phoenix Rebirth),
     * advances terrain durations, discards the remaining hand, and begins the next turn.
     */
    public void endTurn() {
        if (outcome != Outcome.ONGOING) {
            return;
        }
        updateOutcome();
        if (outcome != Outcome.ONGOING) {
            return;
        }

        for (EnemyState enemy : battlefield.getLivingEnemies()) {
            if (enemy.isFrozen() || enemy.isStunned()) {
                events.add("ENEMY_SKIP:T" + turn + ":" + enemy.getId());
                continue;
            }
            Integer baseAtk = enemyAttackById.get(enemy.getId());
            int attack = (baseAtk != null ? baseAtk.intValue() : 7) + (turn % 3);
            if (enemy.getWeakTurns() > 0) {
                attack = (attack * 3) / 4;
            }
            int absorbed = Math.min(playerBlock, attack);
            playerBlock -= absorbed;
            int rawAfter = playerHp - (attack - absorbed);
            int afterRevive = battlefield.triggerPhoenixRebirthIfLethal(rawAfter);
            if (afterRevive > 0 && rawAfter <= 0) {
                playerHp = Math.min(playerMaxHp, afterRevive);
                events.add("PHOENIX_REBIRTH:T" + turn + ":hp=" + playerHp);
            } else {
                playerHp = Math.max(0, rawAfter);
            }
            events.add("ENEMY_ATK:T" + turn + ":" + enemy.getId() + ",dmg=" + attack
                    + ",playerHp=" + playerHp);
            if (playerHp <= 0) {
                outcome = Outcome.DEFEAT;
                events.add("OUTCOME:DEFEAT:T" + turn);
                return;
            }
        }

        discardPile.addAll(hand);
        hand.clear();

        turn += 1;
        playerBlock = 0;
        energy = maxEnergy + battlefield.getModifiers().getTurnStartBonusEnergy();

        battlefield.advanceTurnWithEvents();
        applySideEffectsFromBattlefield(battlefield.getLastTurnStartReactions());
        updateOutcome();
        if (outcome != Outcome.ONGOING) {
            return;
        }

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
        } else if (battlefield.getLivingEnemies().isEmpty()) {
            outcome = Outcome.VICTORY;
            events.add("OUTCOME:VICTORY:T" + turn);
        }
    }

    public TerrainBattlefield getBattlefield() {
        return battlefield;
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
