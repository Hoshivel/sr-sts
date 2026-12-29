package com.hoshivel.srsts.cards;

import com.hoshivel.srsts.SrStsMod;
import com.hoshivel.srsts.core.TerrainStripEngine;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

import java.util.List;

/**
 * Uncommon defensive skill colliding Flame and Frost to conjure a Steam Cloud.
 */
public class MistVeilCard extends AbstractWeaverCard {
    public static final String ID = SrStsMod.MOD_ID + ":MistVeil";

    public MistVeilCard() {
        super(ID);
    }

    @Override
    protected void applyTerrainEffect(AbstractPlayer p, AbstractMonster m,
                                      TerrainStripEngine engine, int zone,
                                      List<TerrainStripEngine.ReactionEvent> triggered) {
        if (engine.getZone(zone).getTerrain() == TerrainStripEngine.TerrainType.FROST) {
            triggered.addAll(engine.applyFlame(zone, 0, 1));
        } else {
            triggered.addAll(engine.applyTerrain(zone, TerrainStripEngine.TerrainType.FLAME, 1));
            triggered.addAll(engine.applyTerrain(zone, TerrainStripEngine.TerrainType.FROST, Math.max(1, this.magicNumber)));
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new MistVeilCard();
    }
}
