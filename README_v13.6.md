# PersonalCalendar v13.6 更新说明

本包基于 **v13.5** 升级至 **v13.6**（`VERSION_CODE=22`），新增两项更新体验优化：

1. **自动清理旧 APK 安装包（双重保障）**：
   - 每次启动 App 时，后台自动清空 `updates` 目录中残留的 `.apk` 文件（更新安装完成并打开新版后即自动删掉刚用过的安装包）。
   - 开始下载新 APK 之前，先清理目录里可能残留的旧 `.apk`，确保最多只保留 1 个待安装文件。
2. **每天自动静默检查更新（每 24 小时一次）**：
   - 启动时距离上次检查超过 24 小时，自动在后台查询 GitHub 最新 Release；无更新或无网络时完全静默，不打扰使用。
   - 发现新版本时自动弹出更新对话框，提供 **`下载并安装`**、**`稍后`** 和 **`忽略此版本`** 三个选项（忽略后同一版本不再主动弹窗，但在设置里手动点击「检查更新」仍可正常查看）。

## 上传步骤
只需上传覆盖以下 4 个文件（**跳过 `.github` 文件夹**，保留你的自动发布配置）：
1. `version.properties`
2. `app/src/main/assets/mi_calendar_lite.html`
3. `app/src/main/java/com/personal/calendar/MainActivity.java`
4. `app/src/main/java/com/personalcalendar/update/UpdateManager.java`
