import crypto from "node:crypto";
import fs from "node:fs";
import path from "node:path";
import zlib from "node:zlib";
import { fileURLToPath } from "node:url";
import { buildAllAssets } from "./gen-assets.mjs";
import { decodePng } from "./art-engine.mjs";

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const ROOT = path.resolve(__dirname, "..");
const VERSION = "1.0.0";
const CORE_JAR = path.join(ROOT, "core/build/libs", `sr-sts-core-${VERSION}.jar`);
const DIST_DIR = path.join(ROOT, "dist");
const LOCALES = ["eng", "zhs", "zht", "jpn"];
const LOCALE_FILES = ["cards.json", "relics.json", "powers.json", "potions.json", "keywords.json", "ui.json"];

const EXPECTED_CARD_IDS = [
  // Hakuto (7)
  "sr_sts:FrostWard",
  "sr_sts:GlacialLance",
  "sr_sts:BlizzardApproaches",
  "sr_sts:CrystalGuard",
  "sr_sts:ShatterSpike",
  "sr_sts:WhiteLotusHymn",
  "sr_sts:EternalFrost",
  // Sekien (7)
  "sr_sts:SparkStrike",
  "sr_sts:CinderSweep",
  "sr_sts:BlazingStarlance",
  "sr_sts:EmberReclaim",
  "sr_sts:WildfireArc",
  "sr_sts:FlameBladeDescent",
  "sr_sts:PhoenixAscension",
  // Dark Shadow (7)
  "sr_sts:RiftShove",
  "sr_sts:GalePulseLeft",
  "sr_sts:VantageLeap",
  "sr_sts:ShadowBlade",
  "sr_sts:RiftRam",
  "sr_sts:AbyssalSnipe",
  "sr_sts:AllShadowsAsOne",
  // Aoiro (7)
  "sr_sts:ThornSprout",
  "sr_sts:BriarSnare",
  "sr_sts:StoneBulwark",
  "sr_sts:VenomPierce",
  "sr_sts:ParasiticSpread",
  "sr_sts:ThornBulwark",
  "sr_sts:StarDevouringBramble",
  // Ashen (8)
  "sr_sts:AshCatalyst",
  "sr_sts:StormConduit",
  "sr_sts:MistVeil",
  "sr_sts:CinderMistAlchemy",
  "sr_sts:TempestArc",
  "sr_sts:SolarCataclysm",
  "sr_sts:ShatteredConvergence",
  "sr_sts:WorldTreeSanctuary",
];

const EXPECTED_RELIC_IDS = [
  "sr_sts:AstrolabeShard",
  "sr_sts:FrostplumHairpin",
  "sr_sts:EmberFlint",
  "sr_sts:BrambleSignet",
  "sr_sts:CinderLens",
  "sr_sts:GlacialCore",
  "sr_sts:ShatteredSeed",
  "sr_sts:StormCompass",
  "sr_sts:ShatteredRealmsCrown",
  "sr_sts:AstralCrucible",
];

const EXPECTED_POTION_IDS = [
  "sr_sts:FrostbiteDraught",
  "sr_sts:WildfireFlask",
  "sr_sts:RiftShiftTonic",
];

const EXPECTED_POWER_IDS = [
  "sr_sts:FrostMark",
  "sr_sts:Wildfire",
  "sr_sts:BriarRoot",
  "sr_sts:HighGround",
  "sr_sts:PhoenixEmber",
  "sr_sts:EternalFrost",
  "sr_sts:ThornBulwark",
  "sr_sts:ShatteredTree",
];

const ALLOWED_URLS = new Set([
  "https://demo.sr.hoshivel.com/?utm_source=sr_sts&utm_medium=mod_about",
  "https://sr.hoshivel.com/?utm_source=sr_sts&utm_medium=mod_about",
  "https://hoshivel.com/?utm_source=sr_sts&utm_medium=mod_about",
  "https://github.com/Hoshivel/sr-sts",
  "https://github.com/Hoshivel/sr-sts/issues",
]);

