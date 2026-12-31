# 建置、實機驗證與 Steam Workshop 發布指南（v1.0.0）

> **誠實聲明**：本公開倉庫**不包含**任何受版權保護的遊戲本體或社群載入器 JAR（`desktop-1.0.jar`、`ModTheSpire.jar`、`BaseMod.jar`）。自動化 CI 完整驗證了純 Java 8 核心（`core/`）、27 項 JUnit 4 測試（含 8 關試煉 `24/24★` 窮舉）、85 張決定性手繪風格 PNG 素材、四語本地化對齊、BaseMod 靜態規範與來源封裝，但最終的 `mod/` Maven 編譯與實機啟動測試必須在具備合法本機 JAR 的環境下完成。

## 1. 準備本機依賴（`mod/lib/`）

先取得您合法擁有的下列三個 JAR 檔案，並複製至 `mod/lib/`（此目錄已列入 `.gitignore`，請勿提交）：

- `mod/lib/desktop-1.0.jar`（來自您合法購買的 *Slay the Spire* 安裝目錄）
- `mod/lib/ModTheSpire.jar`（建議 `3.30.0`）
- `mod/lib/BaseMod.jar`（建議 `5.56.0` 或相容的 `5.x` 版本）

## 2. 編譯 `core/` 與 `mod/`

```sh
# 1. 建置並測試純 Java 8 核心（產生 core/build/libs/sr-sts-core-1.0.0.jar）
npm run build:core

# 2. 驗證 85 張 PNG、四語 JSON、Java 8 bytecode (major 52)、BaseMod 靜態不變式與公開邊界
npm test
(cd dist && sha256sum -c SHA256SUMS.txt)

# 3. 使用 Maven 編譯 ModTheSpire 模組（需已備妥 mod/lib/*.jar）
cd mod
mvn package

# 4. 確認 sr-sts-core 已解壓打包且未夾帶任何遊戲／載入器 JAR 類別
jar tf target/sr-sts-1.0.0.jar | grep srsts/core
```

`mod/pom.xml` 會透過 `maven-dependency-plugin`（`prepare-package` 階段的 `unpack-dependencies`）僅將 `core/build/libs/sr-sts-core-1.0.0.jar`（排除 `META-INF/**`）解壓至 `target/classes`，使產出的 `mod/target/sr-sts-1.0.0.jar` 完整包含 `com/hoshivel/srsts/core/*.class`，同時**絕不**打包 `desktop-1.0.jar`、`ModTheSpire.jar` 或 `BaseMod.jar`。

## 3. 實機 Slay the Spire 啟動檢查清單

- [ ] 在 ModTheSpire 勾選 **BaseMod（`5.56.0`+）** 與 **Shattered Realms: Terrain Weaver (`sr_sts` v1.0.0)**，確認無載入錯誤或貼圖 NPE。
- [ ] 開啟 **Mods → Shattered Realms: Terrain Weaver** 面板，確認 3 個 `SpireConfig` 開關（`enableSharedPool`、`showTerrainHud`、`enablePotions`）、互動式 **元素反應圖鑑**、**8 關戰術試煉沙盒** 即時 DFS 求解按鈕與 5 個官方白名單連結按鈕於 `eng` / `zhs` / `zht` / `jpn` 四語皆顯示正確且無重疊裁切。
- [ ] 確認點擊各連結按鈕能開啟對應的 HTTPS 頁面且不觸發任何未授權轉址。
- [ ] 進入戰鬥後確認頂部 **5 槽位元素地形戰場 HUD**（`Z0..Z4`、高地 `+1`／深淵 `-1` 標示、地形圖示、敵人標記）正確繪製，且開啟牌組／地圖／設定畫面時自動隱藏。
- [ ] 懸停任一張織地卡牌時，確認即時連鎖預覽弧線、受影響槽位高亮與傷害／格擋／斬殺提示正確呈現且無閃爍或例外。
- [ ] 逐一驗證 5 大流派共 36 張無色卡牌（含 `石壁堡壘`、`餘燼橫掃`、`風雪欲來`、`寄生蔓延` 目標選擇）的費用、傷害、格擋、升級數值、關鍵字提示框與 6 大反應（`野火`、`蒸氣熔解`、`永凍碎裂`、`荊棘束縛`、`撞牆`、`帶電迷霧`），包含 `撞牆`／`永凍碎裂` 的 `STUN` 跳回合意圖與多敵同槽不重複倍增反應傷害。
- [ ] 驗證 10 件遺物（含於原版 `COMMON` 共享池可取得的 `星盤碎片`，以及 `碎界王冠`、`星輝坩堝`）的圖示、純白輪廓與戰鬥觸發，以及 3 瓶元素藥水（`霜蝕藥劑`、`野火燒瓶`、`界躍移位藥水`）與 8 種自訂能力（`霜印`、`野火`、`蔓棘纏根`、`高地優勢`、`鳳凰餘燼`、`霜華永眠`、`荊甲壁壘`、`碎界樹庇佑`）圖示。
- [ ] 確認戰鬥結束後 5 槽位戰場與能力狀態完全清除，下一場戰鬥不殘留狀態。

## 4. Steam Workshop 上傳步驟

1. 在 Steam 啟動 *Slay the Spire*（選擇 **Play with Mods**）。
2. 在遊戲內主選單進入 **Steam Workshop** 或使用 ModTheSpire / 官方 `ModUploader` 工具。
3. 準備 Workshop 上傳資料夾：
   - `config.json`（含 `steamPublishedID`、`title`、`description`、`visibility`、`changeNote`）
   - `image.png`（建議 512×512 以上宣傳縮圖，可參考 `npm run previews` 生成的展示圖）
   - `content/sr-sts-1.0.0.jar`（完成實機驗證之模組 JAR，內含 `sr-sts-core-1.0.0.jar`）
4. 執行 `ModUploader` 上傳，先設為 `friends` 或 `private` 實測訂閱下載，再公開發布。
5. 於 Release 頁面同步附上 `sr-sts-1.0.0-source.zip`、`sr-sts-core-1.0.0.jar` 與 `SHA256SUMS.txt`。
