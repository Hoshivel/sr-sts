package com.hoshivel.srsts.mod;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.hoshivel.srsts.core.TerrainBattlefield;
import com.hoshivel.srsts.core.TerrainBattlefield.EnemyState;
import com.hoshivel.srsts.core.TerrainBattlefield.ZoneState;
import com.hoshivel.srsts.core.TerrainReactions;
import com.hoshivel.srsts.core.TerrainReactions.ChainArc;
import com.hoshivel.srsts.core.TerrainReactions.ReactionPreview;
import com.hoshivel.srsts.core.TerrainReactions.ReactionType;
import com.hoshivel.srsts.core.TerrainReactions.TerrainType;
import com.hoshivel.srsts.mod.cards.AbstractSrCard;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.localization.UIStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.rooms.AbstractRoom;

import java.util.List;

/**
 * Renders the 5-zone live elemental terrain battlefield HUD widget above combat,
 * displaying zone elevations (+1 High Ground / 0 Low / -1 Chasm), terrain icons,
 * enemy zone markers, and live hover chain-reaction preview lines and damage deltas.
 *
 * <p>Uses only {@link SpriteBatch}, {@link TextureLoader}, and a static reusable
 * {@link Color} instance to guarantee zero per-frame GC allocation and zero
 * ShapeRenderer batch conflicts.
 */
public final class TerrainHudWidget {
    public static final String ZONES_UI_ID = SrStsMod.MOD_ID + ":Zones";
    public static final String ELEVATION_UI_ID = SrStsMod.MOD_ID + ":Elevation";
    public static final String TERRAINS_UI_ID = SrStsMod.MOD_ID + ":Terrains";
    public static final String OVERLAY_UI_ID = SrStsMod.MOD_ID + ":Overlay";

    private static final Color SAVED_COLOR = new Color();

    private static final Color BG_PANEL = new Color(0.06f, 0.08f, 0.13f, 0.84f);
    private static final Color BORDER_GOLD = new Color(0.84f, 0.72f, 0.42f, 0.90f);
    private static final Color BORDER_NORMAL = new Color(0.55f, 0.62f, 0.76f, 0.85f);
    private static final Color BORDER_CHASM = new Color(0.68f, 0.25f, 0.78f, 0.92f);
    private static final Color BORDER_PREVIEW = new Color(1.00f, 0.88f, 0.34f, 0.98f);

    private static final Color COLOR_NONE = new Color(0.16f, 0.20f, 0.28f, 0.84f);
    private static final Color COLOR_FLAME = new Color(0.76f, 0.25f, 0.12f, 0.88f);
    private static final Color COLOR_FROST = new Color(0.18f, 0.56f, 0.84f, 0.88f);
    private static final Color COLOR_VINE = new Color(0.18f, 0.54f, 0.26f, 0.88f);
    private static final Color COLOR_WALL = new Color(0.46f, 0.48f, 0.54f, 0.90f);
    private static final Color COLOR_ASH = new Color(0.40f, 0.36f, 0.42f, 0.88f);
    private static final Color COLOR_STORM = new Color(0.20f, 0.46f, 0.68f, 0.88f);
    private static final Color COLOR_STEAM = new Color(0.82f, 0.88f, 0.96f, 0.85f);

    private static final Color ARC_WILDFIRE = new Color(1.00f, 0.46f, 0.18f, 0.95f);
    private static final Color ARC_STEAM = new Color(0.84f, 0.92f, 1.00f, 0.92f);
    private static final Color ARC_SHATTER = new Color(0.42f, 0.88f, 1.00f, 0.95f);
    private static final Color ARC_BRIAR = new Color(0.38f, 0.90f, 0.46f, 0.95f);
    private static final Color ARC_WALL = new Color(0.95f, 0.78f, 0.32f, 0.95f);
    private static final Color ARC_STORM = new Color(0.46f, 0.96f, 0.98f, 0.98f);

