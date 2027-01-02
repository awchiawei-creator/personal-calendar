# PersonalCalendar 更新日志

> 本文件统一汇总各版本更新记录；旧版零散 `README_v*.md` 与 `CHANGELOG_v*.md` 已合并清理。

## v13.57（VERSION_CODE=73，MIN_APP_VERSION_CODE=73）
### 记事支持修改、模块拆分起步与热更新动态打包
- **记事记录支持修改（`notes_module.js`、`mi_calendar_lite.html`）**：在「记录 → 记事」列表中为每条记事新增「改」按钮，点击后弹出编辑窗口（支持日期展示、Ctrl+Enter 快捷保存、Esc 关闭与空内容校验），保存后同步更新本地存储、日历网格、当日详情与记事列表。
- **独立前端模块拆分起步（`app/src/main/assets/notes_module.js`）**：将记事编辑弹窗与更新逻辑拆分为独立的 `notes_module.js`，减轻 `mi_calendar_lite.html` 体积与维护复杂度。
- **热更新自动动态打包（`.github/workflows/release-apk.yml`、`HotUpdateManager.java`）**：Release 打包热更新包改为自动收录 `app/src/main/assets/` 下全部 `*.html`、`*.js` 与 `whats_new.txt`；`HotUpdateManager.java` 同步加入 `notes_module.js` 完整性校验，后续新增 `.js` 模块可直接走热更新（本次含原生与工作流升级，需覆盖安装一次 APK）。

---

## v13.56（VERSION_CODE=72，MIN_APP_VERSION_CODE=72）
### 直链下载更新、全局翻页动画与多项体验优化
- **APK 直链自动下载（`HotUpdateManager.java`、`MainActivity.java`）**：检查到大版本更新时直接解析 Release 中的 `.apk` 下载直链（`browser_download_url`），点击「直接下载安装」即可由浏览器自动开始下载（不再需要在 GitHub 网页中找文件），失败时自动回退至 Releases 页面。（原生改动，需覆盖安装 APK。）
- **更新提示文案更直白（`MainActivity.java`、`mi_calendar_lite.html`）**：明确区分「网页热更新（免重装 APK）」与「需要下载安装新版 APK 覆盖更新，记录会保留」。
- **全局翻页动画（`mi_calendar_lite.html`）**：设置中的「翻页动画」（轻滑 / 3D翻页 / 淡入 / 关闭）统一生效至日历网格、记录页子页、运势页子页及底部 4 个主 Tab 切换；长页面 3D 翻页旋转角收敛为 `±10deg`，更稳更不晕。
- **运势页记住上次子标签**：通过 `localStorage` 记忆上次停留的运势玩法，下次进入自动恢复。
- **记账明细新增搜索（`mi_calendar_lite.html`）**：记账页本月明细新增关键词搜索框（支持按分类、备注、日期、金额筛选；记事页已有 `#recNotesSearch` 搜索框保持不变）。
- **滑动提示**：在「运势」与「记录」页面底部增加轻量的左右滑动切换提示。

---

## v13.55（VERSION_CODE=71，MIN_APP_VERSION_CODE=71）
### 桌面跑马历今日配色优化 & 记录页支持左右滑动切换
- **桌面跑马历小组件「今日」高亮（`widget_horse_cell_today_highlight.xml`、`HorseCalendarWidgetProvider.java`）**：新增高对比度亮红实心底（`#DC2626`）+ 金黄边框（`#FBBF24`）drawable，并将「今日」格子的日期数字与副标题统一设为白色，与应用内保持一致；右上角「今」按钮保持原样不受影响。（原生小组件改动，需覆盖安装 APK。）
- **「记录」页面支持左右滑动切换（`mi_calendar_lite.html`）**：为倒计时 / 记事 / 记账 / 经期加入与运势页一致的左右滑动切换、防斜滑误触阈值（`|dx| > 60px` 且 `|dx| > |dy| * 1.5`）、下方空白区域响应及轻滑动淡入动画，并自动跳过未启用的标签页。

---

## v13.54（VERSION_CODE=70，MIN_APP_VERSION_CODE=66）
### 修复塔罗牌页与下方空白区域左右滑动切换
- **塔罗牌页支持左右滑动（`mi_calendar_lite.html`）**：移除 `#paneFortuneTarot` 整体排除限制（塔罗牌为点击翻转、无横向拖拽冲突），保留输入框、顶部标签栏及横向滚动容器排除。
- **下方空白区域支持滑动切换**：将运势页滑动监听由 `#pageFortune` 改为在 `document` 上按 `#pageFortune.active` 判断（并排除 `.bottom-nav` 与弹窗遮罩），解决速配、周易等较短子页面下方空白处无法触发左右滑动的问题。

---

## v13.53（VERSION_CODE=69，MIN_APP_VERSION_CODE=66）
### 运势页面新增左右滑动切换玩法
- **内容区滑动切换（`mi_calendar_lite.html`）**：在「运势」页下方内容区监听横向滑动，按顶部标签顺序切换玩法（纯前端改动，走无感热更新）。
- **防误触与冲突隔离**：限制横向位移大于 `60px` 且 `|dx| > |dy| * 1.5` 才触发切换；排除顶部 `#fortuneSubTabs` 标签栏、输入框、横向滚动容器及「塔罗牌」面板区域。
- **联动与过渡动画**：切换时自动将顶部对应标签平滑居中（`scrollIntoView`），并附带轻量级微位移淡入动画。

---

## v13.52（VERSION_CODE=68，MIN_APP_VERSION_CODE=66）
### 修复纯前端更新误判为新底座版本的问题
- **拆分最低兼容底座版本号（`version.properties`）**：新增 `MIN_APP_VERSION_CODE=66`，与当前 `VERSION_CODE=68` 解耦。
- **更新自动打包清单逻辑（`.github/workflows/release-apk.yml`）**：生成 `web-bundle-manifest.json` 时优先读取 `MIN_APP_VERSION_CODE`，未配置时再回退读取 `VERSION_CODE`，确保纯前端资源更新可直接走无感热更新。

