# Shattered Realms: Terrain Weaver (`sr-sts`)

[✦ 碎界官網](https://sr.hoshivel.com/?utm_source=sr_sts&utm_medium=readme) · [▶ 網頁免登入試玩](https://demo.sr.hoshivel.com/?utm_source=sr_sts&utm_medium=readme) · [Minecraft (sr-mc)](https://github.com/Hoshivel/sr-mc) · [2D 微縮版 (sr-mini)](https://github.com/Hoshivel/sr-mini) · [互動桌布 (sr-wallpaper)](https://github.com/Hoshivel/sr-wallpaper)

《碎界》（Shattered Realms）衍生的 **Slay the Spire** Java 8 / **ModTheSpire + BaseMod** 模組 **「碎界織地者：地形槽位與元素連鎖」**（`sr_sts` v0.1.0）。將《碎界》的核心地形戰術濃縮為戰鬥上方的 **3 槽位元素地形帶**、**6 大元素／位移連鎖反應**、**16 張無色織地卡牌** 與 **4 件主題遺物**，並提供完整 `eng` / `zhs` / `zht` / `jpn` 四語支援。

> **English Summary:** *Shattered Realms: Terrain Weaver (`sr-sts` v0.1.0)* is a Java 8 ModTheSpire + BaseMod mod for *Slay the Spire* featuring a deterministic 3-zone elemental terrain strip (`core/`), 6 elemental/positional reactions, 16 cards, 4 relics, deterministic procedural PNG art, and full 4-locale parity (`eng`/`zhs`/`zht`/`jpn`). Copyrighted game JARs (`desktop-1.0.jar`, `ModTheSpire.jar`, `BaseMod.jar`) are never bundled in this public Apache-2.0 repository.

---

## 核心機制：3 槽位元素地形帶與 6 大反應

戰場分為 **左翼（Zone 0）**、**中央（Zone 1）**、**右翼（Zone 2）** 三個槽位，可容納 `FLAME`（烈焰）、`FROST`（寒霜）、`WALL`（石牆）、`VINE`（荊棘）與覆蓋狀態 `STEAM_CLOUD`（蒸氣雲）。

| 反應 ID | 中文名稱 | 觸發條件 | 效果摘要 |
| --- | --- | --- | --- |
| `WILDFIRE_SPREAD` | 野火蔓延 | 對已有 `FLAME` 的槽位再次施加烈焰（或燃爆波及相鄰格） | 蔓延至相鄰空槽或荊棘槽並造成 `4` 點擴散傷害（受 `餘燼透鏡` 加成） |
| `VINE_BURN_DETONATION` | 荊棘燃爆 | 對 `VINE` 槽位或帶荊棘狀態敵人施加烈焰 | 清除荊棘、造成 `10` 點爆燃傷害並嘗試向相鄰槽位蔓延野火 |
| `FROST_FREEZE_SHATTER` | 寒霜碎裂 | 寒霜層數達 `2` 層凍結敵人後再次施加寒霜／碎冰 | 重置寒霜並造成 `8` 點額外碎裂傷害（受 `寒冰核心`／`永凍核心` 加成） |
| `STEAM_CLOUD` | 蒸氣雲 | `FLAME` 與 `FROST` 在同一槽位碰撞（雙向皆可） | 清除雙方地形、生成 `2` 回合蒸氣雲並對槽位敵人施加 `2` 回合虛弱 |
| `RIFT_WALL_SLAM` | 界躍撞牆 | 將敵人推向設有 `WALL` 的相鄰槽位 | 留在原槽位、造成 `6` 點撞牆傷害並施加 `2` 回合易傷 |
| `RIFT_EDGE_FALL` | 界躍墜界 | 將敵人向左推出 Zone `0` 或向右推出 Zone `2` | 鉗制於邊界槽位並造成 `6` 點墜界傷害（受 `碎界之種` 加成） |

---

## 16 張卡牌一覽

| 卡牌 ID | 英文名稱 | 繁中名稱 | 稀有度 | 類型 | 目標 | 費用（升級） | 傷害（升級） | 格擋（升級） | 魔法（升級） | 地形／推離 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| `sr_sts:SparkStrike` | Spark Strike | 火星打擊 | BASIC | ATTACK | ENEMY | 1 (1) | 6 (9) | — | 2 (3) | `FLAME` |
| `sr_sts:FrostWard` | Frost Ward | 寒霜守禦 | BASIC | SKILL | SELF | 1 (1) | — | 5 (8) | 2 (3) | `FROST` |
| `sr_sts:RiftShove` | Rift Shove | 界躍推擊 | BASIC | ATTACK | ENEMY | 1 (1) | 4 (7) | — | 1 (2) | Push `+1` |
| `sr_sts:ThornSprout` | Thorn Sprout | 荊棘萌發 | BASIC | SKILL | ENEMY | 1 (1) | — | 3 (5) | 2 (3) | `VINE` |
| `sr_sts:CinderSweep` | Cinder Sweep | 餘燼橫掃 | COMMON | ATTACK | ALL_ENEMY | 1 (1) | 5 (8) | — | 2 (3) | `FLAME` |
| `sr_sts:GlacialLance` | Glacial Lance | 冰槍貫穿 | COMMON | ATTACK | ENEMY | 1 (1) | 7 (10) | — | 2 (3) | `FROST` |
| `sr_sts:StoneBulwark` | Stone Bulwark | 石壁堡壘 | COMMON | SKILL | SELF | 1 (1) | — | 7 (10) | 2 (3) | `WALL` |
| `sr_sts:GalePulseLeft` | Gale Pulse | 疾風脈衝 | COMMON | ATTACK | ENEMY | 1 (1) | 5 (8) | — | 1 (2) | Push `-1` |
| `sr_sts:BriarSnare` | Briar Snare | 蔓棘束縛 | COMMON | SKILL | ENEMY | 1 (1) | — | 4 (6) | 2 (3) | `VINE` |
| `sr_sts:WildfireArc` | Wildfire Arc | 野火弧光 | UNCOMMON | ATTACK | ALL_ENEMY | 2 (2) | 10 (14) | — | 2 (3) | `FLAME` |
| `sr_sts:MistVeil` | Mist Veil | 蒸氣帷幕 | UNCOMMON | SKILL | SELF | 1 (1) | — | 8 (11) | 2 (3) | `FLAME`+`FROST` |
| `sr_sts:RiftRam` | Rift Ram | 界躍衝撞 | UNCOMMON | ATTACK | ENEMY | 2 (1) | 9 (12) | — | 2 (3) | `WALL` + Push `+1` |
| `sr_sts:ShatterSpike` | Shatter Spike | 碎冰尖刺 | UNCOMMON | ATTACK | ENEMY | 1 (1) | 6 (9) | — | 8 (12) | `FROST` (Shatter) |
| `sr_sts:SolarCataclysm` | Solar Cataclysm | 日冕災變 | RARE | ATTACK | ALL_ENEMY | 2 (2) | 12 (16) | — | 3 (4) | `VINE`→`FLAME` |
| `sr_sts:PermafrostCore` | Permafrost Core | 永凍核心 | RARE | POWER | SELF | 2 (1) | — | — | 4 (6) | `FROST` (+Shatter) |
| `sr_sts:ShatteredConvergence` | Shattered Convergence | 碎界匯流 | RARE | SKILL | ALL_ENEMY | 3 (2) | — | 10 (14) | 2 (3) | `WALL`+`FLAME`+Push `+1` |

---

## 4 件遺物一覽

| 遺物 ID | 英文名稱 | 繁中名稱 | 稀有度 | 效果 |
| --- | --- | --- | --- | --- |
| `sr_sts:AstrolabeShard` | Astrolabe Shard | 星盤碎片 | COMMON | 戰鬥開始時在中央槽位播下 2 回合荊棘；每回合首次觸發反應獲得 3 點格擋 |
| `sr_sts:CinderLens` | Cinder Lens | 餘燼透鏡 | UNCOMMON | 野火蔓延與荊棘燃爆額外造成 4 點傷害 |
| `sr_sts:GlacialCore` | Glacial Core | 寒冰核心 | UNCOMMON | 寒霜碎裂額外造成 5 點傷害 |
| `sr_sts:ShatteredSeed` | Shattered Seed | 碎界之種 | RARE | 蒸氣雲反應給予 4 點格擋；界躍撞牆與界躍墜界額外造成 4 點傷害 |

---

## 建置與驗證狀態

```sh
# 1. 建置純 Java 8 核心並執行 JUnit 4 測試
gradle --no-daemon -p core test build

# 2. 產生或驗證決定性 PNG 素材
node scripts/gen-assets.mjs --check

# 3. 驗證 ModTheSpire.json、四語對齊、Java 8 位元組碼 (major 52)、公開邊界並打包 dist/
node scripts/verify-mod.mjs
(cd dist && sha256sum -c SHA256SUMS.txt)
```

| 驗證項目 | 狀態 | 說明 |
| --- | --- | --- |
| `core/` Java 8 核心建置 | ✅ 通過 | `core/build/libs/sr-sts-core-0.1.0.jar`，全部 `.class` 經二進位驗證為 major version `52` |
| JUnit 4 確定性測試套件 | ✅ 通過 | 涵蓋 6 大反應、邊界條件、16 張卡牌／4 件遺物、`SrLinks` 白名單與多回合重播確定性 |
| 決定性 PNG 素材（25 張） | ✅ 通過 | 徽章（32×32）、4 遺物＋4 輪廓（128×128）、16 卡圖（250×190）位元組級可重現 |
| 四語 JSON 結構對齊 | ✅ 通過 | `eng` / `zhs` / `zht` / `jpn` 的 `cards` / `relics` / `powers` / `ui` 鍵值與陣列長度完全一致 |
| `mod/` 實編譯與實機啟動 | ⏳ 待本機 JAR | 公開倉庫不附帶遊戲 JAR，須由使用者備妥 `mod/lib/*.jar` 後驗證（詳見 [`docs/publishing.md`](./docs/publishing.md)） |

---

## 碎界衍生生態導航

| 倉庫 | 定位與連結 |
| --- | --- |
| `sr-demo` | 瀏覽器免登入試玩離線戰術 Demo（<https://demo.sr.hoshivel.com/?utm_source=sr_sts&utm_medium=readme> · <https://github.com/Hoshivel/sr-demo>） |
| `sr-mini` | 2D 微縮版輕量戰術體驗（<https://github.com/Hoshivel/sr-mini>） |
| `sr-wallpaper` | 碎界互動桌布專案（<https://github.com/Hoshivel/sr-wallpaper>） |
| `sr-mc` | Minecraft Java Edition `1.7.10`／`1.12.2`／`1.16.5–26.4`（<https://github.com/Hoshivel/sr-mc>） |
| `sr-dst` | Don't Starve Together 衍生模組（<https://github.com/Hoshivel/sr-dst>） |
| `sr-balatro` | Balatro 衍生模組（<https://github.com/Hoshivel/sr-balatro>） |
| `sr-mindustry` | Mindustry 衍生模組（<https://github.com/Hoshivel/sr-mindustry>） |
| `sr-terraria` | Terraria 衍生模組（<https://github.com/Hoshivel/sr-terraria>） |
| `sr-stardew` | Stardew Valley 衍生模組（<https://github.com/Hoshivel/sr-stardew>） |
| `sr-sts` | Slay the Spire 衍生模組（<https://github.com/Hoshivel/sr-sts>） |

---

## 相關連結與授權

- 官方網站：<https://sr.hoshivel.com/?utm_source=sr_sts&utm_medium=readme>
- 問題回報：<https://github.com/Hoshivel/sr-sts/issues>
- 發布與實機驗證指南：[`docs/publishing.md`](./docs/publishing.md)
- 授權條款：[Apache License 2.0](./LICENSE)
