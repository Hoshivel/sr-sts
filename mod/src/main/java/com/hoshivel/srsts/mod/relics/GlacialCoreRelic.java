package com.hoshivel.srsts.mod.relics;

import com.hoshivel.srsts.core.SrRelicCatalog;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/**
 * Uncommon relic: empowers Permafrost Shatter by +6 damage and applies 1 Weak.
 */
public class GlacialCoreRelic extends AbstractSrRelic {
    public static final String ID = SrRelicCatalog.GLACIAL_CORE_ID;

    public GlacialCoreRelic() {
        super(ID, LandingSound.SOLID);
    }

    @Override
    public AbstractRelic makeCopy() {
        return new GlacialCoreRelic();
    }
}
