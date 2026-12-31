package com.hoshivel.srsts.mod.powers;

import com.hoshivel.srsts.core.SrPowerCatalog;
import com.megacrit.cardcrawl.actions.common.ReducePowerAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;

/**
 * Grants +25% normal attack damage from elevated High Ground vantage.
 */
public class HighGroundPower extends AbstractSrPower {
    public static final String POWER_ID = SrPowerCatalog.HIGH_GROUND_ID;

    public HighGroundPower(AbstractCreature owner, int turns) {
        super(POWER_ID, owner, turns);
        this.isTurnBased = true;
    }

    @Override
    public float atDamageGive(float damage, DamageInfo.DamageType type) {
        if (type == DamageInfo.DamageType.NORMAL) {
            return damage * 1.25f;
        }
        return damage;
    }

    @Override
    public void atEndOfRound() {
        if (this.amount <= 1) {
            addToBot(new RemoveSpecificPowerAction(this.owner, this.owner, POWER_ID));
        } else {
            addToBot(new ReducePowerAction(this.owner, this.owner, POWER_ID, 1));
        }
    }
}
