package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Aoiro Common Skill: gain Block, plant Vine, and apply Briar Root plus Weak.
 */
public class BriarSnareCard extends AbstractSrCard {
    public static final String ID = "sr_sts:BriarSnare";

    public BriarSnareCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new BriarSnareCard();
    }
}
