# 建置、實機驗證與 Steam Workshop 發布指南

> **誠實聲明**：本公開倉庫**不包含**任何受版權保護的遊戲本體或社群載入器 JAR（`desktop-1.0.jar`、`ModTheSpire.jar`、`BaseMod.jar`）。自動化 CI 完整驗證了純 Java 8 核心（`core/`）、JUnit 4 測試、決定性 PNG 素材、四語本地化對齊與來源封裝，但最終的 `mod/` 編譯與實機啟動測試必須在具備合法本機 JAR 的環境下完成。

## 1. 準備本機依賴（`mod/lib/`）

先取得您合法擁有的下列三個 JAR 檔案，並複製至 `mod/lib/`（此目錄已列入 `.gitignore`，請勿提交）：

- `mod/lib/desktop-1.0.jar`（來自您合法購買的 *Slay the Spire* 安裝目錄）
- `mod/lib/ModTheSpire.jar`（建議 `3.30.0`）
- `mod/lib/BaseMod.jar`（建議 `5.5.0` 或相容的 `5.x` 版本）

## 2. 編譯 `core/` 與 `mod/`

```sh
# 1. 建置並測試純 Java 8 核心（產生 core/build/libs/sr-sts-core-0.1.0.jar）
gradle --no-daemon -p core test build

# 2. 驗證 PNG、四語 JSON、Java 8 bytecode 與公開邊界
node scripts/verify-mod.mjs

# 3. 使用 Maven 編譯 ModTheSpire 模組（需已備妥 mod/lib/*.jar）
cd mod
mvn package

# 4. 確認 sr-sts-core 已解壓打包且未夾帶任何遊戲／載入器 JAR 類別
jar tf target/sr-sts-0.1.0.jar | grep srsts/core
```

`mod/pom.xml` 會透過 `maven-dependency-plugin`（`prepare-package` 階段的 `unpack-dependencies`）僅將 `core/build/libs/sr-sts-core-0.1.0.jar`（排除 `META-INF/**`）解壓至 `target/classes`，使產出的 `mod/target/sr-sts-0.1.0.jar` 完整包含 `com/hoshivel/srsts/core/*.class`，同時**絕不**打包 `desktop-1.0.jar`、`ModTheSpire.jar` 或 `BaseMod.jar`。

## 3. 實機 Slay the Spire 啟動檢查清單

- [ ] 在 ModTheSpire 勾選 **BaseMod** 與 **Shattered Realms: Terrain Weaver (`sr_sts`)**，確認無載入錯誤。
- [ ] 開啟 **Mods → Shattered Realms: Terrain Weaver** 面板，確認關於頁與 6 個官方連結按鈕文字顯示正確（切換 `eng` / `zhs` / `zht` / `jpn`）。
- [ ] 確認點擊各連結按鈕能開啟對應的 HTTPS 頁面且不觸發任何未授權轉址。
- [ ] 進入戰鬥後確認頂部 **三槽位元素地形帶** Overlay 正確繪製且不與遊戲介面重疊、無 `SpriteBatch` 閃爍或例外。
- [ ] 逐一驗證 16 張卡牌的費用、傷害、格擋、升級後數值與地形反應（`野火蔓延`、`荊棘燃爆`、`寒霜碎裂`、`蒸氣雲`、`界躍撞牆`、`界躍墜界`）。
- [ ] 驗證 4 件遺物（`星盤碎片`、`餘燼透鏡`、`寒冰核心`、`碎界之種`）的圖示、輪廓與戰鬥觸發效果。
- [ ] 確認戰鬥結束後地形帶狀態完全清除，下一場戰鬥不會殘留狀態。

## 4. Steam Workshop 上傳步驟

1. 在 Steam 啟動 *Slay the Spire*（選擇 **Play with Mods**）。
2. 在遊戲內主選單進入 **Steam Workshop** 或使用 ModTheSpire / 官方 `ModUploader` 工具。
3. 準備 Workshop 上傳資料夾：
   - `config.json`（含 `steamPublishedID`、`title`、`description`、`visibility`、`changeNote`）
   - `image.png`（建議 512×512 以上宣傳縮圖）
   - `content/sr-sts-0.1.0.jar`（完成實機驗證之模組 JAR，內含 `sr-sts-core-0.1.0.jar`）
4. 執行 `ModUploader` 上傳，先設為 `friends` 或 `private` 實測訂閱下載，再公開發布。
5. 於 Release 頁面同步附上 `sr-sts-0.1.0-source.zip`、`sr-sts-core-0.1.0.jar` 與 `SHA256SUMS.txt`。
