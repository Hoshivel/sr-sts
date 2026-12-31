package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Dark Shadow Common Skill: gain Block and seize High Ground (+25% attack damage) elevation.
 */
public class VantageLeapCard extends AbstractSrCard {
    public static final String ID = "sr_sts:VantageLeap";

    public VantageLeapCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new VantageLeapCard();
    }
}
