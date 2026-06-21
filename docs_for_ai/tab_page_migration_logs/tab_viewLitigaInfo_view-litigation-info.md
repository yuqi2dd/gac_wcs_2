# `tab_viewLitigaInfo` 查看诉讼信息 -> `/case-manager/collection-tasks/tabs/view-litigation-info`

## Tab 信息

- `TAB_PAGE_CODE`: `tab_viewLitigaInfo`
- 中文名称: `查看诉讼信息`
- 英文名称: `viewlitigaInfo`
- 脚本说明: `查看诉讼信息TAB页`
- 旧 URL: `collection/lawsuit/viewcase.jsp?objectName=LitigaDetail&objectEvent=ViewCase`
- 新 route: `/case-manager/collection-tasks/tabs/view-litigation-info`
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
  - `isCaseView`
  - `yy`
- 本 tab 实际消费参数
  - `caseId`
- 本次不调整 `CT_TAB_PAGE_LINK`，继续沿用既有页签配置与排序

## Legacy 证据

- JSP: `WCS/war/collection/lawsuit/viewcase.jsp`
- `objectName`: `LitigaDetail`
- `objectEvent`: `ViewCase`
- WebAction: `WCS/src/net/atos/wcs/litiga/web/LitigaDetailWebAction.java#actViewCase`

## JSP 功能盘点

- 顶部客户基础信息
  - 客户名称、合同号、诉讼编号、客户证件号、共同借款人、诉讼阶段
  - 内部合同号、共同借款人证件号、担保人、担保人证件号
  - 省份、区域、车牌号、委外日期、委外事项、客户房产信息
  - 合同/车辆证书/转账凭证是否齐备
- 只读区块
  - 债权主张
  - 仲裁/一审信息
  - 二审信息
  - 再审信息
  - 裁决结果
  - 财产保全相关信息
  - 执行相关信息
  - 还款情况
  - 经办人员信息
- 只读明细表
  - 费用列表
  - 拍卖评估机构信息
  - 法院相关信息
- 页面行为
  - 纯只读展示
  - 无保存
  - 无关闭案件
  - 无导出
  - 无新增/编辑/删除费用、评估机构、法院

## 国际化与代码值映射

- 关键字段标题按旧 JSP 和 `workbench_strings_zh/en.properties` 对照落中文展示
- 关键 key
  - `lawsuit.lawinfo -> 诉讼信息 -> lawsuit info`
  - `custBasicInfo -> 客户基本信息`
  - `lawsuit.advocate -> 债权主张`
  - `lawsuit.arbitrationFst -> 仲裁/一审信息`
  - `lawsuit.arbitrationSec -> 二审信息`
  - `lawsuit.arbitrationRetrial -> 再审信息`
  - `lawsuit.arbitramentResult -> 裁决结果`
  - `lawsuit.propertyProtect -> 财产保全相关信息`
  - `lawsuit.caseExecute -> 执行相关信息`
  - `lawsuit.paymentStatus -> 还款情况`
  - `lawsuit.operatorInfo -> 经办人员信息`
  - `memo -> 备注`
  - `EnterUser -> 录入人`
  - `EnterDate -> 录入时间`
- 本次在后端固定只读映射
  - `lawStep`
  - `outsourcingEvent`
  - `feeType`
  - `agencyProperty`
  - `courtType`
  - `Y/N -> 是/否`
  - `propertyProtectType: 1/2 -> 诉前保全/诉中保全`

## 新实现

### 前端

- registry: `wcs_frontend/src/features/tab-page/registry.tsx`
- 组件: `wcs_frontend/src/features/tab-page/viewLitigationInfo/index.tsx`
- API: `wcs_frontend/src/features/tab-page/viewLitigationInfo/api.ts`
- types: `wcs_frontend/src/features/tab-page/viewLitigationInfo/types.ts`
- 呈现方式
  - React 本地 tab 组件
  - 缺少 `caseId` 时显示明确 empty state
  - 命中 `tab_viewLitigaInfo` 后不再显示 placeholder

### 后端

- Controller: `ViewLitigationInfoTabController`
- Service: `ViewLitigationInfoTabService`
- DTO: `ViewLitigationInfoTabDto`
- API: `GET /wcs/case-manager/collection-tasks/tabs/view-litigation-info?caseId=...`

## 数据访问决策

- JPA
  - `CaseSumNewRepository`
  - `LitigaDetailRepository`
  - `LitigaFeeRepository`
  - `LitigaEstimateRepository`
  - `LitigaCourtRepository`
- `NamedParameterJdbcTemplate`
  - 客户姓名/证件号
  - 共同借款人、担保人
  - 委外日期
  - 客户房产信息
  - 区域名称
- 原因
  - 诉讼主表和 3 个明细表已有稳定实体，适合直接走 JPA
  - 补充展示字段来自旧 SQL 投影，保留 `actViewCase` 口径更稳妥

## Deferred

- 明确不在本轮迁移
  - `tab_litigaInfo` 可编辑态 `lawcase.jsp`
  - `SaveLawCase`
  - `Add/Edit/RemoveFee`
  - `Add/Edit/RemoveEstimate`
  - `Add/Edit/RemoveCourt`
  - `closeCaseApply`
  - `exportDoc`

## 验证清单

- 后端
  - `ViewLitigationInfoTabServiceTest`
  - `ViewLitigationInfoTabControllerTest`
  - 验证有诉讼主记录时区块和明细表能返回
  - 验证无诉讼主记录时仍能返回基础区块和空明细
- 前端
  - `tab_viewLitigaInfo` 命中 registry 后不再显示 placeholder
  - `detail.caseId` 存在时正常加载
  - 缺少 `caseId` 时显示 empty state
  - 只读区块和 3 个表格渲染完整
