import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";
import {
  PainterCanvas,
  decodePng,
  drawPixelText,
  measurePixelText,
  lerpColor,
} from "./art-engine.mjs";
import { CARD_PAINTERS } from "./card-painters.mjs";
import { RELIC_SPECS, POTION_SPECS, POWER_SPECS, TERRAIN_ICON_KEYS } from "./gen-assets.mjs";

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const ROOT = path.resolve(__dirname, "..");
const IMG_ROOT = path.join(ROOT, "mod/src/main/resources/srsts/images");

const W = 1280;
const H = 720;

const HERO_ACCENT = {
  HAKUTO: [108, 212, 255],
  SEKIEN: [255, 134, 48],
  SHADOW: [188, 122, 255],
  AOIRO: [116, 232, 118],
  ASHEN: [244, 202, 104],
};

const RARITY_COLOR = {
  BASIC: [176, 184, 198],
  COMMON: [194, 206, 222],
  UNCOMMON: [94, 198, 252],
  RARE: [248, 202, 88],
  STARTER: [186, 198, 214],
  BOSS: [244, 104, 88],
  SHOP: [118, 238, 218],
};

function parseOutDir() {
  const args = process.argv.slice(2);
  for (let i = 0; i < args.length; i++) {
    if (args[i] === "--out" && args[i + 1]) {
      return path.resolve(args[i + 1]);
    }
    if (args[i].startsWith("--out=")) {
      return path.resolve(args[i].slice("--out=".length));
    }
  }
  return path.join(ROOT, "dist/previews");
}

function loadPngCanvas(relPath) {
  const full = path.join(IMG_ROOT, relPath);
  const decoded = decodePng(fs.readFileSync(full));
  const c = new PainterCanvas(decoded.width, decoded.height);
  decoded.data.copy(c.data);
  return c;
}

function fillBackdrop(c, title, subtitle, seed) {
  c.fillAtmosphericSky(
    [[10, 12, 22], [18, 22, 36], [24, 28, 44], [12, 14, 24]],
    seed,
    [76, 92, 134],
    0.16,
    0.02
  );
  // Subtle top banner bar
  for (let y = 0; y < 56; y++) {
    for (let x = 0; x < W; x++) {
      c.blendPixel(x, y, 8, 10, 18, 200);
    }
  }
  for (let x = 0; x < W; x++) {
    c.blendPixel(x, 56, 218, 178, 92, 220);
    c.blendPixel(x, 57, 84, 62, 30, 190);
  }
  drawPixelText(c, title, 24, 14, 2, [252, 234, 166], [8, 8, 14]);
  drawPixelText(c, subtitle, 24, 38, 1, [176, 196, 224], [8, 8, 14]);
  const badge = loadPngCanvas("badge.png");
  c.composite(badge, W - 50, 12, 1.0);
}

function drawBox(c, x, y, w, h, fillCol, borderCol, alpha = 230) {
  for (let py = y; py < y + h; py++) {
    for (let px = x; px < x + w; px++) {
      const isBorder = px === x || px === x + w - 1 || py === y || py === y + h - 1;
      const col = isBorder ? borderCol : fillCol;
      c.blendPixel(px, py, col[0], col[1], col[2], isBorder ? 245 : alpha);
    }
  }
}

function renderCardGallery(cards, title, subtitle, seed) {
  const c = new PainterCanvas(W, H);
  fillBackdrop(c, title, subtitle, seed);

  const cols = 6;
  const rows = 3;
  const cellW = 198;
  const cellH = 202;
  const gapX = 10;
  const gapY = 12;
  const startX = Math.floor((W - (cols * cellW + (cols - 1) * gapX)) / 2);
  const startY = 72;

  for (let i = 0; i < cards.length && i < cols * rows; i++) {
    const spec = cards[i];
    const col = i % cols;
    const row = Math.floor(i / cols);
    const x = startX + col * (cellW + gapX);
    const y = startY + row * (cellH + gapY);

    const heroCol = HERO_ACCENT[spec.hero] || [200, 200, 200];
    const rarCol = RARITY_COLOR[spec.rarity] || [200, 200, 200];
    drawBox(c, x, y, cellW, cellH, [20, 24, 36], rarCol, 236);

    // Scaled painterly card art (186x141 keeps exact 250:190 aspect ratio)
    const art = loadPngCanvas(`cards/${spec.key}.png`).scaleTo(186, 141);
    c.composite(art, x + 6, y + 6, 1.0);

    // Cost orb in top-left corner of card frame
    c.fillShadedOrb(x + 15, y + 15, 11, [252, 236, 168], [198, 146, 52], [74, 48, 20], [255, 250, 224]);
    drawPixelText(c, String(spec.cost), x + 12, y + 10, 1, [16, 12, 18], null);

    // Card title & hero/rarity footer
    const titleLabel = spec.title.length > 26 ? `${spec.title.slice(0, 24)}..` : spec.title;
    const tw = measurePixelText(titleLabel, 1);
    drawPixelText(c, titleLabel, x + Math.max(6, Math.floor((cellW - tw) / 2)), y + 156, 1, [248, 242, 226]);

    // Archetype color bar + rarity tag
    drawBox(c, x + 8, y + 174, 72, 18, [14, 18, 28], heroCol, 220);
    drawPixelText(c, spec.hero, x + 14, y + 180, 1, heroCol);

    const rw = measurePixelText(spec.rarity, 1);
    drawPixelText(c, spec.rarity, x + cellW - rw - 10, y + 180, 1, rarCol);
  }
  return c.toPng();
}

