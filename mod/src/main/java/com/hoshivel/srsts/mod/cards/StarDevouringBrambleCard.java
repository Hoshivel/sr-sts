package com.hoshivel.srsts.mod.cards;

import com.hoshivel.srsts.core.TerrainBattlefield;
import com.hoshivel.srsts.core.TerrainReactions.TerrainType;
import com.hoshivel.srsts.mod.SrStsMod;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * Aoiro Rare Attack: fills empty zones with Vine, then deals scaled AoE damage and Briar Root to ALL enemies.
 */
public class StarDevouringBrambleCard extends AbstractSrCard {
    public static final String ID = "sr_sts:StarDevouringBramble";

    public StarDevouringBrambleCard() {
        super(ID);
    }

    private int projectedVineBonus() {
        TerrainBattlefield bf = SrStsMod.getBattlefield();
        int projectedVines = bf.countZonesWithTerrain(TerrainType.VINE)
                + bf.countZonesWithTerrain(TerrainType.NONE);
        return projectedVines * this.magicNumber;
    }

    @Override
    public void applyPowers() {
        int realBaseDamage = this.baseDamage;
        this.baseDamage = realBaseDamage + projectedVineBonus();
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
        this.baseDamage = realBaseDamage + projectedVineBonus();
        try {
            super.calculateCardDamage(mo);
        } finally {
            this.baseDamage = realBaseDamage;
        }
        this.isDamageModified = this.damage != this.baseDamage;
    }

    @Override
    public AbstractCard makeCopy() {
        return new StarDevouringBrambleCard();
    }
}
