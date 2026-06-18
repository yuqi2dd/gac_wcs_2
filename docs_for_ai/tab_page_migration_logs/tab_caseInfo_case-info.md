# tab_caseInfo 案件信息 Tab 迁移日志

## Tab 信息

- TAB_PAGE_CODE: `tab_caseInfo`
- TAB_PAGE_NAME: 案件信息
- TAB_PAGE_NAME_EN: caseInfo
- TAB_PAGE_SCRIPT: 案件信息TAB页
- 旧 URL: `base/caseinfo/ViewCollectionInfo.jsp?objectName=Case&objectEvent=ViewCaseInfo`
- 新路由: `/tab-page/case-info`
- SQL: 已追加到 `db_script/update_tab_page.sql`

## 旧地址解析

- JSP: `WCS/war/base/caseinfo/ViewCollectionInfo.jsp`
- objectName: `Case`
- objectEvent: `ViewCaseInfo`
- Spring bean: `CaseWebAction` -> `net.atos.wcs.task.web.CaseWebAction`
- 后端方法: `actViewCaseInfo()`
- 备注保存: `objectEvent=SaveTelMemo` -> `actSaveTelMemo()`

## 调用方参数

- `WCS/war/base/task/taskview.jsp`: 追加 `taskId`、`caseId`、`taskTypeId`、`contractNo`、`fromPage=taskview`。
- `WCS/war/collection/agent/cs/caseview.jsp`: 追加 `taskId`、`caseId`、`taskTypeId`、`contractNo`、`fromPage=caseview`。
- `WCS/war/base/collectionCaseQuery/caseview.jsp`: 追加 `isCaseView=Y`，用于隐藏并行任务。
- 本次新系统入参不把 `taskId` 写入路由；Tab 自身从任务详情 DTO 派生 `caseId`、`taskId`、`taskCategoryId`、`contractNo`。

## JSP 功能盘点

- 已迁移展示区块: 案件概要、客户联系方式、客户信息、逾期/财务信息、合同信息、车辆/资产信息、经销商信息、案件标识、付款账户、虚拟账户、并行任务、催收话术。
- 已迁移动作: 电话备注保存，沿用 `BD_TELNBR_MEMO` 的 contractId + telNbr 维度，保留 20 字节校验。
- 已迁移动作: 虚拟账户改为按钮触发查询，避免加载详情时直接调用外部查询。
- 敏感字段: 姓名、证件号、电话、地址、账号在前端默认脱敏，用户可按字段展开查看。

## 新实现

- 前端组件: `wcs_frontend/src/features/tab-page/caseInfo/index.tsx`
- 前端 API: `wcs_frontend/src/features/tab-page/caseInfo/api.ts`
- 前端 registry: `wcs_frontend/src/features/tab-page/registry.tsx`
- 任务详情接入: `wcs_frontend/src/features/case-manager/collection-tasks/detail.tsx`
- 后端 Controller: `com.worldline.wcs.web.tabpage.caseinfo.CaseInfoController`
- 后端 Service: `com.worldline.wcs.web.tabpage.caseinfo.CaseInfoService`
- 后端 DTO: `com.worldline.wcs.web.tabpage.caseinfo.CaseInfoDetailResponse`

## 数据访问说明

旧 `CaseWebAction.actViewCaseInfo()` 聚合大量旧表、多段 union、Oracle `to_char`、`decode` 语义和旧查询视图。本次使用 `NamedParameterJdbcTemplate` 集中实现 Tab 聚合查询，避免为旧库异常结构建立大量一次性 JPA 实体。

主要表/视图:

- `CM_CASE_SUM`
- `CONTRACT`
- `CUSTOMER_VIEW`
- `CONTRACT_ASSET`
- `BD_CMS_CUSTOMER_PHONE_INFO`
- `BD_WCS_CUSTOMER_PHONE_INFO`
- `BD_CMS_CUSTOMER_ADDRESS_INFO`
- `BD_WCS_CUSTOMER_ADDRESS_INFO`
- `BD_CMS_CUSTOMER_VALIDATE`
- `BD_TELNBR_MEMO`
- `CONTRACT_BP`
- `BP_ROLE`
- `BP_ROLE_CODE`
- `BP_INDIVIDUAL`
- `BP_MAIN`
- `BP_BANK`
- `BD_DEALER`
- `REPAYMENT_PLAN`
- `TH_RU_TASK`
- `TM_CONTENT_TEMPLATE`
- `TMP_TASK_AUTH`

## 延期项

- 相关合同弹窗 `QueryRelatedContract`: 依赖合同查询页，未在本 Tab 内伪造跳转。
- PBC 报告 `PbcQuery.ListQuery`: 依赖 PBC 查询模块，单独迁移后接入。
- 软电话 `microPhone`: 依赖旧父窗口/坐席插件，需新系统统一软电话能力后接入。
- TBox 外链 `ViewTBox`: 依赖旧配置和外部系统，需确认新系统配置管理后接入。
- SME 案件信息: 旧系统存在 `SMECaseWebAction`，数据模型不同，另行迁移。

## 验证清单

- [ ] 后端 `mvn -pl wcs_web -am -DskipTests compile`: 阻塞，当前仓库既有源码存在语法错误，首批错误在 `wcs_backend/wcs_web/src/main/java/com/worldline/wcs/web/auth/LoginRequest.java`、`LoginResponse.java`、`bizparameters/accounteventcode/*`、`bizparameters/agentrate/AgentInfoRepository.java` 等文件。
- [ ] 后端相关测试
- [x] 前端 `npm run tsc`
- [ ] 打开任务详情并进入 `tab_caseInfo`
- [ ] 缺少 `caseId` 时显示 warning
- [ ] 电话备注保存成功/超长失败
- [ ] 虚拟账户按钮点击后再请求
- [ ] 未迁移 Tab 仍显示提示
