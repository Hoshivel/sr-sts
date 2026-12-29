package com.hoshivel.srsts.relics;

import basemod.abstracts.CustomRelic;
import com.badlogic.gdx.graphics.Texture;
import com.hoshivel.srsts.core.WeaverRelicCatalog;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/**
 * Common relic: plants Vine in the Center zone at battle start and grants Block on the first reaction each turn.
 * Battle-start terrain mutation is owned deterministically by {@code SrStsMod.receiveOnBattleStart}.
 */
public class AstrolabeShardRelic extends CustomRelic {
    public static final String ID = WeaverRelicCatalog.ASTROLABE_SHARD_ID;
    private static Texture cachedTexture;
    private static Texture cachedOutline;

    public AstrolabeShardRelic() {
        super(ID, getRelicTexture(), getRelicOutline(), RelicTier.COMMON, LandingSound.MAGICAL);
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
        return new AstrolabeShardRelic();
    }
}
