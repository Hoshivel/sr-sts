import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";
import { PainterCanvas, encodePng, lerpColor, clamp } from "./art-engine.mjs";
import { CARD_PAINTERS, renderCardPng } from "./card-painters.mjs";

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const ROOT = path.resolve(__dirname, "..");
const IMG_ROOT = path.join(ROOT, "mod/src/main/resources/srsts/images");

// Helper: shaded metallic ring band (never flat color; directional top-left specular + bottom-right shadow).
function drawMetallicRing(c, cx, cy, outerR, innerR, hiCol, midCol, darkCol, rimCol = [255, 250, 224]) {
  const minX = Math.max(0, Math.floor(cx - outerR - 1));
  const maxX = Math.min(c.width - 1, Math.ceil(cx + outerR + 1));
  const minY = Math.max(0, Math.floor(cy - outerR - 1));
  const maxY = Math.min(c.height - 1, Math.ceil(cy + outerR + 1));
  const midR = (outerR + innerR) * 0.5;
  const halfT = Math.max(1, (outerR - innerR) * 0.5);
  for (let y = minY; y <= maxY; y++) {
    for (let x = minX; x <= maxX; x++) {
      const dx = x - cx;
      const dy = y - cy;
      const d = Math.hypot(dx, dy);
      if (d > outerR || d < innerR) continue;
      const tube = clamp(1 - Math.abs(d - midR) / halfT, 0, 1);
      const angLit = clamp(0.5 + ((-dx * 0.65 - dy * 0.75) / Math.max(1, d)) * 0.55, 0, 1);
      const lit = clamp(angLit * 0.68 + tube * 0.45, 0, 1);
      let col = lit > 0.56
        ? lerpColor(midCol, hiCol, (lit - 0.56) / 0.44)
        : lerpColor(darkCol, midCol, lit / 0.56);
      if (lit > 0.88) {
        col = lerpColor(col, rimCol, (lit - 0.88) / 0.12);
      }
      c.blendPixel(x, y, col[0], col[1], col[2], 255);
    }
  }
}

// =============================================================================
// 1. MOD BADGE (32x32) — Luminous Shattered Realms Tree Compass Emblem
// =============================================================================
function generateBadge() {
  const hi = new PainterCanvas(96, 96);
  hi.fillShadedOrb(48, 48, 45, [48, 56, 86], [22, 26, 44], [10, 12, 22], [238, 198, 108]);
  drawMetallicRing(hi, 48, 48, 44, 37, [252, 226, 134], [202, 152, 58], [86, 56, 22]);
  // Miniature radiant Shattered Realms Tree silhouette in center
  hi.drawTaperedBezier([48, 76], [46, 54], [48, 36], 7, 5, 3, [202, 162, 74], [254, 240, 178]);
  hi.drawTaperedBezier([48, 48], [32, 38], [22, 34], 4, 3, 1.5, [226, 194, 104], [136, 238, 174]);
  hi.drawTaperedBezier([48, 48], [64, 38], [74, 34], 4, 3, 1.5, [226, 194, 104], [136, 238, 174]);
  hi.drawTreeCanopy(48, 30, 26, 15, 777, [255, 252, 218], [138, 236, 166], [34, 108, 78], [255, 248, 176]);
  // Four elemental star gems at cardinal compass points
  hi.fillShadedOrb(48, 10, 5, [255, 255, 255], [112, 226, 255], [32, 92, 156]);
  hi.fillShadedOrb(86, 48, 5, [255, 252, 222], [255, 134, 38], [156, 36, 16]);
  hi.fillShadedOrb(48, 86, 5, [244, 255, 206], [108, 234, 112], [28, 104, 44]);
  hi.fillShadedOrb(10, 48, 5, [248, 232, 255], [186, 112, 252], [74, 28, 134]);
  hi.drawRadialGlow(48, 48, 28, [255, 236, 156], 0.36, 1.8);
  return hi.scaleTo(32, 32).toPng();
}

