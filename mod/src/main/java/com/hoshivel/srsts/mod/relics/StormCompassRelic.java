package com.hoshivel.srsts.mod.relics;

import com.hoshivel.srsts.core.SrRelicCatalog;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/**
 * Rare relic: empowers Electrified Mist by +5 damage and extends chain range by +1 zone.
 */
public class StormCompassRelic extends AbstractSrRelic {
    public static final String ID = SrRelicCatalog.STORM_COMPASS_ID;

    public StormCompassRelic() {
        super(ID, LandingSound.CLINK);
    }

    @Override
    public AbstractRelic makeCopy() {
        return new StormCompassRelic();
    }
}
