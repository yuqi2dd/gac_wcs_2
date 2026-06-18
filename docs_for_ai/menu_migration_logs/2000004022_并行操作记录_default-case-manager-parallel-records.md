# 2000004022 并行操作记录 -> `/default/case-manager/parallel-records`

## 菜单信息

- `MODEL_ID`: `2000004022`
- 菜单名称: `并行操作记录`
- 旧 WCS URL: `base/task/parallelRecords.jsp?objectName=TaskManager&objectEvent=ParallelRecords`
- 新路由: `/case-manager/parallel-records`
- 菜单 SQL: `db_script/init_sm_model_new_menu.sql` 已新增 `2000004022 -> /case-manager/parallel-records`

## 旧系统入口与动作映射

- 入口 JSP: `WCS/war/base/task/parallelRecords.jsp`
- `objectName`: `TaskManager`
- `objectEvent`: `ParallelRecords`
- WebAction: `WCS/src/net/atos/wcs/task/web/TaskManagerWebAction.java`
- 旧动作映射
  - `ParallelRecords` -> `POST /wcs/case-manager/parallel-records/query`
  - 列表 `View` 链接 -> 复用现有 `/wcs/case-manager/collection-tasks/detail/{taskId}` 详情能力

## JSP 功能盘点

- 查询字段
  - `contractNo`
  - 前端校验: `validInput_CharAndNum(this)`
- 列表列
  - `合同号`
  - `原任务所在阶段`
  - `并行目标阶段`
  - `目标任务队列`
  - `目标岗位`
  - `目标用户`
  - `并行发起人`
  - `并行发起时间`
  - `备注`
- 行内动作
  - `查看`: 旧页跳 `collection/agent/cs/caseview.jsp?objectName=Case&objectEvent=CaseView`
- 其它行为
  - 只读查询、分页浏览
  - 无新增、编辑、删除、导出、弹窗、AJAX

## 国际化盘点

- `Search -> 查询 -> Search`
- `View -> 查看 -> View`
- JSP 其它列头直接写中文，新前端补英文翻译
  - `并行操作记录 -> Parallel Operation Records`
  - `原任务所在阶段 -> Original Task Stage`
  - `并行目标阶段 -> Parallel Target Stage`
  - `目标任务队列 -> Target Task Queue`
  - `目标岗位 -> Target Position`
  - `目标用户 -> Target User`
  - `并行发起人 -> Parallel Initiator`
  - `并行发起时间 -> Parallel Start Time`
  - `备注 -> Remark`

## 新前端入口

- 路由: `wcs_frontend/config/routes.ts`
- 页面入口: `wcs_frontend/src/pages/case-manager/parallel-records/index.tsx`
- 实际实现: `wcs_frontend/src/features/case-manager/parallel-records/`
- 权限: `case-manager.parallel-records.view`
- 页面能力
  - 合同号查询
  - 重置、刷新、分页
  - 行内 `查看` 按钮
  - 无当前未关闭任务时禁用 `查看`，提示 `未找到可查看的当前任务`

## 新后端入口

- Controller: `com.worldline.wcs.web.casemanager.parallelrecords.controller.ParallelRecordController`
- Service: `com.worldline.wcs.web.casemanager.parallelrecords.service.ParallelRecordService`
- DTO
  - `ParallelRecordQueryRequest`
  - `ParallelRecordRow`
- API
  - `POST /wcs/case-manager/parallel-records/query`

## 数据库依赖与访问方式

- 查询主表
  - `PARALLEL_RECORDS`
  - `CM_CASE_SUM`
- 查看跳转解析
  - `TH_RU_TASK`
- 数据访问决策
  - 使用 `NamedParameterJdbcTemplate`
  - 原因: 旧页本身就是简单 SQL 列表，同时需要按 `caseId` 解析当前未关闭任务并返回跳转目标，直接写集中 SQL 更清晰

## 查看映射规则

- 按 `caseId` 查询 `TH_RU_TASK` 当前未关闭任务
- 过滤 `IS_ENTRUSTMENT is null or = 'N'`
- 优先取 `nvl(LAST_UPDATE_TIME, CREATE_TIME)` 最近的一条
- 返回
  - `viewTaskId`
  - `viewTaskCategoryId`
  - `viewType` (`USER` / `GROUP`)
  - `viewable`
- 前端跳现有 `/case-manager/collection-tasks/detail/:taskId`

## 验证清单

- 后端
  - 合同号为空时返回分页结果
  - 合同号筛选命中目标记录
  - 列表返回旧 JSP 全部展示字段
  - 有当前任务时返回 `viewTaskId`
  - 无当前任务时 `viewable=false`
- 前端
  - 访问 `/default/case-manager/parallel-records` 正常渲染
  - 查询、重置、分页、刷新可用
  - `查看` 可跳现有任务详情页
  - 不可查看记录显示禁用提示

## 问题与说明

- 旧页的 `查看` 指向旧案件视图，新系统未新建独立案件详情，统一复用现有任务详情页。
- 若同一案件存在多条当前任务，本次按最近活跃任务跳转；后续如需更严格业务规则，再补充调整。
