package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Aoiro Uncommon Skill: gain Block and grow Vine across 3 adjacent tactical zones.
 */
public class ParasiticSpreadCard extends AbstractSrCard {
    public static final String ID = "sr_sts:ParasiticSpread";

    public ParasiticSpreadCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new ParasiticSpreadCard();
    }
}
