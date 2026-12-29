package com.hoshivel.srsts.cards;

import com.hoshivel.srsts.SrStsMod;
import com.hoshivel.srsts.core.TerrainStripEngine;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

import java.util.List;

/**
 * Basic attack that deals damage and ignites the target zone with Flame.
 */
public class SparkStrikeCard extends AbstractWeaverCard {
    public static final String ID = SrStsMod.MOD_ID + ":SparkStrike";

    public SparkStrikeCard() {
        super(ID);
    }

    @Override
    protected void applyTerrainEffect(AbstractPlayer p, AbstractMonster m,
                                      TerrainStripEngine engine, int zone,
                                      List<TerrainStripEngine.ReactionEvent> triggered) {
        triggered.addAll(engine.applyFlame(zone, 0, Math.max(1, this.magicNumber)));
    }

    @Override
    public AbstractCard makeCopy() {
        return new SparkStrikeCard();
    }
}
