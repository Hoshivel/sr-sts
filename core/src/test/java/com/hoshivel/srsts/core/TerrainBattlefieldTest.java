package com.hoshivel.srsts.core;

import com.hoshivel.srsts.core.TerrainBattlefield.EnemyState;
import com.hoshivel.srsts.core.TerrainReactions.ReactionEvent;
import com.hoshivel.srsts.core.TerrainReactions.ReactionPreview;
import com.hoshivel.srsts.core.TerrainReactions.ReactionType;
import com.hoshivel.srsts.core.TerrainReactions.TerrainType;
import com.hoshivel.srsts.core.TerrainReactions.TurnTickEvent;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Comprehensive unit tests for the 5-zone TerrainBattlefield, elevations, all 6 reactions,
 * perTargetDamage accuracy, and non-mutating ReactionPreview engine.
 */
public class TerrainBattlefieldTest {
    private TerrainBattlefield bf;

    @Before
    public void setUp() {
        bf = new TerrainBattlefield();
    }

    @Test
    public void testFiveZonesAndInteriorSpawnDefaults() {
        assertEquals(5, TerrainBattlefield.ZONE_COUNT);
        // Solo boss/elite spawns in Center Zone 2 (no Turn-1 cliff-drop cheese).
        assertEquals(2, TerrainBattlefield.defaultSpawnZone(0, 1));
        assertEquals(1, TerrainBattlefield.defaultSpawnZone(0, 2));
        assertEquals(3, TerrainBattlefield.defaultSpawnZone(1, 2));
        assertEquals(1, TerrainBattlefield.defaultSpawnZone(0, 3));
        assertEquals(2, TerrainBattlefield.defaultSpawnZone(1, 3));
        assertEquals(3, TerrainBattlefield.defaultSpawnZone(2, 3));
    }

    @Test
    public void testWildfireDetonationSpreadAndMultiEnemyPerTargetDamage() {
        // Two enemies in Zone 2 verify perTargetDamage stays single-target while damageDealt sums both.
        bf.addEnemy("e1", "SlimeA", 40, 2);
        bf.addEnemy("e2", "SlimeB", 40, 2);
        bf.addEnemy("e3", "Cultist", 40, 3);

        bf.applyTerrain(2, TerrainType.VINE, 2);
        List<ReactionEvent> events = bf.applyTerrain(2, TerrainType.FLAME, 2);

        ReactionEvent detonation = events.get(0);
        assertEquals(ReactionType.WILDFIRE, detonation.getReaction());
        assertEquals(TerrainReactions.BASE_WILDFIRE_DETONATION_DAMAGE, detonation.getPerTargetDamage());
        assertEquals(TerrainReactions.BASE_WILDFIRE_DETONATION_DAMAGE * 2, detonation.getDamageDealt());
        assertEquals(30, bf.getEnemy("e1").getHp());
        assertEquals(30, bf.getEnemy("e2").getHp());

        // Wildfire spread to Zone 1 and Zone 3
        assertEquals(TerrainType.FLAME, bf.getZone(1).getTerrain());
        assertEquals(TerrainType.FLAME, bf.getZone(3).getTerrain());
        assertEquals(40 - TerrainReactions.BASE_WILDFIRE_SPREAD_DAMAGE, bf.getEnemy("e3").getHp());
    }

    @Test
    public void testSteamMeltdownAppliesSteamVeilVulnerableAndWeak() {
        bf.addEnemy("e1", "JawWorm", 40, 2);
        bf.getModifiers().addSteamBlockGain(5);

        bf.applyTerrain(2, TerrainType.FLAME, 2);
        List<ReactionEvent> events = bf.applyTerrain(2, TerrainType.FROST, 2);

        assertEquals(1, events.size());
        assertEquals(ReactionType.STEAM_MELTDOWN, events.get(0).getReaction());
        assertEquals(TerrainType.NONE, bf.getZone(2).getTerrain());
        assertEquals(TerrainReactions.BASE_STEAM_VEIL_TURNS, bf.getZone(2).getSteamTurns());
        assertEquals(TerrainReactions.BASE_STEAM_VULNERABLE_TURNS, bf.getEnemy("e1").getVulnerableTurns());
        assertEquals(TerrainReactions.BASE_STEAM_WEAK_TURNS, bf.getEnemy("e1").getWeakTurns());
        assertEquals(40 - TerrainReactions.BASE_STEAM_MELTDOWN_DAMAGE, bf.getEnemy("e1").getHp());
        assertEquals(5, events.get(0).getBlockGained());
    }

