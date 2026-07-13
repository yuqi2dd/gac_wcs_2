# 0100000005 催收案件查询迁移日志

## 菜单与路由

- 旧菜单：`0100000005 催收案件查询`
- 旧入口：`base/collectionCaseQuery/caseQuery.jsp?objectName=TeleCaseQuery&objectEvent=View&queryType=CollectionCase`
- 新路由：`/collection-query/case-query`
- 详情路由：`/collection-query/case-query/detail/:caseId`
- 菜单脚本：`db_script/init_sm_model_new_menu.sql`
- 前端权限：`collection-query.case-query.view`

## 旧系统定位

- 查询页：`WCS/war/base/collectionCaseQuery/caseQuery.jsp`
- 查询结果：`WCS/war/base/collectionCaseQuery/queryCaseResult.jsp`
- 详情容器：`WCS/war/base/collectionCaseQuery/caseview.jsp`
- WebAction：`WCS/css_src/workbench/apps/css/functions/query/web/TeleCaseQueryWebAction.java`
- 通用查询父类：`WCS/frame/workbench/functions/query/web/QueryWebAction.java`
- 旧查询定义：`WCS/WEB-INF/config/spring/spring_query_gac.xml` 中 `CollectionCase`

## 查询条件

本轮按旧 `CollectionCase` 核心字段迁移：

| 新字段 | 旧字段/表达式 | 说明 |
| --- | --- | --- |
| `contractNo` | `CaseSumNew.contractNo` | 支持 `= / like / in` |
| `businessPartnerName` | `CaseSumNew.businessPartnerName` | 借款人，支持 `= / like` |
| `phoneNbr` | `GacBpPhone.phoneNbr` | 电话，使用 `exists` 子查询 |
| `vehicleRegNbr` | `CaseSumNew.vehicleRegNbr` | 车牌 |
| `businessPartnerNbr` | `bpMain.businessPartnerNbr` | 身份证 |
| `dealerNme` | `CaseSumNew.dealerNme` | 经销商 |
| `absFlag` | `CaseSumNew.absFlag` | ABS 标识 |
| `requestStatusCde` | `CaseSumNew.requestStatusCde` | 合同状态 |
| `etStatus` | `CaseSumNew.etStatus` | ET 状态 |
| `restructureStatus` | `CaseSumNew.restructureStatus` | 展期状态 |
| `ptpResult` | `CaseSumNew.ptpResult` | 承诺兑现 |
| `unPaidRentals` | `CaseSumNew.unPaidRentals` | 未偿还期数 |
| `rentalTerms` | `CaseSumNew.rentalTerms` | 贷款期数 |
| `paymentDD` | `CaseSumNew.paymentDD` | 还款日，整数校验 |
| `overdueDD` | `CaseSumNew.overdueDD` | 逾期天数下限 |
| `overdueDD1` | `CaseSumNew.overdueDD` | 旧字段兼容为逾期天数上限 |
| `regionCde` | `CaseSumNew.regionCde` | 区域 |
| `stateNme` | `CaseSumNew.stateNme` | 省份 |
| `signJurisdictionFlag` | `CaseSumNew.signJurisdictionFlag` | 管辖权协议 |
| `residuePrincipalAmt` | `CaseSumNew.residuePrincipalAmt` / `CM_CASE_SUM.RESIDE_DUE_PRINCIPAL_AMT` | 剩余本金/未到期本金，金额校验 |
| `buildingNme` | `GacBpAddress.buildingNme` | 地址，使用 `exists` 子查询 |
| `userId` | `RuTask.userId` | 当前催收员 |
| `reasonCode` | `CaseSumNew.reasonCode` | 是否强制入催 |

## 结果列

列表迁移旧结果列：借款人、合同号、JL 标识、逾期天数、逾期金额、城市、最近催收代码、承诺兑现、合同状态、Balloon/展期状态、外包标识、ABS 标识、核销标识、归档恢复状态。

已归档案件保持旧页行为：只展示合同号，操作列展示“恢复”；普通案件展示“查看”并进入只读详情。

## 接口

