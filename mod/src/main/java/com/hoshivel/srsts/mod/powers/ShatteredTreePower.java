package com.hoshivel.srsts.mod.powers;

import com.hoshivel.srsts.core.SrPowerCatalog;
import com.megacrit.cardcrawl.core.AbstractCreature;

/**
 * Persistent Ashen power channeling the Shattered Realms Tree: grants bonus damage and Block on every reaction.
 */
public class ShatteredTreePower extends AbstractSrPower {
    public static final String POWER_ID = SrPowerCatalog.SHATTERED_TREE_ID;

    public ShatteredTreePower(AbstractCreature owner, int amount) {
        super(POWER_ID, owner, amount);
    }
}
