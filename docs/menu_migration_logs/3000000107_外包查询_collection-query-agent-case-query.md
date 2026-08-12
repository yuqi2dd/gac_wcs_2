# 3000000107 外包查询迁移日志

## 菜单与路由

- 旧菜单：`3000000107 外包查询`
- 旧入口：`base/agentCaseQuery/agentCaseQuery.jsp?objectName=AgentCaseQuery&objectEvent=View&queryType=AgentCase`
- 新路由：`/collection-query/agent-case-query`
- 详情路由：`/collection-query/agent-case-query/detail/:caseId`（复用催收案件查询只读详情组件）
- 菜单脚本：`db_script/init_sm_model_new_menu.sql`
- 前端权限：`collection-query.agent-case-query.view`

## 旧系统定位

- 查询页：`WCS/war/base/agentCaseQuery/agentCaseQuery.jsp`
- 查询结果：`WCS/war/base/agentCaseQuery/queryAgentCaseResult.jsp`
- WebAction：`WCS/src/net/atos/wcs/agent/cs/web/AgentCaseQueryWebAction.java`
- 旧查询定义：`WCS/config/spring_query_gac.xml` 中 `AgentCase`
- 固定条件：`PM_OUTSOURCE_CASE.STATUS='A'` 且 `CM_CASE_SUM.sme_flag='N'`

## JSP 功能清单

| 功能 | 旧行为 | 新实现 |
| --- | --- | --- |
| 查询条件表单 | 按 QueryDefinition 动态渲染操作符+输入 | React 配置化表单（常用/更多） |
| 查询 | `objectEvent=DoQuery` 提交结果页 | `POST /collection-query/agent-cases/query` |
| 重置 | 表单 Reset | 前端重置并重载 |
| 结果分页 | pager | ProTable 分页 |
| 查看 | `goPage` → `caseview.jsp` | 跳转只读案件详情 |
| 返回查询 | 结果页返回链接 | 详情 `backPath` 回列表 |
| 导出 | 旧页无 | L2 增强：`POST /collection-query/agent-cases/export` |

## 查询条件

| 新字段 | 旧字段/表达式 | 说明 |
| --- | --- | --- |
| `phoneNbr` | `GacBpPhone.phoneNbr` | `exists` CONTRACT_BP + BP_PHONE，角色 00003/00004/00005 |
| `customerPhoneNbr` | `BdWcsCustomerPhoneInfo.phoneNbr` | `exists` CONTRACT_BP + BD_WCS_CUSTOMER_PHONE_INFO |
| `vehicleRegNbr` | `CaseSumNew.vehicleRegNbr` | `= / like / in` |
| `businessPartnerName` | `GacContractBp.bpMain.businessPartnerNme` | 按 `CM_CASE_SUM.BUSINESS_PARTNER_NME` 过滤 |
| `contractNo` | `CaseSumNew.contractNo` | `= / in` |
| `agentName` | `AgentInfomation.agentName` | `= / like` |
| `dueDate` | `OutsourceCase.dueDate` | 日期，`= / <= / >=` |
| `categoryName` | `TaskCategory.categoryName` | 作用在 `TASK_CATEGORY_NAME_CN` |
| `requestStatusCde` | `CaseSumNew.requestStatusDsc` + enum `requestStatusCde` | 等值过滤 `REQUEST_STATUS_CDE` |
| `etStatus` | `CaseSumNew.etStatus` | enum `tfStatusList` |
| `balloonRestructureStatus` | `CaseSumNew.balloonRestructureStatus` | enum `tfStatusList` |
| `ptpResult` | `CaseSumNew.ptpResult` | enum `ptpResult` |
| `rentalTerms` | `CaseSumNew.rentalTerms` | 整数比较 |
| `unPaidRentals` | `CaseSumNew.unPaidRentals` | 整数比较 |
| `regionCde` | `CityRegion.regionCode` | enum `cityRegionList` |
| `paymentDD` | `GacContract.paymentDd` | `CONTRACT.PAYMENT_DD` |
| `overdueDD` | `CaseSumNew.overdueDD` | `= / >=` |
| `overdueDD1` | `CaseSumNew.overdueDD1` | 仍作用 `OVERDUE_DD`，`= / <=` |
| `stateNme` | `CaseSumNew.stateNme` | `= / like / in` |
| `totalPaidAmt` | `CaseSumNew.totalPaidAmt` | 金额比较 |
| `buildingNme` | `GacBpAddress.buildingNme` | `exists` CMS 地址 |
| `addressDetail` | `BdWcsCustomerAddressInfo.addressDetail` | `exists` WCS 地址 type=00002 |

## 结果列

区域、城市、省份、借款人（脱敏展示）、合同号、逾期天数、逾期金额、外包公司、手别、外包日期、退案日期、外包金额、诉讼标识、核销标识、代购人、任务队列、风险等级、欺诈标识；操作列「查看」。

