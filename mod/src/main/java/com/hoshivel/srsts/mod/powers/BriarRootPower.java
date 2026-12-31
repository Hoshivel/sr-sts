package com.hoshivel.srsts.mod.powers;

import com.hoshivel.srsts.core.SrPowerCatalog;
import com.megacrit.cardcrawl.core.AbstractCreature;

/**
 * Tracks Briar Root duration on an enemy; periodic bleed ticks and Venom Pierce synergy are
 * synchronized with TerrainBattlefield.
 */
public class BriarRootPower extends AbstractSrPower {
    public static final String POWER_ID = SrPowerCatalog.BRIAR_ROOT_ID;

    public BriarRootPower(AbstractCreature owner, int amount) {
        super(POWER_ID, owner, amount);
        this.isTurnBased = true;
    }
}
