package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Ashen Rare Power: channels the Shattered Realms Tree for High Ground plus bonus damage and Block on every reaction.
 */
public class WorldTreeSanctuaryCard extends AbstractSrCard {
    public static final String ID = "sr_sts:WorldTreeSanctuary";

    public WorldTreeSanctuaryCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new WorldTreeSanctuaryCard();
    }
}
