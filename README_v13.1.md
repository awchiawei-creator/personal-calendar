# PersonalCalendar v13.1 修复说明

本包基于 **v13.0** 修复至 **v13.1**（`VERSION_CODE=17`）：

## 根本原因
在 `mi_calendar_lite.html` 中，主脚本的外层闭包 `})();` 误放在第 3443 行，导致后面新增的 **连假提示、重要日期倒计时、检查更新回调/按钮绑定、紫微流日速览** 全部落在了闭包外部：
1. `renderAll()` 内部调用 `renderGrid()` 时触发 `ReferenceError: renderLongWeekendBanner is not defined`，中断了后面的 `renderDetail()` —— 因此日历卡片停留在初始占位文字（`农历 / 公历信息 / 宜 - / 忌 -`），「距离今天还有多少天 / 已过去多少天」徽章也无法渲染。
2. `checkUpdateBtn` 绑定位于闭包外，访问不到 `$` 和 `bridge`，导致点击「检查更新」完全无反应。
3. 而「立即刷新」按钮位于闭包内部，因此仍能正常弹出「已发送桌面卡片刷新指令」。

## 本次修复内容
1. **修复闭包与初始化顺序（`mi_calendar_lite.html`）**：
   - 将 `})();` 及 `renderAll()` 等初始化调用统一移到 `<script>` 末尾，确保所有模块、回调与按钮事件都在同一个作用域内正常加载。
   - 恢复日历详情区农历、公历、黄历宜忌、以及「今天 / 还有 X 天 / 已过去 X 天」徽章显示。
   - 恢复「检查更新」「紫微流日/流月速览」「连假提示」「重要日期倒计时」全部交互。
2. **检查更新改为原生居中弹窗（`MainActivity.java` + `mi_calendar_lite.html`）**：
   - 点击「检查更新」瞬间立即显示「正在检查 GitHub 最新版本...」并禁用按钮，移除会吞掉错误的空 `catch (_)`。
   - 在 `MainActivity.java` 中增加原生 `AlertDialog` 居中弹窗，无论是 **当前已是最新版本（v13.1）**、**发现新版本**（可直接点「下载并安装」）还是 **检查更新失败**，都会明确弹窗提示。
3. **版本升级**：`version.properties` 更新为 `VERSION_NAME=13.1`、`VERSION_CODE=17`。

## 上传步骤
只需上传覆盖以下 4 个文件（**跳过 `.github` 文件夹**，避免覆盖你的自动发布 workflow）：
1. `version.properties`
2. `app/src/main/assets/mi_calendar_lite.html`
3. `app/src/main/java/com/personal/calendar/MainActivity.java`
4. `app/src/main/java/com/personalcalendar/update/UpdateManager.java`
