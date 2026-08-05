# 平台债 Backlog

> 从 `docs/menu_migration_logs/` 自动抽取含暂缓/近似/未迁移等标记的行，按主题聚类。  
> 生成脚本：`scripts/migration/generate-progress-ledger.mjs`

## 优先补齐顺序（按 defer 频次与跨菜单影响）


### 1. 规则引擎 / Drools 事实与执行入口（5）

- **0000000701 规则查询** (`0000000701_规则查询_rule-manager-rule-query.md`)
  - L68: - Drools 使用 7.x（旧系统 3.x），语法校验/部署行为可能与旧版不完全一致
- **0000000702 规则维护** (`0000000702_规则维护_rule-manager-rule-maintain.md`)
  - L37: - `DroolsScriptService.parseCheck`
- **0000000703 规则审批与发布** (`0000000703_规则审批与发布_rule-manager-rule-approve.md`)
  - L36: - Drools 7.74.1（`drools-compiler` + `drools-mvel`）
  - L45: - Drools 3 → 7 升级可能导致部分旧 DRL 语法校验差异
- **2011122217 批量外包派案** (`2011122217_批量外包派案_outsource-assign-batch.md`)
  - L115: 1. **预派案目标队列规则 `calcOutDistCaseRule`**：新后端尚无运行时 Drools 事实类 `CaseSumNewWrapper` 与统一规则执行入口；当前用逾期天数到手别的近似映射 + `OUTSR_COLL` 队列 hand 匹配。结果页可改岗位/类型后继续派案。

### 2. 分配决策器 / AssigneeDecider / 岗位权重（3）

- **0000000205 队列岗位权重** (`0000000205_队列岗位权重维护_default-system-category-position.md`)
  - L50: - 旧系统页面名称为“队列岗位权重维护”，新系统菜单名已简化为“队列岗位权重”，日志里同时保留两者，避免后续对照时混淆。
- **2000004026 任务跟进人重分配** (`2000004026_任务跟进人重分配_case-manager-task-reassign.md`)
  - L93: - `GET /case-manager/task-reassign/assignees`
- **2011122217 批量外包派案** (`2011122217_批量外包派案_outsource-assign-batch.md`)
  - L117: 3. **岗位权重决策器 `TaskAssignDepressedMananger` + `IAssigneeDecider`**：未迁移任务统计 collector；当前按 `CT_OUTSOURCE_CITY` 手别权重与本批次负载做简化选取。

### 3. 审批待办列表模式（9）

- **1000000106 外包案件手工退案** (`1000000106_外包案件手工退案_outsource-case-quit.md`)
  - L24: 说明：同 WebAction 的延案/审批能力由菜单 `外包延案`（case-defer）承担，本菜单不迁入。
- **2000004057 敏感信息审批** (`2000004057_敏感信息审批_case-manager-sensitive-info-approval.md`)
  - L117: - `npm run tsc` 当前被既有错误阻塞，新增敏感信息审批页面未报错:
- **3000000108 外包延案** (`3000000108_外包延案_outsource-case-defer.md`)
  - L24: | PreApprove / Approve / Reject | **暂缓**（属延案待办列表 `ProcessInstDefer` / `procinstlist_defer.jsp`，非本菜单入口） |
  - L29: 审批通过后的 `batchOutTaskDefer`（改 `PM_OUTSOURCE_CASE.DUE_DATE` + 写系统催记）随 Approve 暂缓，待延案待办菜单迁移时承接。
  - L37: - objectEvent：`View` / `DoQuery` / `CheckDefer` / `PreApply` / `Apply`（另有 Approve 链路见暂缓）
  - L40: - Handler：`OutCaseHandler.csUserManagerArea`；审批落地用 `batchOutTaskDefer`（本菜单暂不调用）
  - L42: - 系统参数：`OUT_DEFER_CHECK`（复核岗位）、`OUT_DEFER_APPROVE`（审批岗位，属 Approve 暂缓）
  - …另有 2 条

### 4. 任务详情页签 / 操作按钮（3）

- **0000000201 任务处理** (`0000000201_任务处理_default-case-manager-collection-tasks.md`)
  - L96: - 其余 legacy iframe 页签不再跳转旧 JSP，仅在新系统中展示为“已识别但未迁移”
  - L238: - 未迁移的旧 iframe 页签和动态按钮仍需按业务优先级逐项补齐
- **0100000004 催收任务查询** (`0100000004_催收任务查询_collection-query-task-query.md`)
  - L159: - 任务详情页继续复用现有页签迁移进度，未迁移页签仍展示“已识别但未迁移”的占位提示

### 5. 金额 / ET 等计算近似（8）

