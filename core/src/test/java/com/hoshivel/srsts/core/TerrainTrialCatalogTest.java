package com.hoshivel.srsts.core;

import com.hoshivel.srsts.core.TerrainReactions.ReactionType;
import com.hoshivel.srsts.core.TerrainTrialCatalog.TrialDefinition;
import com.hoshivel.srsts.core.TerrainTrialCatalog.TrialSolveReport;
import org.junit.Test;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Exhaustive DFS verification of all 8 Tactical Puzzle Trials:
 * - Proves 24/24 stars achievable across all 8 stages.
 * - Proves ZERO sub-par shortcuts (minWinningCards == parCards on every stage).
 * - Proves ZERO reaction-bypass cheese wins on every stage.
 * - Proves AFK endTurn() loses every single trial.
 * - Proves all 6 elemental reactions + High Ground + Chasm Cliff-Drop are covered.
 */
public class TerrainTrialCatalogTest {

    @Test
    public void testAll8TrialsExhaustiveDfs24StarsZeroShortcutsAndAfkDefeat() {
        List<TrialDefinition> trials = TerrainTrialCatalog.allTrials();
        assertEquals(TerrainTrialCatalog.STAGE_COUNT, trials.size());

        int totalStars = 0;
        Set<ReactionType> coveredReactions = EnumSet.noneOf(ReactionType.class);
        boolean coveredHighGround = false;
        boolean coveredCliffDrop = false;

        for (TrialDefinition trial : trials) {
            assertTrue("AFK endTurn must lose " + trial.getId(),
                    TerrainTrialCatalog.verifyAfkLoses(trial));

            TrialSolveReport report = TerrainTrialCatalog.solveTrial(trial);
            assertTrue("Trial must be solvable: " + trial.getId(), report.isSolvable());
            assertEquals("Trial must achieve 3 stars: " + trial.getId(), 3, report.getOptimalStars());
            assertEquals("Zero sub-par shortcuts allowed in " + trial.getId(),
                    0, report.getSubParShortcutCount());
            assertEquals("Minimum winning cards must match par in " + trial.getId(),
                    trial.getParCards(), report.getMinWinningCards());
            assertEquals("Zero reaction-bypass cheese wins allowed in " + trial.getId(),
                    0, report.getReactionBypassWinCount());
            assertEquals("Best line length must match par in " + trial.getId(),
                    trial.getParCards(), report.getBestLine().size());

            totalStars += report.getOptimalStars();
            coveredReactions.addAll(report.getBestLineReactions());
            if (trial.isRequireHighGround()) {
                coveredHighGround = true;
            }
            if (trial.isRequireCliffDrop()) {
                coveredCliffDrop = true;
            }
        }

        assertEquals(TerrainTrialCatalog.TOTAL_MAX_STARS, totalStars);
        assertEquals("All 6 canonical reactions must be covered across the 8 trials",
                ReactionType.values().length, coveredReactions.size());
        assertTrue("High Ground elevation must be tested by trials", coveredHighGround);
        assertTrue("Chasm Cliff-Drop hazard must be tested by trials", coveredCliffDrop);
    }
}
