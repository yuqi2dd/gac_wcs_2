# 0000000201 任务处理 -> `/default/case-manager/collection-tasks`

## 菜单信息

- `MODEL_ID`: `0000000201`
- 菜单名称: `任务处理`
- 旧 WCS URL: `base/task/tasklist.jsp?objectName=TaskManager&objectEvent=QueryTaskList`
- 新路由: `/case-manager/collection-tasks`
- 菜单 SQL: `db_script/init_sm_model_new_menu.sql` 已存在 `0000000201 -> /case-manager/collection-tasks`

## 旧系统入口与动作映射

- 入口 JSP: `WCS/war/base/task/tasklist.jsp`
- 详情工作台: `WCS/war/base/task/taskview.jsp`
- WebAction: `WCS/src/net/atos/wcs/task/web/TaskManagerWebAction.java`
- 旧 `objectEvent` 到新接口
  - `QueryTaskList` -> `POST /wcs/case-manager/collection-tasks/query`
  - `QueryTask` / `TaskSearch` -> `GET /wcs/case-manager/collection-tasks/detail/{taskId}`
  - `GetNextTask` -> `GET /wcs/case-manager/collection-tasks/next-task`
  - `PreTransfer` -> `GET /wcs/case-manager/collection-tasks/transfer-options`
  - `Transfer` -> `POST /wcs/case-manager/collection-tasks/transfer`
  - `CloseManualTask` -> `POST /wcs/case-manager/collection-tasks/close-manual`
  - `CloseClosingTask` -> `POST /wcs/case-manager/collection-tasks/close-closing`
  - `DesensitizationAuth.BatchApply` -> `POST /wcs/case-manager/collection-tasks/batch-desensitization`

## JSP 功能盘点

- 查询字段
  - `bpName`
  - `contractNo`
  - `createTime`
  - `province`
  - `city`
  - `actionCode`
  - `overdueDD1` / `overdueDD2`
  - `outstandingAmt1` / `outstandingAmt2`
  - `scoreCard1` / `scoreCard2`
  - `m2RiskLevel`
  - `repossStatus`
  - `jlFlag`
  - 条件字段 `lawstep`
  - 双排序字段 `firstOrderField` / `firstSort` / `secondOrderField` / `secondSort`
- 列表能力
  - 队列概览切换
  - 分页
  - 条件排序
  - 行底色高亮
  - 勾选多条任务
  - 进入“办理”工作台
- 工作台核心动作
  - 下一条
  - 转派
  - 手工关闭
  - 关闭关闭队列任务
  - 批量脱敏申请
- 动态配置
  - 详情页功能按钮来自 `CT_CASE_OPERATE_LINK` / `CT_CASE_OPERATE`
  - 详情页页签来自 `CT_TAB_PAGE_LINK` / `CT_TAB_PAGE`

## 新前端入口

- 路由: `wcs_frontend/config/routes.ts`
- 权限: `case-manager.collection-tasks.execute`
- 页面入口: `wcs_frontend/src/pages/case-manager/collection-tasks/index.tsx`
- 实际实现: `wcs_frontend/src/features/case-manager/collection-tasks/`
- 前端实现状态
  - 已迁: 队列概览、查询表单、任务列表、工作台壳子、核心动作按钮、动态按钮展示、动态页签展示、批量脱敏申请
  - 已接入的新页签
    - 静态工作台页签 `任务概览`
    - 对 `collectionInfo/caseInfo/ViewCollectionInfo` 类 URL 走本地概览映射
  - 暂缓
    - 其余 legacy iframe 页签不再跳转旧 JSP，仅在新系统中展示为“已识别但未迁移”
    - 动态按钮元数据已展示，但未映射到新动作的按钮保持禁用

## 新后端入口

- Controller: `com.worldline.wcs.web.casemanager.collectiontasks.controller.CollectionTaskController`
- Service: `com.worldline.wcs.web.casemanager.collectiontasks.service.CollectionTaskService`
- DTO:
  - `CollectionTaskQueryRequest`
  - `CollectionTaskListItem`
  - `CollectionTaskDetailDto`
  - `CollectionTaskOperationDto`
  - `CollectionTaskTabPageDto`
  - `CollectionTaskTransferOptionsResponse`
- API
  - `GET /wcs/case-manager/collection-tasks/categories`
  - `POST /wcs/case-manager/collection-tasks/query`
  - `GET /wcs/case-manager/collection-tasks/detail/{taskId}`
  - `GET /wcs/case-manager/collection-tasks/next-task`
  - `GET /wcs/case-manager/collection-tasks/transfer-options`
  - `POST /wcs/case-manager/collection-tasks/transfer`
  - `POST /wcs/case-manager/collection-tasks/close-manual`
  - `POST /wcs/case-manager/collection-tasks/close-closing`
  - `POST /wcs/case-manager/collection-tasks/batch-desensitization`

## 数据库依赖与访问方式

- 核心任务与案件
  - `TH_RU_TASK`
  - `TH_TASK_CATEGORY`
  - `CM_CASE_SUM`
  - `CONTRACT`
  - `BP_MAIN`
  - `CT_REGION`
  - `PM_LITIGA_DETAIL`
- 动态配置
  - `CT_CASE_OPERATE_LINK`
  - `CT_CASE_OPERATE`
  - `CT_TAB_PAGE_LINK`
  - `CT_TAB_PAGE`
- 转派候选
  - `TH_TASK_CATEGORY_POSITION`
  - `SM_POSITION`
  - `SM_USER_POSITION`
  - `SM_USER`
- 脱敏申请
  - `SM_DESENSITIZATION_APPROVAL`
- 数据访问决策
  - `TaskCategory`、岗位、用户、动态按钮定义、动态页签配置复用现有 JPA Repository
  - 任务列表、下一条、批量脱敏申请、关闭与转派更新使用集中化 `NamedParameterJdbcTemplate`
  - 原因: 旧任务处理 SQL 与 Oracle 兼容条件较重，直接沿用查询语义比拆分 JPA 更安全

## 国际化

- 旧 JSP 使用了大量 `fmt:message` key；本次先在 React 页面使用中文 key 走 `t('中文')`
- 已明确使用的旧字段含义
  - `GacBpMain.businessPartnerNme` -> 客户名称
  - `CaseSum.contractNo` -> 合同号
  - `CaseSum.stateNme` -> 省份
  - `CaseSum.cityNme` -> 城市
  - `CaseSum.lstActionName` -> 最后行动代码
  - `CaseSumNew.overdueDD` -> 逾期天数
  - `CaseSum.totalOdAmt` -> 逾期金额
  - `CaseSumNew.scoreCard` -> 评分卡
- 后续若补全细粒度字段 i18n，可继续从 `workbench_strings_zh/en.properties` 追溯

## 验证清单

- 后端
  - 编译 `wcs_backend/wcs_web`
  - 验证任务列表查询接口能返回分页数据
  - 验证详情、下一条、转派、关闭、批量脱敏申请接口返回 `ApiResponse`
- 前端
  - `npm run build`
  - 菜单进入 `/case-manager/collection-tasks`
  - 队列切换、查询、分页、办理、下一条、转派抽屉、批量脱敏申请提示正常
- 残余风险
  - 旧 `TaskEngineFactory.transferCase`、`TaskHelper.outSourceCaseReasign` 等复杂运行时逻辑尚未整体搬迁；本次为核心表级动作版本
  - 未迁移的旧 iframe 页签和动态按钮仍需按业务优先级逐项补齐
