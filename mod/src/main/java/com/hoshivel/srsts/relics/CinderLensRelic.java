package com.hoshivel.srsts.relics;

import basemod.abstracts.CustomRelic;
import com.badlogic.gdx.graphics.Texture;
import com.hoshivel.srsts.core.WeaverRelicCatalog;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/**
 * Uncommon relic: amplifies Wildfire Spread and Vine Burn Detonation damage.
 * Battle-start modifier application is owned deterministically by {@code SrStsMod.receiveOnBattleStart}.
 */
public class CinderLensRelic extends CustomRelic {
    public static final String ID = WeaverRelicCatalog.CINDER_LENS_ID;
    private static Texture cachedTexture;
    private static Texture cachedOutline;

    public CinderLensRelic() {
        super(ID, getRelicTexture(), getRelicOutline(), RelicTier.UNCOMMON, LandingSound.CLINK);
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
        return new CinderLensRelic();
    }
}
