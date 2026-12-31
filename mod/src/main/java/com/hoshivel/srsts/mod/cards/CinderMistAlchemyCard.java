package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Ashen Uncommon Skill: gain Block, spread Steam Veil across 3 zones, and ignite Ash for Electrified Mist.
 */
public class CinderMistAlchemyCard extends AbstractSrCard {
    public static final String ID = "sr_sts:CinderMistAlchemy";

    public CinderMistAlchemyCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new CinderMistAlchemyCard();
    }
}
