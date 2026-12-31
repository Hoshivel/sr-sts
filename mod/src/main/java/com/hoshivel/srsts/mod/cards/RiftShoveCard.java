package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Dark Shadow Basic Attack: deal damage and Rift-push the target right across the 5-zone battlefield.
 */
public class RiftShoveCard extends AbstractSrCard {
    public static final String ID = "sr_sts:RiftShove";

    public RiftShoveCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new RiftShoveCard();
    }
}
