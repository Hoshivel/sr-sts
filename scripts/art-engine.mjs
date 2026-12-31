import zlib from "node:zlib";

// Precomputed IEEE CRC-32 table for deterministic PNG encoding.
const CRC_TABLE = new Uint32Array(256);
for (let n = 0; n < 256; n++) {
  let c = n;
  for (let k = 0; k < 8; k++) {
    c = (c & 1) ? (0xedb88320 ^ (c >>> 1)) : (c >>> 1);
  }
  CRC_TABLE[n] = c >>> 0;
}

export function crc32(buf) {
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

export function encodePng(width, height, rgba) {
  const sig = Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]);
  const ihdr = Buffer.alloc(13);
  ihdr.writeUInt32BE(width, 0);
  ihdr.writeUInt32BE(height, 4);
  ihdr[8] = 8; // bit depth
  ihdr[9] = 6; // RGBA
  ihdr[10] = 0;
  ihdr[11] = 0;
  ihdr[12] = 0;

  const stride = width * 4;
  const raw = Buffer.alloc((stride + 1) * height);
  for (let y = 0; y < height; y++) {
    const rowStart = y * (stride + 1);
    raw[rowStart] = 0;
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

export function decodePng(buf) {
  const width = buf.readUInt32BE(16);
  const height = buf.readUInt32BE(20);
  const idatParts = [];
  let offset = 8;
  while (offset < buf.length) {
    const len = buf.readUInt32BE(offset);
    const type = buf.subarray(offset + 4, offset + 8).toString("ascii");
    if (type === "IDAT") {
      idatParts.push(buf.subarray(offset + 8, offset + 8 + len));
    } else if (type === "IEND") {
      break;
    }
    offset += 12 + len;
  }
  const raw = zlib.inflateSync(Buffer.concat(idatParts));
  const stride = width * 4;
  const rgba = Buffer.alloc(width * height * 4);
  for (let y = 0; y < height; y++) {
    const filter = raw[y * (stride + 1)];
    if (filter !== 0) {
      throw new Error(`Unsupported PNG filter ${filter}`);
    }
    raw.copy(rgba, y * stride, y * (stride + 1) + 1, (y + 1) * (stride + 1));
  }
  return { width, height, data: rgba };
}

// Deterministic Mulberry32 PRNG.
export function createRng(seed) {
  let a = seed >>> 0;
  return function rng() {
    a |= 0;
    a = (a + 0x6d2b79f5) | 0;
    let t = Math.imul(a ^ (a >>> 15), 1 | a);
    t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t;
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
  };
}

// 4x4 ordered Bayer dithering matrix normalized to [-0.5, 0.5].
const BAYER_4X4 = [
  0 / 16 - 0.5, 8 / 16 - 0.5, 2 / 16 - 0.5, 10 / 16 - 0.5,
  12 / 16 - 0.5, 4 / 16 - 0.5, 14 / 16 - 0.5, 6 / 16 - 0.5,
  3 / 16 - 0.5, 11 / 16 - 0.5, 1 / 16 - 0.5, 9 / 16 - 0.5,
  15 / 16 - 0.5, 7 / 16 - 0.5, 13 / 16 - 0.5, 5 / 16 - 0.5,
];

export function bayerAt(x, y) {
  return BAYER_4X4[((y & 3) << 2) | (x & 3)];
}

// Fast deterministic 2D integer hash value noise.
function hash2i(ix, iy, seed) {
  let h = Math.imul(ix, 374761393) + Math.imul(iy, 668265263) + Math.imul(seed, 1442695041);
  h = (h ^ (h >>> 13)) | 0;
  h = Math.imul(h, 1274126177);
  return ((h ^ (h >>> 16)) >>> 0) / 4294967295;
}

export function noise2D(x, y, seed = 1) {
  const ix = Math.floor(x);
  const iy = Math.floor(y);
  const fx = x - ix;
  const fy = y - iy;
  const ux = fx * fx * (3 - 2 * fx);
  const uy = fy * fy * (3 - 2 * fy);
  const a = hash2i(ix, iy, seed);
  const b = hash2i(ix + 1, iy, seed);
  const c = hash2i(ix, iy + 1, seed);
  const d = hash2i(ix + 1, iy + 1, seed);
  return a + (b - a) * ux + (c - a) * uy + (a - b - c + d) * ux * uy;
}

export function fbm2D(x, y, seed = 1, octaves = 3) {
  let val = 0;
  let amp = 0.5;
  let freq = 1;
  let norm = 0;
  for (let o = 0; o < octaves; o++) {
    val += noise2D(x * freq, y * freq, seed + o * 101) * amp;
    norm += amp;
    amp *= 0.5;
    freq *= 2.02;
  }
  return val / norm;
}

export function clamp(v, lo, hi) {
  return v < lo ? lo : v > hi ? hi : v;
}

export function lerp(a, b, t) {
  return a + (b - a) * t;
}

export function lerpColor(c1, c2, t) {
  const ct = clamp(t, 0, 1);
  return [
    Math.round(c1[0] + (c2[0] - c1[0]) * ct),
    Math.round(c1[1] + (c2[1] - c1[1]) * ct),
    Math.round(c1[2] + (c2[2] - c1[2]) * ct),
    Math.round((c1[3] ?? 255) + ((c2[3] ?? 255) - (c1[3] ?? 255)) * ct),
  ];
}

export function sampleRamp(stops, t) {
  const ct = clamp(t, 0, 1);
  const scaled = ct * (stops.length - 1);
  const idx = Math.min(stops.length - 2, Math.floor(scaled));
  return lerpColor(stops[idx], stops[idx + 1], scaled - idx);
}

/**
 * High-craft painterly pixel-art raster buffer supporting layered compositing,
 * additive volumetric glow, Bayer-dithered multi-stop atmospheric skies,
 * directional shaded polygons, tapered splines, crisp dark outlines, and rim highlights.
 */
export class PainterCanvas {
  constructor(width, height) {
    this.width = width;
    this.height = height;
    this.data = Buffer.alloc(width * height * 4);
  }

  setPixel(x, y, r, g, b, a = 255) {
    const ix = x | 0;
    const iy = y | 0;
    if (ix < 0 || iy < 0 || ix >= this.width || iy >= this.height) return;
    const idx = (iy * this.width + ix) * 4;
    this.data[idx] = clamp(r | 0, 0, 255);
    this.data[idx + 1] = clamp(g | 0, 0, 255);
    this.data[idx + 2] = clamp(b | 0, 0, 255);
    this.data[idx + 3] = clamp(a | 0, 0, 255);
  }

  blendPixel(x, y, r, g, b, a = 255) {
    const ix = Math.floor(x);
    const iy = Math.floor(y);
    if (ix < 0 || iy < 0 || ix >= this.width || iy >= this.height || a <= 0) return;
    const idx = (iy * this.width + ix) * 4;
    if (a >= 255) {
      this.data[idx] = clamp(Math.round(r), 0, 255);
      this.data[idx + 1] = clamp(Math.round(g), 0, 255);
      this.data[idx + 2] = clamp(Math.round(b), 0, 255);
      this.data[idx + 3] = 255;
      return;
    }
    const sa = a / 255;
    const da = this.data[idx + 3] / 255;
    const oa = sa + da * (1 - sa);
    if (oa <= 0) return;
    this.data[idx] = clamp(Math.round((r * sa + this.data[idx] * da * (1 - sa)) / oa), 0, 255);
    this.data[idx + 1] = clamp(Math.round((g * sa + this.data[idx + 1] * da * (1 - sa)) / oa), 0, 255);
    this.data[idx + 2] = clamp(Math.round((b * sa + this.data[idx + 2] * da * (1 - sa)) / oa), 0, 255);
    this.data[idx + 3] = clamp(Math.round(oa * 255), 0, 255);
  }

  addPixel(x, y, r, g, b, strength = 1) {
    const ix = Math.floor(x);
    const iy = Math.floor(y);
    if (ix < 0 || iy < 0 || ix >= this.width || iy >= this.height || strength <= 0) return;
    const idx = (iy * this.width + ix) * 4;
    this.data[idx] = clamp(Math.round(this.data[idx] + r * strength), 0, 255);
    this.data[idx + 1] = clamp(Math.round(this.data[idx + 1] + g * strength), 0, 255);
    this.data[idx + 2] = clamp(Math.round(this.data[idx + 2] + b * strength), 0, 255);
    if (this.data[idx + 3] < 255) {
      this.data[idx + 3] = clamp(Math.round(this.data[idx + 3] + 255 * strength), 0, 255);
    }
  }

  // Multi-stop atmospheric sky with fBm painterly clouds and 4x4 Bayer dithering.
  fillAtmosphericSky(stops, seed = 1, cloudColor = null, cloudStrength = 0.28, dither = 0.045) {
    const { width, height } = this;
    for (let y = 0; y < height; y++) {
      const ty = height > 1 ? y / (height - 1) : 0;
      for (let x = 0; x < width; x++) {
        const b = bayerAt(x, y) * dither;
        const n = fbm2D(x * 0.022, y * 0.032, seed, 3);
        const col = sampleRamp(stops, ty + (n - 0.5) * 0.14 + b);
        let r = col[0];
        let g = col[1];
        let bl = col[2];
        if (cloudColor && ty < 0.78) {
          const cn = fbm2D(x * 0.018 + 11.3, y * 0.045 + 3.1, seed + 55, 3);
          const mask = clamp((cn - 0.44) * 2.4, 0, 1) * (1 - ty * 0.9) * cloudStrength;
          r = lerp(r, cloudColor[0], mask);
          g = lerp(g, cloudColor[1], mask);
          bl = lerp(bl, cloudColor[2], mask);
        }
        this.setPixel(x, y, r, g, bl, 255);
      }
    }
  }

  // Soft additive/screen volumetric radial glow (sun, moon, elemental core, aura).
  drawRadialGlow(cx, cy, radius, color, intensity = 0.85, power = 2.0) {
    const minX = Math.max(0, Math.floor(cx - radius));
    const maxX = Math.min(this.width - 1, Math.ceil(cx + radius));
    const minY = Math.max(0, Math.floor(cy - radius));
    const maxY = Math.min(this.height - 1, Math.ceil(cy + radius));
    const invR = 1 / Math.max(1, radius);
    for (let y = minY; y <= maxY; y++) {
      const dy = (y - cy) * invR;
      for (let x = minX; x <= maxX; x++) {
        const dx = (x - cx) * invR;
        const d2 = dx * dx + dy * dy;
        if (d2 >= 1) continue;
        const falloff = Math.pow(1 - Math.sqrt(d2), power) * intensity;
        this.addPixel(x, y, color[0], color[1], color[2], falloff);
      }
    }
  }

  // Volumetric angled light shafts / god rays.
  drawGodRays(ox, oy, count, length, spreadMin, spreadMax, color, intensity = 0.22, seed = 7) {
    const rng = createRng(seed);
    for (let i = 0; i < count; i++) {
      const a = lerp(spreadMin, spreadMax, (i + rng() * 0.6) / count);
      const w = 0.04 + rng() * 0.07;
      const dx = Math.cos(a);
      const dy = Math.sin(a);
      const px = -dy;
      const py = dx;
      const steps = Math.ceil(length);
      for (let s = 4; s < steps; s += 1) {
        const t = s / steps;
        const halfW = s * w;
        const cx = ox + dx * s;
        const cy = oy + dy * s;
        const alpha = (1 - t) * (1 - t) * intensity;
        const span = Math.ceil(halfW);
        for (let k = -span; k <= span; k++) {
          const edge = 1 - Math.abs(k) / Math.max(1, halfW);
          if (edge <= 0) continue;
          this.addPixel(cx + px * k, cy + py * k, color[0], color[1], color[2], alpha * edge);
        }
      }
    }
  }

  // Distant jagged mountain / canyon silhouette ridge with atmospheric haze & rim light.
  drawMountainRange(baseY, amp, freq, seed, darkCol, rimCol, rimGlow = 0.55) {
    const { width, height } = this;
    for (let x = 0; x < width; x++) {
      const h1 = fbm2D(x * freq, seed * 0.37, seed, 3);
      const peak = Math.abs(h1 - 0.5) * 2;
      const ridgeY = Math.round(baseY - (0.35 + peak * 0.85) * amp);
      for (let y = Math.max(0, ridgeY); y < height; y++) {
        const depth = (y - ridgeY) / Math.max(1, height - ridgeY);
        const tex = fbm2D(x * 0.08, y * 0.08, seed + 19, 2);
        let r = darkCol[0] * (0.86 + tex * 0.28);
        let g = darkCol[1] * (0.86 + tex * 0.28);
        let b = darkCol[2] * (0.86 + tex * 0.28);
        if (y - ridgeY <= 2) {
          const rim = (1 - (y - ridgeY) / 3) * rimGlow;
          r = lerp(r, rimCol[0], rim);
          g = lerp(g, rimCol[1], rim);
          b = lerp(b, rimCol[2], rim);
        } else {
          r = lerp(r, darkCol[0] * 0.65, depth * 0.5);
          g = lerp(g, darkCol[1] * 0.65, depth * 0.5);
          b = lerp(b, darkCol[2] * 0.65, depth * 0.5);
        }
        this.blendPixel(x, y, r, g, b, 255);
      }
    }
  }

  // Painterly textured terrain horizon floor with optional cracks/veins/snow/embers.
  drawGroundHorizon(horizonY, topCol, botCol, accentCol, seed = 3, veinThreshold = 0.66) {
    const { width, height } = this;
    for (let y = Math.max(0, Math.floor(horizonY)); y < height; y++) {
      const t = (y - horizonY) / Math.max(1, height - horizonY);
      const persp = 0.04 + (1 - t) * 0.14;
      for (let x = 0; x < width; x++) {
        const n = fbm2D(x * persp, y * 0.12, seed, 3);
        const d = bayerAt(x, y) * 0.05;
        let c = lerpColor(topCol, botCol, clamp(t + (n - 0.5) * 0.25 + d, 0, 1));
        if (accentCol && n > veinThreshold) {
          const k = clamp((n - veinThreshold) * 4.2, 0, 0.85);
          c = lerpColor(c, accentCol, k);
        }
        this.blendPixel(x, y, c[0], c[1], c[2], 255);
      }
    }
  }

  // Scanline polygon fill with directional lighting, fBm surface texture, and optional rim.
  fillPolyShaded(points, lightCol, midCol, darkCol, opts = {}) {
    if (!points || points.length < 3) return;
    let minY = this.height - 1;
    let maxY = 0;
    let minX = this.width - 1;
    let maxX = 0;
    for (const [px, py] of points) {
      if (py < minY) minY = py;
      if (py > maxY) maxY = py;
      if (px < minX) minX = px;
      if (px > maxX) maxX = px;
    }
    const y0 = Math.max(0, Math.floor(minY));
    const y1 = Math.min(this.height - 1, Math.ceil(maxY));
    const spanX = Math.max(1, maxX - minX);
    const spanY = Math.max(1, maxY - minY);
    const lightDx = opts.lightDx ?? -0.65;
    const lightDy = opts.lightDy ?? -0.75;
    const alpha = opts.alpha ?? 255;
    const noiseSeed = opts.seed ?? 17;
    const noiseAmt = opts.noiseAmt ?? 0.14;
    const ditherAmt = opts.dither ?? 0.05;

    for (let y = y0; y <= y1; y++) {
      const scanY = y + 0.5;
      const xs = [];
      for (let i = 0, j = points.length - 1; i < points.length; j = i++) {
        const [x1, py1] = points[i];
        const [x2, py2] = points[j];
        if ((py1 <= scanY && py2 > scanY) || (py2 <= scanY && py1 > scanY)) {
          xs.push(x1 + ((scanY - py1) / (py2 - py1)) * (x2 - x1));
        }
      }
      xs.sort((a, b) => a - b);
      for (let k = 0; k + 1 < xs.length; k += 2) {
        const sx = Math.max(0, Math.floor(xs[k]));
        const ex = Math.min(this.width - 1, Math.ceil(xs[k + 1]));
        for (let x = sx; x <= ex; x++) {
          const nx = ((x - minX) / spanX) * 2 - 1;
          const ny = ((y - minY) / spanY) * 2 - 1;
          let lit = 0.5 + (nx * lightDx + ny * lightDy) * 0.48;
          if (noiseAmt > 0) {
            lit += (fbm2D(x * 0.11, y * 0.11, noiseSeed, 2) - 0.5) * noiseAmt;
          }
          lit += bayerAt(x, y) * ditherAmt;
          const col = lit > 0.55
            ? lerpColor(midCol, lightCol, (lit - 0.55) / 0.45)
            : lerpColor(darkCol, midCol, clamp(lit / 0.55, 0, 1));
          this.blendPixel(x, y, col[0], col[1], col[2], alpha);
        }
      }
    }
  }

  // Shaded organic sphere / gem / orb (directional specular + shadow, NEVER flat circle!).
  fillShadedOrb(cx, cy, radius, hiCol, midCol, darkCol, rimCol = null, alpha = 255) {
    const minX = Math.max(0, Math.floor(cx - radius - 1));
    const maxX = Math.min(this.width - 1, Math.ceil(cx + radius + 1));
    const minY = Math.max(0, Math.floor(cy - radius - 1));
    const maxY = Math.min(this.height - 1, Math.ceil(cy + radius + 1));
    const invR = 1 / Math.max(1, radius);
    for (let y = minY; y <= maxY; y++) {
      const ny = (y - cy) * invR;
      for (let x = minX; x <= maxX; x++) {
        const nx = (x - cx) * invR;
        const r2 = nx * nx + ny * ny;
        if (r2 > 1) continue;
        const nz = Math.sqrt(Math.max(0, 1 - r2));
        // Key light from top-left (-0.52, -0.58, 0.63)
        const ndl = clamp(nx * -0.52 + ny * -0.58 + nz * 0.63, 0, 1);
        const spec = Math.pow(clamp(nx * -0.45 + ny * -0.52 + nz * 0.72, 0, 1), 12);
        const d = bayerAt(x, y) * 0.04;
        let col = ndl > 0.52
          ? lerpColor(midCol, hiCol, (ndl - 0.52) / 0.48 + d)
          : lerpColor(darkCol, midCol, clamp(ndl / 0.52 + d, 0, 1));
        if (rimCol && nz < 0.42) {
          const rim = Math.pow(1 - nz / 0.42, 2) * 0.75;
          col = lerpColor(col, rimCol, rim);
        }
        if (spec > 0.15) {
          col = lerpColor(col, [255, 252, 245], clamp(spec * 0.9, 0, 0.92));
        }
        this.blendPixel(x, y, col[0], col[1], col[2], alpha);
      }
    }
  }

  // Tapered quadratic Bezier brush ribbon (flames, vines, sword arcs, scarves, lightning).
  drawTaperedBezier(p0, p1, p2, wStart, wMid, wEnd, colStart, colEnd, opts = {}) {
    const dist = Math.hypot(p1[0] - p0[0], p1[1] - p0[1]) + Math.hypot(p2[0] - p1[0], p2[1] - p1[1]);
    const steps = Math.max(24, Math.ceil(dist * 2.2));
    const additive = opts.additive ?? false;
    const jitter = opts.jitter ?? 0;
    const seed = opts.seed ?? 31;
    const rng = createRng(seed);
    const alpha = opts.alpha ?? 255;

    for (let i = 0; i <= steps; i++) {
      const t = i / steps;
      const omt = 1 - t;
      let bx = omt * omt * p0[0] + 2 * omt * t * p1[0] + t * t * p2[0];
      let by = omt * omt * p0[1] + 2 * omt * t * p1[1] + t * t * p2[1];
      if (jitter > 0) {
        bx += (rng() - 0.5) * jitter;
        by += (rng() - 0.5) * jitter;
      }
      const rad = t < 0.5
        ? lerp(wStart, wMid, t * 2)
        : lerp(wMid, wEnd, (t - 0.5) * 2);
      const col = lerpColor(colStart, colEnd, t);
      const r2 = Math.max(0.5, rad) * Math.max(0.5, rad);
      const minX = Math.floor(bx - rad);
      const maxX = Math.ceil(bx + rad);
      const minY = Math.floor(by - rad);
      const maxY = Math.ceil(by + rad);
      for (let y = minY; y <= maxY; y++) {
        for (let x = minX; x <= maxX; x++) {
          const d2 = (x - bx) * (x - bx) + (y - by) * (y - by);
          if (d2 <= r2) {
            if (additive) {
              const s = (1 - Math.sqrt(d2) / Math.max(0.5, rad)) * (alpha / 255);
              this.addPixel(x, y, col[0], col[1], col[2], s);
            } else {
              this.blendPixel(x, y, col[0], col[1], col[2], alpha);
            }
          }
        }
      }
    }
  }

  // Organic multi-layered flame plume displaced by fBm turbulence with soft tapered base.
  drawFlamePlume(cx, baseY, width, height, seed, palette = null) {
    const outer = palette?.outer ?? [172, 34, 18];
    const mid = palette?.mid ?? [242, 102, 26];
    const core = palette?.core ?? [255, 212, 84];
    const hot = palette?.hot ?? [255, 250, 224];
    const minY = Math.max(0, Math.floor(baseY - height));
    const maxY = Math.min(this.height - 1, Math.floor(baseY));
    const minX = Math.max(0, Math.floor(cx - width));
    const maxX = Math.min(this.width - 1, Math.ceil(cx + width));
    for (let y = minY; y <= maxY; y++) {
      const ty = clamp((baseY - y) / Math.max(1, height), 0, 1);
      // Smoothly feather flame base to transparent so no dark edge appears on bright ground.
      const baseFade = clamp(ty * 5.5, 0, 1);
      if (baseFade <= 0.02) continue;
      const sway = (fbm2D(ty * 2.5, seed * 0.17, seed, 2) - 0.5) * width * 0.78 * ty;
      const halfW = width * 0.52 * Math.pow(1 - ty, 0.78) * (0.72 + 0.52 * Math.sin(ty * Math.PI)) * (0.35 + 0.65 * baseFade);
      if (halfW <= 0.6) continue;
      for (let x = minX; x <= maxX; x++) {
        const dx = Math.abs(x - (cx + sway));
        const turb = (fbm2D(x * 0.095, y * 0.07, seed + 13, 3) - 0.48) * halfW * 1.15;
        const dist = (dx + turb) / Math.max(0.8, halfW);
        if (dist >= 1.0) continue;
        const heat = clamp(1 - dist, 0, 1) * (1 - ty * 0.45);
        let col;
        if (heat > 0.72) col = lerpColor(core, hot, (heat - 0.72) / 0.28);
        else if (heat > 0.42) col = lerpColor(mid, core, (heat - 0.42) / 0.30);
        else col = lerpColor(outer, mid, heat / 0.42);
        const alpha = clamp(Math.round((1 - dist) * 290 * baseFade), 0, 255);
        this.blendPixel(x, y, col[0], col[1], col[2], alpha);
      }
    }
  }

  // Organic lush painterly tree canopy using fBm foliage clusters & speckled inner luminescence.
  drawTreeCanopy(cx, cy, rx, ry, seed, hiCol, midCol, darkCol, glowCol = null) {
    const minX = Math.max(0, Math.floor(cx - rx * 1.35));
    const maxX = Math.min(this.width - 1, Math.ceil(cx + rx * 1.35));
    const minY = Math.max(0, Math.floor(cy - ry * 1.35));
    const maxY = Math.min(this.height - 1, Math.ceil(cy + ry * 1.35));
    for (let y = minY; y <= maxY; y++) {
      const dy = (y - cy) / Math.max(1, ry);
      for (let x = minX; x <= maxX; x++) {
        const dx = (x - cx) / Math.max(1, rx);
        const macro = fbm2D(x * 0.045, y * 0.055, seed, 3);
        const leafTex = fbm2D(x * 0.19, y * 0.19, seed + 41, 2);
        const shape = Math.hypot(dx * 0.92, dy * 1.08) - (macro - 0.5) * 0.65 - (leafTex - 0.5) * 0.24;
        if (shape > 0.92) continue;
        // Directional canopy shading: sunlit upper-left crown, deep shadowed underside.
        const lit = clamp(0.55 - dy * 0.44 - dx * 0.18 + (leafTex - 0.5) * 0.48 + bayerAt(x, y) * 0.06, 0, 1);
        let col = lit > 0.56
          ? lerpColor(midCol, hiCol, (lit - 0.56) / 0.44)
          : lerpColor(darkCol, midCol, lit / 0.56);
        if (glowCol && leafTex > 0.72 && shape < 0.75) {
          col = lerpColor(col, glowCol, clamp((leafTex - 0.72) * 3.2, 0, 0.85));
        }
        const edgeAlpha = shape > 0.82 ? Math.round((0.92 - shape) / 0.10 * 255) : 255;
        this.blendPixel(x, y, col[0], col[1], col[2], clamp(edgeAlpha, 0, 255));
      }
    }
  }

  // Translucent silky wind/aurora/solar-flare wisp ribbon (never thick opaque bars).
  drawWispRibbon(p0, p1, p2, wStart, wMid, wEnd, colStart, colEnd, intensity = 0.35) {
    const dist = Math.hypot(p1[0] - p0[0], p1[1] - p0[1]) + Math.hypot(p2[0] - p1[0], p2[1] - p1[1]);
    const steps = Math.max(32, Math.ceil(dist * 2.0));
    for (let i = 0; i <= steps; i++) {
      const t = i / steps;
      const omt = 1 - t;
      const bx = omt * omt * p0[0] + 2 * omt * t * p1[0] + t * t * p2[0];
      const by = omt * omt * p0[1] + 2 * omt * t * p1[1] + t * t * p2[1];
      const env = Math.sin(t * Math.PI);
      const rad = Math.max(1.0, (t < 0.5 ? lerp(wStart, wMid, t * 2) : lerp(wMid, wEnd, (t - 0.5) * 2)));
      const col = lerpColor(colStart, colEnd, t);
      const span = Math.ceil(rad);
      for (let dy = -span; dy <= span; dy++) {
        for (let dx = -span; dx <= span; dx++) {
          const d = Math.hypot(dx, dy);
          if (d >= rad) continue;
          const fall = Math.pow(1 - d / rad, 1.8) * env * intensity;
          this.addPixel(bx + dx, by + dy, col[0], col[1], col[2], fall);
        }
      }
    }
  }

  // Faceted prismatic crystal shard with left sunlit facet, right shadow facet, and bright ridge.
  drawCrystalShard(bx, by, tx, ty, halfW, hiCol, midCol, darkCol, rimCol) {
    const dx = tx - bx;
    const dy = ty - by;
    const len = Math.max(1, Math.hypot(dx, dy));
    const ux = dx / len;
    const uy = dy / len;
    const px = -uy;
    const py = ux;
    const shoulder = 0.68;
    const sx = bx + dx * shoulder;
    const sy = by + dy * shoulder;
    const leftPt = [sx + px * halfW, sy + py * halfW];
    const rightPt = [sx - px * halfW, sy - py * halfW];
    const baseL = [bx + px * (halfW * 0.52), by + py * (halfW * 0.52)];
    const baseR = [bx - px * (halfW * 0.52), by - py * (halfW * 0.52)];
    const tip = [tx, ty];
    const ridgeMid = [bx + dx * 0.56 + px * (halfW * 0.12), by + dy * 0.56 + py * (halfW * 0.12)];

    this.fillPolyShaded([baseL, ridgeMid, baseR], midCol, darkCol, darkCol, { noiseAmt: 0.08 });
    this.fillPolyShaded([baseL, leftPt, tip, ridgeMid], hiCol, midCol, midCol, { noiseAmt: 0.08 });
    this.fillPolyShaded([ridgeMid, tip, rightPt, baseR], midCol, darkCol, darkCol, { noiseAmt: 0.08 });
    this.drawTaperedBezier(baseL, leftPt, tip, 1.0, 1.4, 0.7, rimCol, hiCol, { alpha: 225 });
    this.drawTaperedBezier([bx, by], ridgeMid, tip, 0.8, 1.2, 0.6, hiCol, [255, 255, 255], { alpha: 200 });
  }

  // Jagged branching lightning bolt with glowing halo and crisp white core.
  drawLightning(x0, y0, x1, y1, jaggedness, seed, outerCol, coreCol = [245, 252, 255], branches = 2) {
    const rng = createRng(seed);
    const segs = 12;
    const pts = [[x0, y0]];
    const dx = x1 - x0;
    const dy = y1 - y0;
    const len = Math.max(1, Math.hypot(dx, dy));
    const px = -dy / len;
    const py = dx / len;
    for (let i = 1; i < segs; i++) {
      const t = i / segs;
      const env = Math.sin(t * Math.PI);
      const off = (rng() - 0.5) * 2 * jaggedness * env;
      pts.push([x0 + dx * t + px * off, y0 + dy * t + py * off]);
    }
    pts.push([x1, y1]);

    for (let i = 0; i < pts.length - 1; i++) {
      const a = pts[i];
      const b = pts[i + 1];
      const m = [(a[0] + b[0]) * 0.5, (a[1] + b[1]) * 0.5];
      this.drawTaperedBezier(a, m, b, 3.8, 3.8, 3.5, outerCol, outerCol, { additive: true, alpha: 110 });
      this.drawTaperedBezier(a, m, b, 1.5, 1.5, 1.2, coreCol, coreCol, { alpha: 255 });
    }
    for (let b = 0; b < branches; b++) {
      const idx = 2 + Math.floor(rng() * (pts.length - 5));
      const start = pts[idx];
      const angle = Math.atan2(dy, dx) + (rng() > 0.5 ? 1 : -1) * (0.4 + rng() * 0.65);
      const blen = len * (0.22 + rng() * 0.2);
      this.drawLightning(
        start[0],
        start[1],
        start[0] + Math.cos(angle) * blen,
        start[1] + Math.sin(angle) * blen,
        jaggedness * 0.45,
        seed + 97 + b * 31,
        outerCol,
        coreCol,
        0
      );
    }
  }

  // Organic gnarled dark-fantasy bramble vine with sinuous twist, bark dithering, leaves, and curved barbs.
  drawBriarVine(p0, p1, p2, wStart, wEnd, darkCol, midCol, hiCol, thornCol, seed = 11) {
    const rng = createRng(seed);
    const dist = Math.hypot(p1[0] - p0[0], p1[1] - p0[1]) + Math.hypot(p2[0] - p1[0], p2[1] - p1[1]);
    const steps = Math.max(40, Math.ceil(dist * 2.2));
    const waveFreq = 3.2 + rng() * 2.2;
    const wavePhase = rng() * Math.PI * 2;
    const spine = [];

    for (let i = 0; i <= steps; i++) {
      const t = i / steps;
      const omt = 1 - t;
      const bx = omt * omt * p0[0] + 2 * omt * t * p1[0] + t * t * p2[0];
      const by = omt * omt * p0[1] + 2 * omt * t * p1[1] + t * t * p2[1];
      const tx = 2 * omt * (p1[0] - p0[0]) + 2 * t * (p2[0] - p1[0]);
      const ty = 2 * omt * (p1[1] - p0[1]) + 2 * t * (p2[1] - p1[1]);
      const tl = Math.max(1, Math.hypot(tx, ty));
      const nx = -ty / tl;
      const ny = tx / tl;
      const gnarl = Math.sin(t * Math.PI * waveFreq + wavePhase) * Math.sin(t * Math.PI) * (wStart * 0.52);
      const px = bx + nx * gnarl;
      const py = by + ny * gnarl;
      const rad = lerp(wStart, wEnd, t) * (0.78 + 0.34 * noise2D(t * 7.5, seed * 0.3, seed));
      spine.push({ x: px, y: py, nx, ny, ux: tx / tl, uy: ty / tl, r: Math.max(0.8, rad), t });

      const span = Math.ceil(rad + 1.2);
      for (let dy = -span; dy <= span; dy++) {
        for (let dx = -span; dx <= span; dx++) {
          const d = Math.hypot(dx, dy);
          if (d > rad + 0.7) continue;
          const vx = Math.round(px + dx);
          const vy = Math.round(py + dy);
          // Cylindrical directional shading across vine cross-section + gnarled bark grain
          const cross = (dx * -0.6 + dy * -0.75) / Math.max(1, rad);
          const grain = (fbm2D(vx * 0.22, vy * 0.22, seed + 5, 2) - 0.5) * 0.38;
          const lit = clamp(0.45 + cross * 0.45 + grain + bayerAt(vx, vy) * 0.06, 0, 1);
          const col = d > rad * 0.86
            ? darkCol
            : lit > 0.62
              ? lerpColor(midCol, hiCol, (lit - 0.62) / 0.38)
              : lerpColor(darkCol, midCol, lit / 0.62);
          this.blendPixel(vx, vy, col[0], col[1], col[2], 255);
        }
      }
    }

    // Add sharp curved thorns and jagged dark forest leaves along the gnarled stem.
    const barbCount = 8;
    for (let i = 1; i <= barbCount; i++) {
      const idx = Math.min(spine.length - 2, Math.max(1, Math.floor((i / (barbCount + 1)) * spine.length)));
      const pt = spine[idx];
      const side = (i & 1) ? 1 : -1;
      const thLen = 6 + rng() * 6;
      const tip = [
        pt.x + pt.nx * side * thLen - pt.ux * 3.5,
        pt.y + pt.ny * side * thLen - pt.uy * 3.5,
      ];
      const b1 = [pt.x - pt.ux * 2.4, pt.y - pt.uy * 2.4];
      const b2 = [pt.x + pt.ux * 2.4, pt.y + pt.uy * 2.4];
      this.fillPolyShaded([b1, b2, tip], thornCol, midCol, darkCol);
      // Occasional serrated bramble leaf sprouting opposite the thorn
      if (i % 2 === 0) {
        const lSide = -side;
        const lLen = 9 + rng() * 6;
        const lTip = [pt.x + pt.nx * lSide * lLen + pt.ux * 5, pt.y + pt.ny * lSide * lLen + pt.uy * 5];
        const lMid1 = [pt.x + pt.nx * lSide * (lLen * 0.45) + pt.ux * 6, pt.y + pt.ny * lSide * (lLen * 0.45) + pt.uy * 6];
        const lMid2 = [pt.x + pt.nx * lSide * (lLen * 0.55) - pt.ux * 2, pt.y + pt.ny * lSide * (lLen * 0.55) - pt.uy * 2];
        this.fillPolyShaded([[pt.x, pt.y], lMid1, lTip, lMid2], hiCol, midCol, darkCol, { seed: seed + i * 7 });
      }
    }
  }

  // Glowing floating elemental motes / sparks / snow petals / spores.
  drawParticles(count, xMin, xMax, yMin, yMax, seed, color, coreColor = [255, 255, 255], maxR = 3.2) {
    const rng = createRng(seed);
    for (let i = 0; i < count; i++) {
      const px = lerp(xMin, xMax, rng());
      const py = lerp(yMin, yMax, rng());
      const r = 0.8 + rng() * (maxR - 0.8);
      this.drawRadialGlow(px, py, r * 3.4, color, 0.55 + rng() * 0.35, 1.8);
      this.blendPixel(px, py, coreColor[0], coreColor[1], coreColor[2], 245);
      if (r > 1.8) {
        this.blendPixel(px + 1, py, color[0], color[1], color[2], 190);
        this.blendPixel(px - 1, py, color[0], color[1], color[2], 190);
        this.blendPixel(px, py + 1, color[0], color[1], color[2], 190);
        this.blendPixel(px, py - 1, color[0], color[1], color[2], 190);
      }
    }
  }

  // Swirling volumetric mist / steam / smoke puff using organic fBm noise (never flat circles!).
  drawMistCloud(cx, cy, rx, ry, seed, hiCol, midCol, darkCol, opacity = 0.82) {
    const minX = Math.max(0, Math.floor(cx - rx * 1.2));
    const maxX = Math.min(this.width - 1, Math.ceil(cx + rx * 1.2));
    const minY = Math.max(0, Math.floor(cy - ry * 1.2));
    const maxY = Math.min(this.height - 1, Math.ceil(cy + ry * 1.2));
    for (let y = minY; y <= maxY; y++) {
      const dy = (y - cy) / Math.max(1, ry);
      for (let x = minX; x <= maxX; x++) {
        const dx = (x - cx) / Math.max(1, rx);
        const n = fbm2D(x * 0.055, y * 0.065, seed, 3);
        const d = Math.hypot(dx, dy) - (n - 0.5) * 0.72;
        if (d >= 1.0) continue;
        const density = Math.pow(clamp(1 - d, 0, 1), 1.3) * opacity;
        const lit = clamp(0.55 - dy * 0.42 + (n - 0.5) * 0.35 + bayerAt(x, y) * 0.06, 0, 1);
        const col = lit > 0.52
          ? lerpColor(midCol, hiCol, (lit - 0.52) / 0.48)
          : lerpColor(darkCol, midCol, lit / 0.52);
        this.blendPixel(x, y, col[0], col[1], col[2], Math.round(density * 255));
      }
    }
  }

  // Chiseled weathered gothic stone pillar / masonry block with top-left bevel & dark crevices.
  drawStoneBlock(x, y, w, h, hiCol, midCol, darkCol, seed = 5, mossCol = null) {
    const x0 = Math.max(0, Math.floor(x));
    const y0 = Math.max(0, Math.floor(y));
    const x1 = Math.min(this.width - 1, Math.floor(x + w - 1));
    const y1 = Math.min(this.height - 1, Math.floor(y + h - 1));
    for (let py = y0; py <= y1; py++) {
      for (let px = x0; px <= x1; px++) {
        const n = fbm2D(px * 0.14, py * 0.14, seed, 3);
        let col = lerpColor(darkCol, midCol, clamp(0.35 + n * 0.65 + bayerAt(px, py) * 0.06, 0, 1));
        const dxL = px - x0;
        const dxR = x1 - px;
        const dyT = py - y0;
        const dyB = y1 - py;
        if (dyT <= 1 || dxL <= 1) {
          col = lerpColor(col, hiCol, 0.72);
        } else if (dyB <= 1 || dxR <= 1) {
          col = lerpColor(col, [12, 14, 20], 0.62);
        }
        // Subtle fracture vein
        if (Math.abs(n - 0.52) < 0.018 && dyT > 2 && dyB > 2) {
          col = lerpColor(col, [16, 18, 26], 0.65);
        }
        if (mossCol && dyT < h * 0.35 && n > 0.58) {
          col = lerpColor(col, mossCol, clamp((n - 0.58) * 3.5, 0, 0.85));
        }
        this.blendPixel(px, py, col[0], col[1], col[2], 255);
      }
    }
  }

  // Adds a crisp 1px dark silhouette outline and subtle top-left rim highlight to opaque pixels on this layer.
  applySilhouetteOutlineAndRim(outlineColor = [12, 10, 18], rimColor = null, thickness = 1) {
    const { width, height, data } = this;
    const copy = Buffer.from(data);
    for (let y = 0; y < height; y++) {
      for (let x = 0; x < width; x++) {
        const idx = (y * width + x) * 4;
        const a = copy[idx + 3];
        if (a < 40) {
          // Check neighbors for outline placement.
          let nearOpaque = false;
          for (let dy = -thickness; dy <= thickness && !nearOpaque; dy++) {
            for (let dx = -thickness; dx <= thickness; dx++) {
              if (dx * dx + dy * dy > thickness * thickness + 1) continue;
              const nx = x + dx;
              const ny = y + dy;
              if (nx >= 0 && ny >= 0 && nx < width && ny < height) {
                if (copy[(ny * width + nx) * 4 + 3] >= 120) {
                  nearOpaque = true;
                  break;
                }
              }
            }
          }
          if (nearOpaque) {
            data[idx] = outlineColor[0];
            data[idx + 1] = outlineColor[1];
            data[idx + 2] = outlineColor[2];
            data[idx + 3] = 240;
          }
        } else if (rimColor && a >= 140) {
          // Top-left edge specular rim highlight!
          const upEmpty = y === 0 || copy[((y - 1) * width + x) * 4 + 3] < 60;
          const leftEmpty = x === 0 || copy[(y * width + (x - 1)) * 4 + 3] < 60;
          if (upEmpty || leftEmpty) {
            data[idx] = Math.round(lerp(data[idx], rimColor[0], 0.55));
            data[idx + 1] = Math.round(lerp(data[idx + 1], rimColor[1], 0.55));
            data[idx + 2] = Math.round(lerp(data[idx + 2], rimColor[2], 0.55));
          }
        }
      }
    }
  }

  // Composites another PainterCanvas layer onto this canvas at (ox, oy).
  composite(layer, ox = 0, oy = 0, opacity = 1.0) {
    const lw = layer.width;
    const lh = layer.height;
    for (let y = 0; y < lh; y++) {
      const dy = y + oy;
      if (dy < 0 || dy >= this.height) continue;
      for (let x = 0; x < lw; x++) {
        const dx = x + ox;
        if (dx < 0 || dx >= this.width) continue;
        const si = (y * lw + x) * 4;
        const a = Math.round(layer.data[si + 3] * opacity);
        if (a <= 0) continue;
        this.blendPixel(dx, dy, layer.data[si], layer.data[si + 1], layer.data[si + 2], a);
      }
    }
  }

  // Bilinear downscale/rescale copy onto a new PainterCanvas (ideal for crisp 84->32 power icons).
  scaleTo(targetW, targetH) {
    const out = new PainterCanvas(targetW, targetH);
    const sx = this.width / targetW;
    const sy = this.height / targetH;
    for (let y = 0; y < targetH; y++) {
      const srcY0 = Math.floor(y * sy);
      const srcY1 = Math.min(this.height, Math.ceil((y + 1) * sy));
      for (let x = 0; x < targetW; x++) {
        const srcX0 = Math.floor(x * sx);
        const srcX1 = Math.min(this.width, Math.ceil((x + 1) * sx));
        let r = 0, g = 0, b = 0, a = 0, count = 0;
        for (let py = srcY0; py < srcY1; py++) {
          for (let px = srcX0; px < srcX1; px++) {
            const idx = (py * this.width + px) * 4;
            const pa = this.data[idx + 3];
            r += this.data[idx] * pa;
            g += this.data[idx + 1] * pa;
            b += this.data[idx + 2] * pa;
            a += pa;
            count++;
          }
        }
        if (count > 0 && a > 0) {
          out.setPixel(x, y, Math.round(r / a), Math.round(g / a), Math.round(b / a), Math.round(a / count));
        }
      }
    }
    return out;
  }

  // Soft painterly dark-fantasy edge vignette + subtle metallic obsidian/gold corner filigree.
  applyPainterlyCardFrame(accentGold = [218, 176, 92], rarityCol = [160, 175, 195]) {
    const { width: W, height: H } = this;
    // Subtle dark vignette around perimeter so artwork feels framed & atmospheric.
    for (let y = 0; y < H; y++) {
      for (let x = 0; x < W; x++) {
        const ex = Math.min(x, W - 1 - x) / 26;
        const ey = Math.min(y, H - 1 - y) / 22;
        const edge = Math.min(ex, ey);
        if (edge < 1) {
          const dark = Math.pow(1 - edge, 1.8) * 0.48;
          this.blendPixel(x, y, 8, 9, 14, Math.round(dark * 255));
        }
      }
    }
    // Thin beveled obsidian-and-gold 3px ornamental rim.
    for (let x = 0; x < W; x++) {
      for (let t = 0; t < 3; t++) {
        const topC = t === 0 ? [18, 16, 22] : t === 1 ? accentGold : [74, 58, 36];
        const botC = t === 0 ? [18, 16, 22] : t === 1 ? [130, 102, 54] : [36, 30, 26];
        this.blendPixel(x, t, topC[0], topC[1], topC[2], 235);
        this.blendPixel(x, H - 1 - t, botC[0], botC[1], botC[2], 235);
      }
    }
    for (let y = 0; y < H; y++) {
      for (let t = 0; t < 3; t++) {
        const leftC = t === 0 ? [18, 16, 22] : t === 1 ? accentGold : [74, 58, 36];
        const rightC = t === 0 ? [18, 16, 22] : t === 1 ? [130, 102, 54] : [36, 30, 26];
        this.blendPixel(t, y, leftC[0], leftC[1], leftC[2], 235);
        this.blendPixel(W - 1 - t, y, rightC[0], rightC[1], rightC[2], 235);
      }
    }
    // Delicate metallic corner rivets & gem ticks.
    const corners = [[6, 6], [W - 7, 6], [6, H - 7], [W - 7, H - 7]];
    for (const [cx, cy] of corners) {
      this.fillShadedOrb(cx, cy, 3.2, [255, 244, 210], accentGold, [88, 64, 30], rarityCol, 245);
    }
  }

  // Generates a pure-white alpha-matched StS relic outline PNG buffer (128x128).
  makeRelicOutline(dilate = 3) {
    const out = Buffer.alloc(this.width * this.height * 4);
    for (let y = 0; y < this.height; y++) {
      for (let x = 0; x < this.width; x++) {
        let maxA = 0;
        for (let dy = -dilate; dy <= dilate; dy++) {
          for (let dx = -dilate; dx <= dilate; dx++) {
            const d2 = dx * dx + dy * dy;
            if (d2 > dilate * dilate + 1) continue;
            const nx = x + dx;
            const ny = y + dy;
            if (nx >= 0 && ny >= 0 && nx < this.width && ny < this.height) {
              const a = this.data[(ny * this.width + nx) * 4 + 3];
              const fall = d2 <= (dilate - 1) * (dilate - 1) ? 1.0 : 0.72;
              const v = Math.round(a * fall);
              if (v > maxA) maxA = v;
            }
          }
        }
        if (maxA > 18) {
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

  toPng() {
    return encodePng(this.width, this.height, this.data);
  }
}

// Compact crisp 5x7 ASCII pixel font for preview showcase headers and labels.
const FONT_5X7 = {
  " ": [0, 0, 0, 0, 0, 0, 0],
  "A": [14, 17, 17, 31, 17, 17, 17],
  "B": [30, 17, 17, 30, 17, 17, 30],
  "C": [14, 17, 16, 16, 16, 17, 14],
  "D": [28, 18, 17, 17, 17, 18, 28],
  "E": [31, 16, 16, 30, 16, 16, 31],
  "F": [31, 16, 16, 30, 16, 16, 16],
  "G": [14, 17, 16, 23, 17, 17, 15],
  "H": [17, 17, 17, 31, 17, 17, 17],
  "I": [14, 4, 4, 4, 4, 4, 14],
  "J": [7, 2, 2, 2, 2, 18, 12],
  "K": [17, 18, 20, 24, 20, 18, 17],
  "L": [16, 16, 16, 16, 16, 16, 31],
  "M": [17, 27, 21, 21, 17, 17, 17],
  "N": [17, 25, 21, 19, 17, 17, 17],
  "O": [14, 17, 17, 17, 17, 17, 14],
  "P": [30, 17, 17, 30, 16, 16, 16],
  "Q": [14, 17, 17, 17, 21, 18, 13],
  "R": [30, 17, 17, 30, 20, 18, 17],
  "S": [15, 16, 16, 14, 1, 1, 30],
  "T": [31, 4, 4, 4, 4, 4, 4],
  "U": [17, 17, 17, 17, 17, 17, 14],
  "V": [17, 17, 17, 17, 17, 10, 4],
  "W": [17, 17, 17, 21, 21, 27, 17],
  "X": [17, 17, 10, 4, 10, 17, 17],
  "Y": [17, 17, 10, 4, 4, 4, 4],
  "Z": [31, 1, 2, 4, 8, 16, 31],
  "0": [14, 17, 19, 21, 25, 17, 14],
  "1": [4, 12, 4, 4, 4, 4, 14],
  "2": [14, 17, 1, 6, 8, 16, 31],
  "3": [30, 1, 1, 14, 1, 1, 30],
  "4": [2, 6, 10, 18, 31, 2, 2],
  "5": [31, 16, 30, 1, 1, 17, 14],
  "6": [14, 16, 30, 17, 17, 17, 14],
  "7": [31, 1, 2, 4, 8, 8, 8],
  "8": [14, 17, 17, 14, 17, 17, 14],
  "9": [14, 17, 17, 15, 1, 2, 12],
  "+": [0, 4, 4, 31, 4, 4, 0],
  "-": [0, 0, 0, 31, 0, 0, 0],
  ":": [0, 4, 4, 0, 4, 4, 0],
  ".": [0, 0, 0, 0, 0, 12, 12],
  ",": [0, 0, 0, 0, 4, 4, 8],
  "/": [1, 2, 2, 4, 8, 8, 16],
  "(": [2, 4, 8, 8, 8, 4, 2],
  ")": [8, 4, 2, 2, 2, 4, 8],
  "[": [14, 8, 8, 8, 8, 8, 14],
  "]": [14, 2, 2, 2, 2, 2, 14],
  "!": [4, 4, 4, 4, 4, 0, 4],
  "%": [25, 25, 2, 4, 8, 19, 19],
  "*": [0, 21, 14, 31, 14, 21, 0],
  ">": [8, 4, 2, 1, 2, 4, 8],
  "<": [2, 4, 8, 16, 8, 4, 2],
  "|": [4, 4, 4, 4, 4, 4, 4],
  "&": [12, 18, 20, 8, 21, 18, 13],
  "@": [14, 17, 23, 21, 23, 16, 14],
};

export function drawPixelText(canvas, text, x, y, scale = 1, color = [245, 240, 228], shadow = [8, 10, 16]) {
  const str = String(text).toUpperCase();
  let cx = Math.round(x);
  for (let i = 0; i < str.length; i++) {
    const glyph = FONT_5X7[str[i]] || FONT_5X7[" "];
    for (let row = 0; row < 7; row++) {
      const bits = glyph[row];
      for (let col = 0; col < 5; col++) {
        if ((bits >> (4 - col)) & 1) {
          for (let sy = 0; sy < scale; sy++) {
            for (let sx = 0; sx < scale; sx++) {
              if (shadow) {
                canvas.blendPixel(cx + col * scale + sx + 1, y + row * scale + sy + 1, shadow[0], shadow[1], shadow[2], 210);
              }
              canvas.blendPixel(cx + col * scale + sx, y + row * scale + sy, color[0], color[1], color[2], 255);
            }
          }
        }
      }
    }
    cx += 6 * scale;
  }
}

export function measurePixelText(text, scale = 1) {
  return Math.max(0, String(text).length * 6 * scale - scale);
}
