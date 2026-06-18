# 0000000819 专员外包案件处理 -> `/default/case-manager/agent-outsource-cases`

## 菜单信息

- `MODEL_ID`: `0000000819`
- 菜单名称: `专员外包案件处理`
- 旧 WCS URL: `collection/agent/cs/caselist.jsp?objectName=AgentCaseManager&objectEvent=Query`
- 新路由: `/case-manager/agent-outsource-cases`
- 菜单 SQL: `db_script/init_sm_model_new_menu.sql` 已新增 `0000000819 -> /case-manager/agent-outsource-cases`

## 旧系统入口与动作映射

- 列表入口 JSP: `WCS/war/collection/agent/cs/caselist.jsp`
- 详情工作台 JSP: `WCS/war/collection/agent/cs/caseview.jsp`
- 相关 JSP: `WCS/war/collection/agent/cs/smeCaselist.jsp`
- WebAction: `WCS/src/net/atos/wcs/agent/cs/web/AgentCaseManagerWebAction.java`
- 旧 `objectEvent` 到新接口
  - `Query` -> `POST /wcs/case-manager/agent-outsource-cases/query`
  - `QueryCase` -> `GET /wcs/case-manager/agent-outsource-cases/detail/{taskId}`
  - 列表上下文下一条 -> `GET /wcs/case-manager/agent-outsource-cases/next-task`
  - 详情内转派/关闭/批量脱敏 -> 复用现有 `/wcs/case-manager/collection-tasks/**`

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
  - `writeoffStatus`
  - `repossStatus`
  - `agentId`
  - `taskCategoryId`
  - `absFlag`
  - `firstOrderField` / `firstSort` / `secondOrderField` / `secondSort`
- 列表列
  - `借款人`
  - `职业`
  - `逾期天数`
  - `逾期金额`
  - `贷款产品`
  - `车型`
  - `合同号`
  - `省份`
  - `城市`
  - `最近行动代码`
  - `外包公司`
  - `最近行动时间`
  - `贷款金额`
  - `未偿本金`
  - `首付比例`
  - `派单时间`
  - `PTP标识`
  - `核销状态`
  - `收车状态`
  - `ABS标识`
- 按钮与行为
  - `处理` 进入详情工作台
  - `查询`
  - `导入诉讼信息`
  - `导入车辆信息`，仅 `iscsuser=true` 时显示，旧逻辑依赖当前任务分类 `assignMethod`
- 详情页
  - 复用现有新系统任务详情壳子
  - 保留动态按钮、动态页签、催收行动、下一条、转派、关闭能力

## 新前端入口

- 路由: `wcs_frontend/config/routes.ts`
- 权限: `case-manager.agent-outsource-cases.execute`
- 页面入口: `wcs_frontend/src/pages/case-manager/agent-outsource-cases/index.tsx`
- 实际实现: `wcs_frontend/src/features/case-manager/agent-outsource-cases/`
- 详情页复用: `wcs_frontend/src/features/case-manager/collection-tasks/detail.tsx`
- 已实现
  - 独立菜单页
  - 旧菜单 URL 到新权限映射
  - 初始化接口驱动的外包公司/任务队列选项
  - 列表查询、分页、排序
  - 20 个业务字段列表列
  - 详情回跳到独立菜单页
  - 独立菜单上下文下一条
- Deferred
  - `导入诉讼信息`
  - `导入车辆信息`
  - 当前页面已保留按钮位置并提示未接入，后续需要补新系统承载接口和交互闭环

## 新后端入口

- Controller: `com.worldline.wcs.web.casemanager.agentoutsourcecases.AgentOutsourceCaseController`
- Service: `com.worldline.wcs.web.casemanager.agentoutsourcecases.AgentOutsourceCaseService`
- API
  - `GET /wcs/case-manager/agent-outsource-cases/init`
  - `POST /wcs/case-manager/agent-outsource-cases/query`
  - `GET /wcs/case-manager/agent-outsource-cases/detail/{taskId}`
  - `GET /wcs/case-manager/agent-outsource-cases/next-task`

## 数据库依赖与访问方式

- 核心表
  - `TH_RU_TASK`
  - `CM_CASE_SUM`
  - `CONTRACT`
  - `BP_MAIN`
  - `TH_TASK_CATEGORY`
  - `TH_CASE_TYPE`
  - `CT_CSUSER_AREA`
  - `BD_AGENT_INFOMATION`
- 详情复用的动态配置
  - `CT_CASE_OPERATE_LINK`
  - `CT_CASE_OPERATE`
  - `CT_TAB_PAGE_LINK`
  - `CT_TAB_PAGE`
- 数据访问决策
  - 任务分类和基础选项复用 JPA Repository
  - 列表查询与下一条使用 `NamedParameterJdbcTemplate`
  - 详情复用 `CollectionTaskService.detail(...)`

## 国际化

- 已核对的旧 key
  - `GacBpMain.businessPartnerNme -> 当事人 -> business partner name`
  - `CaseSum.contractNo -> 合同号 -> Contract No.`
  - `CaseSumNew.writeOffFlag -> 核销标识 -> Write-off Flag`
  - `CaseSumNew.repossStatus -> 收车状态 -> Repossession Status`
  - `ABSFlag -> ABS标识 -> ABS Flag`
  - `WriteoffStatus -> 核销状态 -> Write-off Status`
  - `doTask -> 处理 -> handle`
  - `importLitigaInfo -> 导入诉讼信息 -> Import Litiga Info`
  - `importCarInfo -> 导入车辆信息 -> Import Car Info`
- 新页面表头按业务确认统一使用中文文案，例如 `借款人`、`外包公司`、`最近行动代码`

## 验证清单

- 后端
  - `mvn -pl wcs_web -am -DskipTests compile` 通过
- 前端
  - `npm run tsc` 通过
  - `npm run test -- src/access.test.ts src/services/auth/provider/legacy-api.test.ts` 通过
- 联调待验证
  - 菜单进入 `/case-manager/agent-outsource-cases`
  - 查询、重置、分页、排序
  - 处理进入详情并返回列表
  - 下一条在独立菜单上下文下跳转正确
  - 导入相关按钮当前为 deferred 提示，不应误报为已迁移完成