---

## v13.51（VERSION_CODE=67）
### 修复全量备份导入报错 `countNotesEntries is not defined`
- **修复函数作用域问题（`mi_calendar_lite.html`）**：此前 `countNotesEntries`、`AUTO_SNAPSHOT_KEY` 与 `saveAutoSnapshot` 定义在 `renderAll()` 内部作用域，导致外层的 `handleLoadedBackupText` 与 `confirmBackupAction` 调用时抛出 `ReferenceError`。现已在 `handleLoadedBackupText` 前的顶层作用域补齐 `countNotesEntries` 定义，并在 `confirmBackupAction` 中对 `saveAutoSnapshot` 做安全兜底，彻底恢复全量备份导入与导入前自动快照。

---

## v13.50（VERSION_CODE=66）
### 移除 REQUEST_INSTALL_PACKAGES 权限与 APK 下载安装入口
- **精简权限（`AndroidManifest.xml` / `file_paths.xml`）**：彻底移除 `REQUEST_INSTALL_PACKAGES` 高危权限与 `updates/` 共享路径，仅保留卡片分享所需的 `shared_cards/`。
- **清理 APK 安装逻辑（`MainActivity.java` / 移除 `UpdateManager.java`）**：删除 `UpdateManager.java`、`downloadAndInstallUpdate()` 及应用内 APK 下载/安装弹窗，避免静态扫描特征触发 Play 保护机制误报。
- **保留无感热更新与手动升级引导**：日常功能/界面/假期仍通过 `HotUpdateManager` 后台静默更新；若未来某版本 `minAppVersionCode` 高于底座 APK，仅提示用户点击「前往 GitHub 下载页」手动更新（调用系统浏览器打开 Releases 页面）。

---

## v13.49（VERSION_CODE=65）
### 修复全量备份导入失败问题
- **改用 Base64 安全传递备份数据**：`MainActivity.java` 在 `REQ_IMPORT_BACKUP` 中改为直接读取原始 UTF-8 字节、自动剥离 UTF-8 BOM（`﻿`）、检查空文件后以 `Base64.NO_WRAP` 回传 WebView（`window.__onBackupFileBase64`），彻底规避 `BufferedReader` / `JSONObject.quote` 与 `evaluateJavascript` 的字符串转义及编码异常。
- **增强前端解析兼容性与报错信息**：`mi_calendar_lite.html` 新增 `__onBackupFileBase64` UTF-8 解码入口，`handleLoadedBackupText` 自动清理 BOM 与空白并兼容双重字符串化 JSON；解析或渲染异常时显示具体 `err.message` 与文本长度，不再统一隐藏为「所选文件不是有效的备份 JSON」。

---

## v13.48（VERSION_CODE=64）
### 新增前端资源无感热更新（免重装 APK、避开 Play Protect 拦截）
- **新增 `HotUpdateManager.java`**：自动从 GitHub Releases 检查 `web-bundle-manifest.json`，在后台静默下载 `web-bundle-vX.Y.zip` 并执行 SHA-256 校验与安全解压（含 Zip Slip 防护），下次启动自动生效，全程不下载也不安装 APK。
- **自动回退机制**：`MainActivity` 启动时优先加载已热更新的 `mi_calendar_lite.html`（及相关 JS 引擎）；若用户安装了更新的内置 APK，自动清理旧热更新缓存。若 Release 标注 `minAppVersionCode` 高于当前 APK，则自动回退到原有整包 APK 更新流程。
- **同步升级 GitHub Actions（`release-apk.yml`）**：每次发版自动打包 `web-bundle-vX.Y.zip` 与 `web-bundle-manifest.json` 一并上传至 Release Assets。

---

## v13.47（VERSION_CODE=63）
### 主页日期改为二次点击弹窗并更新提示文案
- **防误触二次点击交互**：主页标准月历与跑马日历视图中，首次点击日期仅选中并更新当日信息，不再立即弹窗；再次点击当前已选中的同一日期时，才弹出假期或通胜详情弹窗。
- **同步更新提示文案**：日期下方 `swipe-hint` 提示文字更新为「左右滑动切换月份 · 再点已选日期看假期或通胜」。
- **保留应用内更新**：按需求继续保留 `REQUEST_INSTALL_PACKAGES` 与 `SHA-256` 自动校验逻辑。

---

## v13.46（VERSION_CODE=62）
### 修复生肖分享卡片误报 + 补齐深色模式主题跟随
- **修复生肖分享卡片兜底逻辑**：`handleSxCard()` 在 `lastSxCardData` 为空时，自动读取当前已选中生肖 `getSelectedShengxiao()` 并实时调用 `ShengxiaoEngine.getFortune()` 生成数据，避免已展示生肖运势却仍提示「请先点击上方任意生肖查看运势」。
- **分享卡片支持深色模式跟随**：`getCardTheme()` 新增读取 `document.documentElement.dataset.theme === 'dark'`，为缘分合盘（深酒红/暗玫瑰金）、每日一签（玄墨暖褐宣纸底+烫金/朱红）、周易起卦（深黛青墨绿）、八字简盘（玄墨暗褐+暖金）补齐深色配色；同步适配每日一签诗文框与底部印章在深色模式下的对比度。

---

## v13.45（VERSION_CODE=61）
### 全部 8 类运势分享卡片视觉全面重构升级
- **专属主题配色与装饰**：为星座（星空紫蓝）、每日一签（国风宣纸红框+吉字印章）、生肖（朱红暖金）、塔罗（午夜蓝烫金双框）、紫微（玄墨琥珀金）、周易（青瓷素雅）、八字（宣纸砚灰金）、缘分合盘（珊瑚暖粉）设计独立 Canvas 主题。
- **大字号与结构化排版**：主标题、签诗、金句、数据条与圆角徽章字号整体放大 30%–40%；修复星座运势卡片此前未正确抓取 `.horo-dim-row` 能量条的问题，改为直接读取运势结构化数据。
- **自适应卡片高度**：根据内容行数动态测算画布高度，彻底解决底部留白过多问题；统一简洁落款 `仅供参考 · 个人万年历`。

