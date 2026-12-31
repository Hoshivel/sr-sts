package com.hoshivel.srsts.mod;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.megacrit.cardcrawl.helpers.ImageMaster;

import java.util.HashMap;
import java.util.Map;

/**
 * Centralized OpenGL texture cache for relics, powers, and terrain HUD icons.
 * Prevents texture leaks whenever {@code makeCopy()} constructs cards, relics, or potions.
 */
public final class TextureLoader {
    private static final Map<String, Texture> CACHE = new HashMap<String, Texture>();

    private TextureLoader() {
    }

    /**
     * Loads and caches a texture by classpath asset path.
     *
     * @param texturePath internal resource path (e.g. {@code srsts/images/badge.png})
     * @return cached {@link Texture}, or {@link ImageMaster#WHITE_SQUARE_IMG} if unavailable
     */
    public static Texture getTexture(String texturePath) {
        if (texturePath == null || texturePath.length() == 0) {
            return ImageMaster.WHITE_SQUARE_IMG;
        }
        Texture cached = CACHE.get(texturePath);
        if (cached != null) {
            return cached;
        }
        if (Gdx.files == null || !Gdx.files.internal(texturePath).exists()) {
            return ImageMaster.WHITE_SQUARE_IMG;
        }
        try {
            Texture loaded = new Texture(Gdx.files.internal(texturePath));
            loaded.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            CACHE.put(texturePath, loaded);
            return loaded;
        } catch (GdxRuntimeException ignored) {
            return ImageMaster.WHITE_SQUARE_IMG;
        }
    }

    /**
     * Clears and disposes all cached textures (used only during shutdown or tests).
     */
    public static void disposeAll() {
        for (Texture texture : CACHE.values()) {
            if (texture != null && texture != ImageMaster.WHITE_SQUARE_IMG) {
                texture.dispose();
            }
        }
        CACHE.clear();
    }
}
