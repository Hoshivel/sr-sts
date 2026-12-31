package com.hoshivel.srsts.core;

import com.hoshivel.srsts.core.SrCardCatalog.CardDefinition;
import com.hoshivel.srsts.core.SrCardCatalog.HeroArchetype;
import com.hoshivel.srsts.core.SrPotionCatalog.PotionDefinition;
import com.hoshivel.srsts.core.SrPowerCatalog.PowerDefinition;
import com.hoshivel.srsts.core.SrRelicCatalog.RelicDefinition;
import com.hoshivel.srsts.core.SrRelicCatalog.RelicTier;
import com.hoshivel.srsts.core.TerrainReactions.ReactionType;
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
 * Unit tests verifying all 36 cards across 5 archetypes, 10 relics across 6 tiers,
 * 3 potions, 5 powers, and the strict SrLinks HTTPS allowlist.
 */
public class SrCatalogsTest {

    @Test
    public void testAll36CardsArchetypesAndUpgradeInvariants() {
        List<CardDefinition> cards = SrCardCatalog.allCards();
        assertEquals(36, cards.size());

        assertEquals(7, SrCardCatalog.cardsForArchetype(HeroArchetype.HAKUTO).size());
        assertEquals(7, SrCardCatalog.cardsForArchetype(HeroArchetype.SEKIEN).size());
        assertEquals(7, SrCardCatalog.cardsForArchetype(HeroArchetype.SHADOW).size());
        assertEquals(7, SrCardCatalog.cardsForArchetype(HeroArchetype.AOIRO).size());
        assertEquals(8, SrCardCatalog.cardsForArchetype(HeroArchetype.ASHEN).size());

        Set<String> ids = new HashSet<String>();
        Set<String> imagePaths = new HashSet<String>();
        for (CardDefinition card : cards) {
            assertTrue("Duplicate card id: " + card.getId(), ids.add(card.getId()));
            assertTrue("Duplicate card image: " + card.getImagePath(), imagePaths.add(card.getImagePath()));
            assertTrue(card.getId().equals("sr_sts:" + card.getKey()));
            assertTrue(card.getImagePath().startsWith("srsts/images/cards/") && card.getImagePath().endsWith(".png"));

            assertTrue("Cost regression on " + card.getId(), card.getUpgradedCost() <= card.getCost());
            assertTrue("Damage regression on " + card.getId(), card.getUpgradedDamage() >= card.getBaseDamage());
            assertTrue("Block regression on " + card.getId(), card.getUpgradedBlock() >= card.getBaseBlock());
            assertTrue("Magic regression on " + card.getId(), card.getUpgradedMagic() >= card.getBaseMagic());

            boolean improved = card.getUpgradedCost() < card.getCost()
                    || card.getUpgradedDamage() > card.getBaseDamage()
                    || card.getUpgradedBlock() > card.getBaseBlock()
                    || card.getUpgradedMagic() > card.getBaseMagic();
            assertTrue("Upgrade must improve " + card.getId(), improved);

            // Verify every single card executes cleanly on a live 5-zone battlefield without throwing.
            TerrainBattlefield bf = new TerrainBattlefield();
            bf.addEnemy("e1", "Target", 50, 2);
            bf.playCard(card, false, "e1", 2);
            bf.playCard(card, true, "e1", 2);
        }
    }

