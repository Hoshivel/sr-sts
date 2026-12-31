package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Hakuto Common Skill: gain Block and lay Frost across 3 adjacent zones with Frost Mark.
 */
public class BlizzardApproachesCard extends AbstractSrCard {
    public static final String ID = "sr_sts:BlizzardApproaches";

    public BlizzardApproachesCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new BlizzardApproachesCard();
    }
}
