import { PainterCanvas, createRng, lerp, lerpColor, clamp } from "./art-engine.mjs";

const W = 250;
const H = 190;

// Helper to create an offscreen subject layer, draw onto it, apply 1px dark outline + rim highlight, then composite.
function paintFocalLayer(base, drawFn, outlineCol = [12, 10, 18], rimCol = [255, 250, 238], thickness = 1) {
  const layer = new PainterCanvas(W, H);
  drawFn(layer);
  layer.applySilhouetteOutlineAndRim(outlineCol, rimCol, thickness);
  base.composite(layer, 0, 0, 1.0);
}

// Helper: draw distant gothic ruin arch / broken pillars for fantasy depth.
function drawRuinPillars(c, pillars, hiCol, midCol, darkCol, seed = 10, mossCol = null) {
  for (let i = 0; i < pillars.length; i++) {
    const [x, y, pw, ph] = pillars[i];
    c.drawStoneBlock(x, y, pw, ph, hiCol, midCol, darkCol, seed + i * 17, mossCol);
    // Crumbled cap edge
    c.fillPolyShaded(
      [[x - 2, y + 3], [x + pw * 0.3, y - 5], [x + pw * 0.7, y - 2], [x + pw + 2, y + 4]],
      hiCol, midCol, darkCol, { seed: seed + i * 23 }
    );
  }
}

// Helper: draw hooded mage/hero silhouette with flowing cloak & rim light.
function drawHeroSilhouette(l, cx, feetY, scale, cloakHi, cloakMid, cloakDark, scarfCol, pose = "cast") {
  const s = scale;
  // Flowing lower robe
  l.fillPolyShaded([
    [cx - 24 * s, feetY],
    [cx - 12 * s, feetY - 42 * s],
    [cx + 12 * s, feetY - 42 * s],
    [cx + 28 * s, feetY],
    [cx + 6 * s, feetY + 4 * s],
    [cx - 10 * s, feetY + 3 * s],
  ], cloakHi, cloakMid, cloakDark, { seed: 41 });
  // Torso & mantle shoulders
  l.fillPolyShaded([
    [cx - 18 * s, feetY - 40 * s],
    [cx - 22 * s, feetY - 62 * s],
    [cx - 6 * s, feetY - 70 * s],
    [cx + 8 * s, feetY - 70 * s],
    [cx + 22 * s, feetY - 60 * s],
    [cx + 15 * s, feetY - 38 * s],
  ], cloakHi, cloakMid, cloakDark, { seed: 43 });
  // Hood / Head
  l.fillPolyShaded([
    [cx - 10 * s, feetY - 68 * s],
    [cx - 8 * s, feetY - 84 * s],
    [cx + 2 * s, feetY - 90 * s],
    [cx + 12 * s, feetY - 82 * s],
    [cx + 10 * s, feetY - 68 * s],
  ], cloakHi, cloakMid, cloakDark, { seed: 47 });
  // Flowing wind-blown scarf / sash
  l.drawTaperedBezier(
    [cx + 6 * s, feetY - 65 * s],
    [cx + 34 * s, feetY - 74 * s],
    [cx + 58 * s, feetY - 56 * s],
    6 * s, 9 * s, 2 * s, scarfCol, cloakHi
  );
  if (pose === "cast") {
    l.drawTaperedBezier(
      [cx - 14 * s, feetY - 58 * s],
      [cx - 32 * s, feetY - 68 * s],
      [cx - 42 * s, feetY - 78 * s],
      6 * s, 5 * s, 3 * s, cloakMid, scarfCol
    );
  } else if (pose === "slash") {
    l.drawTaperedBezier(
      [cx + 14 * s, feetY - 58 * s],
      [cx + 30 * s, feetY - 74 * s],
      [cx + 42 * s, feetY - 86 * s],
      6 * s, 5 * s, 3 * s, cloakMid, scarfCol
    );
  }
}

// Helper: draw crescent moon or eclipse sun with layered atmospheric halo.
function drawCelestialDisc(c, cx, cy, r, coreCol, rimCol, haloCol, eclipse = false) {
  c.drawRadialGlow(cx, cy, r * 3.8, haloCol, 0.72, 1.8);
  c.fillShadedOrb(cx, cy, r, coreCol, rimCol, haloCol, coreCol, 245);
  if (eclipse) {
    c.fillShadedOrb(cx, cy, r * 0.82, [30, 14, 24], [14, 8, 16], [8, 5, 10], rimCol, 255);
  }
}

// =============================================================================
// ARCHETYPE 1: HAKUTO (Frost Control & 3-Stack Permafrost Shatter) — 7 cards
// =============================================================================

function paintFrostWard(c) {
  c.fillAtmosphericSky([[10, 18, 38], [18, 42, 76], [38, 86, 126], [88, 152, 188]], 101, [160, 224, 252], 0.35);
  drawCelestialDisc(c, 198, 42, 20, [245, 252, 255], [160, 226, 255], [70, 168, 232]);
  c.drawMountainRange(140, 48, 0.018, 102, [22, 42, 68], [140, 218, 252], 0.65);
  c.drawGroundHorizon(144, [66, 128, 168], [20, 46, 76], [190, 240, 255], 103, 0.62);
  paintFocalLayer(c, (l) => {
    // Hexagonal frost-lotus shield barrier floating in center
    const cx = 122, cy = 94;
    const hex = [];
    for (let i = 0; i < 6; i++) {
      const a = (i * Math.PI) / 3 - Math.PI / 6;
      hex.push([cx + Math.cos(a) * 50, cy + Math.sin(a) * 56]);
    }
    l.fillPolyShaded(hex, [192, 244, 255], [64, 174, 234], [22, 66, 118], { alpha: 220, seed: 104 });
    // Layered crystal petals around rim
    for (let i = 0; i < 6; i++) {
      const a = (i * Math.PI) / 3 - Math.PI / 2;
      l.drawCrystalShard(
        cx + Math.cos(a) * 14, cy + Math.sin(a) * 14,
        cx + Math.cos(a) * 58, cy + Math.sin(a) * 60,
        10, [238, 252, 255], [96, 204, 248], [28, 86, 146], [255, 255, 255]
      );
    }
    l.fillShadedOrb(cx, cy, 14, [255, 255, 255], [160, 234, 255], [40, 128, 198], [255, 255, 255]);
  }, [10, 22, 42], [225, 248, 255], 1);
  c.drawRadialGlow(122, 94, 64, [110, 218, 255], 0.45, 2.0);
  c.drawParticles(38, 14, 236, 12, 172, 105, [150, 232, 255], [255, 255, 255], 2.8);
  c.applyPainterlyCardFrame([166, 212, 238], [130, 224, 255]);
}

function paintGlacialLance(c) {
  c.fillAtmosphericSky([[8, 14, 30], [18, 36, 70], [34, 72, 118], [18, 34, 58]], 111, [120, 196, 242], 0.32);
  c.drawMountainRange(148, 54, 0.02, 112, [18, 30, 54], [110, 202, 250], 0.55);
  c.drawGroundHorizon(150, [38, 76, 114], [14, 28, 52], [140, 220, 255], 113, 0.65);
  // Swirling frost wake ribbons
  c.drawTaperedBezier([14, 152], [95, 116], [224, 32], 18, 14, 2, [58, 168, 236], [220, 248, 255], { additive: true, alpha: 115 });
  c.drawTaperedBezier([18, 130], [120, 74], [218, 46], 6, 10, 1, [110, 218, 255], [255, 255, 255], { additive: true, alpha: 140 });
  paintFocalLayer(c, (l) => {
    // Piercing faceted crystalline ice lance surging diagonally bottom-left to top-right
    l.drawCrystalShard(24, 144, 226, 34, 22, [242, 253, 255], [76, 188, 244], [22, 74, 136], [255, 255, 255]);
    l.drawCrystalShard(66, 128, 148, 66, 11, [225, 248, 255], [96, 204, 248], [26, 82, 146], [255, 255, 255]);
    l.drawCrystalShard(96, 112, 174, 88, 9, [215, 245, 255], [64, 168, 232], [20, 62, 118], [235, 252, 255]);
    // Flying ice splinters
    l.drawCrystalShard(154, 48, 184, 26, 5, [240, 252, 255], [110, 212, 250], [32, 92, 152], [255, 255, 255]);
    l.drawCrystalShard(180, 96, 212, 86, 5, [240, 252, 255], [110, 212, 250], [32, 92, 152], [255, 255, 255]);
  }, [8, 18, 38], [236, 252, 255], 1);
  c.drawRadialGlow(214, 40, 48, [160, 242, 255], 0.85, 1.7);
  c.drawParticles(44, 16, 238, 16, 165, 115, [136, 224, 255], [255, 255, 255], 2.5);
  c.applyPainterlyCardFrame([156, 208, 238], [120, 218, 255]);
}

function paintBlizzardApproaches(c) {
  c.fillAtmosphericSky([[12, 22, 44], [28, 56, 94], [62, 112, 154], [112, 168, 202]], 121, [205, 238, 255], 0.45);
  c.drawMountainRange(136, 52, 0.022, 122, [26, 46, 76], [178, 228, 255], 0.7);
  c.drawGroundHorizon(138, [118, 174, 208], [38, 72, 110], [232, 248, 255], 123, 0.58);
  paintFocalLayer(c, (l) => {
    // Ancient frosted torii / shrine ruin pillars braving the storm
    drawRuinPillars(l, [[44, 72, 22, 92], [184, 82, 22, 82]], [204, 238, 255], [84, 124, 156], [28, 48, 74], 124);
    l.drawStoneBlock(30, 62, 192, 14, [224, 246, 255], [104, 148, 182], [32, 54, 82], 125);
    // Hakuto silhouette amidst snowstorm
    drawHeroSilhouette(l, 122, 164, 0.68, [232, 246, 255], [120, 178, 224], [34, 62, 102], [250, 252, 255], "cast");
  }, [12, 22, 42], [235, 250, 255], 1);
  // Silky translucent swirling snowstorm gusts (never opaque bars!)
  c.drawMistCloud(52, 134, 68, 28, 127, [228, 246, 255], [148, 204, 238], [62, 106, 152], 0.42);
  c.drawMistCloud(196, 126, 72, 30, 128, [228, 246, 255], [148, 204, 238], [62, 106, 152], 0.38);
  for (let i = 0; i < 5; i++) {
    const sy = 26 + i * 32;
    c.drawWispRibbon([-6, sy + 24], [118, sy - 8], [256, sy - 16], 1.5, 4.5, 1.0,
      [176, 232, 255], [248, 254, 255], 0.24);
  }
  c.drawParticles(68, 8, 244, 8, 182, 126, [214, 244, 255], [255, 255, 255], 2.8);
  c.applyPainterlyCardFrame([174, 218, 242], [160, 232, 255]);
}

