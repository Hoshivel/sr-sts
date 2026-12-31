package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Ashen Rare Skill: raises Wall at Z4, Frost at Z0, Flame at Z2, and Rift-pushes ALL enemies right.
 */
public class ShatteredConvergenceCard extends AbstractSrCard {
    public static final String ID = "sr_sts:ShatteredConvergence";

    public ShatteredConvergenceCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new ShatteredConvergenceCard();
    }
}
