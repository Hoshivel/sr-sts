package com.hoshivel.srsts.core;

import com.hoshivel.srsts.core.TerrainStripEngine.ReactionType;
import com.hoshivel.srsts.core.TerrainStripEngine.TerrainType;
import com.hoshivel.srsts.core.WeaverCardCatalog.CardDefinition;
import com.hoshivel.srsts.core.WeaverCardCatalog.CardRarity;
import com.hoshivel.srsts.core.WeaverRelicCatalog.RelicDefinition;
import org.junit.Test;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests verifying WeaverCardCatalog (16 cards), WeaverRelicCatalog (4 relics), and SrLinks allowlist.
 */
public class WeaverCatalogTest {

    @Test
    public void testCardCatalogCountUniqueIdsAndRarityDistribution() {
        List<CardDefinition> cards = WeaverCardCatalog.allCards();
        assertEquals(16, cards.size());

        Set<String> ids = new HashSet<String>();
        Set<String> keys = new HashSet<String>();
        Map<CardRarity, Integer> counts = new EnumMap<CardRarity, Integer>(CardRarity.class);

        for (CardDefinition card : cards) {
            assertTrue("Duplicate card id: " + card.getId(), ids.add(card.getId()));
            assertTrue("Duplicate card key: " + card.getKey(), keys.add(card.getKey()));
            assertTrue("Card id must use sr_sts prefix: " + card.getId(),
                    card.getId().equals("sr_sts:" + card.getKey()));
            assertTrue("Image path must start with srsts/images/cards/: " + card.getImagePath(),
                    card.getImagePath().startsWith("srsts/images/cards/") && card.getImagePath().endsWith(".png"));

            // Upgrade invariant: strictly improves at least one stat or reduces cost, never regresses.
            assertTrue("Upgraded cost regressed for " + card.getId(),
                    card.getUpgradedCost() <= card.getCost());
            assertTrue("Upgraded damage regressed for " + card.getId(),
                    card.getUpgradedDamage() >= card.getBaseDamage());
            assertTrue("Upgraded block regressed for " + card.getId(),
                    card.getUpgradedBlock() >= card.getBaseBlock());
            assertTrue("Upgraded magic regressed for " + card.getId(),
                    card.getUpgradedMagic() >= card.getBaseMagic());
            boolean improved = card.getUpgradedCost() < card.getCost()
                    || card.getUpgradedDamage() > card.getBaseDamage()
                    || card.getUpgradedBlock() > card.getBaseBlock()
                    || card.getUpgradedMagic() > card.getBaseMagic();
            assertTrue("Upgrade must improve " + card.getId(), improved);

            Integer prev = counts.get(card.getRarity());
            counts.put(card.getRarity(), prev == null ? 1 : prev + 1);
        }

        assertEquals(Integer.valueOf(4), counts.get(CardRarity.BASIC));
        assertEquals(Integer.valueOf(5), counts.get(CardRarity.COMMON));
        assertEquals(Integer.valueOf(4), counts.get(CardRarity.UNCOMMON));
        assertEquals(Integer.valueOf(3), counts.get(CardRarity.RARE));
    }

