package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Dark Shadow Common Attack: deal damage and Rift-push the target left across the 5-zone battlefield.
 */
public class GalePulseLeftCard extends AbstractSrCard {
    public static final String ID = "sr_sts:GalePulseLeft";

    public GalePulseLeftCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new GalePulseLeftCard();
    }
}