    @Test
    public void testPermafrostShatterTriggersAtThreeFrostStacks() {
        EnemyState enemy = bf.addEnemy("e1", "Sentry", 50, 2);

        assertTrue(bf.applyFrost(2, 0, 2, 1).isEmpty());
        assertEquals(1, enemy.getFrostStacks());
        assertFalse(enemy.isFrozen());

        assertTrue(bf.applyFrost(2, 0, 2, 1).isEmpty());
        assertEquals(2, enemy.getFrostStacks());
        assertFalse(enemy.isFrozen());

        List<ReactionEvent> third = bf.applyFrost(2, 0, 2, 1);
        assertEquals(1, third.size());
        assertEquals(ReactionType.PERMAFROST_SHATTER, third.get(0).getReaction());
        assertTrue(enemy.isFrozen());
        assertEquals(0, enemy.getFrostStacks());
        assertEquals(50 - TerrainReactions.BASE_PERMAFROST_SHATTER_DAMAGE, enemy.getHp());
    }

    @Test
    public void testBriarBindOnRiftPushIntoVine() {
        EnemyState enemy = bf.addEnemy("e1", "Louse", 40, 2);
        bf.applyTerrain(3, TerrainType.VINE, 3);

        List<ReactionEvent> events = bf.pushEnemy("e1", 1, 2);
        assertEquals(1, events.size());
        assertEquals(ReactionType.BRIAR_BIND, events.get(0).getReaction());
        assertEquals(3, enemy.getZone()); // Rooted in Zone 3 despite 2 push steps
        assertEquals(TerrainReactions.BASE_BRIAR_ROOT_TURNS, enemy.getBriarRootTurns());
        assertEquals(TerrainReactions.BASE_BRIAR_BLEED_STACKS, enemy.getBleedStacks());
        assertEquals(40 - TerrainReactions.BASE_BRIAR_BIND_DAMAGE, enemy.getHp());
    }

    @Test
    public void testWallSlamAgainstWallAndEdgesStunsAndVulnerables() {
        EnemyState eWall = bf.addEnemy("w", "Gremlin", 40, 2);
        bf.applyTerrain(3, TerrainType.WALL, 3);
        List<ReactionEvent> wallEv = bf.pushEnemy("w", 1, 1);
        assertEquals(1, wallEv.size());
        assertEquals(ReactionType.WALL_SLAM, wallEv.get(0).getReaction());
        assertEquals(2, eWall.getZone());
        assertTrue(eWall.isStunned());
        assertEquals(TerrainReactions.BASE_WALL_SLAM_VULNERABLE_TURNS, eWall.getVulnerableTurns());
        assertEquals(40 - TerrainReactions.BASE_WALL_SLAM_DAMAGE, eWall.getHp());

        EnemyState eEdge = bf.addEnemy("edge", "Cultist", 40, 4);
        List<ReactionEvent> edgeEv = bf.pushEnemy("edge", 1, 1);
        assertEquals(1, edgeEv.size());
        assertEquals(ReactionType.WALL_SLAM, edgeEv.get(0).getReaction());
        assertEquals(4, eEdge.getZone());
        assertTrue(eEdge.isStunned());
    }

