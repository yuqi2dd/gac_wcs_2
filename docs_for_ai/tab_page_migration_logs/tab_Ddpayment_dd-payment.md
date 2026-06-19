# `tab_Ddpayment` 还款信息 -> `/case-manager/collection-tasks/tabs/dd-payment`

## Tab 信息

- `TAB_PAGE_CODE`: `tab_Ddpayment`
- `TAB_PAGE_NAME`: `还款信息`
- `TAB_PAGE_NAME_EN`: `DDpayment`
- 脚本说明: `还款信息TAB页`
- 旧 URL: `base/caseinfo/viewDDpayment.jsp?objectName=Case&objectEvent=ViewDDpayment`
- 新 route: `/case-manager/collection-tasks/tabs/dd-payment`
- SQL 状态: `db_script/update_tab_page.sql` 已追加 `CT_TAB_PAGE_NEW.TAB_PAGE_URL` 更新语句

## 可见性与入口

- `CT_TAB_PAGE_LINK`
  - 本次未调整 link 关系，继续复用旧 `TAB_PAGE_CODE` 和排序配置
- 旧调用入口
  - `WCS/war/base/task/taskview.jsp`
  - `WCS/war/base/task/stat/caseview.jsp`
  - `WCS/war/collection/agent/cs/caseview.jsp`
  - `WCS/war/base/collectionCaseQuery/caseview.jsp`
  - `WCS/war/base/SMECaseQuery/caseview.jsp`
- 旧页签拼接参数
  - `taskId`
  - `caseId`
  - `taskTypeId`
  - `contractNo`
  - `fromPage`
  - `isCaseView`
  - `yy`
- 本 tab 实际消费参数
  - `caseId`
- 页内衍生依赖
  - `caseId -> contractId` 用于成功流水查询
  - `caseId -> contractNo` 用于失败流水查询

## Legacy 盘点

- JSP: `WCS/war/base/caseinfo/viewDDpayment.jsp`
- `objectName`: `Case`
- `objectEvent`: `ViewDDpayment`
- WebAction: `WCS/src/net/atos/wcs/task/web/CaseWebAction.java`
- 旧行为
  - 默认展示成功扣款流水
  - 支持按 `deductionResult=success/failure` 切换查询
  - 成功列表支持导出
  - 无分页
  - 无弹窗
  - 无额外 Ajax
- 旧查询语义
  - 成功: `RECEIVABLE_PAID + CONTRACT_RECEIVABLE_PAID + PAYMENT_MODE_CODE`
  - 失败: `GIRO_FORMAT`，固定 `TRANSACTION_STS_CDE='00002'`
- 旧显示规则
  - `receiptSts = C` 行红色
  - `receiptSts = D` 行橙色
  - 其他行默认色
  - `transStsCde != '00001'` 时备注列灰底
  - `DirectDeposit` 在结果列中留空

## 国际化

- `tab_Ddpayment -> 扣款流水 -> DD payment`
- `DeductionLog -> 扣账流水 -> deducation log`
- `DeductionResult -> 扣款结果 -> Deduction result`
- `DeductionDate -> 扣款日期 -> Deduction date`
- `DeductionAmount -> 扣款金额 -> Deduction amount`
- `repaymentPerson -> 还款人 -> Repay Person`
- `bankcode -> 银行编号 -> Bank Code`
- `accountNo -> 银行账号 -> Bank Account No.`
- `BankMemo -> 银行备注 -> Bank memo`
- `Query -> 查询 -> Query`
- `export -> 导出 -> Export`
- `success -> 成功 -> success`
- `failure -> 失败 -> failed`

## 新实现

- 前端
  - registry: `wcs_frontend/src/features/tab-page/registry.tsx`
  - 组件: `wcs_frontend/src/features/tab-page/ddPayment/index.tsx`
  - API: `wcs_frontend/src/features/tab-page/ddPayment/api.ts`
  - types: `wcs_frontend/src/features/tab-page/ddPayment/types.ts`
  - 渲染方式: 本地 React 筛选 + 表格 + 导出，不再走 legacy iframe
- 后端
  - Controller: `DdPaymentTabController`
  - Service: `DdPaymentTabService`
  - DTO: `DdPaymentTabDto`
  - 导出返回: `DdPaymentExportResult`
  - API: `GET /wcs/case-manager/collection-tasks/tabs/dd-payment`
  - 导出 API: `GET /wcs/case-manager/collection-tasks/tabs/dd-payment/export`
- 数据访问决策
  - `CaseSumNewRepository` 负责 `caseId -> contractId/contractNo/客户名`
  - `NamedParameterJdbcTemplate` 保留旧只读查询形状，直接查询成功/失败流水
  - 导出使用 Apache POI 生成 `.xls`

## 共享化边界

- 本轮仅接入 `collection-tasks/detail`
- 前后端模块均按共享 tab 结构拆分，可被后续案件查询或外包详情壳子复用
- 本轮不承接 `SMEviewDDpayment.jsp` 的独立差异逻辑

## 问题与结论

- 旧页签中文名与旧资源 key 存在差异:
  - `old_tab_page.md` 记录为“还款信息”
  - `workbench_strings_zh.properties` 中 `tab_Ddpayment` 实际值为“扣款流水”
  - 新页面沿用业务更贴近的“扣款日期/扣款金额/扣款结果”等旧字段文案
- 导出严格限定为成功流水，失败筛选不支持导出
- 默认筛选值仍为 `success`，与旧页一致

## 验证清单

- 后端
  - `DdPaymentTabServiceTest`
  - `DdPaymentTabControllerTest`
- 前端
  - `tab_Ddpayment` 命中 registry 后不再显示 placeholder
  - 默认进入页签加载成功流水
  - 切换失败筛选并点击查询后重新拉取
  - 导出按钮仅在成功筛选下展示
  - 姓名/银行账号按掩码显示
  - 行颜色、灰底备注、`DirectDeposit` 空结果列规则生效
- 集成
  - 任务详情右键刷新页签后会重新请求页签接口
