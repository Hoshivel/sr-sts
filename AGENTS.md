<!-- hoshivel:agent-rules v1 -> https://github.com/Hoshivel/workspace -->

# AGENTS.md — sr-sts

> 共通流程以 [workspace](https://github.com/Hoshivel/workspace) 的 `AGENTS.md`
> 為準；本檔只列本倉庫規則。外部貢獻者不需要 workspace，可略過 §0。

本倉庫為 **公開 Apache-2.0 專案**，提供《碎界》（Shattered Realms）的 *Slay the Spire* Java 8 / ModTheSpire + BaseMod 衍生模組 **「碎界織地者：地形槽位與元素連鎖」（`sr_sts` v1.0.0）**。

## 0. 開工前

1. 把 [workspace](https://github.com/Hoshivel/workspace) clone 到本倉庫的相鄰目錄，
   先讀其中的 `focus.md` 與 `AGENTS.md`；取不到就停止並說明。
2. 待辦與日誌寫在那個倉庫，不得在本倉庫另建副本。

## 開發與驗證指令

```sh
npm run gen:assets
npm run build:core
npm test
(cd dist && sha256sum -c SHA256SUMS.txt)
npm run previews
```

## 規則與邊界

- **嚴禁提交受版權保護的遊戲 JAR**：`desktop-1.0.jar`、`ModTheSpire.jar`、`BaseMod.jar` 僅能由使用者本機放進 `mod/lib/`（已加入 `.gitignore`），絕不可進入 Git 或 Release。
- **Java 8 位元組碼嚴格相容**：`core/` 與 `mod/` 皆不得使用 Java 9+ 語法與 API（禁止 `var`、`List.of`/`Map.of`/`Set.of`、`record`、pattern `instanceof`、`String.isBlank`/`strip`/`repeat`/`lines`/`indent`/`transform`/`formatted`、`Path.of`、`Files.readString`/`writeString`、`Collectors.toUnmodifiable*`、`Predicate.not` 等）；`core/build/libs/sr-sts-core-1.0.0.jar` 內全部 `.class` 必須為 major version `52`，且 `core/src/main` 禁用 `java.awt` 與 `javax.imageio`。
- **Slay the Spire / BaseMod API 紀律**：
  - 維持單數 `getPotionString(id)`／`getUIString(id)`，並於 `receiveEditStrings()` 先載入 `eng` 作為防 NPE 後備再覆蓋目標語系；全部四語的 `!D!`、`!B!`、`!M!`、`[E]` 與 `sr_sts:...` 記號前後必須留空白。
  - 所有圖片載入集中於 `TextureLoader`，避免 `makeCopy()` 造成 OpenGL 貼圖洩漏；每張具體卡牌、遺物、藥水的 `makeCopy()` 必須回傳 `new <ExactClassName>()`。
  - `CustomRelic.getUpdatedDescription()` 在 `super()` 內執行，不得讀取非靜態子類欄位；全部 8 種 `AbstractPower` 禁用原版 `loadRegion(...)`，須同時載入 `84×84`（`region128`）與 `32×32`（`region48`）。
  - `CustomPotion` 僅可於 `receivePostInitialize()` 透過 `BaseMod.addPotion(...)` 註冊；`EditKeywordsSubscriber` 以內建 `Gson` 解析 `keywords.json` 並以 4 參數 `BaseMod.addKeyword("sr_sts", ...)` 註冊。
  - 全模組僅允許 `SrStsMod.openAllowedUrl(...)` 單一處呼叫 `Gdx.net.openURI(...)`，且嚴格受 `SrLinks.isAllowedUrl(...)` 白名單閘控。
- **公開倉庫邊界與命名正本**：不得包含私有 IP、本機路徑、內部結構、金鑰／憑證或未列入 `SrLinks` 白名單的外部 URL；世界中樞名稱固定為正體「碎界樹」、簡體「碎界树」、英文 `Shattered Realms Tree`、日文「碎界樹」。
- **素材決定性與零孤立檔**：全部 85 張 PNG 由 `scripts/gen-assets.mjs` 決定性生成，修改後須執行 `npm run gen:assets` 並以 `npm run check:assets` 驗證位元組完全一致。
- **語言慣例**：文件使用正體中文，程式碼註解使用英文。
- **誠實標示驗證狀態**：無本機遊戲 JAR 時不得宣稱已完成 `mod/` 實編譯或真實遊戲客戶端啟動測試。
