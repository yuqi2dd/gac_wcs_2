# 前端公共组件和 i18n 规范

## 公共组件优先级

- 查询表单优先使用 `app-query-form`。
- 列表优先使用 `app-data-list`，内部封装 `app-ant-table`。
- 详情展示优先使用 `app-data-table`。
- 弹窗表单优先使用 `FormModalService`。
- 树形列表优先复用现有 tree/table 组件。

## 表格

- 表格行数据需要稳定 `id`。
- 分页、排序、loading 由页面状态集中维护。
- 批量选择时同步维护已选数组，避免翻页丢失选择。

## 表单

- 查询表单字段写入 config。
- 弹窗表单字段写入 FormModalConfig。
- 提交前转换放在 config 或组件方法中，避免 html 里写复杂逻辑。

## i18n

- 新增页面文案写入 `src/assets/i18n/messages.json`。
- key 使用业务域分组，例如 `system.user.table.userId`。
- 不把可展示文案硬编码在组件逻辑中。
- 错误提示优先展示后端 `message`，必要时再补前端默认提示。
