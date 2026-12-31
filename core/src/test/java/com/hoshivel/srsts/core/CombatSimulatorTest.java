package com.hoshivel.srsts.core;

import com.hoshivel.srsts.core.CombatSimulator.EnemyBlueprint;
import com.hoshivel.srsts.core.CombatSimulator.Outcome;
import com.hoshivel.srsts.core.TerrainReactions.ReactionEvent;
import com.hoshivel.srsts.core.TerrainReactions.ReactionType;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests verifying deterministic multi-turn 5-zone combat, relic synergies,
 * potions, and victory/defeat states.
 */
public class CombatSimulatorTest {

    @Test
    public void testDeterministicReplayMatchesExactly() {
        CombatSimulator simA = runEncounter(424242L);
        CombatSimulator simB = runEncounter(424242L);

        assertEquals(simA.getOutcome(), simB.getOutcome());
        assertEquals(simA.getTurn(), simB.getTurn());
        assertEquals(simA.getPlayerHp(), simB.getPlayerHp());
        assertEquals(simA.getEvents(), simB.getEvents());
    }

    @Test
    public void testBossCrownEnergyAndPotionsTriggerVictory() {
        CombatSimulator sim = new CombatSimulator();
        List<String> deck = Arrays.asList(
                "sr_sts:SolarCataclysm",
                "sr_sts:ShatterSpike",
                "sr_sts:FrostWard",
                "sr_sts:RiftRam",
                "sr_sts:MistVeil"
        );
        List<String> relics = Arrays.asList(
                SrRelicCatalog.ASTROLABE_SHARD_ID,
                SrRelicCatalog.CINDER_LENS_ID,
                SrRelicCatalog.SHATTERED_REALMS_CROWN_ID,
                SrRelicCatalog.ASTRAL_CRUCIBLE_ID
        );
        List<EnemyBlueprint> enemies = Collections.singletonList(
                new EnemyBlueprint("e1", "Cultist", 30, 2)
        );

        sim.startCombat(7L, deck, relics, enemies);
        assertEquals(4, sim.getEnergy()); // 3 base + 1 Boss Crown

        assertTrue(sim.usePotion(SrPotionCatalog.FROSTBITE_DRAUGHT_ID, "e1", 2, 3));
        boolean sawShatter = false;
        for (ReactionEvent ev : sim.getBattlefield().getReactionLog()) {
            if (ev.getReaction() == ReactionType.PERMAFROST_SHATTER) {
                sawShatter = true;
            }
        }
        assertTrue(sawShatter);

        int idx = sim.getHand().indexOf("sr_sts:SolarCataclysm");
        assertTrue(idx >= 0);
        assertTrue(sim.playCard(idx, "e1", 2));
        assertEquals(Outcome.VICTORY, sim.getOutcome());
    }

    @Test
    public void testDefeatWhenPlayerDoesNothing() {
        CombatSimulator sim = new CombatSimulator();
        List<String> deck = SrCardCatalog.starterDeckIds();
        List<EnemyBlueprint> enemies = Arrays.asList(
                new EnemyBlueprint("boss1", "Automaton", 120, 1, 14),
                new EnemyBlueprint("boss2", "Automaton", 120, 3, 14)
        );

        sim.startCombat(99L, deck, Collections.<String>emptyList(), enemies);
        int guard = 0;
        while (sim.getOutcome() == Outcome.ONGOING && guard < 20) {
            sim.endTurn();
            guard++;
        }
        assertEquals(Outcome.DEFEAT, sim.getOutcome());
        assertEquals(0, sim.getPlayerHp());
        assertFalse(sim.playCard(0, "boss1", 1));
    }

    @Test
    public void testThornBulwarkBlockPersistsIntoNextTurn() {
        CombatSimulator sim = new CombatSimulator();
        List<String> deck = Arrays.asList(
                "sr_sts:ThornBulwark",
                "sr_sts:ThornSprout",
                "sr_sts:FrostWard",
                "sr_sts:FrostWard",
                "sr_sts:FrostWard"
        );
        List<EnemyBlueprint> enemies = Collections.singletonList(
                new EnemyBlueprint("e1", "Louse", 50, 2, 5)
        );
        sim.startCombat(11L, deck, Collections.<String>emptyList(), enemies);

        int tbIdx = sim.getHand().indexOf("sr_sts:ThornBulwark");
        assertTrue(tbIdx >= 0);
        assertTrue(sim.playCard(tbIdx, null, 2));

        int tsIdx = sim.getHand().indexOf("sr_sts:ThornSprout");
        assertTrue(tsIdx >= 0);
        assertTrue(sim.playCard(tsIdx, "e1", 2));

        sim.endTurn();
        assertEquals(Outcome.ONGOING, sim.getOutcome());
        // ThornBulwark (3 stacks) grants 3 Block on turn-start bleed tick into Turn 2.
        assertEquals(3, sim.getPlayerBlock());
    }

    private CombatSimulator runEncounter(long seed) {
        CombatSimulator sim = new CombatSimulator();
        List<String> deck = Arrays.asList(
                "sr_sts:SparkStrike",
                "sr_sts:FrostWard",
                "sr_sts:RiftShove",
                "sr_sts:ThornSprout",
                "sr_sts:CinderSweep",
                "sr_sts:GlacialLance",
                "sr_sts:StoneBulwark",
                "sr_sts:StormConduit"
        );
        List<String> relics = Arrays.asList(
                SrRelicCatalog.ASTROLABE_SHARD_ID,
                SrRelicCatalog.SHATTERED_SEED_ID
        );
        List<EnemyBlueprint> enemies = Arrays.asList(
                new EnemyBlueprint("e1", "Louse", 36, 1),
                new EnemyBlueprint("e3", "Slime", 40, 3)
        );
        sim.startCombat(seed, deck, relics, enemies);

        for (int turn = 0; turn < 3 && sim.getOutcome() == Outcome.ONGOING; turn++) {
            while (sim.getOutcome() == Outcome.ONGOING && !sim.getHand().isEmpty()) {
                String cardId = sim.getHand().get(0);
                int cost = SrCardCatalog.getCard(cardId).getCost();
                if (sim.getEnergy() < cost) {
                    break;
                }
                String targetId = sim.getBattlefield().getLivingEnemies().get(0).getId();
                int targetZone = sim.getBattlefield().getLivingEnemies().get(0).getZone();
                sim.playCard(0, targetId, targetZone);
            }
            if (sim.getOutcome() == Outcome.ONGOING) {
                sim.endTurn();
            }
        }
        return sim;
    }
}
