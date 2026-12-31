package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Hakuto Uncommon Attack: deal damage, apply Frost Mark, and prematurely detonate Permafrost Shatter.
 */
public class ShatterSpikeCard extends AbstractSrCard {
    public static final String ID = "sr_sts:ShatterSpike";

    public ShatterSpikeCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new ShatterSpikeCard();
    }
}
