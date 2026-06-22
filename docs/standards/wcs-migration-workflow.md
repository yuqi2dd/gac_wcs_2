# WCS 菜单迁移流程

## 目标

每次迁移只围绕一个明确菜单或一个紧密相关的菜单组，从旧 WCS 菜单完整复刻到新 `wcs_frontend` 和 `wcs_backend`。迁移必须覆盖旧 JSP 中用户可见和可触发的功能，并保证前端页面、后端接口、菜单路由、权限、国际化字段和验证步骤闭环。

## 必读顺序

1. `docs/README.md`
2. `docs/skills/wcs-menu-migration/SKILL.md`
3. `WCS/README.md`
4. `docs/standards/api-contract.md`
5. `docs/standards/backend-data-access.md`
6. `docs/standards/menu-routing.md`
7. `docs/standards/commenting.md`
8. 后端或前端工程内的 `docs/README.md`
9. 目标菜单对应的 `docs/menu_migration_logs/{MODEL_ID}_{model_name}_{route_slug}.md`

任务详情 **Tab 页**迁移另读：

10. `docs/skills/wcs-tab-page-migration/SKILL.md`
11. `docs/standards/tab-page-development.md`
12. `docs/tab_page_migration_logs/{tab_page_code}_{tab_slug}.md`

## 标准流程

1. 确认菜单信息：从 `旧系统菜单l.sql` 读取 `MODEL_ID`、菜单名称、旧 `MODEL_URL`、`objectName`、`objectEvent`，并确定新 Angular 路由。
2. 检查 `db_script/init_sm_model_new_menu.sql` 是否已有新菜单数据；若新增菜单，`MODEL_ID`、菜单名称、菜单分类从旧菜单继承，`MODEL_URL` 写新路由。
3. 检查 `docs/menu_migration_logs/` 是否已有菜单日志；没有则创建，已有则先读取历史问题和验证清单。
4. 阅读旧入口 JSP，追踪 include、form action、a href、button onclick、window.open、弹窗、AJAX、导入导出、分页、结果页和详情页。
5. 用 `objectName` 在 `WCS/config/spring_web*.xml` 中定位 Spring Bean，用 `objectEvent` 追到 `*WebAction.actXxx` 方法。
6. 阅读旧 WebAction、Handler、Helper、Service、Command、Entity、`*.hbm.xml`、SQL、HQL、`JdbcTemplateEx`、`HibernateTemplateEx`、存储过程和配置文件，确认旧业务边界。
7. 盘点旧 JSP 全部功能：查询、新增、编辑、删除、详情、返回、重置、保存、批量操作、分配、授权、导入、导出、打印、下载、校验、条件显示和权限控制。
8. 盘点国际化字段：JSP 中的 `fmt:message key`、`showNameKey`、JS 内嵌国际化和 metadata 显示 key 必须查 `WCS/config/workbench_strings_zh.properties`、`WCS/config/workbench_strings_en.properties`。
9. 阅读目标前端页面目录、routing、service、config 和公共组件，确认是否已有页面骨架、mock、i18n 和交互模式。
10. 阅读目标后端 Controller、Service、DTO、Repository、Entity，确认接口边界和可复用能力。
11. 若菜单使用旧 `ListEnum.xml` 枚举，先判断它属于固定枚举还是动态字典，并记录旧枚举名、分类结论和新系统承接方式。
12. 按后端数据访问规范选择 JPA、Repository native query 或 `JdbcTemplate`，并评估列函数、索引、分页和数据量风险。
13. 实现或调整后端接口，统一返回 `{ code, message, data, traceId }` 或项目当前 `ApiResponse` 标准结构。
14. 实现或调整前端页面，优先复用现有页面结构、公共组件、i18n 和 service 模式。
15. 联调菜单点击、页面初始化、查询、分页、详情、新增、编辑、删除、导入导出、弹窗、AJAX 替代接口和所有旧 JSP 功能。
16. 更新菜单迁移日志，记录旧系统入口、JSP 功能清单、国际化字段、接口、表、问题、枚举承接方式和验证清单。

## 旧 JSP 盘点规则

迁移不是只接通查询主流程。入口 JSP 及其直接跳转、弹窗、结果页中的功能都必须登记，并迁移到新系统或在日志中明确说明暂不迁原因。

至少盘点：

- 表单字段、隐藏字段、默认值、必填、校验、排序和分页。
- 列表列、详情字段、显示格式、枚举值和中英文 label。
- 按钮、链接、右键菜单、批量选择、全选、返回、刷新、重置。
- `objectEvent` 对应的 WebAction 方法和请求参数。
- `$.get`、`$.post`、Ajax、`window.open`、`showModalDialog`、iframe、下载和导出。
- 通过 session、request、transient var 或 JSP 变量驱动的条件显示和权限控制。
- 旧页面中的前置检查、重复校验、二次确认和错误提示。

## 国际化要求

