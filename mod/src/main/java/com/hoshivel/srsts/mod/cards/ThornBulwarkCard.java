package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Aoiro Uncommon Power: grants Block whenever Briar Bind or Bleed deals damage and seeds Center Vine each turn.
 */
public class ThornBulwarkCard extends AbstractSrCard {
    public static final String ID = "sr_sts:ThornBulwark";

    public ThornBulwarkCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new ThornBulwarkCard();
    }
}
