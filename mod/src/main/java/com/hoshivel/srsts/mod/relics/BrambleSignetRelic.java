package com.hoshivel.srsts.mod.relics;

import com.hoshivel.srsts.core.SrRelicCatalog;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/**
 * Common relic: empowers Briar Bind damage and grants Block whenever Briar Bind triggers.
 */
public class BrambleSignetRelic extends AbstractSrRelic {
    public static final String ID = SrRelicCatalog.BRAMBLE_SIGNET_ID;

    public BrambleSignetRelic() {
        super(ID, LandingSound.FLAT);
    }

    @Override
    public AbstractRelic makeCopy() {
        return new BrambleSignetRelic();
    }
}
