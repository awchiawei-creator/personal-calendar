# PersonalCalendar 更新日志

> 本文件统一汇总各版本更新记录；旧版零散 `README_v*.md` 与 `CHANGELOG_v*.md` 已合并清理。

## v13.10（VERSION_CODE=26）
### 新增与优化
- **更新安装后首次打开弹窗**：覆盖升级到新版本后，首次启动 App 自动弹窗展示本版更新要点（读取随包内置的 `whats_new.txt`，离线可用）；全新首次安装静默跳过，不打扰新用户。
- **设置页新增「查看本版更新」**：在「设置 → 软件更新」中加入入口，随时可回看当前版本的更新内容。
- **发布流程自动内置要点**：调整 `.github/workflows/release-apk.yml` 执行顺序，在构建 APK 前从 `CHANGELOG.md` 提取当期要点并同时写入 `app/src/main/assets/whats_new.txt`。

### 本次上传覆盖文件
1. `version.properties`
2. `CHANGELOG.md`
3. `app/src/main/assets/whats_new.txt`
4. `app/src/main/assets/mi_calendar_lite.html`
5. `app/src/main/java/com/personal/calendar/MainActivity.java`
6. `.github/workflows/release-apk.yml`（需**手动更新**此工作流文件，后续构建才会自动内置 `whats_new.txt`）

---

## v13.9（VERSION_CODE=25）
### 新增与优化
- **更新弹窗摘录要点，不再显示网页链接**：
  - `.github/workflows/release-apk.yml` 自动从 `CHANGELOG.md` 提取当前版本要点（过滤掉开发者上传说明），写入 Release 的 `body_path`。
  - `UpdateManager.java` 新增客户端清洗逻辑，自动移除 `Full Changelog` 行、裸 URL 及 Markdown 符号，统一格式化为 `• ` 要点列表。
- **农历 / 每年重复倒计时**：
  - 重要日期倒计时新增「公历 / 农历」选择与「每年重复」勾选项，添加农历日期时自动换算记录月日。
  - 列表与桌面小组件均自动计算下一次到期公历日期，并显示「农历」「每年」标签。
- **黄历吉日反查**：
  - 黄历页新增「吉日反查」工具，支持选择常见事项（入宅、嫁娶、开市、出行、动土等）与查询范围（未来 30 天 / 60 天 / 当前月份），自动标出周末与黄道/黑道，点击结果直接跳转对应日期。

### 本次上传覆盖文件
1. `version.properties`
2. `app/src/main/assets/mi_calendar_lite.html`
3. `app/src/main/java/com/personalcalendar/update/UpdateManager.java`
4. `.github/workflows/release-apk.yml`（需**手动更新**此工作流文件，自动摘录更新要点才会生效）

---

## v13.8（VERSION_CODE=24）
### 新增与优化
- **黄历页 & 运势页双栏适配（宽屏 / 折叠屏内屏 `>= 600px`）**：
  - 黄历页（`#pageAlmanac`）展开为双栏网格：顶部日期卡与三柱通栏，下方「每日宜忌 / 择日概要 / 吉神方位 / 彭祖百忌」2×2 排布，「十二时辰吉凶」通栏并改为 4 列显示。
  - 运势页（`#pageFortune`）全面适配双栏：紫微斗数（左栏生辰表单、右栏十二宫命盘）、塔罗牌（左栏牌阵与记录、右栏牌面解读）、每日一签（左右并排）、星座与生肖运势卡片内改为双栏排布。
- **本地记事关键词搜索**：
  - 在「设置 → 本地记事与备份」中新增搜索框与清除按钮。
  - 支持按 **记事内容关键词** 或 **日期**（如 `2026-12`、`生日`）实时筛选，输入时自动展开结果列表，点击条目可直接跳转到日历对应日期。
- **文档整理**：清理所有旧版 `.md` 文件，统一合并为本文件 `CHANGELOG.md`。

### 本次上传覆盖文件
只需覆盖以下 **2 个文件**（**跳过 `.github` 文件夹**，保留自动发布配置）：
1. `version.properties`
2. `app/src/main/assets/mi_calendar_lite.html`

---

## v13.7（VERSION_CODE=23）
- 更新弹窗直接显示 GitHub Release 更新日志（`body` 字段，超 600 字自动截断）。
- 「本地记事与备份」升级为全量备份 JSON（记事 + 重要日期倒计时 + 主题/地区/周起始日/星座/生肖/紫微生辰偏好），导入兼容旧版纯记事 JSON。
- 今日概览桌面小组件（`TodayGlanceWidget`）优先显示最近的未到期倒计时，无待办时自动回退显示下一假期。

## v13.6（VERSION_CODE=22）
- 新增旧 APK 自动清理双重保障：启动 App 时后台清理 `updates` 目录残留 `.apk`，下载新包前先清旧包。
- 新增每天自动静默检查更新（每 24 小时一次），弹窗提供「下载并安装 / 稍后 / 忽略此版本」。

## v13.5（VERSION_CODE=21）
- 将折叠屏 / 平板双栏布局断点从 `768px` 下调至 `600px`，适配折叠屏内屏展开宽度。
- 优化日历网格双栏比例并修复设置页标题选择器。

## v13.4 及更早版本
- 完善 4 Tab 架构（日历 / 黄历 / 运势[含星座、生肖、每日一签、紫微斗数、78 张离线塔罗] / 设置）、马来西亚与中国双地区假期、双桌面小组件与 GitHub Releases 应用内 SHA-256 校验更新。