旧系统字段 label 可能是国际化 key。迁移时必须保留中英含义，不能只照抄 key 或只写中文。

- 查中文：`WCS/config/workbench_strings_zh.properties`
- 查英文：`WCS/config/workbench_strings_en.properties`
- 记录格式：`key -> zh -> en`
- 新前端已有 i18n 时写入对应 i18n 资源；页面配置内已有中英结构时按现有模式落地。
- key 缺失、中英文不一致、旧 JSP 写死乱码文本时，记录到菜单迁移日志的问题记录。

说明：

- 上述“保留中英含义”适用于页面字段、按钮文案、表头和前端展示文案。
- 旧 `ListEnum.xml` 中 `ResourceManual` 类型的固定枚举，默认按“固定枚举迁移规则”直接落中文 `label`，不在普通迁移中恢复旧资源 key 解析；如后续确需多语言，再显式扩展。

## 枚举与字典迁移规则

旧 `ListEnum.xml` 不是简单常量表，它同时混合了固定枚举和数据库驱动字典。迁移到新系统时必须先分类，再决定实现方式，禁止把旧装载机制整体平移。

### 旧枚举分类

- `manual`
  - 固定枚举。
  - 迁移为 `wcs_backend/wcs_base/src/main/java/com/worldline/wcs/base/enums/` 下的 Java `enum`。
- `ResourceManual`
  - 固定枚举。
  - 同样迁移为 `wcs_backend/wcs_base/src/main/java/com/worldline/wcs/base/enums/` 下的 Java `enum`。
  - 本轮默认直接保存中文 `label`，不恢复旧资源 key 解析。
- `sql`
  - 动态字典，不属于 Java 固定枚举。
  - 改走 Repository / Service / DTO 的显式查询服务。

### 固定枚举实现要求

- 每个固定枚举都应使用独立 Java `enum` 类型，不再依赖 XML 配置。
- 枚举至少包含：
  - `code`
  - `label`
  - `fromCode(String)`
  - `resolveLabel(String)`
  - `toOptions()`
- 前端下拉返回继续使用 `{ value, label }`，其中 `value = code`，`label = label`。
- 若多个菜单复用同一固定枚举，应沉淀为后端共用枚举，不在各菜单重复定义。

### 动态字典实现要求

- `sql` 类型不得迁移为 Java `enum`。
- 动态字典必须提供显式 Repository / Service / DTO 或等价查询接口。
- 不再提供旧系统那种“按枚举名动态取值”的通用后端模型；需要什么字典就显式实现什么接口。

### 禁止事项

- 禁止在新系统继续使用 XML 驱动的枚举配置文件。
- 禁止新增 `EnumLoader`、`EnumMeta` 一类的通用动态装载器替代旧实现。
- 禁止按字符串枚举名在运行时动态解析固定枚举。
- 禁止把数据库实时数据伪装成 Java `enum`。

### 迁移日志记录要求

菜单迁移如果涉及旧 `ListEnum.xml`，必须在对应迁移日志中记录：

- 旧枚举名。
- 旧类型：`manual` / `ResourceManual` / `sql`。
- 新系统承接方式：Java `enum` 或动态字典。
- 对应代码位置。
- 是否直接保留中文 `label`。

## 范围控制

- 不在一个菜单任务里顺带迁移无关页面。
- 不把未完成页面伪装成已完成。
- 不直接修改旧 `WCS/` 目录，旧系统只作为只读参考。
- 不直接修改初稿目录，初稿只作为参考。
- 数据库脚本、后端接口、前端路由、菜单迁移日志必须保持一致。
- 旧 JSP 页面功能必须完整盘点；确实不迁移的功能要写明原因和后续处理。

## 迁移日志要求

每个菜单日志至少包含：

- 菜单信息：`MODEL_ID`、菜单名称、旧 URL、新路由。
- 旧系统入口：入口 JSP、直接关联 JSP、`objectName`、`objectEvent`、WebAction 和 `actXxx` 方法。
- JSP 功能清单：字段、列表列、按钮、链接、弹窗、AJAX、导入导出、分页、校验、条件显示。
- 国际化字段：`fmt:message`、`showNameKey` 等 key 的中文和英文取值，缺失项单独记录。
- 枚举迁移：旧枚举名、旧类型、新系统承接方式、对应代码位置、是否保留中文 `label`。
- 前端入口：页面目录、routing、service、config、关键组件和 i18n 文件。
- 后端入口：Controller、Service、DTO、Repository、接口列表。
- 数据库依赖：核心表、字段、关系、Hbm/Entity、存储过程和配置项。
- 数据访问：JPA、Repository native query 或 `JdbcTemplate`；若使用 native query、`JdbcTemplate`、列侧函数，需记录原因和性能考虑。
- 问题记录：本菜单迁移中出现过的错误、缺失功能、缺失国际化和处理方式。
- 验证清单：后端 smoke test、前端联调路径、旧 JSP 功能对照验收项。