## 国际化清单

| key | zh | en |
| --- | --- | --- |
| `agentCaseQuery` | 外包案件查询 | Outsource Case Query |
| `GacBpPhone.phoneNbr` | 电话号码 | Phone Number |
| `BdWcsCustomerPhoneInfo.phoneNbr` | 电话号码(WCS) | Phone Number(WCS) |
| `CaseSumNew.vehicleRegNbr` | 车牌号 | Vehicle Reg No |
| `GacContractBp.bpMain.businessPartnerNme` | 当事人姓名 | Party Name |
| `CaseSumNew.contractNo` | 合同号 | Contract No |
| `AgentInfomation.agentName` | 外包公司名称/律师事务所 | Agent Name |
| `OutsourceCase.dueDate` | 退案日期 | Due Date |
| `TaskCategory.categoryName` | 队列名称 | Queue Name |
| `CaseSumNew.requestStatusDsc` | 合同状态描述 | Contract Status |
| `CaseSumNew.etStatus` | ET状态 | ET Status |
| `CaseSumNew.balloonRestructureStatus` | 百灵展期状态 | Balloon Status |
| `CaseSumNew.ptpResult` | PTP标识 | PTP Result |
| `CaseSumNew.rentalTerms` | 贷款期数 | Rental Terms |
| `CaseSumNew.unPaidRentals` | 未偿还期数 | Unpaid Rentals |
| `CityRegion.regionCode` | 区域 | Region |
| `GacContract.paymentDd` | 合同还款日 | Payment DD |
| `CaseSumNew.overdueDD` | 逾期天数 | Overdue Days |
| `CaseSumNew.overdueDD1` | 逾期天数2 | Overdue Days 2 |
| `CaseSumNew.stateNme` | 省份 | Province |
| `CaseSumNew.totalPaidAmt` | 收回总金额 | Total Paid |
| `GacBpAddress.buildingNme` | 地址(CMS) | Address(CMS) |
| `BdWcsCustomerAddressInfo.addressDetail` | 地址(WCS) | Address(WCS) |

前端使用 `t('中文')` 作为 key，文案取自上述中文值。

## 枚举 / 字典

| 旧 enumName | 类型 | 新交接 |
| --- | --- | --- |
| `requestStatusCde` | ListEnum | `EnumLoader` + `ListEnum.xml` |
| `tfStatusList` | ListEnum | 同上 |
| `ptpResult` | ListEnum | 同上 |
| `cityRegionList` | sql | 同上 |

## 接口

- `POST /collection-query/agent-cases/query`：分页查询，返回 `{ list, total, page, size }`
- `GET /collection-query/agent-cases/options`：查询页下拉项
- `POST /collection-query/agent-cases/export`：按同一查询条件导出 CSV

## 新前端入口

- 路由：`/collection-query/agent-case-query`
- 页面：`wcs_frontend/src/features/collection-query/agent-case-query/`
- 薄页：`wcs_frontend/src/pages/collection-query/agent-case-query/index.tsx`
- 详情薄页：`wcs_frontend/src/pages/collection-query/agent-case-query/detail.tsx`
- 权限：`menu-permission-map.ts` + `access.ts` → `canViewAgentCaseQuery`

## 新后端入口

- Controller：`AgentCaseQueryController`
- Service：`AgentCaseQueryService`
- DTO：`AgentCaseQueryDtos`
- 测试：`AgentCaseQueryServiceTest`、`AgentCaseQueryControllerTest`

## 数据访问决策

后端采用 `NamedParameterJdbcTemplate` 集中式动态 SQL，不使用 JPA Specification。原因：

- 旧查询是 XML 配置驱动的多表动态条件，含电话/地址 `extraFrom` 与固定 STATUS/SME 过滤。
- 需要白名单控制字段、操作符和排序，显式 SQL 更接近旧 `AgentCase` 语义。

## 注释状态

- 后端类/公开方法/关键分支（exists 子查询、overdueDD1、枚举兜底）已写中文注释。
- 前端页面职责、payload 清理、详情路由权限隔离已写中文注释。

## 延期项

- NDCL-外包查询（`2000070005` / `SMEAgentCase`）另开菜单迁移。
- 旧 `caseview.jsp` 任务处理操作栏不纳入本查询页；详情复用只读 Tab。
- 旧页面全部排序组合与复杂字段格式化随 UAT 数据继续校准。

## 验收清单

- `/home` 菜单数据中 `3000000107` 指向 `/collection-query/agent-case-query`。
- 未登录访问接口返回 401，登录后查询接口可分页。
- 查询、重置、分页、排序、导出使用同一组条件。
- 行「查看」可进入只读详情，返回路径回外包查询列表。
- `node scripts/migration/check-menu-wiring.mjs` 通过。
