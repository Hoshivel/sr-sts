package com.hoshivel.srsts.mod.relics;

import com.hoshivel.srsts.core.SrRelicCatalog;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/**
 * Common relic: ignites Flame on Zone 4 at combat start and boosts Wildfire damage.
 */
public class EmberFlintRelic extends AbstractSrRelic {
    public static final String ID = SrRelicCatalog.EMBER_FLINT_ID;

    public EmberFlintRelic() {
        super(ID, LandingSound.HEAVY);
    }

    @Override
    public AbstractRelic makeCopy() {
        return new EmberFlintRelic();
    }
}
