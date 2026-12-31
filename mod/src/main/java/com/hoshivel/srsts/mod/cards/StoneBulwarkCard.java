package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Aoiro Common Skill: gain Block and erect a structural stone Wall barrier on the zone.
 */
public class StoneBulwarkCard extends AbstractSrCard {
    public static final String ID = "sr_sts:StoneBulwark";

    public StoneBulwarkCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new StoneBulwarkCard();
    }
}
