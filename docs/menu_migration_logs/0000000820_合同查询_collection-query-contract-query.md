# 0000000820 合同查询迁移日志

## 菜单与路由

- 旧菜单：`0000000820 合同查询`
- 旧入口：`base/contractquery/contractquery.jsp?objectName=ContractQuery&objectEvent=View&queryType=Contract`
- 新路由：`/collection-query/contract-query`
- 详情路由：`/collection-query/contract-query/detail/:contractId`
- 菜单脚本：`db_script/init_sm_model_new_menu.sql`
- 前端权限：`collection-query.contract-query.view`

## 旧系统定位

- 查询页：`WCS/war/base/contractquery/contractquery.jsp`
- 查询结果页：`WCS/war/base/contractquery/contractqueryresult.jsp`
- 合同详情页：`WCS/war/base/contractquery/contractInfo.jsp`
- WebAction：`WCS/src/net/atos/wcs/contractquery/web/ContractQueryWebAction.java`
- 合同详情 WebAction：`WCS/src/net/atos/wcs/contract/web/ContractDetailWebAction.java`
- 旧查询定义：`WCS/config/spring_query_gac.xml` 中 `Contract`

## JSP 功能盘点

- 查询字段
  - 合同号
  - 当事人
  - 电话号码
  - 车牌号
  - 身份证号
  - 经销商
  - ABS 标识
  - 城市
  - 申请件编号
  - 证件类型
- 查询操作
  - 合同号、申请件编号、经销商：`= / like / in`
  - 车牌号：`= / like`
  - 当事人、电话号码、身份证号：`=`
  - ABS 标识、城市、证件类型：`=`
- 结果列
  - `查看`
  - `合同号`
  - `当事人`
  - `合同状态`
  - `金融产品名称`
  - `外包标识`
  - `ABS 标识`
  - `核销标识`
- 其它行为
  - 支持排序、分页、重置
  - 支持导出，旧结果页误把导出 `queryType` 写成 `CollectionCase`，新系统已修正
  - 支持批量脱敏申请
  - 合同详情展示标头信息与还款账号列表

## 国际化盘点

- `contractQuery -> 合同查询 -> Contract Query`
- `contractDetail -> 合同详细信息 -> Contract Detail`
- `returnBackContractQuery -> 返回合同查询 -> Back to Contract Query`
- `BatchExpTips -> 温馨提示：批量导出上限为10000 -> Tips: The Batch Export is Limited to 10,000 records`
- `GacContract.externalContractNbr -> 合同号 -> Contract No.`
- `GacContract.liveSts -> 合同状态 -> Contract Status`
- `FinancialProduct.financialProductNme -> 产品 -> financial product name`
- `ContrStart -> 合同起始日期 -> Contract Starting Date`
- `ContrEnd -> 合同终止日期 -> Contract End Date`
- `contractCreationDte -> 合同创建日期 -> Contract Creation Date`
- `CashDepositPct -> 首付比例 -> Cash Deposit Proportion`
- `CreditRate -> 利率 -> Rate`
- `residueTotalAmt -> 贷款余额 -> Residual Total Amount`
- `totalPaidPrincipal -> 已偿还本金 -> Total Paid Principal`
- `TotalPrincipalOut -> 剩余本金总额 -> Total Principal Unpaid`
- `PrincipalOut -> 未到期本金 -> Principal Out Amount`
- `ODInterestAmt -> 到期利息总计 -> OD Interest Amount`
- `etPenaltyET -> 罚息 -> ET Penalty`
- `PayDate -> 付款日 -> Payment Date`
- `TotalODAmt -> 逾期应收款总计 -> Total OD Amount`
- `LastPayment -> 最近一次还款金额 -> Last Payment Amount`
- `LastPayDate -> 最近一次还款日期 -> Last Payment Date`
- `OverdueDd -> 本次逾期天数 -> Overdue Days`
- `CurTrmODDay -> 本期逾期天数 -> Overdue Days in Current Term`
- `paymentAccountList -> 还款账号列表 -> Payment Account List`
- `repaymentPerson -> 还款人 -> Re-payment Person`
- `accountNo -> 银行账号 -> Bank Account No.`
- `bankName -> 银行名称 -> Bank Name`
- `branchName -> 支行名称 -> Branch Name`

