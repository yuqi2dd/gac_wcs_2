# 公共组件参考

## 查询表单：`app-query-form`

- 配置类型：`QueryFormConfig`、`QueryFieldConfig`。
- 支持字段类型：input、select、radio、date、dateRange、number、textarea、custom。
- `custom` 可传模板，用于特殊查询控件。
- 支持折叠、默认布局、字段自动查询。

## 列表表格：`app-data-list` + `app-ant-table`

- `app-data-list` 封装表格和卡片容器。
- 表格配置使用 `AntTableConfig`。
- `headers` 定义列，支持排序、固定列、模板渲染。
- 需要勾选行时，数据必须包含稳定 `id`。
- 页面负责维护分页、loading、选中项和刷新逻辑。

## 树形表格：`app-tree-table`

- 适合树形数据展示和选择。
- 行数据需要包含 `id` 和 `children`。
- 展开状态由组件内部缓存，页面应提供稳定数据引用。

## 详情展示：`app-data-table`

- 配置类型：`DataTableConfig`。
- `fields` 支持 formatter、template、defaultValue。
- `column` 控制每行列数。
- `cardTitle` 支持 i18n key。

## 弹窗表单：`FormModalService`

- 配置类型：`FormModalConfig`、`FormFieldConfig`。
- 支持 input、password、select、textarea、number、date、radio、checkbox、custom。
- 支持 `validationMessages`、`beforeSubmit`、`customButtons`。
- `extraData` 可注入只读业务字段并随提交带出。
