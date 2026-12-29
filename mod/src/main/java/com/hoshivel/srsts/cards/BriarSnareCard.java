package com.hoshivel.srsts.cards;

import com.hoshivel.srsts.SrStsMod;
import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Common skill applying Vine terrain to an enemy's zone and gaining Block.
 */
public class BriarSnareCard extends AbstractWeaverCard {
    public static final String ID = SrStsMod.MOD_ID + ":BriarSnare";

    public BriarSnareCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new BriarSnareCard();
    }
}
