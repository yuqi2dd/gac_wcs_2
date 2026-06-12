# 功能按钮配置迁移日志

## 菜单信息

- MODEL_ID: `2000000517`
- 菜单名称: 功能按钮配置
- 旧 WCS URL: 未在当前仓库中发现旧 JSP/Action 路径
- 新 Angular 路由: `/default/biz-parameters/operation-link`
- 前端目录: `wcs_frontend/src/app/pages/biz-parameters/operation-link/`
- 后端入口: `OperationLinkController` / `OperationLinkService`
- 菜单来源: `SM_MODEL_NEW`

## 前端实现

- 路由位于 `wcs_frontend/src/app/pages/biz-parameters/biz-parameters-routing.ts`。
- 页面复用 `app-query-form` 和 `app-data-list` 展示功能按钮配置列表。
- 新增弹窗复用 `FormModalService`，类型为案件类型时自动清空阶段和任务队列。
- 接口服务为 `operation-link.service.ts`，路径为 `/wcs/operatetab/operatelink/*`。
- 查询条件支持类型、岗位、阶段、任务队列、功能按钮。

## 后端接口

统一响应结构为 `{ code, message, data, traceId }`，成功 `code = 200`。

- `GET /wcs/operatetab/operatelink/query`: 分页查询功能按钮配置。
- `GET /wcs/operatetab/operatelink/preadd`: 获取功能按钮、案件类型、任务队列、岗位下拉。
- `POST /wcs/operatetab/operatelink/add`: 新增功能按钮配置。
- `POST /wcs/operatetab/operatelink/delete`: 删除功能按钮配置。
- `GET /wcs/operatetab/operatelink/checkadd`: 检查重复配置。

## 数据库依赖

- `CT_CASE_OPERATE_LINK`: 功能按钮配置关系表。
- `CT_CASE_OPERATE`: 功能按钮定义表。
- `TH_CASE_TYPE`: 阶段下拉和列表展示。
- `TH_TASK_CATEGORY`: 任务队列下拉和列表展示。
- `SM_POSITION`: 岗位下拉和列表展示。

关键字段：

- `CT_CASE_OPERATE_LINK.ID`
- `CT_CASE_OPERATE_LINK.TYPE`
- `CT_CASE_OPERATE_LINK.OPERATE_CODE`
- `CT_CASE_OPERATE_LINK.CASE_TYPE_ID`
- `CT_CASE_OPERATE_LINK.TASK_CATEGORY_ID`
- `CT_CASE_OPERATE_LINK.POSITION_ID`
- `CT_CASE_OPERATE_LINK.IS_SME`
- `CT_CASE_OPERATE_LINK.OPERATE_ORDER`
- `CT_CASE_OPERATE.OPERATE_CODE`
- `CT_CASE_OPERATE.OPERATE_NAME`
- `CT_CASE_OPERATE.OPERATE_NAME_EN`

## 数据访问判定

- `CT_CASE_OPERATE_LINK` 存在稳定主键 `ID`，本菜单属于后台配置类 CRUD，按数据访问规范优先使用 JPA Entity + Repository。
- 列表查询使用 `JpaSpecificationExecutor` 组合动态条件，不在 Service 层拼 SQL。
- 列表展示名称通过 `OperationDefinitionRepository`、`TaskCaseTypeRepository`、`TaskCategoryRepository`、`PositionRepository` 批量查询后在 Service 层组装，避免为轻量展示 join 引入 `JdbcTemplate`。
- 岗位查询条件不是简单等值；需复现旧 `OperateLinkWebAction.actQuery()` 逻辑，包含直接岗位、岗位下任务队列、岗位下任务队列所属阶段，以及全局配置。
- 重复配置检查放在 `OperationLinkRepository` 的 JPQL 查询中，仍归属明确 Repository。
- 本轮未使用 `JdbcTemplate`。如后续确认旧表存在无稳定主键或 JPA 无法清晰表达的复杂 SQL，再按规范补充原因和性能评估。

## 问题记录

- 仓库中没有字面量“功能按钮设置”，对应菜单为“功能按钮配置”。
- 功能按钮配置关系表应为旧系统表 `CT_CASE_OPERATE_LINK`，不能按相邻 `CT_TAB_PAGE_LINK` 直接推断为 `CT_OPERATE_LINK`。
- 功能按钮定义表为 `CT_CASE_OPERATE`，排序字段为 `OPERATE_ORDER`；当前库不存在 `CT_OPERATE`，`CT_CASE_OPERATE_LINK` 也不存在 `BUTTON_ORDER` 字段。
- 岗位查询不能仅按 `CT_CASE_OPERATE_LINK.POSITION_ID = ?`，否则会漏掉通过任务队列/阶段/全局继承生效的配置。
- 前端原页面保留了旧 mock 字段和 `res.pager` 响应读取，本轮改为与 `tab-page-link` 一致的扁平分页结构。
- `wcs_frontend/src/mocks/common/operation-link.ts` 的旧 MSW 路径未启用，当前迁移以真实后端接口为准。

## 验证清单

- 登录后访问 `/home`，菜单中“功能按钮配置”的 URL 为 `/default/biz-parameters/operation-link`。
- 点击菜单进入功能按钮配置页面。
- 列表加载成功，分页、查询、刷新可用。
- 查询表单下拉能显示类型、零售/SME、岗位、阶段、任务队列、功能按钮。
- 新增功能按钮配置保存成功；默认零售值为 `0`，案件类型新增时不会提交阶段和任务队列。
- 新增重复功能按钮配置时返回业务错误。
- 删除功能按钮配置成功后列表刷新。
- 页面中英文切换后表格列和下拉显示正确。
