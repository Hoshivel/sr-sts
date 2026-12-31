package com.hoshivel.srsts.mod.potions;

import com.hoshivel.srsts.core.SrPotionCatalog;
import com.megacrit.cardcrawl.potions.AbstractPotion;

/**
 * Uncommon potion: erects a Wall ahead of the target and Rift-pushes them right into Wall Slam.
 */
public class RiftShiftTonicPotion extends AbstractSrPotion {
    public static final String ID = SrPotionCatalog.RIFT_SHIFT_TONIC_ID;

    public RiftShiftTonicPotion() {
        super(ID, PotionSize.BOLT, PotionColor.SNECKO);
    }

    @Override
    public int getPotency(int ascensionLevel) {
        return SrPotionCatalog.getPotion(ID).getBasePotency();
    }

    @Override
    public AbstractPotion makeCopy() {
        return new RiftShiftTonicPotion();
    }
}
