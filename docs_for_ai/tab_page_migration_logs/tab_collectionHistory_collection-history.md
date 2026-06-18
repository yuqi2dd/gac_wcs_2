# tab_collectionHistory 催收历史 Tab 迁移日志

## Tab 信息

- TAB_PAGE_CODE: `tab_collectionHistory`
- TAB_PAGE_NAME: 催收历史
- TAB_PAGE_NAME_EN: collectionHistory
- TAB_PAGE_SCRIPT: 催收历史TAB页
- 旧 URL: `base/caseinfo/viewcollectHS.jsp?objectName=Case&objectEvent=ViewCollectHS`
- 新路由: `/tab-page/collection-history`
- SQL: 已追加到 `db_script/update_tab_page.sql`

## 旧地址解析

- JSP: `WCS/war/base/caseinfo/viewcollectHS.jsp`
- objectName: `Case`
- objectEvent: `ViewCollectHS`
- Spring bean: `CaseWebAction` -> `net.atos.wcs.task.web.CaseWebAction`
- 后端方法:
  - `actViewCollectHS()`
  - `actSavMemo()`

## 调用方参数

- `WCS/war/base/task/taskview.jsp`: 追加 `taskId`、`caseId`、`taskTypeId`、`contractNo`、`fromPage=taskview`
- `WCS/war/collection/agent/cs/caseview.jsp`: 追加 `taskId`、`caseId`、`taskTypeId`、`contractNo`、`fromPage=caseview`
- `WCS/war/base/collectionCaseQuery/caseview.jsp`: 追加 `caseId`、`taskId`、`taskTypeId`、`contractNo`、`isCaseView=Y`
- 本次新系统入参以 `caseId` 为必需项，同时保留 `taskId`、`taskCategoryId`、`contractNo`、`isCaseView` 兼容未来案件详情壳子复用

## JSP 功能盘点

- 已迁移动作:
  - 顶部案件 Memo 查看、保存、删除
  - 行动代码历史列表
  - 催收历史筛选与结果列表
  - 任务轨迹列表
- 查询条件:
  - `userid`
  - `actionCode`
  - `memo`
  - `collectionDate1`
  - `collectionDate2`
- 权限控制:
  - 旧页 `Power=Y/N` 控制任务轨迹与催收历史中的用户列
  - 新系统按 `SM_POSITION.IS_OUTSOURCE` 计算 `canViewOperator`

## 国际化对照

- `tab_collectionHistory` -> `催收历史` -> `collection history`
- `TaskTrace` -> `任务轨迹` -> `Task Trace`
- `ActionCode` -> `行动代码` -> `Action`
- `CollectionDate` -> `催收日期` -> `Collection Date`
- `ContactType` -> `联系方式` -> `ContactType`
- `contactPerson` -> `联系人` -> `Contact`
- `CollectionCode` -> `行动代码` -> `Collection Code`
- `CollectionResult` -> `催收结果` -> `Collection result`
- `CollectionComment` -> `备注` -> `Collection Memo`
- `NotifyTime` -> `预约时间` -> `Appoint`
- `CommitAmount` -> `承诺金额` -> `Amount`
- `CommitDate` -> `承诺日期` -> `Date`
- `memo` -> `备注` -> `Memo`
- `actualHandler` -> `实际处理人` -> `actual handler`
- `entrustmentUser` -> `委托用户` -> `Entrustment User`
- `Closedtime` -> `关闭时间` -> `Closed Time`
- `operateType` -> `操作类型` -> `operate type`

## 新实现

- 前端组件: `wcs_frontend/src/features/tab-page/collectionHistory/index.tsx`
- 前端 API: `wcs_frontend/src/features/tab-page/collectionHistory/api.ts`
- 前端类型: `wcs_frontend/src/features/tab-page/collectionHistory/types.ts`
- 前端 registry: `wcs_frontend/src/features/tab-page/registry.tsx`
- 任务详情接入: `wcs_frontend/src/features/case-manager/collection-tasks/detail.tsx`
- 后端 Controller: `com.worldline.wcs.web.tabpage.collectionhistory.CollectionHistoryController`
- 后端 Service: `com.worldline.wcs.web.tabpage.collectionhistory.CollectionHistoryService`
- 后端 DTO:
  - `CollectionHistoryDetailResponse`
  - `CollectionHistoryMemoRequest`

## 数据访问说明

旧 `CaseWebAction.actViewCollectHS()` 同时聚合 `BD_CUST_COLLECTION`、`TH_RU_TASK`、`BD_CASE_MEMO`、`BD_SYS_COLLECTION` 等旧表，并带有旧 JSP 的字符串拼接筛选条件。本次使用 `NamedParameterJdbcTemplate` 集中实现，改为参数化查询，避免延续旧 SQL 注入风险，也避免为临时旧结构铺设分散的 JPA 实体。

主要表:

- `BD_CUST_COLLECTION`
- `BD_SYS_COLLECTION`
- `BD_CASE_MEMO`
- `TH_RU_TASK`
- `SM_POSITION`
- `BD_CASE_ENTRUSTMENT`

## 延期项

- 重派/撤派历史区块:
  - 旧 JSP 中存在 `PS_REASIGN_HISTORY` 对应的默认隐藏区块
  - 本次不在新 UI 首批实现
  - 迁移日志明确记录，后续若补齐可在同一 API 下增加 `reassignHistory[]`

## 验证清单

- [ ] 后端 `mvn -pl wcs_web -am -DskipTests compile`
- [ ] 前端 `npm run tsc`
- [ ] 打开任务详情并进入 `tab_collectionHistory`
- [ ] 案件 Memo 保存成功
- [ ] 案件 Memo 删除成功
- [ ] 查询条件筛选结果与旧页语义一致
- [ ] 外包岗位隐藏任务轨迹与用户列
- [ ] 无数据时展示空表格与空 Memo 状态

## 残余风险

- 旧页 `collection_Result` 原本通过 `fmt:message` 动态解析；本次先保留结果码与结果标签同值回传，若业务依赖特定字典中文案，需后续补充枚举映射。
- 仓库当前后端已有其他历史编译错误；若编译失败，需要与本次改动分开判断。
