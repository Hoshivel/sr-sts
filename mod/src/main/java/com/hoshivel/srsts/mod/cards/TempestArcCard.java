package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Ashen Uncommon Attack: deal AoE damage and discharge Storm through connected Steam and Frost zones.
 */
public class TempestArcCard extends AbstractSrCard {
    public static final String ID = "sr_sts:TempestArc";

    public TempestArcCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new TempestArcCard();
    }
}
