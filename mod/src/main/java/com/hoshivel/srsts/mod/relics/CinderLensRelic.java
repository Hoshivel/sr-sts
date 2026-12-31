package com.hoshivel.srsts.mod.relics;

import com.hoshivel.srsts.core.SrRelicCatalog;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/**
 * Uncommon relic: empowers Wildfire detonation and spread damage by +5.
 */
public class CinderLensRelic extends AbstractSrRelic {
    public static final String ID = SrRelicCatalog.CINDER_LENS_ID;

    public CinderLensRelic() {
        super(ID, LandingSound.CLINK);
    }

    @Override
    public AbstractRelic makeCopy() {
        return new CinderLensRelic();
    }
}