    @Test
    public void testElectrifiedMistChainsAcrossConnectedFrostAndSteamZones() {
        bf.addEnemy("e0", "A", 40, 0);
        bf.addEnemy("e1", "B", 40, 1);
        bf.addEnemy("e2", "C", 40, 2);
        bf.addEnemy("e3", "D", 40, 3);
        bf.addEnemy("e4", "E", 40, 4);

        bf.applyTerrain(1, TerrainType.FROST, 2);
        bf.setZoneSteam(2, 2);
        bf.applyTerrain(3, TerrainType.FROST, 2);

        List<ReactionEvent> events = bf.applyAshOrStorm(2, TerrainType.STORM, 0, 2);
        assertEquals(3, events.size());
        for (ReactionEvent ev : events) {
            assertEquals(ReactionType.ELECTRIFIED_MIST, ev.getReaction());
            assertEquals(TerrainReactions.BASE_ELECTRIFIED_MIST_DAMAGE, ev.getPerTargetDamage());
        }
        assertEquals(40, bf.getEnemy("e0").getHp());
        assertEquals(40 - TerrainReactions.BASE_ELECTRIFIED_MIST_DAMAGE, bf.getEnemy("e1").getHp());
        assertEquals(40 - TerrainReactions.BASE_ELECTRIFIED_MIST_DAMAGE, bf.getEnemy("e2").getHp());
        assertEquals(40 - TerrainReactions.BASE_ELECTRIFIED_MIST_DAMAGE, bf.getEnemy("e3").getHp());
        assertEquals(40, bf.getEnemy("e4").getHp());
    }

    @Test
    public void testHighGroundPlus25PercentAndChasmCliffDrop() {
        EnemyState enemy = bf.addEnemy("e1", "Knight", 50, 2);
        bf.setZoneElevation(2, TerrainReactions.ELEVATION_HIGH);
        bf.setZoneElevation(3, TerrainReactions.ELEVATION_CHASM);
        bf.setPlayerZone(2);

        assertTrue(bf.hasHighGroundAdvantage(2));
        int dealt = bf.dealAttackDamageToEnemy("e1", 12, false);
        assertEquals(15, dealt); // 12 * 1.25 = 15

        bf.pushEnemy("e1", 1, 1);
        assertEquals(3, enemy.getZone());
        assertEquals(TerrainReactions.BASE_CLIFF_DROP_DAMAGE, bf.getLastCliffDropDamage());
        assertEquals(2, enemy.getVulnerableTurns());
        assertEquals(50 - 15 - TerrainReactions.BASE_CLIFF_DROP_DAMAGE, enemy.getHp());
    }

    @Test
    public void testLiveReactionPreviewIsNonMutatingAndExact() {
        bf.addEnemy("e1", "Slime1", 30, 1);
        bf.addEnemy("e2", "Slime2", 30, 2);
        bf.applyTerrain(1, TerrainType.VINE, 2);
        bf.applyTerrain(2, TerrainType.VINE, 2);

        SrCardCatalog.CardDefinition spark = SrCardCatalog.getByKey("SparkStrike");
        ReactionPreview preview = bf.previewCardPlay(spark, false, "e1", 1);

        // Battlefield MUST NOT be mutated by previewCardPlay.
        assertEquals(30, bf.getEnemy("e1").getHp());
        assertEquals(30, bf.getEnemy("e2").getHp());
        assertEquals(TerrainType.VINE, bf.getZone(1).getTerrain());
        assertEquals(TerrainType.VINE, bf.getZone(2).getTerrain());
        assertTrue(bf.getReactionLog().isEmpty());

        // Preview deltas must match actual execution exactly.
        assertFalse(preview.getProjectedReactions().isEmpty());
        assertFalse(preview.getChainArcs().isEmpty());
        int expectedE1 = preview.getEnemyDamageDeltas().get("e1").intValue();
        int expectedE2 = preview.getEnemyDamageDeltas().get("e2").intValue();

        bf.playCard(spark, false, "e1", 1);
        assertEquals(30 - expectedE1, bf.getEnemy("e1").getHp());
        assertEquals(30 - expectedE2, bf.getEnemy("e2").getHp());
    }

