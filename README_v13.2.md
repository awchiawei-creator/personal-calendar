# PersonalCalendar v13.2 更新说明

本包基于 **v13.1** 升级至 **v13.2**（`VERSION_CODE=18`），新增 **十二生肖运势**：

1. **新增离线十二生肖运势引擎（`app/src/main/assets/shengxiao_engine.js`）**：
   - 支持鼠、牛、虎、兔、龙、蛇、马、羊、猴、鸡、狗、猪 12 生肖，内置地支、五行、参考年份、六合/三合/六冲/相害/相刑关系计算。
   - 支持 **今日 / 本周 / 本月 / 本年** 4 个周期切换，给出综合星级、四维评分进度条（事业/财运/感情/健康）、幸运色、幸运数字、吉利方位、贵人生肖与留意生肖。
2. **「运势」页子标签优化**：
   - 顶部子标签改为单行可滑动布局，完整显示 **星座 / 生肖 / 每日一签 / 紫微斗数 / 塔罗牌**。
   - 「生肖」页提供 6×2 生肖快捷选择网格，自动联动当前选中的日期，并在没有单独设置生肖时自动根据已保存的紫微生辰年份推断。
3. **「设置」页新增「默认生肖」选项**，与「运势 → 生肖」双向同步并保存在本机。

## 上传步骤
只需上传以下 4 个文件（**跳过 `.github` 文件夹**，保留你的自动发布配置）：
1. `version.properties`
2. `app/src/main/assets/shengxiao_engine.js`（新增）
3. `app/src/main/assets/mi_calendar_lite.html`
4. `app/src/main/java/com/personalcalendar/update/UpdateManager.java`
