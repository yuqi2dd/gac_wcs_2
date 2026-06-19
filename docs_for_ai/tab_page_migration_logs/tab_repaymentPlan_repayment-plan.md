# `tab_repaymentPlan` 还款计划 -> `/case-manager/collection-tasks/tabs/repayment-plan`

## Tab 信息

- `TAB_PAGE_CODE`: `tab_repaymentPlan`
- `TAB_PAGE_NAME`: `还款计划`
- `TAB_PAGE_NAME_EN`: `repaymentPlan`
- 脚本说明: `还款计划TAB页`
- 旧 URL: `base/caseinfo/repaymentplan.jsp?objectName=RepaymentPlan&objectEvent=ViewPlan`
- 新 route: `/case-manager/collection-tasks/tabs/repayment-plan`
- SQL 状态: `db_script/update_tab_page.sql` 已追加 `CT_TAB_PAGE_NEW.TAB_PAGE_URL` 更新语句

## 可见性与入口

- `CT_TAB_PAGE_LINK`
  - 本次未调整 link 关系，继续复用旧 `TAB_PAGE_CODE` 和排序配置
- 旧调用入口
  - `WCS/war/base/task/taskview.jsp`
  - `WCS/war/base/task/stat/caseview.jsp`
  - `WCS/war/collection/agent/cs/caseview.jsp`
  - `WCS/war/base/SMECaseQuery/caseview.jsp`
- 旧页签拼接参数
  - `taskId`
  - `caseId`
  - `taskTypeId`
  - `contractNo`
  - `fromPage`
  - `yy`
- 本 tab 实际消费参数
  - 只消费 `caseId`

## Legacy 盘点

- JSP: `WCS/war/base/caseinfo/repaymentplan.jsp`
- `objectName`: `RepaymentPlan`
- `objectEvent`: `ViewPlan`
- WebAction: `WCS/src/net/atos/wcs/repaymentplan/web/RepaymentPlanWebAction.java`
- 旧行为
  - 页面加载时按 `caseId -> contractId` 查询还款计划
  - 仅展示只读表格
  - 无查询表单
  - 无分页
  - 无按钮
  - 无弹窗
  - 无导出/下载
  - 无 Ajax
- 旧 SQL 依赖
  - `repayment_plan`
  - `rental_amortization_schedule`
  - `rental_trans`
  - `rental_overdue`

## 国际化

- `tab_repaymentPlan -> 还款计划 -> repayment plan`
- `retalId -> 还款期号 -> Rental id`
- `paymentDd -> 还款日 -> Payment Date`
- `principalSettledAmt -> 月应付本金 -> Monthly settled principal`
- `interestSettledAmt -> 月应付利息 -> Monthly settled interest`
- `monthlyInt -> 月息 -> Monthly Interest`
- `compoundInt -> 复合利息 -> Compound Interest Amt`
- `rentalAmt -> 月还款额 -> Monthly settled amount`
- `settleAmt -> 结算金额 -> Settle amount`
- `odAmount -> 未结清本金金额 -> Principal OS Adjustment Amt`
- `toOverdueDte -> 实际还款日期 -> Actual overdue date`
- `caseinfo.overdueDD -> 逾期天数 -> Overdue Days`

## 新实现

- 前端
  - registry: `wcs_frontend/src/features/tab-page/registry.tsx`
  - 组件: `wcs_frontend/src/features/tab-page/repaymentPlan/index.tsx`
  - API: `wcs_frontend/src/features/tab-page/repaymentPlan/api.ts`
  - types: `wcs_frontend/src/features/tab-page/repaymentPlan/types.ts`
  - 渲染方式: 本地 React 表格，不再走 legacy iframe
- 后端
  - Controller: `RepaymentPlanTabController`
  - Service: `RepaymentPlanTabService`
  - DTO: `RepaymentPlanTabDto`
  - API: `GET /wcs/case-manager/collection-tasks/tabs/repayment-plan`
- 数据访问决策
  - `CaseSumNewRepository` 负责 `caseId -> contractId`
  - `NamedParameterJdbcTemplate` 保留旧只读查询形状，直接查询还款计划明细

## 问题与结论

- 本页签没有待迁移动作、弹窗或按钮，旧功能已完整覆盖
- `taskId`、`taskCategoryId` 仅保留作现有前端调用对齐，服务层不依赖
- 若案件缺少 `contractId`，新接口返回空列表

## 验证清单

- 后端
  - `RepaymentPlanTabServiceTest`
  - `RepaymentPlanTabControllerTest`
- 前端
  - `tab_repaymentPlan` 命中 registry 后不再显示 placeholder
  - `caseId` 存在时可加载 11 列只读表格
  - `caseId` 缺失时显示空态提示
  - 右键刷新页签后重新请求接口
