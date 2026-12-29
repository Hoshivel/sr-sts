package com.hoshivel.srsts.cards;

import com.hoshivel.srsts.SrStsMod;
import com.hoshivel.srsts.core.TerrainStripEngine;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

import java.util.List;

/**
 * Rare AoE attack sowing Vine then igniting Flame across all three zones for chain detonations.
 */
public class SolarCataclysmCard extends AbstractWeaverCard {
    public static final String ID = SrStsMod.MOD_ID + ":SolarCataclysm";

    public SolarCataclysmCard() {
        super(ID);
    }

    @Override
    protected void applyTerrainEffect(AbstractPlayer p, AbstractMonster m,
                                      TerrainStripEngine engine, int zone,
                                      List<TerrainStripEngine.ReactionEvent> triggered) {
        for (int z = 0; z < TerrainStripEngine.ZONE_COUNT; z++) {
            triggered.addAll(engine.applyTerrain(z, TerrainStripEngine.TerrainType.VINE, 1));
            triggered.addAll(engine.applyFlame(z, 0, Math.max(1, this.magicNumber)));
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new SolarCataclysmCard();
    }
}
