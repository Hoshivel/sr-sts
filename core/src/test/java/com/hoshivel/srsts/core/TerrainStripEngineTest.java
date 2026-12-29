package com.hoshivel.srsts.core;

import com.hoshivel.srsts.core.TerrainStripEngine.EnemyState;
import com.hoshivel.srsts.core.TerrainStripEngine.ReactionEvent;
import com.hoshivel.srsts.core.TerrainStripEngine.ReactionType;
import com.hoshivel.srsts.core.TerrainStripEngine.TerrainType;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests covering all 6 reactions, turn decay, and boundary checks in TerrainStripEngine.
 */
public class TerrainStripEngineTest {
    private TerrainStripEngine engine;

    @Before
    public void setUp() {
        engine = new TerrainStripEngine();
    }

    @Test
    public void testWildfireSpreadToAdjacentZones() {
        engine.addEnemy("e0", "Slime", 40, 0);
        engine.addEnemy("e2", "Cultist", 40, 2);

        engine.applyTerrain(1, TerrainType.FLAME, 2);
        List<ReactionEvent> events = engine.applyTerrain(1, TerrainType.FLAME, 2);

        assertEquals(2, events.size());
        assertEquals(ReactionType.WILDFIRE_SPREAD, events.get(0).getReaction());
        assertEquals(0, events.get(0).getZone());
        assertEquals(ReactionType.WILDFIRE_SPREAD, events.get(1).getReaction());
        assertEquals(2, events.get(1).getZone());

        assertEquals(TerrainType.FLAME, engine.getZone(0).getTerrain());
        assertEquals(TerrainType.FLAME, engine.getZone(2).getTerrain());
        assertEquals(40 - TerrainStripEngine.BASE_WILDFIRE_SPREAD_DAMAGE, engine.getEnemy("e0").getHp());
        assertEquals(40 - TerrainStripEngine.BASE_WILDFIRE_SPREAD_DAMAGE, engine.getEnemy("e2").getHp());
    }

    @Test
    public void testVineBurnDetonationAndSpread() {
        engine.addEnemy("e1", "Louse", 50, 1);
        engine.applyTerrain(1, TerrainType.VINE, 2);
        assertEquals(TerrainType.VINE, engine.getZone(1).getTerrain());
        assertEquals(2, engine.getEnemy("e1").getVineTurns());

        List<ReactionEvent> events = engine.applyTerrain(1, TerrainType.FLAME, 2);

        assertTrue(containsReaction(events, ReactionType.VINE_BURN_DETONATION, 1));
        assertTrue(containsReaction(events, ReactionType.WILDFIRE_SPREAD, 0));
        assertTrue(containsReaction(events, ReactionType.WILDFIRE_SPREAD, 2));
        assertEquals(TerrainType.FLAME, engine.getZone(1).getTerrain());
        assertEquals(0, engine.getEnemy("e1").getVineTurns());
        assertEquals(2, engine.getEnemy("e1").getBurningTurns());
        assertEquals(50 - TerrainStripEngine.BASE_VINE_DETONATION_DAMAGE, engine.getEnemy("e1").getHp());
    }

    @Test
    public void testFrostFreezeAndShatter() {
        engine.addEnemy("e1", "Sentry", 60, 1);

        List<ReactionEvent> first = engine.applyFrost(1, 4);
        assertTrue(first.isEmpty());
        assertEquals(1, engine.getEnemy("e1").getFrostStacks());
        assertFalse(engine.getEnemy("e1").isFrozen());
        assertEquals(56, engine.getEnemy("e1").getHp());

        List<ReactionEvent> second = engine.applyFrost(1, 4);
        assertTrue(second.isEmpty());
        assertEquals(2, engine.getEnemy("e1").getFrostStacks());
        assertTrue(engine.getEnemy("e1").isFrozen());
        assertEquals(52, engine.getEnemy("e1").getHp());

        List<ReactionEvent> third = engine.applyFrost(1, 4);
        assertEquals(1, third.size());
        assertEquals(ReactionType.FROST_FREEZE_SHATTER, third.get(0).getReaction());
        assertEquals("e1", third.get(0).getSourceEnemyId());
        assertFalse(engine.getEnemy("e1").isFrozen());
        assertEquals(0, engine.getEnemy("e1").getFrostStacks());
        assertEquals(52 - 4 - TerrainStripEngine.BASE_FROST_SHATTER_DAMAGE, engine.getEnemy("e1").getHp());
    }