    private static final Color TEXT_LIGHT = new Color(0.97f, 0.96f, 0.92f, 1.0f);
    private static final Color TEXT_GOLD = new Color(1.00f, 0.86f, 0.44f, 1.0f);
    private static final Color TEXT_LETHAL = new Color(1.00f, 0.36f, 0.32f, 1.0f);
    private static final Color ENEMY_PILL_BG = new Color(0.10f, 0.08f, 0.14f, 0.88f);

    private TerrainHudWidget() {
    }

    /**
     * Draws the 5-zone terrain battlefield HUD and live card hover reaction preview during combat.
     *
     * @param sb active LibGDX SpriteBatch
     * @param battlefield active 5-zone terrain battlefield
     */
    public static void render(SpriteBatch sb, TerrainBattlefield battlefield) {
        if (!SrStsConfig.isShowTerrainHud() || sb == null || battlefield == null) {
            return;
        }
        if (!CardCrawlGame.isInARun()
                || AbstractDungeon.player == null
                || AbstractDungeon.isScreenUp
                || AbstractDungeon.getCurrRoom() == null
                || AbstractDungeon.getCurrRoom().phase != AbstractRoom.RoomPhase.COMBAT) {
            return;
        }

        float scale = Settings.scale;
        float panelW = 860.0f * scale;
        float panelH = 114.0f * scale;
        float startX = (Settings.WIDTH - panelW) * 0.5f;
        float startY = Settings.HEIGHT - 210.0f * scale;
        float slotGap = 10.0f * scale;
        float slotW = (panelW - slotGap * (TerrainBattlefield.ZONE_COUNT + 1)) / TerrainBattlefield.ZONE_COUNT;
        float slotH = 66.0f * scale;
        float baseSlotY = startY + 18.0f * scale;

        UIStrings zoneUi = CardCrawlGame.languagePack.getUIString(ZONES_UI_ID);
        UIStrings elevUi = CardCrawlGame.languagePack.getUIString(ELEVATION_UI_ID);
        UIStrings terrainUi = CardCrawlGame.languagePack.getUIString(TERRAINS_UI_ID);
        UIStrings overlayUi = CardCrawlGame.languagePack.getUIString(OVERLAY_UI_ID);

        String[] zoneNames = (zoneUi != null && zoneUi.TEXT != null && zoneUi.TEXT.length >= TerrainBattlefield.ZONE_COUNT)
                ? zoneUi.TEXT
                : new String[]{"Z0", "Z1", "Z2", "Z3", "Z4"};
        String[] elevNames = (elevUi != null && elevUi.TEXT != null && elevUi.TEXT.length >= 3)
                ? elevUi.TEXT
                : new String[]{"CHASM (-1)", "LOW (0)", "HIGH (+1)"};
        String[] terrainNames = (terrainUi != null && terrainUi.TEXT != null && terrainUi.TEXT.length >= 7)
                ? terrainUi.TEXT
                : new String[]{"CLEAR", "FLAME", "FROST", "VINE", "WALL", "ASH", "STORM"};
        String[] overlayText = (overlayUi != null && overlayUi.TEXT != null && overlayUi.TEXT.length >= 8)
                ? overlayUi.TEXT
                : new String[]{"5-Zone Terrain Battlefield", "STEAM", "PREVIEW", "DMG", "BLK", "LETHAL!", "HIGH +25%", "CHASM -12"};

        ReactionPreview preview = computeHoverPreview(battlefield);

        SAVED_COLOR.set(sb.getColor());
        try {
            // Outer obsidian backdrop with thin gold frame.
            sb.setColor(BORDER_GOLD);
            sb.draw(ImageMaster.WHITE_SQUARE_IMG,
                    startX - 2.0f * scale, startY - 2.0f * scale,
                    panelW + 4.0f * scale, panelH + 4.0f * scale);
            sb.setColor(BG_PANEL);
            sb.draw(ImageMaster.WHITE_SQUARE_IMG, startX, startY, panelW, panelH);

            // Header bar (title or live preview delta summary).
            String headerText = overlayText[0];
            Color headerColor = TEXT_LIGHT;
            if (preview != null) {
                StringBuilder sbText = new StringBuilder();
                sbText.append(overlayText[2]).append(": +")
                        .append(preview.getTotalProjectedDamage()).append(" ").append(overlayText[3]);
                if (preview.getProjectedBlockGain() > 0) {
                    sbText.append(" | +").append(preview.getProjectedBlockGain()).append(" ").append(overlayText[4]);
                }
                if (preview.isHighGroundActive()) {
                    sbText.append(" | ").append(overlayText[6]);
                }
                if (preview.getCliffDropDamage() > 0) {
                    sbText.append(" | ").append(overlayText[7]);
                }
                if (preview.isAnyEnemyLethal()) {
                    sbText.append(" | ").append(overlayText[5]);
                    headerColor = TEXT_LETHAL;
                } else {
                    headerColor = TEXT_GOLD;
                }
                headerText = sbText.toString();
            }
            FontHelper.renderFontCentered(sb, FontHelper.tipBodyFont, headerText,
                    startX + panelW * 0.5f, startY + panelH - 12.0f * scale, headerColor);

            float[] zoneCenterX = new float[TerrainBattlefield.ZONE_COUNT];
            float[] zoneTopY = new float[TerrainBattlefield.ZONE_COUNT];

            for (int i = 0; i < TerrainBattlefield.ZONE_COUNT; i++) {
                ZoneState zone = battlefield.getZone(i);
                float sx = startX + slotGap + i * (slotW + slotGap);
                float elevOffset = zone.getElevation() * 5.0f * scale;
                float sy = baseSlotY + elevOffset;
                zoneCenterX[i] = sx + slotW * 0.5f;
                zoneTopY[i] = sy + slotH;

                boolean affected = preview != null && preview.getAffectedZones().contains(Integer.valueOf(i));
                Color borderColor = affected
                        ? BORDER_PREVIEW
                        : (zone.isHighGround() ? BORDER_GOLD : (zone.isChasm() ? BORDER_CHASM : BORDER_NORMAL));

                sb.setColor(borderColor);
                sb.draw(ImageMaster.WHITE_SQUARE_IMG,
                        sx - 2.0f * scale, sy - 2.0f * scale,
                        slotW + 4.0f * scale, slotH + 4.0f * scale);

                sb.setColor(colorForTerrain(zone.getTerrain()));
                sb.draw(ImageMaster.WHITE_SQUARE_IMG, sx, sy, slotW, slotH);

                // Steam veil top banner strip.
                if (zone.hasSteam()) {
                    sb.setColor(COLOR_STEAM);
                    sb.draw(ImageMaster.WHITE_SQUARE_IMG, sx, sy + slotH - 6.0f * scale, slotW, 6.0f * scale);
                }

                // Terrain icon on left side of slot.
                Texture terrainIcon = textureForTerrain(zone);
                if (terrainIcon != null && terrainIcon != ImageMaster.WHITE_SQUARE_IMG) {
                    float iconSize = 26.0f * scale;
                    sb.setColor(Color.WHITE);
                    sb.draw(terrainIcon, sx + 5.0f * scale, sy + (slotH - iconSize) * 0.5f, iconSize, iconSize);
                }

                // Elevation icon badge on top-right corner when elevated or chasm.
                Texture elevIcon = textureForElevation(zone.getElevation());
                if (elevIcon != null && elevIcon != ImageMaster.WHITE_SQUARE_IMG) {
                    float badgeSize = 18.0f * scale;
                    sb.setColor(Color.WHITE);
                    sb.draw(elevIcon, sx + slotW - badgeSize - 4.0f * scale,
                            sy + slotH - badgeSize - 4.0f * scale, badgeSize, badgeSize);
                }

                // Zone name + localized terrain label + duration.
                String tName = localizedTerrainName(zone.getTerrain(), terrainNames);
                String line1 = zoneNames[i];
                String line2 = zone.getDuration() > 0 ? (tName + " (" + zone.getDuration() + ")") : tName;
                if (zone.hasSteam()) {
                    line2 = line2 + " [" + overlayText[1] + " " + zone.getSteamTurns() + "]";
                }
                String elevTag = elevNames[zone.getElevation() + 1];

                float textX = sx + slotW * 0.54f;
                FontHelper.renderFontCentered(sb, FontHelper.tipBodyFont, line1,
                        textX, sy + slotH - 15.0f * scale, TEXT_GOLD);
                FontHelper.renderFontCentered(sb, FontHelper.tipBodyFont, line2,
                        textX, sy + slotH * 0.45f, TEXT_LIGHT);

                // Enemy markers inside this zone.
                List<EnemyState> occupants = battlefield.getEnemiesInZone(i);
                if (!occupants.isEmpty()) {
                    sb.setColor(ENEMY_PILL_BG);
                    sb.draw(ImageMaster.WHITE_SQUARE_IMG, sx + 4.0f * scale, sy + 3.0f * scale,
                            slotW - 8.0f * scale, 16.0f * scale);
                    String marker = buildEnemyMarker(occupants);
                    FontHelper.renderFontCentered(sb, FontHelper.tipBodyFont, marker,
                            sx + slotW * 0.5f, sy + 11.0f * scale, TEXT_LIGHT);
                } else if (zone.getElevation() != TerrainReactions.ELEVATION_LOW) {
                    FontHelper.renderFontCentered(sb, FontHelper.tipBodyFont, elevTag,
                            sx + slotW * 0.5f, sy + 11.0f * scale,
                            zone.isHighGround() ? TEXT_GOLD : BORDER_CHASM);
                }
            }

            // Directed chain-reaction preview arcs connecting source -> target zones.
            if (preview != null && !preview.getChainArcs().isEmpty()) {
                float arcChannelY = startY + panelH - 24.0f * scale;
                for (ChainArc arc : preview.getChainArcs()) {
                    int from = arc.getFromZone();
                    int to = arc.getToZone();
                    if (from < 0 || from >= TerrainBattlefield.ZONE_COUNT
                            || to < 0 || to >= TerrainBattlefield.ZONE_COUNT) {
                        continue;
                    }
                    Color arcColor = colorForReaction(arc.getReaction());
                    if (from == to) {
                        sb.setColor(arcColor);
                        float dot = 8.0f * scale;
                        sb.draw(ImageMaster.WHITE_SQUARE_IMG,
                                zoneCenterX[to] - dot * 0.5f, zoneTopY[to] - dot * 0.25f, dot, dot);
                    } else {
                        drawLine(sb, zoneCenterX[from], arcChannelY, zoneCenterX[to], arcChannelY,
                                3.5f * scale, arcColor);
                    }
                }
            }
        } finally {
            sb.setColor(SAVED_COLOR);
        }
    }