---

## v13.44（VERSION_CODE=60）
### 桌面小组件主题色统一 + 运势与分享卡片日期锁定为 today
- **桌面小组件主题色与应用内统一**：
  - 跑马日历小组件（`widget_horse_cell_today.xml` / `HorseCalendarWidgetProvider.java`）浅色模式「今天」格子高亮由蓝色改为红色主题（`#FEE2E2` 底 + `#DC2626` 描边与红字）。
  - 右上角「今」按钮文字颜色统一为红色系（浅色 `#DC2626` / 深色 `#EF4444`），深浅色假期数字统一为红色系（浅色 `#DC2626` / 深色 `#F87171`）。
  - 月历小组件「今天」主题色（`widget_today_bg_light.xml` / `widget_today_bg_dark.xml` / `colors.xml`）同步对齐为红色主题（浅色 `#DC2626` / 深色 `#EF4444`）。
- **运势模块与分享卡片日期全部锁定为 `today`**：
  - 修复 `renderFortunePage()` 中每日一签、顶部日期徽章与财神/喜神/福神方位跟随 `selectedDate` 变动的问题，统一改为使用 `today`。
  - 修复星座运势（`getEffectiveHoroscope()` / `renderFortunePage()` / `renderHoroscopeModal()` / `openHoroscopeModal()`）、生肖运势（`se.getFortune`）及每日幸运指引（`renderLuckyGuide()`）误用 `selectedDate` 的问题，统一锁定为 `today`。
  - 修复 `buildShareCardDataUrl()` 卡片日期副标题及全部 8 类导出卡片文件名（星座、生肖、每日一签、紫微、塔罗、周易、八字、速配）为 `fmtKey(today)`。

---

## v13.43（VERSION_CODE=59）
### 修复点击日期不弹通胜弹窗 + 全量排查
- **普通月历模式点击日期补齐通胜弹窗**：在标准月历格子点击事件中补上 `else if (typeof openAlmanacModal === 'function') openAlmanacModal();`，与跑马日历体验一致（点击假期日期弹假期详情，点击普通日期直接弹出通胜黄历详情）。
- **清理重复分支**：移除跑马日历格子点击事件中多余的一行重复 `else if`。
- **全量排查**：校验 HTML DOM ID 引用、事件绑定守卫、农历查表算法（`LUNAR_INFO` / `ziwei_engine.js`）、`tarot_engine.js`、`shengxiao_engine.js`、47 个 XML 及 8 个 Java 文件，均无语法或引用报错。

---

## v13.42（VERSION_CODE=58）
### 彻底根治农历日期偏移 Bug + 深色模式导航按钮对比度优化
- **内置 1900–2100 标准农历查表数据（彻底移除 `u-ca-chinese` / `Intl` 依赖）**：
  - 修复部分 Android WebView 在 `UTC+8` 零点跨时区计算下导致农历日期整体慢一天（例如 2027 年 2 月 6 日正月初一被误算为除夕、元宵节错位）的严重问题。
  - 在 `mi_calendar_lite.html` 与 `ziwei_engine.js` 中统一改用基于 UTC 日期差的 1900–2100 位掩码查表算法（`LUNAR_INFO`），在任何安卓设备、时区与系统内核下结果均 100% 准确一致。
  - 精确支持闰月（如 2025 闰六月）、无大年三十除夕判断（如 2027-02-05 除夕 / 2027-02-06 春节 / 2027-02-20 元宵）。
- **深色模式顶部与弹窗导航按钮对比度优化**：
  - **「今」按钮**：采用珊瑚红（`#EF4444`）文字与描边，搭配极淡红色底衬（`rgba(239, 68, 68, 0.14)`），突出回到当天锚点。
  - **「‹」「›」「×」按钮**：采用亮白色（`#FFFFFF`）图标与微亮细边框（`rgba(255, 255, 255, 0.22)`），与弹窗按钮视觉统一。

---

## v13.41（VERSION_CODE=57）
### 修复确认弹窗按钮无法点击的问题
- **根本原因**：v13.40 中 `#appConfirmModal` 节点被插入到 `</body>` 前（位于主 `<script>` 之后），导致同步执行事件绑定时按钮尚未进入 DOM，点击「取消 / 确认删除 / 遮罩」无响应。
- **修复方式**：
  - 将 `#appConfirmModal` 移至主 `<script>` 之前，确保脚本执行时节点已存在。
  - 增加 `bindConfirmModalEvents()` 防重复绑定保护，在 `showConfirmModal()` 触发时再次兜底绑定。

---

## v13.40（VERSION_CODE=56）
### 全局删除与清除操作统一二次确认
- **新增自定义确认弹窗组件（`showConfirmModal`）**：
  - 统一深浅色自适应视觉，提供明确的「取消」与红色「确认删除 / 确认清除」按钮，支持点击遮罩取消。
- **全面接入所有删除与清空入口**：
  - 记事与记录管理：删除记事（`data-rec-note-del`）、记录汇总页删除倒计时（`data-rec-del`）。
  - 记账与经期记录：删除单笔收支记录（`data-lg-del`）、删除经期记录（`data-pd-del`）。
  - 倒计时：删除单条倒计时（`.cd-del`）。
  - 塔罗牌：删除单条抽牌记录（`.tr-del-btn`）、清空记录（`#tarotClearHistBtn`）、清空抽牌日记（`#tarotClearDiaryBtn`）。
  - 双人速配：一键清除（`#matchClearBtn`）。

---

## v13.39（VERSION_CODE=55）
### 运势全玩法统一保存/分享卡片（双套组合排版）
- **补齐全部运势子玩法的保存/分享卡片按钮**：
  - 新增 **生肖**、**紫微斗数**、**塔罗牌**、**周易起卦**、**八字简盘** 五个玩法的等宽「保存卡片 / 分享卡片」按钮。
  - 所有玩法统一复用 `exportCard()` 防抖节流逻辑与深浅色自适应框架，底部统一水印 `仅供参考 · 个人万年历 v13.39`。
