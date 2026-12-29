package com.hoshivel.srsts;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.hoshivel.srsts.core.TerrainStripEngine;
import com.hoshivel.srsts.core.TerrainStripEngine.TerrainType;
import com.hoshivel.srsts.core.TerrainStripEngine.ZoneState;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.localization.UIStrings;
import com.megacrit.cardcrawl.rooms.AbstractRoom;

/**
 * Renders the 3-zone elemental terrain strip overlay directly inside the active
 * SpriteBatch using {@link ImageMaster#WHITE_SQUARE_IMG} to avoid ShapeRenderer conflicts.
 */
public final class TerrainOverlayRenderer {
    public static final String ZONES_UI_ID = SrStsMod.MOD_ID + ":Zones";
    public static final String OVERLAY_UI_ID = SrStsMod.MOD_ID + ":Overlay";

    private static final Color BG_PANEL = new Color(0.08f, 0.10f, 0.15f, 0.78f);
    private static final Color BORDER_COLOR = new Color(0.75f, 0.78f, 0.88f, 0.85f);
    private static final Color COLOR_NONE = new Color(0.20f, 0.24f, 0.30f, 0.80f);
    private static final Color COLOR_FLAME = new Color(0.92f, 0.34f, 0.16f, 0.88f);
    private static final Color COLOR_FROST = new Color(0.24f, 0.68f, 0.94f, 0.88f);
    private static final Color COLOR_WALL = new Color(0.56f, 0.56f, 0.60f, 0.90f);
    private static final Color COLOR_VINE = new Color(0.24f, 0.68f, 0.32f, 0.88f);
    private static final Color COLOR_STEAM = new Color(0.84f, 0.88f, 0.95f, 0.85f);
    private static final Color TEXT_LIGHT = new Color(0.98f, 0.97f, 0.93f, 1.0f);

    private TerrainOverlayRenderer() {
    }

    /**
     * Draws the 3-zone strip when currently inside an active combat room.
     *
     * @param sb active LibGDX SpriteBatch
     * @param engine active terrain strip engine
     */
    public static void render(SpriteBatch sb, TerrainStripEngine engine) {
        if (sb == null || engine == null) {
            return;
        }
        if (AbstractDungeon.player == null
                || AbstractDungeon.isScreenUp
                || AbstractDungeon.getCurrRoom() == null
                || AbstractDungeon.getCurrRoom().phase != AbstractRoom.RoomPhase.COMBAT) {
            return;
        }

        float scale = Settings.scale;
        float panelW = 540.0f * scale;
        float panelH = 74.0f * scale;
        float startX = (Settings.WIDTH - panelW) * 0.5f;
        float startY = Settings.HEIGHT - 168.0f * scale;
        float slotGap = 10.0f * scale;
        float slotW = (panelW - slotGap * 4.0f) / TerrainStripEngine.ZONE_COUNT;
        float slotH = 44.0f * scale;
        float slotY = startY + 12.0f * scale;

        Color previousColor = sb.getColor().cpy();
        try {
            // Outer backdrop panel.
            sb.setColor(BG_PANEL);
            sb.draw(ImageMaster.WHITE_SQUARE_IMG, startX, startY, panelW, panelH);

            UIStrings zoneStrings = CardCrawlGame.languagePack.getUIString(ZONES_UI_ID);
            UIStrings overlayStrings = CardCrawlGame.languagePack.getUIString(OVERLAY_UI_ID);
            String[] zoneNames = (zoneStrings != null && zoneStrings.TEXT != null && zoneStrings.TEXT.length >= 3)
                    ? zoneStrings.TEXT
                    : new String[]{"Left", "Center", "Right"};
            String header = (overlayStrings != null && overlayStrings.TEXT != null && overlayStrings.TEXT.length >= 1)
                    ? overlayStrings.TEXT[0]
                    : "Terrain Strip";
            String steamTag = (overlayStrings != null && overlayStrings.TEXT != null && overlayStrings.TEXT.length >= 2)
                    ? overlayStrings.TEXT[1]
                    : "STEAM";

            FontHelper.renderFontCentered(sb, FontHelper.tipBodyFont, header,
                    startX + panelW * 0.5f, startY + panelH - 10.0f * scale, TEXT_LIGHT);

            for (int i = 0; i < TerrainStripEngine.ZONE_COUNT; i++) {
                ZoneState zone = engine.getZone(i);
                float sx = startX + slotGap + i * (slotW + slotGap);

                sb.setColor(BORDER_COLOR);
                sb.draw(ImageMaster.WHITE_SQUARE_IMG, sx - 2.0f * scale, slotY - 2.0f * scale,
                        slotW + 4.0f * scale, slotH + 4.0f * scale);

                sb.setColor(colorForTerrain(zone.getTerrain()));
                sb.draw(ImageMaster.WHITE_SQUARE_IMG, sx, slotY, slotW, slotH);

                String label = zoneNames[i] + ": " + zone.getTerrain().name();
                if (zone.getDuration() > 0) {
                    label += " (" + zone.getDuration() + ")";
                }
                if (zone.hasSteam()) {
                    label += " [" + steamTag + " " + zone.getSteamTurns() + "]";
                    sb.setColor(COLOR_STEAM);
                    sb.draw(ImageMaster.WHITE_SQUARE_IMG, sx, slotY + slotH - 6.0f * scale,
                            slotW, 6.0f * scale);
                }
                if (label.length() > 22) {
                    label = label.substring(0, 20) + "..";
                }

                FontHelper.renderFontCentered(sb, FontHelper.tipBodyFont, label,
                        sx + slotW * 0.5f, slotY + slotH * 0.5f, TEXT_LIGHT);
            }
        } finally {
            sb.setColor(previousColor);
        }
    }

    private static Color colorForTerrain(TerrainType type) {
        if (type == TerrainType.FLAME) {
            return COLOR_FLAME;
        }
        if (type == TerrainType.FROST) {
            return COLOR_FROST;
        }
        if (type == TerrainType.WALL) {
            return COLOR_WALL;
        }
        if (type == TerrainType.VINE) {
            return COLOR_VINE;
        }
        return COLOR_NONE;
    }
}
