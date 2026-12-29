package com.hoshivel.srsts.cards;

import com.hoshivel.srsts.SrStsMod;
import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Common defensive skill granting Block and raising a Wall terrain barrier.
 */
public class StoneBulwarkCard extends AbstractWeaverCard {
    public static final String ID = SrStsMod.MOD_ID + ":StoneBulwark";

    public StoneBulwarkCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new StoneBulwarkCard();
    }
}
