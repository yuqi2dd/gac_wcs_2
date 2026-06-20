# `tab_CaseFlag` 案件标识 -> `/case-manager/collection-tasks/tabs/case-flag`

## Tab 信息

- `TAB_PAGE_CODE`: `tab_CaseFlag`
- 中文名: `案件标识`
- 英文名: `CaseFlag`
- 脚本说明: `案件标识TAB页`
- 旧 URL: `base/caseinfo/viewCaseFlag.jsp?objectName=FlagMaintain&objectEvent=ViewFlag`
- 新 route: `/case-manager/collection-tasks/tabs/case-flag`
- SQL 状态: 已在 `db_script/update_tab_page.sql` 追加 `CT_TAB_PAGE_NEW.TAB_PAGE_URL` 更新语句

## 可见性与入口

- 旧调用入口
  - `WCS/war/base/task/taskview.jsp`
  - `WCS/war/base/task/stat/caseview.jsp`
  - `WCS/war/collection/agent/cs/caseview.jsp`
  - `WCS/war/base/collectionCaseQuery/caseview.jsp`
  - `WCS/war/base/SMECaseQuery/caseview.jsp`
- 运行时附加参数
  - `taskId`
  - `caseId`
  - `taskTypeId`
  - `contractNo`
  - `fromPage`
  - `yy`
- 本 tab 实际消费参数
  - 仅消费 `caseId`
- `CT_TAB_PAGE_LINK`
  - 本次不调整 link 配置，仅承接既有 `TAB_PAGE_CODE = tab_CaseFlag`

## Legacy 证据

- JSP: `WCS/war/base/caseinfo/viewCaseFlag.jsp`
- `objectName`: `FlagMaintain`
- `objectEvent`: `ViewFlag`
- WebAction: `WCS/src/net/atos/wcs/caseflag/web/FlagMaintainWebAction.java#actViewFlag`

## JSP 功能盘点

- 地址类标识
  - `家庭地址`
    - `当事人`
    - `共同借款人`
    - `担保人`
  - `单位地址`
    - `当事人`
    - `共同借款人`
    - `担保人`
- 案件标识
  - `欺诈标识`
  - `敏感客户群标识`
  - `代购人情况标识`
  - `实地催收情况标识`
  - `车辆情况标识`
  - `催收员定位`
  - `停催标识`
  - `是否已签署变更管辖权协议`
  - `核销后不再追偿标识`
  - `手工风险标识`
  - `是否已失联`
  - `诉讼标识`
- 单独展示
  - `免抵押标识`
- 页面行为
  - 纯只读展示
  - 无查询表单
  - 无分页
  - 无导出
  - 无弹窗
  - 无 Ajax
  - 无保存

## i18n 对照与展示规则

- `地址类标识 -> 地址类标识 -> Address Flags`
- `家庭地址 -> 家庭地址 -> Home Address`
- `单位地址 -> 单位地址 -> Unit Address`
- `当事人 -> 当事人 -> Party`
- `共同借款人 -> 共同借款人 -> Coborrower`
- `担保人 -> 担保人 -> Guarantor`
- `案件标识 -> 案件标识 -> Case Flag`
- `欺诈标识 -> 欺诈标识 -> Fraud Flag`
- `敏感客户群标识 -> 敏感客户群标识 -> Sensitive Client Group Flag`
- `代购人情况标识 -> 代购人情况标识 -> Straw Buyer Situation Flag`
- `实地催收情况标识 -> 实地催收情况标识 -> Field Collection Situation Flag`
- `车辆情况标识 -> 车辆情况标识 -> Vehicle Situation Flag`
- `催收员定位 -> 催收员定位 -> Collector GPS`
- `停催标识 -> 停催标识 -> Collection Pause Flag`
- `是否已签署变更管辖权协议 -> 是否已签署变更管辖权协议 -> Signed Jurisdiction Change Agreement`
- `核销后不再追偿标识 -> 核销后不再追偿标识 -> No Further Recovery After Write-off Flag`
- `手工风险标识 -> 手工风险标识 -> Manual Risk Flag`
- `是否已失联 -> 是否已失联 -> Lost Contact Flag`
- `诉讼标识 -> 诉讼标识 -> Litigation Flag`
- `免抵押标识 -> 免抵押标识 -> Mortgage Exemption Flag`

展示规则：

- 普通空值显示 `无`
- `litigaFlag = W` 显示 `等待回传`
- `litigaFlag = Y` 显示 `Y`
- `litigaFlag = N` 或空值显示空白
- `mortageFlag = Y` 保持旧页红底高亮

## 新实现

### 前端

- registry: `wcs_frontend/src/features/tab-page/registry.tsx`
- 组件: `wcs_frontend/src/features/tab-page/caseFlag/index.tsx`
- API: `wcs_frontend/src/features/tab-page/caseFlag/api.ts`
- types: `wcs_frontend/src/features/tab-page/caseFlag/types.ts`

### 后端

- Controller: `CaseFlagTabController`
- Service: `CaseFlagTabService`
- DTO: `CaseFlagTabDto`
- API: `GET /wcs/case-manager/collection-tasks/tabs/case-flag`

## 数据访问决策

- `CaseFlagRepository`
  - 按 `caseId` 查询 `BD_CASE_FLAG`
- `CaseSumNewRepository`
  - 按 `caseId` 查询 `CM_CASE_SUM`
- `ClientGroupCodeRepository`
  - `clientGroupCode -> clientGroupName`
- `FraudFlagRepository`
  - `fraudCode` 拆分后批量查 `CT_FRAUD`
- `WriteoffsRepository`
  - 读取核销记录上的 `NCA_WRITEOFF_FLAG`
- `NamedParameterJdbcTemplate`
  - 集中只读查询 `CT_COLLECTION_FLAG(flag_id, flag_desc)`
  - 原因：当前无现成 JPA 实体，且只是旧字典表 ID->名称映射

## Deferred

- `FlagMaintain` 维护弹窗
  - `base/task/flagmaintain.jsp?objectEvent=PreSetFlag`
- `SetFlag` 写入逻辑
  - `BD_CASE_FLAG`
  - `CM_CASE_SUM`
  - `BD_WRITEOFFS`
  - `TaskHelper.reAssignPosition`
  - `updateOdLBFlag` 及诉讼中间表写入

## 验证清单

- 后端
  - `CaseFlagTabServiceTest`
  - `CaseFlagTabControllerTest`
- 前端
  - `tab_CaseFlag` 命中 registry 后不再显示 placeholder
  - `detail.caseId` 存在时正常加载
  - 空值显示 `无`
  - `litigaFlag = W/Y/N` 展示正确
  - `mortageFlag = Y` 红底高亮生效
