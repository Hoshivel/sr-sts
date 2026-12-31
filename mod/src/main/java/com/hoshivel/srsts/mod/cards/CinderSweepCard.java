package com.hoshivel.srsts.mod.cards;

import com.hoshivel.srsts.mod.SrStsMod;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * Sekien Common Attack: targets an enemy's zone and sweeps Flame damage and terrain
 * across the target zone and both adjacent zones (targetZone - 1 .. targetZone + 1).
 */
public class CinderSweepCard extends AbstractSrCard {
    public static final String ID = "sr_sts:CinderSweep";

    public CinderSweepCard() {
        super(ID);
    }

    @Override
    public void use(final AbstractPlayer p, final AbstractMonster m) {
        SrStsMod.syncEnemiesWithDungeon();
        final int capturedZone = resolveTargetZone(m);
        final String capturedEnemyId = (m != null && !m.isDeadOrEscaped()) ? SrStsMod.enemyKey(m) : null;

        if (AbstractDungeon.getMonsters() != null && AbstractDungeon.getMonsters().monsters != null) {
            for (AbstractMonster monster : AbstractDungeon.getMonsters().monsters) {
                if (monster.isDeadOrEscaped()) {
                    continue;
                }
                int monsterZone = SrStsMod.resolveZoneForMonster(monster);
                if (Math.abs(monsterZone - capturedZone) <= 1) {
                    calculateCardDamage(monster);
                    addToBot(new DamageAction(
                            monster,
                            new DamageInfo(p, this.damage, this.damageTypeForTurn),
                            AbstractGameAction.AttackEffect.FIRE
                    ));
                }
            }
        }

        queueTerrainResolution(p, m, capturedZone, capturedEnemyId);
    }

    @Override
    public AbstractCard makeCopy() {
        return new CinderSweepCard();
    }
}
