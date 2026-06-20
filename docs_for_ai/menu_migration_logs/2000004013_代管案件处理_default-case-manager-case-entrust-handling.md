# 2000004013 代管案件处理 -> `/default/case-manager/case-entrust-handling`

## 菜单信息

- `MODEL_ID`: `2000004013`
- 菜单名称: `代管案件处理`
- 旧 WCS URL: `base/entrustment/entrustmentUserList.jsp?objectName=TaskEntrustment&objectEvent=UserEntrustment`
- 新路由: `/case-manager/case-entrust-handling`
- 菜单 SQL: `db_script/init_sm_model_new_menu.sql` 已补 `2000004013 -> /case-manager/case-entrust-handling`

## 旧系统入口与动作映射

- 入口 JSP: `WCS/war/base/entrustment/entrustmentUserList.jsp`
- WebAction: `WCS/src/net/atos/wcs/entrustment/web/TaskEntrustmentWebAction.java`
- 旧 `objectEvent` 到新接口
  - `UserEntrustment` -> `POST /case-manager/case-entrust-handling/query`
  - 进入任务处理 `goTaskPage(...)` -> 复用 `GET /case-manager/collection-tasks/detail/{taskId}`
  - 下一条 -> `GET /case-manager/case-entrust-handling/next-task`

## JSP 功能盘点

- 页面能力
  - 仅展示当前用户在当前岗位下的有效代管任务
  - 列表分页
  - 行内 `doTask` 进入任务详情处理
- 旧字段
  - 任务队列
  - 客户名称
  - 合同号
  - 逾期天数
  - 城市区域
  - 代管人

## 国际化

- 页面标题与列表按钮统一走 `wcs_frontend/src/locales/index.ts`
- 旧页签 `collectionCaseQuery` 语义在新页面直接落为 `代管案件处理`

## 新前端入口

- 路由: `wcs_frontend/config/routes.ts`
- 权限: 复用 `case-manager.collection-tasks.execute`
- 页面入口: `wcs_frontend/src/pages/case-manager/my-collection-tasks/index.tsx`
- 实际实现: `wcs_frontend/src/features/case-manager/my-collection-tasks/`
- 详情页复用: `wcs_frontend/src/features/case-manager/collection-tasks/detail.tsx`

## 新后端入口

- Controller: `com.worldline.wcs.web.casemanager.caseEntrust.controller.CaseEntrustHandlerController`
- Service: `com.worldline.wcs.web.casemanager.caseEntrust.service.CaseEntrustHandlerService`
- 复用详情 Controller: `com.worldline.wcs.web.casemanager.collectiontasks.controller.CollectionTaskController`
- API
  - `POST /case-manager/case-entrust-handling/query`
  - `GET /case-manager/case-entrust-handling/next-task`
  - `GET /case-manager/collection-tasks/detail/{taskId}`

## 数据库依赖与访问方式

- 核心表
  - `TH_RU_TASK`
  - `BD_CASE_ENTRUSTMENT`
  - `CM_CASE_SUM`
  - `CONTRACT`
  - `CT_REGION`
  - `TH_TASK_CATEGORY`
- 数据访问决策
  - 列表与下一条使用集中化 `NamedParameterJdbcTemplate`
  - 详情、动态按钮、页签、催收行动全部复用现有 `collection-tasks` 能力

## 问题与差异

- 新页面只保留“代管任务列表 + 进入处理”，不再复制旧 JSP 里的 hover 分类树样式。
- 任务详情返回路径固定为 `/case-manager/case-entrust-handling`，下一条也切换到代管任务口径，不串到普通任务处理列表。

## 验证清单

- 菜单进入 `/case-manager/case-entrust-handling`
- 仅显示当前岗位下分配给当前用户的有效代管任务
- 点击 `处理` 可进入现有任务详情页
- 任务详情返回后回到 `/case-manager/case-entrust-handling`
- 任务详情里的“下一条”继续按代管任务集合轮转
