import fs from "node:fs";
import path from "node:path";
import zlib from "node:zlib";
import { fileURLToPath } from "node:url";

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const ROOT = path.resolve(__dirname, "..");
const IMG_ROOT = path.join(ROOT, "mod/src/main/resources/srsts/images");

// Precomputed IEEE CRC-32 table for PNG chunk checksums.
const CRC_TABLE = new Uint32Array(256);
for (let n = 0; n < 256; n++) {
  let c = n;
  for (let k = 0; k < 8; k++) {
    c = (c & 1) ? (0xedb88320 ^ (c >>> 1)) : (c >>> 1);
  }
  CRC_TABLE[n] = c >>> 0;
}

function crc32(buf) {
  let c = 0xffffffff;
  for (let i = 0; i < buf.length; i++) {
    c = CRC_TABLE[(c ^ buf[i]) & 0xff] ^ (c >>> 8);
  }
  return (c ^ 0xffffffff) >>> 0;
}

function pngChunk(type, data) {
  const typeBuf = Buffer.from(type, "ascii");
  const lenBuf = Buffer.alloc(4);
  lenBuf.writeUInt32BE(data.length, 0);
  const body = Buffer.concat([typeBuf, data]);
  const crcBuf = Buffer.alloc(4);
  crcBuf.writeUInt32BE(crc32(body), 0);
  return Buffer.concat([lenBuf, body, crcBuf]);
}

function encodePng(width, height, rgba) {
  const sig = Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]);
  const ihdr = Buffer.alloc(13);
  ihdr.writeUInt32BE(width, 0);
  ihdr.writeUInt32BE(height, 4);
  ihdr[8] = 8; // bit depth
  ihdr[9] = 6; // RGBA
  ihdr[10] = 0; // compression
  ihdr[11] = 0; // filter
  ihdr[12] = 0; // interlace

  const stride = width * 4;
  const raw = Buffer.alloc((stride + 1) * height);
  for (let y = 0; y < height; y++) {
    const rowStart = y * (stride + 1);
    raw[rowStart] = 0; // filter type None
    rgba.copy(raw, rowStart + 1, y * stride, y * stride + stride);
  }
  const idat = zlib.deflateSync(raw, { level: 9 });
  return Buffer.concat([
    sig,
    pngChunk("IHDR", ihdr),
    pngChunk("IDAT", idat),
    pngChunk("IEND", Buffer.alloc(0)),
  ]);
}

class Canvas {
  constructor(width, height) {
    this.width = width;
    this.height = height;
    this.data = Buffer.alloc(width * height * 4);
  }

  blendPixel(x, y, r, g, b, a = 255) {
    const ix = Math.floor(x);
    const iy = Math.floor(y);
    if (ix < 0 || iy < 0 || ix >= this.width || iy >= this.height || a <= 0) {
      return;
    }
    const idx = (iy * this.width + ix) * 4;
    const sa = a / 255;
    const da = this.data[idx + 3] / 255;
    const oa = sa + da * (1 - sa);
    if (oa <= 0) {
      return;
    }
    this.data[idx] = Math.round((r * sa + this.data[idx] * da * (1 - sa)) / oa);
    this.data[idx + 1] = Math.round((g * sa + this.data[idx + 1] * da * (1 - sa)) / oa);
    this.data[idx + 2] = Math.round((b * sa + this.data[idx + 2] * da * (1 - sa)) / oa);
    this.data[idx + 3] = Math.round(oa * 255);
  }

  fillRect(x, y, w, h, color) {
    const [r, g, b, a = 255] = color;
    for (let py = y; py < y + h; py++) {
      for (let px = x; px < x + w; px++) {
        this.blendPixel(px, py, r, g, b, a);
      }
    }
  }

  fillGradientV(cTop, cBot) {
    for (let y = 0; y < this.height; y++) {
      const t = this.height > 1 ? y / (this.height - 1) : 0;
      const r = Math.round(cTop[0] + (cBot[0] - cTop[0]) * t);
      const g = Math.round(cTop[1] + (cBot[1] - cTop[1]) * t);
      const b = Math.round(cTop[2] + (cBot[2] - cTop[2]) * t);
      for (let x = 0; x < this.width; x++) {
        this.blendPixel(x, y, r, g, b, 255);
      }
    }
  }