const CANONICAL_HUB_NAME = {
  eng: "Shattered Realms Tree",
  zht: "\u788e\u754c\u6a39",
  zhs: "\u788e\u754c\u6811",
  jpn: "\u788e\u754c\u6a39",
};

const PNG_SIGNATURE = Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]);

// Dynamic devbox/session path leak patterns so this verifier itself never contains literal sensitive paths.
const PATH_LEAK_REGEXES = [
  new RegExp("/" + "home/[a-zA-Z0-9._-]+"),
  new RegExp("/" + "Users/[a-zA-Z0-9._-]+"),
  new RegExp("\\." + "gemini\\b"),
  new RegExp("\\b" + "session" + "_[a-zA-Z0-9_-]+"),
];

// CRC-32 for deterministic ZIP packaging.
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

function verifyPngAssets() {
  const expected = buildAllAssets();
  const expectedPaths = new Set();
  let count = 0;
  let outlineCount = 0;

  for (const [filePath, bytes] of expected.entries()) {
    const rel = path.relative(ROOT, filePath).replace(/\\/g, "/");
    expectedPaths.add(path.resolve(filePath));
    assert(fs.existsSync(filePath), `Missing PNG asset: ${rel}`);
    const disk = fs.readFileSync(filePath);
    assert(disk.subarray(0, 8).equals(PNG_SIGNATURE), `Invalid PNG signature: ${rel}`);
    const w = disk.readUInt32BE(16);
    const h = disk.readUInt32BE(20);
    const ew = bytes.readUInt32BE(16);
    const eh = bytes.readUInt32BE(20);
    assert(w === ew && h === eh, `PNG dimension mismatch for ${rel}: ${w}x${h} != ${ew}x${eh}`);
    assert(disk.equals(bytes), `PNG bytes out of date: ${rel} (run npm run gen:assets)`);

    // Verify relic outline PNGs contain pure white RGB pixels matching alpha silhouette.
    if (rel.includes("/relics/outline/")) {
      const img = decodePng(disk);
      let nonZeroAlpha = 0;
      for (let i = 0; i < img.data.length; i += 4) {
        const a = img.data[i + 3];
        if (a > 0) {
          nonZeroAlpha++;
          assert(
            img.data[i] === 255 && img.data[i + 1] === 255 && img.data[i + 2] === 255,
            `Relic outline ${rel} must be pure white RGB (255,255,255) on opaque pixels`
          );
        }
      }
      assert(nonZeroAlpha > 200, `Relic outline ${rel} silhouette appears empty`);
      outlineCount++;
    }
    count++;
  }

  // Reject any orphaned PNG asset left on disk under srsts/images/.
  const imgRoot = path.join(ROOT, "mod/src/main/resources/srsts/images");
  for (const onDisk of walkFiles(imgRoot)) {
    if (onDisk.endsWith(".png")) {
      assert(
        expectedPaths.has(path.resolve(onDisk)),
        `Orphaned PNG asset not generated by gen-assets.mjs: ${path.relative(ROOT, onDisk)}`
      );
    }
  }

  assert(count === 85, `Expected 85 deterministic PNG assets, found ${count}`);
  assert(outlineCount === 10, `Expected 10 pure-white relic outlines, found ${outlineCount}`);
  console.log(`[1/8] PNG assets verified (${count} deterministic files, ${outlineCount} pure-white relic outlines, 0 orphans).`);
}

