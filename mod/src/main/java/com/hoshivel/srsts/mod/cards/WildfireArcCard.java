package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Sekien Uncommon Attack: deal AoE Flame damage and ignite all 5 zones.
 */
public class WildfireArcCard extends AbstractSrCard {
    public static final String ID = "sr_sts:WildfireArc";

    public WildfireArcCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new WildfireArcCard();
    }
}