function paintCrystalGuard(c) {
  c.fillAtmosphericSky([[8, 16, 36], [16, 48, 74], [24, 84, 110], [14, 34, 58]], 131, [96, 228, 214], 0.36);
  // Northern lights silky aurora curtain across upper sky
  c.drawWispRibbon([8, 52], [112, 14], [242, 54], 5, 14, 4, [54, 224, 198], [120, 208, 255], 0.32);
  c.drawWispRibbon([18, 36], [136, 26], [236, 38], 3, 9, 3, [142, 246, 232], [96, 188, 255], 0.26);
  c.drawGroundHorizon(144, [44, 96, 128], [14, 32, 54], [142, 236, 244], 132, 0.62);
  paintFocalLayer(c, (l) => {
    // Cathedral ring of towering translucent turquoise ice prisms
    l.drawCrystalShard(58, 164, 42, 52, 16, [210, 250, 255], [60, 184, 212], [18, 66, 98], [240, 255, 255]);
    l.drawCrystalShard(192, 164, 208, 56, 16, [210, 250, 255], [60, 184, 212], [18, 66, 98], [240, 255, 255]);
    l.drawCrystalShard(92, 168, 78, 36, 20, [228, 254, 255], [80, 206, 236], [24, 82, 124], [255, 255, 255]);
    l.drawCrystalShard(158, 168, 174, 38, 20, [228, 254, 255], [80, 206, 236], [24, 82, 124], [255, 255, 255]);
    l.drawCrystalShard(125, 172, 125, 20, 24, [246, 255, 255], [110, 226, 248], [30, 96, 146], [255, 255, 255]);
    l.fillShadedOrb(125, 114, 18, [255, 255, 255], [140, 246, 246], [28, 122, 152], [255, 255, 255]);
  }, [8, 20, 34], [218, 252, 255], 1);
  c.drawRadialGlow(125, 114, 58, [110, 246, 242], 0.58, 1.8);
  c.drawParticles(34, 20, 232, 16, 170, 134, [132, 248, 242], [255, 255, 255], 2.6);
  c.applyPainterlyCardFrame([148, 214, 228], [104, 242, 236]);
}

function paintShatterSpike(c) {
  c.fillAtmosphericSky([[10, 12, 28], [22, 34, 68], [46, 86, 138], [18, 26, 46]], 141, [146, 210, 255], 0.3);
  c.drawGroundHorizon(144, [42, 58, 86], [14, 20, 36], [160, 236, 255], 142, 0.58);
  c.drawRadialGlow(125, 86, 78, [96, 208, 255], 0.72, 1.6);
  paintFocalLayer(c, (l) => {
    // Colossal bursting ice glacier spire erupting upward through shattered obsidian rock
    l.drawCrystalShard(125, 174, 125, 16, 28, [248, 254, 255], [88, 200, 252], [24, 72, 136], [255, 255, 255]);
    l.drawCrystalShard(106, 164, 62, 46, 15, [232, 250, 255], [72, 184, 242], [20, 62, 120], [255, 255, 255]);
    l.drawCrystalShard(144, 164, 190, 50, 15, [232, 250, 255], [72, 184, 242], [20, 62, 120], [255, 255, 255]);
    // Exploding shattered rock/ice fragments flying outward
    const shards = [
      [42, 62, 22, 36, 7], [208, 56, 230, 32, 7], [58, 114, 26, 104, 6],
      [194, 110, 224, 96, 6], [84, 42, 68, 18, 5], [166, 38, 184, 16, 5],
    ];
    for (const [x0, y0, x1, y1, w] of shards) {
      l.drawCrystalShard(x0, y0, x1, y1, w, [244, 252, 255], [120, 220, 255], [30, 82, 144], [255, 255, 255]);
    }
  }, [10, 16, 34], [242, 252, 255], 1);
  // Blinding radial shatter shock-lines
  for (let i = 0; i < 8; i++) {
    const a = (i * Math.PI) / 4 + 0.2;
    c.drawWispRibbon(
      [125 + Math.cos(a) * 14, 86 + Math.sin(a) * 14],
      [125 + Math.cos(a) * 44, 86 + Math.sin(a) * 44],
      [125 + Math.cos(a) * 76, 86 + Math.sin(a) * 76],
      2.5, 2.0, 0.5, [255, 255, 255], [110, 224, 255], 0.45
    );
  }
  c.drawParticles(46, 18, 232, 12, 174, 144, [156, 236, 255], [255, 255, 255], 3.0);
  c.applyPainterlyCardFrame([178, 218, 246], [148, 236, 255]);
}

function paintWhiteLotusHymn(c) {
  c.fillAtmosphericSky([[12, 18, 40], [22, 42, 76], [42, 78, 114], [22, 44, 72]], 151, [190, 228, 248], 0.26);
  drawCelestialDisc(c, 125, 42, 24, [255, 252, 244], [210, 238, 255], [118, 194, 240]);
  c.drawGodRays(125, 42, 7, 132, Math.PI * 0.25, Math.PI * 0.75, [190, 238, 255], 0.22, 152);
  // Mirror-like midnight frozen lake
  c.drawGroundHorizon(126, [52, 98, 138], [14, 30, 56], [214, 244, 255], 153, 0.64);
  paintFocalLayer(c, (l) => {
    // Blooming sacred white frost-lotus hovering on water
    const cx = 125, cy = 122;
    const petalAngles = [-2.55, -2.05, -1.57, -1.08, -0.58];
    for (let i = 0; i < petalAngles.length; i++) {
      const a = petalAngles[i];
      const len = i === 2 ? 56 : (i === 1 || i === 3 ? 50 : 42);
      const tx = cx + Math.cos(a) * len;
      const ty = cy + Math.sin(a) * len;
      l.drawCrystalShard(cx, cy + 8, tx, ty, 15, [255, 254, 252], [202, 234, 250], [88, 148, 194], [255, 255, 255]);
    }
    // Lower resting petals
    l.drawCrystalShard(cx, cy + 12, cx - 54, cy + 6, 13, [242, 250, 255], [164, 214, 242], [68, 126, 174], [255, 255, 255]);
    l.drawCrystalShard(cx, cy + 12, cx + 54, cy + 6, 13, [242, 250, 255], [164, 214, 242], [68, 126, 174], [255, 255, 255]);
    // Luminous golden-jade stamen core
    l.fillShadedOrb(cx, cy + 2, 11, [255, 252, 220], [238, 224, 146], [132, 168, 152], [255, 255, 240]);
  }, [16, 26, 48], [255, 255, 255], 1);
  c.drawRadialGlow(125, 116, 62, [190, 244, 255], 0.52, 1.9);
  c.drawParticles(42, 34, 216, 26, 166, 154, [202, 252, 238], [255, 255, 245], 2.8);
  c.applyPainterlyCardFrame([212, 226, 240], [188, 242, 255]);
}

function paintEternalFrost(c) {
  c.fillAtmosphericSky([[8, 12, 32], [16, 32, 72], [32, 76, 132], [82, 152, 206]], 161, [164, 232, 255], 0.35);
  // Sweeping silky aurora arch above starlit frozen sanctuary
  c.drawWispRibbon([8, 66], [125, 10], [242, 66], 5, 16, 5, [72, 232, 236], [150, 186, 255], 0.32);
  c.drawMountainRange(138, 48, 0.017, 162, [20, 38, 72], [164, 232, 255], 0.72);
  c.drawGroundHorizon(140, [86, 152, 198], [22, 48, 86], [236, 250, 255], 163, 0.58);
  paintFocalLayer(c, (l) => {
    // Ancient gnarled crystalline frost-plum tree at center of eternal frost sanctuary
    l.drawTaperedBezier([142, 166], [134, 118], [140, 70], 13, 9, 5, [56, 108, 164], [190, 236, 255]);
    l.drawTaperedBezier([140, 96], [104, 72], [68, 56], 5, 3.5, 1.5, [94, 164, 214], [224, 248, 255]);
    l.drawTaperedBezier([140, 90], [176, 68], [212, 56], 5, 3.5, 1.5, [94, 164, 214], [224, 248, 255]);
    // Lush organic painterly snow-plum canopy (zero billiard-ball circles!)
    l.drawTreeCanopy(92, 56, 36, 22, 166, [252, 255, 255], [156, 226, 254], [46, 108, 168], [255, 255, 255]);
    l.drawTreeCanopy(188, 56, 36, 22, 167, [252, 255, 255], [156, 226, 254], [46, 108, 168], [255, 255, 255]);
    l.drawTreeCanopy(140, 40, 56, 28, 168, [255, 255, 255], [184, 236, 255], [62, 128, 188], [255, 255, 255]);
    // Hakuto silhouette gazing up at the eternal frost garden
    drawHeroSilhouette(l, 66, 168, 0.62, [238, 248, 255], [122, 184, 232], [28, 56, 98], [255, 255, 255], "cast");
  }, [10, 20, 42], [236, 252, 255], 1);
  c.drawRadialGlow(140, 56, 78, [144, 232, 255], 0.48, 1.9);
  c.drawParticles(54, 12, 238, 12, 174, 165, [176, 240, 255], [255, 255, 255], 2.8);
  c.applyPainterlyCardFrame([226, 198, 118], [150, 234, 255]);
}

// =============================================================================
// ARCHETYPE 2: SEKIEN (Wildfire Burn & Phoenix Rebirth) — 7 cards
// =============================================================================