function verifyMetadataVersions() {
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

  const pkg = JSON.parse(fs.readFileSync(path.join(ROOT, "package.json"), "utf8"));
  assert(pkg.version === VERSION, `package.json version must be ${VERSION}`);

  const gradleSrc = fs.readFileSync(path.join(ROOT, "core/build.gradle.kts"), "utf8");
  assert(gradleSrc.includes(`version = "${VERSION}"`), `core/build.gradle.kts version must be ${VERSION}`);

  const pomSrc = fs.readFileSync(path.join(ROOT, "mod/pom.xml"), "utf8");
  assert(pomSrc.includes(`<version>${VERSION}</version>`), `mod/pom.xml version must be ${VERSION}`);
  assert(pomSrc.includes("<basemod.version>5.56.0</basemod.version>"), "mod/pom.xml basemod.version must be 5.56.0");
  assert(pomSrc.includes(`sr-sts-core-${VERSION}.jar`), `mod/pom.xml must reference sr-sts-core-${VERSION}.jar`);
  assert(pomSrc.includes(`<finalName>sr-sts-${VERSION}</finalName>`), `mod/pom.xml finalName must be sr-sts-${VERSION}`);

  console.log(`[2/8] Version ${VERSION} metadata, ModTheSpire.json schema, BaseMod 5.56.0, and allowlisted URLs verified.`);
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

function verifyExactIdSet(actualKeys, expectedIds, label) {
  const keys = [...actualKeys].sort();
  const expected = [...expectedIds].sort();
  assert(
    keys.length === expected.length && keys.every((k, i) => k === expected[i]),
    `${label} ID mismatch: found ${keys.length}, expected ${expected.length}`
  );
}

function assertTokenSpacing(text, contextLabel, validKeywords) {
  if (typeof text !== "string" || text.length === 0) return;

  // Enforce ASCII space padding around !D!, !B!, !M!, and [E] across all 4 locales.
  const dynRe = /![DBM]!|\[E\]/g;
  for (const m of text.matchAll(dynRe)) {
    const before = m.index > 0 ? text[m.index - 1] : " ";
    const after = m.index + m[0].length < text.length ? text[m.index + m[0].length] : " ";
    assert(
      before === " " && after === " ",
      `Unpadded StS token "${m[0]}" in ${contextLabel}: ${JSON.stringify(text)}`
    );
  }

  // Enforce Unicode/CJK-aware sr_sts:<keyword> lookup and space padding across all 4 locales.
  const kwRe = /sr_sts:([^\s,.;:!?()（）「」、。]+)/gu;
  for (const m of text.matchAll(kwRe)) {
    const token = m[1];
    if (validKeywords) {
      assert(validKeywords.has(token), `Unknown keyword token sr_sts:${token} in ${contextLabel}`);
    }
    const before = m.index > 0 ? text[m.index - 1] : " ";
    const after = m.index + m[0].length < text.length ? text[m.index + m[0].length] : " ";
    assert(
      before === " " && after === " ",
      `Unpadded keyword token "${m[0]}" in ${contextLabel}: ${JSON.stringify(text)}`
    );
  }
}

function verifyLocalization() {
  const legacyDir = path.join(ROOT, "mod/src/main/resources/localization");
  assert(!fs.existsSync(legacyDir), "Legacy mod/src/main/resources/localization/ must not exist; use srsts/localization/");

  const kwSetsByLocale = {};
  for (const file of LOCALE_FILES) {
    const refPath = path.join(ROOT, "mod/src/main/resources/srsts/localization", LOCALES[0], file);
    const ref = JSON.parse(fs.readFileSync(refPath, "utf8"));

    for (let i = 0; i < LOCALES.length; i++) {
      const loc = LOCALES[i];
      const p = path.join(ROOT, "mod/src/main/resources/srsts/localization", loc, file);
      assert(fs.existsSync(p), `Missing localization file: ${loc}/${file}`);
      const data = JSON.parse(fs.readFileSync(p, "utf8"));
      if (i > 0) {
        compareStructure(ref, data, `${loc}/${file}`);
      }

      if (file === "keywords.json") {
        assert(Array.isArray(data) && data.length === 16, `${loc}/keywords.json must have 16 keyword entries`);
        const set = new Set();
        for (const entry of data) {
          assert(typeof entry.PROPER_NAME === "string" && entry.PROPER_NAME.length > 0,
            `${loc}/keywords.json missing PROPER_NAME`);
          assert(Array.isArray(entry.NAMES) && entry.NAMES.length > 0,
            `${loc}/keywords.json missing NAMES for ${entry.PROPER_NAME}`);
          for (const n of entry.NAMES) {
            assert(typeof n === "string" && n.length > 0 && n === n.toLowerCase(),
              `${loc}/keywords.json NAMES entry must be strictly lowercase: ${n}`);
            set.add(n);
          }
          assert(typeof entry.DESCRIPTION === "string" && entry.DESCRIPTION.length > 0,
            `${loc}/keywords.json missing DESCRIPTION for ${entry.PROPER_NAME}`);
        }
        kwSetsByLocale[loc] = set;
      }

      if (file === "relics.json" || file === "ui.json" || file === "powers.json") {
        const raw = JSON.stringify(data);
        const canonical = CANONICAL_HUB_NAME[loc];
        assert(raw.includes(canonical), `${loc}/${file} must preserve canonical hub name "${canonical}"`);
      }
    }

    if (file === "cards.json") {
      verifyExactIdSet(Object.keys(ref), EXPECTED_CARD_IDS, "cards.json (36 cards)");
    } else if (file === "relics.json") {
      verifyExactIdSet(Object.keys(ref), EXPECTED_RELIC_IDS, "relics.json (10 relics)");
    } else if (file === "potions.json") {
      verifyExactIdSet(Object.keys(ref), EXPECTED_POTION_IDS, "potions.json (3 potions)");
    } else if (file === "powers.json") {
      verifyExactIdSet(Object.keys(ref), EXPECTED_POWER_IDS, "powers.json (8 powers)");
    }
  }

  // Validate dynamic variable (!D!, !B!, !M!), energy ([E]), and Unicode sr_sts:<keyword> spacing across ALL 4 locales.
  for (const loc of LOCALES) {
    const validKeywords = kwSetsByLocale[loc];
    const locDir = path.join(ROOT, "mod/src/main/resources/srsts/localization", loc);

    const cards = JSON.parse(fs.readFileSync(path.join(locDir, "cards.json"), "utf8"));
    for (const [id, card] of Object.entries(cards)) {
      assertTokenSpacing(card.DESCRIPTION, `${loc}/cards.json (${id})`, validKeywords);
      if (card.UPGRADE_DESCRIPTION) {
        assertTokenSpacing(card.UPGRADE_DESCRIPTION, `${loc}/cards.json (${id} UPGRADE)`, validKeywords);
      }
    }

    for (const fname of ["relics.json", "powers.json", "potions.json"]) {
      const obj = JSON.parse(fs.readFileSync(path.join(locDir, fname), "utf8"));
      for (const [id, entry] of Object.entries(obj)) {
        for (const d of entry.DESCRIPTIONS || []) {
          assertTokenSpacing(d, `${loc}/${fname} (${id})`, validKeywords);
        }
      }
    }

    const ui = JSON.parse(fs.readFileSync(path.join(locDir, "ui.json"), "utf8"));
    for (const [id, entry] of Object.entries(ui)) {
      for (const t of entry.TEXT || []) {
        assertTokenSpacing(t, `${loc}/ui.json (${id})`, validKeywords);
      }
    }
  }

  console.log("[3/8] 4-locale JSON parity (6 files x 4 locales, 8 powers), canonical hub naming, and strict token padding verified.");
}

function readZipEntries(zipPath) {
  const buf = fs.readFileSync(zipPath);
  let eocdOffset = -1;
  for (let i = buf.length - 22; i >= Math.max(0, buf.length - 65557); i--) {
    if (buf.readUInt32LE(i) === 0x06054b50) {
      eocdOffset = i;
      break;
    }
  }
  assert(eocdOffset >= 0, `Invalid ZIP/JAR: EOCD signature not found in ${path.basename(zipPath)}`);
  const totalEntries = buf.readUInt16LE(eocdOffset + 10);
  const cdOffset = buf.readUInt32LE(eocdOffset + 16);

  const entries = [];
  let cursor = cdOffset;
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

    assert(buf.readUInt32LE(localHeaderOffset) === 0x04034b50, `Invalid local header for ${entryName}`);
    const lNameLen = buf.readUInt16LE(localHeaderOffset + 26);
    const lExtraLen = buf.readUInt16LE(localHeaderOffset + 28);
    const dataStart = localHeaderOffset + 30 + lNameLen + lExtraLen;
    const compData = buf.subarray(dataStart, dataStart + compSize);

    let data;
    if (method === 0) {
      data = compData;
    } else if (method === 8) {
      data = zlib.inflateRawSync(compData);
    } else {
      throw new Error(`Unsupported ZIP compression method ${method} for ${entryName}`);
    }
    entries.push({ name: entryName, data });
  }
  return entries;
}

