# `tab_approveInquery` 审批进度 -> `/case-manager/collection-tasks/tabs/approve-progress`

## Tab 信息

- `TAB_PAGE_CODE`: `tab_approveInquery`
- 中文名: `审批进度`
- 英文名: `approveInquery`
- 脚本说明: `审批进度TAB页`
- 旧 URL: `collection/approveInquery/viewApproveInfo.jsp?objectName=ApproveInfoWebAction&objectEvent=ViewApproveInfo`
- 新 route: `/case-manager/collection-tasks/tabs/approve-progress`
- SQL 状态: `db_script/update_tab_page.sql` 已追加更新语句

## 可见范围与入口

- 旧调用点
  - `WCS/war/base/task/taskview.jsp`
  - `WCS/war/base/collectionCaseQuery/caseview.jsp`
  - `WCS/war/base/SMECaseQuery/caseview.jsp`
  - `WCS/war/collection/agent/cs/caseview.jsp`
  - `WCS/war/base/task/stat/caseview.jsp`
- 运行时参数盘点
  - 旧入口统一追加 `taskId`、`caseId`、`taskTypeId`、`contractNo`
  - 案件查看入口会额外追加 `isCaseView=Y`
  - 部分入口还会追加 `fromPage`
  - 旧 `ApproveInfoWebAction.actViewApproveInfo()` 实际只消费 `caseId`
- `CT_TAB_PAGE_LINK`
  - 仓库内未包含可静态还原的初始化数据
  - 本次继续兼容新系统已有 `CT_TAB_PAGE_LINK -> CT_TAB_PAGE_NEW` 动态解析机制
  - 不在代码中硬编码任务类型、案件类型、岗位或 SME 范围

## 旧 JSP / WebAction 证据

- JSP: `WCS/war/collection/approveInquery/viewApproveInfo.jsp`
- `objectName`: `ApproveInfoWebAction`
- `objectEvent`: `ViewApproveInfo`
- WebAction: `WCS/src/net/atos/wcs/approve/web/ApproveInfoWebAction.java#actViewApproveInfo`
- 旧查询逻辑
  - 先按 `caseId` 读取 `CaseSumNew`
  - 再查询 `WF_PROC_INST wpi` 关联 `WF_NODE_DEF wnd`
  - 旧 SQL:
    - `select * from WF_PROC_INST wpi,wf_node_def wnd where wpi.case_id=? and wpi.curr_node_def_key=wnd.node_def_key`

## JSP 功能盘点

- 页面能力
  - 只读列表展示
  - 分页
- 无以下能力
  - 无查询表单
  - 无新增/编辑/删除
  - 无导出
  - 无弹窗
  - 无 Ajax 二次操作
  - 无跳转链接
- 列展示
  - 固定首列: `borrower`
  - `WfProcInstnew.xml` 中可见列表字段:
    - `CONTRACT_NO`
    - `node_def_name_cn`
    - `APPLY_MAN`
    - `CREATE_DATE`
    - `title`
    - `status`
    - `CURRENT_USER`
    - `LAST_APPROVE_DATE`
    - `INST_RESULT`
- 特殊显示规则
  - `status`
    - `1 -> 已审批`
    - `0 -> 审核中`
    - `2 -> 自动取消`
    - 其他值原样显示
  - `INST_RESULT`
    - `1 -> 拒绝`
    - `0 -> 通过`
    - 其他值原样显示

## 国际化清单

- `approveInquery -> 审批进度查询 -> Approval Progress Query`
- `tab_approveInquery -> 审批进度查询 -> approve inquery`
- `CaseSumNew.bpMain.businessPartnerNme -> 客户名称 -> [legacy key only]`
- `CaseSum.contractNo -> 合同号 -> Contract No.`
- `Type -> 类型 -> Type`
- `applySubmitMan -> 申请提交人 -> [legacy key only]`
- `applyTime -> 申请时间 -> [legacy key only]`
- `applyContent -> 申请内容 -> [legacy key only]`
- `isApprove -> 审批状态 -> [legacy key only]`
- `Approver -> 审批人 -> Approver`
- `approvedTime -> 审批时间 -> Approved Time`
- `applyComment -> 审批意见 -> [legacy key only]`

## 新实现映射

### 前端

- registry: `wcs_frontend/src/features/tab-page/registry.tsx`
- 共享组件: `wcs_frontend/src/features/tab-page/approveProgress/index.tsx`
- API: `wcs_frontend/src/features/tab-page/approveProgress/api.ts`
- types: `wcs_frontend/src/features/tab-page/approveProgress/types.ts`
- 共享契约
  - 组件只依赖 `caseId`
  - 当前由任务详情 `detail.caseId` 驱动
  - 后续案件详情页可直接复用同一组件和 API

### 后端

- Controller: `ApproveProgressTabController`
- Service: `ApproveProgressTabService`
- DTO
  - `ApproveProgressTabDto`
  - `ApproveProgressRowDto`
- API
  - `GET /case-manager/collection-tasks/tabs/approve-progress?caseId=...&page=...&size=...`

## 数据访问决策

- `CM_CASE_SUM`
  - 使用 `CaseSumNewRepository`
  - 原因: 单表按 `caseId` 读取客户名与合同号，JPA 已存在
- `WF_PROC_INST + WF_NODE_DEF`
  - 使用 `NamedParameterJdbcTemplate`
  - 原因: 旧逻辑直接走工作流表，结果形态接近报表查询，集中式 SQL 更直观且便于保持旧列语义
- 分页
  - 默认页大小保留为 `7`
  - 使用 `row_number()` 包装查询，避免依赖新版本数据库分页语法
- 排序
  - 旧页未见显式排序
  - 新实现采用 `CREATE_DATE desc, LAST_APPROVE_DATE desc, PROC_INST_ID desc` 保证稳定结果

## 与旧逻辑的差异

- 旧 JSP 依赖 `dsMeta.visibleListableFields` 驱动列顺序
- 本次通过 `WfProcInstnew.xml` 明确列集合并在前端固定列顺序实现
- 新接口契约只保留真实必需参数 `caseId`
- `taskId`、`taskTypeId`、`contractNo`、`isCaseView`、`fromPage` 不进入新接口

## 问题与后续

- 当前仓库没有现成案件详情承载壳
- 本次仅完成共享 tab 组件、共享 API、共享 DTO 契约
- 后续若新增案件详情页，可直接复用 `approveProgress` 前后端能力接入

## 验证清单

- 后端
  - 编译 `wcs_backend/wcs_web`
  - 验证 `GET /wcs/case-manager/collection-tasks/tabs/approve-progress`
  - 验证分页参数 `page/size`
  - 验证 `status` / `INST_RESULT` 映射
- 前端
  - `npm run build`
  - 任务详情页出现 `tab_approveInquery` 时不再显示 placeholder
  - 有数据时列表正常展示
  - 无数据时空表态正常
  - `caseId` 缺失时提示态正常