    private static ReactionPreview computeHoverPreview(TerrainBattlefield battlefield) {
        if (AbstractDungeon.player == null) {
            return null;
        }
        AbstractCard hovered = AbstractDungeon.player.hoveredCard;
        if (!(hovered instanceof AbstractSrCard)) {
            return null;
        }
        AbstractSrCard srCard = (AbstractSrCard) hovered;
        AbstractMonster hoveredMonster = SrStsMod.findHoveredMonster();
        int targetZone = hoveredMonster != null
                ? SrStsMod.resolveZoneForMonster(hoveredMonster)
                : TerrainBattlefield.CENTER_ZONE;
        String enemyId = hoveredMonster != null ? SrStsMod.enemyKey(hoveredMonster) : null;
        return battlefield.previewCardPlay(srCard.getDefinition(), srCard.upgraded, enemyId, targetZone);
    }

    private static String buildEnemyMarker(List<EnemyState> occupants) {
        if (occupants.size() == 1) {
            EnemyState e = occupants.get(0);
            StringBuilder sb = new StringBuilder();
            String shortName = e.getName().length() > 10 ? e.getName().substring(0, 9) + "." : e.getName();
            sb.append(shortName);
            if (e.getFrostStacks() > 0) {
                sb.append(" F").append(e.getFrostStacks());
            }
            if (e.getWildfireStacks() > 0) {
                sb.append(" W").append(e.getWildfireStacks());
            }
            if (e.getBriarRootTurns() > 0) {
                sb.append(" R").append(e.getBriarRootTurns());
            }
            return sb.toString();
        }
        return occupants.size() + "x";
    }