  fillCircle(cx, cy, radius, color) {
    const [r, g, b, a = 255] = color;
    const r2 = radius * radius;
    const minY = Math.floor(cy - radius);
    const maxY = Math.ceil(cy + radius);
    const minX = Math.floor(cx - radius);
    const maxX = Math.ceil(cx + radius);
    for (let y = minY; y <= maxY; y++) {
      for (let x = minX; x <= maxX; x++) {
        const dx = x - cx;
        const dy = y - cy;
        if (dx * dx + dy * dy <= r2) {
          this.blendPixel(x, y, r, g, b, a);
        }
      }
    }
  }

  drawRing(cx, cy, outerR, innerR, color) {
    const [r, g, b, a = 255] = color;
    const o2 = outerR * outerR;
    const i2 = innerR * innerR;
    for (let y = Math.floor(cy - outerR); y <= Math.ceil(cy + outerR); y++) {
      for (let x = Math.floor(cx - outerR); x <= Math.ceil(cx + outerR); x++) {
        const d2 = (x - cx) * (x - cx) + (y - cy) * (y - cy);
        if (d2 <= o2 && d2 >= i2) {
          this.blendPixel(x, y, r, g, b, a);
        }
      }
    }
  }

  fillDiamond(cx, cy, rx, ry, color) {
    const [r, g, b, a = 255] = color;
    for (let y = Math.floor(cy - ry); y <= Math.ceil(cy + ry); y++) {
      for (let x = Math.floor(cx - rx); x <= Math.ceil(cx + rx); x++) {
        if (Math.abs(x - cx) / rx + Math.abs(y - cy) / ry <= 1) {
          this.blendPixel(x, y, r, g, b, a);
        }
      }
    }
  }

  drawLine(x0, y0, x1, y1, thickness, color) {
    const steps = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0), 1) * 2;
    const rad = thickness / 2;
    for (let i = 0; i <= steps; i++) {
      const t = i / steps;
      const x = x0 + (x1 - x0) * t;
      const y = y0 + (y1 - y0) * t;
      this.fillCircle(x, y, rad, color);
    }
  }

  makeOutline(dilate = 3) {
    const out = Buffer.alloc(this.width * this.height * 4);
    for (let y = 0; y < this.height; y++) {
      for (let x = 0; x < this.width; x++) {
        let maxA = 0;
        for (let dy = -dilate; dy <= dilate; dy++) {
          for (let dx = -dilate; dx <= dilate; dx++) {
            if (dx * dx + dy * dy > dilate * dilate) continue;
            const nx = x + dx;
            const ny = y + dy;
            if (nx >= 0 && ny >= 0 && nx < this.width && ny < this.height) {
              const a = this.data[(ny * this.width + nx) * 4 + 3];
              if (a > maxA) maxA = a;
            }
          }
        }
        if (maxA > 32) {
          const idx = (y * this.width + x) * 4;
          out[idx] = 255;
          out[idx + 1] = 255;
          out[idx + 2] = 255;
          out[idx + 3] = maxA;
        }
      }
    }
    return out;
  }
}

const PALETTE = {
  night: [18, 22, 34],
  slate: [44, 52, 70],
  gold: [236, 194, 102],
  ivory: [246, 240, 224],
  flame: [236, 86, 40],
  flameBright: [255, 196, 78],
  flameDark: [84, 24, 18],
  frost: [62, 174, 240],
  frostBright: [188, 238, 255],
  frostDark: [18, 42, 68],
  vine: [60, 174, 86],
  vineBright: [148, 224, 130],
  vineDark: [20, 48, 28],
  wall: [152, 156, 168],
  wallBright: [212, 216, 226],
  wallDark: [42, 46, 56],
  steam: [214, 226, 242],
  steamDark: [54, 68, 86],
  rift: [176, 128, 244],
  riftDark: [38, 24, 62],
};