// =============================================================================
// 2. TEN RELICS (128x128 sprite + pure-white alpha-matched 128x128 outline)
// =============================================================================
export const RELIC_SPECS = [
  { key: "astrolabe_shard", id: "sr_sts:AstrolabeShard", tier: "STARTER", name: "ASTROLABE SHARD" },
  { key: "frostplum_hairpin", id: "sr_sts:FrostplumHairpin", tier: "COMMON", name: "FROSTPLUM HAIRPIN" },
  { key: "ember_flint", id: "sr_sts:EmberFlint", tier: "COMMON", name: "EMBER FLINT" },
  { key: "bramble_signet", id: "sr_sts:BrambleSignet", tier: "COMMON", name: "BRAMBLE SIGNET" },
  { key: "cinder_lens", id: "sr_sts:CinderLens", tier: "UNCOMMON", name: "CINDER LENS" },
  { key: "glacial_core", id: "sr_sts:GlacialCore", tier: "UNCOMMON", name: "GLACIAL CORE" },
  { key: "shattered_seed", id: "sr_sts:ShatteredSeed", tier: "RARE", name: "SHATTERED SEED" },
  { key: "storm_compass", id: "sr_sts:StormCompass", tier: "RARE", name: "STORM COMPASS" },
  { key: "shattered_realms_crown", id: "sr_sts:ShatteredRealmsCrown", tier: "BOSS", name: "SHATTERED REALMS CROWN" },
  { key: "astral_crucible", id: "sr_sts:AstralCrucible", tier: "SHOP", name: "ASTRAL CRUCIBLE" },
];