function renderRelicsPotionsPowers() {
  const c = new PainterCanvas(W, H);
  fillBackdrop(
    c,
    "SHATTERED REALMS: TERRAIN WEAVER V1.0.0 - RELICS, POTIONS, POWERS & TERRAIN ICONS",
    "10 MECHANICAL RELICS (WITH WHITE OUTLINES) | 3 ELEMENTAL POTIONS | 8 POWERS | 9 TERRAIN HUD ICONS",
    701
  );

  // Section 1: 10 Relics (5x2 grid on left-top)
  drawPixelText(c, "10 MECHANICAL RELICS (128X128 + OUTLINES)", 26, 68, 1, [244, 212, 124]);
  for (let i = 0; i < RELIC_SPECS.length; i++) {
    const spec = RELIC_SPECS[i];
    const col = i % 5;
    const row = Math.floor(i / 5);
    const x = 24 + col * 248;
    const y = 84 + row * 142;
    const tierCol = RARITY_COLOR[spec.tier] || [200, 200, 200];
    drawBox(c, x, y, 238, 132, [20, 24, 38], tierCol, 232);

    const sprite = loadPngCanvas(`relics/${spec.key}.png`).scaleTo(92, 92);
    const outline = loadPngCanvas(`relics/outline/${spec.key}.png`).scaleTo(60, 60);
    c.composite(sprite, x + 12, y + 10, 1.0);
    drawBox(c, x + 154, y + 16, 70, 70, [14, 16, 26], [84, 92, 114], 235);
    c.composite(outline, x + 159, y + 21, 0.9);
    drawPixelText(c, "OUTLINE", x + 168, y + 90, 1, [146, 158, 182]);

    const shortName = spec.name.length > 22 ? `${spec.name.slice(0, 20)}..` : spec.name;
    drawPixelText(c, shortName, x + 12, y + 104, 1, [246, 240, 224]);
    drawPixelText(c, spec.tier, x + 12, y + 117, 1, tierCol);
  }

  // Section 2: 3 Potions (bottom-left)
  drawPixelText(c, "3 ELEMENTAL POTIONS (64X64)", 26, 382, 1, [146, 226, 255]);
  for (let i = 0; i < POTION_SPECS.length; i++) {
    const p = POTION_SPECS[i];
    const x = 24 + i * 198;
    const y = 398;
    drawBox(c, x, y, 188, 126, [20, 26, 40], [126, 198, 238], 232);
    const img = loadPngCanvas(`potions/${p.key}.png`).scaleTo(80, 80);
    c.composite(img, x + 54, y + 10, 1.0);
    const tw = measurePixelText(p.name, 1);
    drawPixelText(c, p.name, x + Math.max(6, Math.floor((188 - tw) / 2)), y + 102, 1, [246, 242, 230]);
  }

  // Section 3: 8 Custom Powers (4x2 grid bottom-right)
  drawPixelText(c, "8 POWER EMBLEMS (84X84 & 32X32)", 638, 382, 1, [248, 182, 114]);
  for (let i = 0; i < POWER_SPECS.length; i++) {
    const pw = POWER_SPECS[i];
    const col = i % 4;
    const row = Math.floor(i / 4);
    const x = 636 + col * 156;
    const y = 398 + row * 102;
    drawBox(c, x, y, 148, 92, [20, 24, 38], [202, 166, 98], 232);
    const lg = loadPngCanvas(`powers/${pw.key}_84.png`).scaleTo(58, 58);
    const sm = loadPngCanvas(`powers/${pw.key}_32.png`);
    c.composite(lg, x + 8, y + 10, 1.0);
    c.composite(sm, x + 76, y + 24, 1.0);
    const shortPw = pw.name.length > 15 ? `${pw.name.slice(0, 14)}.` : pw.name;
    drawPixelText(c, shortPw, x + 8, y + 76, 1, [246, 240, 224]);
    drawPixelText(c, "32PX", x + 76, y + 60, 1, [154, 170, 196]);
  }

  // Section 4: 9 Terrain & Elevation HUD Icons (bottom strip)
  drawPixelText(c, "9 TERRAIN & ELEVATION HUD ICONS (48X48)", 26, 548, 1, [146, 242, 166]);
  for (let i = 0; i < TERRAIN_ICON_KEYS.length; i++) {
    const key = TERRAIN_ICON_KEYS[i];
    const x = 24 + i * 67;
    const y = 564;
    drawBox(c, x, y, 61, 86, [18, 24, 36], [116, 152, 186], 230);
    const icon = loadPngCanvas(`terrain/${key}.png`);
    c.composite(icon, x + 6, y + 8, 1.0);
    const lbl = key.replace("_ground", "").slice(0, 8);
    const lw = measurePixelText(lbl, 1);
    drawPixelText(c, lbl, x + Math.max(3, Math.floor((61 - lw) / 2)), y + 66, 1, [224, 236, 248]);
  }

  drawPixelText(c, "MOD BADGE 32X32", 638, 614, 1, [244, 212, 124]);
  drawBox(c, 636, 630, 214, 66, [18, 24, 36], [232, 194, 102], 232);
  const badge32 = loadPngCanvas("badge.png");
  c.composite(badge32, 654, 647, 1.0);
  c.composite(badge32.scaleTo(52, 52), 708, 637, 1.0);
  drawPixelText(c, "1X / 2X", 782, 658, 1, [182, 198, 224]);

  return c.toPng();
}