function paintSparkStrike(c) {
  c.fillAtmosphericSky([[22, 10, 14], [62, 20, 18], [122, 42, 20], [42, 16, 16]], 201, [234, 110, 46], 0.34);
  c.drawMountainRange(144, 52, 0.022, 202, [34, 16, 18], [244, 120, 42], 0.68);
  c.drawGroundHorizon(146, [84, 32, 22], [26, 12, 14], [255, 152, 52], 203, 0.62);
  c.drawRadialGlow(132, 86, 76, [255, 112, 32], 0.62, 1.8);
  paintFocalLayer(c, (l) => {
    // Sweeping fiery greatsword crescent slash cleaving smoke
    l.drawTaperedBezier([28, 146], [108, 62], [218, 28], 10, 20, 2, [214, 56, 22], [255, 212, 86]);
    l.drawTaperedBezier([36, 140], [114, 68], [216, 30], 4, 9, 1, [255, 192, 68], [255, 252, 228]);
    l.fillPolyShaded([[26, 144], [48, 128], [56, 138], [34, 154]], [246, 206, 116], [178, 122, 44], [64, 34, 18]);
  }, [22, 8, 10], [255, 228, 146], 1);
  c.drawFlamePlume(148, 118, 38, 66, 204);
  c.drawParticles(46, 18, 234, 16, 168, 205, [255, 148, 42], [255, 252, 220], 3.0);
  c.applyPainterlyCardFrame([228, 164, 78], [255, 128, 46]);
}

function paintCinderSweep(c) {
  c.fillAtmosphericSky([[24, 10, 14], [74, 24, 16], [148, 56, 22], [44, 18, 16]], 211, [242, 126, 48], 0.36);
  c.drawMountainRange(136, 46, 0.019, 212, [38, 18, 18], [252, 146, 56], 0.65);
  c.drawGroundHorizon(140, [98, 38, 22], [30, 12, 14], [255, 174, 62], 213, 0.58);
  paintFocalLayer(c, (l) => {
    l.drawTaperedBezier([14, 118], [125, 44], [238, 86], 10, 24, 5, [192, 42, 18], [255, 152, 36]);
    l.drawTaperedBezier([22, 114], [125, 52], [232, 84], 4, 12, 2, [255, 198, 64], [255, 250, 216]);
  }, [24, 8, 10], [255, 224, 134], 1);
  c.drawFlamePlume(74, 132, 36, 60, 214);
  c.drawFlamePlume(152, 118, 42, 70, 215);
  c.drawFlamePlume(206, 134, 32, 50, 216);
  c.drawRadialGlow(125, 86, 86, [255, 118, 32], 0.52, 1.9);
  c.drawParticles(54, 12, 240, 20, 168, 217, [255, 164, 54], [255, 252, 228], 2.8);
  c.applyPainterlyCardFrame([228, 164, 78], [255, 128, 46]);
}

function paintBlazingStarlance(c) {
  c.fillAtmosphericSky([[18, 10, 26], [56, 20, 34], [128, 48, 28], [46, 18, 20]], 221, [242, 134, 58], 0.34);
  c.drawMountainRange(148, 46, 0.02, 222, [32, 16, 22], [255, 146, 60], 0.65);
  c.drawGroundHorizon(150, [74, 30, 22], [22, 10, 14], [255, 152, 48], 223, 0.6);
  c.drawWispRibbon([8, 94], [116, 76], [226, 66], 18, 14, 4, [218, 56, 20], [255, 224, 96], 0.55);
  paintFocalLayer(c, (l) => {
    l.drawCrystalShard(24, 92, 232, 66, 16, [255, 248, 210], [255, 148, 36], [164, 34, 16], [255, 255, 236]);
  }, [24, 8, 12], [255, 242, 180], 1);
  c.drawFlamePlume(44, 108, 34, 48, 224);
  c.drawFlamePlume(78, 102, 26, 38, 225);
  c.drawRadialGlow(218, 68, 54, [255, 204, 82], 0.9, 1.6);
  c.drawParticles(50, 12, 238, 22, 160, 226, [255, 182, 62], [255, 254, 234], 2.8);
  c.applyPainterlyCardFrame([232, 174, 86], [255, 158, 56]);
}

function paintEmberReclaim(c) {
  c.fillAtmosphericSky([[20, 12, 18], [52, 22, 20], [96, 38, 22], [28, 14, 16]], 231, [202, 92, 42], 0.3);
  c.drawGroundHorizon(144, [66, 34, 26], [20, 12, 14], [244, 128, 42], 232, 0.6);
  paintFocalLayer(c, (l) => {
    l.drawStoneBlock(94, 134, 62, 34, [156, 126, 106], [84, 62, 56], [34, 24, 26], 233);
    l.fillPolyShaded([[78, 124], [172, 124], [156, 138], [94, 138]], [226, 174, 92], [136, 86, 44], [52, 30, 22]);
    l.fillShadedOrb(125, 82, 24, [255, 252, 224], [255, 154, 40], [164, 34, 18], [255, 226, 118]);
    for (let i = 0; i < 4; i++) {
      const a = (i * Math.PI) / 2 + 0.3;
      l.drawTaperedBezier(
        [125 + Math.cos(a) * 84, 82 + Math.sin(a) * 64],
        [125 + Math.cos(a + 0.9) * 52, 82 + Math.sin(a + 0.9) * 42],
        [125 + Math.cos(a + 1.8) * 18, 82 + Math.sin(a + 1.8) * 18],
        2, 5.5, 1.5, [224, 64, 22], [255, 226, 108]
      );
    }
  }, [22, 8, 10], [255, 232, 148], 1);
  c.drawRadialGlow(125, 82, 74, [255, 146, 42], 0.68, 1.7);
  c.drawParticles(48, 22, 228, 16, 162, 234, [255, 194, 76], [255, 254, 228], 2.8);
  c.applyPainterlyCardFrame([228, 172, 82], [255, 146, 48]);
}

function paintWildfireArc(c) {
  c.fillAtmosphericSky([[18, 8, 12], [68, 18, 16], [148, 48, 20], [54, 18, 14]], 241, [240, 102, 34], 0.38);
  c.drawMountainRange(138, 44, 0.02, 242, [30, 12, 14], [255, 134, 42], 0.72);
  c.drawGroundHorizon(140, [94, 34, 20], [28, 10, 12], [255, 166, 46], 243, 0.56);
  c.drawMistCloud(70, 56, 44, 30, 244, [96, 44, 38], [48, 22, 24], [20, 10, 14], 0.62);
  c.drawMistCloud(180, 54, 48, 32, 245, [96, 44, 38], [48, 22, 24], [20, 10, 14], 0.62);
  // Luminous un-outlined roaring wildfire pillars & fiery connecting ribbons!
  c.drawWispRibbon([58, 126], [92, 68], [125, 102], 5, 11, 5, [255, 132, 28], [255, 226, 98], 0.52);
  c.drawWispRibbon([125, 102], [160, 66], [194, 124], 5, 11, 5, [255, 226, 98], [255, 132, 28], 0.52);
  c.drawFlamePlume(58, 166, 48, 124, 246);
  c.drawFlamePlume(125, 170, 58, 150, 247);
  c.drawFlamePlume(194, 166, 48, 124, 248);
  c.drawRadialGlow(125, 102, 92, [255, 122, 28], 0.52, 1.8);
  c.drawParticles(58, 10, 242, 10, 174, 249, [255, 172, 48], [255, 254, 228], 3.2);
  c.applyPainterlyCardFrame([234, 168, 74], [255, 118, 34]);
}

function paintFlameBladeDescent(c) {
  c.fillAtmosphericSky([[16, 8, 18], [64, 18, 20], [142, 52, 22], [38, 14, 14]], 251, [242, 118, 44], 0.34);
  drawCelestialDisc(c, 125, 44, 24, [255, 234, 146], [244, 118, 36], [198, 52, 22], true);
  c.drawGroundHorizon(146, [110, 38, 20], [28, 10, 12], [255, 192, 62], 252, 0.52);
  paintFocalLayer(c, (l) => {
    drawHeroSilhouette(l, 125, 126, 0.62, [255, 184, 86], [164, 48, 26], [42, 14, 18], [255, 218, 92], "slash");
    l.drawCrystalShard(125, 168, 125, 58, 12, [255, 252, 226], [255, 152, 36], [176, 38, 18], [255, 255, 240]);
    l.fillPolyShaded([[98, 86], [152, 86], [144, 94], [106, 94]], [255, 222, 124], [196, 134, 44], [74, 38, 18]);
  }, [22, 8, 10], [255, 234, 144], 1);
  // Erupting un-outlined molten geysers at impact site
  c.drawFlamePlume(86, 174, 36, 82, 253);
  c.drawFlamePlume(164, 174, 36, 82, 254);
  c.drawRadialGlow(125, 146, 76, [255, 156, 42], 0.72, 1.7);
  c.drawParticles(52, 18, 234, 18, 174, 255, [255, 188, 62], [255, 254, 234], 3.0);
  c.applyPainterlyCardFrame([238, 182, 84], [255, 142, 42]);
}

function paintPhoenixAscension(c) {
  c.fillAtmosphericSky([[20, 8, 16], [84, 20, 18], [182, 64, 22], [68, 22, 16]], 261, [255, 154, 52], 0.4);
  drawCelestialDisc(c, 125, 76, 34, [255, 244, 178], [255, 142, 36], [220, 52, 18], false);
  c.drawGodRays(125, 76, 10, 140, -Math.PI, Math.PI, [255, 188, 72], 0.24, 262);
  c.drawGroundHorizon(154, [82, 26, 18], [22, 10, 12], [255, 172, 54], 263, 0.56);
  c.drawFlamePlume(125, 164, 48, 100, 264);
  paintFocalLayer(c, (l) => {
    const wingFeather = (dir) => {
      for (let i = 0; i < 6; i++) {
        const spreadX = 125 + dir * (44 + i * 14);
        const spreadY = 48 + i * 11;
        l.drawTaperedBezier(
          [125 + dir * 10, 96 - i * 4],
          [125 + dir * (30 + i * 8), 54 + i * 4],
          [spreadX, spreadY],
          9, 11 - i * 0.8, 2,
          i < 2 ? [255, 232, 112] : [234, 72, 22],
          i < 3 ? [255, 250, 212] : [255, 174, 48]
        );
      }
    };
    wingFeather(-1);
    wingFeather(1);
    l.fillPolyShaded([
      [116, 104], [125, 42], [134, 104], [125, 134],
    ], [255, 252, 222], [255, 168, 42], [198, 42, 18]);
    l.drawTaperedBezier([125, 126], [104, 156], [84, 176], 7, 5, 1.5, [255, 218, 86], [230, 62, 20]);
    l.drawTaperedBezier([125, 126], [146, 156], [168, 176], 7, 5, 1.5, [255, 218, 86], [230, 62, 20]);
  }, [24, 6, 8], [255, 248, 198], 1);
  c.drawRadialGlow(125, 86, 82, [255, 198, 72], 0.52, 1.8);
  c.drawParticles(62, 10, 242, 10, 178, 265, [255, 214, 88], [255, 255, 236], 3.2);
  c.applyPainterlyCardFrame([246, 198, 92], [255, 166, 48]);
}