function paintRelic(key) {
  const c = new PainterCanvas(128, 128);
  const goldHi = [254, 232, 148];
  const goldMid = [206, 152, 56];
  const goldDark = [88, 56, 20];

  if (key === "astrolabe_shard") {
    // Centered vertically (cy = 68) so top finial ring and lower brass meridian sit balanced inside 128x128.
    drawMetallicRing(c, 64, 68, 46, 36, goldHi, goldMid, goldDark);
    drawMetallicRing(c, 64, 68, 30, 23, [238, 198, 108], [164, 114, 44], [64, 38, 16]);
    // Meridian crossbars & finial loop at top
    c.fillPolyShaded([[24, 65], [104, 65], [104, 71], [24, 71]], goldHi, goldMid, goldDark);
    c.fillPolyShaded([[61, 24], [67, 24], [67, 112], [61, 112]], goldHi, goldMid, goldDark);
    drawMetallicRing(c, 64, 19, 9, 5, goldHi, goldMid, goldDark);
    // Radiant faceted cyan prism shard suspended at center
    c.drawCrystalShard(64, 96, 64, 40, 16, [244, 254, 255], [76, 198, 252], [22, 74, 142], [255, 255, 255]);
    c.drawRadialGlow(64, 68, 28, [120, 228, 255], 0.45, 1.8);
  } else if (key === "frostplum_hairpin") {
    // Diagonal slender silver-jade hairpin shaft
    c.drawTaperedBezier([22, 106], [64, 64], [102, 26], 4, 5, 2.5, [124, 156, 186], [242, 252, 255]);
    // Blooming 5-petal crystalline frost-plum flower near top-right head
    const cx = 82, cy = 46;
    for (let i = 0; i < 5; i++) {
      const a = (i * Math.PI * 2) / 5 - Math.PI / 2;
      c.drawCrystalShard(cx, cy, cx + Math.cos(a) * 28, cy + Math.sin(a) * 28, 10,
        [252, 254, 255], [134, 218, 252], [44, 108, 168], [255, 255, 255]);
    }
    c.fillShadedOrb(cx, cy, 8, [255, 252, 220], [238, 206, 112], [116, 86, 36], [255, 255, 255]);
    // Hanging crystalline tassel chains
    c.drawTaperedBezier([74, 58], [68, 82], [66, 104], 2, 1.5, 1, [198, 232, 252], [112, 192, 242]);
    c.drawCrystalShard(66, 118, 66, 98, 6, [242, 254, 255], [96, 208, 252], [28, 84, 148], [255, 255, 255]);
    c.drawTaperedBezier([90, 60], [94, 82], [96, 98], 2, 1.5, 1, [198, 232, 252], [112, 192, 242]);
    c.drawCrystalShard(96, 112, 96, 94, 5, [242, 254, 255], [96, 208, 252], [28, 84, 148], [255, 255, 255]);
  } else if (key === "ember_flint") {
    // Jagged volcanic obsidian flint shard fissured with molten lava veins
    c.fillPolyShaded([
      [34, 96], [24, 58], [52, 22], [94, 30], [104, 68], [86, 104], [52, 108],
    ], [122, 106, 114], [52, 42, 48], [20, 14, 18], { seed: 601, noiseAmt: 0.2 });
    // Beveled inner chipped face
    c.fillPolyShaded([
      [44, 86], [38, 56], [58, 34], [84, 42], [88, 72], [66, 92],
    ], [148, 128, 134], [68, 54, 60], [26, 18, 22], { seed: 602 });
    // Glowing molten magma veins cracking across the flint
    c.drawLightning(48, 28, 80, 96, 8, 603, [255, 112, 24], [255, 248, 192], 2);
    c.drawLightning(32, 66, 96, 54, 7, 604, [255, 138, 34], [255, 248, 202], 1);
    c.drawRadialGlow(64, 64, 34, [255, 126, 32], 0.45, 1.8);
  } else if (key === "bramble_signet") {
    // Heavy antique bronze ring band
    drawMetallicRing(c, 64, 70, 38, 27, [234, 194, 112], [156, 108, 48], [58, 36, 18]);
    // Coiled emerald thorns gripping the crown bezel
    c.drawBriarVine([26, 66], [42, 30], [92, 38], 5, 3, [14, 42, 20], [46, 162, 72], [156, 244, 124], [234, 255, 152], 611);
    c.drawBriarVine([102, 74], [86, 106], [34, 96], 5, 3, [14, 42, 20], [46, 162, 72], [156, 244, 124], [234, 255, 152], 612);
    // Faceted octagonal emerald signet gem at top
    c.fillPolyShaded([
      [48, 24], [80, 24], [92, 38], [80, 56], [48, 56], [36, 38],
    ], [224, 255, 192], [58, 186, 92], [18, 72, 36], { seed: 613 });
    c.fillPolyShaded([
      [54, 30], [74, 30], [82, 40], [74, 50], [54, 50], [46, 40],
    ], [244, 255, 224], [116, 238, 128], [32, 116, 56]);
    c.drawRadialGlow(64, 40, 26, [126, 248, 134], 0.42, 1.8);
  } else if (key === "cinder_lens") {
    // Ornate golden sun-filigree lens frame with handle
    c.fillPolyShaded([[84, 88], [94, 78], [116, 106], [104, 116]], goldHi, goldMid, goldDark);
    drawMetallicRing(c, 58, 58, 42, 32, goldHi, goldMid, goldDark);
    // Fiery swirling glass prism inside
    c.fillShadedOrb(58, 58, 32, [255, 226, 124], [236, 78, 24], [86, 18, 14], [255, 178, 56]);
    c.drawFlamePlume(58, 78, 34, 44, 621);
    // Curved glass crescent specular reflection
    c.drawTaperedBezier([36, 48], [44, 32], [62, 32], 2, 4.5, 1.5, [255, 252, 238], [255, 236, 188], { alpha: 210 });
    c.drawRadialGlow(58, 58, 32, [255, 152, 42], 0.46, 1.9);
  } else if (key === "glacial_core") {
    // Intricate silver filigree collar framing suspended sapphire icicle octahedron
    drawMetallicRing(c, 64, 64, 44, 39, [238, 248, 255], [142, 174, 206], [44, 62, 92]);
    c.drawCrystalShard(64, 112, 64, 16, 30, [246, 254, 255], [82, 198, 252], [22, 74, 144], [255, 255, 255]);
    c.drawCrystalShard(26, 64, 102, 64, 14, [238, 252, 255], [96, 212, 255], [26, 86, 152], [255, 255, 255]);
    c.fillShadedOrb(64, 64, 13, [255, 255, 255], [168, 242, 255], [46, 136, 208], [255, 255, 255]);
    c.drawRadialGlow(64, 64, 34, [132, 232, 255], 0.52, 1.8);
  } else if (key === "shattered_seed") {
    // Cracked obsidian-amethyst outer husk leaking golden-emerald Shattered Realms Tree light
    c.fillShadedOrb(64, 70, 36, [142, 108, 186], [56, 36, 88], [20, 12, 34], [198, 148, 255]);
    // Radiant emerald-gold inner Shattered Realms Tree sprout bursting through cracks
    c.drawCrystalShard(64, 100, 64, 22, 22, [252, 255, 212], [116, 232, 126], [28, 102, 54], [255, 255, 232]);
    c.drawLightning(64, 64, 36, 52, 5, 631, [248, 224, 118], [255, 255, 242], 0);
    c.drawLightning(64, 64, 92, 54, 5, 632, [248, 224, 118], [255, 255, 242], 0);
    drawMetallicRing(c, 64, 64, 46, 42, [218, 174, 255], [142, 88, 218], [52, 26, 98]);
    c.drawRadialGlow(64, 62, 36, [186, 252, 152], 0.5, 1.8);
  } else if (key === "storm_compass") {
    // Weathered bronze astral storm compass with turquoise lightning needle
    drawMetallicRing(c, 64, 64, 45, 34, goldHi, goldMid, goldDark);
    c.fillShadedOrb(64, 64, 34, [66, 94, 134], [28, 42, 68], [12, 18, 32], [124, 222, 255]);
    // Compass cardinal rose ticks
    for (let i = 0; i < 4; i++) {
      const a = (i * Math.PI) / 2;
      c.drawCrystalShard(64, 64, 64 + Math.cos(a) * 32, 64 + Math.sin(a) * 32, 6,
        goldHi, goldMid, goldDark, [255, 252, 224]);
    }
    // Glowing diagonal turquoise storm needle
    c.drawCrystalShard(40, 88, 92, 36, 8, [246, 255, 255], [92, 226, 255], [24, 102, 162], [255, 255, 255]);
    c.fillShadedOrb(64, 64, 7, [255, 255, 246], goldHi, goldDark);
    c.drawLightning(24, 44, 52, 24, 6, 641, [96, 218, 255], [255, 255, 255], 0);
    c.drawLightning(104, 84, 76, 104, 6, 642, [96, 218, 255], [255, 255, 255], 0);
  } else if (key === "shattered_realms_crown") {
    // Regal Boss Relic: obsidian & burnished gold 5-spire crown set with all 5 elemental gems!
    c.fillPolyShaded([
      [20, 96], [16, 46], [36, 68], [46, 32], [64, 56], [82, 32], [92, 68], [112, 46], [108, 96],
    ], goldHi, goldMid, goldDark, { seed: 651 });
    // Center sovereign spire
    c.fillPolyShaded([
      [52, 64], [64, 18], [76, 64],
    ], [255, 242, 174], goldMid, goldDark);
    // Dark obsidian lower circlet band with gold trim
    c.fillPolyShaded([[20, 84], [108, 84], [108, 98], [20, 98]], [92, 86, 114], [38, 34, 52], [16, 14, 24]);
    c.fillPolyShaded([[18, 80], [110, 80], [110, 85], [18, 85]], goldHi, goldMid, goldDark);
    c.fillPolyShaded([[18, 97], [110, 97], [110, 102], [18, 102]], goldHi, goldMid, goldDark);
    // 5 Elemental Gems across the crown (Frost, Vine, Flame-Center, Rift, Storm)
    const gems = [
      [28, 91, [238, 252, 255], [76, 198, 252], [22, 74, 142]],
      [46, 91, [232, 255, 198], [86, 224, 108], [24, 96, 42]],
      [64, 91, [255, 250, 212], [255, 128, 36], [156, 34, 16]],
      [82, 91, [248, 230, 255], [182, 102, 252], [68, 24, 134]],
      [100, 91, [242, 254, 255], [116, 224, 255], [32, 88, 152]],
    ];
    for (const [gx, gy, hi, mid, dk] of gems) {
      c.fillShadedOrb(gx, gy, 6.2, hi, mid, dk, [255, 255, 255]);
    }
    // Sovereign crown jewel in center spire
    c.drawCrystalShard(64, 62, 64, 26, 9, [255, 254, 234], [255, 206, 92], [164, 86, 24], [255, 255, 255]);
    c.drawRadialGlow(64, 44, 30, [255, 226, 126], 0.48, 1.8);
  } else if (key === "astral_crucible") {
    // Ornate footed bronze & obsidian alchemical cauldron brimming with starlit astral liquid
    // Cauldron legs
    c.fillPolyShaded([[34, 92], [44, 92], [38, 114], [26, 114]], goldHi, goldMid, goldDark);
    c.fillPolyShaded([[84, 92], [94, 92], [102, 114], [90, 114]], goldHi, goldMid, goldDark);
    // Round heavy obsidian-bronze cauldron bowl
    c.fillShadedOrb(64, 78, 36, [126, 114, 132], [52, 46, 62], [18, 16, 26], goldHi);
    // Ornamental gold belly ring & handles
    c.fillPolyShaded([[26, 66], [102, 66], [100, 74], [28, 74]], goldHi, goldMid, goldDark);
    drawMetallicRing(c, 26, 68, 10, 6, goldHi, goldMid, goldDark);
    drawMetallicRing(c, 102, 68, 10, 6, goldHi, goldMid, goldDark);
    // Rim ellipse & glowing turquoise-gold swirling astral liquid
    c.fillPolyShaded([[26, 52], [102, 52], [96, 62], [32, 62]], goldHi, goldMid, goldDark);
    c.fillPolyShaded([[32, 50], [96, 50], [88, 58], [40, 58]], [244, 255, 255], [96, 238, 226], [34, 116, 146]);
    // Rising luminous astral wisps & stars
    c.drawTaperedBezier([52, 52], [44, 34], [58, 18], 4, 3, 1, [118, 242, 236], [255, 246, 198]);
    c.drawTaperedBezier([74, 52], [84, 32], [70, 16], 4, 3, 1, [174, 134, 255], [255, 252, 224]);
    c.drawRadialGlow(64, 44, 34, [126, 246, 236], 0.54, 1.8);
    c.drawParticles(16, 36, 92, 16, 54, 661, [246, 238, 148], [255, 255, 255], 2.4);
  }

  c.applySilhouetteOutlineAndRim([14, 12, 20], [255, 252, 238], 2);
  return {
    sprite: c.toPng(),
    outline: encodePng(128, 128, c.makeRelicOutline(3)),
  };
}

