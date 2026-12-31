package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Sekien Common Attack: deal piercing Flame damage across the target zone and next zone right.
 */
public class BlazingStarlanceCard extends AbstractSrCard {
    public static final String ID = "sr_sts:BlazingStarlance";

    public BlazingStarlanceCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new BlazingStarlanceCard();
    }
}
