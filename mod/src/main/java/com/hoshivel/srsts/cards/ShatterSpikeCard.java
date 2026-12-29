package com.hoshivel.srsts.cards;

import com.hoshivel.srsts.SrStsMod;
import com.hoshivel.srsts.core.TerrainStripEngine;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

import java.util.List;

/**
 * Uncommon attack that shatters frozen enemies or applies a Frost stack.
 */
public class ShatterSpikeCard extends AbstractWeaverCard {
    public static final String ID = SrStsMod.MOD_ID + ":ShatterSpike";

    public ShatterSpikeCard() {
        super(ID);
    }

    @Override
    protected void applyTerrainEffect(AbstractPlayer p, AbstractMonster m,
                                      TerrainStripEngine engine, int zone,
                                      List<TerrainStripEngine.ReactionEvent> triggered) {
        triggered.addAll(engine.shatterZone(zone, 0, Math.max(0, this.magicNumber)));
    }

    @Override
    public AbstractCard makeCopy() {
        return new ShatterSpikeCard();
    }
}
