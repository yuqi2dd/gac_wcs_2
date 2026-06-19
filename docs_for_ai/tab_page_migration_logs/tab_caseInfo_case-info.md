# tab_caseInfo 案件信息

## Tab 信息

- `TAB_PAGE_CODE`: `tab_caseInfo`
- 中文名称: `案件信息`
- 英文名称: `caseInfo`
- 旧 URL: `base/caseinfo/ViewCollectionInfo.jsp?objectName=Case&objectEvent=ViewCaseInfo`
- 新承载: 任务详情页动态 tab registry `tab_caseInfo -> CaseInfoTab`
- 新 API: `GET /wcs/case-manager/collection-tasks/tabs/case-info`
- SQL 状态: `db_script/update_tab_page.sql` 已更新 `CT_TAB_PAGE_NEW.TAB_PAGE_URL`

## 旧系统证据

- JSP: `WCS/war/base/caseinfo/ViewCollectionInfo.jsp`
- WebAction: `WCS/src/net/atos/wcs/task/web/CaseWebAction.java`
- 方法: `actViewCaseInfo`
- 运行参数:
  - `caseId`: 必需，加载 `CM_CASE_SUM`
  - `taskId`: 可选，并行任务列表排除当前任务
  - `taskTypeId`: 可选，加载话术模板
  - `isCaseView`: 旧查询页标记，新系统本次不需要

## 功能盘点

- 已迁移展示:
  - 顶部合同号、申请号、产品、联合贷、外包/VPS 等汇总信息
  - 客户联系信息，保留 CMS/WCS 电话与地址来源合并逻辑
  - 客户信息，包含证件、职业、单位、五级分类
  - 其他联系电话
  - 逾期信息与核销状态金额展示口径
  - 代购信息
  - 合同信息
  - 资产信息
  - 银行账号
  - 并行任务
  - 话术模板
- 已识别但暂缓:
  - `viewRelatedContract`: 旧弹窗 `relatedContractList.jsp` 未迁移，前端显示禁用动作
  - `makeSoftPhone`: 呼叫中心控件未迁移，前端显示禁用动作
  - `viewPbcReport`: PBC/CBIS 弹窗未迁移，前端显示禁用动作
  - `viewTBox`: 旧 `process.jsp?objectEvent=ViewTBox` 未迁移，前端显示禁用动作
  - `saveTelMemo`: 电话备注保存接口本次未开放写入，避免在案件信息展示迁移中引入未验证写操作

## 国际化字段

字段标题以 `docs_for_ai/skills/wcs-tab-page-migration/references/workbench_strings_zh.properties` 为准，前端使用中文 key 走 `t(label)`。

- `CustContactInfo` -> 客户联系信息
- `contractNo` -> 合同号
- `ApplicationNo.` -> 申请号
- `Role` -> 角色
- `customerName` -> 客户姓名
- `Gender` -> 性别
- `ContactType` -> 联系方式
- `Contactinfo` -> 联系信息
- `tab_customerInfo` -> 客户信息
- `IDType` -> 证件类型
- `IDNo.` -> 证件号码
- `OCCUPATION` -> 职业
- `Unit` -> 单位
- `FiveLevel` -> 五级分类
- `Other` / `ContactPhone` -> 其他联系电话
- `OverdueDate` / `OverdueDd` / `TotalODAmt` 等 -> 逾期信息字段
- `StrawBuyerFlag` / `StrawBuyerName` -> 代购信息字段
- `GacContract.liveSts` / `financialProductNme` / `CaseSum.stateNme` / `CaseSum.cityNme` -> 合同信息字段
- `AssetStyle` / `VinNbr` / `VehicleRegistNbr` / `CollectionPart` / `repossDate` -> 资产信息字段

## 新实现

- 前端:
  - `wcs_frontend/src/features/tab-page/caseInfo/index.tsx`
  - `wcs_frontend/src/features/tab-page/caseInfo/api.ts`
  - `wcs_frontend/src/features/tab-page/caseInfo/types.ts`
- 后端:
  - `CaseInfoTabController`
  - `CaseInfoTabService`
  - `CaseInfoTabDto`
- DTO 按页面区块组织，不直接暴露数据库字段。

## 数据访问决策

- JPA:
  - `CaseSumNewRepository.findById`
  - `GacContractRepository.findById`
  - `ContractSumRepository.findFirstByContractId`
  - `StrawBuyerRepository.findFirstByCaseId`
  - `RepossEntryRepository.findFirstByCaseId`
- Native/JdbcTemplate:
  - 联系电话/地址保留旧 `BD_CMS_CUSTOMER_*` 与 `BD_WCS_CUSTOMER_*` 的 `UNION ALL`、验证状态过滤和排序
  - 客户基本信息保留旧多表关联与 CBIS 证件类型映射
  - 逾期金额按旧 `CaseWebAction.actViewCaseInfo` / `TaskHelper` 口径：
    `ODChargeAmt` 展示 `odCollFeeAmt`，`unallocatedAmt` 取 `RECEIVABLE_PAID` 状态过滤聚合，
    `preInterest` 取 `RENTAL_AMORTIZATION_SCHEDULE` 并按 `SM_CUTOVER.CURR_DATE` 与付款日切换期数，
    `ETAmt = eTCharge + preInterest + totalOdAmt + unduePrincipalAmt - unallocatedAmt`，
    诉讼费聚合 `PM_LITIGA_FEE` 的 `F1/F2/F10/F13`。
  - 并行任务保留 `TH_RU_TASK` 排除当前 `taskId` 的逻辑
  - 银行账号、话术模板、VPS、外包标识、欺诈名称等为只读投影查询
- 原因: 上述查询跨旧表、视图和 Oracle 函数，直接用集中参数化 SQL 更接近旧 JSP 结果，避免为了 JPA 化改变业务口径。

## 验证清单

- 后端:
  - `CaseInfoTabServiceTest`
  - `CaseInfoTabControllerTest`
  - `/Users/yuqi/software/apache-maven-3.9.16/bin/mvn -pl wcs_web -am -Dtest=CaseInfoTabServiceTest,CaseInfoTabControllerTest -Dsurefire.failIfNoSpecifiedTests=false test`
- 前端:
  - `npm run tsc`
  - `npm run build`
  - 任务详情页加载 `tab_caseInfo`，字段区块按旧 JSP 顺序展示

## 残余风险

- 本次仅迁移案件信息 Tab 的只读展示；ET/还款等专项业务动作仍需在对应功能迁移时继续抽成可复用服务。
- 外部弹窗和呼叫中心能力未迁移，已作为禁用动作显式展示。