// =============================================================================
// ARCHETYPE 3: DARK SHADOW (Rift Displacement, Cliff-Drop & High-Ground) — 7 cards
// =============================================================================

function paintRiftShove(c) {
  c.fillAtmosphericSky([[12, 8, 24], [30, 16, 56], [64, 30, 108], [22, 14, 38]], 301, [164, 102, 242], 0.34);
  c.drawMountainRange(146, 50, 0.02, 302, [20, 14, 34], [174, 118, 252], 0.65);
  c.drawGroundHorizon(148, [46, 30, 74], [14, 10, 24], [186, 128, 255], 303, 0.62);
  c.drawRadialGlow(64, 88, 62, [168, 84, 252], 0.78, 1.7);
  paintFocalLayer(c, (l) => {
    l.fillPolyShaded([
      [62, 20], [74, 56], [56, 88], [76, 122], [58, 162], [44, 124], [58, 88], [44, 52],
    ], [252, 236, 255], [174, 96, 252], [68, 26, 124]);
    for (let i = 0; i < 3; i++) {
      const ox = 98 + i * 38;
      l.drawTaperedBezier([ox - 16, 46 + i * 6], [ox + 22, 88], [ox - 16, 130 - i * 6],
        3.5, 9 - i * 1.5, 3.5, [154, 86, 242], [244, 224, 255]);
    }
    l.drawCrystalShard(154, 62, 226, 50, 8, [224, 200, 255], [96, 68, 138], [26, 18, 42], [245, 232, 255]);
    l.drawCrystalShard(166, 118, 232, 126, 7, [224, 200, 255], [96, 68, 138], [26, 18, 42], [245, 232, 255]);
  }, [12, 6, 22], [236, 206, 255], 1);
  c.drawParticles(42, 20, 236, 16, 168, 304, [190, 126, 255], [255, 244, 255], 2.8);
  c.applyPainterlyCardFrame([184, 146, 226], [176, 112, 252]);
}

function paintGalePulseLeft(c) {
  c.fillAtmosphericSky([[10, 14, 28], [24, 34, 66], [56, 42, 98], [18, 22, 42]], 311, [144, 178, 236], 0.34);
  drawRuinPillars(c, [[178, 70, 24, 96], [212, 92, 20, 74]], [142, 148, 174], [64, 68, 92], [24, 24, 38], 312);
  c.drawGroundHorizon(148, [44, 48, 74], [14, 16, 28], [148, 198, 252], 313, 0.64);
  // Silky translucent swirling wind vortex tearing leftward
  c.drawWispRibbon([236, 38], [122, 28], [24, 78], 3, 10, 2, [120, 212, 244], [216, 168, 255], 0.45);
  c.drawWispRibbon([240, 88], [126, 98], [16, 86], 5, 12, 2, [174, 116, 252], [246, 242, 255], 0.55);
  c.drawWispRibbon([232, 138], [116, 142], [24, 98], 3, 9, 2, [98, 196, 236], [212, 168, 255], 0.42);
  paintFocalLayer(c, (l) => {
    // Sleek wind-blade cyclone crescent and tumbling shattered stone fragments flying left!
    l.drawCrystalShard(134, 86, 22, 86, 15, [244, 248, 255], [144, 204, 252], [62, 48, 122], [255, 255, 255]);
    l.drawTaperedBezier([196, 52], [114, 58], [48, 80], 2, 4.5, 1, [164, 224, 255], [244, 248, 255]);
    l.drawTaperedBezier([192, 124], [116, 114], [48, 92], 2, 4.5, 1, [186, 134, 255], [244, 248, 255]);
    // Flying stone rubble torn off the right-side ruin pillars
    l.fillPolyShaded([[144, 46], [162, 40], [168, 56], [150, 60]], [184, 192, 214], [92, 96, 118], [34, 36, 52]);
    l.fillPolyShaded([[122, 126], [138, 118], [144, 132], [126, 138]], [184, 192, 214], [92, 96, 118], [34, 36, 52]);
    l.fillPolyShaded([[82, 50], [96, 46], [100, 58], [86, 60]], [196, 204, 224], [104, 108, 130], [38, 40, 58]);
  }, [10, 10, 24], [228, 242, 255], 1);
  c.drawRadialGlow(68, 86, 54, [138, 196, 255], 0.5, 1.8);
  c.drawParticles(44, 12, 238, 18, 168, 314, [156, 218, 255], [255, 255, 255], 2.5);
  c.applyPainterlyCardFrame([164, 174, 224], [148, 194, 255]);
}

function paintVantageLeap(c) {
  c.fillAtmosphericSky([[10, 10, 26], [26, 22, 58], [58, 44, 98], [24, 20, 44]], 321, [164, 146, 228], 0.3);
  drawCelestialDisc(c, 186, 44, 24, [252, 248, 255], [198, 178, 248], [122, 86, 208]);
  c.drawMountainRange(156, 56, 0.018, 322, [20, 18, 38], [166, 142, 234], 0.62);
  paintFocalLayer(c, (l) => {
    l.fillPolyShaded([
      [26, 188], [58, 116], [88, 92], [134, 96], [148, 134], [164, 188],
    ], [144, 138, 176], [62, 56, 86], [18, 16, 30], { seed: 323 });
    drawHeroSilhouette(l, 104, 96, 0.64, [196, 168, 248], [62, 42, 98], [18, 12, 32], [224, 174, 255], "cast");
    l.drawTaperedBezier([82, 142], [106, 118], [130, 142], 2, 4, 2, [246, 212, 112], [255, 248, 202]);
    l.drawTaperedBezier([74, 162], [106, 134], [138, 162], 2, 3.5, 2, [188, 134, 252], [246, 212, 112]);
  }, [10, 8, 20], [230, 214, 255], 1);
  c.drawRadialGlow(104, 72, 48, [184, 132, 255], 0.42, 1.9);
  c.drawParticles(38, 16, 236, 14, 174, 324, [218, 184, 255], [255, 250, 240], 2.5);
  c.applyPainterlyCardFrame([206, 174, 128], [202, 152, 255]);
}

function paintShadowBlade(c) {
  c.fillAtmosphericSky([[10, 6, 20], [32, 14, 48], [68, 20, 74], [18, 10, 28]], 331, [154, 72, 186], 0.32);
  drawCelestialDisc(c, 125, 62, 30, [246, 224, 248], [188, 92, 168], [122, 34, 102]);
  c.drawMountainRange(154, 40, 0.022, 332, [18, 10, 28], [174, 96, 218], 0.6);
  paintFocalLayer(c, (l) => {
    l.drawTaperedBezier([32, 154], [108, 92], [216, 28], 10, 12, 1.5, [48, 30, 78], [232, 216, 255]);
    l.drawTaperedBezier([38, 150], [112, 92], [214, 30], 3, 4.5, 0.8, [196, 126, 255], [255, 255, 255]);
    l.drawTaperedBezier([218, 154], [142, 92], [34, 28], 10, 12, 1.5, [48, 30, 78], [232, 216, 255]);
    l.drawTaperedBezier([212, 150], [138, 92], [36, 30], 3, 4.5, 0.8, [196, 126, 255], [255, 255, 255]);
    l.fillPolyShaded([[26, 154], [52, 134], [58, 144], [32, 164]], [226, 186, 114], [122, 84, 58], [34, 20, 32]);
    l.fillPolyShaded([[224, 154], [198, 134], [192, 144], [218, 164]], [226, 186, 114], [122, 84, 58], [34, 20, 32]);
  }, [10, 6, 18], [244, 220, 255], 1);
  c.drawRadialGlow(125, 90, 56, [212, 118, 255], 0.72, 1.7);
  c.drawParticles(40, 20, 232, 18, 168, 333, [214, 136, 255], [255, 245, 255], 2.6);
  c.applyPainterlyCardFrame([190, 142, 216], [202, 108, 252]);
}

function paintRiftRam(c) {
  c.fillAtmosphericSky([[14, 12, 26], [36, 24, 62], [68, 42, 98], [22, 18, 34]], 341, [160, 124, 222], 0.3);
  c.drawGroundHorizon(148, [56, 52, 74], [18, 18, 28], [190, 146, 252], 342, 0.62);
  paintFocalLayer(c, (l) => {
    l.drawStoneBlock(164, 24, 64, 146, [186, 192, 214], [102, 106, 128], [36, 38, 52], 343);
    l.drawStoneBlock(168, 28, 56, 36, [202, 208, 228], [116, 120, 142], [44, 46, 62], 344);
    l.drawStoneBlock(168, 70, 56, 44, [196, 202, 222], [108, 112, 134], [38, 42, 56], 345);
    l.fillPolyShaded([
      [20, 76], [134, 62], [166, 92], [134, 122], [20, 108],
    ], [244, 218, 255], [164, 92, 246], [56, 24, 106]);
    l.drawTaperedBezier([14, 92], [92, 92], [162, 92], 14, 10, 4, [212, 152, 255], [255, 246, 222]);
  }, [12, 10, 22], [248, 232, 255], 1);
  c.drawLightning(164, 92, 216, 52, 8, 346, [255, 198, 78], [255, 252, 222], 1);
  c.drawLightning(164, 92, 218, 132, 8, 347, [255, 198, 78], [255, 252, 222], 1);
  c.drawRadialGlow(162, 92, 54, [255, 206, 98], 0.85, 1.6);
  c.drawParticles(44, 22, 228, 22, 168, 348, [255, 202, 96], [255, 255, 240], 2.8);
  c.applyPainterlyCardFrame([208, 174, 118], [186, 124, 252]);
}

