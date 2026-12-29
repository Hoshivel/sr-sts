package com.hoshivel.srsts.cards;

import com.hoshivel.srsts.SrStsMod;
import com.hoshivel.srsts.core.TerrainStripEngine;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

import java.util.List;

/**
 * Rare skill raising a right-edge Wall, igniting the center, and pushing all enemies right.
 */
public class ShatteredConvergenceCard extends AbstractWeaverCard {
    public static final String ID = SrStsMod.MOD_ID + ":ShatteredConvergence";

    public ShatteredConvergenceCard() {
        super(ID);
    }

    @Override
    protected void applyTerrainEffect(AbstractPlayer p, AbstractMonster m,
                                      TerrainStripEngine engine, int zone,
                                      List<TerrainStripEngine.ReactionEvent> triggered) {
        triggered.addAll(engine.applyTerrain(TerrainStripEngine.RIGHT_ZONE,
                TerrainStripEngine.TerrainType.WALL, Math.max(1, this.magicNumber)));
        triggered.addAll(engine.applyFlame(TerrainStripEngine.CENTER_ZONE, 0));
        if (AbstractDungeon.getMonsters() != null && AbstractDungeon.getMonsters().monsters != null) {
            for (AbstractMonster monster : AbstractDungeon.getMonsters().monsters) {
                if (!monster.isDeadOrEscaped()) {
                    String key = SrStsMod.enemyKey(monster);
                    if (engine.getEnemy(key) != null) {
                        triggered.addAll(engine.pushEnemy(key, 1));
                    }
                }
            }
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new ShatteredConvergenceCard();
    }
}
