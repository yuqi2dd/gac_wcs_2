# utils 工具参考

路径：`src/app/utils/`

## `date.ts`

- `formatDate`: 通用日期格式化。
- `formatDateTime`、`formatShortDateTime`: 日期时间格式化。
- `formatChineseDate`、`formatTime`、`formatShortTime`: 展示型时间格式化。
- `DateFormat`: 常用日期格式常量。
- `isValidDate`: 日期合法性判断。
- `DateRange`: 常用日期区间。

## `format.ts`

- `formatYesNo`、`formatEnableStatus`、`formatValidStatus`: 状态展示。
- `formatAmount`: 金额千分位和小数位格式化。
- `formatPercent`: 百分比格式化。
- `formatPhone`、`formatIdCard`: 脱敏展示。
- `formatMap`: 字典映射。
- `formatEllipsis`: 文本截断。

## `tools.ts`

- `fnGetRandomNum`: 生成随机整数。
- `fnGetFile`: 请求文件，支持 blob。
- `fnCheckForm`: 标记表单并触发校验。
- `fnClearFormArray`: 清空 `FormArray`。
- `fnStopMouseEvent`: 阻止事件传播。
- `fnGetReuseStrategyKeyFn`、`getDeepReuseStrategyKeyFn`: 路由复用 key。
- `fnGetPathWithoutParam`: 去除 query 参数。
- `fnGetUUID`: 生成 UUID。
- `fnGetBase64`: File 转 Base64。
- `fnStartOfDay`、`fnEndOfDay`: 当天起止时间戳。
- `fnFormatToHump`: kebab-case 转 camelCase。

## 树工具

- `fnTreeDataToMap`: 树数据转 map。
- `fnFlatDataHasParentToTree`: 扁平父子结构转树。
- `fnAddTreeDataGradeAndLeaf`: 补充 level 和 isLeaf。
- `fnFlattenTreeDataByDataList`: 树数据扁平化。
- `fnSortTreeData`: 树数据排序。