function renderBattlefieldHudShowcase() {
  const c = new PainterCanvas(W, H);
  // Dark Spire combat arena atmosphere
  c.fillAtmosphericSky(
    [[12, 14, 26], [24, 28, 48], [38, 42, 64], [18, 16, 28]],
    808,
    [104, 118, 158],
    0.26,
    0.025
  );
  c.drawMountainRange(540, 110, 0.008, 809, [22, 24, 38], [122, 134, 174], 0.4);
  c.drawGroundHorizon(530, [44, 46, 64], [16, 18, 28], [112, 126, 156], 810, 0.68);

  // Top Header
  for (let y = 0; y < 50; y++) {
    for (let x = 0; x < W; x++) c.blendPixel(x, y, 8, 10, 18, 215);
  }
  drawPixelText(c, "5-ZONE LIVE TERRAIN BATTLEFIELD HUD & REACTION PREVIEW ENGINE", 24, 14, 2, [252, 234, 166]);

  // Main 5-Zone HUD Strip Panel
  const panelX = 80;
  const panelY = 74;
  const panelW = 1120;
  const panelH = 216;
  drawBox(c, panelX, panelY, panelW, panelH, [16, 20, 32], [224, 186, 102], 235);
  drawPixelText(c, "SHATTERED REALMS 5-ZONE BATTLEFIELD  |  HIGH GROUND (+25% DMG)  |  CHASM (-12 CLIFF DROP)", panelX + 20, panelY + 12, 1, [238, 214, 146]);

  const zones = [
    { idx: 0, name: "Z0 FAR LEFT", elev: "LOW (0)", elevCol: [148, 162, 188], terrain: "VINE", icon: "vine", bg: [26, 62, 36], border: [108, 224, 118], turns: "2T", steam: false, enemy: "BRIAR SLIME 16/18", preview: "-16 LETHAL!" },
    { idx: 1, name: "Z1 LEFT FLANK", elev: "HIGH (+1)", elevCol: [252, 214, 102], terrain: "FROST", icon: "frost", bg: [24, 58, 96], border: [96, 214, 255], turns: "2T", steam: false, enemy: "FROST GOLEM 18/27", preview: "SHATTER -14" },
    { idx: 2, name: "Z2 CENTER", elev: "HIGH (+1)", elevCol: [252, 214, 102], terrain: "STEAM VEIL", icon: "steam", bg: [46, 64, 92], border: [212, 232, 252], turns: "2T", steam: true, enemy: "STORM WARDEN 24/25", preview: "ARC -15" },
    { idx: 3, name: "Z3 RIGHT FLANK", elev: "CHASM (-1)", elevCol: [204, 128, 255], terrain: "STORM", icon: "storm", bg: [34, 38, 76], border: [132, 224, 255], turns: "2T", steam: false, enemy: "RIFT STALKER 19/30", preview: "ARC -9 + DROP" },
    { idx: 4, name: "Z4 FAR RIGHT", elev: "LOW (0)", elevCol: [148, 162, 188], terrain: "WALL", icon: "wall", bg: [54, 58, 72], border: [198, 206, 224], turns: "3T", steam: false, enemy: "[BARRIER]", preview: "WALL SLAM!" },
  ];

  const slotW = 206;
  const slotGap = 14;
  const slotStartX = panelX + 18;
  const slotY = panelY + 38;
  const slotH = 160;

  for (let i = 0; i < zones.length; i++) {
    const z = zones[i];
    const sx = slotStartX + i * (slotW + slotGap);
    const elevOffset = z.elev.includes("+1") ? -6 : z.elev.includes("-1") ? 6 : 0;
    drawBox(c, sx, slotY + elevOffset, slotW, slotH, z.bg, z.border, 235);

    drawPixelText(c, z.name, sx + 10, slotY + elevOffset + 8, 1, [246, 242, 232]);
    drawPixelText(c, z.elev, sx + 10, slotY + elevOffset + 22, 1, z.elevCol);

    const icon = loadPngCanvas(`terrain/${z.icon}.png`);
    c.composite(icon, sx + 12, slotY + elevOffset + 42, 1.0);
    if (z.elev.includes("+1")) {
      c.composite(loadPngCanvas("terrain/high_ground.png").scaleTo(26, 26), sx + slotW - 34, slotY + elevOffset + 8, 1.0);
    } else if (z.elev.includes("-1")) {
      c.composite(loadPngCanvas("terrain/chasm.png").scaleTo(26, 26), sx + slotW - 34, slotY + elevOffset + 8, 1.0);
    }
    drawPixelText(c, z.terrain, sx + 68, slotY + elevOffset + 52, 1, z.border);
    drawPixelText(c, `DUR ${z.turns}`, sx + 68, slotY + elevOffset + 66, 1, [212, 224, 240]);

    drawBox(c, sx + 8, slotY + elevOffset + 98, slotW - 16, 24, [14, 16, 26], [134, 146, 174], 235);
    drawPixelText(c, z.enemy, sx + 14, slotY + elevOffset + 106, 1, [244, 238, 224]);

    drawBox(c, sx + 8, slotY + elevOffset + 128, slotW - 16, 22, [34, 18, 28], [255, 206, 98], 240);
    drawPixelText(c, z.preview, sx + 14, slotY + elevOffset + 136, 1, [255, 228, 128]);
  }

  // Clean glowing chain-reaction preview arcs curving across the upper border channel between Z1 <-> Z2 <-> Z3!
  const z1Cx = slotStartX + 1 * (slotW + slotGap) + slotW * 0.5;
  const z2Cx = slotStartX + 2 * (slotW + slotGap) + slotW * 0.5;
  const z3Cx = slotStartX + 3 * (slotW + slotGap) + slotW * 0.5;
  c.drawWispRibbon([z2Cx, slotY - 4], [(z1Cx + z2Cx) * 0.5, slotY - 30], [z1Cx, slotY - 4], 3, 5, 3, [120, 232, 255], [255, 255, 255], 0.72);
  c.drawWispRibbon([z2Cx, slotY - 4], [(z2Cx + z3Cx) * 0.5, slotY - 26], [z3Cx, slotY + 6], 3, 5, 3, [120, 232, 255], [255, 255, 255], 0.72);
  c.drawLightning(z2Cx, slotY - 6, z1Cx, slotY - 4, 6, 881, [96, 222, 255], [255, 255, 255], 0);
  c.drawLightning(z2Cx, slotY - 6, z3Cx, slotY + 6, 6, 882, [96, 222, 255], [255, 255, 255], 0);
  c.drawRadialGlow(z2Cx, slotY - 6, 30, [120, 232, 255], 0.72, 1.8);

  // Live Preview Summary Ribbon
  drawBox(c, 80, 300, 1120, 44, [20, 26, 44], [122, 226, 255], 238);
  drawPixelText(
    c,
    "LIVE PREVIEW: HOVERING [STORM CONDUIT] @ Z2 -> ELECTRIFIED MIST CHAIN (Z1 <-> Z2 <-> Z3)  |  PROJECTED DMG: 33  |  HIGH GROUND +25%",
    102,
    318,
    1,
    [226, 246, 255]
  );

  // Bottom Combat Hand & Relic/Potion Tray Mockup
  const handKeys = [
    { key: "spark_strike", label: "SPARK STRIKE", cost: "1" },
    { key: "storm_conduit", label: "STORM CONDUIT [HOVER]", cost: "1", hovered: true },
    { key: "shatter_spike", label: "SHATTER SPIKE", cost: "1" },
    { key: "abyssal_snipe", label: "ABYSSAL SNIPE", cost: "1" },
    { key: "world_tree_sanctuary", label: "SHATTERED TREE SANCTUARY", cost: "2" },
  ];

  for (let i = 0; i < handKeys.length; i++) {
    const h = handKeys[i];
    const cx = 104 + i * 218;
    const cy = h.hovered ? 386 : 446;
    const border = h.hovered ? [116, 234, 255] : [214, 178, 96];
    if (h.hovered) {
      c.drawRadialGlow(cx + 100, cy + 95, 132, [96, 218, 255], 0.42, 1.8);
    }
    drawBox(c, cx, cy, 200, 198, [22, 26, 40], border, 242);
    const art = loadPngCanvas(`cards/${h.key}.png`).scaleTo(188, 143);
    c.composite(art, cx + 6, cy + 6, 1.0);
    c.fillShadedOrb(cx + 16, cy + 16, 12, [254, 236, 166], [202, 148, 52], [74, 48, 20], [255, 250, 224]);
    drawPixelText(c, h.cost, cx + 13, cy + 11, 1, [16, 12, 18], null);
    const tw = measurePixelText(h.label, 1);
    drawPixelText(c, h.label, cx + Math.max(6, Math.floor((200 - tw) / 2)), cy + 162, 1, h.hovered ? [154, 242, 255] : [248, 242, 224]);
  }

  // Bottom-left active relics & potions tray
  drawBox(c, 80, 654, 1120, 52, [14, 18, 30], [184, 152, 86], 236);
  drawPixelText(c, "ACTIVE RELICS:", 96, 676, 1, [242, 212, 124]);
  const trayRelics = ["astrolabe_shard", "cinder_lens", "glacial_core", "storm_compass", "shattered_realms_crown"];
  for (let i = 0; i < trayRelics.length; i++) {
    c.composite(loadPngCanvas(`relics/${trayRelics[i]}.png`).scaleTo(40, 40), 214 + i * 48, 660, 1.0);
  }
  drawPixelText(c, "POTIONS:", 500, 676, 1, [148, 226, 255]);
  for (let i = 0; i < POTION_SPECS.length; i++) {
    c.composite(loadPngCanvas(`potions/${POTION_SPECS[i].key}.png`).scaleTo(40, 40), 576 + i * 48, 660, 1.0);
  }
  drawPixelText(c, "TRIALS SANDBOX: 8/8 STAGES VERIFIED (24/24*)", 794, 676, 1, [156, 248, 168]);

  return c.toPng();
}

