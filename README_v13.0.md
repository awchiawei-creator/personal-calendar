# PersonalCalendar v13.0 更新说明（第二阶段）

本包基于 **v12.3** 升级至 **v13.0**（`VERSION_CODE=16`），包含以下修复与新功能：

1. **修复「检查更新」请求头（`UpdateManager.java`）**：
   - 为 GitHub Releases API 请求补充必需的 `User-Agent` 请求头，并增加 HTTP 状态码与错误流提示（避免无提示或被 GitHub 拒绝返回 403）。
2. **#1 塔罗牌阵扩展与占卜复盘记录**：
   - 新增 **关系五牌阵** 与 **二选一牌阵**。
   - 历史记录升级为「占卜日记 / 复盘」：支持标记 **待复盘 / 应验 / 部分应验 / 未应验**、补写并保存复盘笔记、单条删除记录（上限提升至 30 条，兼容旧版 `mi_cal_v11_tarot_history`）。
3. **#2 紫微流日 / 流月速览打通日历**：
   - 日历详情区新增「紫微流日 / 流月速览」卡片，自动读取已保存的生辰档案并联动显示选中日期的流月焦点与流日落宫，点击直接跳转到紫微斗数页。
4. **#3 新增桌面「今日速览」小组件（4×1）**：
   - 新增 `TodayGlanceWidgetProvider` 与 `widget_today_glance.xml`，显示今日公历、星期与下一马来西亚假期倒计时，支持深浅色自动跟随，点击直接打开 App。

## 上传与发布步骤
将压缩包内修改后的文件覆盖到 GitHub 仓库对应路径，然后新建 Release，Tag 填 **`v13.0`**，等待 Actions 自动编译上传 `PersonalCalendar-v13.0-debugsigned.apk` 与 `SHA256SUMS.txt` 即可。
