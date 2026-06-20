# `tab_outsourcingInfo` 外包信息 -> `/case-manager/collection-tasks/tabs/outsourcing-info`

## Tab 信息

- `TAB_PAGE_CODE`: `tab_outsourcingInfo`
- 中文名称: `外包信息`
- 英文名称: `outsourcingInfo`
- 脚本说明: `外包信息TAB页`
- 旧 URL: `collection/outsorc/outsourcingInfo.jsp?objectName=OutsourcingInfo&objectEvent=ViewInfo`
- 新 route: `/case-manager/collection-tasks/tabs/outsourcing-info`
- SQL 状态: `db_script/update_tab_page.sql` 已追加 `CT_TAB_PAGE_NEW.TAB_PAGE_URL` 更新语句

## 可见性与入口

- `CT_TAB_PAGE_LINK`
  - 本轮不调整 link 关系，继续沿用既有 `TAB_PAGE_CODE`、页签顺序和 `TabPageResolveService` 解析结果
- 旧调用入口
  - `WCS/war/base/task/taskview.jsp`
  - `WCS/war/base/collectionCaseQuery/caseview.jsp`
  - `WCS/war/base/SMECaseQuery/caseview.jsp`
  - `WCS/war/collection/agent/cs/caseview.jsp`
  - `WCS/war/base/task/stat/caseview.jsp`
- 旧入口拼接参数
  - `taskId`
  - `caseId`
  - `taskTypeId`
  - `contractNo`
  - `fromPage`
  - `isCaseView`
  - `yy`
- 本 tab 实际消费参数
  - `caseId`
- 新系统组件运行参数
  - `detail.caseId`
  - `detail.positionId`

## Legacy JSP / WebAction 证据

- JSP: `WCS/war/collection/outsorc/outsourcingInfo.jsp`
- `objectName`: `OutsourcingInfo`
- `objectEvent`: `ViewInfo`
- WebAction
  - `WCS/src/net/atos/wcs/outsorc/web/OutsourcingInfoWebAction.java#actViewInfo`
  - `WCS/src/net/atos/wcs/outsorc/web/SMEOutsourcingInfoWebAction.java#actViewInfo`
- 旧逻辑结论
  - 只读展示页，无表单、无按钮、无弹窗、无导出、无 Ajax
  - 当前外包信息来自 `PM_OUTSOURCE_CASE + BD_AGENT_INFOMATION`
  - 历史外包信息来自 `PM_OUTSOURCE_CASE_HS + BD_AGENT_INFOMATION`
  - 是否显示历史区块取决于当前岗位 `IS_OUTSOURCE != 'Y'`
  - SME WebAction 额外查询了 `contractNo`，但 JSP 未消费，本轮不单独分支

## JSP 功能盘点

### 1. 当前外包信息区块

- 表头字段
  - 当前外包公司
  - 委托事项
  - 当前手别
  - 委案日期
  - 退案日期
  - 委案金额
  - 外包公司对接人
  - 联系电话
  - 委派逾期天数
  - 委派人
- 展示字段
  - `currentOutsourcingCompany`
  - `commitment`
  - `currentHand`
  - `placDate`
  - `dueDate`
  - `placAmount`
  - `outsourcingRepresentative`
  - `contactPhone`
  - `assignOverdueDd`
  - `assignPerson`

### 2. 历史外包信息区块

- 仅在 `Power == 'Y'` 时显示
- 表头字段
  - 外包公司
  - 委托事项
  - 手别
  - 委案日期
  - 退案日期
  - 委案金额
  - 委派逾期天数
  - 委派人
- 展示字段
  - `company`
  - `commitment`
  - `hand`
  - `placDate`
  - `dueDate`
  - `placAmount`
  - `assignOverdueDd`
  - `assignPerson`

## 国际化对照

- `tab_outsourcingInfo -> 外包信息 -> outsourcing`
- `oursourcingInfo -> 外包信息`
- `currentOutsourcingCompany -> 当前外包公司`
- `commitment -> 委托事项`
- `currentHand -> 当前手别`
- `OutsourceCase.placDate -> 委案日期`
- `OutsourceCase.dueDate -> 退案日期`
- `OutsourceCase.placAmount -> 委案金额`
- `outsourcingRepresentative -> 外包公司对接人`
- `ContactPhone -> 联系电话`
- `AssignOverdueDD -> 委派逾期天数`
- `AssignPerson -> 委派人`
- `outsourcingHistory -> 历史外包信息`
- `OutsourceCase.agentCode -> 外包公司`
- `OutsourceCase.hand -> 手别`

## 新实现映射

### 前端

- registry: `wcs_frontend/src/features/tab-page/registry.tsx`
- 组件: `wcs_frontend/src/features/tab-page/outsourcingInfo/index.tsx`
- API: `wcs_frontend/src/features/tab-page/outsourcingInfo/api.ts`
- types: `wcs_frontend/src/features/tab-page/outsourcingInfo/types.ts`
- 呈现方式
  - React 本地 tab 组件
  - 当前外包信息和历史外包信息拆成两个只读表格区块
  - 缺少 `caseId` / `positionId` 时显示明确 empty state
  - 无新增写操作、筛选、导出或弹窗

### 后端

- Controller: `OutsourcingInfoTabController`
- Service: `OutsourcingInfoTabService`
- DTO
  - `OutsourcingInfoTabDto`
  - `OutsourcingInfoCurrentDto`
  - `OutsourcingInfoHistoryRowDto`
- API
  - `GET /wcs/case-manager/collection-tasks/tabs/outsourcing-info`

## 数据访问决策

- `SM_POSITION`
  - 使用 `PositionRepository`
  - 用途: 读取 `isOutsource` 决定是否显示历史区块
- `PM_OUTSOURCE_CASE + BD_AGENT_INFOMATION`
  - 使用 `NamedParameterJdbcTemplate`
  - 用途: 当前外包信息
- `PM_OUTSOURCE_CASE_HS + BD_AGENT_INFOMATION`
  - 使用 `NamedParameterJdbcTemplate`
  - 用途: 历史外包信息
- 原因
  - 旧逻辑就是两段明确 SQL
  - `commitment` 依赖 Oracle `case when` 口径
  - 保持 legacy 语义比强行拆 JPA 更稳妥

## 新旧逻辑对齐结论

- 旧 JSP 实际只消费 `caseId`，新系统继续保持这一数据口径
- 新 API 额外显式接收 `positionId` 以承接旧系统岗位可见性判断
- `commitment` 继续沿用旧映射
  - `A -> 收全款`
  - `O -> 收逾期款`
  - 其他 -> 收车
- 当前记录缺失时，新系统返回空对象并保持接口成功，不伪装成未迁移页签

## 验证清单

- 后端
  - `OutsourcingInfoTabControllerTest`
  - `OutsourcingInfoTabServiceTest`
  - 验证 `isOutsource='Y'` 时 `historyVisible=false`
  - 验证 `isOutsource!='Y'` 时返回历史记录并保持升序
  - 验证当前记录缺失时返回空 `currentOutsourcing`
- 前端
  - `tab_outsourcingInfo` 命中 registry 后不再显示 placeholder
  - 有 `caseId/positionId` 时正常加载当前区块
  - `historyVisible=false` 时不显示历史区块
  - 缺少 `caseId/positionId` 时显示明确 empty state
  - `npm run tsc`

## Assumptions / Deferred

- 本轮只接入 `collection-tasks/detail`
- 不扩展到独立 case detail 页面
- 不修改 `CT_TAB_PAGE_LINK` 初始化数据
- 不新增写操作、导出、筛选、弹窗
