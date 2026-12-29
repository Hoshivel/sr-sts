import crypto from "node:crypto";
import fs from "node:fs";
import path from "node:path";
import zlib from "node:zlib";
import { fileURLToPath } from "node:url";
import { buildAllAssets } from "./gen-assets.mjs";

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const ROOT = path.resolve(__dirname, "..");
const VERSION = "0.1.0";
const CORE_JAR = path.join(ROOT, "core/build/libs", `sr-sts-core-${VERSION}.jar`);
const DIST_DIR = path.join(ROOT, "dist");
const LOCALES = ["eng", "zhs", "zht", "jpn"];
const LOCALE_FILES = ["cards.json", "relics.json", "powers.json", "ui.json"];

const EXPECTED_CARD_IDS = [
  "sr_sts:SparkStrike",
  "sr_sts:FrostWard",
  "sr_sts:RiftShove",
  "sr_sts:ThornSprout",
  "sr_sts:CinderSweep",
  "sr_sts:GlacialLance",
  "sr_sts:StoneBulwark",
  "sr_sts:GalePulseLeft",
  "sr_sts:BriarSnare",
  "sr_sts:WildfireArc",
  "sr_sts:MistVeil",
  "sr_sts:RiftRam",
  "sr_sts:ShatterSpike",
  "sr_sts:SolarCataclysm",
  "sr_sts:PermafrostCore",
  "sr_sts:ShatteredConvergence",
];

const EXPECTED_RELIC_IDS = [
  "sr_sts:AstrolabeShard",
  "sr_sts:CinderLens",
  "sr_sts:GlacialCore",
  "sr_sts:ShatteredSeed",
];

const ALLOWED_URLS = new Set([
  "https://demo.sr.hoshivel.com/?utm_source=sr_sts&utm_medium=mod_about",
  "https://sr.hoshivel.com/?utm_source=sr_sts&utm_medium=mod_about",
  "https://github.com/Hoshivel/sr-mc",
  "https://github.com/Hoshivel/sr-mini",
  "https://github.com/Hoshivel/sr-wallpaper",
  "https://github.com/Hoshivel/sr-sts/issues",
  "https://github.com/Hoshivel/sr-sts",
]);

const PNG_SIGNATURE = Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]);

// CRC-32 for ZIP archive generation.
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

function assert(cond, msg) {
  if (!cond) {
    throw new Error(msg);
  }
}

function verifyPngAssets() {
  const expected = buildAllAssets();
  let count = 0;
  for (const [filePath, bytes] of expected.entries()) {
    assert(fs.existsSync(filePath), `Missing PNG asset: ${path.relative(ROOT, filePath)}`);
    const disk = fs.readFileSync(filePath);
    assert(disk.subarray(0, 8).equals(PNG_SIGNATURE), `Invalid PNG signature: ${path.relative(ROOT, filePath)}`);
    const w = disk.readUInt32BE(16);
    const h = disk.readUInt32BE(20);
    const ew = bytes.readUInt32BE(16);
    const eh = bytes.readUInt32BE(20);
    assert(w === ew && h === eh, `PNG dimension mismatch for ${path.relative(ROOT, filePath)}: ${w}x${h} != ${ew}x${eh}`);
    assert(disk.equals(bytes), `PNG bytes out of date: ${path.relative(ROOT, filePath)} (run npm run gen:assets)`);
    count++;
  }
  console.log(`[1/7] PNG assets verified (${count} deterministic files).`);
}

function verifyModTheSpireJson() {
  const mtsPath = path.join(ROOT, "mod/src/main/resources/ModTheSpire.json");
  const data = JSON.parse(fs.readFileSync(mtsPath, "utf8"));
  assert(data.modid === "sr_sts", "ModTheSpire.json modid must be sr_sts");
  assert(data.version === VERSION, `ModTheSpire.json version must be ${VERSION}`);
  assert(Array.isArray(data.dependencies) && data.dependencies.includes("basemod"),
    "ModTheSpire.json must depend on basemod");
  assert(Array.isArray(data.author_list) && data.author_list.length > 0,
    "ModTheSpire.json must specify author_list");
  assert(typeof data.sts_version === "string" && data.sts_version.length > 0,
    "ModTheSpire.json must specify sts_version");
  assert(typeof data.mts_version === "string" && data.mts_version.length > 0,
    "ModTheSpire.json must specify mts_version");

  const urls = data.description.match(/https?:\/\/[^\s|]+/g) || [];
  for (const u of urls) {
    assert(ALLOWED_URLS.has(u), `Unallowlisted URL in ModTheSpire.json: ${u}`);
  }
  console.log("[2/7] ModTheSpire.json schema and URLs verified.");
}

