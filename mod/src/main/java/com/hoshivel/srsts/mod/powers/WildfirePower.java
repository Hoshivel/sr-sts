package com.hoshivel.srsts.mod.powers;

import com.hoshivel.srsts.core.SrPowerCatalog;
import com.megacrit.cardcrawl.core.AbstractCreature;

/**
 * Tracks Wildfire burn stacks on an enemy; periodic tick damage is driven by TerrainBattlefield.
 */
public class WildfirePower extends AbstractSrPower {
    public static final String POWER_ID = SrPowerCatalog.WILDFIRE_ID;

    public WildfirePower(AbstractCreature owner, int amount) {
        super(POWER_ID, owner, amount);
    }
}
