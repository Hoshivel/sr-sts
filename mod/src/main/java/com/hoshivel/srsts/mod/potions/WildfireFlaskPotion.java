package com.hoshivel.srsts.mod.potions;

import com.hoshivel.srsts.core.SrPotionCatalog;
import com.megacrit.cardcrawl.potions.AbstractPotion;

/**
 * Common potion: seeds Vine and ignites Flame across Zones 1-3 for cascading Wildfire detonations.
 */
public class WildfireFlaskPotion extends AbstractSrPotion {
    public static final String ID = SrPotionCatalog.WILDFIRE_FLASK_ID;

    public WildfireFlaskPotion() {
        super(ID, PotionSize.SPHERE, PotionColor.EXPLOSIVE);
    }

    @Override
    public int getPotency(int ascensionLevel) {
        return SrPotionCatalog.getPotion(ID).getBasePotency();
    }

    @Override
    public AbstractPotion makeCopy() {
        return new WildfireFlaskPotion();
    }
}