function compareStructure(base, other, locLabel, keyPath = "$") {
  assert(typeof base === typeof other, `${locLabel} type mismatch at ${keyPath}`);
  if (Array.isArray(base)) {
    assert(Array.isArray(other), `${locLabel} expected array at ${keyPath}`);
    assert(base.length === other.length, `${locLabel} array length mismatch at ${keyPath}: ${other.length} != ${base.length}`);
    for (let i = 0; i < base.length; i++) {
      compareStructure(base[i], other[i], locLabel, `${keyPath}[${i}]`);
    }
    return;
  }
  if (base && typeof base === "object") {
    const baseKeys = Object.keys(base).sort();
    const otherKeys = Object.keys(other).sort();
    assert(
      baseKeys.length === otherKeys.length && baseKeys.every((k, i) => k === otherKeys[i]),
      `${locLabel} key mismatch at ${keyPath}: [${otherKeys.join(",")}] != [${baseKeys.join(",")}]`
    );
    for (const k of baseKeys) {
      compareStructure(base[k], other[k], locLabel, `${keyPath}.${k}`);
    }
  }
}

function verifyLocalization() {
  const legacyDir = path.join(ROOT, "mod/src/main/resources/localization");
  assert(!fs.existsSync(legacyDir), "Legacy mod/src/main/resources/localization/ must not exist; use srsts/localization/");
  for (const file of LOCALE_FILES) {
    const refPath = path.join(ROOT, "mod/src/main/resources/srsts/localization", LOCALES[0], file);
    const ref = JSON.parse(fs.readFileSync(refPath, "utf8"));
    for (let i = 1; i < LOCALES.length; i++) {
      const loc = LOCALES[i];
      const p = path.join(ROOT, "mod/src/main/resources/srsts/localization", loc, file);
      const data = JSON.parse(fs.readFileSync(p, "utf8"));
      compareStructure(ref, data, `${loc}/${file}`);
    }
    if (file === "cards.json") {
      const keys = Object.keys(ref).sort();
      const expected = [...EXPECTED_CARD_IDS].sort();
      assert(keys.length === 16 && keys.every((k, i) => k === expected[i]),
        "cards.json must contain all 16 expected card IDs");
    } else if (file === "relics.json") {
      const keys = Object.keys(ref).sort();
      const expected = [...EXPECTED_RELIC_IDS].sort();
      assert(keys.length === 4 && keys.every((k, i) => k === expected[i]),
        "relics.json must contain all 4 expected relic IDs");
    }
  }
  console.log("[3/7] 4-locale JSON parity (eng/zhs/zht/jpn) and ID coverage verified.");
}