function paintAbyssalSnipe(c) {
  c.fillAtmosphericSky([[8, 8, 22], [24, 16, 52], [48, 26, 86], [12, 8, 24]], 351, [142, 98, 214], 0.28);
  c.drawMountainRange(126, 42, 0.02, 352, [22, 16, 42], [156, 112, 242], 0.55);
  c.drawRadialGlow(178, 166, 68, [146, 48, 232], 0.82, 1.6);
  paintFocalLayer(c, (l) => {
    l.fillPolyShaded([[0, 188], [0, 68], [84, 76], [116, 128], [122, 188]], [126, 116, 156], [52, 46, 74], [16, 14, 28], { seed: 353 });
    l.fillPolyShaded([[212, 188], [222, 118], [250, 112], [250, 188]], [116, 108, 148], [46, 40, 68], [14, 12, 26], { seed: 354 });
    drawHeroSilhouette(l, 52, 76, 0.52, [196, 168, 248], [58, 38, 92], [16, 10, 28], [218, 154, 255], "cast");
    l.drawCrystalShard(66, 50, 198, 156, 9, [252, 242, 255], [182, 102, 255], [76, 26, 148], [255, 255, 255]);
  }, [10, 6, 20], [234, 208, 255], 1);
  c.drawWispRibbon([64, 48], [134, 104], [206, 164], 2, 7, 1, [202, 124, 255], [255, 246, 255], 0.55);
  c.drawParticles(44, 20, 236, 18, 178, 355, [186, 112, 255], [255, 246, 255], 2.6);
  c.applyPainterlyCardFrame([182, 140, 224], [174, 96, 255]);
}

function paintAllShadowsAsOne(c) {
  c.fillAtmosphericSky([[8, 4, 18], [28, 12, 54], [64, 22, 104], [16, 8, 32]], 361, [168, 86, 244], 0.36);
  drawCelestialDisc(c, 125, 62, 32, [242, 212, 255], [164, 82, 244], [96, 28, 168], true);
  c.drawGodRays(125, 62, 8, 136, -Math.PI, Math.PI, [168, 88, 252], 0.24, 362);
  c.drawGroundHorizon(150, [42, 22, 68], [12, 8, 22], [198, 126, 255], 363, 0.58);
  paintFocalLayer(c, (l) => {
    drawHeroSilhouette(l, 125, 136, 0.68, [224, 186, 255], [72, 34, 118], [18, 10, 32], [242, 206, 255], "cast");
    for (const [sx, sy, dir] of [[38, 148, 1], [74, 158, 1], [212, 148, -1], [176, 158, -1]]) {
      l.fillPolyShaded([
        [sx - 10, sy], [sx, sy - 44], [sx + 10, sy],
      ], [164, 102, 240], [54, 24, 96], [16, 8, 28], { alpha: 220 });
      l.drawTaperedBezier([sx, sy - 26], [sx + dir * 24, sy - 32], [125 - dir * 16, 98],
        3, 5, 1, [166, 96, 252], [248, 232, 255]);
    }
  }, [8, 4, 18], [238, 208, 255], 1);
  c.drawRadialGlow(125, 92, 68, [186, 98, 255], 0.62, 1.8);
  c.drawParticles(56, 14, 238, 12, 174, 364, [202, 132, 255], [255, 248, 255], 3.0);
  c.applyPainterlyCardFrame([228, 188, 112], [192, 112, 255]);
}

// =============================================================================
// ARCHETYPE 4: AOIRO (Briar Root, Sustain & Thorn Bulwark) — 7 cards
// =============================================================================

function paintThornSprout(c) {
  c.fillAtmosphericSky([[10, 24, 18], [20, 56, 36], [42, 96, 56], [16, 38, 24]], 401, [118, 212, 122], 0.3);
  c.drawMountainRange(144, 44, 0.02, 402, [18, 40, 26], [126, 224, 120], 0.58);
  c.drawGroundHorizon(144, [48, 86, 52], [16, 34, 22], [148, 238, 126], 403, 0.6);
  paintFocalLayer(c, (l) => {
    l.drawStoneBlock(64, 142, 54, 28, [142, 154, 144], [74, 84, 78], [28, 34, 32], 404, [72, 168, 78]);
    l.drawStoneBlock(132, 144, 54, 26, [142, 154, 144], [74, 84, 78], [28, 34, 32], 405, [72, 168, 78]);
    l.drawBriarVine([125, 168], [86, 112], [108, 34], 9, 3, [14, 44, 22], [44, 156, 68], [148, 236, 124], [220, 250, 144], 406);
    l.drawBriarVine([128, 168], [166, 118], [148, 40], 8, 2.5, [14, 44, 22], [44, 156, 68], [148, 236, 124], [220, 250, 144], 407);
    l.drawBriarVine([118, 158], [62, 124], [46, 78], 6, 2, [14, 44, 22], [40, 138, 60], [134, 226, 112], [214, 248, 138], 408);
    l.fillShadedOrb(108, 34, 9, [238, 255, 186], [132, 236, 98], [32, 112, 46], [244, 255, 198]);
    l.fillShadedOrb(148, 40, 8, [238, 255, 186], [132, 236, 98], [32, 112, 46], [244, 255, 198]);
  }, [8, 22, 12], [198, 252, 164], 1);
  c.drawRadialGlow(125, 62, 62, [118, 238, 108], 0.45, 1.9);
  c.drawParticles(38, 24, 226, 18, 168, 409, [148, 246, 118], [244, 255, 206], 2.6);
  c.applyPainterlyCardFrame([166, 206, 122], [116, 232, 108]);
}

function paintBriarSnare(c) {
  c.fillAtmosphericSky([[8, 20, 16], [18, 48, 34], [34, 82, 52], [12, 28, 20]], 411, [104, 196, 112], 0.28);
  c.drawGroundHorizon(148, [38, 72, 44], [12, 26, 18], [134, 234, 114], 412, 0.62);
  c.drawRadialGlow(125, 92, 64, [118, 242, 96], 0.56, 1.7);
  paintFocalLayer(c, (l) => {
    l.drawBriarVine([22, 148], [124, 122], [228, 44], 8, 3.5, [12, 38, 20], [42, 148, 66], [142, 234, 118], [224, 255, 134], 413);
    l.drawBriarVine([22, 44], [126, 68], [228, 148], 8, 3.5, [12, 38, 20], [42, 148, 66], [142, 234, 118], [224, 255, 134], 414);
    l.drawBriarVine([64, 26], [198, 92], [68, 164], 6.5, 3, [12, 38, 20], [36, 132, 58], [136, 224, 112], [218, 252, 134], 415);
    l.drawBriarVine([186, 26], [52, 92], [182, 164], 6.5, 3, [12, 38, 20], [36, 132, 58], [136, 224, 112], [218, 252, 134], 416);
    l.fillShadedOrb(125, 92, 15, [242, 255, 186], [126, 236, 94], [28, 102, 42], [244, 255, 198]);
  }, [8, 20, 10], [202, 252, 164], 1);
  c.drawParticles(42, 18, 232, 18, 170, 417, [154, 252, 118], [246, 255, 212], 2.5);
  c.applyPainterlyCardFrame([166, 206, 122], [124, 240, 104]);
}

function paintStoneBulwark(c) {
  c.fillAtmosphericSky([[14, 18, 28], [32, 42, 58], [62, 76, 94], [24, 30, 40]], 421, [164, 184, 206], 0.3);
  c.drawMountainRange(144, 48, 0.02, 422, [28, 34, 46], [174, 194, 214], 0.55);
  c.drawGroundHorizon(146, [66, 74, 84], [24, 28, 36], [128, 198, 126], 423, 0.64);
  paintFocalLayer(c, (l) => {
    l.drawStoneBlock(56, 36, 138, 134, [196, 204, 218], [108, 116, 130], [38, 44, 54], 424, [78, 166, 86]);
    l.drawStoneBlock(50, 22, 34, 22, [212, 220, 232], [122, 130, 144], [46, 52, 62], 425, [86, 178, 92]);
    l.drawStoneBlock(108, 22, 34, 22, [212, 220, 232], [122, 130, 144], [46, 52, 62], 426, [86, 178, 92]);
    l.drawStoneBlock(166, 22, 34, 22, [212, 220, 232], [122, 130, 144], [46, 52, 62], 427, [86, 178, 92]);
    l.drawStoneBlock(62, 50, 62, 32, [202, 210, 224], [116, 124, 138], [42, 48, 58], 428, [74, 164, 82]);
    l.drawStoneBlock(128, 50, 60, 32, [194, 202, 216], [108, 116, 130], [38, 44, 54], 429);
    l.drawStoneBlock(62, 88, 126, 40, [190, 198, 212], [104, 112, 126], [36, 42, 52], 430);
    l.fillPolyShaded([[125, 62], [150, 98], [125, 134], [100, 98]], [244, 248, 208], [142, 222, 152], [44, 116, 76]);
    l.drawBriarVine([56, 166], [78, 126], [108, 96], 5, 2, [14, 42, 22], [44, 146, 66], [136, 228, 116], [202, 246, 142], 431);
  }, [14, 16, 24], [226, 234, 246], 1);
  c.drawRadialGlow(125, 98, 56, [154, 236, 164], 0.45, 1.9);
  c.drawParticles(28, 36, 216, 20, 164, 432, [178, 244, 168], [255, 255, 234], 2.4);
  c.applyPainterlyCardFrame([188, 194, 198], [144, 224, 158]);
}

function paintVenomPierce(c) {
  c.fillAtmosphericSky([[8, 20, 16], [16, 48, 34], [32, 86, 52], [12, 30, 22]], 433, [118, 218, 126], 0.32);
  c.drawGroundHorizon(150, [36, 70, 42], [12, 24, 18], [146, 248, 118], 434, 0.6);
  paintFocalLayer(c, (l) => {
    l.drawBriarVine([82, 12], [74, 92], [86, 174], 6.5, 3.5, [12, 36, 20], [34, 124, 54], [112, 206, 98], [186, 242, 116], 435);
    l.drawBriarVine([168, 12], [176, 96], [164, 174], 6.5, 3.5, [12, 36, 20], [34, 124, 54], [112, 206, 98], [186, 242, 116], 436);
    l.drawCrystalShard(24, 108, 232, 68, 15, [240, 255, 196], [108, 236, 96], [24, 108, 44], [255, 255, 232]);
    l.fillPolyShaded([[16, 108], [46, 86], [56, 102], [28, 114]], [186, 252, 134], [62, 176, 76], [18, 62, 28]);
    l.fillPolyShaded([[18, 110], [48, 128], [58, 112], [30, 104]], [186, 252, 134], [62, 176, 76], [18, 62, 28]);
  }, [8, 20, 12], [224, 255, 186], 1);
  c.drawWispRibbon([20, 108], [122, 88], [228, 68], 9, 8, 2, [102, 242, 92], [238, 255, 188], 0.45);
  c.drawRadialGlow(216, 70, 44, [154, 255, 114], 0.8, 1.7);
  c.drawParticles(44, 18, 236, 24, 162, 437, [152, 252, 114], [248, 255, 218], 2.6);
  c.applyPainterlyCardFrame([168, 212, 118], [134, 248, 104]);
}

