package com.hoshivel.srsts.core;

import com.hoshivel.srsts.core.CombatSimulator.EnemyBlueprint;
import com.hoshivel.srsts.core.CombatSimulator.Outcome;
import com.hoshivel.srsts.core.TerrainStripEngine.ReactionEvent;
import com.hoshivel.srsts.core.TerrainStripEngine.ReactionType;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests verifying deterministic multi-turn combat, relic triggers, and outcomes.
 */
public class CombatSimulatorTest {

    @Test
    public void testDeterministicReplayMatchesExactly() {
        CombatSimulator simA = runComboEncounter(424242L);
        CombatSimulator simB = runComboEncounter(424242L);

        assertEquals(simA.getOutcome(), simB.getOutcome());
        assertEquals(simA.getTurn(), simB.getTurn());
        assertEquals(simA.getPlayerHp(), simB.getPlayerHp());
        assertEquals(simA.getEvents(), simB.getEvents());
    }

    @Test
    public void testComboTriggersReactionsAndVictoryWithRelics() {
        CombatSimulator sim = new CombatSimulator();
        List<String> deck = Arrays.asList(
                "sr_sts:SolarCataclysm",
                "sr_sts:ShatterSpike",
                "sr_sts:FrostWard",
                "sr_sts:RiftRam",
                "sr_sts:MistVeil"
        );
        List<String> relics = Arrays.asList(
                WeaverRelicCatalog.ASTROLABE_SHARD_ID,
                WeaverRelicCatalog.CINDER_LENS_ID,
                WeaverRelicCatalog.GLACIAL_CORE_ID,
                WeaverRelicCatalog.SHATTERED_SEED_ID
        );
        List<EnemyBlueprint> enemies = Arrays.asList(
                new EnemyBlueprint("e1", "Cultist", 20, 1)
        );

        sim.startCombat(7L, deck, relics, enemies);
        int idx = sim.getHand().indexOf("sr_sts:SolarCataclysm");
        assertTrue(idx >= 0);
        assertTrue(sim.playCard(idx, "e1", 1));

        assertEquals(Outcome.VICTORY, sim.getOutcome());
        boolean sawDetonation = false;
        for (ReactionEvent ev : sim.getEngine().getReactionLog()) {
            if (ev.getReaction() == ReactionType.VINE_BURN_DETONATION) {
                sawDetonation = true;
            }
        }
        assertTrue("Expected VINE_BURN_DETONATION reaction", sawDetonation);
    }

    @Test
    public void testDefeatWhenPlayerDoesNothing() {
        CombatSimulator sim = new CombatSimulator();
        List<String> deck = WeaverCardCatalog.starterDeckIds();
        List<EnemyBlueprint> enemies = Arrays.asList(
                new EnemyBlueprint("boss1", "Automaton", 100, 0),
                new EnemyBlueprint("boss2", "Automaton", 100, 2)
        );

        sim.startCombat(99L, deck, Collections.<String>emptyList(), enemies);
        int guard = 0;
        while (sim.getOutcome() == Outcome.ONGOING && guard < 20) {
            sim.endTurn();
            guard++;
        }
        assertEquals(Outcome.DEFEAT, sim.getOutcome());
        assertEquals(0, sim.getPlayerHp());
        assertFalse(sim.playCard(0, "boss1", 0));
    }

    @Test
    public void testInsufficientEnergyPreventsCardPlay() {
        CombatSimulator sim = new CombatSimulator();
        List<String> deck = Arrays.asList(
                "sr_sts:ShatteredConvergence",
                "sr_sts:SparkStrike",
                "sr_sts:FrostWard",
                "sr_sts:RiftShove",
                "sr_sts:ThornSprout"
        );
        sim.startCombat(1L, deck, Collections.<String>emptyList(),
                Arrays.asList(new EnemyBlueprint("e1", "Slime", 40, 1)));

        int convIdx = sim.getHand().indexOf("sr_sts:ShatteredConvergence");
        assertTrue(sim.playCard(convIdx, null, 1));
        assertEquals(0, sim.getEnergy());
        assertFalse(sim.playCard(0, "e1", 1));
    }

    @Test
    public void testMistVeilOnExistingFrostClearsToSteam() {
        CombatSimulator sim = new CombatSimulator();
        List<String> deck = Collections.singletonList("sr_sts:MistVeil");
        sim.startCombat(3L, deck, Collections.<String>emptyList(),
                Collections.singletonList(new EnemyBlueprint("e1", "Louse", 30, 1)));
        sim.getEngine().applyTerrain(1, TerrainStripEngine.TerrainType.FROST, 2);

        assertTrue(sim.playCard(0, null, 1));
        assertEquals(TerrainStripEngine.TerrainType.NONE, sim.getEngine().getZone(1).getTerrain());
        assertTrue(sim.getEngine().getZone(1).hasSteam());
    }

    @Test
    public void testDuplicateRelicIdsAreDeduplicated() {
        CombatSimulator sim = new CombatSimulator();
        List<String> deck = Collections.singletonList("sr_sts:SparkStrike");
        List<String> relics = Arrays.asList(
                WeaverRelicCatalog.CINDER_LENS_ID,
                WeaverRelicCatalog.CINDER_LENS_ID,
                WeaverRelicCatalog.ASTROLABE_SHARD_ID,
                WeaverRelicCatalog.ASTROLABE_SHARD_ID
        );
        sim.startCombat(5L, deck, relics,
                Collections.singletonList(new EnemyBlueprint("e1", "Slime", 40, 1)));

        assertEquals(2, sim.getRelics().size());
        assertEquals(WeaverRelicCatalog.CINDER_LENS_BONUS_DAMAGE,
                sim.getEngine().getModifiers().getCinderBonusDamage());
    }

    private CombatSimulator runComboEncounter(long seed) {
        CombatSimulator sim = new CombatSimulator();
        List<String> deck = Arrays.asList(
                "sr_sts:SparkStrike",
                "sr_sts:FrostWard",
                "sr_sts:RiftShove",
                "sr_sts:ThornSprout",
                "sr_sts:CinderSweep",
                "sr_sts:GlacialLance",
                "sr_sts:StoneBulwark",
                "sr_sts:MistVeil"
        );
        List<String> relics = Arrays.asList(
                WeaverRelicCatalog.ASTROLABE_SHARD_ID,
                WeaverRelicCatalog.SHATTERED_SEED_ID
        );
        List<EnemyBlueprint> enemies = Arrays.asList(
                new EnemyBlueprint("e0", "Louse", 32, 0),
                new EnemyBlueprint("e2", "Slime", 36, 2)
        );
        sim.startCombat(seed, deck, relics, enemies);

        for (int turn = 0; turn < 3 && sim.getOutcome() == Outcome.ONGOING; turn++) {
            while (sim.getOutcome() == Outcome.ONGOING && !sim.getHand().isEmpty()) {
                String cardId = sim.getHand().get(0);
                int cost = WeaverCardCatalog.getCard(cardId).getCost();
                if (sim.getEnergy() < cost) {
                    break;
                }
                String targetId = sim.getEngine().getLivingEnemies().get(0).getId();
                int targetZone = sim.getEngine().getLivingEnemies().get(0).getZone();
                sim.playCard(0, targetId, targetZone);
            }
            if (sim.getOutcome() == Outcome.ONGOING) {
                sim.endTurn();
            }
        }
        return sim;
    }
}
