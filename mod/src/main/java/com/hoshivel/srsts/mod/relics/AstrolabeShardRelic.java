package com.hoshivel.srsts.mod.relics;

import com.hoshivel.srsts.core.SrRelicCatalog;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/**
 * Starter relic: raises Zone 2 to High Ground, plants Vine for 2 turns, and grants Block on first reaction each turn.
 */
public class AstrolabeShardRelic extends AbstractSrRelic {
    public static final String ID = SrRelicCatalog.ASTROLABE_SHARD_ID;

    public AstrolabeShardRelic() {
        super(ID, LandingSound.MAGICAL);
    }

    @Override
    public AbstractRelic makeCopy() {
        return new AstrolabeShardRelic();
    }
}