function paintParasiticSpread(c) {
  c.fillAtmosphericSky([[10, 22, 22], [20, 52, 46], [42, 92, 68], [16, 36, 28]], 441, [126, 216, 146], 0.34);
  c.drawMountainRange(136, 46, 0.018, 442, [16, 38, 30], [122, 224, 138], 0.62);
  c.drawGroundHorizon(138, [44, 88, 56], [14, 32, 22], [156, 246, 128], 443, 0.54);
  paintFocalLayer(c, (l) => {
    drawRuinPillars(l, [[34, 68, 26, 98], [110, 56, 28, 110], [188, 72, 26, 94]],
      [154, 174, 160], [74, 92, 82], [24, 34, 30], 444, [82, 192, 92]);
    l.drawBriarVine([10, 152], [112, 108], [242, 136], 8.5, 5, [12, 38, 20], [44, 156, 68], [152, 242, 122], [228, 255, 146], 445);
    l.drawBriarVine([16, 124], [132, 66], [236, 94], 6.5, 3.5, [12, 38, 20], [40, 146, 64], [146, 236, 118], [224, 255, 144], 446);
    for (const [lx, ly] of [[68, 102], [134, 74], [198, 96]]) {
      l.fillShadedOrb(lx, ly, 7, [246, 255, 198], [138, 244, 108], [32, 112, 48], [250, 255, 212]);
    }
  }, [8, 20, 14], [198, 252, 168], 1);
  for (const [lx, ly] of [[68, 102], [134, 74], [198, 96]]) {
    c.drawRadialGlow(lx, ly, 34, [136, 250, 116], 0.56, 1.8);
  }
  c.drawParticles(48, 12, 240, 18, 174, 447, [146, 248, 122], [248, 255, 214], 2.8);
  c.applyPainterlyCardFrame([166, 212, 128], [128, 242, 118]);
}

function paintThornBulwark(c) {
  c.fillAtmosphericSky([[10, 20, 16], [24, 52, 38], [46, 88, 60], [16, 32, 24]], 451, [124, 208, 134], 0.3);
  c.drawGroundHorizon(148, [44, 76, 48], [16, 28, 20], [144, 236, 122], 452, 0.62);
  c.drawRadialGlow(125, 92, 74, [118, 234, 122], 0.52, 1.8);
  paintFocalLayer(c, (l) => {
    l.fillPolyShaded([
      [74, 34], [125, 24], [176, 34], [170, 108], [125, 162], [80, 108],
    ], [144, 132, 106], [76, 66, 52], [28, 24, 20], { seed: 453 });
    l.fillPolyShaded([
      [84, 44], [125, 36], [166, 44], [160, 104], [125, 148], [90, 104],
    ], [168, 238, 152], [58, 156, 78], [20, 66, 34], { seed: 454 });
    l.drawBriarVine([76, 40], [125, 110], [172, 42], 5.5, 3.5, [12, 36, 18], [46, 158, 70], [156, 244, 124], [228, 255, 152], 455);
    l.drawBriarVine([82, 112], [125, 62], [168, 112], 5, 3, [12, 36, 18], [46, 158, 70], [156, 244, 124], [228, 255, 152], 456);
    l.fillShadedOrb(125, 88, 16, [252, 248, 202], [218, 182, 86], [96, 66, 26], [184, 255, 168]);
  }, [10, 22, 12], [208, 252, 178], 1);
  c.drawParticles(34, 24, 228, 16, 172, 457, [152, 246, 134], [248, 255, 220], 2.5);
  c.applyPainterlyCardFrame([202, 192, 114], [134, 242, 122]);
}

function paintStarDevouringBramble(c) {
  c.fillAtmosphericSky([[8, 10, 24], [18, 28, 52], [24, 66, 56], [10, 24, 22]], 461, [96, 208, 146], 0.34);
  drawCelestialDisc(c, 125, 64, 22, [255, 252, 214], [255, 204, 86], [234, 142, 42]);
  c.drawGodRays(125, 64, 9, 124, -Math.PI, Math.PI, [255, 216, 102], 0.25, 462);
  c.drawGroundHorizon(150, [32, 70, 44], [10, 22, 16], [148, 250, 126], 463, 0.54);
  paintFocalLayer(c, (l) => {
    l.drawBriarVine([26, 176], [42, 74], [116, 46], 11, 4.5, [10, 32, 18], [42, 154, 72], [154, 246, 128], [238, 255, 162], 464);
    l.drawBriarVine([224, 176], [208, 74], [134, 46], 11, 4.5, [10, 32, 18], [42, 154, 72], [154, 246, 128], [238, 255, 162], 465);
    l.drawBriarVine([82, 178], [164, 114], [106, 76], 9, 3.5, [10, 32, 18], [38, 142, 66], [144, 238, 122], [232, 255, 156], 466);
    l.drawBriarVine([168, 178], [86, 114], [144, 76], 9, 3.5, [10, 32, 18], [38, 142, 66], [144, 238, 122], [232, 255, 156], 467);
  }, [8, 18, 12], [218, 255, 174], 1);
  c.drawLightning(52, 144, 114, 62, 10, 468, [120, 255, 142], [244, 255, 224], 1);
  c.drawLightning(198, 144, 136, 62, 10, 469, [120, 255, 142], [244, 255, 224], 1);
  c.drawParticles(58, 12, 240, 12, 176, 470, [242, 244, 132], [255, 255, 238], 3.0);
  c.applyPainterlyCardFrame([236, 198, 98], [136, 248, 124]);
}

// =============================================================================
// ARCHETYPE 5: ASHEN (Ash Alchemy, Steam/Storm Catalyst & Shattered Realms Tree) — 8 cards
// =============================================================================

function paintAshCatalyst(c) {
  c.fillAtmosphericSky([[16, 18, 26], [38, 44, 58], [76, 84, 102], [28, 30, 38]], 501, [196, 206, 220], 0.38);
  c.drawGroundHorizon(146, [74, 76, 86], [24, 26, 32], [146, 212, 255], 502, 0.6);
  c.drawMistCloud(125, 76, 82, 42, 503, [224, 230, 240], [134, 144, 160], [52, 56, 68], 0.78);
  paintFocalLayer(c, (l) => {
    l.drawTaperedBezier([125, 12], [125, 36], [125, 62], 3, 2.5, 2.5, [224, 186, 104], [146, 112, 58]);
    l.fillShadedOrb(125, 86, 28, [242, 204, 118], [164, 118, 52], [58, 38, 22], [168, 232, 255]);
    l.fillPolyShaded([[92, 82], [158, 82], [150, 92], [100, 92]], [252, 226, 146], [176, 126, 54], [66, 42, 22]);
    l.fillShadedOrb(112, 88, 5, [255, 255, 255], [148, 232, 255], [46, 112, 168]);
    l.fillShadedOrb(138, 88, 5, [255, 255, 255], [148, 232, 255], [46, 112, 168]);
  }, [16, 16, 24], [244, 238, 222], 1);
  c.drawLightning(72, 118, 182, 134, 12, 504, [118, 212, 255], [246, 252, 255], 2);
  c.drawParticles(48, 20, 232, 22, 172, 505, [168, 224, 255], [255, 255, 255], 2.6);
  c.applyPainterlyCardFrame([206, 182, 128], [148, 216, 255]);
}

function paintStormConduit(c) {
  c.fillAtmosphericSky([[10, 14, 30], [22, 34, 68], [46, 66, 108], [18, 26, 44]], 511, [146, 182, 226], 0.4);
  c.drawMistCloud(125, 30, 116, 30, 512, [132, 152, 186], [56, 68, 96], [22, 28, 44], 0.88);
  c.drawMountainRange(148, 46, 0.02, 513, [20, 26, 44], [120, 206, 255], 0.65);
  c.drawGroundHorizon(150, [48, 60, 86], [16, 22, 36], [144, 226, 255], 514, 0.62);
  paintFocalLayer(c, (l) => {
    l.fillPolyShaded([
      [104, 172], [116, 68], [125, 42], [134, 68], [146, 172],
    ], [226, 198, 128], [112, 98, 84], [32, 30, 42]);
    l.fillPolyShaded([[100, 86], [150, 86], [146, 94], [104, 94]], [248, 216, 134], [168, 120, 52], [58, 38, 22]);
    l.fillPolyShaded([[94, 112], [156, 112], [152, 120], [98, 120]], [248, 216, 134], [168, 120, 52], [58, 38, 22]);
    l.fillShadedOrb(125, 58, 10, [255, 255, 255], [124, 226, 255], [34, 98, 168], [255, 255, 255]);
  }, [10, 14, 28], [222, 246, 255], 1);
  c.drawLightning(74, 8, 125, 56, 14, 515, [96, 212, 255], [255, 255, 255], 2);
  c.drawLightning(188, 10, 125, 56, 14, 516, [132, 222, 255], [255, 255, 255], 2);
  c.drawRadialGlow(125, 58, 62, [120, 226, 255], 0.85, 1.6);
  c.drawParticles(44, 18, 232, 16, 168, 517, [146, 234, 255], [255, 255, 255], 2.8);
  c.applyPainterlyCardFrame([196, 186, 144], [122, 224, 255]);
}

function paintMistVeil(c) {
  c.fillAtmosphericSky([[18, 22, 36], [42, 54, 76], [88, 106, 128], [32, 42, 58]], 521, [218, 230, 246], 0.42);
  c.drawRadialGlow(48, 154, 74, [255, 106, 36], 0.72, 1.7);
  c.drawRadialGlow(204, 154, 74, [72, 196, 255], 0.72, 1.7);
  c.drawGroundHorizon(146, [68, 76, 92], [22, 26, 36], [202, 222, 242], 522, 0.6);
  paintFocalLayer(c, (l) => {
    l.drawCrystalShard(196, 166, 212, 74, 22, [238, 252, 255], [82, 196, 248], [24, 74, 134], [255, 255, 255]);
    l.drawCrystalShard(174, 166, 164, 104, 14, [224, 248, 255], [64, 174, 234], [20, 62, 118], [255, 255, 255]);
  }, [16, 20, 32], [240, 246, 255], 1);
  c.drawFlamePlume(52, 168, 46, 78, 523);
  c.drawMistCloud(88, 106, 54, 42, 524, [246, 248, 254], [186, 200, 218], [92, 106, 128], 0.86);
  c.drawMistCloud(160, 102, 56, 44, 525, [246, 248, 254], [182, 206, 228], [86, 108, 134], 0.86);
  c.drawMistCloud(125, 68, 66, 48, 526, [254, 254, 255], [204, 218, 234], [108, 124, 146], 0.9);
  c.drawParticles(38, 26, 224, 20, 164, 527, [232, 244, 255], [255, 255, 255], 2.5);
  c.applyPainterlyCardFrame([196, 208, 224], [216, 234, 252]);
}

