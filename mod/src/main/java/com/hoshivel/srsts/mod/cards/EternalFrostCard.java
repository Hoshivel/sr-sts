package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Hakuto Rare Power: blankets all 5 zones in Frost and empowers Permafrost Shatter each turn.
 */
public class EternalFrostCard extends AbstractSrCard {
    public static final String ID = "sr_sts:EternalFrost";

    public EternalFrostCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new EternalFrostCard();
    }
}