function generateBadge() {
  const c = new Canvas(32, 32);
  c.fillCircle(16, 16, 15, [18, 22, 34, 255]);
  c.drawRing(16, 16, 14, 11, PALETTE.gold);
  c.fillDiamond(16, 16, 9, 9, PALETTE.frost);
  c.fillDiamond(16, 16, 6, 6, PALETTE.flame);
  c.fillDiamond(16, 16, 3, 3, PALETTE.ivory);
  return encodePng(32, 32, c.data);
}

function generateRelic(name) {
  const c = new Canvas(128, 128);
  if (name === "astrolabe_shard") {
    c.drawRing(64, 64, 46, 34, PALETTE.gold);
    c.drawRing(64, 64, 30, 22, [196, 146, 62]);
    c.drawLine(24, 64, 104, 64, 7, PALETTE.gold);
    c.drawLine(64, 22, 64, 106, 7, PALETTE.gold);
    c.fillDiamond(64, 64, 18, 24, PALETTE.frost);
    c.fillDiamond(64, 64, 10, 14, PALETTE.ivory);
  } else if (name === "cinder_lens") {
    c.drawRing(64, 64, 44, 32, PALETTE.gold);
    c.fillCircle(64, 64, 33, PALETTE.flameDark);
    c.fillCircle(64, 64, 27, PALETTE.flame);
    c.fillDiamond(64, 60, 16, 22, PALETTE.flameBright);
    c.fillCircle(54, 52, 8, [255, 244, 220, 180]);
  } else if (name === "glacial_core") {
    c.fillDiamond(64, 64, 38, 48, PALETTE.frostDark);
    c.fillDiamond(64, 64, 32, 42, PALETTE.frost);
    c.fillDiamond(64, 64, 20, 28, PALETTE.frostBright);
    c.drawLine(34, 64, 94, 64, 6, PALETTE.ivory);
    c.drawLine(64, 24, 64, 104, 6, PALETTE.ivory);
  } else if (name === "shattered_seed") {
    c.fillCircle(64, 70, 34, PALETTE.vineDark);
    c.fillDiamond(64, 62, 26, 40, PALETTE.vine);
    c.fillDiamond(64, 62, 16, 26, PALETTE.vineBright);
    c.drawRing(64, 62, 44, 39, PALETTE.rift);
    c.fillDiamond(64, 40, 12, 12, PALETTE.gold);
  }
  return {
    sprite: encodePng(128, 128, c.data),
    outline: encodePng(128, 128, c.makeOutline(3)),
  };
}

const CARD_SPECS = [
  { key: "spark_strike", motif: "flame", variant: 1 },
  { key: "frost_ward", motif: "frost", variant: 1 },
  { key: "rift_shove", motif: "rift", variant: 1 },
  { key: "thorn_sprout", motif: "vine", variant: 1 },
  { key: "cinder_sweep", motif: "flame", variant: 2 },
  { key: "glacial_lance", motif: "frost", variant: 2 },
  { key: "stone_bulwark", motif: "wall", variant: 1 },
  { key: "gale_pulse_left", motif: "rift", variant: 2 },
  { key: "briar_snare", motif: "vine", variant: 2 },
  { key: "wildfire_arc", motif: "flame", variant: 3 },
  { key: "mist_veil", motif: "steam", variant: 1 },
  { key: "rift_ram", motif: "wall", variant: 2 },
  { key: "shatter_spike", motif: "frost", variant: 3 },
  { key: "solar_cataclysm", motif: "solar", variant: 1 },
  { key: "permafrost_core", motif: "frost", variant: 4 },
  { key: "shattered_convergence", motif: "convergence", variant: 1 },
];

function drawStripBase(c, leftCol, midCol, rightCol) {
  c.fillRect(14, 146, 68, 22, leftCol);
  c.fillRect(91, 146, 68, 22, midCol);
  c.fillRect(168, 146, 68, 22, rightCol);
  c.fillRect(14, 144, 222, 3, PALETTE.gold);
}

