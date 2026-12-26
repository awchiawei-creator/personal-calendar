# PersonalCalendar v12.2 更新包说明

包含按顺序落地的三项工程配置与代码：
1. **#5 版本号单一来源**：`version.properties`、`app/build.gradle.snippet`、`MainActivityVersionSnippet.java`、`mi_calendar_version_snippet.js`
2. **#2 正式签名与 SHA256SUMS**：`.github/workflows/release-apk.yml`（含 Tag 一致性校验、zipalign/apksigner 签名、SHA256SUMS.txt 上传）
3. **#1 应用内检查更新与校验安装**：`UpdateManager.java`、`AndroidManifest.snippet.xml`、`res/xml/file_paths.xml`

## 使用步骤
1. 将压缩包内文件合并到 `personal-calendar` 仓库对应目录。
2. 在 GitHub `Settings -> Secrets and variables -> Actions -> Repository secrets` 配置：
   - `RELEASE_KEYSTORE_BASE64`
   - `RELEASE_STORE_PASSWORD`
   - `RELEASE_KEY_ALIAS`
   - `RELEASE_KEY_PASSWORD`
3. 推送 `v12.2` 标签触发构建并核对 Release Assets 中的 APK 与 `SHA256SUMS.txt`。
