package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Ashen Common Attack: deal damage and charge the zone with Storm terrain to arc Electrified Mist.
 */
public class StormConduitCard extends AbstractSrCard {
    public static final String ID = "sr_sts:StormConduit";

    public StormConduitCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new StormConduitCard();
    }
}