    @Test
    public void testSteamCloudClearsBothAndAppliesWeak() {
        engine.addEnemy("e1", "JawWorm", 44, 1);
        engine.getModifiers().addSteamBlockGain(4);

        engine.applyTerrain(1, TerrainType.FLAME, 2);
        List<ReactionEvent> events = engine.applyTerrain(1, TerrainType.FROST, 2);

        assertEquals(1, events.size());
        assertEquals(ReactionType.STEAM_CLOUD, events.get(0).getReaction());
        assertEquals(TerrainType.NONE, engine.getZone(1).getTerrain());
        assertEquals(TerrainStripEngine.BASE_STEAM_TURNS, engine.getZone(1).getSteamTurns());
        assertEquals(TerrainStripEngine.BASE_STEAM_WEAK_TURNS, engine.getEnemy("e1").getWeakTurns());
        assertEquals(4, engine.getLastSteamBlockBonus());

        // Reverse order (FROST then FLAME) produces the same STEAM_CLOUD reaction.
        engine.applyTerrain(0, TerrainType.FROST, 2);
        List<ReactionEvent> reverse = engine.applyTerrain(0, TerrainType.FLAME, 2);
        assertEquals(1, reverse.size());
        assertEquals(ReactionType.STEAM_CLOUD, reverse.get(0).getReaction());
        assertEquals(TerrainType.NONE, engine.getZone(0).getTerrain());
        assertTrue(engine.getZone(0).hasSteam());
    }

    @Test
    public void testRiftWallSlamKeepsZoneAndAppliesVulnerable() {
        engine.addEnemy("e1", "Gremlin", 35, 1);
        engine.applyTerrain(2, TerrainType.WALL, 3);
        engine.getModifiers().addRiftBonusDamage(4);

        List<ReactionEvent> events = engine.pushEnemy("e1", 1);

        assertEquals(1, events.size());
        assertEquals(ReactionType.RIFT_WALL_SLAM, events.get(0).getReaction());
        assertEquals(1, engine.getEnemy("e1").getZone());
        assertEquals(TerrainStripEngine.BASE_WALL_SLAM_VULNERABLE_TURNS, engine.getEnemy("e1").getVulnerableTurns());
        assertEquals(35 - (TerrainStripEngine.BASE_RIFT_WALL_SLAM_DAMAGE + 4), engine.getEnemy("e1").getHp());
    }

    @Test
    public void testRiftEdgeFallClampsAtBothEdges() {
        engine.addEnemy("left", "LeftFoe", 30, 0);
        engine.addEnemy("right", "RightFoe", 30, 2);

        List<ReactionEvent> leftEvents = engine.pushEnemy("left", -1);
        List<ReactionEvent> rightEvents = engine.pushEnemy("right", 1);

        assertEquals(ReactionType.RIFT_EDGE_FALL, leftEvents.get(0).getReaction());
        assertEquals(0, engine.getEnemy("left").getZone());
        assertEquals(30 - TerrainStripEngine.BASE_RIFT_EDGE_FALL_DAMAGE, engine.getEnemy("left").getHp());

        assertEquals(ReactionType.RIFT_EDGE_FALL, rightEvents.get(0).getReaction());
        assertEquals(2, engine.getEnemy("right").getZone());
        assertEquals(30 - TerrainStripEngine.BASE_RIFT_EDGE_FALL_DAMAGE, engine.getEnemy("right").getHp());
    }

    @Test
    public void testTurnDecayTicksStatusesAndTerrains() {
        EnemyState enemy = engine.addEnemy("e1", "Cultist", 40, 1);
        engine.applyTerrain(1, TerrainType.VINE, 1);
        enemy.applyBurning(1);
        enemy.applyVulnerable(1);
        enemy.applyWeak(1);
        engine.applyTerrain(0, TerrainType.FLAME, 2);
        engine.applyTerrain(0, TerrainType.FROST, 2); // steamTurns = 2

        engine.advanceTurn();

        // Burning tick (3 dmg amplified by Vulnerable -> 4) + Vine tick (2 dmg, vulnerable still active -> 3)
        assertEquals(40 - 4 - 3, enemy.getHp());
        assertEquals(0, enemy.getBurningTurns());
        assertEquals(0, enemy.getVineTurns());
        assertEquals(0, enemy.getVulnerableTurns());
        assertEquals(0, enemy.getWeakTurns());
        assertEquals(TerrainType.NONE, engine.getZone(1).getTerrain());
        assertEquals(1, engine.getZone(0).getSteamTurns());

        engine.advanceTurn();
        assertEquals(0, engine.getZone(0).getSteamTurns());
    }

    @Test
    public void testEnemyVineDetonatesOnDirectFlameHit() {
        EnemyState enemy = engine.addEnemy("e1", "Slaver", 50, 0);
        enemy.applyVine(2);
        // Zone terrain is NONE, only enemy carries vineTurns.
        List<ReactionEvent> events = engine.applyFlame(0, 5);
        assertTrue(containsReaction(events, ReactionType.VINE_BURN_DETONATION, 0));
        assertEquals(0, enemy.getVineTurns());
        assertEquals(50 - 5 - TerrainStripEngine.BASE_VINE_DETONATION_DAMAGE, enemy.getHp());
    }

    @Test
    public void testReactionLogDeterminism() {
        List<ReactionEvent> logA = runFixedScenario();
        List<ReactionEvent> logB = runFixedScenario();
        assertEquals(logA.size(), logB.size());
        for (int i = 0; i < logA.size(); i++) {
            assertEquals(logA.get(i).toString(), logB.get(i).toString());
        }
    }