    @Test
    public void testTurnTickEventsAndPhoenixRebirth() {
        EnemyState enemy = bf.addEnemy("e1", "Automaton", 40, 2);
        enemy.applyWildfire(2);
        enemy.applyBriarRoot(2, 2);
        List<TurnTickEvent> ticks = bf.advanceTurnWithEvents();
        assertEquals(2, ticks.size());
        assertTrue(ticks.get(0).isWildfire());
        assertTrue(ticks.get(1).isBriarBleed());
        assertEquals(40 - 3 - 2, enemy.getHp());

        bf.getPlayerPowers().addPhoenixEmberStacks(4);
        int revived = bf.triggerPhoenixRebirthIfLethal(-5);
        assertEquals(12, revived);
        assertTrue(bf.getPlayerPowers().isPhoenixRebirthUsed());
        assertEquals(-5, bf.triggerPhoenixRebirthIfLethal(-5)); // Once per combat only
    }

    @Test
    public void testSyncEnemyVitalsKeepsShadowStateAligned() {
        EnemyState enemy = bf.addEnemy("e1", "GremlinNob", 80, 2);
        bf.dealDamageToEnemy("e1", 80);
        assertFalse(enemy.isAlive());

        bf.syncEnemyVitals("e1", 35, 12);
        assertTrue(enemy.isAlive());
        assertEquals(35, enemy.getHp());
        assertEquals(12, enemy.getBlock());

        // Block absorbs reaction damage faithfully after sync.
        bf.applyTerrain(2, TerrainType.VINE, 2);
        bf.applyTerrain(2, TerrainType.FLAME, 2);
        assertEquals(35, enemy.getHp());
        assertEquals(2, enemy.getBlock());
    }

    @Test
    public void testEternalFrostDeduplicatesSharedZonesAndCapturesTurnStartReactions() {
        EnemyState e1 = bf.addEnemy("e1", "LouseA", 40, 2);
        EnemyState e2 = bf.addEnemy("e2", "LouseB", 40, 2);
        bf.getPlayerPowers().addEternalFrostStacks(1);

        // Two enemies sharing Zone 2 must each receive +1 Frost stack (NOT +2).
        bf.advanceTurnWithEvents();
        assertEquals(1, e1.getFrostStacks());
        assertEquals(1, e2.getFrostStacks());
        assertTrue(bf.getLastTurnStartReactions().isEmpty());

        bf.advanceTurnWithEvents();
        assertEquals(2, e1.getFrostStacks());
        assertEquals(2, e2.getFrostStacks());

        // Third turn-start stack triggers Permafrost Shatter and preserves both events.
        bf.advanceTurnWithEvents();
        assertEquals(2, bf.getLastTurnStartReactions().size());
        for (ReactionEvent ev : bf.getLastTurnStartReactions()) {
            assertEquals(ReactionType.PERMAFROST_SHATTER, ev.getReaction());
        }
        assertTrue(e1.isFrozen());
        assertTrue(e2.isFrozen());
    }

    @Test
    public void testPhoenixRebirthSingleUseGuardAndFlameReactionsCaptured() {
        bf.addEnemy("e1", "Spore", 40, 2);
        bf.applyTerrain(2, TerrainType.VINE, 2);
        bf.getPlayerPowers().addPhoenixEmberStacks(4);
        assertTrue(bf.canTriggerPhoenixRebirth());

        int revived = bf.triggerPhoenixRebirthIfLethal(-99);
        assertEquals(12, revived);
        assertFalse(bf.canTriggerPhoenixRebirth());
        assertFalse(bf.getLastRebirthReactions().isEmpty());
        boolean sawWildfire = false;
        for (ReactionEvent ev : bf.getLastRebirthReactions()) {
            if (ev.getReaction() == ReactionType.WILDFIRE) {
                sawWildfire = true;
            }
        }
        assertTrue("Rebirth flame over Vine must capture Wildfire reaction", sawWildfire);

        // Replaying FlameBladeDescent adds ember stacks for Wildfire block, but NEVER allows a 2nd rebirth.
        bf.playCard(SrCardCatalog.getByKey("FlameBladeDescent"), false, "e1", 2);
        assertTrue(bf.getPlayerPowers().getPhoenixEmberStacks() > 0);
        assertFalse(bf.canTriggerPhoenixRebirth());
        assertEquals(-50, bf.triggerPhoenixRebirthIfLethal(-50));
    }

