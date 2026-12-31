package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Sekien Common Skill: gain Block, apply Wildfire, and gain 1 Energy if any zone holds Flame.
 */
public class EmberReclaimCard extends AbstractSrCard {
    public static final String ID = "sr_sts:EmberReclaim";

    public EmberReclaimCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new EmberReclaimCard();
    }
}
