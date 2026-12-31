package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Sekien Rare Power: grants Phoenix Ember stacks, empowers Wildfire damage, and enables once-per-combat solar rebirth.
 */
public class PhoenixAscensionCard extends AbstractSrCard {
    public static final String ID = "sr_sts:PhoenixAscension";

    public PhoenixAscensionCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new PhoenixAscensionCard();
    }
}