    @Test
    public void testAll10RelicsTiersAndHooks() {
        List<RelicDefinition> relics = SrRelicCatalog.allRelics();
        assertEquals(10, relics.size());

        Map<RelicTier, Integer> tierCounts = new EnumMap<RelicTier, Integer>(RelicTier.class);
        Set<String> ids = new HashSet<String>();
        for (RelicDefinition r : relics) {
            assertTrue("Duplicate relic id: " + r.getId(), ids.add(r.getId()));
            assertTrue(r.getImagePath().startsWith("srsts/images/relics/"));
            assertTrue(r.getOutlinePath().startsWith("srsts/images/relics/outline/"));
            Integer prev = tierCounts.get(r.getTier());
            tierCounts.put(r.getTier(), Integer.valueOf(prev == null ? 1 : prev.intValue() + 1));
        }

        assertEquals(Integer.valueOf(1), tierCounts.get(RelicTier.STARTER));
        assertEquals(Integer.valueOf(3), tierCounts.get(RelicTier.COMMON));
        assertEquals(Integer.valueOf(2), tierCounts.get(RelicTier.UNCOMMON));
        assertEquals(Integer.valueOf(2), tierCounts.get(RelicTier.RARE));
        assertEquals(Integer.valueOf(1), tierCounts.get(RelicTier.BOSS));
        assertEquals(Integer.valueOf(1), tierCounts.get(RelicTier.SHOP));

        TerrainBattlefield bf = new TerrainBattlefield();
        bf.addEnemy("e0", "A", 40, 0);
        for (RelicDefinition r : relics) {
            SrRelicCatalog.onBattleStart(r.getId(), bf);
        }
        assertEquals(1, bf.getModifiers().getTurnStartBonusEnergy());
        assertEquals(SrRelicCatalog.CROWN_ALL_REACTION_BONUS, bf.getModifiers().getAllReactionBonusDamage());
        assertTrue(bf.getModifiers().isAstralCrucibleEnabled());
        assertEquals(13, SrRelicCatalog.modifyReactionDamage(
                SrRelicCatalog.SHATTERED_REALMS_CROWN_ID, ReactionType.WALL_SLAM, 10));
    }

    @Test
    public void testAll3PotionsAnd8Powers() {
        List<PotionDefinition> potions = SrPotionCatalog.allPotions();
        assertEquals(3, potions.size());
        for (PotionDefinition p : potions) {
            assertTrue(p.getId().startsWith("sr_sts:"));
            assertTrue(p.getImagePath().startsWith("srsts/images/potions/"));
            TerrainBattlefield bf = new TerrainBattlefield();
            bf.addEnemy("e1", "Foe", 40, 2);
            SrPotionCatalog.applyPotion(p.getId(), bf, "e1", 2, p.getBasePotency());
        }

        List<PowerDefinition> powers = SrPowerCatalog.allPowers();
        assertEquals(8, powers.size());
        assertTrue(SrPowerCatalog.contains(SrPowerCatalog.ETERNAL_FROST_ID));
        assertTrue(SrPowerCatalog.contains(SrPowerCatalog.THORN_BULWARK_ID));
        assertTrue(SrPowerCatalog.contains(SrPowerCatalog.SHATTERED_TREE_ID));
        for (PowerDefinition pw : powers) {
            assertTrue(pw.getId().startsWith("sr_sts:"));
            assertTrue(pw.getIcon32Path().endsWith("_32.png"));
            assertTrue(pw.getIcon84Path().endsWith("_84.png"));
        }
    }

    @Test
    public void testSrLinksStrictAllowlist() {
        assertTrue(SrLinks.isAllowedUrl(SrLinks.DEMO_URL));
        assertTrue(SrLinks.isAllowedUrl(SrLinks.SITE_URL));
        assertTrue(SrLinks.isAllowedUrl(SrLinks.HOSHIVEL_URL));
        assertTrue(SrLinks.isAllowedUrl(SrLinks.REPO_URL));
        assertTrue(SrLinks.isAllowedUrl(SrLinks.ISSUES_URL));
        assertEquals(5, SrLinks.getAllowedUrls().size());

        assertFalse(SrLinks.isAllowedUrl(null));
        assertFalse(SrLinks.isAllowedUrl(""));
        assertFalse(SrLinks.isAllowedUrl(SrLinks.DEMO_URL.replace("https://", "http://")));
        assertFalse(SrLinks.isAllowedUrl("https://evil.example.com/"));
        assertFalse(SrLinks.isAllowedUrl("https://github.com/Hoshivel/sr-sts/pulls"));
    }
}
