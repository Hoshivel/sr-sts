# Shattered Realms: Terrain Weaver (`sr-sts` v1.0.0)

[✦ 碎界官網](https://sr.hoshivel.com/?utm_source=sr_sts&utm_medium=readme) · [▶ 網頁免登入試玩](https://demo.sr.hoshivel.com/?utm_source=sr_sts&utm_medium=readme) · [Hoshivel](https://hoshivel.com/?utm_source=sr_sts&utm_medium=readme) · [問題回報](https://github.com/Hoshivel/sr-sts/issues)

《碎界》（Shattered Realms）衍生的 **Slay the Spire** Java 8 / **ModTheSpire + BaseMod** 模組 **「碎界織地者：地形槽位與元素連鎖」**（`sr_sts` **v1.0.0**）。在 **碎界樹**（Shattered Realms Tree）的靈脈之上，將《碎界》的地形連鎖戰術化為戰鬥上方的 **5 槽位立體元素戰場（含高地 `+1`／深淵 `-1` 高低差）**、**即時懸停連鎖預覽 HUD**、**6 大元素與位移連鎖反應**、橫跨 **5 位《碎界》英雄流派的 36 張無色織地卡牌**、**10 件機制遺物**、**3 瓶元素藥水**、**8 種自訂能力** 與 **8 關可解戰術試煉（`24/24★` 全排列 DFS 驗證）**，並提供完整 `eng` / `zhs` / `zht` / `jpn` 四語支援與 85 張決定性手繪風格像素美術。

> **English Summary:** *Shattered Realms: Terrain Weaver (`sr-sts` v1.0.0)* is a Java 8 ModTheSpire + BaseMod mod for *Slay the Spire* featuring a deterministic 5-zone interactive elemental terrain battlefield with elevation (`+1` High Ground / `0` Low / `-1` Chasm), live hover chain-reaction preview HUD, 6 canonical reactions, 36 cards across all 5 *Shattered Realms* hero archetypes, 10 relics, 3 elemental potions, 8 custom powers, 8 exhaustive-DFS-verified Tactical Trials (`24/24★`), 85 deterministic painterly pixel-art PNGs, and exact 4-locale parity (`eng`/`zhs`/`zht`/`jpn`) under the **Shattered Realms Tree**. Copyrighted game JARs (`desktop-1.0.jar`, `ModTheSpire.jar`, `BaseMod.jar`) are never bundled in this public Apache-2.0 repository.

---

## 核心機制：5 槽位立體地形戰場與 6 大反應

戰場分為 **Z0 遠左**、**Z1 左翼**、**Z2 中央**、**Z3 右翼**、**Z4 遠右** 五個戰術槽位，每格具備地形高低差（`+1` **高地** 攻擊傷害 `+25%`，`0` 平地，`-1` **深淵** 推入觸發 `12` 點墜淵傷害與 `2` 層易傷）與元素地形（`FLAME` 烈焰、`FROST` 寒霜、`VINE` 荊棘、`WALL` 石牆、`ASH` 灰燼、`STORM` 雷暴，外加覆蓋層 `STEAM` 蒸氣帷幕）。獨行頭目與菁英預設生成於中央 `Z2`，杜絕首回合墜崖逃課。

懸停任意織地卡牌時，戰鬥上方的 `TerrainHudWidget` 會即時呼叫 `TerrainBattlefield.previewCardPlay(...)` 繪製連鎖弧線、受影響槽位高亮、預計傷害／格擋增減與斬殺提示。

| 反應 ID | 繁中名稱（與 `zht/ui.json` 一致） | 觸發條件 | 效果摘要 |
| --- | --- | --- | --- |
| `WILDFIRE` | 野火 | `FLAME` 擊中 `VINE` 槽或已有 `FLAME` 槽 | `10` 點爆燃並向相鄰格蔓延 `5` 點野火傷害與燃燒層數（受 `餘燼火石`／`餘燼透鏡` 加成） |
| `STEAM_MELTDOWN` | 蒸氣熔解 | `FLAME` 與 `FROST` 在同槽碰撞（雙向皆可） | 清除雙方地形，生成 `2` 回合蒸氣帷幕並施加 `2` 易傷與 `1` 虛弱（受 `碎界之種` 加成） |
| `PERMAFROST_SHATTER` | 永凍碎裂 | 敵人累積 `3` 層 `霜印`（或以 `碎冰尖刺` 提前引爆） | 凍結跳過敵人本回合行動（`STUN` 意圖）並爆裂造成 `14` 點重創傷害（受 `寒冰核心`／`霜華永眠` 加成） |
| `BRIAR_BIND` | 荊棘束縛 | `界躍` 將敵人推入 `VINE` 槽 | 截停位移、造成 `8` 點傷害並施加 `蔓棘纏根` 與流血（受 `荊棘印戒`／`荊甲壁壘` 加成） |
| `WALL_SLAM` | 撞牆 | `界躍` 將敵人推向 `WALL` 槽或戰場邊界 | 造成 `10` 點重擊、暈眩跳過本回合行動（`STUN` 意圖）並施加 `2` 層易傷（受 `碎界之種` 加成） |
| `ELECTRIFIED_MIST` | 帶電迷霧 | `STORM` 或 `ASH` 觸及 `STEAM` 或 `FROST` | 沿所有相連導電槽位串聯電弧造成 `9` 點雷電傷害（受 `風暴羅盤` 延伸射程與增傷） |

---

## 五大英雄流派 36 張卡牌一覽

所有卡牌皆以無色共享池可選接入（`ModPanel` 可切換 `enableSharedPool`、`showTerrainHud`、`enablePotions`）。為確保在原版 *Slay the Spire* 無色卡池（`srcColorlessCardPool` 僅抽取 `UNCOMMON` 與 `RARE`）中全數可取得，`AbstractSrCard` 會將基礎／普通稀有度規格映射為 `UNCOMMON` 註冊。全部 36 張卡皆具備升級 `Card+` 數值與專屬 `250×190` 手繪風格像素卡圖（名稱與 `zht/cards.json` 1:1 對齊）：

- **白棠（寒霜控制與三層永凍碎裂，7 張）**：`FrostWard` 寒霜守禦、`GlacialLance` 寒鋒冰錐、`BlizzardApproaches` 風雪欲來、`CrystalGuard` 冰晶守護、`ShatterSpike` 碎冰尖刺、`WhiteLotusHymn` 白蓮聖詠、`EternalFrost` 霜華永眠
- **赤炎（野火蔓延與鳳凰重生，7 張）**：`SparkStrike` 火星打擊、`CinderSweep` 餘燼橫掃、`BlazingStarlance` 炎星貫槍、`EmberReclaim` 餘燼回收、`WildfireArc` 野火弧光、`FlameBladeDescent` 炎刃降臨、`PhoenixAscension` 鳳凰涅槃
- **暗影（界躍位移、深淵墜落與高地狙擊，7 張）**：`RiftShove` 界躍推擊、`GalePulseLeft` 疾風脈衝、`VantageLeap` 制高躍升、`ShadowBlade` 暗影雙刃、`RiftRam` 界躍衝撞、`AbyssalSnipe` 深淵狙擊、`AllShadowsAsOne` 萬影歸一
- **青蘿（荊棘纏根、續航與荊甲壁壘，7 張）**：`ThornSprout` 荊棘萌發、`BriarSnare` 蔓棘束縛、`StoneBulwark` 石壁堡壘、`VenomPierce` 毒荊貫穿、`ParasiticSpread` 寄生蔓延、`ThornBulwark` 荊甲壁壘、`StarDevouringBramble` 噬星荊棘
- **灰燼（灰燼煉金、蒸氣／雷暴催化與碎界樹匯流，8 張）**：`AshCatalyst` 灰燼催化、`StormConduit` 雷暴導管、`MistVeil` 蒸氣帷幕、`CinderMistAlchemy` 燼霧煉成、`TempestArc` 風暴電弧、`SolarCataclysm` 日冕災變、`ShatteredConvergence` 碎界匯流、`WorldTreeSanctuary` 碎界樹聖域

---

## 10 件遺物、3 瓶藥水與 8 種自訂能力

### 10 件機制遺物
> 註：`AstrolabeShard`（星盤碎片）在核心型錄歸類為起始型遺物（`STARTER`），於原版 *Slay the Spire* 共享池註冊為 `COMMON` 階級，以確保所有原版角色皆可在局內正常取得（原版 `initializeRelicList()` 會略過 `STARTER`）。

| 遺物 ID | 英文名稱 | 繁中名稱（`zht/relics.json`） | 核心階級（StS 池） | 核心效果 |
| --- | --- | --- | --- | --- |
| `sr_sts:AstrolabeShard` | Astrolabe Shard | 星盤碎片 | STARTER（COMMON） | 開戰抬升 `Z2` 為高地並播下 `2` 回合荊棘；每回合首個元素反應獲得 `4` 點格擋 |
| `sr_sts:FrostplumHairpin` | Frostplum Hairpin | 霜棠玉簪 | COMMON | 開戰於 `Z0` 鋪設寒霜並施加 `1` 層霜印 |
| `sr_sts:EmberFlint` | Ember Flint | 餘燼火石 | COMMON | 開戰於 `Z4` 點燃烈焰；野火額外造成 `3` 點傷害 |
| `sr_sts:BrambleSignet` | Bramble Signet | 荊棘印戒 | COMMON | 荊棘束縛額外造成 `4` 點傷害並給予 `3` 點格擋 |
| `sr_sts:CinderLens` | Cinder Lens | 餘燼透鏡 | UNCOMMON | 野火爆燃與蔓延額外造成 `5` 點傷害 |
| `sr_sts:GlacialCore` | Glacial Core | 寒冰核心 | UNCOMMON | 永凍碎裂額外造成 `6` 點傷害並施加 `1` 層虛弱 |
| `sr_sts:ShatteredSeed` | Shattered Seed | 碎界之種 | RARE | 蒸氣熔解給予 `5` 點格擋；撞牆與墜淵額外造成 `5` 點傷害 |
| `sr_sts:StormCompass` | Storm Compass | 風暴羅盤 | RARE | 帶電迷霧額外造成 `5` 點傷害，且電弧串聯距離額外延伸 `1` 格 |
| `sr_sts:ShatteredRealmsCrown` | Shattered Realms Crown | 碎界王冠 | BOSS | 每回合開始額外獲得 `[E]`、開戰獲得 `2` 回合高地、全部 6 種元素反應傷害 `+3` |
| `sr_sts:AstralCrucible` | Astral Crucible | 星輝坩堝 | SHOP | 每回合限一次：觸發 `2` 種不同元素反應時，抽 `1` 張牌並獲得 `[E]` |

### 3 瓶元素藥水與 8 種自訂能力
- **元素藥水（`zht/potions.json`）**：`FrostbiteDraught`（霜蝕藥劑）、`WildfireFlask`（野火燒瓶）、`RiftShiftTonic`（界躍移位藥水）— 於 `receivePostInitialize()` 透過 `BaseMod.addPotion(...)` 註冊。
- **8 種自訂能力（`zht/powers.json`）**：`FrostMarkPower`（霜印）、`WildfirePower`（野火）、`BriarRootPower`（蔓棘纏根）、`HighGroundPower`（高地優勢 `+25%`）、`PhoenixEmberPower`（鳳凰餘燼，每場戰鬥限一次致死重生）、`EternalFrostPower`（霜華永眠）、`ThornBulwarkPower`（荊甲壁壘）、`ShatteredTreePower`（碎界樹庇佑）— 全數同時載入 `84×84`（`region128`）與 `32×32`（`region48`）自繪圖示，零孤立素材。

---

## 8 關可解戰術試煉（`24/24★`）

`core/` 內建 `TerrainTrialCatalog` 8 關戰術解謎試煉，涵蓋全部 6 大反應、高地增傷、深淵墜落與最終「碎界樹匯流」三反應連攜，並可直接於 `ModPanel` 互動切換關卡與執行即時 DFS 求解。每關均經 JUnit 4 窮舉驗證：

- **8 / 8 關皆可達成滿星 `3★`（總計 `24/24★`）**
- **0 個低於標準步數的捷徑（`subParShortcutCount == 0`）**
- **0 個繞過指定反應機制的暴力通關（`reactionBypassWinCount == 0`）**
- **8 / 8 關掛機直接結束回合必定戰敗（`verifyAfkLoses == true`）**

---

## 建置與驗證狀態

```sh
# 1. 生成或驗證全部 85 張決定性手繪風格 PNG 素材
npm run gen:assets
npm run check:assets

# 2. 建置純 Java 8 核心並執行 JUnit 4 完整測試套件（27 項測試含 8 關 24/24★ 試煉窮舉）
npm run build:core

# 3. 執行 8 階段完整性驗證並打包決定性 dist/ 產物（含 ZIP/JAR 路徑洩漏掃描）
npm test
(cd dist && sha256sum -c SHA256SUMS.txt)

# 4. 輸出 4 張 1280×720 視覺預覽總覽圖（預設輸出至 dist/previews）
npm run previews
```

| 驗證項目 | 狀態 | 說明 |
| --- | --- | --- |
| `core/` Java 8 核心建置 | ✅ 通過 | `core/build/libs/sr-sts-core-1.0.0.jar`，全部 `.class` 經二進位掃描為 major version `52`，且 `core/src/main` 零 `java.awt`/`javax.imageio` |
| JUnit 4 確定性測試與 8 關試煉 | ✅ 通過 | 27 項單元與回歸測試全數通過，涵蓋 5 槽位戰場、高低差、6 大反應、即時預覽、活體數值同步、36 卡／10 遺物／3 藥水／8 能力、`SrLinks` 白名單與 8/8 試煉 `24/24★` 防逃課窮舉 |
| 決定性手繪像素 PNG（85 張） | ✅ 通過 | 1 徽章（32×32）、36 卡圖（250×190）、10 遺物＋10 純白輪廓（128×128）、3 藥水（64×64）、16 能力圖示（84×84／32×32）、9 地形 HUD 圖示（48×48），零孤立檔案 |
| 四語 JSON 結構與語法對齊 | ✅ 通過 | `eng` / `zhs` / `zht` / `jpn` 的 6 份檔案鍵值完全對齊、小寫關鍵字、全部 `!D!`/`!B!`/`!M!`/`[E]`/`sr_sts:...` 空格對齊，保留 `碎界樹`／`碎界树`／`Shattered Realms Tree` 正名 |
| BaseMod / StS 靜態規則與公開邊界 | ✅ 通過 | 驗證全部 36 卡／10 遺物／3 藥水 `makeCopy()`、單數 `getPotionString`/`getUIString`、單一 `Gdx.net.openURI` 出口、無 `loadRegion()`、無敏感路徑／私有資訊／受版權保護 JAR（含 `dist/` 封裝包二進位掃描） |
| `mod/` 實編譯與實機啟動 | ⏳ 待本機 JAR | 公開倉庫不附帶受版權保護遊戲 JAR，須由使用者備妥 `mod/lib/*.jar`（BaseMod `5.56.0`）後以 Maven 編譯並實機驗證（詳見 [`docs/publishing.md`](./docs/publishing.md)） |

---

## 相關連結與授權

- 碎界官網：<https://sr.hoshivel.com/?utm_source=sr_sts&utm_medium=readme>
- 網頁免登入試玩：<https://demo.sr.hoshivel.com/?utm_source=sr_sts&utm_medium=readme>
- Hoshivel 入口：<https://hoshivel.com/?utm_source=sr_sts&utm_medium=readme>
- 問題回報：<https://github.com/Hoshivel/sr-sts/issues>
- 發布與實機驗證指南：[`docs/publishing.md`](./docs/publishing.md)
- 授權條款：[Apache License 2.0](./LICENSE)
