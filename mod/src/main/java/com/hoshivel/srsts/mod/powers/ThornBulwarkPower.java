package com.hoshivel.srsts.mod.powers;

import com.hoshivel.srsts.core.SrPowerCatalog;
import com.megacrit.cardcrawl.core.AbstractCreature;

/**
 * Persistent Aoiro power: grants Block on Briar Bind and bleed damage and plants Center Vine each turn.
 */
public class ThornBulwarkPower extends AbstractSrPower {
    public static final String POWER_ID = SrPowerCatalog.THORN_BULWARK_ID;

    public ThornBulwarkPower(AbstractCreature owner, int amount) {
        super(POWER_ID, owner, amount);
    }
}