    @Test
    public void testRelicCatalogCountAndHooks() {
        List<RelicDefinition> relics = WeaverRelicCatalog.allRelics();
        assertEquals(4, relics.size());

        Set<String> ids = new HashSet<String>();
        for (RelicDefinition relic : relics) {
            assertTrue("Duplicate relic id: " + relic.getId(), ids.add(relic.getId()));
            assertTrue(relic.getId().startsWith("sr_sts:"));
            assertTrue(relic.getImagePath().startsWith("srsts/images/relics/"));
            assertTrue(relic.getOutlinePath().startsWith("srsts/images/relics/outline/"));
        }

        TerrainStripEngine engine = new TerrainStripEngine();
        for (RelicDefinition relic : relics) {
            WeaverRelicCatalog.onBattleStart(relic.getId(), engine);
        }

        assertEquals(WeaverRelicCatalog.RelicTier.COMMON,
                WeaverRelicCatalog.getRelic(WeaverRelicCatalog.ASTROLABE_SHARD_ID).getTier());
        assertTrue(WeaverRelicCatalog.contains(WeaverRelicCatalog.ASTROLABE_SHARD_ID));
        assertFalse(WeaverRelicCatalog.contains("sr_sts:Missing"));
        assertEquals(TerrainType.VINE, engine.getZone(TerrainStripEngine.CENTER_ZONE).getTerrain());
        assertEquals(WeaverRelicCatalog.CINDER_LENS_BONUS_DAMAGE, engine.getModifiers().getCinderBonusDamage());
        assertEquals(WeaverRelicCatalog.GLACIAL_CORE_SHATTER_BONUS, engine.getModifiers().getFrostShatterBonus());
        assertEquals(WeaverRelicCatalog.SHATTERED_SEED_STEAM_BLOCK, engine.getModifiers().getSteamBlockGain());
        assertEquals(WeaverRelicCatalog.SHATTERED_SEED_RIFT_BONUS, engine.getModifiers().getRiftBonusDamage());

        assertEquals(14, WeaverRelicCatalog.modifyReactionDamage(
                WeaverRelicCatalog.CINDER_LENS_ID, ReactionType.VINE_BURN_DETONATION, 10));
        assertEquals(13, WeaverRelicCatalog.modifyReactionDamage(
                WeaverRelicCatalog.GLACIAL_CORE_ID, ReactionType.FROST_FREEZE_SHATTER, 8));
        assertEquals(10, WeaverRelicCatalog.modifyReactionDamage(
                WeaverRelicCatalog.SHATTERED_SEED_ID, ReactionType.RIFT_WALL_SLAM, 6));

        assertEquals(WeaverRelicCatalog.ASTROLABE_FIRST_REACTION_BLOCK,
                WeaverRelicCatalog.onReactionTriggered(
                        WeaverRelicCatalog.ASTROLABE_SHARD_ID, ReactionType.WILDFIRE_SPREAD, 1));
        assertEquals(0,
                WeaverRelicCatalog.onReactionTriggered(
                        WeaverRelicCatalog.ASTROLABE_SHARD_ID, ReactionType.WILDFIRE_SPREAD, 2));
        assertEquals(WeaverRelicCatalog.SHATTERED_SEED_STEAM_BLOCK,
                WeaverRelicCatalog.onReactionTriggered(
                        WeaverRelicCatalog.SHATTERED_SEED_ID, ReactionType.STEAM_CLOUD, 2));
    }

    @Test
    public void testSrLinksExactAllowlist() {
        assertTrue(SrLinks.isAllowedUrl(SrLinks.DEMO_URL));
        assertTrue(SrLinks.isAllowedUrl(SrLinks.SITE_URL));
        assertTrue(SrLinks.isAllowedUrl(SrLinks.MC_URL));
        assertTrue(SrLinks.isAllowedUrl(SrLinks.MINI_URL));
        assertTrue(SrLinks.isAllowedUrl(SrLinks.WALLPAPER_URL));
        assertTrue(SrLinks.isAllowedUrl(SrLinks.ISSUES_URL));
        assertTrue(SrLinks.isAllowedUrl(SrLinks.REPO_URL));
        assertEquals(7, SrLinks.getAllowedUrls().size());

        // Negative cases: null, empty, whitespace, downgraded scheme, modified query, unknown hosts.
        assertFalse(SrLinks.isAllowedUrl(null));
        assertFalse(SrLinks.isAllowedUrl(""));
        assertFalse(SrLinks.isAllowedUrl(" " + SrLinks.DEMO_URL));
        assertFalse(SrLinks.isAllowedUrl(SrLinks.DEMO_URL + " "));
        assertFalse(SrLinks.isAllowedUrl(SrLinks.DEMO_URL.replace("https://", "http://")));
        assertFalse(SrLinks.isAllowedUrl(SrLinks.DEMO_URL + "&extra=1"));
        assertFalse(SrLinks.isAllowedUrl("https://evil.example.com/"));
        assertFalse(SrLinks.isAllowedUrl("https://github.com/Hoshivel/sr-sts/pulls"));
    }
}
