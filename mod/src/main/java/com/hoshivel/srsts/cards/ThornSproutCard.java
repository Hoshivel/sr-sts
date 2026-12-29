package com.hoshivel.srsts.cards;

import com.hoshivel.srsts.SrStsMod;
import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Basic skill granting Block and sowing Vine terrain.
 */
public class ThornSproutCard extends AbstractWeaverCard {
    public static final String ID = SrStsMod.MOD_ID + ":ThornSprout";

    public ThornSproutCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new ThornSproutCard();
    }
}
