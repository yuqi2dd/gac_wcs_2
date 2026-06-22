# `tab_WriteOffRepmentInfo` 核销后还款 -> `/case-manager/tabs/writeoff-repayment`

## Tab 信息

- `TAB_PAGE_CODE`: `tab_WriteOffRepmentInfo`
- `TAB_PAGE_NAME`: `核销后还款`
- `TAB_PAGE_NAME_EN`: `WriteOffRepmentInfo`
- 脚本说明: `核销后还款TAB页`
- 旧 URL: `base/writeoff/viewWriteoffInfoWithRepay.jsp?objectName=Case&objectEvent=ViewWriteoffinfo`
- 新 route: `/case-manager/tabs/writeoff-repayment`
- SQL 状态: `db_script/update_tab_page.sql` 已配置 `CT_TAB_PAGE_NEW.TAB_PAGE_URL`

## 可见性与入口

- `CT_TAB_PAGE_LINK`：未调整 link 关系，复用旧 `TAB_PAGE_CODE` 与排序
- 旧调用入口：`caseview.jsp` / `taskview.jsp`
- 本 tab 实际消费参数：**仅 `caseId`**

## Legacy 盘点

- JSP: `WCS/war/base/writeoff/viewWriteoffInfoWithRepay.jsp`
- WebAction: `CaseWebAction.actViewWriteoffinfo()`
- 三大区块：核销基础信息、还款记录（含冲回高亮与合计行）、利息测算历史
- 纯只读，无查询/分页/导出/写操作

## 明确排除

- `repayAddAwf.jsp` 新增还款弹窗（旧 JSP 无可见入口）
- `actGoback()` 冲回写操作
- SME 专用 JSP 变体

## 新实现

### 前端（infoRepair 风格：index + hook + panel）

- registry: `wcs_frontend/src/features/tab-page/registry.tsx` → `tab_WriteOffRepmentInfo`
- `writeoffRepayment/index.tsx` — Empty / Skeleton / 组装 Panel
- `writeoffRepayment/useWriteoffRepaymentTab.ts` — 数据加载
- `writeoffRepayment/WriteoffRepaymentPanel.tsx` — 三区块视图
- `writeoffRepayment/api.ts` + `types.ts`
- 样式：`TabPageSection` + `useTabPageStyles` + `FieldGrid` + `formatAmountValue`

### 后端

- 包路径: `com.worldline.wcs.web.tabpage.writeoffrepayment`
- `WriteoffRepaymentTabController` / `WriteoffRepaymentTabService` / `WriteoffRepaymentTabDto`
- API: `GET /case-manager/tabs/writeoff-repayment?caseId={caseId}`
- 错误码: `WRITEOFF_REPAYMENT_BAD_REQUEST`

## 数据库依赖与访问方式

| 表 | 用途 | 访问 |
|---|---|---|
| `BD_WRITEOFFS` | 核销主记录 | JPA `WriteoffsRepository` |
| `BD_REPAY_ENTRY` | 还款记录 | JPA `RepayEntryWriteOffRepository` |
| `BD_REPAY_ENTRY_DETAIL` | 抵扣明细 | JPA `RepayEntryDetailRepository` |
| `BD_WRITEOFFS_HIS` | 冲回历史 | JPA `WriteoffsHisRepository` |
| `BD_INTEREST` | 利息测算历史 | JPA `InterestRepository` |
| `PM_LITIGA_FEE` | 诉讼费 | JPA `LitigaFeeRepository` |
| `FINANCIAL_AGREEMENT` | 逾期利率 | JDBC `NamedParameterJdbcTemplate` |

## 业务口径

- 核销主记录：按 `approvedDate desc` 取最新（旧系统无排序取第一条）
- `currentSettlementAmt = packagePrincipal + packageInterest + wcsInterest`
- `totalWriteoffAmt = applyPricipal + applyInterest + applyCharge + applyPenalty`
- `maxAmount = max(0, applyPricipal + limitInterest - sum(repaymentAmt))`
- 冲回高亮：`WriteoffsHis.status == "Y"`
- 无核销主记录时返回空基础信息与空还款列表，仍返回利息历史

## 验证清单

- 后端: `WriteoffRepaymentTabServiceTest`
- 前端: `npx biome check src/features/tab-page/writeoffRepayment`
- 冒烟: 缺参 Empty、首屏 Skeleton、冲回行高亮、合计行、Tab 右键刷新
