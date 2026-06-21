# `tab_WriteOffRepmentInfo` 核销后还款 -> `/case-manager/collection-tasks/tabs/writeoff-repayment`

## Tab 信息

- `TAB_PAGE_CODE`: `tab_WriteOffRepmentInfo`
- `TAB_PAGE_NAME`: `核销后还款`
- `TAB_PAGE_NAME_EN`: `WriteOffRepmentInfo`
- 脚本说明: `核销后还款TAB页`
- 旧 URL: `base/writeoff/viewWriteoffInfoWithRepay.jsp?objectName=Case&objectEvent=ViewWriteoffinfo`
- 新 route: `/case-manager/collection-tasks/tabs/writeoff-repayment`
- SQL 状态: `db_script/update_tab_page.sql` 已追加 `CT_TAB_PAGE_NEW.TAB_PAGE_URL` 更新语句

## 可见性与入口

- `CT_TAB_PAGE_LINK`
  - 本次未调整 link 关系，继续复用旧 `TAB_PAGE_CODE` 和排序配置
- 旧调用入口
  - `WCS/war/base/task/taskview.jsp`
  - `WCS/war/base/collectionCaseQuery/caseview.jsp`
  - `WCS/war/collection/agent/cs/caseview.jsp`
- 旧页签拼接参数
  - `caseId`
  - `taskId`
  - `taskTypeId`
  - `contractNo`
  - `fromPage`
  - `isCaseView`
- 本 tab 实际消费参数
  - 只消费 `caseId`

## Legacy 盘点

- JSP: `WCS/war/base/writeoff/viewWriteoffInfoWithRepay.jsp`
- `objectName`: `Case`
- `objectEvent`: `ViewWriteoffinfo`
- WebAction:
  - 任务工作台入口通常映射到 `WCS/src/net/atos/wcs/task/web/CaseWebAction.java`
  - 旧 tab 主逻辑为 `actViewWriteoffinfo()`
- 旧页面区块
  - 核销基础信息
    - 合同号
    - 申请核销本金/利息/费用/罚息
    - 总核销金额
    - 当前结清金额
    - CMS 核销时间
    - CMS / WCS package 金额
    - 核销后不再追偿标识
    - 申请/审批时间
    - 逾期利率
    - 核销状态文案
    - WCS / CMS 备注
    - 诉讼费
    - 核销后拖车费
    - 最大金额
  - 还款记录
    - 还款金额
    - 抵扣包本金 / 包利息 / 核销利息
    - 还款人 / 入账时间 / 入账人
    - 入账状态
    - 冲回人 / 冲回时间 / 冲回状态
    - 汇总行
    - 冲回记录高亮
  - 利息测算历史
    - packagePrincipal
    - packageInterest
    - packageCharge
    - wcsInterest
    - wcsDate
- 旧行为结论
  - 纯只读 tab
  - 无查询表单
  - 无分页
  - 无导出/下载
  - 无 Ajax
  - 无新增/编辑/删除按钮

## 明确排除的旧功能

- `repayAddAwf.jsp?objectName=RepayEntryWriteOff&objectEvent=PreAdd`
  - 该弹窗由页面内 `goPage(caseId)` 指向，但当前 JSP 没有可见按钮触发，不属于本次 tab 的显式功能范围
- `actRepayAndBreakList()`
  - 属于核销/减免流水处理页，不是当前 tab 入口逻辑
- `actGoback()`
  - 属于冲回处理动作，不是当前 tab 入口逻辑

## 国际化

- `tab_WriteOffRepmentInfo -> 核销还款信息 -> write off repment`
- `WriteOffBasicInfo -> 核销基础信息 -> Write-off basic info`
- `repaymentRecord -> 还款记录 -> repayment record`
- `repaymentAmt -> 还款金额 -> repayment amount`
- `repaymentPerson -> 还款人 -> repay person`
- `entryTime -> 入账时间 -> entry time`
- `entryPerson -> 入账人 -> entry person`
- `postedFlag -> 入账状态 -> posted flag`
- `gobackUser -> 冲回人 -> goback user`
- `gobackTime -> 冲回时间 -> goback time`
- `gobackStatus -> 冲回状态 -> goback status`
- `InterestCalculaView -> 利息测算历史 -> interest calculate view`
- `CMSWriteoffTime -> CMS核销时间 -> cms writeoff time`
- `WCSwfApproveDemo -> WCS核销审批备注 -> wcs writeoff approve memo`
- `CMSWriteOffMemo -> CMS核销备注 -> cms writeoff memo`
- `AfterWFRepossessionFees -> 核销后拖车费 -> repossession fee after writeoff`

## 新实现

- 前端
  - registry: `wcs_frontend/src/features/tab-page/registry.tsx`
  - 组件: `wcs_frontend/src/features/tab-page/writeoffRepayment/index.tsx`
  - API: `wcs_frontend/src/features/tab-page/writeoffRepayment/api.ts`
  - types: `wcs_frontend/src/features/tab-page/writeoffRepayment/types.ts`
  - 渲染方式: 本地 React 描述块 + 2 张只读表格，不再走 legacy iframe
- 后端
  - Controller: `WriteoffRepaymentTabController`
  - Service: `WriteoffRepaymentTabService`
  - DTO: `WriteoffRepaymentTabDto`
  - API: `GET /wcs/case-manager/collection-tasks/tabs/writeoff-repayment`

## 数据库依赖与访问方式

- 主表
  - `BD_WRITEOFFS`
- 还款与明细
  - `BD_REPAY_ENTRY`
  - `BD_REPAY_ENTRY_DETAIL`
  - `BD_WRITEOFFS_HIS`
- 利率
  - `FINANCIAL_AGREEMENT`
- 诉讼费
  - `PM_LITIGA_FEE`
- 利息测算历史
  - `BD_INTEREST`
- 数据访问决策
  - `WriteoffsRepository` 负责主核销记录
  - `RepayEntryWriteOffRepository`、`RepayEntryDetailRepository`、`WriteoffsHisRepository` 负责只读聚合
  - `InterestRepository` 负责利息测算历史
  - `LitigaFeeRepository` 负责诉讼费累加
  - `NamedParameterJdbcTemplate` 仅保留利率查询

## 问题与结论

- 旧 JSP 只真实依赖 `caseId`，不依赖 `taskId`
- 旧 `actViewWriteoffinfo()` 对 `BD_WRITEOFFS` 未显式排序；新实现固定按 `approvedDate desc` 取单案最新核销主记录
- `totalWriteOffAmt` 由旧页面显示字段承接，新实现按申请本金/利息/费用/罚息求和
- `maxAmount` 按旧逻辑承接：
  - `applyPricipal + limitInterest - sum(repaymentAmt)`
  - 小于 0 时归零
- 查不到核销主记录时，新接口返回空基础信息与空还款记录，但保留按 `caseId` 可查到的利息历史

## 验证清单

- 后端
  - `WriteoffRepaymentTabServiceTest`
  - `WriteoffRepaymentTabControllerTest`
- 前端
  - `tab_WriteOffRepmentInfo` 命中 registry 后不再显示 placeholder
  - `caseId` 存在时展示 3 个区块
  - 无 `caseId` 时展示空态提示
  - 冲回行高亮
  - 汇总行金额正确
  - 右键刷新页签后重新请求接口
