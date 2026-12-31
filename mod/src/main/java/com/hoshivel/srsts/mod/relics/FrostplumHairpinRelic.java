package com.hoshivel.srsts.mod.relics;

import com.hoshivel.srsts.core.SrRelicCatalog;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/**
 * Common relic: lays Frost on Zone 0 and applies 1 Frost Mark at combat start.
 */
public class FrostplumHairpinRelic extends AbstractSrRelic {
    public static final String ID = SrRelicCatalog.FROSTPLUM_HAIRPIN_ID;

    public FrostplumHairpinRelic() {
        super(ID, LandingSound.CLINK);
    }

    @Override
    public AbstractRelic makeCopy() {
        return new FrostplumHairpinRelic();
    }
}