// =============================================================================
// 3. THREE ELEMENTAL POTIONS (64x64)
// =============================================================================
export const POTION_SPECS = [
  { key: "frostbite_draught", id: "sr_sts:FrostbiteDraught", name: "FROSTBITE DRAUGHT" },
  { key: "wildfire_flask", id: "sr_sts:WildfireFlask", name: "WILDFIRE FLASK" },
  { key: "rift_shift_tonic", id: "sr_sts:RiftShiftTonic", name: "RIFT SHIFT TONIC" },
];

function paintPotion(key) {
  const hi = new PainterCanvas(128, 128);
  const corkHi = [232, 186, 122];
  const corkMid = [158, 108, 56];
  const corkDark = [68, 42, 22];

  if (key === "frostbite_draught") {
    // Cork & silver bottle neck
    hi.fillPolyShaded([[54, 14], [74, 14], [72, 28], [56, 28]], corkHi, corkMid, corkDark);
    hi.fillPolyShaded([[48, 26], [80, 26], [76, 42], [52, 42]], [236, 248, 255], [142, 184, 214], [48, 72, 102]);
    // Faceted tear-drop crystal flask body
    hi.fillPolyShaded([
      [52, 40], [76, 40], [100, 76], [90, 108], [64, 116], [38, 108], [28, 76],
    ], [224, 248, 255], [96, 174, 218], [28, 62, 106], { alpha: 225 });
    // Shimmering permafrost liquid inside
    hi.fillPolyShaded([
      [34, 76], [94, 76], [86, 104], [64, 111], [42, 104],
    ], [218, 252, 255], [64, 204, 252], [20, 88, 156]);
    hi.drawCrystalShard(64, 104, 64, 62, 10, [252, 255, 255], [146, 232, 255], [34, 114, 184], [255, 255, 255]);
    hi.drawTaperedBezier([38, 76], [42, 58], [52, 46], 2, 4, 1.5, [255, 255, 255], [220, 248, 255], { alpha: 220 });
    hi.drawRadialGlow(64, 84, 32, [118, 232, 255], 0.45, 1.8);
  } else if (key === "wildfire_flask") {
    hi.fillPolyShaded([[54, 14], [74, 14], [72, 28], [56, 28]], corkHi, corkMid, corkDark);
    hi.fillPolyShaded([[48, 26], [80, 26], [76, 44], [52, 44]], [244, 206, 128], [168, 116, 48], [62, 38, 18]);
    // Round heavy glass alchemy flask filled with bubbling molten fire
    hi.fillShadedOrb(64, 78, 36, [255, 224, 152], [238, 92, 28], [92, 20, 14], [255, 186, 68]);
    hi.drawFlamePlume(64, 102, 42, 46, 701);
    // Copper harness strap
    hi.fillPolyShaded([[28, 72], [100, 72], [98, 80], [30, 80]], [248, 214, 128], [174, 118, 48], [64, 38, 18]);
    hi.drawTaperedBezier([40, 66], [46, 52], [58, 48], 2, 4.5, 1.5, [255, 252, 238], [255, 236, 188], { alpha: 215 });
    hi.drawRadialGlow(64, 78, 32, [255, 148, 36], 0.48, 1.8);
  } else {
    // rift_shift_tonic: angular hourglass void phial
    hi.fillPolyShaded([[54, 14], [74, 14], [72, 28], [56, 28]], [226, 214, 246], [122, 98, 156], [42, 28, 66]);
    hi.fillPolyShaded([
      [48, 28], [80, 28], [96, 52], [78, 74], [98, 104], [64, 116], [30, 104], [50, 74], [32, 52],
    ], [222, 186, 255], [108, 52, 186], [28, 12, 56], { alpha: 238 });
    hi.fillPolyShaded([
      [42, 62], [86, 62], [74, 76], [92, 102], [64, 111], [36, 102], [54, 76],
    ], [248, 206, 255], [176, 86, 252], [64, 20, 128]);
    hi.drawTaperedBezier([40, 52], [52, 68], [40, 96], 2, 3.5, 1.5, [255, 244, 255], [222, 178, 255], { alpha: 210 });
    hi.drawRadialGlow(64, 86, 30, [196, 112, 255], 0.52, 1.8);
    hi.drawParticles(12, 42, 86, 54, 106, 702, [242, 212, 255], [255, 255, 255], 2.2);
  }

  hi.applySilhouetteOutlineAndRim([12, 10, 18], [255, 252, 246], 2);
  return hi.scaleTo(64, 64).toPng();
}