function main() {
  const outDir = parseOutDir();
  fs.mkdirSync(outDir, { recursive: true });

  const files = [
    ["01-cards-gallery-1.png", renderCardGallery(
      CARD_PAINTERS.slice(0, 18),
      "SHATTERED REALMS: TERRAIN WEAVER V1.0.0 - CARDS GALLERY I (1-18)",
      "HAKUTO (7 FROST) | SEKIEN (7 WILDFIRE & PHOENIX) | DARK SHADOW (1-4 RIFT & HIGH GROUND)",
      101
    )],
    ["02-cards-gallery-2.png", renderCardGallery(
      CARD_PAINTERS.slice(18, 36),
      "SHATTERED REALMS: TERRAIN WEAVER V1.0.0 - CARDS GALLERY II (19-36)",
      "DARK SHADOW (5-7) | AOIRO (7 BRIAR & BULWARK) | ASHEN ALCHEMY & SHATTERED REALMS TREE (8)",
      202
    )],
    ["03-relics-potions-powers.png", renderRelicsPotionsPowers()],
    ["04-battlefield-5zone-hud.png", renderBattlefieldHudShowcase()],
  ];

  for (const [name, png] of files) {
    fs.writeFileSync(path.join(outDir, name), png);
  }
  console.log(`Rendered ${files.length} preview showcases to ${outDir}`);
}

main();
