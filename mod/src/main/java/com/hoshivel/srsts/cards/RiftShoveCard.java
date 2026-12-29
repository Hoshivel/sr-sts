package com.hoshivel.srsts.cards;

import com.hoshivel.srsts.SrStsMod;
import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Basic attack dealing light damage and pushing the target right (+1).
 */
public class RiftShoveCard extends AbstractWeaverCard {
    public static final String ID = SrStsMod.MOD_ID + ":RiftShove";

    public RiftShoveCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new RiftShoveCard();
    }
}