// =============================================================================
// 4. EIGHT POWER ICONS (84x84 & 32x32 -> 16 PNGs, zero orphans)
// =============================================================================
export const POWER_SPECS = [
  { key: "frost_mark", id: "sr_sts:FrostMark", name: "FROST MARK" },
  { key: "wildfire", id: "sr_sts:Wildfire", name: "WILDFIRE" },
  { key: "briar_root", id: "sr_sts:BriarRoot", name: "BRIAR ROOT" },
  { key: "high_ground", id: "sr_sts:HighGround", name: "HIGH GROUND" },
  { key: "phoenix_ember", id: "sr_sts:PhoenixEmber", name: "PHOENIX EMBER" },
  { key: "eternal_frost", id: "sr_sts:EternalFrost", name: "ETERNAL FROST" },
  { key: "thorn_bulwark", id: "sr_sts:ThornBulwark", name: "THORN BULWARK" },
  { key: "shattered_tree", id: "sr_sts:ShatteredTree", name: "SHATTERED TREE" },
];

function paintPower(key) {
  const c = new PainterCanvas(84, 84);
  if (key === "frost_mark") {
    c.fillShadedOrb(42, 42, 38, [54, 112, 168], [22, 46, 86], [10, 18, 36], [156, 232, 255]);
    drawMetallicRing(c, 42, 42, 39, 34, [218, 246, 255], [96, 174, 224], [28, 62, 108]);
    for (let i = 0; i < 6; i++) {
      const a = (i * Math.PI) / 3 - Math.PI / 2;
      c.drawCrystalShard(42, 42, 42 + Math.cos(a) * 30, 42 + Math.sin(a) * 30, 6.5,
        [248, 254, 255], [108, 218, 255], [26, 88, 152], [255, 255, 255]);
    }
    c.fillShadedOrb(42, 42, 7, [255, 255, 255], [174, 242, 255], [42, 134, 206]);
  } else if (key === "wildfire") {
    c.fillShadedOrb(42, 42, 38, [134, 42, 26], [62, 18, 16], [24, 8, 10], [255, 168, 54]);
    drawMetallicRing(c, 42, 42, 39, 34, [255, 218, 116], [202, 114, 38], [86, 30, 14]);
    c.drawFlamePlume(42, 68, 42, 54, 801);
  } else if (key === "briar_root") {
    c.fillShadedOrb(42, 42, 38, [44, 108, 56], [18, 52, 28], [8, 24, 14], [156, 246, 126]);
    drawMetallicRing(c, 42, 42, 39, 34, [196, 244, 154], [76, 168, 84], [24, 64, 32]);
    c.drawBriarVine([18, 62], [42, 26], [66, 60], 6, 3.5, [10, 32, 16], [46, 174, 76], [164, 248, 128], [238, 255, 162], 802);
    c.drawBriarVine([20, 28], [42, 64], [64, 28], 5, 3, [10, 32, 16], [42, 156, 68], [152, 242, 122], [232, 255, 154], 803);
    c.fillShadedOrb(42, 44, 7, [246, 255, 202], [134, 244, 108], [32, 112, 46]);
  } else if (key === "high_ground") {
    c.fillShadedOrb(42, 42, 38, [96, 84, 134], [42, 36, 72], [16, 14, 32], [252, 224, 118]);
    drawMetallicRing(c, 42, 42, 39, 34, [254, 232, 146], [202, 152, 58], [84, 54, 20]);
    c.fillPolyShaded([[16, 64], [42, 22], [68, 64]], [254, 236, 152], [208, 156, 62], [86, 56, 24]);
    c.drawTaperedBezier([22, 42], [42, 16], [62, 42], 3, 5, 3, [255, 248, 198], [255, 212, 92]);
    c.drawRadialGlow(42, 26, 22, [255, 234, 138], 0.5, 1.8);
  } else if (key === "phoenix_ember") {
    c.fillShadedOrb(42, 42, 38, [148, 52, 24], [74, 22, 18], [26, 10, 12], [255, 212, 92]);
    drawMetallicRing(c, 42, 42, 39, 34, [255, 232, 134], [222, 122, 38], [94, 32, 16]);
    c.drawTaperedBezier([42, 56], [22, 38], [14, 24], 7, 6, 2, [242, 92, 24], [255, 238, 124]);
    c.drawTaperedBezier([42, 56], [62, 38], [70, 24], 7, 6, 2, [242, 92, 24], [255, 238, 124]);
    c.drawFlamePlume(42, 66, 26, 46, 804);
  } else if (key === "eternal_frost") {
    // Sovereign permafrost aurora crown & glacial spire emblem
    c.fillShadedOrb(42, 42, 38, [34, 88, 154], [14, 36, 78], [8, 16, 36], [186, 244, 255]);
    drawMetallicRing(c, 42, 42, 39, 34, [238, 252, 255], [116, 204, 248], [32, 74, 136]);
    c.drawCrystalShard(42, 72, 42, 12, 13, [252, 255, 255], [108, 222, 255], [24, 86, 154], [255, 255, 255]);
    c.drawCrystalShard(26, 66, 18, 28, 7, [246, 254, 255], [92, 206, 252], [22, 76, 142], [255, 255, 255]);
    c.drawCrystalShard(58, 66, 66, 28, 7, [246, 254, 255], [92, 206, 252], [22, 76, 142], [255, 255, 255]);
    c.drawRadialGlow(42, 36, 26, [156, 238, 255], 0.55, 1.8);
  } else if (key === "thorn_bulwark") {
    // Emerald-bronze thorny kite shield emblem
    c.fillShadedOrb(42, 42, 38, [32, 84, 52], [14, 42, 28], [6, 18, 12], [164, 248, 138]);
    drawMetallicRing(c, 42, 42, 39, 34, [234, 212, 132], [122, 168, 86], [32, 62, 32]);
    c.fillPolyShaded([
      [20, 22], [42, 14], [64, 22], [58, 52], [42, 70], [26, 52],
    ], [214, 248, 166], [62, 158, 82], [18, 58, 30], { seed: 806 });
    c.drawBriarVine([22, 54], [42, 36], [62, 24], 4.5, 2.5, [10, 32, 16], [56, 192, 86], [176, 252, 136], [242, 255, 178], 807);
    c.drawRadialGlow(42, 42, 22, [138, 246, 136], 0.42, 1.8);
  } else {
    // shattered_tree: canonical Shattered Realms Tree crest
    c.fillShadedOrb(42, 42, 38, [44, 96, 98], [20, 48, 62], [10, 20, 32], [246, 226, 134]);
    drawMetallicRing(c, 42, 42, 39, 34, [252, 232, 142], [176, 154, 72], [58, 54, 28]);
    c.drawTaperedBezier([42, 66], [42, 46], [42, 30], 7, 5, 3, [218, 186, 96], [255, 244, 188]);
    c.drawTreeCanopy(42, 27, 23, 14, 809, [255, 254, 218], [136, 236, 162], [32, 108, 76], [255, 248, 178]);
  }
  c.applySilhouetteOutlineAndRim([10, 10, 16], null, 1);
  return {
    large: c.toPng(),
    small: c.scaleTo(32, 32).toPng(),
  };
}