function paintCinderMistAlchemy(c) {
  c.fillAtmosphericSky([[16, 14, 26], [38, 34, 58], [72, 68, 96], [26, 24, 38]], 531, [196, 208, 232], 0.34);
  c.drawGroundHorizon(150, [62, 58, 76], [20, 18, 28], [174, 222, 252], 532, 0.6);
  c.drawMistCloud(125, 64, 88, 42, 533, [232, 238, 250], [148, 162, 188], [62, 70, 92], 0.72);
  paintFocalLayer(c, (l) => {
    drawHeroSilhouette(l, 125, 166, 0.72, [198, 192, 214], [74, 72, 92], [24, 22, 34], [226, 188, 112], "cast");
    l.fillShadedOrb(74, 92, 15, [255, 244, 192], [252, 142, 38], [156, 36, 18], [255, 232, 148]);
    l.fillShadedOrb(176, 92, 15, [242, 254, 255], [76, 204, 252], [22, 78, 142], [238, 252, 255]);
    l.drawTaperedBezier([82, 84], [112, 62], [125, 76], 4, 5, 2, [255, 164, 52], [246, 246, 252]);
    l.drawTaperedBezier([168, 84], [138, 62], [125, 76], 4, 5, 2, [88, 214, 255], [246, 246, 252]);
  }, [14, 12, 24], [238, 234, 246], 1);
  c.drawRadialGlow(74, 92, 36, [255, 142, 42], 0.56, 1.8);
  c.drawRadialGlow(176, 92, 36, [88, 212, 255], 0.56, 1.8);
  c.drawLightning(86, 56, 168, 52, 10, 534, [132, 224, 255], [255, 255, 255], 1);
  c.drawParticles(44, 20, 232, 16, 168, 535, [204, 232, 255], [255, 255, 246], 2.6);
  c.applyPainterlyCardFrame([212, 186, 126], [164, 222, 252]);
}

function paintTempestArc(c) {
  c.fillAtmosphericSky([[8, 12, 28], [18, 30, 66], [38, 64, 114], [14, 22, 44]], 541, [142, 184, 236], 0.44);
  c.drawMistCloud(70, 34, 72, 28, 542, [146, 174, 214], [58, 76, 112], [22, 30, 52], 0.85);
  c.drawMistCloud(184, 34, 74, 28, 543, [146, 174, 214], [58, 76, 112], [22, 30, 52], 0.85);
  c.drawMountainRange(148, 52, 0.025, 544, [16, 22, 40], [116, 212, 255], 0.72);
  c.drawGroundHorizon(150, [36, 52, 82], [12, 18, 32], [134, 224, 255], 545, 0.58);
  paintFocalLayer(c, (l) => {
    for (let z = 0; z < 5; z++) {
      const sx = 30 + z * 48;
      const topY = 96 + (z % 2 === 0 ? 12 : -6);
      l.fillPolyShaded([
        [sx - 12, 168], [sx, topY], [sx + 12, 168],
      ], [124, 152, 194], [44, 56, 84], [14, 18, 32]);
    }
  }, [8, 12, 24], [184, 234, 255], 1);
  const nodes = [[30, 108], [78, 90], [126, 108], [174, 90], [222, 108]];
  for (let i = 0; i < nodes.length - 1; i++) {
    c.drawLightning(nodes[i][0], nodes[i][1], nodes[i + 1][0], nodes[i + 1][1], 14, 546 + i * 17, [84, 210, 255], [255, 255, 255], 1);
    c.drawRadialGlow(nodes[i][0], nodes[i][1], 28, [120, 228, 255], 0.72, 1.7);
  }
  c.drawRadialGlow(222, 108, 32, [120, 228, 255], 0.75, 1.7);
  c.drawLightning(126, 10, 126, 108, 14, 555, [126, 224, 255], [255, 255, 255], 2);
  c.drawParticles(52, 10, 242, 16, 174, 556, [148, 234, 255], [255, 255, 255], 2.5);
  c.applyPainterlyCardFrame([174, 206, 238], [116, 226, 255]);
}

function paintSolarCataclysm(c) {
  // Apocalyptic solar corona erupting above gnarled burning brambles & shattered gothic ruins!
  c.fillAtmosphericSky([[22, 8, 14], [96, 24, 16], [198, 78, 22], [58, 32, 18]], 561, [255, 158, 52], 0.42);
  drawCelestialDisc(c, 125, 62, 32, [255, 252, 214], [255, 176, 48], [234, 62, 18], false);
  c.drawGodRays(125, 62, 12, 148, -Math.PI, Math.PI, [255, 198, 74], 0.28, 562);
  // Silky curving solar corona prominence flares around the blazing sun
  c.drawWispRibbon([76, 60], [100, 18], [148, 30], 2, 5.5, 1, [255, 178, 52], [255, 248, 198], 0.45);
  c.drawWispRibbon([174, 62], [150, 20], [104, 32], 2, 5.5, 1, [255, 178, 52], [255, 248, 198], 0.45);
  c.drawMountainRange(138, 44, 0.018, 563, [34, 16, 18], [255, 166, 54], 0.78);
  c.drawGroundHorizon(140, [96, 46, 22], [22, 26, 16], [255, 186, 56], 564, 0.54);
  paintFocalLayer(c, (l) => {
    drawRuinPillars(l, [[20, 74, 22, 98], [208, 78, 22, 94]], [212, 138, 72], [86, 44, 34], [28, 14, 16], 565);
    l.drawBriarVine([12, 174], [78, 128], [128, 146], 8, 3.5, [14, 38, 18], [46, 148, 60], [152, 228, 104], [255, 206, 78], 566);
    l.drawBriarVine([238, 174], [172, 126], [122, 146], 8, 3.5, [14, 38, 18], [46, 148, 60], [152, 228, 104], [255, 206, 78], 567);
  }, [24, 8, 10], [255, 232, 148], 1);
  // Roaring un-outlined solar wildfire plumes erupting out of the burning brambles!
  c.drawFlamePlume(64, 172, 46, 98, 568);
  c.drawFlamePlume(125, 174, 56, 114, 569);
  c.drawFlamePlume(186, 172, 46, 98, 570);
  c.drawRadialGlow(125, 62, 68, [255, 212, 92], 0.46, 1.8);
  c.drawParticles(66, 10, 242, 10, 176, 571, [255, 204, 76], [255, 255, 234], 3.2);
  c.applyPainterlyCardFrame([246, 198, 92], [255, 152, 42]);
}

function paintShatteredConvergence(c) {
  c.fillAtmosphericSky([[10, 10, 28], [28, 24, 62], [58, 46, 98], [22, 24, 44]], 581, [196, 176, 238], 0.34);
  c.drawRadialGlow(125, 86, 84, [246, 198, 92], 0.46, 1.8);
  c.drawGroundHorizon(144, [58, 56, 82], [18, 18, 30], [238, 198, 106], 582, 0.58);
  // Back half of celestial golden astrolabe ring curving behind the central shard
  c.drawWispRibbon([42, 114], [125, 18], [208, 60], 3, 5, 3, [248, 214, 114], [218, 168, 72], 0.65);
  paintFocalLayer(c, (l) => {
    // Left realm: jagged frost glacier spire
    l.drawCrystalShard(46, 168, 38, 52, 22, [238, 252, 255], [76, 192, 248], [22, 72, 134], [255, 255, 255]);
    // Right realm: fortified stone bastion wall
    l.drawStoneBlock(184, 54, 44, 114, [198, 204, 218], [104, 110, 128], [34, 38, 52], 583);
    // Central levitating faceted golden World Shard crystal
    l.drawCrystalShard(125, 132, 125, 30, 20, [255, 254, 234], [252, 198, 86], [134, 68, 24], [255, 255, 255]);
    l.fillShadedOrb(125, 82, 11, [255, 255, 246], [255, 226, 128], [164, 92, 34], [255, 255, 255]);
  }, [12, 10, 24], [252, 238, 188], 1);
  // Un-outlined blazing flame aura & converging violet-gold rift beams
  c.drawFlamePlume(125, 172, 46, 76, 584);
  c.drawWispRibbon([42, 114], [125, 146], [208, 60], 2, 5, 2, [252, 224, 132], [198, 128, 255], 0.58);
  c.drawWispRibbon([18, 92], [125, 82], [232, 92], 2, 6, 2, [164, 102, 252], [255, 248, 224], 0.52);
  c.drawParticles(58, 12, 240, 12, 174, 585, [248, 214, 114], [255, 255, 242], 3.0);
  c.applyPainterlyCardFrame([246, 204, 98], [246, 204, 108]);
}

