package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Ashen Common Skill: gain Block and lay volatile Ash terrain to trigger Electrified Mist.
 */
public class AshCatalystCard extends AbstractSrCard {
    public static final String ID = "sr_sts:AshCatalyst";

    public AshCatalystCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new AshCatalystCard();
    }
}
