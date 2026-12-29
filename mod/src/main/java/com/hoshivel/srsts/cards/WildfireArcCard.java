package com.hoshivel.srsts.cards;

import com.hoshivel.srsts.SrStsMod;
import com.hoshivel.srsts.core.TerrainStripEngine;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

import java.util.List;

/**
 * Uncommon AoE attack triggering sweeping Flame waves across the strip.
 */
public class WildfireArcCard extends AbstractWeaverCard {
    public static final String ID = SrStsMod.MOD_ID + ":WildfireArc";

    public WildfireArcCard() {
        super(ID);
    }

    @Override
    protected void applyTerrainEffect(AbstractPlayer p, AbstractMonster m,
                                      TerrainStripEngine engine, int zone,
                                      List<TerrainStripEngine.ReactionEvent> triggered) {
        for (int z = 0; z < TerrainStripEngine.ZONE_COUNT; z++) {
            triggered.addAll(engine.applyFlame(z, 0, Math.max(1, this.magicNumber)));
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new WildfireArcCard();
    }
}
