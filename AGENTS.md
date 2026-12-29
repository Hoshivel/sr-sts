# AGENTS.md — sr-sts

本倉庫為 **公開 Apache-2.0 專案**，提供《碎界》（Shattered Realms）的 *Slay the Spire* Java 8 / ModTheSpire + BaseMod 衍生模組 **「碎界織地者：地形槽位與元素連鎖」（`sr_sts`）**。

## 開發與驗證指令

```sh
gradle --no-daemon -p core test build
node scripts/gen-assets.mjs --check
node scripts/verify-mod.mjs
(cd dist && sha256sum -c SHA256SUMS.txt)
```

## 規則與邊界

- **嚴禁提交受版權保護的遊戲 JAR**：`desktop-1.0.jar`、`ModTheSpire.jar`、`BaseMod.jar` 僅能由使用者本機放進 `mod/lib/`（已加入 `.gitignore`），絕不可進入 Git 或 Release。
- **Java 8 位元組碼相容**：`core/` 與 `mod/` 皆不得使用 Java 9+ 語法與 API；`core/build/libs/sr-sts-core-0.1.0.jar` 內全部 `.class` 必須為 major version `52`。
- **公開倉庫邊界**：不得包含私有 IP、內部拓撲、金鑰／憑證或未列入 `SrLinks` 白名單的外部 URL。
- **素材決定性**：所有 PNG 皆由 `scripts/gen-assets.mjs` 決定性生成，修改後須執行 `npm run gen:assets` 並以 `npm run check:assets` 驗證位元組完全一致。
- **語言慣例**：文件使用正體中文，程式碼註解使用英文。
- **誠實標示驗證狀態**：無本機遊戲 JAR 時不得宣稱已完成 `mod/` 實編譯或真實遊戲客戶端啟動測試。
