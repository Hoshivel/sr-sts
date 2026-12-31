package com.hoshivel.srsts.mod.potions;

import com.hoshivel.srsts.core.SrPotionCatalog;
import com.megacrit.cardcrawl.potions.AbstractPotion;

/**
 * Uncommon potion: lays Frost and applies 3 Frost Mark stacks to trigger immediate Permafrost Shatter.
 */
public class FrostbiteDraughtPotion extends AbstractSrPotion {
    public static final String ID = SrPotionCatalog.FROSTBITE_DRAUGHT_ID;

    public FrostbiteDraughtPotion() {
        super(ID, PotionSize.BOTTLE, PotionColor.BLUE);
    }

    @Override
    public int getPotency(int ascensionLevel) {
        return SrPotionCatalog.getPotion(ID).getBasePotency();
    }

    @Override
    public AbstractPotion makeCopy() {
        return new FrostbiteDraughtPotion();
    }
}