- **数据看板卡（方案 2）**：应用于 **生肖 / 星座 / 速配 / 八字简盘**，支持大号核心指标、彩色进度条、圆角胶囊标签与精简建议。
- **居中符号徽章卡（方案 3）+ 细框点缀（方案 4）**：应用于 **塔罗牌 / 周易起卦 / 紫微斗数**，并同步升级 **每日一签** 细框与印章点缀。
  - 塔罗牌：居中竖版牌框（牌名、正/逆位标签、关键词与解读摘录）。
  - 周易起卦：居中绘制六爻卦象（阴阳爻横线 + 动爻标记）、大号卦名与变卦提示。
  - 紫微斗数：居中「命宫主星 + 命主/身主/流年」方框徽章与四化摘要。

---

## v13.38（VERSION_CODE=54）
### 修复分享弹窗重复堆叠 + 统一免责声明文案 + 生肖页按钮样式对齐
- **修复保存/分享卡片重复弹窗堆叠**：
  - 前端 JS `exportCard()` 增加节流锁（2.2s），并在触发时短暂锁定按钮状态。
  - `MainActivity.java` 的 `saveCardImage()` / `shareCardImage()` 增加防连击时间锁（2000ms），避免一次点击连续弹出多个系统分享框。
- **统一免责声明文案**：
  - 将运势页面底部声明与分享卡片水印中的「仅供娱乐参考」「仅作娱乐参考」统一改为「仅供参考」。
- **「生肖」页时间切换按钮样式对齐**：
  - 将 `#sxPeriodTabs` 内按钮类名由 `horo-period-btn` 修正为 `horo-period-tab`，与「星座」页保持一致的圆角胶囊等宽高亮样式。

---

## v13.37（VERSION_CODE=53）
### 桌面小组件新配色同步 + 切月翻页动画自选
- **跑马日历桌面小组件深色适配**：
  - 新增 `widget_horse_*_dark.xml` 深色背景资源，对齐 App 内「深炭灰（`#121214` / `#1E1E22`）+ 暗金棕假期格（`#2B2615`）+ 暗珊瑚棕今日格（`#2F1C1D`）+ 低饱和暗彩星期栏」配色。
  - `HorseCalendarWidgetProvider` 支持读取 App 主题模式与系统深色模式自动切换。
- **月历桌面小组件同步**：深色模式下假期格改用 `widget_horse_cell_holiday_dark`。
- **「设置」页新增切月翻页动画选择**：
  - 新增 **横向轻滑**（默认）/ **3D 翻页** / **淡入上浮** / **关闭** 四档选项，持久化至 `localStorage`。
  - 兼容系统「减弱动态效果」（`prefers-reduced-motion`），连续快速切月自动重触发无卡顿。

---

## v13.36（VERSION_CODE=52）
### 修复跑马日历深色模式背景与对比度
- **修复 `#calCard` 白底覆盖**：为深色模式下的 `body.horse-mode #calCard` 补齐 `!important`，彻底解决格子缝隙与底部连休提示条透出白底的问题。
- **假期格 / 今日格改用实色深底**：
  - 假期格：`#2b2615` 暗金棕底 + `rgba(250, 204, 21, 0.45)` 金边 + `#fde047` / `#fef08a` 文字。
  - 今日格：`#2f1c1d` 暗珊瑚棕底 + `rgba(248, 113, 113, 0.72)` 珊瑚红边框。
- **兼容跟随系统深色**：同步添加 `@media (prefers-color-scheme: dark)` 与 `:root:not([data-theme="light"])` 规则。
- **星期栏低饱和暗彩**：为 `wk-0`~`wk-6` 添加柔和暗彩底色与细边框，保留跑马日历辨识度。

---

## v13.35（VERSION_CODE=51）
### 常驻当天记录 + 点击日期弹通胜 + 运势免责声明 + 跑马深色模式
- **「当天记录」卡片常驻显示**：`#dayNotesBox` 在无记录时不再隐藏，改显示「当日暂无记录」空状态提示，并保留右上角「去管理 ›」快捷入口。
- **精简主页与平板双栏重构**：
  - 点击非假期日期直接弹出完整黄历/通胜弹窗（`#almanacModal`），假期日期继续弹出假期解说弹窗。
  - 移除主页 `#tongshengQuickCard`，手机端更清爽。
  - 平板宽屏双栏（`>=600px`）调整为 **左月历 + 右「当天记录」**。
- **运势页免责声明**：在 `#pageFortune` 底部新增小字提示「以上运势及测算结果仅供娱乐参考，请勿作为重大决策依据。」
- **跑马日历深色模式优化**：采用深炭灰底（`#121214` / `#1e1e22`）+ 半透明暗金黄假期高亮（`rgba(250, 204, 21, 0.16)` / `#fde047`）+ 珊瑚红（`#f87171`）重点数字。

---

## v13.34（VERSION_CODE=50）
### 平板双栏优化 + 桌面组件统一入口 + 假期格子细节打磨
- **修复平板双栏重叠并合并卡片**：移除独立的 `#holidayDetailCard`（点击日期弹窗看解说），将原 `#almanacDetailCard` 的农历、公历、宜忌合并进 `#tongshengQuickCard`，并在平板双栏模式下固定放置于右侧栏。
- **桌面组件统一弹窗入口**：设置页将原有多个「添加到桌面」按钮收敛为一行「添加桌面组件 + 刷新」，点击后弹出 `#widgetPickerModal` 可选择 **跑马大字月历 / 标准月历 / 今日概览 / 倒计时与纪念日**。
- **界面细节优化**：
  - 连续学校假期格子不再重复显示 `🎒` 书包图标，仅保留黄底与右上角 `校` 角标；公共假期与特定节日仍保留对应图案。
  - 强化「今天 / 选中」叠加假期日期时的金色内边框提示（`.cell.today.holiday-my` / `.cell.selected.holiday-my` 等）。
  - 月历底部提示更新为「左右滑动切换月份 · 点击假期看解说」。

