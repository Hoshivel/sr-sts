package com.hoshivel.srsts.cards;

import com.hoshivel.srsts.SrStsMod;
import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Common attack dealing damage and pushing the target left (-1).
 */
public class GalePulseLeftCard extends AbstractWeaverCard {
    public static final String ID = SrStsMod.MOD_ID + ":GalePulseLeft";

    public GalePulseLeftCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new GalePulseLeftCard();
    }
}
