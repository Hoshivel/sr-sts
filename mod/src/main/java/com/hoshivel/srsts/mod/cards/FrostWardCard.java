package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Hakuto Basic Skill: gain Block, lay Frost, and apply 1 Frost Mark to enemies in the zone.
 */
public class FrostWardCard extends AbstractSrCard {
    public static final String ID = "sr_sts:FrostWard";

    public FrostWardCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new FrostWardCard();
    }
}
