# 3000000118 诉讼案件查询迁移日志

## 菜单与路由

- 旧菜单：`3000000118 诉讼案件查询`
- 旧入口：`base/litigationquery/litigationquery.jsp?objectName=LitigationQuery&objectEvent=View&queryType=LitigationCase`
- 新路由：`/collection-query/litigation-query`
- 详情路由：`/collection-query/litigation-query/detail/:caseId`（复用催收案件查询只读详情组件）
- 菜单脚本：`db_script/init_sm_model_new_menu.sql`
- 前端权限：`collection-query.litigation-query.view`
- 复杂度：队列启发式标 L3（含「诉讼」关键字），实际形态为查询表单 + 结果列表 + 只读详情，按 **L2** 交付（ProTable + 导出）

## 旧系统定位

- 查询页：`WCS/war/base/litigationquery/litigationquery.jsp`
- 查询结果：`WCS/war/base/litigationquery/litigationqueryresult.jsp`
- WebAction：`WCS/src/net/atos/wcs/litigationquery/LitigationQueryWebAction.java`
- 旧查询定义：`WCS/config/spring_query_gac.xml` 中 `LitigationCase`
- 固定约束：取 `PM_LITIGA_COURT` 最新 `ENTER_TIME`（或法院记录为空）

## JSP 功能清单

| 功能 | 旧行为 | 新实现 |
| --- | --- | --- |
| 查询条件表单 | 按 QueryDefinition 动态渲染操作符+输入 | React 配置化表单（常用/更多） |
| 查询 | `objectEvent=DoQuery` 提交结果页 | `POST /collection-query/litigation-cases/query` |
| 重置 | 表单 Reset | 前端重置并重载 |
| 结果分页 | pager | ProTable 分页 |
| 查看 | `goPage` → `caseview.jsp` | 跳转只读案件详情 |
| 返回查询 | 结果页返回链接 | 详情 `backPath` 回列表 |
| 导出 | 旧页无 | L2 增强：`POST /collection-query/litigation-cases/export` |

结果页中未绑定的 `del()` 脚本不迁移。

## 查询条件

| 新字段 | 旧字段/表达式 | 说明 |
| --- | --- | --- |
| `courtName` | `LitigaCourt.courtName` | `= / like`，`PM_LITIGA_COURT.COURT_NAME` |
| `caseAcceptedTime` | `LitigaDetail.caseAcceptedTime` | 日期等值，半开区间避免列侧函数 |
| `courtOpentimeFst` | `LitigaDetail.courtOpentimeFst` | 日期等值，半开区间；旧实现用 `to_char` 比较 |
| `businessPartnerName` | `CaseSumNew.businessPartnerName` | `= / like` |
| `contractNo` | `CaseSumNew.contractNo` | `=`，最长 10 |
| `regionCde` | `CaseSumNew.regionCde` | enum `cityRegionList` |
| `stateNme` | `CaseSumNew.stateNme` | `= / like / in` |
| `cityNme` | `CaseSumNew.cityNme` | `= / like / in` |
| `lawsuitSn` | `LitigaDetail.lawsuitSn` | `= / like` |
| `caseNbrFst` | `LitigaDetail.caseNbrFst` | `= / like` |
| `proposalNbr` | `GacContract.proposalNbr` | `CONTRACT.PROPOSAL_NBR` |
| `businessPartnerNbr` | `GacBpMain.businessPartnerNbr` | `BP_MAIN.BUSINESS_PARTNER_NBR` |
| `agentName` | `AgentInfomation.agentName` | 经 `TH_RU_TASK.POSITION_ID` 关联律师事务所 |
| `operatorLawyerName` | `LitigaDetail.operatorLawyerName` | `= / like` |
| `propertyTypeCde` | `PropertyTypeCode.propertyTypeCde` | exists `ADDRESS_PROPERTY` |
| `signJurisdictionFlag` | `CaseSumNew.signJurisdictionFlag` | enum `YesOrNo` |
| `residueTotalAmt` | `CaseSumNew.residueTotalAmt` | 同时附加 `WRITE_OFF_FLAG <> 'Y'` |
| `litigaStatus` | `LitigaCase.status` | enum `LitigaStatus` |

## 结果列

借款人（脱敏）、逾期天数、逾期金额、区域、城市、合同号、核销标识、收车状态、法院类型、法院名称、诉讼阶段；操作列「查看」。

## 国际化清单

