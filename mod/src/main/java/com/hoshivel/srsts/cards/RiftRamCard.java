package com.hoshivel.srsts.cards;

import com.hoshivel.srsts.SrStsMod;
import com.hoshivel.srsts.core.TerrainStripEngine;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

import java.util.List;

/**
 * Uncommon attack raising a Wall in the adjacent right zone and slamming the target into it.
 */
public class RiftRamCard extends AbstractWeaverCard {
    public static final String ID = SrStsMod.MOD_ID + ":RiftRam";

    public RiftRamCard() {
        super(ID);
    }

    @Override
    protected void applyTerrainEffect(AbstractPlayer p, AbstractMonster m,
                                      TerrainStripEngine engine, int zone,
                                      List<TerrainStripEngine.ReactionEvent> triggered) {
        int wallZone = Math.min(TerrainStripEngine.RIGHT_ZONE, zone + 1);
        if (wallZone != zone) {
            triggered.addAll(engine.applyTerrain(wallZone, TerrainStripEngine.TerrainType.WALL,
                    Math.max(1, this.magicNumber)));
        }
        if (m != null) {
            String key = SrStsMod.enemyKey(m);
            if (engine.getEnemy(key) != null) {
                triggered.addAll(engine.pushEnemy(key, 1));
            }
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new RiftRamCard();
    }
}
