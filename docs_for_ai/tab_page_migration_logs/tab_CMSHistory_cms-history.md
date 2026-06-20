# `tab_CMSHistory` CMS历史 -> `/case-manager/collection-tasks/tabs/cms-history`

## 页签信息

- `TAB_PAGE_CODE`: `tab_CMSHistory`
- 中文名: `CMS历史`
- 英文名: `CMSHistory`
- 脚本说明: `CMS历史TAB页`
- 旧 URL: `base/cmshistory/cmshistory.jsp?objectName=CMSHisQuery&objectEvent=ViewCMSHis`
- 新 route: `/case-manager/collection-tasks/tabs/cms-history`
- SQL 状态: `db_script/update_tab_page.sql` 已追加 `CT_TAB_PAGE_NEW.TAB_PAGE_URL` 更新语句

## 可见范围与入口

- 旧调用点
  - `WCS/war/base/task/taskview.jsp`
  - `WCS/war/base/collectionCaseQuery/caseview.jsp`
  - `WCS/war/base/SMECaseQuery/caseview.jsp`
  - `WCS/war/collection/agent/cs/caseview.jsp`
  - `WCS/war/base/task/stat/caseview.jsp`
- 主入口运行时参数
  - caller 统一附加 `taskId / caseId / taskTypeId / contractNo`
  - `CMSHisQueryWebAction.actViewCMSHis` 实际只消费 `caseId`
  - 入口内部通过 `CM_CASE_SUM` 反查 `contractId / contractNo`
- 子页参数分类
  - `contractId`: `collectionFollowInfo`、`transDetailInfo`、`respossInfo`、`respossAgentInfo`、`feildHisInfo`、`lithearhis`、`lithearDetailhis`、`listCMSMemo`
  - `contractNo`: `agentReceivable`、`agentResposs`、`disposalVehicleType`、`disposalVehicleDetail`、`litHisRecordDetail`
- `CT_TAB_PAGE_LINK`
  - 本次不调整 link 关系
  - 仅承接既有 `TAB_PAGE_CODE`，保留排序和显隐规则

## Legacy 证据与对象映射

- 主入口 JSP: `WCS/war/base/cmshistory/cmshistory.jsp`
- 主入口 WebAction: `WCS/src/net/atos/wcs/cmshistory/CMSHisQueryWebAction.java#actViewCMSHis`
- `objectName/objectEvent`
  - `CMSHisQuery / ViewCMSHis`
  - `CollectionFollowInfoQuery / ViewCollectionFollowInfo`
  - `TransDetailInfoQuery / ViewTransDetailInfo`
  - `RespossInfoQuery / ViewRespossInfo`
  - `RespossAgentInfoQuery / ViewRespossAgentInfo`
  - `FeildHisInfoDetailQuery / ViewFeildHisInfo`
  - `CMSHisQuery / ViewCMSLitHis`
  - `CMSLitDetailHisQuery / ViewCMSDetailLitHis`
  - `CMSAgentReceivableQuery / ViewAgentReceivable`
  - `CMSAgentRespossessQuery / ViewAgentResposs`
  - `DisposalVehicleTypeDataQuery / ViewDisposalVehicleType`
  - `DisposalVehicleDetailQuery / ViewDisposalVehicleDetail`
  - `LitHisRecordDetailQuery / ViewLitHisRecordDetail`
  - `CMSHisQuery / ViewLitCMSMemo`

## JSP 功能盘点

- 主页行为
  - 单个 `CMS历史` tab 内顺序堆叠 13 个 iframe 区块
  - 无编辑按钮、无导出、无二次动作
  - 3 个 `blank` iframe 为纯空白占位，不迁移
- 迁移区块
  - `collectionFollowInfo`: 催收历史明细
  - `transDetailInfo`: 罚息减免明细
  - `respossInfo`: 收车信息
  - `respossAgentInfo`: 放车信息
  - `feildHisInfo`: 实地历史信息
  - `lithearhis`: 诉讼开庭历史
  - `lithearDetailhis`: 诉讼案件明细历史
  - `agentReceivable`: 外包收款历史
  - `agentResposs`: 外包收车历史
  - `disposalVehicleType`: 处置车辆分类
  - `disposalVehicleDetail`: 处置车辆明细
  - `litHisRecordDetail`: 诉讼历史记录
  - `listCMSMemo`: CMS memo 历史

