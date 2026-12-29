package com.hoshivel.srsts.cards;

import com.hoshivel.srsts.SrStsMod;
import com.hoshivel.srsts.core.TerrainStripEngine;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

import java.util.List;

/**
 * Common attack dealing damage and applying Frost stacks to the target zone.
 */
public class GlacialLanceCard extends AbstractWeaverCard {
    public static final String ID = SrStsMod.MOD_ID + ":GlacialLance";

    public GlacialLanceCard() {
        super(ID);
    }

    @Override
    protected void applyTerrainEffect(AbstractPlayer p, AbstractMonster m,
                                      TerrainStripEngine engine, int zone,
                                      List<TerrainStripEngine.ReactionEvent> triggered) {
        triggered.addAll(engine.applyFrost(zone, 0, Math.max(1, this.magicNumber)));
    }

    @Override
    public AbstractCard makeCopy() {
        return new GlacialLanceCard();
    }
}