function paintWorldTreeSanctuary(c) {
  // Iconic Shattered Realms Tree (碎界樹) rising from floating islands with lush organic canopy!
  c.fillAtmosphericSky([[10, 14, 34], [22, 42, 74], [44, 88, 104], [26, 48, 66]], 591, [190, 236, 214], 0.36);
  c.drawGodRays(125, 48, 10, 144, Math.PI * 0.15, Math.PI * 0.85, [246, 232, 152], 0.28, 592);
  c.drawMistCloud(54, 162, 62, 26, 593, [218, 236, 244], [122, 154, 178], [44, 62, 86], 0.72);
  c.drawMistCloud(196, 162, 62, 26, 594, [218, 236, 244], [122, 154, 178], [44, 62, 86], 0.72);
  paintFocalLayer(c, (l) => {
    // Floating sanctuary island cradling the Shattered Realms Tree
    l.fillPolyShaded([
      [62, 134], [188, 134], [166, 164], [125, 182], [84, 164],
    ], [162, 174, 166], [78, 86, 94], [24, 28, 40], { seed: 595 });
    // Glowing golden-emerald hanging roots beneath floating island
    l.drawTaperedBezier([98, 154], [92, 172], [82, 186], 4, 2.5, 1, [226, 198, 106], [128, 236, 156]);
    l.drawTaperedBezier([125, 164], [125, 178], [125, 188], 5, 3, 1, [248, 224, 132], [148, 248, 174]);
    l.drawTaperedBezier([152, 154], [158, 172], [168, 186], 4, 2.5, 1, [226, 198, 106], [128, 236, 156]);
    // Majestic twisted pale-gold trunk & spreading boughs
    l.drawTaperedBezier([125, 140], [116, 106], [125, 70], 17, 11, 7, [168, 142, 92], [248, 228, 154]);
    l.drawTaperedBezier([125, 138], [136, 108], [126, 74], 11, 8, 5, [122, 96, 58], [234, 206, 126]);
    l.drawTaperedBezier([124, 86], [84, 66], [48, 58], 6, 4, 1.5, [224, 194, 112], [254, 244, 192]);
    l.drawTaperedBezier([126, 86], [166, 66], [202, 58], 6, 4, 1.5, [224, 194, 112], [254, 244, 192]);
    // Lush organic multi-tiered golden-emerald Shattered Realms Tree canopy (zero spherical balls!)
    l.drawTreeCanopy(66, 58, 42, 24, 597, [248, 252, 198], [112, 218, 142], [32, 98, 72], [255, 244, 156]);
    l.drawTreeCanopy(184, 58, 42, 24, 598, [248, 252, 198], [112, 218, 142], [32, 98, 72], [255, 244, 156]);
    l.drawTreeCanopy(125, 38, 66, 30, 599, [255, 254, 214], [146, 236, 164], [42, 116, 84], [255, 248, 178]);
    // Radiant golden core etched in trunk
    l.fillShadedOrb(125, 100, 8, [255, 255, 246], [255, 232, 134], [164, 136, 58], [255, 255, 255]);
  }, [12, 20, 26], [255, 248, 204], 1);
  // Cascading celestial willow-light ribbons descending from canopy
  for (const wx of [58, 86, 164, 192]) {
    c.drawWispRibbon([wx, 68], [wx + (wx < 125 ? -4 : 4), 102], [wx, 128], 1.5, 2.5, 0.8,
      [255, 248, 186], [148, 248, 174], 0.36);
  }
  c.drawRadialGlow(125, 58, 88, [226, 248, 174], 0.44, 1.8);
  c.drawParticles(62, 12, 240, 10, 178, 596, [246, 236, 148], [255, 255, 242], 3.0);
  c.applyPainterlyCardFrame([246, 206, 102], [168, 246, 178]);
}

export const CARD_PAINTERS = [
  // Hakuto (7)
  { key: "frost_ward", id: "sr_sts:FrostWard", hero: "HAKUTO", rarity: "BASIC", cost: 1, title: "FROST WARD", paint: paintFrostWard },
  { key: "glacial_lance", id: "sr_sts:GlacialLance", hero: "HAKUTO", rarity: "COMMON", cost: 1, title: "GLACIAL LANCE", paint: paintGlacialLance },
  { key: "blizzard_approaches", id: "sr_sts:BlizzardApproaches", hero: "HAKUTO", rarity: "COMMON", cost: 1, title: "BLIZZARD APPROACHES", paint: paintBlizzardApproaches },
  { key: "crystal_guard", id: "sr_sts:CrystalGuard", hero: "HAKUTO", rarity: "COMMON", cost: 1, title: "CRYSTAL GUARD", paint: paintCrystalGuard },
  { key: "shatter_spike", id: "sr_sts:ShatterSpike", hero: "HAKUTO", rarity: "UNCOMMON", cost: 1, title: "SHATTER SPIKE", paint: paintShatterSpike },
  { key: "white_lotus_hymn", id: "sr_sts:WhiteLotusHymn", hero: "HAKUTO", rarity: "UNCOMMON", cost: 1, title: "WHITE LOTUS HYMN", paint: paintWhiteLotusHymn },
  { key: "eternal_frost", id: "sr_sts:EternalFrost", hero: "HAKUTO", rarity: "RARE", cost: 2, title: "ETERNAL FROST", paint: paintEternalFrost },
  // Sekien (7)
  { key: "spark_strike", id: "sr_sts:SparkStrike", hero: "SEKIEN", rarity: "BASIC", cost: 1, title: "SPARK STRIKE", paint: paintSparkStrike },
  { key: "cinder_sweep", id: "sr_sts:CinderSweep", hero: "SEKIEN", rarity: "COMMON", cost: 1, title: "CINDER SWEEP", paint: paintCinderSweep },
  { key: "blazing_starlance", id: "sr_sts:BlazingStarlance", hero: "SEKIEN", rarity: "COMMON", cost: 1, title: "BLAZING STARLANCE", paint: paintBlazingStarlance },
  { key: "ember_reclaim", id: "sr_sts:EmberReclaim", hero: "SEKIEN", rarity: "COMMON", cost: 1, title: "EMBER RECLAIM", paint: paintEmberReclaim },
  { key: "wildfire_arc", id: "sr_sts:WildfireArc", hero: "SEKIEN", rarity: "UNCOMMON", cost: 2, title: "WILDFIRE ARC", paint: paintWildfireArc },
  { key: "flame_blade_descent", id: "sr_sts:FlameBladeDescent", hero: "SEKIEN", rarity: "UNCOMMON", cost: 2, title: "FLAME BLADE DESCENT", paint: paintFlameBladeDescent },
  { key: "phoenix_ascension", id: "sr_sts:PhoenixAscension", hero: "SEKIEN", rarity: "RARE", cost: 2, title: "PHOENIX ASCENSION", paint: paintPhoenixAscension },
  // Shadow (7)
  { key: "rift_shove", id: "sr_sts:RiftShove", hero: "SHADOW", rarity: "BASIC", cost: 1, title: "RIFT SHOVE", paint: paintRiftShove },
  { key: "gale_pulse_left", id: "sr_sts:GalePulseLeft", hero: "SHADOW", rarity: "COMMON", cost: 1, title: "GALE PULSE", paint: paintGalePulseLeft },
  { key: "vantage_leap", id: "sr_sts:VantageLeap", hero: "SHADOW", rarity: "COMMON", cost: 1, title: "VANTAGE LEAP", paint: paintVantageLeap },
  { key: "shadow_blade", id: "sr_sts:ShadowBlade", hero: "SHADOW", rarity: "COMMON", cost: 1, title: "SHADOW BLADE", paint: paintShadowBlade },
  { key: "rift_ram", id: "sr_sts:RiftRam", hero: "SHADOW", rarity: "UNCOMMON", cost: 2, title: "RIFT RAM", paint: paintRiftRam },
  { key: "abyssal_snipe", id: "sr_sts:AbyssalSnipe", hero: "SHADOW", rarity: "UNCOMMON", cost: 1, title: "ABYSSAL SNIPE", paint: paintAbyssalSnipe },
  { key: "all_shadows_as_one", id: "sr_sts:AllShadowsAsOne", hero: "SHADOW", rarity: "RARE", cost: 2, title: "ALL SHADOWS AS ONE", paint: paintAllShadowsAsOne },
  // Aoiro (7)
  { key: "thorn_sprout", id: "sr_sts:ThornSprout", hero: "AOIRO", rarity: "BASIC", cost: 1, title: "THORN SPROUT", paint: paintThornSprout },
  { key: "briar_snare", id: "sr_sts:BriarSnare", hero: "AOIRO", rarity: "COMMON", cost: 1, title: "BRIAR SNARE", paint: paintBriarSnare },
  { key: "stone_bulwark", id: "sr_sts:StoneBulwark", hero: "AOIRO", rarity: "COMMON", cost: 1, title: "STONE BULWARK", paint: paintStoneBulwark },
  { key: "venom_pierce", id: "sr_sts:VenomPierce", hero: "AOIRO", rarity: "COMMON", cost: 1, title: "VENOM PIERCE", paint: paintVenomPierce },
  { key: "parasitic_spread", id: "sr_sts:ParasiticSpread", hero: "AOIRO", rarity: "UNCOMMON", cost: 1, title: "PARASITIC SPREAD", paint: paintParasiticSpread },
  { key: "thorn_bulwark", id: "sr_sts:ThornBulwark", hero: "AOIRO", rarity: "UNCOMMON", cost: 1, title: "THORN BULWARK", paint: paintThornBulwark },
  { key: "star_devouring_bramble", id: "sr_sts:StarDevouringBramble", hero: "AOIRO", rarity: "RARE", cost: 2, title: "STAR-DEVOURING BRAMBLE", paint: paintStarDevouringBramble },
  // Ashen (8)
  { key: "ash_catalyst", id: "sr_sts:AshCatalyst", hero: "ASHEN", rarity: "COMMON", cost: 1, title: "ASH CATALYST", paint: paintAshCatalyst },
  { key: "storm_conduit", id: "sr_sts:StormConduit", hero: "ASHEN", rarity: "COMMON", cost: 1, title: "STORM CONDUIT", paint: paintStormConduit },
  { key: "mist_veil", id: "sr_sts:MistVeil", hero: "ASHEN", rarity: "UNCOMMON", cost: 1, title: "MIST VEIL", paint: paintMistVeil },
  { key: "cinder_mist_alchemy", id: "sr_sts:CinderMistAlchemy", hero: "ASHEN", rarity: "UNCOMMON", cost: 1, title: "CINDER-MIST ALCHEMY", paint: paintCinderMistAlchemy },
  { key: "tempest_arc", id: "sr_sts:TempestArc", hero: "ASHEN", rarity: "UNCOMMON", cost: 2, title: "TEMPEST ARC", paint: paintTempestArc },
  { key: "solar_cataclysm", id: "sr_sts:SolarCataclysm", hero: "ASHEN", rarity: "RARE", cost: 2, title: "SOLAR CATACLYSM", paint: paintSolarCataclysm },
  { key: "shattered_convergence", id: "sr_sts:ShatteredConvergence", hero: "ASHEN", rarity: "RARE", cost: 3, title: "SHATTERED CONVERGENCE", paint: paintShatteredConvergence },
  { key: "world_tree_sanctuary", id: "sr_sts:WorldTreeSanctuary", hero: "ASHEN", rarity: "RARE", cost: 2, title: "SHATTERED TREE SANCTUARY", paint: paintWorldTreeSanctuary },
];

export function renderCardPng(spec) {
  const c = new PainterCanvas(W, H);
  spec.paint(c);
  return c.toPng();
}
