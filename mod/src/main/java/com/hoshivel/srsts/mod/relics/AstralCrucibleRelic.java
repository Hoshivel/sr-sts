package com.hoshivel.srsts.mod.relics;

import com.hoshivel.srsts.core.SrRelicCatalog;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/**
 * Shop relic: once per turn, triggering 2 distinct elemental reactions draws 1 card and grants 1 Energy.
 */
public class AstralCrucibleRelic extends AbstractSrRelic {
    public static final String ID = SrRelicCatalog.ASTRAL_CRUCIBLE_ID;

    public AstralCrucibleRelic() {
        super(ID, LandingSound.HEAVY);
    }

    @Override
    public AbstractRelic makeCopy() {
        return new AstralCrucibleRelic();
    }
}
