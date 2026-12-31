package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Dark Shadow Uncommon Attack: erects a Wall ahead of target, deals damage, and Rift-pushes into Wall Slam.
 */
public class RiftRamCard extends AbstractSrCard {
    public static final String ID = "sr_sts:RiftRam";

    public RiftRamCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new RiftRamCard();
    }
}
