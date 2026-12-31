package com.hoshivel.srsts.mod.powers;

import com.hoshivel.srsts.core.SrPowerCatalog;
import com.hoshivel.srsts.mod.SrStsMod;
import com.megacrit.cardcrawl.actions.common.HealAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.core.AbstractCreature;

/**
 * Grants bonus Block on Wildfire triggers and once per combat prevents lethal damage via solar rebirth.
 * Single-rebirth enforcement is backed by {@link com.hoshivel.srsts.core.TerrainBattlefield#canTriggerPhoenixRebirth()}
 * so replaying Flame Blade Descent cannot grant repeated rebirths in the same combat.
 */
public class PhoenixEmberPower extends AbstractSrPower {
    public static final String POWER_ID = SrPowerCatalog.PHOENIX_EMBER_ID;

    public PhoenixEmberPower(AbstractCreature owner, int amount) {
        super(POWER_ID, owner, amount);
    }

    @Override
    public int onLoseHp(int damageAmount) {
        if (this.owner != null
                && damageAmount >= this.owner.currentHealth
                && SrStsMod.getBattlefield().canTriggerPhoenixRebirth()) {
            flash();
            int revivedHp = SrStsMod.triggerPhoenixRebirth(this.amount);
            int targetHp = Math.max(1, Math.min(this.owner.maxHealth, revivedHp));
            addToTop(new RemoveSpecificPowerAction(this.owner, this.owner, POWER_ID));
            if (this.owner.currentHealth > targetHp) {
                // Clamp overkill blow directly down to targetHp without ever dropping to 0.
                return this.owner.currentHealth - targetHp;
            }
            int healDelta = targetHp - this.owner.currentHealth;
            if (healDelta > 0) {
                addToTop(new HealAction(this.owner, this.owner, healDelta));
            }
            return 0;
        }
        return damageAmount;
    }
}
