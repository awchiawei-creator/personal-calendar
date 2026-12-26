# PersonalCalendar v12.3 更新说明（第一阶段）

本包基于 **v12.2** 稳定版整理，包含第一阶段三项功能升级：

1. **#6 设置页「检查更新」接通**：
   - 在 `MainActivity.java` 接入 `UpdateManager`，通过 `AndroidBridge` 暴露 `checkAppUpdate()` 与 `downloadAndInstallUpdate()`。
   - 在设置页新增「软件更新」栏位，支持一键检查 GitHub Releases、校验 SHA-256 并触发安装。
2. **#4 记事与重要日期倒计时 + 未来日期剩余天数**：
   - 点击任意日期时，详情卡片顶部始终显示 `今天` / `还有 X 天` / `已过去 X 天`（未来日期高亮）。
   - 日历页新增「重要日期倒计时」卡片（本地 `localStorage` 存储，键名 `mi_cal_v123_countdowns`，不影响原有记事与排盘数据），支持添加、删除、自动按近期优先排序及点击跳转日期。
3. **#5 跑马日历假期高亮与连假拼假提示**：
   - 马来西亚假期（红底红字）与中国休息日（绿底绿字）在月历格子中醒目高亮，兼容浅色/深色主题。
   - 月历顶部自动计算并展示本月 **连假（≥3天）** 与 **拼假建议（请1休4+）**，点击提示可直接跳到对应日期。

## 版本与上传步骤
- 已同步更新 `version.properties`：`VERSION_NAME=12.3`、`VERSION_CODE=15`。
- 直接将以下 **4 个文件** 覆盖到 GitHub 仓库对应路径即可触发自动打包：
  1. `version.properties`
  2. `app/src/main/java/com/personal/calendar/MainActivity.java`
  3. `app/src/main/assets/mi_calendar_lite.html`
  4. `README_v12.3.md`（可选）