// =============================================================================
// 5. NINE TERRAIN & ELEVATION HUD ICONS (48x48)
// =============================================================================
export const TERRAIN_ICON_KEYS = [
  "flame", "frost", "vine", "wall", "ash", "storm", "steam", "high_ground", "chasm",
];

function paintTerrainIcon(key) {
  const hi = new PainterCanvas(96, 96);
  if (key === "flame") {
    hi.drawFlamePlume(48, 84, 58, 74, 901);
  } else if (key === "frost") {
    for (let i = 0; i < 6; i++) {
      const a = (i * Math.PI) / 3 - Math.PI / 2;
      hi.drawCrystalShard(48, 48, 48 + Math.cos(a) * 38, 48 + Math.sin(a) * 38, 9,
        [248, 254, 255], [92, 206, 252], [24, 82, 148], [255, 255, 255]);
    }
    hi.fillShadedOrb(48, 48, 10, [255, 255, 255], [164, 238, 255], [38, 126, 198]);
  } else if (key === "vine") {
    hi.drawBriarVine([18, 82], [44, 38], [76, 18], 10, 4, [12, 38, 18], [46, 174, 74], [156, 246, 124], [234, 255, 152], 902);
    hi.drawBriarVine([78, 80], [50, 44], [20, 22], 9, 4, [12, 38, 18], [42, 158, 68], [146, 238, 118], [228, 255, 146], 903);
  } else if (key === "wall") {
    hi.drawStoneBlock(16, 22, 64, 62, [214, 220, 234], [116, 124, 140], [38, 44, 56], 904);
    hi.drawStoneBlock(14, 12, 20, 16, [224, 230, 242], [126, 134, 150], [44, 50, 62], 905);
    hi.drawStoneBlock(38, 12, 20, 16, [224, 230, 242], [126, 134, 150], [44, 50, 62], 906);
    hi.drawStoneBlock(62, 12, 20, 16, [224, 230, 242], [126, 134, 150], [44, 50, 62], 907);
  } else if (key === "ash") {
    hi.drawMistCloud(48, 52, 36, 30, 908, [224, 230, 242], [134, 142, 160], [48, 52, 66], 0.94);
    hi.drawParticles(18, 20, 76, 16, 78, 909, [255, 174, 82], [255, 250, 228], 3.0);
  } else if (key === "storm") {
    hi.drawMistCloud(48, 28, 36, 18, 910, [162, 184, 218], [68, 82, 112], [26, 34, 56], 0.92);
    hi.drawLightning(52, 22, 38, 84, 12, 911, [96, 218, 255], [255, 255, 255], 1);
    hi.drawRadialGlow(46, 52, 28, [120, 226, 255], 0.45, 1.8);
  } else if (key === "steam") {
    hi.drawMistCloud(36, 56, 28, 24, 912, [252, 254, 255], [194, 214, 236], [92, 114, 142], 0.92);
    hi.drawMistCloud(60, 44, 28, 26, 913, [254, 254, 255], [206, 222, 240], [102, 122, 148], 0.94);
  } else if (key === "high_ground") {
    hi.fillPolyShaded([[12, 82], [48, 18], [84, 82]], [254, 234, 144], [204, 152, 58], [78, 52, 22]);
    hi.drawTaperedBezier([22, 46], [48, 12], [74, 46], 4, 7, 4, [255, 248, 198], [255, 206, 82]);
  } else if (key === "chasm") {
    // Abyssal fissure plunging downward
    hi.fillPolyShaded([[12, 20], [42, 26], [36, 82], [12, 82]], [136, 128, 166], [56, 50, 78], [18, 16, 30]);
    hi.fillPolyShaded([[84, 20], [54, 26], [60, 82], [84, 82]], [136, 128, 166], [56, 50, 78], [18, 16, 30]);
    hi.drawRadialGlow(48, 66, 28, [174, 76, 252], 0.85, 1.6);
    hi.drawTaperedBezier([32, 34], [48, 72], [64, 34], 3, 6, 3, [212, 126, 255], [255, 236, 255]);
  }
  hi.applySilhouetteOutlineAndRim([12, 10, 18], [255, 252, 244], 2);
  return hi.scaleTo(48, 48).toPng();
}

