package com.hoshivel.srsts.relics;

import basemod.abstracts.CustomRelic;
import com.badlogic.gdx.graphics.Texture;
import com.hoshivel.srsts.core.WeaverRelicCatalog;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/**
 * Uncommon relic: amplifies Frost Freeze Shatter burst damage.
 * Battle-start modifier application is owned deterministically by {@code SrStsMod.receiveOnBattleStart}.
 */
public class GlacialCoreRelic extends CustomRelic {
    public static final String ID = WeaverRelicCatalog.GLACIAL_CORE_ID;
    private static Texture cachedTexture;
    private static Texture cachedOutline;

    public GlacialCoreRelic() {
        super(ID, getRelicTexture(), getRelicOutline(), RelicTier.UNCOMMON, LandingSound.SOLID);
    }

    private static Texture getRelicTexture() {
        if (cachedTexture == null) {
            cachedTexture = ImageMaster.loadImage(WeaverRelicCatalog.getRelic(ID).getImagePath());
        }
        return cachedTexture;
    }

    private static Texture getRelicOutline() {
        if (cachedOutline == null) {
            cachedOutline = ImageMaster.loadImage(WeaverRelicCatalog.getRelic(ID).getOutlinePath());
        }
        return cachedOutline;
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public AbstractRelic makeCopy() {
        return new GlacialCoreRelic();
    }
}