function generateCard(spec) {
  const W = 250;
  const H = 190;
  const c = new Canvas(W, H);

  if (spec.motif === "flame") {
    c.fillGradientV(PALETTE.flameDark, [28, 14, 18]);
    drawStripBase(c, PALETTE.flame, PALETTE.flameBright, PALETTE.flame);
    if (spec.variant === 1) {
      c.drawLine(45, 130, 200, 38, 14, PALETTE.flame);
      c.drawLine(45, 130, 200, 38, 6, PALETTE.flameBright);
      c.fillDiamond(125, 84, 24, 24, PALETTE.ivory);
    } else if (spec.variant === 2) {
      c.drawLine(28, 118, 222, 74, 20, PALETTE.flame);
      c.drawLine(34, 108, 218, 66, 8, PALETTE.flameBright);
      c.fillCircle(80, 96, 18, PALETTE.flameBright);
      c.fillCircle(170, 74, 18, PALETTE.flameBright);
    } else {
      for (let i = 0; i < 3; i++) {
        const cx = 62 + i * 63;
        c.fillDiamond(cx, 88 - (i === 1 ? 18 : 0), 26, 48, PALETTE.flame);
        c.fillDiamond(cx, 94 - (i === 1 ? 18 : 0), 14, 26, PALETTE.flameBright);
      }
    }
  } else if (spec.motif === "frost") {
    c.fillGradientV(PALETTE.frostDark, [14, 24, 38]);
    drawStripBase(c, PALETTE.frost, PALETTE.frostBright, PALETTE.frost);
    if (spec.variant === 1) {
      c.drawRing(125, 84, 48, 36, PALETTE.frostBright);
      c.fillDiamond(125, 84, 28, 36, PALETTE.frost);
      c.fillDiamond(125, 84, 14, 20, PALETTE.ivory);
    } else if (spec.variant === 2) {
      c.drawLine(32, 128, 218, 42, 16, PALETTE.frost);
      c.drawLine(32, 128, 218, 42, 6, PALETTE.ivory);
      c.fillDiamond(206, 48, 18, 18, PALETTE.frostBright);
    } else if (spec.variant === 3) {
      c.fillDiamond(125, 84, 22, 54, PALETTE.frostBright);
      c.drawLine(82, 48, 114, 78, 8, PALETTE.frost);
      c.drawLine(168, 52, 136, 82, 8, PALETTE.frost);
      c.drawLine(88, 122, 116, 98, 7, PALETTE.ivory);
    } else {
      c.drawRing(125, 84, 54, 44, PALETTE.frost);
      c.drawRing(125, 84, 34, 26, PALETTE.frostBright);
      c.fillCircle(125, 84, 16, PALETTE.ivory);
    }
  } else if (spec.motif === "vine") {
    c.fillGradientV(PALETTE.vineDark, [14, 24, 18]);
    drawStripBase(c, PALETTE.vine, PALETTE.vineBright, PALETTE.vine);
    if (spec.variant === 1) {
      c.drawLine(125, 142, 125, 42, 10, PALETTE.vine);
      c.fillDiamond(92, 92, 26, 16, PALETTE.vineBright);
      c.fillDiamond(158, 74, 26, 16, PALETTE.vineBright);
      c.fillDiamond(125, 42, 18, 22, PALETTE.gold);
    } else {
      c.drawLine(34, 126, 216, 56, 12, PALETTE.vine);
      c.drawLine(34, 58, 216, 124, 12, PALETTE.vineBright);
      c.fillDiamond(125, 90, 22, 22, PALETTE.vineDark);
      c.drawRing(125, 90, 28, 20, PALETTE.gold);
    }
  } else if (spec.motif === "wall") {
    c.fillGradientV(PALETTE.wallDark, [22, 26, 34]);
    drawStripBase(c, PALETTE.slate, PALETTE.wall, PALETTE.wallBright);
    if (spec.variant === 1) {
      c.fillRect(72, 34, 106, 108, PALETTE.wall);
      c.fillRect(76, 38, 98, 20, PALETTE.wallBright);
      c.fillRect(76, 68, 46, 22, PALETTE.slate);
      c.fillRect(128, 68, 46, 22, PALETTE.wallBright);
      c.fillRect(76, 100, 98, 24, PALETTE.slate);
    } else {
      c.fillRect(156, 28, 56, 114, PALETTE.wallBright);
      c.drawLine(32, 86, 152, 86, 16, PALETTE.rift);
      c.fillDiamond(152, 86, 20, 32, PALETTE.gold);
    }
  } else if (spec.motif === "rift") {
    c.fillGradientV(PALETTE.riftDark, [18, 14, 30]);
    drawStripBase(c, PALETTE.rift, PALETTE.slate, PALETTE.rift);
    const dir = spec.variant === 1 ? 1 : -1;
    const xStart = dir > 0 ? 44 : 206;
    const xEnd = dir > 0 ? 196 : 54;
    c.drawLine(xStart, 82, xEnd, 82, 16, PALETTE.rift);
    c.drawLine(xEnd, 82, xEnd - dir * 34, 52, 14, PALETTE.ivory);
    c.drawLine(xEnd, 82, xEnd - dir * 34, 112, 14, PALETTE.ivory);
    c.drawRing(125, 82, 42, 36, PALETTE.gold);
  } else if (spec.motif === "steam") {
    c.fillGradientV(PALETTE.steamDark, [28, 36, 48]);
    drawStripBase(c, PALETTE.flame, PALETTE.steam, PALETTE.frost);
    c.fillCircle(94, 92, 34, [214, 226, 242, 220]);
    c.fillCircle(130, 74, 42, [238, 244, 252, 235]);
    c.fillCircle(166, 94, 32, [202, 218, 236, 220]);
    c.fillDiamond(125, 86, 18, 18, PALETTE.frost);
  } else if (spec.motif === "solar") {
    c.fillGradientV([92, 24, 14], [24, 38, 22]);
    drawStripBase(c, PALETTE.flame, PALETTE.gold, PALETTE.vine);
    c.fillCircle(125, 80, 44, PALETTE.flame);
    c.fillCircle(125, 80, 30, PALETTE.flameBright);
    c.fillDiamond(125, 80, 18, 18, PALETTE.ivory);
    for (let i = 0; i < 8; i++) {
      const a = (i * Math.PI) / 4;
      c.drawLine(
        125 + Math.cos(a) * 38,
        80 + Math.sin(a) * 38,
        125 + Math.cos(a) * 62,
        80 + Math.sin(a) * 62,
        6,
        PALETTE.gold
      );
    }
  } else {
    // convergence
    c.fillGradientV(PALETTE.night, [42, 28, 56]);
    drawStripBase(c, PALETTE.frost, PALETTE.flame, PALETTE.wallBright);
    c.drawRing(125, 80, 56, 48, PALETTE.gold);
    c.fillDiamond(82, 80, 22, 34, PALETTE.frost);
    c.fillDiamond(125, 80, 26, 42, PALETTE.flame);
    c.fillRect(162, 48, 30, 66, PALETTE.wallBright);
    c.fillDiamond(125, 80, 12, 18, PALETTE.ivory);
  }

  // Ornate border frame around card illustration.
  c.fillRect(0, 0, W, 6, PALETTE.gold);
  c.fillRect(0, H - 6, W, 6, PALETTE.gold);
  c.fillRect(0, 0, 6, H, PALETTE.gold);
  c.fillRect(W - 6, 0, 6, H, PALETTE.gold);
  return encodePng(W, H, c.data);
}

export function buildAllAssets() {
  const assets = new Map();
  assets.set(path.join(IMG_ROOT, "badge.png"), generateBadge());

  const relicKeys = ["astrolabe_shard", "cinder_lens", "glacial_core", "shattered_seed"];
  for (const key of relicKeys) {
    const { sprite, outline } = generateRelic(key);
    assets.set(path.join(IMG_ROOT, "relics", `${key}.png`), sprite);
    assets.set(path.join(IMG_ROOT, "relics/outline", `${key}.png`), outline);
  }

  for (const spec of CARD_SPECS) {
    assets.set(path.join(IMG_ROOT, "cards", `${spec.key}.png`), generateCard(spec));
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
    console.log(`Generated ${assets.size} deterministic PNG assets.`);
  }
}

const isEntry = process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url);
if (isEntry) {
  main();
}
