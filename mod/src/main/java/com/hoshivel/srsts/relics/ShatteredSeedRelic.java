package com.hoshivel.srsts.relics;

import basemod.abstracts.CustomRelic;
import com.badlogic.gdx.graphics.Texture;
import com.hoshivel.srsts.core.WeaverRelicCatalog;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/**
 * Rare relic: grants Block on Steam Cloud reactions and amplifies Rift slam/edge-fall damage.
 * Battle-start modifier application is owned deterministically by {@code SrStsMod.receiveOnBattleStart}.
 */
public class ShatteredSeedRelic extends CustomRelic {
    public static final String ID = WeaverRelicCatalog.SHATTERED_SEED_ID;
    private static Texture cachedTexture;
    private static Texture cachedOutline;

    public ShatteredSeedRelic() {
        super(ID, getRelicTexture(), getRelicOutline(), RelicTier.RARE, LandingSound.MAGICAL);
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
        return new ShatteredSeedRelic();
    }
}
