package com.hoshivel.srsts.mod.powers;

import com.hoshivel.srsts.core.SrPowerCatalog;
import com.megacrit.cardcrawl.core.AbstractCreature;

/**
 * Tracks Frost Mark stacks on an enemy; reaching 3 stacks triggers Freeze and Permafrost Shatter.
 */
public class FrostMarkPower extends AbstractSrPower {
    public static final String POWER_ID = SrPowerCatalog.FROST_MARK_ID;

    public FrostMarkPower(AbstractCreature owner, int amount) {
        super(POWER_ID, owner, amount);
    }
}
