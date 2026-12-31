package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Hakuto Common Attack: deal damage, lay Frost, and apply Frost Mark stacks toward Permafrost Shatter.
 */
public class GlacialLanceCard extends AbstractSrCard {
    public static final String ID = "sr_sts:GlacialLance";

    public GlacialLanceCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new GlacialLanceCard();
    }
}
