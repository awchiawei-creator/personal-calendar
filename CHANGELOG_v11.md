# 个人万年历 v11.0 升级覆盖包说明

本压缩包为 **v11.0 代码覆盖包**，仅包含本次新增与修改的源文件，**不会覆盖**你已修复的 `.github/workflows/build.yml`、签名配置、`HolidayStore.java`、`MonthCalendarWidgetProvider.java` 或应用图标。

## 包含文件
1. `app/src/main/assets/ziwei_engine.js`（新增）
   - 全离线紫微斗数排盘引擎（通行三合派安星诀）
   - 支持晚子时（23:00-23:59）换日、三种闰月规则（十五日后作下月 / 本月 / 下月）
   - 自动计算命宫、身宫、十二宫干支、五行局（纳音定局）、命主/身主、十四主星、常用辅曜与煞曜、生年四化（禄权科忌）、大限顺逆与当前大限、流年命宫
2. `app/src/main/assets/tarot_engine.js`（新增）
   - 全离线 78 张韦特塔罗牌库（22 张大阿卡纳 + 56 张小阿卡纳：权杖 / 圣杯 / 宝剑 / 星币）
   - 内置 4 套牌阵：每日一牌、时间流三牌阵（过去/现在/未来）、圣三角三牌阵（现状/阻碍/建议）、是非决策一牌
3. `app/src/main/assets/mi_calendar_lite.html`（更新）
   - 基于 v10.0 完整保留 4 Tab 布局（日历 / 黄历 / 运势 / 设置）、深浅色主题、马中假期同步、本地记事与备份、居中黄历/星座弹窗
   - 在「运势」Tab 内新增子切换：**「每日运势 / 紫微斗数 / 塔罗牌」**
   - 紫微斗数：标准 4×4 传统十二宫环绕命盘 + 点击任意宫位打开居中详解弹窗 + `localStorage` 保存生辰资料（`mi_cal_v11_ziwei_profile`）
   - 塔罗牌：3D 翻转牌面动画、正/逆位解读、全部翻牌、`localStorage` 保存当前牌局与最近 15 条记录（`mi_cal_v11_tarot_state` / `mi_cal_v11_tarot_history`）
   - 返回键优先关闭紫微/黄历/星座/备份/年月弹窗，再返回「日历」Tab
4. `app/src/main/java/com/personal/calendar/MainActivity.java`（更新）
   - `getAppVersion()` 升级为 `"11.0"`，其余逻辑与 v10.0 一致

## 覆盖与推送步骤（3 步）
1. 将本压缩包解压后，把 `app/` 目录直接覆盖进你当前已修好 GitHub Actions 的本地仓库根目录（不会改动 `.github/workflows/build.yml`、`settings.gradle`、`build.gradle`、`AndroidManifest.xml`）。
2. 手动检查以下两处未包含在覆盖包内的文件：
   - **`app/build.gradle`**：将 `versionCode` 改为 `11`，`versionName` 改为 `"11.0"`（沿用原有固定签名即可无冲突覆盖升级）。
   - **`app/src/main/res/mipmap-xxxhdpi/ic_launcher.png`**：如需恢复 v9 的透明圆角图标，请继续保留或用 v9 压缩包中的 `ic_launcher.png`（251,522 字节）覆盖（本覆盖包不含图片文件）。
3. 提交并推送到 GitHub，等待你已修复的 workflow 构建 APK 即可。

## 说明
- v10.0 已实现居中「详细黄历」弹窗及 `MonthCalendarWidgetProvider.java` 跨天自动跳转（`syncRolloverIfNewDay` + 午夜闹钟与系统日期变更监听），本次沿用原文件未做改动。
- 本包保留 `mi_cal_lite_*`、`mi_cal_v8_*`、`mi_cal_v9_*` 全部旧版 `localStorage` 键名，覆盖升级不会丢失原有记事与偏好。