---

## v13.33（VERSION_CODE=49）
### 修复假期弹窗 & 通胜历核心增强
- **修复假期弹窗显示问题**：修正 `#holidayPopupModal` 开关类名为 `.open`（对齐 `.modal-backdrop.open` 样式规则），点击马来西亚公共假期或学校假期日期即可正常弹出解说卡片。
- **新增独立「通胜速览」卡片**：在主日历页新增 `#tongshengQuickCard`，直观展示值神（黄道/黑道）、建除十二神、二十八星宿、生肖冲煞、日柱纳音、吉神方位（财/喜/福/阳贵/阴贵）与彭祖百忌，并支持一键打开完整通胜。
- **完整黄历补充通胜字段**：`getAlmanac()` 新增二十八星宿（`MANSIONS_28`）与阳贵/阴贵神方位，并同步显示在 `#almanacModal` 中。

---

## v13.32（VERSION_CODE=48）
### 统一黄色假期高亮 + 节日图案 + 完善点击解说
- **所有假期统一黄色高亮**：标准月历与跑马大字视图中，马来西亚公共假期与学校假期统一使用传统跑马日历风格的黄色底高亮（深色模式同步适配柔和金黄底），保留 `假` / `校` 角标区分。
- **假期格子新增节日图案**：新增 `getHolidayIcon()` 为新年、开斋节、哈芝节、屠妖节、卫塞节、圣诞节、国庆日、大马日、劳动节、元首/苏丹诞辰、端午、中秋、元宵、除夕、学校假期等自动显示小巧节日图案。
- **点击日期弹出假期解说**：点击带有公共假期或学校假期的日期弹出统一黄底风格的解说卡片，展示假期名称、日期农历与说明（并保留直达详细黄历入口）。

---

## v13.31（VERSION_CODE=47）
### 纯马来西亚假期（黄底高亮 + 弹窗详情）& 新增学校假期
- **马来西亚公假黄色高亮**：标准月历、跑马大字视图及桌面小组件中，所有马来西亚公共假期统一使用黄底红字高亮（贴近传统跑马日历习惯）。
- **点击日期弹出假期详情**：点击带有公共假期或学校假期的日期时，弹出详情卡片展示假期名称、说明及学校假期分组（A组 / B组），并提供直达详细黄历按钮。
- **新增马来西亚学校假期**：内置 KPM 2026–2027 年官方学年假期与额外节日假，根据所选州属自动匹配 A 组（吉打/吉兰丹/登嘉楼）或 B 组（含柔佛等其他州属），可在设置页开关。
- **精简为纯马来西亚假期模式**：移除中国法定假期（休/班）高亮和设置页中的「假期地区」切换选项，仅保留春节、元宵、端午、中秋等中国传统节日文字。

---

## v13.30（VERSION_CODE=46）
### 连假提示下移 & 新增「跑马大字月历」桌面小组件
- **连假提示下移**：将 `#longWeekendBanner` 从日历顶部移至网格下方、`左右滑动切换月份` 提示上方，切换月份时日历顶边保持稳定不再上下跳动。
- **新增「跑马大字月历」桌面小组件**：独立于原版桌面月历的 `HorseCalendarWidgetProvider`，白底高对比、左侧彩色星期栏、右侧自动适配 5/6 列宽格，公共假期黄底大红字高亮，点击直达当天详情，支持标题栏翻月与回今天。
- **设置页快捷添加入口**：在「设置 → 桌面小组件」区域支持一键将跑马大字月历添加到桌面（兼容支持固定小组件的桌面启动器）。

---

## v13.29（VERSION_CODE=45）
### 新增「跑马大字视图（白底粗体、5列宽格）」
- **外观与显示新增开关**：在「设置 → 外观与显示」的「字体大小」下方新增 **跑马大字视图**（`关闭 / 开启`），点击即时切换并本地持久化（`mi_cal_v1329_horse_mode`）。
- **跑马日历宽格排版**：开启后主月历自动切换为经典马来西亚跑马日历风格——纯白高对比底色、左侧固定彩色星期栏（中文 + 英文 `SUN~SAT`）、右侧按当月实际周数铺排 **5 列宽格**（跨 6 周月份自动适配为 6 列，非本月空格留白不干扰）。
- **大字号高对比与假期突出**：公历数字放大加粗（`24–26px / 900`），平日深蓝、周日与公假大红，公共假期底色改为醒目浅黄并保留 `假 / 休` 角标、农历、记事点与经期点。
- **备份兼容**：`horseMode` 偏好已纳入全量 JSON 备份导出与导入恢复。

---

## v13.28（VERSION_CODE=44）
### 记录分类显示、八字回填、备份提醒与初始化加固
- **「当天记录」显示记账分类与备注**：每笔支出/收入独立成行展示，右侧补充浅色 `分类 · 备注`（无备注时仅显示分类），点击跳转至「记录 → 记账」。
- **八字页自动回填日期与时辰**：启动时自动读取已保存的 `mi_cal_v1313_bazi_birth`（未保存则默认 `1992-01-13` 与 `午时`），避免首次打开显示空白 `年 / 月 / 日` 占位；优化「排盘分析五行」按钮文字对比度。
- **设置页备份逾期提醒**：`renderLastBackupTime()` 检测到从未备份或距离上次备份超过 30 天时，在 `上次备份` 旁显示低调橙色提醒。
- **加固运势子页初始化与防重复绑定**：为 `renderAll()` 内的 `baziCalcBtn` 增加防重复绑定守卫，避免多次刷新页面叠加点击监听。
- **精简更新弹窗文案**：`whats_new.txt` 仅保留简洁标题，不再展示冒号后的技术细节。

---

## v13.27（VERSION_CODE=43）
### 桌面月历小组件支持更窄尺寸调整
- **收窄月历小组件最小宽度**：在 `app/src/main/res/xml/month_calendar_widget_info.xml` 中补充 `android:minResizeWidth="140dp"` 和 `android:minResizeHeight="140dp"`，并将默认 `minWidth`/`minHeight` 调整为 `180dp`/`160dp`、`targetCellWidth`/`targetCellHeight` 调整为 `3`/`3`。
- **扁平化打包结构**：发布压缩包不再包含 `personal-calendar-main/` 外层目录，方便直接上传覆盖。

