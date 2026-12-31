package com.hoshivel.srsts.mod.cards;

import com.hoshivel.srsts.core.TerrainBattlefield;
import com.hoshivel.srsts.core.TerrainReactions.TerrainType;
import com.hoshivel.srsts.mod.SrStsMod;
import com.hoshivel.srsts.mod.powers.BriarRootPower;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * Aoiro Common Attack: deals bonus damage per Vine zone and extra bonus damage if target has Briar Root.
 */
public class VenomPierceCard extends AbstractSrCard {
    public static final String ID = "sr_sts:VenomPierce";

    public VenomPierceCard() {
        super(ID);
    }

    @Override
    public void applyPowers() {
        int realBaseDamage = this.baseDamage;
        int vineBonus = SrStsMod.getBattlefield().countZonesWithTerrain(TerrainType.VINE) * this.magicNumber;
        this.baseDamage = realBaseDamage + vineBonus;
        try {
            super.applyPowers();
        } finally {
            this.baseDamage = realBaseDamage;
        }
        this.isDamageModified = this.damage != this.baseDamage;
    }

    @Override
    public void calculateCardDamage(AbstractMonster mo) {
        int realBaseDamage = this.baseDamage;
        TerrainBattlefield bf = SrStsMod.getBattlefield();
        int bonus = bf.countZonesWithTerrain(TerrainType.VINE) * this.magicNumber;
        if (mo != null && hasBriarRoot(bf, mo)) {
            bonus += this.magicNumber;
        }
        this.baseDamage = realBaseDamage + bonus;
        try {
            super.calculateCardDamage(mo);
        } finally {
            this.baseDamage = realBaseDamage;
        }
        this.isDamageModified = this.damage != this.baseDamage;
    }

    private static boolean hasBriarRoot(TerrainBattlefield bf, AbstractMonster mo) {
        if (mo.hasPower(BriarRootPower.POWER_ID)) {
            return true;
        }
        TerrainBattlefield.EnemyState state = bf.getEnemy(SrStsMod.enemyKey(mo));
        return state != null && state.getBriarRootTurns() > 0;
    }

    @Override
    public AbstractCard makeCopy() {
        return new VenomPierceCard();
    }
}
