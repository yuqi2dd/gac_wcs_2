# tab_feeWaiveoff -> `/case-manager/collection-tasks/tabs/fee-waiveoff`

## Tab information

- `TAB_PAGE_CODE`: `tab_feeWaiveoff`
- 中文名: `费用减免`
- 英文名: `feeWaiveoff`
- 旧脚本说明: `费用减免TAB页`
- 旧 URL: `base/waiveOff/feeList.jsp?objectName=FeeWaiveoff&objectEvent=WaiveOffList`
- 新路由: `/case-manager/collection-tasks/tabs/fee-waiveoff`
- SQL 状态: 已写入 `db_script/update_tab_page.sql`

## Visibility rules

- 来源页签定义: `docs_for_ai/skills/wcs-tab-page-migration/references/old_tab_page.md`
- 任务处理工作台挂载入口:
  - `WCS/war/base/task/taskview.jsp`
  - `WCS/war/base/collectionCaseQuery/caseview.jsp`
  - `WCS/war/base/SMECaseQuery/caseview.jsp`
- 运行时拼参:
  - `taskId`
  - `caseId`
  - `taskTypeId`
  - `contractNo`
  - `isCaseView=Y` 仅案件视图带入
- 本次新页签实际消费:
  - `taskId`
  - `caseId`
  - `contractId`

## Legacy mapping

- WebAction: `WCS/src/net/atos/wcs/waiveOff/web/FeeWaiveoffWebAction.java`
- 主列表入口:
  - `objectEvent=WaiveOffList` -> `actWaiveOffList`
- 旧弹窗/动作:
  - `PreFeeWaiveOff`
  - `PreWaiveInterest`
  - `PreWaiveRentalInst`
  - `PreAfterApply`
  - `PreBatchWaiver`
  - `PreWaiveOffCancel`
  - `ViewCancel`
  - `SingleSyn`
  - `CheckState`
- 旧 Handler/SQL:
  - `WCS/src/net/atos/wcs/waiveOff/service/FeeWaiveOffHandler.java`
  - 费用池查询依赖:
    - `CTR_CHARGE_RECEIVABLE`
    - `RENTAL_OVERDUE`
    - `RENTAL_AMORTIZATION_SCHEDULE`
    - `REPAYMENT_PLAN`
  - 历史依赖:
    - `BD_FEE_WAIVEOFF`
    - `BD_WAIVEOFF_CANCEL`
    - `BD_WRITEOFFS`
    - `BD_WRITEOFFS_HIS`
    - `WF_PROC_INST`
    - `WF_NODE_DEF`
    - `CT_WAIVE_OFF`

## JSP function inventory

- 已迁移
  - 非核销案件三组费用池展示与勾选
  - 核销后费用展示与勾选
  - 选中金额汇总
  - 发起减免申请
  - 减免历史按批次展开
  - 取消申请
  - 查看取消详情
  - 单条重发同步
- 明确差异
  - 旧 JSP 的多个独立 `showDialog` 弹窗在新系统统一为 React `Modal`
  - 旧单笔/批量入口在新系统统一为“勾选 + 提交申请”模型
  - 旧审批流运行时未完整迁入新 `wcs_web`；本次采用最小 `WF_PROC_INST` 写入方式，让审批进度可见，但未在本页签内实现审批处理页

## Internationalization inventory

- `tab_feeWaiveoff -> 费用减免 -> waive off`
- `feeWaiveOff -> 费用减免 -> waive-off`
- `waiveOffList -> 减免历史 -> waive-off history`
- `waiveType -> 减免类型 -> waive-off type`
- `waiveAmt -> 减免金额 -> waive amount`
- `waivePercent -> 减免百分比 -> waive percentage`
- `waiveRental -> 月供ID -> rental id`
- `writeoffStatus -> 减免状态 -> waive-off status`
- `havaNoHandler -> 当前费用有正在处理的减免，请查看减免历史 -> Please check waive-off history while waiving-off`
- 说明:
  - 前端暂按现有模块习惯使用中文文案 `t('中文')`

## New implementation

- 前端
  - 注册表: `wcs_frontend/src/features/tab-page/registry.tsx`
  - 组件: `wcs_frontend/src/features/tab-page/feeWaiveoff/index.tsx`
  - API: `wcs_frontend/src/features/tab-page/feeWaiveoff/api.ts`
  - 类型: `wcs_frontend/src/features/tab-page/feeWaiveoff/types.ts`
- 后端
  - Controller: `FeeWaiveoffTabController`
  - Service: `FeeWaiveoffTabService`
  - DTO: `FeeWaiveoffTabDto`
  - Requests: `FeeWaiveoffTabRequests`
- 接口
  - `GET /case-manager/collection-tasks/tabs/fee-waiveoff/detail`
  - `POST /case-manager/collection-tasks/tabs/fee-waiveoff/apply`
  - `POST /case-manager/collection-tasks/tabs/fee-waiveoff/cancel`
  - `GET /case-manager/collection-tasks/tabs/fee-waiveoff/cancel/{waiveoffId}`
  - `POST /case-manager/collection-tasks/tabs/fee-waiveoff/resync/{waiveoffId}`

## Data access decision

- `BD_FEE_WAIVEOFF`、`BD_WAIVEOFF_CANCEL`、`BD_WRITEOFFS`、`BD_WRITEOFFS_HIS` 使用 JPA 实体/Repository。
- 费用池与旧 Oracle 风格聚合查询继续用 `NamedParameterJdbcTemplate`。
- 原因:
  - 旧 SQL 对 `nvl`、可减免余额过滤、历史聚合依赖较重，直接 SQL 更接近旧语义。

## Problems and deferrals

- 新仓库未发现现成费用减免流程发起服务；本次以最小 `WF_PROC_INST` 写入承接“发起申请”。
- 旧 `ProcessRuntimeService` 的完整审批流转、CMS 同步、银行审批超限流转未完整迁入本次页签。
- 当前实现的“重发同步”是新系统内状态重置/补写，不是旧系统外部接口调用。

## Verification checklist

- 待执行
  - 后端编译/测试
  - 前端 build
  - 任务详情页签人工联调
- 本次若有未通过项，应在实施回执中补充说明。