---

## v13.26（VERSION_CODE=42）
### 修复星座与八字时辰下拉框 & 统一当天记录开支样式
- **修复八字「出生时辰」下拉框无反应**：`initBaziForm()` 此前位于 `renderAll()` 函数作用域内部，切换子页时调用会抛出 `ReferenceError`；现已改为全局可调用并新增顶层 `populateBaziHourOptions()` 启动填充，确保 12 时辰立即可选（同时加固「速配」「周易」子页切换）。
- **修复「星座」下拉框为空**：恢复在 v13.25 清理紫微流日时被误删的 `populateZodiacSelects()` 初始化调用。
- **优化「当天记录」开支显示**：将支出 / 收入从上方小标签改为与记事统一的圆角列表项样式，点击直接跳转至「记录 → 记账」。

---

## v13.25（VERSION_CODE=41）
### 假期资讯独立成卡 & 老黄历卡片极简瘦身
- **独立「假期资讯」卡片**：在「当天记录」与「老黄历」之间新增独立卡片（统一 `12px` 间距），当天无假期自动隐藏；内置马来西亚（含柔佛州级假期）与中国常见法定节假日的离线简短解说，并收纳「还有 X 天」倒计时标签。
- **老黄历卡片瘦身**：移除首页老黄历卡片底部的「紫微流日 / 流月速览」区块（完整命盘仍保留在「运势 → 紫微斗数」内），同时移除右上角不相关标签，只保留农历、公历与宜忌。

---

## v13.24（VERSION_CODE=40）
### 修复全量备份导出 / 导入无反应
- **核心修复**：将全量备份所引用的偏好与塔罗存储键名统一收口为顶层 `BACKUP_KEYS` 常量，修复 v13.23 中 `ACCENT_KEY` / `FONT_SCALE_KEY` 因位于 `renderAll()` 函数作用域内导致的 `ReferenceError`（此前点击「导出全量备份」会静默报错无反应）。
- **异常兜底**：为 `exportBackupAsFile()` 补充 `try/catch` 错误提示，防止异常时静默无响应。

---

## v13.23（VERSION_CODE=39）
### 当天记录整合、设置精简与全量备份升级
- **「当天记录」卡片整合**：将原本位于老黄历详情卡右上角的当日收支（支出/收入）和经期状态（经期/预测经期）全部移入独立卡片，三项任一有数据时显示，点击标签或「去管理 ›」智能跳转到对应子标签。
- **统一三段卡片间距**：日历 → 当天记录 → 老黄历之间的垂直间距统一为 `12px`，同步适配大屏/折叠屏双栏布局。
- **精简设置页**：移除「默认星座」「默认生肖」两行设置，并删除设置页中重复的「已保存记事」列表与搜索框。
- **全量备份与恢复（v2）**：在既有数据基础上补齐主题配色、字体大小、简繁语言、小组件透明度、自定义假期链接、塔罗牌记忆（最后一次抽牌状态、历史记录、塔罗日记、打卡记录）、八字生辰与求签记录；继续兼容旧版备份文件导入。

---

## v13.22（VERSION_CODE=38）
### 日历页记事独立卡片排版
- **独立「当天记事」卡片**：将记事区域从老黄历详情卡中移出，调整为 **日历 → 记事 → 黄历** 独立三段式排版，查看更直观。
- **保留快捷跳转与自动隐藏**：当天无记事时自动隐藏不占空间；有记事时点击条目或「去管理 ›」直接跳转至 `记录 → 记事`。
- **双栏布局适配**：更新大屏/折叠屏 `@media` 样式，将 `#dayNotesBox` 置于左栏月历下方。

---

## v13.21（VERSION_CODE=37）
### 界面精简与记录功能统一迁移
- **移除底部「黄历」Tab**：底栏改为更清爽的 4 列布局（日历 · 记录 · 运势 · 设置），黄历完整信息继续通过日历详情卡弹出查看；外部 `almanac` 深链自动跳转日历并弹出黄历详情。
- **日历页只读化、更干净**：移除日历下方的「重要日期倒计时」卡片以及记事输入框/提醒下拉框；当天有记事时保留简洁的只读展示与「去管理 ›」快捷入口。
- **「记录」页完整承接录入与管理**：
  - `记录 → 记事` 新增日期选择、内容输入、本地提醒（当天 09:00）与单条删除功能。
  - `记录 → 倒计时` 补全公历/农历切换与本地提醒（当天 / 提前 1 天 09:00）。

---

## v13.20（VERSION_CODE=36）
### 新增记账、经期记录与全马假期选项
- **轻量记账**：内置于「记录 → 记账」子标签，支持支出/收入切换、常用分类、默认 `RM`（可切 `¥ / $`）、月度收支结余与前 3 分类占比条，并在日历当日详情同步显示收支标签。
- **经期记录**：内置于「记录 → 经期」子标签，支持一键开始/结束打卡、手动补录（流量/备注）、平均周期预测，以及主日历柔和粉点/虚线预测点标记（纯本地保存）。
- **设置页开关**：新增「启用记账」「默认货币」「启用经期记录」「主日历显示经期标记」「平均周期 / 持续天数」，关闭模块后自动隐藏对应标签与日历标记。
- **全马假期选项**：马来西亚州属下拉框新增 `全马 (全国+各州)`（`ALL`），自动请求不带州属筛选的 API 并合并同日多项假期。
- **备份兼容**：`buildFullBackupPayload` 与导入逻辑新增 `ledger`、`period` 及模块设置字段，完全兼容旧版备份文件。

---