- **1000000106 外包案件手工退案** (`1000000106_外包案件手工退案_outsource-case-quit.md`)
  - L16: - WebAction: `WCS/src/net/atos/wcs/outsorc/web/OutCaseDeferWebAction.java`
  - L144: - [ ] 后端单测：`CaseQuitServiceTest`、`CaseQuitControllerTest`（仓库内并行菜单测试当前阻塞 `testCompile`，待其修复后执行）
- **2000004057 敏感信息审批** (`2000004057_敏感信息审批_case-manager-sensitive-info-approval.md`)
  - L109: - 后端测试执行: 当前仓库 `wcs_web` testCompile 被既有测试编译错误阻塞，尚未跑到新增 `SensitiveInfoApprovalServiceTest`。
- **2011122217 批量外包派案** (`2011122217_批量外包派案_outsource-assign-batch.md`)
  - L118: 4. **ET 金额 `TaskHelper.getContractEtAmt`**：非核销场景以「剩余本金+逾期利息」近似；核销场景取打包本息费。
  - L125: - 预派案近似策略、区域权限条件、派案事务步骤含行内说明
- **3000000108 外包延案** (`3000000108_外包延案_outsource-case-defer.md`)
  - L38: - WebAction：`WCS/src/net/atos/wcs/outsorc/web/OutCaseDeferWebAction.java`
  - L125: | GET | `/outsource/case-defer/options` | 选项 + 当前用户岗位 + 排除区域 |
- **3000000109 外包案件导出** (`3000000109_外包案件导出_outsource-case-export.md`)
  - L127: - [x] 已补充 `CaseExportControllerTest` / `CaseExportServiceTest`（当前仓库另有无关测试编译失败，阻塞 surefire 整包执行）

### 6. 导入导出 / 消息入口旁路（7）

- **0000000107 短信日志记录** (`0000000107_短信日志记录_system-sms-record.md`)
  - L41: - 未迁移功能：无（旧页本身无增删改、导出、详情）
- **0000000201 任务处理** (`0000000201_任务处理_default-case-manager-collection-tasks.md`)
  - L239: - 专员外包案件处理（`caselist` / `queryType=caselist`）导入车辆信息仍 deferred，不在本菜单范围
  - L240: - 导入诉讼信息仍 deferred
- **0000000819 专员外包案件处理** (`0000000819_专员外包案件处理_default-case-manager-agent-outsource-cases.md`)
  - L147: - 导入相关按钮当前为 deferred 提示，不应误报为已迁移完成
- **1000000109 外部催收行动导入** (`1000000109_外部催收行动导入_outsource-collection-action-import.md`)
  - L22: - 说明: 同一 WebAction 还包含案件导出 `ExportCase` / `SmeExportCase` / `DoQuery`，由另一 agent（case-export）负责，本菜单未迁移。
- **2000007219 外包自动派案记录** (`2000007219_外包自动派案记录_outsource-auto-assign-logs.md`)
  - L22: - `ExportFromMessage`（消息入口导出，不含命中层级/描述）: **暂不迁移**（非本菜单页面事件）
  - L125: 4. `ExportFromMessage` 不在本菜单页面事件内，暂不提供独立接口。

### 其他命中（43）

