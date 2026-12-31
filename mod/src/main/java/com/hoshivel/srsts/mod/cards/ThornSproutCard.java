package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Aoiro Basic Skill: gain Block, plant Vine on target zone, and apply Briar Root.
 */
public class ThornSproutCard extends AbstractSrCard {
    public static final String ID = "sr_sts:ThornSprout";

    public ThornSproutCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new ThornSproutCard();
    }
}