## 新实现映射

### 前端

- registry: `wcs_frontend/src/features/tab-page/registry.tsx`
- 组件: `wcs_frontend/src/features/tab-page/cmsHistory/index.tsx`
- API: `wcs_frontend/src/features/tab-page/cmsHistory/api.ts`
- types: `wcs_frontend/src/features/tab-page/cmsHistory/types.ts`
- 承接方式
  - 单 tab 下多个 section/card
  - 每个 legacy iframe 对应一个只读表格区块
  - 缺少 `contractId` 或 `contractNo` 时仅该区块显示 unavailable 提示

### 后端

- Controller: `CmsHistoryTabController`
- Service: `CmsHistoryTabService`
- DTO: `CmsHistoryTabDto`
- API: `GET /case-manager/collection-tasks/tabs/cms-history`
- 参数策略
  - `caseId` 必传
  - `contractId / contractNo` 可选透传
  - 服务层默认通过 `CM_CASE_SUM` 兜底派生

## 数据依赖与访问策略

- 入口派生
  - `CM_CASE_SUM`
  - 访问方式: 复用 `CaseSumNewRepository`
- `contractId` 区块
  - `COLLECTION_FOLLOWUP_DETAIL + COLLECTION_RESULT_CODE`
  - `TRANSACTION_DETAIL`
  - `REPOSSESSION`
  - `CONTRACT_REPOSSESSION_AGENT + BP_MAIN + BP_ROLE_CODE`
  - `COLLECTION_FEILD_VISIT + BP_MAIN + BP_ROLE_CODE`
  - `LITIGATION_HEARING_DETAIL + LITIGATED_CONTRACT_SECTION`
  - `LITIGATION_DETAIL + LITIGATED_CONTRACT_SECTION`
  - `DIARY_MANAGER + CONTRACT_DIARY`
- `contractNo` 区块
  - `BD_OUTSOURCING_RECEIVABLE`
  - `BD_OUTSOURCING_REPOSSESSION`
  - `BD_DISPOSAL_ASSET_TYPE`
  - `BD_DISPOSAL_ASSET_DETAIL`
  - `BD_LIT_HIS`
- 访问决策
  - 统一使用 `NamedParameterJdbcTemplate` 承接 legacy 只读 SQL
  - 原因: 查询形态分散、旧列名密集、直译 SQL 可读性和校验成本更低

## 国际化对照

- `tab_CMSHistory -> CMS历史信息 -> CMS history`
- `CMSHisnfo -> CMS历史信息 -> CMS history information`
- `CollectionFollowInfo -> 催收历史明细表 -> Collection follow information`
- `transDetailInfo -> 罚息减免明细表 -> Penalty wavie off detail information`
- `respossInfo -> 收车信息表 -> Reposs information table`
- `respossAgentInfo -> 放车信息表 -> Replace information table`
- `feildHisInfo -> 实地历史信息表 -> Field collection history detail table`
- `litHearInfo -> 案件诉讼开庭信息表 -> Litigation case session information table`
- `CMSMemo -> CMS备注 -> CMS memo`

## Deferred / 问题记录

- `cmshistory.jsp` 中 3 个 `blank` iframe 为无业务空白占位，本次不迁移
- 旧 `disposalVehicleType / disposalVehicleDetail` caller 传的是 `contractNo`，但 legacy SQL 过滤列名为 `CONTRACT_ID`
  - 新实现优先沿用旧传参语义
  - 同时允许服务层在缺值时回退到 `contractId`
- `listCMSMemo.jsp` 旧页最终只显示备注正文，`INSERTED_BY / EXECUTION_DTE` 被注释隐藏
  - 新页保留这两个字段，便于定位历史来源

## 验证清单

- 后端
  - 编译 `wcs_backend/wcs_web`
  - 验证 `GET /case-manager/collection-tasks/tabs/cms-history?caseId=...`
  - 验证 `caseId` 无效时返回业务错误
  - 验证缺少 `contractId / contractNo` 时由 `CM_CASE_SUM` 自动派生
- 前端
  - `npm run build`
  - 任务详情页打开 `tab_CMSHistory` 不再出现 placeholder
  - 13 个区块按旧页顺序渲染
  - 缺参区块显示 warning，不影响其余区块
