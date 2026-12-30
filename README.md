# 万年历 · 离线黄历与运势 (`wannianli-almanac`)

一款轻量、无广告、数据全本地保存的 Android 个人万年历应用，集日历记事、马中假期、传统老黄历与多种离线运势工具于一体。

## 下载安装

前往本仓库右侧 **[Releases](https://github.com/awchiawei-creator/wannianli-almanac/releases/latest)** 页面下载最新版本的 APK 安装即可。

> **隐私与数据说明**：所有记事、倒计时、排盘资料与偏好设置均仅保存在本机，覆盖安装保留原数据；也支持通过系统文件选择器导出 / 导入 `.json` 备份。

## 主要功能

- **日历与假期**：公历 / 农历对照、马来西亚与中国节假日显示、重要日期倒计时、本地通知提醒、简繁体实时切换与深浅主题。
- **传统黄历**：每日宜忌、吉神方位、时辰吉凶、穿搭指南等参考信息。
- **离线运势工具**：
  - 每日一签（支持生成并保存 / 分享签文卡片）
  - 星座运势与十二生肖
  - 紫微斗数排盘
  - 78 张离线塔罗牌阵与日记
  - 周易起卦与八字简盘
  - 缘分速配
- **桌面小组件**：提供月历小组件与今日概览小组件。
- **应用内更新**：自动检测 GitHub Releases 新版本。

> *免责声明：应用内所有运势、占卜与排盘内容仅供文化学习与日常娱乐参考。*

## 二次开发 / 自行编译提示

本项目使用 GitHub Actions 自动构建 APK。如果你 Fork 本仓库自行编译发布：
1. 在 **Settings → Secrets and variables → Actions** 中配置你自己的签名密钥（`RELEASE_KEYSTORE_BASE64`、`RELEASE_STORE_PASSWORD`、`RELEASE_KEY_ALIAS`、`RELEASE_KEY_PASSWORD`）。
2. 修改 `app/src/main/java/com/personalcalendar/update/UpdateManager.java` 中的 Releases 接口地址，指向你自己的仓库。

## 开源协议

本项目基于 [MIT License](LICENSE) 开源。