## v13.19（VERSION_CODE=35）
### 紧急修复
- **修复日历空白与黄历不显示（JS TDZ 报错）**：将 `HOLIDAY_STATE_KEY` 与 `holidayState` 的声明与读取移至设置页州属下拉框初始化之前，彻底消除 `ReferenceError`。
- **修复底栏换行并收紧高度**：`.bottom-nav` 从 `repeat(4, 1fr)` 改为 `repeat(5, minmax(0, 1fr))`，调整为更紧凑的 5 Tab 单行布局（缩小图标至 `20px`、字号 `10.5px`、收紧上下间距）。
- **倒计时行细节修复**：为 `.cd-check` 增加 `white-space: nowrap; flex-shrink: 0;`，防止「每年重复」折成两行。

---

## v13.18（VERSION_CODE=34）
### 稳定性、独立记录页、倒计时小组件与大马州属切换
- **底层稳定性**：
  - `UpdateManager.java` 优化 APK 匹配逻辑，优先匹配当前版本对应的 `personal-wannianli-almanac-<tag>.apk`，避免 Release 残留旧包导致 SHA-256 校验失败。
  - `.github/workflows/release-apk.yml` 上传前自动清理同 tag 下的旧 `.apk` 残留文件。
- **新增「记录」独立页**：底栏升级为 5 Tab（日历 / 黄历 / 记录 / 运势 / 设置），集中管理倒计时、纪念日（已过 X 天）与日历记事汇总，支持搜索与一键跳转。
- **新增 2×2 桌面小组件**：`CountdownWidgetProvider` 展示最近 3 条倒计时/纪念日，同步背景透明度与深浅色主题，支持应用内一键添加到桌面。
- **支持切换马来西亚州属**：设置页新增 16 州/联邦直辖区选择（默认柔佛 `JHR`），切换后自动重新同步假期。
- **细节打磨**：默认备份文件名统一为 `WannianliAlmanac-backup-YYYYMMDD.json`（兼容旧版备份）。

---

## v13.17（VERSION_CODE=33）
### 桌面小组件交互升级
- **应用内一键添加小组件**：在设置页「桌面月历小组件」与「今日概览小组件」新增「添加到桌面」按钮（基于 `AppWidgetManager.requestPinAppWidget()`，兼容不支持一键添加的桌面并给出提示）。
- **点击直达（Deep Link）**：
  - 点击月历小组件中的任意日期，打开 App 自动切换到该年月并选中该日期。
  - 点击「今日概览」小组件日期/标题区域直达**老黄历**页，点击副标题（倒计时/假期）回到**日历**页。
- **小组件背景透明度切换**：设置页新增「实体 / 半透明 / 全透明」三档切换，立即保存并同步刷新月历与今日概览小组件。
- **保留快捷翻月操作**：桌面月历标题栏继续提供 `‹` 上月、`›` 下月 与 `今` 一键回今天按钮。

### 本次上传覆盖文件
1. `version.properties`
2. `CHANGELOG.md`
3. `app/src/main/assets/whats_new.txt`
4. `app/src/main/assets/mi_calendar_lite.html`
5. `app/src/main/java/com/personal/calendar/HolidayStore.java`
6. `app/src/main/java/com/personal/calendar/MonthCalendarWidgetProvider.java`
7. `app/src/main/java/com/personal/calendar/TodayGlanceWidgetProvider.java`
8. `app/src/main/java/com/personal/calendar/MainActivity.java`
9. `app/src/main/res/drawable/widget_bg_dark_translucent.xml`（新增）
10. `app/src/main/res/drawable/widget_bg_light_translucent.xml`（新增）
11. `app/src/main/res/drawable/widget_bg_dark_transparent.xml`（新增）
12. `app/src/main/res/drawable/widget_bg_light_transparent.xml`（新增）

---

## v13.16（VERSION_CODE=32）
### 体验优化与 2027 假期核对
- **APK 正式包改名**：`.github/workflows/release-apk.yml` 输出文件名调整为 `personal-wannianli-almanac-${TAG_NAME}.apk`。
- **动态版本号与旧标识清理**：
  - 分享卡片底部由写死 `v13.11` 改为动态读取当前应用版本号。
  - `UpdateManager.java` 中的 User-Agent 统一清理旧名称 `PersonalCalendar-Android/13.9`，改为 `WannianliAlmanac-Android/13.16`。
- **2027 年马中假期核对**：
  - 确认 2027 年中国法定节假日与调休安排已与国务院办公厅通知一致。
  - 确认 2027 年马来西亚柔佛假期，移除 `2027-10-28` 屠妖节的 `(预估)` 标注，并更新 `holidays.json` 日期为 `2026-12-30`。
- **设置页实用小优化**：
  - 「导出/导入备份文件」下方新增一行轻量级「上次备份时间」记录（仅导出成功时更新，无多余弹窗）。
  - 「软件更新」分组新增「分享下载页」按钮，支持一键复制 GitHub Releases 最新版链接。

### 本次上传覆盖文件
1. `version.properties`
2. `CHANGELOG.md`
3. `holidays.json`
4. `.github/workflows/release-apk.yml`
5. `app/src/main/assets/whats_new.txt`
6. `app/src/main/assets/mi_calendar_lite.html`
7. `app/src/main/java/com/personal/calendar/HolidayStore.java`
8. `app/src/main/java/com/personalcalendar/update/UpdateManager.java`

---

## v13.15（VERSION_CODE=31）
### 优化与开源准备
- **精简「关于」页面文案**：
  - 将设置页底部的「关于」介绍替换为简短清爽的应用说明，并去掉固定版本号（与上方版本信息分离，后续维护更省心）。
- **更新开源仓库地址**：
  - 将 `UpdateManager.java` 中的检查更新接口地址更新为 `awchiawei-creator/wannianli-almanac`。
- **补齐开源项目文件**：
  - 新增 `README.md` 与 `LICENSE`（MIT 协议）。
  - 移除一次性签名脚本 `.github/workflows/generate-keystore.yml`。

### 本次上传覆盖文件
1. `version.properties`
2. `CHANGELOG.md`
3. `README.md`（新增）
4. `LICENSE`（新增）
5. `app/src/main/assets/whats_new.txt`
6. `app/src/main/assets/mi_calendar_lite.html`
7. `app/src/main/java/com/personalcalendar/update/UpdateManager.java`