function verifyCoreJarJava8() {
  assert(fs.existsSync(CORE_JAR), `Missing core JAR: ${path.relative(ROOT, CORE_JAR)}`);
  const buf = fs.readFileSync(CORE_JAR);

  // Locate End of Central Directory record.
  let eocdOffset = -1;
  for (let i = buf.length - 22; i >= Math.max(0, buf.length - 65557); i--) {
    if (buf.readUInt32LE(i) === 0x06054b50) {
      eocdOffset = i;
      break;
    }
  }
  assert(eocdOffset >= 0, "Invalid ZIP/JAR: EOCD signature not found");
  const totalEntries = buf.readUInt16LE(eocdOffset + 10);
  const cdOffset = buf.readUInt32LE(eocdOffset + 16);

  let cursor = cdOffset;
  let classCount = 0;
  for (let i = 0; i < totalEntries; i++) {
    assert(buf.readUInt32LE(cursor) === 0x02014b50, "Invalid Central Directory header");
    const method = buf.readUInt16LE(cursor + 10);
    const compSize = buf.readUInt32LE(cursor + 20);
    const nameLen = buf.readUInt16LE(cursor + 28);
    const extraLen = buf.readUInt16LE(cursor + 30);
    const commentLen = buf.readUInt16LE(cursor + 32);
    const localHeaderOffset = buf.readUInt32LE(cursor + 42);
    const entryName = buf.subarray(cursor + 46, cursor + 46 + nameLen).toString("utf8");
    cursor += 46 + nameLen + extraLen + commentLen;

    if (!entryName.endsWith(".class")) {
      continue;
    }
    assert(buf.readUInt32LE(localHeaderOffset) === 0x04034b50, `Invalid local header for ${entryName}`);
    const lNameLen = buf.readUInt16LE(localHeaderOffset + 26);
    const lExtraLen = buf.readUInt16LE(localHeaderOffset + 28);
    const dataStart = localHeaderOffset + 30 + lNameLen + lExtraLen;
    const compData = buf.subarray(dataStart, dataStart + compSize);

    let classBytes;
    if (method === 0) {
      classBytes = compData;
    } else if (method === 8) {
      classBytes = zlib.inflateRawSync(compData);
    } else {
      throw new Error(`Unsupported ZIP compression method ${method} for ${entryName}`);
    }

    assert(classBytes.length >= 8, `Truncated class file ${entryName}`);
    assert(classBytes.readUInt32BE(0) === 0xcafebabe, `Invalid Java class magic for ${entryName}`);
    const major = classBytes.readUInt16BE(6);
    assert(major === 52, `Class ${entryName} has major version ${major}, expected 52 (Java 8)`);
    classCount++;
  }

  assert(classCount > 0, "No .class files found inside core JAR");
  console.log(`[4/7] Core JAR bytecode verified (${classCount} classes, all major version 52).`);
}

function walkFiles(dir, result = []) {
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const full = path.join(dir, entry.name);
    if (entry.name === ".git" || entry.name === "dist" || entry.name === "node_modules"
        || entry.name === "build" || entry.name === ".gradle" || entry.name === "target") {
      continue;
    }
    if (entry.isDirectory()) {
      walkFiles(full, result);
    } else {
      result.push(full);
    }
  }
  return result;
}

function stripJavaCommentsAndStrings(src) {
  let out = "";
  let i = 0;
  let hasTextBlock = false;
  while (i < src.length) {
    const ch = src[i];
    const next = src[i + 1];
    // Line comment
    if (ch === "/" && next === "/") {
      i += 2;
      while (i < src.length && src[i] !== "\n") {
        i++;
      }
      continue;
    }
    // Block comment
    if (ch === "/" && next === "*") {
      i += 2;
      while (i < src.length && !(src[i] === "*" && src[i + 1] === "/")) {
        if (src[i] === "\n") out += "\n";
        i++;
      }
      i += 2;
      continue;
    }
    // Text block (Java 15+)
    if (ch === "\"" && next === "\"" && src[i + 2] === "\"") {
      hasTextBlock = true;
      i += 3;
      while (i < src.length && !(src[i] === "\"" && src[i + 1] === "\"" && src[i + 2] === "\"")) {
        if (src[i] === "\n") out += "\n";
        i++;
      }
      i += 3;
      out += " \"\" ";
      continue;
    }
    // String literal
    if (ch === "\"") {
      i++;
      while (i < src.length && src[i] !== "\"") {
        if (src[i] === "\\") {
          i += 2;
        } else {
          i++;
        }
      }
      i++;
      out += " \"\" ";
      continue;
    }
    // Char literal
    if (ch === "'") {
      i++;
      while (i < src.length && src[i] !== "'") {
        if (src[i] === "\\") {
          i += 2;
        } else {
          i++;
        }
      }
      i++;
      out += " '' ";
      continue;
    }
    out += ch;
    i++;
  }
  return { code: out, hasTextBlock };
}