    @Test
    public void testPotionClearsStaleCountersAndTracksCliffDropAndCrucible() {
        bf.addEnemy("e1", "Target", 60, 2);
        bf.setZoneElevation(3, TerrainReactions.ELEVATION_CHASM);
        bf.getModifiers().setAstralCrucibleEnabled(true);

        // Play FrostWard first to dirty lastBlockGained.
        bf.playCard(SrCardCatalog.getByKey("FrostWard"), false, null, 2);
        assertTrue(bf.getLastBlockGained() > 0);

        // First reaction: Wildfire via WildfireFlask clears stale FrostWard block first.
        SrPotionCatalog.applyPotion(SrPotionCatalog.WILDFIRE_FLASK_ID, bf, null, 2, 2);
        assertEquals(0, bf.getLastBlockGained());

        // Second distinct reaction via RiftShiftTonic triggers Astral Crucible (+1 Energy, +1 Draw)
        // and records exact cliff-drop enemy ID.
        bf.setZoneElevation(3, TerrainReactions.ELEVATION_CHASM);
        bf.applyTerrain(4, TerrainType.WALL, 2);
        bf.syncEnemyVitals("e1", 60, 0);
        // Move enemy to Z2 and clear Z3 wall before RiftShiftTonic (which erects wall at Z3 unless pushed into chasm).
        // Test RiftShiftTonic from Z4 (no wallZone != targetZone -> Edge Wall Slam) for 2nd distinct reaction:
        bf.moveEnemy("e1", 4);
        List<ReactionEvent> riftEvents = SrPotionCatalog.applyPotion(
                SrPotionCatalog.RIFT_SHIFT_TONIC_ID, bf, "e1", 4, 1);
        assertFalse(riftEvents.isEmpty());
        assertEquals(1, bf.getLastEnergyGained());
        assertEquals(1, bf.getLastCardsDrawn());
    }

    @Test
    public void testExactCliffDropEnemyIdsExcludePreExistingChasmBystander() {
        bf.setZoneElevation(3, TerrainReactions.ELEVATION_CHASM);
        EnemyState bystander = bf.addEnemy("bystander", "AlreadyInChasm", 50, 3);
        EnemyState victim = bf.addEnemy("victim", "PushedEnemy", 50, 2);

        bf.playCard(SrCardCatalog.getByKey("RiftShove"), false, "victim", 2);
        assertEquals(3, victim.getZone());
        assertEquals(1, bf.getLastCliffDropEnemyIds().size());
        assertEquals("victim", bf.getLastCliffDropEnemyIds().get(0));
        assertEquals(50, bystander.getHp());
    }

    @Test
    public void testStoneBulwarkTargetsEnemyAndPlacesAdjacentWall() {
        bf.addEnemy("e1", "Knight", 50, 2);
        bf.playCard(SrCardCatalog.getByKey("StoneBulwark"), false, "e1", 2);
        assertEquals(TerrainType.WALL, bf.getZone(3).getTerrain());

        // Edge case: enemy at Zone 4 places Wall at Zone 3 instead of out-of-bounds.
        bf.moveEnemy("e1", 4);
        bf.applyTerrain(3, TerrainType.NONE, 0);
        bf.playCard(SrCardCatalog.getByKey("StoneBulwark"), false, "e1", 4);
        assertEquals(TerrainType.WALL, bf.getZone(3).getTerrain());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testZoneOutOfRangeFiveThrows() {
        bf.getZone(5);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testZoneNegativeThrows() {
        bf.getZone(-1);
    }
}