*(注：请在 GitHub 仓库手动删除 `.github/workflows/generate-keystore.yml`，因为网页端覆盖上传不会自动删除旧文件。)*

---

## v13.14（VERSION_CODE=30）
### 优化与修复
- **精简星座运势页标题栏**：
  - 移除右上角多余的「弹窗详情」按钮，仅保留「在线接口 / 离线推演」状态标签。
- **每日一签设为首位标签**：
  - 将运势顶部标签栏中的「每日一签」移至最左侧第一位，并默认打开每日一签。
- **修复每日一签横屏 / 平板排版**：
  - 将横屏与平板下的每日一签从双栏错位网格改为居中单栏布局（最大宽度 560px，财神/喜神/福神标签、签文卡片与保存/分享按钮居中对齐）。

### 本次上传覆盖文件
1. `version.properties`
2. `CHANGELOG.md`
3. `app/src/main/assets/whats_new.txt`
4. `app/src/main/assets/mi_calendar_lite.html`

---

## v13.13（VERSION_CODE=29）
### 新增与优化
- **中文简/繁实时切换**：
  - 设置页「外观与显示」新增简体 / 繁體切换，全离线即时转换界面文字并自动记住偏好。
- **修复 v13.13 自检语法问题**：
  - 补回 `renderAll()` 函数声明，确保脚本括号完全平衡、页面正常初始化。
- **数据备份改为纯文件备份**：
  - 移除复制/粘贴 JSON 文本框，使用系统文件选择器一键导出/导入 `.json` 备份文件。
  - 导入前继续保留条数预览弹窗与自动本地快照功能。
- **每日运势 + 穿搭幸运指南**：
  - 星座运势页新增今日能量指数、宜穿颜色、财神方位、吉利数字与吉利时辰指南。
- **周易起卦 / 梅花易数**：
  - 运势页新增「周易」子标签，全离线支持时间起卦、摇铜钱与数字起卦，覆盖 64 卦及动爻变卦展示。
- **塔罗牌阵与抽牌日记**：
  - 塔罗页新增「每日一牌打卡」（含连续打卡天数）、「三牌阵（过去/现在/未来）」快捷按钮与本地抽牌日记。
- **八字简盘与五行喜忌**：
  - 运势页新增「八字」子标签，全离线排四柱天干地支、绘制五行强弱条形图并给出补益建议。

### 本次上传覆盖文件
1. `version.properties`
2. `CHANGELOG.md`
3. `app/src/main/assets/whats_new.txt`
4. `app/src/main/assets/mi_calendar_lite.html`
5. `app/src/main/java/com/personal/calendar/MainActivity.java`

---

## v13.12（VERSION_CODE=28）
### 新增与优化
- **双人速配 / 缘分合盘优化**：
  - 修复首次进入「速配」页面时星座与生肖下拉框未初始化的问题。
  - 新增「开始配对」与「一键清除」按钮，选完再点击配对出结果，清除后需重新点击配对。
- **倒计时 & 记事本地通知提醒**：
  - 倒计时支持选择「不提醒 / 当天 09:00 / 提前1天 09:00」，记事支持选择「不提醒 / 当天 09:00」。
  - 设置页新增「测试提醒」按钮，方便授权与验证通知效果。
- **数据备份体验优化**：
  - 导入备份 JSON 时实时预览记事天数/条数、倒计时项数与偏好项数。
  - 新增「自动本地快照」：导入前自动备份当前数据，也支持手动创建快照与一键恢复。
- **精简更新弹窗与发布说明**：
  - `release-apk.yml` 不再把冗长的 `CHANGELOG.md` 覆盖到 `whats_new.txt`，仅保留简短的用户向功能说明。

### 本次上传覆盖文件
1. `version.properties`
2. `CHANGELOG.md`
3. `app/src/main/assets/whats_new.txt`
4. `app/src/main/assets/mi_calendar_lite.html`
5. `app/src/main/java/com/personal/calendar/MainActivity.java`
6. `app/src/main/java/com/personal/calendar/ReminderReceiver.java`（**新增文件**）
7. `app/src/main/AndroidManifest.xml`
8. `.github/workflows/release-apk.yml`

---

## v13.11（VERSION_CODE=27）
### 新增与优化
- **双人速配 / 缘分合盘**：
  - 运势页新增「速配」子标签，支持输入双方昵称、选择星座与生肖，全离线计算星座契合度、生肖六合/三合/相冲/相害提示与相处小贴士。
- **运势卡片一键保存 / 分享**：
  - 星座运势、每日一签、双人速配均新增「保存卡片」与「分享卡片」按钮，使用 Canvas 生成 900×1200 竖版 PNG 卡片，支持保存至相册（`Pictures/PersonalCalendar`）或调用系统分享菜单发送给好友。
  - `MainActivity.java` 新增 `saveCardImage` / `shareCardImage` 原生桥接方法，`file_paths.xml` 新增 `shared_cards` 共享目录。
- **字号缩放与主题配色**：
  - 设置页「外观与显示」新增 **字体大小**（标准 / 偏大 / 大号）与 **主题配色**（天空蓝 / 新春红 / 青瓷绿 / 暮光紫），均保存在本机并即时生效。
- **恢复自动构建工作流触发条件**：
  - `.github/workflows/release-apk.yml` 已补回 `push.branches: [main]` 与 `workflow_dispatch:`，恢复上传到 `main` 自动构建与手动运行能力。

### 本次上传覆盖文件
1. `version.properties`
2. `CHANGELOG.md`
3. `app/src/main/assets/whats_new.txt`
4. `app/src/main/assets/mi_calendar_lite.html`
5. `app/src/main/java/com/personal/calendar/MainActivity.java`
6. `app/src/main/res/xml/file_paths.xml`
7. `.github/workflows/release-apk.yml`（**务必覆盖上传此文件**，已补回 `main` 分支自动构建与手动触发）

---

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
