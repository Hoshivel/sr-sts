package com.hoshivel.srsts.cards;

import com.hoshivel.srsts.SrStsMod;
import com.hoshivel.srsts.core.TerrainStripEngine;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

import java.util.List;

/**
 * Rare power permanently boosting Frost shatter damage and chilling all zones.
 */
public class PermafrostCoreCard extends AbstractWeaverCard {
    public static final String ID = SrStsMod.MOD_ID + ":PermafrostCore";

    public PermafrostCoreCard() {
        super(ID);
    }

    @Override
    protected void applyTerrainEffect(AbstractPlayer p, AbstractMonster m,
                                      TerrainStripEngine engine, int zone,
                                      List<TerrainStripEngine.ReactionEvent> triggered) {
        engine.getModifiers().addFrostShatterBonus(this.magicNumber);
        for (int z = 0; z < TerrainStripEngine.ZONE_COUNT; z++) {
            triggered.addAll(engine.applyFrost(z, 0));
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new PermafrostCoreCard();
    }
}
