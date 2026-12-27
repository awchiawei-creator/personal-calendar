# PersonalCalendar v13.7 更新说明

本包基于 **v13.6** 升级至 **v13.7**（`VERSION_CODE=23`），新增 3 项实用体验优化：

1. **更新弹窗显示 GitHub 更新日志（Release Notes）**：
   - `UpdateManager.java` 解析 GitHub Release API 返回的 `body` 字段（超过 600 字自动截断）。
   - 自动检测与手动检查更新的弹窗都会直接展示本次新版本的更新内容。
2. **记事 / 倒计时 / 偏好 全量备份与恢复**：
   - 「导出全量备份 JSON」会一并打包：所有本地记事、重要日期倒计时、主题/地区/周起始日/星座/生肖/紫微生辰偏好。
   - 「导入全量备份 JSON」兼容新版全量备份与旧版纯记事 JSON，自动合并去重并同步刷新桌面小组件。
3. **桌面小组件显示最近倒计时**：
   - 新增 `HolidayStore` / `AndroidBridge.saveCountdowns` 联动，添加/删除/导入倒计时或启动 App 时自动同步给桌面小组件。
   - 今日概览小组件（`TodayGlanceWidget`）优先显示最近的未到期倒计时（如「倒计时：出国（还有 5 天）」或「今日倒计时：生日」），无待办倒计时时自动回退显示下一假期。

## 上传步骤
只需上传覆盖以下 6 个文件（**跳过 `.github` 文件夹**，保留你的自动发布配置）：
1. `version.properties`
2. `app/src/main/assets/mi_calendar_lite.html`
3. `app/src/main/java/com/personal/calendar/HolidayStore.java`
4. `app/src/main/java/com/personal/calendar/MainActivity.java`
5. `app/src/main/java/com/personal/calendar/TodayGlanceWidgetProvider.java`
6. `app/src/main/java/com/personalcalendar/update/UpdateManager.java`
