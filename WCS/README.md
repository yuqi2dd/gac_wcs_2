# 旧系统 WCS 只读分析指南

本目录是旧 WCS 系统源码，只作为菜单迁移的事实来源。迁移时不要直接修改本目录，所有新实现应落到 `wcs_frontend`、`wcs_backend`、`db_script` 和 `docs_for_ai/menu_migration_logs/`。

## 菜单入口

旧菜单数据来源于仓库根目录的 `旧系统菜单l.sql`。先按 `MODEL_ID` 或菜单名称定位记录，读取：

- `MODEL_ID`: 菜单唯一标识。
- `MODEL_TYPE_ID`: 菜单分类，迁移到新菜单脚本时继承。
- `MODEL_NAME`: 旧菜单中文名。
- `MODEL_URL`: 旧 JSP 入口，通常包含 `objectName` 和 `objectEvent`。
- `MODEL_NAME_ENG`、`MODEL_KEY`: 英文名和旧权限/菜单 key，按实际用途记录到迁移日志。

典型旧 URL：

```text
base/categoryposition/categorylist.jsp?objectName=CategoryPosition&objectEvent=QueryCategory
```

迁移时拆成：

- JSP: `WCS/war/base/categoryposition/categorylist.jsp`
- `objectName`: `CategoryPosition`
- `objectEvent`: `QueryCategory`
- WebAction 方法: 通常为 `actQueryCategory`

## 旧功能追踪顺序

1. 读取菜单 SQL，确认旧 URL、菜单名、菜单 ID。
2. 打开入口 JSP，继续追直接 include、form action、a href、button onclick、window.open、弹窗、AJAX、导入导出和结果页。
3. 用 `objectName` 在 `WCS/config/spring_web*.xml` 中定位 Spring Bean，确认 `*WebAction` 类。
4. 用 `objectEvent` 映射 `actXxx` 方法；若 JSP 或 JS 里还有其他 `objectEvent`，逐个追踪。
5. 阅读 WebAction、Handler、Helper、Service、Command 等调用链，记录请求参数、返回变量、跳转和异常处理。
6. 阅读 Entity、`*.hbm.xml`、HQL、SQL、`JdbcTemplateEx`、`HibernateTemplateEx`、存储过程和配置文件，确认表、字段和关系。
7. 把旧页面所有可见和可触发功能映射到新前端页面和新后端接口。

常用定位命令：

```powershell
rg -n "MODEL_ID|菜单名称|objectName|objectEvent" "旧系统菜单l.sql"
rg -n "CategoryPosition" WCS\config WCS\src WCS\app_src WCS\war
rg -n "objectEvent=|onclick=|window.open|showModalDialog|Ajax|\$\.get|\$\.post|action=|href=" WCS\war\base\categoryposition -g "*.jsp"
```

## JSP 功能盘点要求

入口 JSP 及其直接跳转、弹窗、结果页中的功能都要盘点。至少记录：

- 查询条件、隐藏字段、默认值、排序、分页和列表列。
- 新增、编辑、删除、详情、返回、重置、保存、批量操作、分配、授权、导入、导出、打印、下载等按钮或链接。
- JavaScript 校验、二次确认、条件显示、权限控制、只读/禁用逻辑。
- AJAX URL、同步/异步请求、返回值格式、页面局部刷新逻辑。
- form method/action、目标 JSP、`objectName`、`objectEvent`、关键参数。
- JSP 中设置或读取的 request/session/transient 变量。

原则：JSP 页里面用户能看到或触发的业务功能都要在新系统实现；确实暂不迁移的功能必须写进迁移日志并说明原因。

## 国际化字段

旧 JSP 字段可能使用国际化 key，而不是直接写中文/英文。遇到以下写法时必须查配置：

- `<fmt:message key="..."/>`
- `showNameKey`
- JS 字符串里嵌入的 `<fmt:message ...>`
- XML metadata 中的字段显示 key

配置文件：

- `WCS/config/workbench_strings_zh.properties`
- `WCS/config/workbench_strings_en.properties`

迁移时记录 key、中文、英文，并迁移到新前端 i18n、页面配置或列定义中。若 key 缺失、中文英文不一致、旧页面写死乱码文本，必须在迁移日志的问题记录中说明。

## 输出到新系统

- 新菜单 SQL: `db_script/init_sm_model_new_menu.sql`
- 新前端: `wcs_frontend/src/app/pages/<domain>/<feature>/`
- 新后端: `wcs_backend/wcs_web/src/main/java/com/worldline/wcs/web/...`
- 迁移日志: `docs_for_ai/menu_migration_logs/{MODEL_ID}_{model_name}_{route_slug}.md`

迁移前先读取 `docs_for_ai/README.md` 和 `docs_for_ai/standards/wcs-migration-workflow.md`。
