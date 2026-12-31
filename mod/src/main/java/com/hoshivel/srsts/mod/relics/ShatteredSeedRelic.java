package com.hoshivel.srsts.mod.relics;

import com.hoshivel.srsts.core.SrRelicCatalog;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/**
 * Rare relic: grants Block on Steam Meltdown and adds bonus damage to Wall Slam and Cliff-Drop.
 */
public class ShatteredSeedRelic extends AbstractSrRelic {
    public static final String ID = SrRelicCatalog.SHATTERED_SEED_ID;

    public ShatteredSeedRelic() {
        super(ID, LandingSound.MAGICAL);
    }

    @Override
    public AbstractRelic makeCopy() {
        return new ShatteredSeedRelic();
    }
}
