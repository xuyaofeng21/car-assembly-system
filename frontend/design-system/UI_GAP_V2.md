# UI V2 差异清单（UI-UX-PRO-MAX）

## 基线来源
- `design-system/DESIGN_SYSTEM_V2.md`
- `design-system/STACK_VUE_V2.md`
- 目标风格：Lark/Notion Like，Modern SaaS，轻量、清晰、可读。

## 差异项与整改

1. 颜色与语义层
- 问题：部分页面仍有偏重工业风的色块与边框表达。
- 处理：统一到主题变量，状态色使用浅底深字语义（success/processing/warn/danger）。
- 文件：`src/styles/theme.scss`、`src/styles/element-plus-overrides.scss`、`src/views/Stations.vue`。

2. 卡片/弹窗/按钮一致性
- 问题：默认按钮、危险按钮、弹窗 footer 样式不统一。
- 处理：补齐 default/danger 按钮规范，弹窗 footer 增加分隔线和统一间距。
- 文件：`src/styles/element-plus-overrides.scss`。

3. 表格可读性
- 问题：各业务页表格虽已统一，但部分页面视觉强度偏高。
- 处理：保持白底表头、56px 行高、移除竖线；统一 hover 强度。
- 文件：`src/styles/element-plus-overrides.scss`。

4. 导航与可访问性
- 问题：导航折叠按钮缺少 `aria-expanded`。
- 处理：增加动态 `aria-expanded`，提升语义可访问性。
- 文件：`src/views/Layout.vue`。

5. Dashboard 信息层次
- 问题：异常告警长文本可读性差。
- 处理：改为单行截断 + tooltip 展开，避免卡片撑高。
- 文件：`src/views/Dashboard.vue`。

6. 业务页头部风格割裂
- 问题：Resources 局部 header 底色与全站不一致。
- 处理：统一为白色卡头。
- 文件：`src/views/Resources.vue`。

7. 断点与间距
- 问题：全局只在 992/768 强化，1200 档缺少收口。
- 处理：新增 1200 档间距与头部高度细调。
- 文件：`src/styles/theme.scss`。

## 当前残留项（下一轮可继续）
- 可选：进一步弱化 Login 装饰图形密度，使风格更接近飞书极简登录页。
- 可选：将 Dashboard 和 Statistics 的图表颜色映射抽到统一 `chart palette` 常量。
- 可选：部分历史中文文案编码显示异常（文件内遗留），建议单独进行文案编码清理。

## 回归建议
- 构建：`npm run build`
- 页面回归：Login / Dashboard / Orders / Tasks / Resources / Statistics
- 响应式：1920x1080、1366x768、768x1024、390x844