    private static void drawLine(SpriteBatch sb, float x1, float y1, float x2, float y2,
                                 float thickness, Color color) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float dist = (float) Math.sqrt(dx * dx + dy * dy);
        if (dist < 1.0f) {
            return;
        }
        float angle = (float) Math.toDegrees(Math.atan2(dy, dx));
        Texture pixel = ImageMaster.WHITE_SQUARE_IMG;
        sb.setColor(color);
        sb.draw(pixel,
                x1, y1 - thickness * 0.5f,
                0.0f, thickness * 0.5f,
                dist, thickness,
                1.0f, 1.0f,
                angle,
                0, 0, pixel.getWidth(), pixel.getHeight(),
                false, false);
    }

    private static String localizedTerrainName(TerrainType type, String[] terrainNames) {
        if (type == TerrainType.FLAME) {
            return terrainNames[1];
        }
        if (type == TerrainType.FROST) {
            return terrainNames[2];
        }
        if (type == TerrainType.VINE) {
            return terrainNames[3];
        }
        if (type == TerrainType.WALL) {
            return terrainNames[4];
        }
        if (type == TerrainType.ASH) {
            return terrainNames[5];
        }
        if (type == TerrainType.STORM) {
            return terrainNames[6];
        }
        return terrainNames[0];
    }

    private static Texture textureForTerrain(ZoneState zone) {
        TerrainType type = zone.getTerrain();
        if (type == TerrainType.FLAME) {
            return TextureLoader.getTexture("srsts/images/terrain/flame.png");
        }
        if (type == TerrainType.FROST) {
            return TextureLoader.getTexture("srsts/images/terrain/frost.png");
        }
        if (type == TerrainType.VINE) {
            return TextureLoader.getTexture("srsts/images/terrain/vine.png");
        }
        if (type == TerrainType.WALL) {
            return TextureLoader.getTexture("srsts/images/terrain/wall.png");
        }
        if (type == TerrainType.ASH) {
            return TextureLoader.getTexture("srsts/images/terrain/ash.png");
        }
        if (type == TerrainType.STORM) {
            return TextureLoader.getTexture("srsts/images/terrain/storm.png");
        }
        if (zone.hasSteam()) {
            return TextureLoader.getTexture("srsts/images/terrain/steam.png");
        }
        return null;
    }

    private static Texture textureForElevation(int elevation) {
        if (elevation == TerrainReactions.ELEVATION_HIGH) {
            return TextureLoader.getTexture("srsts/images/terrain/high_ground.png");
        }
        if (elevation == TerrainReactions.ELEVATION_CHASM) {
            return TextureLoader.getTexture("srsts/images/terrain/chasm.png");
        }
        return null;
    }

    private static Color colorForTerrain(TerrainType type) {
        if (type == TerrainType.FLAME) {
            return COLOR_FLAME;
        }
        if (type == TerrainType.FROST) {
            return COLOR_FROST;
        }
        if (type == TerrainType.VINE) {
            return COLOR_VINE;
        }
        if (type == TerrainType.WALL) {
            return COLOR_WALL;
        }
        if (type == TerrainType.ASH) {
            return COLOR_ASH;
        }
        if (type == TerrainType.STORM) {
            return COLOR_STORM;
        }
        return COLOR_NONE;
    }

    private static Color colorForReaction(ReactionType type) {
        if (type == ReactionType.WILDFIRE) {
            return ARC_WILDFIRE;
        }
        if (type == ReactionType.STEAM_MELTDOWN) {
            return ARC_STEAM;
        }
        if (type == ReactionType.PERMAFROST_SHATTER) {
            return ARC_SHATTER;
        }
        if (type == ReactionType.BRIAR_BIND) {
            return ARC_BRIAR;
        }
        if (type == ReactionType.WALL_SLAM) {
            return ARC_WALL;
        }
        return ARC_STORM;
    }
}