export function buildAllAssets() {
  const assets = new Map();
  assets.set(path.join(IMG_ROOT, "badge.png"), generateBadge());

  for (const spec of CARD_PAINTERS) {
    assets.set(path.join(IMG_ROOT, "cards", `${spec.key}.png`), renderCardPng(spec));
  }

  for (const spec of RELIC_SPECS) {
    const { sprite, outline } = paintRelic(spec.key);
    assets.set(path.join(IMG_ROOT, "relics", `${spec.key}.png`), sprite);
    assets.set(path.join(IMG_ROOT, "relics/outline", `${spec.key}.png`), outline);
  }

  for (const spec of POTION_SPECS) {
    assets.set(path.join(IMG_ROOT, "potions", `${spec.key}.png`), paintPotion(spec.key));
  }

  for (const spec of POWER_SPECS) {
    const { large, small } = paintPower(spec.key);
    assets.set(path.join(IMG_ROOT, "powers", `${spec.key}_84.png`), large);
    assets.set(path.join(IMG_ROOT, "powers", `${spec.key}_32.png`), small);
  }

  for (const key of TERRAIN_ICON_KEYS) {
    assets.set(path.join(IMG_ROOT, "terrain", `${key}.png`), paintTerrainIcon(key));
  }

  return assets;
}

function main() {
  const checkMode = process.argv.includes("--check");
  const assets = buildAllAssets();
  let mismatches = 0;

  for (const [filePath, content] of assets.entries()) {
    const rel = path.relative(ROOT, filePath);
    if (checkMode) {
      if (!fs.existsSync(filePath)) {
        console.error(`MISSING: ${rel}`);
        mismatches++;
        continue;
      }
      const existing = fs.readFileSync(filePath);
      if (!existing.equals(content)) {
        console.error(`MISMATCH: ${rel}`);
        mismatches++;
      }
    } else {
      fs.mkdirSync(path.dirname(filePath), { recursive: true });
      fs.writeFileSync(filePath, content);
    }
  }

  if (checkMode) {
    if (mismatches > 0) {
      console.error(`Asset check failed with ${mismatches} issue(s).`);
      process.exit(1);
    }
    console.log(`Asset check OK (${assets.size} deterministic PNG files verified).`);
  } else {
    console.log(`Generated ${assets.size} deterministic painterly PNG assets.`);
  }
}

const isEntry = process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url);
if (isEntry) {
  main();
}
