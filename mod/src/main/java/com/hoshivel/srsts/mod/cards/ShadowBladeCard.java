package com.hoshivel.srsts.mod.cards;

import com.hoshivel.srsts.core.TerrainBattlefield;
import com.hoshivel.srsts.mod.SrStsMod;
import com.hoshivel.srsts.mod.powers.HighGroundPower;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * Dark Shadow Common Attack: deals double High Ground bonus (+50% total) when striking from elevated vantage.
 */
public class ShadowBladeCard extends AbstractSrCard {
    public static final String ID = "sr_sts:ShadowBlade";

    public ShadowBladeCard() {
        super(ID);
    }

    @Override
    public void applyPowers() {
        super.applyPowers();
        upgradeHighGroundToDouble(TerrainBattlefield.CENTER_ZONE);
    }

    @Override
    public void calculateCardDamage(AbstractMonster mo) {
        super.calculateCardDamage(mo);
        int zone = mo != null ? SrStsMod.resolveZoneForMonster(mo) : TerrainBattlefield.CENTER_ZONE;
        upgradeHighGroundToDouble(zone);
    }

    private void upgradeHighGroundToDouble(int targetZone) {
        boolean hasPower = AbstractDungeon.player != null
                && AbstractDungeon.player.hasPower(HighGroundPower.POWER_ID);
        boolean hasElevation = SrStsMod.getBattlefield().hasHighGroundAdvantage(targetZone);
        if (hasPower || hasElevation) {
            // Super already applied +25% (either via HighGroundPower or AbstractSrCard elevation hook);
            // multiply by 6/5 to reach exact +50% without double-counting.
            this.damage = (this.damage * 6) / 5;
            this.isDamageModified = true;
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new ShadowBladeCard();
    }
}