| key | zh | en |
| --- | --- | --- |
| `litigationQuery` | 诉讼案件查询 | Litigation Case Query |
| `LitigaCourt.courtName` | 法院名称 | Court Name |
| `LitigaDetail.caseAcceptedTime` | 案件受理时间 | Case Accepted Time |
| `LitigaDetail.courtOpentimeFst` | 开庭时间 | Court Open Time for this Case |
| `CaseSumNew.businessPartnerName` | 借款人 | Business Partner Name |
| `CaseSumNew.contractNo` | 合同号 | Contract No |
| `CaseSumNew.regionCde` | 区域代码 | Region Code |
| `CaseSumNew.stateNme` | 省份 | Province |
| `CaseSumNew.cityNme` | 城市 | City |
| `LitigaDetail.lawsuitSn` | 诉讼编号 | Litigation No. |
| `LitigaDetail.caseNbrFst` | 一审案号 | First Trial Case No. |
| `GacContract.proposalNbr` | 申请号 | Application No. |
| `GacBpMain.businessPartnerNbr` | 客户身份证 | Business Partner Identity No. |
| `AgentInfomation.agentName` | 外包公司名称/律师事务所 | Agent Name |
| `LitigaDetail.operatorLawyerName` | 经办律师名称 | Lawyer Name |
| `PropertyTypeCode.propertyTypeCde` | 客户房产类型 | property type of customer |
| `CaseSumNew.signJurisdictionFlag` | 是否已签署变更管辖权协议 | whether sign juris diction flag |
| `CaseSumNew.residueTotalAmt` | 剩余金额 | Total Overdue Amount（旧英文与逾期金额共用，新前端按剩余金额理解） |
| `LitigaCase.status` | 诉讼案件状态 | litigation case status |
| `CityRegion.regionName` | 区域 | Region Name |
| `CaseSumNew.overdueDD` | 逾期天数 | Overdue Days |
| `CaseSumNew.totalOdAmt` | 逾期金额 | Total Overdue Amount |
| `CaseSumNew.writeOffFlag` | 核销标识 | Write-off Flag |
| `CaseSumNew.repossStatus` | 收车状态 | Repossession Status |
| `LitigaCourt.courtType` | 法院类型 | Court Type |
| `LitigaDetail.lawStep` | 诉讼阶段 | Litigation Stage |
| `returnBackCaseQuery` | 返回案件查询 | Back to Case Query |
| `Query` / `Reset` / `View` | 查询 / 重置 / 查看 | Query / Reset / View |

前端使用 `t('中文')` 作为 key，文案取自上述中文值。

## 枚举 / 字典

| 旧 enumName | 类型 | 新交接 | 调用位置 |
| --- | --- | --- | --- |
| `cityRegionList` | sql | `EnumLoader` + `ListEnum.xml` | `LitigationQueryService.options` |
| `propertyTypeCde` | sql | 按需拷贝到新 `ListEnum.xml` | 同上 |
| `YesOrNo` | manual | 已有定义 | 同上 |
| `LitigaStatus` | manual | 按需拷贝到新 `ListEnum.xml`（A=已派出，Q=已关闭） | 同上 |
| `asceDesce` | ResourceManual | 前端表格 sorter 承接，不再单独下发 | — |

`propertyTypeCde` / `LitigaStatus` 直接保留 XML 中文 `label`。

## 接口

- `POST /collection-query/litigation-cases/query`：分页查询，返回 `{ list, total, page, size }`
- `GET /collection-query/litigation-cases/options`：查询页下拉项
- `POST /collection-query/litigation-cases/export`：按同一查询条件导出 CSV

## 新前端入口

- 路由：`/collection-query/litigation-query`
- 页面：`wcs_frontend/src/features/collection-query/litigation-query/`
- 薄页：`wcs_frontend/src/pages/collection-query/litigation-query/index.tsx`
- 详情薄页：`wcs_frontend/src/pages/collection-query/litigation-query/detail.tsx`
- 权限：`menu-permission-map.ts` + `access.ts` → `canViewLitigationQuery`

## 新后端入口

- Controller：`LitigationQueryController`
- Service：`LitigationQueryService`
- DTO：`LitigationQueryDtos`
- 测试：`LitigationQueryServiceTest`、`LitigationQueryControllerTest`

## 数据库依赖

- `PM_LITIGA_DETAIL`、`PM_LITIGA_COURT`、`PM_LITIGA_CASE`
- `CM_CASE_SUM`、`CT_REGION`、`CONTRACT`、`BP_MAIN`
- `TH_RU_TASK`、`BD_AGENT_INFOMATION`
- `ADDRESS_PROPERTY`、`PROPERTY_TYPE_CODE`（房产类型 exists）

## 数据访问决策

后端采用 `NamedParameterJdbcTemplate` 集中式动态 SQL，不使用 JPA Specification。原因：

- 旧查询是 XML 配置驱动的多表动态条件，含最新法院记录子查询、任务/律师 left join 与 `distinct`。
- 需要白名单控制字段、操作符和排序，显式 SQL 更接近旧 `LitigationCase` 语义。
- 日期等值改为半开区间，避免 `trunc` / `to_char` 作用在列上。
- 房产类型用 `exists` 替代旧 extraFrom left join，避免放大行数。

## 注释状态

- 后端类/公开方法/关键分支（最新法院、房产 exists、剩余金额核销排除、日期半开区间）已写中文注释。
- 前端页面职责、payload 清理、详情路由权限隔离已写中文注释。

## 延期项

- NDCL-诉讼案件查询（`2000070006` / `SMELitigationCase`）另开菜单迁移。
- 旧 `caseview.jsp` 任务处理操作栏不纳入本查询页；详情复用只读 Tab。
- 旧结果页 `del()` 死代码不迁移。
- 旧页面全部排序组合与复杂字段格式化随 UAT 数据继续校准。

## 验收清单

- `/home` 菜单数据中 `3000000118` 指向 `/collection-query/litigation-query`。
- 未登录访问接口返回 401，登录后查询接口可分页。
- 查询、重置、分页、排序、导出使用同一组条件。
- 行「查看」可进入只读详情，返回路径回诉讼案件查询列表。
- `node scripts/migration/check-menu-wiring.mjs` 通过。
