package com.hoshivel.srsts.mod.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * Ashen Rare Attack: seeds Vine then unleashes Flame across all 5 zones for cascading Wildfire detonations.
 */
public class SolarCataclysmCard extends AbstractSrCard {
    public static final String ID = "sr_sts:SolarCataclysm";

    public SolarCataclysmCard() {
        super(ID);
    }

    @Override
    public AbstractCard makeCopy() {
        return new SolarCataclysmCard();
    }
}
