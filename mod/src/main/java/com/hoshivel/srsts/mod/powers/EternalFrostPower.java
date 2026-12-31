package com.hoshivel.srsts.mod.powers;

import com.hoshivel.srsts.core.SrPowerCatalog;
import com.megacrit.cardcrawl.core.AbstractCreature;

/**
 * Persistent Hakuto power: applies Frost Mark to enemies at turn start and empowers Permafrost Shatter damage.
 */
public class EternalFrostPower extends AbstractSrPower {
    public static final String POWER_ID = SrPowerCatalog.ETERNAL_FROST_ID;

    public EternalFrostPower(AbstractCreature owner, int amount) {
        super(POWER_ID, owner, amount);
    }
}
