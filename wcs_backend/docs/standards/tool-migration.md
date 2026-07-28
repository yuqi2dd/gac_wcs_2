# 后端工具类迁移规范

## 目标

旧系统工具类迁移遵循“小步迁移、按需沉淀”的原则。默认先复用新系统已有基础设施，不把旧 `util/helper` 整包搬入 `wcs_base`。

## 默认流程

每次遇到旧工具类，先做判定，再决定是否迁移：

1. 判断是否依赖 JSP、Struts、session、`setTransientVar`、旧分页器或页面状态。
2. 判断是否依赖 `HibernateTemplateEx`、`JdbcTemplateEx`、旧 `workbench.core.model.ds.EnumLoader`、XML 元数据或旧通用装载机制。
3. 判断该能力是否已经被 JDK、Spring、Apache Commons、JPA Repository、现有 `com.worldline.wcs.base.enums.EnumLoader`、`ApiResponse`、`WcsException` 等现有能力覆盖。
4. 判断它是否具备稳定业务语义，且会被多个菜单复用。
5. 只有满足可复用、可脱离旧 Web 上下文、边界清晰时，才允许沉淀到 `wcs_base`。

## 允许新增的公共能力类型

`wcs_base` 只接受以下三类新增公共能力：

- `service`
  - 承接强业务语义的旧 helper。
  - 必须有明确输入输出，不能继续暴露页面态参数。
- `support/adapter`
  - 仅封装旧能力迁移所需的最小兼容接口。
  - 不能演化成新的通用框架外壳。
- `converter` / `assembler`
  - 只负责 DTO、枚举选项、查询投影和结果组装。
  - 不承载业务流程或数据库访问。

## 推荐迁移方式

### 业务型 Helper

例如 `CaseQueryHelper`、`ContractQueryHelper`、`OutSourceHelper`、`LitigaCaseHelper`、`RepossHelper`、`TaskHelper`。

- 不直接保留 `Helper` 命名和静态调用模式。
- 按菜单或领域改造成 `Service`。
- 数据访问回归 Repository、Specification 或明确的 `JdbcTemplate` 查询。

### 文件与文档能力

例如 Excel、Word、PDF、ZIP、导入导出模板处理。

- 仅在当前菜单确实需要时迁移。
- 抽成 `...ExportService`、`...ImportService` 或等价组件。
- 不迁移旧 `FileUtil`、`CommonUtils` 一类大杂烩工具类。

### 外部系统与协议封装

例如 HTTP、SOAP、报文、XML 处理。

- 按协议边界重写为 `...Client`。
- 明确请求、响应、异常和超时策略。
- 不继续复用旧静态工具类或 `ServiceLocator/BindingStub` 调用方式。

### 字典与数据选择器能力

- 旧 `ListEnum.xml` 中的 `manual` / `ResourceManual` / `sql` 统一走现有 `EnumLoader` + `wcs_base/src/main/resources/enums/ListEnum.xml`，按菜单按需补齐定义。
- Service 通过 `EnumLoader.loadByName` 组装选项，映射为前端 `{ value, label }`；不另起一套动态装载器。
- 不在旧 ListEnum、仅页面 / Action 内临时查库的选项，继续用显式 Repository / Service / DTO 或 preadd / options 接口。
- 不为旧 ListEnum 条目再新建 Java `enum`；已有领域状态机类 Java `enum` 可保留，不做强制回迁。

## 禁止迁移项

- 整包搬入旧 `workbench.core.model.ds.EnumLoader`，或再造第二套 `EnumLoader` / `ListEnum` 风格动态枚举框架。
- `HibernateTemplateEx`、`JdbcTemplateEx` 风格通用数据访问壳。
- `Pager`、`ListPageViewer`、页面状态驱动的分页工具。
- 与 JSP、Struts、session、`setTransientVar` 强绑定的 Web 工具。
- 没有稳定领域语义的 `CommonUtils`、`StringUtils`、`DateUtils` 整包迁移。

## 常见能力默认落位

- 日期、字符串、集合基础处理：优先使用 JDK、Spring、Apache Commons。
- 业务日期语义：抽成 `BusinessDateService`，不要继续扩展普通静态日期工具类。
- 数据库通用操作：回归 Repository、Specification、`JdbcTemplate`，不新增 `DBUtils`。
- 国际化与资源读取：只保留必要配置读取，不在后端恢复旧页面文案处理逻辑。
- 文件上传、下载、导入、导出：做菜单级 service 或 infra 组件，不沉淀成万能工具类。

## Review Checklist

- 新增公共类是否有稳定领域语义，而不是为了少写几行代码抽象出来。
- 是否误把旧页面状态对象、`Map`、`HttpServletRequest` 传入了新公共接口。
- 是否出现新的 `*Utils` 大类承接业务逻辑。
- 是否重复包了一层现有 Repository、Spring 能力或 JDK 标准库。
- 如果使用 `JdbcTemplate`，是否已在菜单迁移日志记录原因。

## 迁移记录模板

后续每个菜单迁移日志都应补充以下条目：

- 旧工具类名。
- 旧调用点。
- 迁移判定结果：复用已有 / 新建 service / 新建 adapter / 不迁。
- 不迁原因。
- 替代实现位置。
