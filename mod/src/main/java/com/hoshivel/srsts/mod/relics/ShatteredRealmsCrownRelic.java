package com.hoshivel.srsts.mod.relics;

import com.hoshivel.srsts.core.SrRelicCatalog;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/**
 * Boss relic: grants +1 Energy per turn, starts combat with 2 High Ground, and empowers all 6 reactions by +3.
 */
public class ShatteredRealmsCrownRelic extends AbstractSrRelic {
    public static final String ID = SrRelicCatalog.SHATTERED_REALMS_CROWN_ID;

    public ShatteredRealmsCrownRelic() {
        super(ID, LandingSound.MAGICAL);
    }

    @Override
    public void onEquip() {
        if (AbstractDungeon.player != null && AbstractDungeon.player.energy != null) {
            AbstractDungeon.player.energy.energyMaster += 1;
        }
    }

    @Override
    public void onUnequip() {
        if (AbstractDungeon.player != null && AbstractDungeon.player.energy != null) {
            AbstractDungeon.player.energy.energyMaster -= 1;
        }
    }

    @Override
    public AbstractRelic makeCopy() {
        return new ShatteredRealmsCrownRelic();
    }
}
