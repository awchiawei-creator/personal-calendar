# PersonalCalendar v13.5 更新说明

本包基于 **v13.4** 升级至 **v13.5**（`VERSION_CODE=21`），修复折叠屏展开（如 Honor Magic V5）未触发双栏布局的问题：

1. **双栏触发断点降至 `600px`**：将 `@media (min-width: 768px)` 调整为 `@media (min-width: 600px)`，覆盖折叠屏展开内屏与小平板，普通手机竖屏不受影响。
2. **日历页双栏列宽自适应**：将 `grid-template-columns` 调整为 `minmax(0, 1.12fr) minmax(0, 0.88fr)` 并加上 `min-width: 0`，避免在 `600px ~ 750px` 宽度下右侧溢出或挤压。
3. **修复设置页标题跨栏选择器**：将 `#pageSettings > .page-header` 修正为 `#pageSettings > .header`，让「设置」标题和版本号在双栏模式下正确横跨顶部两栏。

## 上传步骤
只需上传覆盖以下 3 个文件（**跳过 `.github` 文件夹**，保留你的自动发布配置）：
1. `version.properties`
2. `app/src/main/assets/mi_calendar_lite.html`
3. `app/src/main/java/com/personalcalendar/update/UpdateManager.java`
