package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Hakuto Common Skill: gain Block, lay Frost, and gain bonus Block per active Frost zone.
 */
public class CrystalGuardCard extends AbstractSrCard {
    public static final String ID = "sr_sts:CrystalGuard";

    public CrystalGuardCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new CrystalGuardCard();
    }
}