function verifyCoreJarJava8() {
  assert(fs.existsSync(CORE_JAR), `Missing core JAR: ${path.relative(ROOT, CORE_JAR)}`);
  const entries = readZipEntries(CORE_JAR);

  let classCount = 0;
  for (const entry of entries) {
    if (!entry.name.endsWith(".class")) {
      continue;
    }
    assert(entry.data.length >= 8, `Truncated class file ${entry.name}`);
    assert(entry.data.readUInt32BE(0) === 0xcafebabe, `Invalid Java class magic for ${entry.name}`);
    const major = entry.data.readUInt16BE(6);
    assert(major === 52, `Class ${entry.name} has major version ${major}, expected 52 (Java 8)`);
    classCount++;
  }

  // Enforce zero java.awt / javax.imageio imports inside core/src/main.
  for (const file of walkFiles(path.join(ROOT, "core/src/main"))) {
    if (!file.endsWith(".java")) continue;
    const src = fs.readFileSync(file, "utf8");
    const rel = path.relative(ROOT, file);
    assert(!/\bjava\.awt\b/.test(src), `Forbidden java.awt reference in ${rel}`);
    assert(!/\bjavax\.imageio\b/.test(src), `Forbidden javax.imageio reference in ${rel}`);
  }

  assert(classCount > 0, "No .class files found inside core JAR");
  console.log(`[4/8] Core JAR bytecode verified (${classCount} classes, all major version 52, zero AWT/ImageIO).`);
}