    private List<ReactionEvent> runFixedScenario() {
        TerrainStripEngine e = new TerrainStripEngine();
        e.addEnemy("a", "A", 50, 0);
        e.addEnemy("b", "B", 50, 1);
        e.applyTerrain(1, TerrainType.VINE, 2);
        e.applyFlame(1, 3);
        e.applyTerrain(2, TerrainType.WALL, 2);
        e.pushEnemy("b", 1);
        e.applyFrost(0, 2);
        return e.getReactionLog();
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidZoneLowThrows() {
        engine.getZone(-1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidZoneHighThrows() {
        engine.getZone(3);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidPushDirectionThrows() {
        engine.addEnemy("e1", "Louse", 10, 1);
        engine.pushEnemy("e1", 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUnknownEnemyPushThrows() {
        engine.pushEnemy("missing", 1);
    }

    @Test
    public void testDealDamageRespectsBlockAndClampsOverkill() {
        EnemyState enemy = engine.addEnemy("e1", "Louse", 10, 1);
        enemy.addBlock(6);

        assertEquals(0, engine.dealDamageToEnemy("e1", 4));
        assertEquals(2, enemy.getBlock());
        assertEquals(10, enemy.getHp());

        assertEquals(10, engine.dealDamageToEnemy("e1", 50));
        assertEquals(0, enemy.getBlock());
        assertEquals(0, enemy.getHp());
        assertFalse(enemy.isAlive());
    }

    @Test
    public void testPushDeadEnemyIsNoOp() {
        EnemyState enemy = engine.addEnemy("e1", "Slime", 10, 1);
        engine.dealDamageToEnemy("e1", 10);
        assertFalse(enemy.isAlive());

        List<ReactionEvent> events = engine.pushEnemy("e1", 1);
        assertTrue(events.isEmpty());
        assertEquals(1, enemy.getZone());
    }

    @Test
    public void testResetClearsModifiersSteamTerrainsEnemiesAndLog() {
        engine.addEnemy("e1", "Cultist", 30, 1);
        engine.getModifiers().addCinderBonusDamage(4);
        engine.getModifiers().addSteamBlockGain(4);
        engine.applyTerrain(1, TerrainType.FLAME, 2);
        engine.applyTerrain(1, TerrainType.FROST, 2);
        assertTrue(engine.getZone(1).hasSteam());
        assertFalse(engine.getReactionLog().isEmpty());

        engine.reset();

        assertTrue(engine.getEnemies().isEmpty());
        assertTrue(engine.getReactionLog().isEmpty());
        assertEquals(0, engine.getModifiers().getCinderBonusDamage());
        assertEquals(0, engine.getModifiers().getSteamBlockGain());
        assertEquals(TerrainType.NONE, engine.getZone(1).getTerrain());
        assertEquals(0, engine.getZone(1).getSteamTurns());
        assertEquals(0, engine.getLastSteamBlockBonus());
    }

    @Test
    public void testMoveAndRemoveEnemy() {
        EnemyState enemy = engine.addEnemy("e1", "Goblin", 25, 0);
        engine.applyTerrain(2, TerrainType.VINE, 3);

        engine.moveEnemy("e1", 2);
        assertEquals(2, enemy.getZone());
        assertEquals(3, enemy.getVineTurns());

        engine.removeEnemy("e1");
        assertEquals(null, engine.getEnemy("e1"));
    }

    @Test
    public void testApplyFlameDurationAndZeroDamageEnemyVineDetonation() {
        EnemyState enemy = engine.addEnemy("e1", "Louse", 40, 0);
        enemy.applyVine(2);

        List<ReactionEvent> events = engine.applyFlame(0, 0, 3);

        assertTrue(containsReaction(events, ReactionType.VINE_BURN_DETONATION, 0));
        assertEquals(3, engine.getZone(0).getDuration());
        assertEquals(3, enemy.getBurningTurns());
        assertEquals(0, enemy.getVineTurns());
        assertEquals(40 - TerrainStripEngine.BASE_VINE_DETONATION_DAMAGE, enemy.getHp());
    }

    @Test
    public void testAdvanceTurnWithEventsReportsBurnAndVineTicks() {
        EnemyState enemy = engine.addEnemy("e1", "Sentry", 40, 1);
        enemy.applyBurning(1);
        enemy.applyVine(1);

        List<TerrainStripEngine.TurnTickEvent> ticks = engine.advanceTurnWithEvents();

        assertEquals(2, ticks.size());
        assertTrue(ticks.get(0).isBurn());
        assertEquals(TerrainStripEngine.BURN_TICK_DAMAGE, ticks.get(0).getDamageDealt());
        assertFalse(ticks.get(1).isBurn());
        assertEquals(TerrainStripEngine.VINE_TICK_DAMAGE, ticks.get(1).getDamageDealt());
    }

    private static boolean containsReaction(List<ReactionEvent> events, ReactionType type, int zone) {
        for (ReactionEvent event : events) {
            if (event.getReaction() == type && event.getZone() == zone) {
                return true;
            }
        }
        return false;
    }
}