- `POST /collection-query/cases/query`：分页查询，返回 `{ list, total, page, size }`
- `GET /collection-query/cases/options`：查询页下拉项
- `POST /collection-query/cases/export`：按同一查询条件导出 CSV
- `POST /collection-query/cases/restore`：提交归档案件恢复请求
- `POST /desensitization/auth/batch-apply`：批量脱敏申请，案件查询页调用统一脱敏授权 Controller
- `GET /desensitization/auth/whitelist`：校验脱敏白名单
- `GET /desensitization/auth/enabled`：校验脱敏总开关
- `GET /desensitization/auth/approval-status`：查询当天审批状态和查看剩余秒数
- `POST /desensitization/auth/apply`：单合同脱敏申请
- `POST /desensitization/auth/start-viewing`：开始脱敏查看并写入有效期

## 数据访问决策

后端采用集中式 `NamedParameterJdbcTemplate` 查询服务，不使用 JPA Specification。原因：

- 旧查询是 XML 配置驱动的多表动态条件，包含 `exists`、归档状态联查、导出与分页排序。
- 需要白名单控制字段、操作符和排序，显式 SQL 更接近旧 `CollectionCase` 语义。
- 查询页作为 demo 需要沉淀“配置化表单/列 + 显式后端查询服务”的模式，而不是运行时 metadata-driven 通用查询引擎。

脱敏授权能力单独沉淀在 `DesensitizationAuthController` / `DesensitizationAuthService`，不放在案件查询服务内。原因：

- 旧 `DesensitizationAuthWebAction` 同时服务单条查看、批量申请、白名单、开关和审批状态，不属于案件查询列表的私有能力。
- 案件查询页的“批量脱敏申请”应调用统一 `/desensitization/auth/batch-apply`，后续其他查询页可直接复用。
- 审批状态需要按当天最新记录计算 `APPROVED_NOT_STARTED`、`APPROVED_EXPIRED`、`APPROVED_VIEWING:seconds`，并支持白名单或审批关闭时自动通过。

## 页面 Demo 约定

- 第一屏直接展示紧凑查询表单，不做营销式大标题或说明卡片。
- 查询条件分常用字段和更多字段；文本字段可配置操作符，整数/金额字段前端校验。
- 结果区使用小尺寸 `ProTable`，支持分页、排序、刷新、列设置、横向滚动、选择列。
- 工具栏提供“导出”和“批量脱敏申请”；批量按钮按已选合同数启停。
- 敏感姓名字段列表脱敏展示，不提供小眼睛开关。
- 详情页走只读查询场景，优先复用现有案件 Tab 组件。

## 延期项

- 旧 `caseview.jsp` 中任务处理操作栏不纳入本查询 demo；后续按“任务处理”能力单独迁移。
- 查询详情本轮通过列表行参数构建只读上下文；如后续需要完整头部信息，可补 `GET /collection-query/cases/{caseId}`。
- 下拉枚举先迁移关键静态项；如需完全对齐旧 XML/代码表，可在后续接入统一枚举服务。
- 旧页面所有排序组合与复杂字段格式化需要随真实 UAT 数据继续校准。

## 验收清单

- `/home` 菜单数据中 `0100000005` 指向 `/collection-query/case-query`。
- 未登录访问接口返回 401，登录后查询接口可分页。
- 查询、重置、分页、排序、导出使用同一组条件。
- 普通案件可进入详情页；归档案件只显示合同号并可触发恢复。
- 空结果、接口失败、无权限状态由 ProTable/统一请求层展示。

## 问题修复记录

- 2026-07-12：修复初次查询未传 `orderBy` 时 `Map.ofEntries().getOrDefault(null, ...)` 触发的 NPE，默认按 `cc.CONTRACT_NO asc` 排序。
- 2026-07-12：将案件查询“批量脱敏申请”从 `/collection-query/cases/desensitization/batch-apply` 调整为统一 `/desensitization/auth/batch-apply`，并迁移旧 `DesensitizationAuthWebAction` 的白名单、开关、审批状态、单条申请、开始查看和批量申请能力。
- 2026-07-12：补充批量脱敏申请失败原因展示，后端返回的 `failMessages` 会在部分失败或全部失败时逐条显示。
