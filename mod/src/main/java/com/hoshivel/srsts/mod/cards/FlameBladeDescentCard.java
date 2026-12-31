package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Sekien Uncommon Attack: heavy Flame strike granting Phoenix Ember and spreading Wildfire.
 */
public class FlameBladeDescentCard extends AbstractSrCard {
    public static final String ID = "sr_sts:FlameBladeDescent";

    public FlameBladeDescentCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new FlameBladeDescentCard();
    }
}
