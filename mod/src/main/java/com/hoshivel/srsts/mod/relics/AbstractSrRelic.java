package com.hoshivel.srsts.mod.relics;

import basemod.abstracts.CustomRelic;
import com.hoshivel.srsts.core.SrRelicCatalog;
import com.hoshivel.srsts.mod.TextureLoader;

/**
 * Shared CustomRelic base class loading textures through {@link TextureLoader}.
 * Note: {@link #getUpdatedDescription()} executes inside {@code super()} and must
 * only read {@code DESCRIPTIONS[0]} (never non-static subclass fields).
 *
 * <p>Starter-archetype shared relics (Astrolabe Shard) register as {@link RelicTier#COMMON}
 * in Slay the Spire because vanilla {@code initializeRelicList()} skips {@code STARTER} relics.
 */
public abstract class AbstractSrRelic extends CustomRelic {
    protected AbstractSrRelic(String relicId, LandingSound sound) {
        super(
                relicId,
                TextureLoader.getTexture(SrRelicCatalog.getRelic(relicId).getImagePath()),
                TextureLoader.getTexture(SrRelicCatalog.getRelic(relicId).getOutlinePath()),
                mapTier(SrRelicCatalog.getRelic(relicId).getTier()),
                sound
        );
    }

    private static RelicTier mapTier(SrRelicCatalog.RelicTier tier) {
        if (tier == SrRelicCatalog.RelicTier.STARTER || tier == SrRelicCatalog.RelicTier.COMMON) {
            return RelicTier.COMMON;
        }
        if (tier == SrRelicCatalog.RelicTier.UNCOMMON) {
            return RelicTier.UNCOMMON;
        }
        if (tier == SrRelicCatalog.RelicTier.RARE) {
            return RelicTier.RARE;
        }
        if (tier == SrRelicCatalog.RelicTier.BOSS) {
            return RelicTier.BOSS;
        }
        return RelicTier.SHOP;
    }

    @Override
    public String getUpdatedDescription() {
        return (DESCRIPTIONS != null && DESCRIPTIONS.length > 0) ? DESCRIPTIONS[0] : "";
    }
}
