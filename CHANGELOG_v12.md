# 个人万年历 v12.0 升级覆盖包说明

本压缩包为 **v12.0 代码覆盖包**，仅包含本次更新的源文件，**不会覆盖**你已修复的 `.github/workflows/build.yml`、签名配置、`HolidayStore.java`、`MonthCalendarWidgetProvider.java` 或应用图标。

## 更新内容（基于 v11.0）
1. **修复塔罗牌花色图标乱码**：将 v11.0 中 `mi_calendar_lite.html` 内因编码异常显示为乱码的 `SUIT_ICON` 字符（`wands` / `cups` / `swords` / `pentacles`）替换为清晰、跨机型兼容的 Unicode 符号（`✦`、`🔥`、`💧`、`⚔️`、`🪙`）。
2. **保留「立即更新假期」按钮**：完整保留设置页「假期数据同步」区域中的「立即更新假期」手动更新按钮与马来西亚/中国假期同步逻辑。
3. **版本升级至 v12.0**：
   - `MainActivity.java`：`getAppVersion()` 升级为 `"12.0"`。
   - `mi_calendar_lite.html`：设置页版本号徽章与关于文案升级为 `v12.0`。
4. **完整保留 v11.0 全部功能与本地数据**：
   - 4 Tab 布局（日历 / 黄历 / 运势[含每日运势、紫微斗数、78张离线塔罗] / 设置）。
   - 保留 `mi_cal_lite_*`、`mi_cal_v8_*`、`mi_cal_v9_*`、`mi_cal_v11_*` 全部旧版 `localStorage` 键名，覆盖升级不会丢失原有记事、生辰排盘资料、塔罗记录与偏好。

## 包含文件
- `app/src/main/java/com/personal/calendar/MainActivity.java`（更新版本号至 `12.0`）
- `app/src/main/assets/mi_calendar_lite.html`（修复塔罗图标乱码、保留「立即更新假期」按钮、更新版本号至 `v12.0`）
- `CHANGELOG_v12.md`（本说明文件）

> 注：`ziwei_engine.js` 与 `tarot_engine.js` 本次未做逻辑改动，覆盖安装时请直接沿用仓库中 v11.0 已有的这两个文件。

## 覆盖与推送步骤（3 步）
1. 将本压缩包解压后，把 `app/` 目录直接覆盖进你当前已修好 GitHub Actions 的本地仓库根目录。
2. 在 **`app/build.gradle`** 中将 `versionCode` 改为 `12`，`versionName` 改为 `"12.0"`（沿用原有固定签名即可无冲突覆盖升级）。
3. 提交并推送到 GitHub，等待 workflow 构建 APK 即可。

## 本轮校正补充
- 运势页子标签拆分为独立「星座」与「每日一签」子页（保留紫微斗数、塔罗牌）。
- 移除设置页「假期数据同步」栏位 UI，保留后台自动同步（`syncAllHolidays(false)`）与空值保护。