function verifyJava8SourceCompatibility() {
  const roots = [path.join(ROOT, "core/src"), path.join(ROOT, "mod/src")];
  const forbidden = [
    { name: "local var inference", re: /\bvar\s+[a-zA-Z_]\w*\s*=/ },
    { name: "List.of(", re: /\bList\.of\s*\(/ },
    { name: "Map.of(", re: /\bMap\.of\s*\(/ },
    { name: "Set.of(", re: /\bSet\.of\s*\(/ },
    { name: "List.copyOf(", re: /\bList\.copyOf\s*\(/ },
    { name: "Set.copyOf(", re: /\bSet\.copyOf\s*\(/ },
    { name: "Map.copyOf(", re: /\bMap\.copyOf\s*\(/ },
    { name: "Map.entry(", re: /\bMap\.entry\s*\(/ },
    { name: "Optional.isEmpty(", re: /\boptional\w*\.isEmpty\s*\(/i },
    { name: "String.isBlank(", re: /\.isBlank\s*\(/ },
    { name: "String.strip(", re: /\.strip\s*\(/ },
    { name: "String.repeat(", re: /\.repeat\s*\(/ },
    { name: "Files.readString(", re: /\bFiles\.readString\s*\(/ },
    { name: "Files.writeString(", re: /\bFiles\.writeString\s*\(/ },
    { name: "Path.of(", re: /\bPath\.of\s*\(/ },
    { name: "Stream.toList()", re: /\.toList\s*\(/ },
    { name: "switch arrow expression", re: /\bcase\s+[^:\n;]+->/ },
  ];

  let scanned = 0;
  for (const root of roots) {
    for (const file of walkFiles(root)) {
      if (!file.endsWith(".java")) continue;
      scanned++;
      const rel = path.relative(ROOT, file);
      const { code, hasTextBlock } = stripJavaCommentsAndStrings(fs.readFileSync(file, "utf8"));
      assert(!hasTextBlock, `Forbidden Java 15+ text block (\"\"\") in ${rel}`);
      for (const rule of forbidden) {
        assert(!rule.re.test(code), `Forbidden Java 9+ API (${rule.name}) in ${rel}`);
      }
    }
  }
  console.log(`[5/7] Java 8 source scan passed (${scanned} .java files clean).`);
}

function verifyPublicBoundaries() {
  const all = walkFiles(ROOT);
  const badJarPatterns = ["desktop-1.0.jar", "modthespire.jar", "basemod.jar"];
  const leakPatterns = [
    /\b10\.\d{1,3}\.\d{1,3}\.\d{1,3}\b/,
    /\b192\.168\.\d{1,3}\.\d{1,3}\b/,
    /\b172\.(1[6-9]|2\d|3[01])\.\d{1,3}\.\d{1,3}\b/,
    /-----BEGIN [A-Z ]*PRIVATE KEY-----/,
    /\bghp_[A-Za-z0-9]{20,}\b/,
    /\bAKIA[0-9A-Z]{16}\b/,
  ];

  for (const file of all) {
    const rel = path.relative(ROOT, file).replace(/\\/g, "/");
    const lower = path.basename(file).toLowerCase();
    for (const bad of badJarPatterns) {
      assert(lower !== bad, `Forbidden game JAR committed in repo: ${rel}`);
    }
    if (rel.endsWith(".jar")) {
      throw new Error(`Unexpected committed JAR file: ${rel}`);
    }
    if (rel.endsWith(".png")) continue;
    const text = fs.readFileSync(file, "utf8");
    // Skip checking this scanner script against its own regex strings.
    if (rel === "scripts/verify-mod.mjs") continue;
    for (const re of leakPatterns) {
      assert(!re.test(text), `Potential private/secret leak matching ${re} in ${rel}`);
    }
  }

  // Ensure SrLinks.java only defines exact allowlisted HTTPS URLs.
  const srLinksSrc = fs.readFileSync(path.join(ROOT, "core/src/main/java/com/hoshivel/srsts/core/SrLinks.java"), "utf8");
  const foundUrls = srLinksSrc.match(/https?:\/\/[^"\s]+/g) || [];
  assert(foundUrls.length === ALLOWED_URLS.size, "Unexpected URL count in SrLinks.java");
  for (const u of foundUrls) {
    assert(ALLOWED_URLS.has(u), `Unallowlisted URL in SrLinks.java: ${u}`);
  }
  console.log("[6/7] Public-repo boundary and secret/JAR scan passed.");
}

function buildDeterministicZip(entries, outputPath) {
  const sorted = [...entries].sort((a, b) => (a.name < b.name ? -1 : a.name > b.name ? 1 : 0));
  const localParts = [];
  const cdParts = [];
  let offset = 0;

  // Fixed DOS timestamp: 2026-01-01 00:00:00
  const dosTime = 0x0000;
  const dosDate = ((2026 - 1980) << 9) | (1 << 5) | 1;

  for (const entry of sorted) {
    const nameBuf = Buffer.from(entry.name, "utf8");
    const raw = entry.data;
    const comp = zlib.deflateRawSync(raw, { level: 9 });
    const crc = crc32(raw);

    const local = Buffer.alloc(30);
    local.writeUInt32LE(0x04034b50, 0);
    local.writeUInt16LE(20, 4);
    local.writeUInt16LE(0x0800, 6); // UTF-8
    local.writeUInt16LE(8, 8); // deflate
    local.writeUInt16LE(dosTime, 10);
    local.writeUInt16LE(dosDate, 12);
    local.writeUInt32LE(crc, 14);
    local.writeUInt32LE(comp.length, 18);
    local.writeUInt32LE(raw.length, 22);
    local.writeUInt16LE(nameBuf.length, 26);
    local.writeUInt16LE(0, 28);

    localParts.push(local, nameBuf, comp);

    const cd = Buffer.alloc(46);
    cd.writeUInt32LE(0x02014b50, 0);
    cd.writeUInt16LE(20, 4);
    cd.writeUInt16LE(20, 6);
    cd.writeUInt16LE(0x0800, 8);
    cd.writeUInt16LE(8, 10);
    cd.writeUInt16LE(dosTime, 12);
    cd.writeUInt16LE(dosDate, 14);
    cd.writeUInt32LE(crc, 16);
    cd.writeUInt32LE(comp.length, 20);
    cd.writeUInt32LE(raw.length, 24);
    cd.writeUInt16LE(nameBuf.length, 28);
    cd.writeUInt16LE(0, 30);
    cd.writeUInt16LE(0, 32);
    cd.writeUInt16LE(0, 34);
    cd.writeUInt16LE(0, 36);
    cd.writeUInt32LE(0, 38);
    cd.writeUInt32LE(offset, 42);

    cdParts.push(cd, nameBuf);
    offset += local.length + nameBuf.length + comp.length;
  }

  const cdBuffer = Buffer.concat(cdParts);
  const eocd = Buffer.alloc(22);
  eocd.writeUInt32LE(0x06054b50, 0);
  eocd.writeUInt16LE(0, 4);
  eocd.writeUInt16LE(0, 6);
  eocd.writeUInt16LE(sorted.length, 8);
  eocd.writeUInt16LE(sorted.length, 10);
  eocd.writeUInt32LE(cdBuffer.length, 12);
  eocd.writeUInt32LE(offset, 16);
  eocd.writeUInt16LE(0, 20);

  fs.writeFileSync(outputPath, Buffer.concat([...localParts, cdBuffer, eocd]));
}

function sha256File(filePath) {
  return crypto.createHash("sha256").update(fs.readFileSync(filePath)).digest("hex");
}

function packageDist() {
  fs.mkdirSync(DIST_DIR, { recursive: true });
  const zipName = `sr-sts-${VERSION}-source.zip`;
  const jarName = `sr-sts-core-${VERSION}.jar`;
  const zipPath = path.join(DIST_DIR, zipName);
  const distJarPath = path.join(DIST_DIR, jarName);

  const includeFiles = walkFiles(ROOT)
    .map((full) => ({
      name: path.relative(ROOT, full).replace(/\\/g, "/"),
      full,
    }))
    .filter((item) => !item.name.startsWith("dist/") && !item.name.endsWith(".jar"));

  const entries = includeFiles.map((item) => ({
    name: item.name,
    data: fs.readFileSync(item.full),
  }));

  buildDeterministicZip(entries, zipPath);
  fs.copyFileSync(CORE_JAR, distJarPath);

  const sums = [
    `${sha256File(zipPath)}  ${zipName}`,
    `${sha256File(distJarPath)}  ${jarName}`,
  ].join("\n") + "\n";
  fs.writeFileSync(path.join(DIST_DIR, "SHA256SUMS.txt"), sums, "utf8");

  console.log(`[7/7] Packaged dist/${zipName}, dist/${jarName}, and dist/SHA256SUMS.txt (${entries.length} source files).`);
}

verifyPngAssets();
verifyModTheSpireJson();
verifyLocalization();
verifyCoreJarJava8();
verifyJava8SourceCompatibility();
verifyPublicBoundaries();
packageDist();
console.log("ALL VERIFICATIONS PASSED.");