## 新前端入口

- 路由：`wcs_frontend/config/routes.ts`
- 页面入口：`wcs_frontend/src/pages/collection-query/contract-query/index.tsx`
- 详情入口：`wcs_frontend/src/pages/collection-query/contract-query/detail.tsx`
- 实际实现
  - `wcs_frontend/src/features/collection-query/contract-query/index.tsx`
  - `wcs_frontend/src/features/collection-query/contract-query/detail.tsx`
  - `wcs_frontend/src/features/collection-query/contract-query/api.ts`
  - `wcs_frontend/src/features/collection-query/contract-query/config.tsx`
- 页面能力
  - 查询、重置、分页、排序、导出
  - 批量脱敏申请
  - 列表当事人默认脱敏且不提供小眼睛
  - 合同详情页独立展示，不复用案件详情 tabs
  - 还款账号敏感字段按合同维度复用统一脱敏授权接口

## 新后端入口

- Controller：`com.worldline.wcs.web.collectionquery.contracts.controller.ContractQueryController`
- Service：`com.worldline.wcs.web.collectionquery.contracts.service.ContractQueryService`
- DTO：`com.worldline.wcs.web.collectionquery.contracts.dto.ContractQueryDtos`
- API
  - `POST /collection-query/contracts/query`
  - `GET /collection-query/contracts/options`
  - `POST /collection-query/contracts/export`
  - `GET /collection-query/contracts/detail/{contractId}`

## 数据库依赖与访问方式

- 列表查询
  - `CONTRACT`
  - `CONTRACT_BP`
  - `BP_MAIN`
  - `FINANCIAL_PRODUCT`
  - `REQUEST_STATUS_CODE`
  - `CM_CASE_SUM`
  - `PM_OUTSOURCE_CASE`
  - `BP_PHONE`
  - `BP_INDIVIDUAL`
  - `ID_CARD_TYPE`
  - `CONTRACT_ASSET`
  - `VEHICLE_INFORMATION`
  - `APPLICATION`
- 详情查询
  - `FINANCIAL_AGREEMENT`
  - `REPAYMENT_PLAN`
  - `RENTAL_AMORTIZATION_SCHEDULE`
  - `RENTAL_OVERDUE`
  - `CTR_CHARGE_RECEIVABLE`
  - `RECEIVABLE_PAID`
  - `CONTRACT_RECEIVABLE_PAID`
  - `CITY_CODE`
  - `STATE_CODE`
  - `PROCESSING_DATE`
  - `SM_CUTOVER`
  - `BP_BANK`
- 数据访问决策
  - 使用 `NamedParameterJdbcTemplate`
  - 原因：旧菜单是 QueryDefinition 动态条件与多段金额聚合 SQL 的组合，显式 SQL 更容易对齐旧字段口径与导出列

## 脱敏承接说明

- 列表批量脱敏申请复用 `POST /desensitization/auth/batch-apply`
- 详情页敏感字段查看复用
  - `GET /desensitization/auth/enabled`
  - `GET /desensitization/auth/whitelist`
  - `GET /desensitization/auth/approval-status`
  - `POST /desensitization/auth/apply`
  - `POST /desensitization/auth/start-viewing`
- 页面行为
  - 白名单或审批关闭：直接展示敏感字段
  - `PENDING`：仅提示待审批，保持脱敏展示
  - `APPROVED / APPROVED_NOT_STARTED / APPROVED_EXPIRED`：允许开始查看
  - `APPROVED_VIEWING`：显示剩余秒数并展示敏感字段
  - `NONE / REJECTED / APPLY_FAILED`：允许重新申请

## 验证清单

- `/home` 菜单数据中 `0000000820` 指向 `/collection-query/contract-query`
- 查询、重置、分页、排序、导出使用同一组条件
- 列表“当事人”默认脱敏展示
- 批量脱敏申请可提交并展示失败原因
- 合同详情页可返回列表
- 详情页还款账号敏感字段按审批状态正确显示或遮罩
- 后端执行 `mvn -pl wcs_web -am test`
- 前端执行 `npm test` 与 `npm run build`
