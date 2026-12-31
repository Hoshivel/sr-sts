package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Sekien Basic Attack: deal damage and ignite Flame terrain on the target's zone.
 */
public class SparkStrikeCard extends AbstractSrCard {
    public static final String ID = "sr_sts:SparkStrike";

    public SparkStrikeCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new SparkStrikeCard();
    }
}
