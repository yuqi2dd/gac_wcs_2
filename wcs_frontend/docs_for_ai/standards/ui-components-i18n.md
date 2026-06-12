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
- `messages.json` 顶层 key 必须使用简体中文展示文案，不再新增 `common.button.confirm`、`system.user.table.userId` 这类英文点号 key。
- 每个资源项只保留 `zh-CN` 和 `en-US`，不再新增 `zh-TW`。
- `zh-CN` 的值必须等于中文 key，例如：

```json
{
  "确认": {
    "zh-CN": "确认",
    "en-US": "Confirm"
  }
}
```

- HTML 中使用中文 key：`{{ '确认' | translate }}`。
- TypeScript 中使用中文 key：`this.i18nService.translate('确认')`。
- 带参数文案使用中文 key + `{param}` 占位，例如：`this.i18nService.translate('已切换到岗位：{positionName}', { positionName })`。
- 相同中文文案使用同一个中文 key；如果英文翻译需要上下文差异，优先评估中文文案是否也应该区分，不要通过英文点号 key 区分。
- 不把可展示文案硬编码在组件逻辑中，除非该文案本身就是传给 `translate` 的中文 key。
- 错误提示优先展示后端 `message`，必要时再补前端默认提示。
- 新增或修改页面后，检查 `messages.json` 不包含 `zh-TW`、新增 key 是中文、`zh-CN === key`，并确认 `| translate` 和 `i18nService.translate(...)` 不使用英文点号 key。
