package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Hakuto Uncommon Skill: gain Block and heal HP while pulsing Frost Mark across Frost zones.
 */
public class WhiteLotusHymnCard extends AbstractSrCard {
    public static final String ID = "sr_sts:WhiteLotusHymn";

    public WhiteLotusHymnCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new WhiteLotusHymnCard();
    }
}