function stripJavaCommentsAndStrings(src) {
  let out = "";
  let i = 0;
  let hasTextBlock = false;
  while (i < src.length) {
    const ch = src[i];
    const next = src[i + 1];
    if (ch === "/" && next === "/") {
      i += 2;
      while (i < src.length && src[i] !== "\n") {
        i++;
      }
      continue;
    }
    if (ch === "/" && next === "*") {
      i += 2;
      while (i < src.length && !(src[i] === "*" && src[i + 1] === "/")) {
        if (src[i] === "\n") out += "\n";
        i++;
      }
      i += 2;
      continue;
    }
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
    { name: "Java 16+ record", re: /\b(?:public|protected|private|static|final)?\s*record\s+[A-Z]\w*\s*\(/ },
    { name: "pattern instanceof", re: /\binstanceof\s+[A-Z][A-Za-z0-9_$.]*\s+[a-z_][A-Za-z0-9_]*\b/ },
    { name: "List.of(", re: /\bList\.of\s*\(/ },
    { name: "Map.of(", re: /\bMap\.of\s*\(/ },
    { name: "Set.of(", re: /\bSet\.of\s*\(/ },
    { name: "List.copyOf(", re: /\bList\.copyOf\s*\(/ },
    { name: "Set.copyOf(", re: /\bSet\.copyOf\s*\(/ },
    { name: "Map.copyOf(", re: /\bMap\.copyOf\s*\(/ },
    { name: "Map.entry(", re: /\bMap\.entry\s*\(/ },
    { name: "Optional.isEmpty(", re: /\boptional\w*\.isEmpty\s*\(/i },
    { name: "Optional.orElseThrow()", re: /\.orElseThrow\s*\(\s*\)/ },
    { name: "String.isBlank(", re: /\.isBlank\s*\(/ },
    { name: "String.strip(", re: /\.strip(?:Leading|Trailing)?\s*\(/ },
    { name: "String.repeat(", re: /\.repeat\s*\(/ },
    { name: "String.lines(", re: /\.lines\s*\(/ },
    { name: "String.indent(", re: /\.indent\s*\(/ },
    { name: "String.transform(", re: /\.transform\s*\(/ },
    { name: "String.formatted(", re: /\.formatted\s*\(/ },
    { name: "Files.readString(", re: /\bFiles\.readString\s*\(/ },
    { name: "Files.writeString(", re: /\bFiles\.writeString\s*\(/ },
    { name: "Path.of(", re: /\bPath\.of\s*\(/ },
    { name: "Stream.toList()", re: /\.toList\s*\(/ },
    { name: "Collectors.toUnmodifiable*", re: /\bCollectors\.toUnmodifiable\w+\s*\(/ },
    { name: "Predicate.not(", re: /\bPredicate\.not\s*\(/ },
    { name: "java.net.http", re: /\bjava\.net\.http\b/ },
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
  console.log(`[5/8] Java 8 source compatibility scan passed (${scanned} .java files clean).`);
}

function verifyModApiInvariants() {
  const modJavaRoot = path.join(ROOT, "mod/src/main/java/com/hoshivel/srsts/mod");
  const cardDir = path.join(modJavaRoot, "cards");
  const relicDir = path.join(modJavaRoot, "relics");
  const potionDir = path.join(modJavaRoot, "potions");
  const powerDir = path.join(modJavaRoot, "powers");

  let spireInitializers = 0;
  let openUriCalls = 0;
  for (const file of walkFiles(path.join(ROOT, "mod/src"))) {
    if (!file.endsWith(".java")) continue;
    const rel = path.relative(ROOT, file).replace(/\\/g, "/");
    const raw = fs.readFileSync(file, "utf8");
    const { code } = stripJavaCommentsAndStrings(raw);

    if (/@SpireInitializer\b/.test(code)) {
      spireInitializers++;
    }
    const uriMatches = code.match(/\bGdx\.net\.openURI\s*\(/g) || [];
    if (uriMatches.length > 0) {
      assert(
        rel.endsWith("/SrStsMod.java") && uriMatches.length === 1,
        `Gdx.net.openURI() must appear strictly once inside SrStsMod.openAllowedUrl (found ${uriMatches.length} in ${rel})`
      );
      openUriCalls += uriMatches.length;
    }
    assert(!/\bgetPotionStrings\s*\(/.test(code), `Plural StS API typo getPotionStrings() in ${rel} (must be singular getPotionString)`);
    assert(!/\bgetUIStrings\s*\(/.test(code), `Plural StS API typo getUIStrings() in ${rel} (must be singular getUIString)`);
    assert(!/\bcom\.evacipated\.cardcrawl\.mod\.stslib\b/.test(raw), `Forbidden StSLib import in ${rel}`);
    assert(!/\bZONE_COUNT\s*=\s*3\b/.test(code), `Stale ZONE_COUNT = 3 found in ${rel}`);
  }
  assert(spireInitializers === 1, `Expected exactly 1 @SpireInitializer in mod/src, found ${spireInitializers}`);
  assert(openUriCalls === 1, `Expected exactly 1 Gdx.net.openURI() call across mod/src, found ${openUriCalls}`);

  // Enforce ZONE_COUNT = 5 in TerrainBattlefield.java.
  const bfSrc = fs.readFileSync(
    path.join(ROOT, "core/src/main/java/com/hoshivel/srsts/core/TerrainBattlefield.java"), "utf8"
  );
  assert(/\bZONE_COUNT\s*=\s*5\b/.test(bfSrc), "TerrainBattlefield must define ZONE_COUNT = 5");

  // Verify every concrete Card, Relic, and Potion implements makeCopy() returning new <ExactClassName>().
  const verifyMakeCopyDir = (dir, expectedCount, suffix, abstractBase) => {
    const files = fs.readdirSync(dir).filter((f) => f.endsWith(".java") && f !== abstractBase);
    assert(files.length === expectedCount, `Expected ${expectedCount} concrete classes in ${path.relative(ROOT, dir)}, found ${files.length}`);
    for (const f of files) {
      const className = f.replace(/\.java$/, "");
      assert(className.endsWith(suffix), `Unexpected class name ${className} in ${dir}`);
      const src = fs.readFileSync(path.join(dir, f), "utf8");
      const re = new RegExp(`makeCopy\\s*\\(\\s*\\)\\s*\\{[\\s\\S]*?return\\s+new\\s+${className}\\s*\\(\\s*\\)\\s*;`);
      assert(re.test(src), `${className}.makeCopy() must return new ${className}()`);
    }
  };

  verifyMakeCopyDir(cardDir, 36, "Card", "AbstractSrCard.java");
  verifyMakeCopyDir(relicDir, 10, "Relic", "AbstractSrRelic.java");
  verifyMakeCopyDir(potionDir, 3, "Potion", "AbstractSrPotion.java");

  // Verify all 8 custom powers never call vanilla loadRegion(...).
  const powerFiles = fs.readdirSync(powerDir).filter((f) => f.endsWith(".java"));
  assert(powerFiles.length === 9, `Expected AbstractSrPower + 8 concrete powers, found ${powerFiles.length}`);
  for (const f of powerFiles) {
    const { code } = stripJavaCommentsAndStrings(fs.readFileSync(path.join(powerDir, f), "utf8"));
    assert(!/\bloadRegion\s*\(/.test(code), `Forbidden vanilla loadRegion() in mod/powers/${f}`);
  }

  // Verify SrStsMod mirrors per-target reaction damage, 4-arg keywords, vitals sync, and Stun/Freeze intent skip.
  const modSrc = fs.readFileSync(path.join(modJavaRoot, "SrStsMod.java"), "utf8");
  assert(modSrc.includes("event.getPerTargetDamage()"), "SrStsMod must mirror reaction damage via event.getPerTargetDamage()");
  assert(modSrc.includes("BaseMod.addKeyword(MOD_ID,"), "SrStsMod must call 4-arg BaseMod.addKeyword(MOD_ID, ...)");
  assert(modSrc.includes("syncEnemyVitals("), "SrStsMod must sync live enemy HP/Block via syncEnemyVitals()");
  const stunSrc = fs.readFileSync(path.join(modJavaRoot, "StunnedMoves.java"), "utf8");
  assert(stunSrc.includes("AbstractMonster.Intent.STUN") && modSrc.includes("STUNNED_MOVES.stun("), "SrStsMod must apply STUN intent on Wall Slam and Permafrost Shatter");
  assert(modSrc.includes("STUNNED_MOVES.wakeAll("), "SrStsMod must give stunned bosses their interrupted move back");

  console.log("[6/8] BaseMod / StS API invariants verified (36 cards, 10 relics, 3 potions, 8 powers, single openURI, makeCopy, 5 zones).");
}

function verifyPublicBoundaries() {
  const all = walkFiles(ROOT);
  const badJarPatterns = ["desktop-1.0.jar", "modthespire.jar", "basemod.jar"];

  // Build private-repo and non-canonical-hub patterns dynamically so this verifier stays clean.
  const privateRepos = [
    ["hoshi", "deploy"],
    ["hoshi", "data"],
    ["hoshi", "identity"],
    ["hoshi", "admin"],
    ["hoshi", "mail"],
    ["hoshi", "svc"],
    ["hoshi", "platform", "sdk"],
    ["hoshi", "platform", "standards"],
    ["workspace", "previews"],
    ["ai", "pipe"],
  ].map((parts) => new RegExp(`\\b${parts.join("-")}\\b`, "i"));

  const nonCanonicalHub = [
    new RegExp("\\b" + "world" + "\\s+" + "tree" + "\\b", "i"),
    new RegExp("\u4e16\u754c" + "\u6a39"),
    new RegExp("\u4e16\u754c" + "\u6811"),
  ];

  const leakPatterns = [
    /\b10\.\d{1,3}\.\d{1,3}\.\d{1,3}\b/,
    /\b192\.168\.\d{1,3}\.\d{1,3}\b/,
    /\b172\.(1[6-9]|2\d|3[01])\.\d{1,3}\.\d{1,3}\b/,
    /-----BEGIN [A-Z ]*PRIVATE KEY-----/,
    /\bghp_[A-Za-z0-9]{20,}\b/,
    /\bAKIA[0-9A-Z]{16}\b/,
    ...PATH_LEAK_REGEXES,
    ...privateRepos,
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
    if (rel === "scripts/verify-mod.mjs") continue;
    for (const re of leakPatterns) {
      assert(!re.test(text), `Potential private/path/secret leak matching ${re} in ${rel}`);
    }
    for (const re of nonCanonicalHub) {
      assert(!re.test(text), `Non-canonical world hub name matching ${re} in ${rel} (must use Shattered Realms Tree / \u788e\u754c\u6a39 / \u788e\u754c\u6811)`);
    }
  }

  // Ensure SrLinks.java only defines exact allowlisted HTTPS URLs.
  const srLinksSrc = fs.readFileSync(path.join(ROOT, "core/src/main/java/com/hoshivel/srsts/core/SrLinks.java"), "utf8");
  const foundUrls = srLinksSrc.match(/https?:\/\/[^"\s]+/g) || [];
  assert(foundUrls.length === ALLOWED_URLS.size, `Unexpected URL count in SrLinks.java: ${foundUrls.length} != ${ALLOWED_URLS.size}`);
  for (const u of foundUrls) {
    assert(ALLOWED_URLS.has(u), `Unallowlisted URL in SrLinks.java: ${u}`);
  }
  console.log("[7/8] Public-repo boundary, canonical hub name, path leak, private sibling repo, and secret/JAR scan passed.");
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
    local.writeUInt16LE(0x0800, 6);
    local.writeUInt16LE(8, 8);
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

function scanArchiveForPathLeaks(archivePath) {
  const archiveLabel = path.relative(ROOT, archivePath).replace(/\\/g, "/");
  const entries = readZipEntries(archivePath);
  for (const entry of entries) {
    for (const re of PATH_LEAK_REGEXES) {
      assert(!re.test(entry.name), `Path leak in archive entry name ${archiveLabel}:${entry.name}`);
    }
    if (entry.name.endsWith(".png") || entry.name === "scripts/verify-mod.mjs") {
      continue;
    }
    const text = entry.data.toString("latin1");
    for (const re of PATH_LEAK_REGEXES) {
      assert(!re.test(text), `Path leak matching ${re} inside ${archiveLabel}:${entry.name}`);
    }
  }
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

  // Remove stale version archives inside dist/ before writing current release artifacts.
  for (const existing of fs.readdirSync(DIST_DIR)) {
    if ((existing.startsWith("sr-sts-") && existing.endsWith(".zip") && existing !== zipName)
        || (existing.startsWith("sr-sts-core-") && existing.endsWith(".jar") && existing !== jarName)) {
      fs.unlinkSync(path.join(DIST_DIR, existing));
    }
  }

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

  // Audit both packaged release archives for any embedded devbox path leaks.
  scanArchiveForPathLeaks(zipPath);
  scanArchiveForPathLeaks(distJarPath);

  const sums = [
    `${sha256File(zipPath)}  ${zipName}`,
    `${sha256File(distJarPath)}  ${jarName}`,
  ].join("\n") + "\n";
  fs.writeFileSync(path.join(DIST_DIR, "SHA256SUMS.txt"), sums, "utf8");

  console.log(`[8/8] Packaged & archive-scanned dist/${zipName}, dist/${jarName}, and dist/SHA256SUMS.txt (${entries.length} source files).`);
}

verifyPngAssets();
verifyMetadataVersions();
verifyLocalization();
verifyCoreJarJava8();
verifyJava8SourceCompatibility();
verifyModApiInvariants();
verifyPublicBoundaries();
packageDist();
console.log("ALL VERIFICATIONS PASSED.");