- [0000000121 岗位角色分配] - 排查结论：运行中的 8088 后端进程是旧版本，尚未加载新增 controller mapping。
- [0000000201 任务处理] - 催收行动暂缓：外包复联转派 `outSourceCaseReasign`、信息修复站内消息 `infRepairSendMsg`
- [0000000201 任务处理] - `TaskHelper.outSourceCaseReasign` 等外包转派复杂运行时逻辑尚未整体搬迁
- [0000000205 队列岗位权重] - 候选岗位列表只返回当前队列尚未绑定的岗位。
- [0000000819 专员外包案件处理] - Deferred
- [0100000003 催收员坐席映射管理] - 新增页催收员下拉仅包含尚未映射用户；`agentId`/`phoneNum` 必填
- [1000000106 外包案件手工退案] - 旧 WCS URL: `collection/outsorc/outsourceQuitQuery.jsp?objectName=OutCaseDefer&objectEvent=View&queryType=OutCase`
- [1000000106 外包案件手工退案] - 交互简化（有意）
- [1000000106 外包案件手工退案] - 查询区运算符 UI 简化为默认值，避免 ProTable 搜索区过度拥挤；后端仍支持运算符参数。
- [1000000120 外包公司信息管理] | AgentInfomationList | spring 配置提及但旧 ListEnum 无定义 | 未迁移（旧 Query 已绕过通用列表枚举） | - |
- [2011122217 批量外包派案] 5. **案件详情弹窗 `viewCaseInfo`**：暂缓，见上。
- [3000000108 外包延案] | 旧 URL | `collection/outsorc/outsourceDeferQuery.jsp?objectName=OutCaseDefer&objectEvent=View&queryType=OutCase` |
- [3000000108 外包延案] | 新路由 | `/outsource/case-defer` |
- [3000000108 外包延案] | 前端权限 | `outsource.case-defer.view` / `outsource.case-defer.manage`（共享 `access.ts` / `legacy-api.ts` 已配置） |
- [3000000108 外包延案] | CheckDefer（合同有效期校验） | 已迁移 |
- [3000000108 外包延案] | PreApply / Apply（选复核人并启动 `OUTSOURCE_DEFER`） | 已迁移 |
- [3000000108 外包延案] | actDefer 直接改期（无流程） | **暂缓**（当前 JSP 链路走申请流程，不调用直改） |
- [3000000108 外包延案] | SME 延案 `DeferSME` / `SmeOutCase` | **暂缓**（本菜单 `queryType=OutCase`，非 SME） |
- [3000000108 外包延案] - 入口 JSP：`WCS/war/collection/outsorc/outsourceDeferQuery.jsp`
- [3000000108 外包延案] - 结果 JSP：`WCS/war/collection/outsorc/queryDeferResult.jsp`
- [3000000108 外包延案] - 申请弹窗：`WCS/war/collection/outsorc/outsourceDeferApply.jsp`
- [3000000108 外包延案] - objectName：`OutCaseDefer`
- [3000000108 外包延案] - 流程：`ProcessRuntimeService.startProcessForDefer`，`procDefKey=OUTSOURCE_DEFER`
- [3000000108 外包延案] - Ajax `CheckDefer` 通过后弹申请窗；失败提示合同有效期或「请选择合同」
- [3000000108 外包延案] - 复核人下拉（`OUT_DEFER_CHECK` 岗位用户）
- [3000000108 外包延案] | agentList | sql（ListEnum） | EnumLoader + ListEnum.xml 已有 | `CaseDeferService.options` |
- [3000000108 外包延案] 非 ListEnum：复核人列表来自 `OUT_DEFER_CHECK` 岗位 + `UserPosition` / `User`。
- [3000000108 外包延案] - 路由：`/outsource/case-defer`（共享 `routes.ts` 已配置，未改）
- [3000000108 外包延案] - Feature：`wcs_frontend/src/features/outsource/case-defer/`
- [3000000108 外包延案] - 薄入口：`wcs_frontend/src/pages/outsource/case-defer/index.tsx`
- [3000000108 外包延案] - 包：`com.worldline.wcs.web.outsource.casedefer`
- [3000000108 外包延案] - Controller：`CaseDeferController` → `/outsource/case-defer`
- [3000000108 外包延案] - Service：`CaseDeferService`
- [3000000108 外包延案] - DTO：`CaseDeferDtos`
- [3000000108 外包延案] - 测试：`CaseDeferControllerTest`
- [3000000108 外包延案] | POST | `/outsource/case-defer/query` | 分页查询 |
- [3000000108 外包延案] | POST | `/outsource/case-defer/check` | CheckDefer |
- [3000000108 外包延案] | POST | `/outsource/case-defer/pre-apply` | PreApply |
- [3000000108 外包延案] | POST | `/outsource/case-defer/apply` | Apply 启动流程 |
- [3000000108 外包延案] - 系统参数 `OUT_DEFER_CHECK`

_…另有 3 条未展开，见各菜单迁移日志。_

## 任务详情子迁移（非叶菜单，但阻塞主流程）

| 层 | 旧目录 | 已迁 | 剩余策略 |
|----|--------|------|----------|
| 页签 | `docs/skills/wcs-tab-page-migration` / `old_tab_page.md` | 约 15/22 | 按业务打开频率补齐；未迁继续占位 Alert |
| 操作按钮 | `docs/skills/wcs-operate-migration` / `old_operate.md` | 约 10/23 | 优先 SMS/LETTER/ATTACH 类高频操作后的剩余项 |

页签与操作按钮应优先于低价值 L3/L4 叶菜单排期，否则「任务处理」主流程完成度虚高。

## SQL 已登记但未接线（Known Gaps）

- `/biz-parameters/enum-setting` — SQL 已登记，React 路由/feature 尚未接线
- `/biz-parameters/waive-off-approval` — SQL 已登记，React 路由/feature 尚未接线

## 折叠进其他页面（非缺口）

- `/system/position-user` → `/system/position`（折叠进岗位管理用户分配）
- `/system/position-role` → `/system/position`（折叠进岗位管理角色分配）
- `/biz-parameters/city-region` → `/biz-parameters/system-entity-manage/city-region`（折叠进代码表管理子页）
