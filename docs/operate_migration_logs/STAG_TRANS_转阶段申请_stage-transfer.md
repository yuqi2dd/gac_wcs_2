# STAG_TRANS 转阶段申请

## Operate 信息

- `OPERATE_CODE`: `STAG_TRANS`
- 中文名称: `转阶段申请`
- 英文名称: `Stage Transfer`
- 宿主菜单: `0000000201` 任务处理（详情工作台功能操作）
- `BUTTON_ICON`: `cust_info.png`
- `DISPLAY_FLAG`: `0`（非 SME 专用操作码；SME 差异仅在审批落地时按 `SME_FLAG` 映射队列）

## 可见性

- 配置表: `CT_CASE_OPERATE` / `CT_CASE_OPERATE_LINK`
- 链接类型: `T`（任务详情）
- 按案型 / 队列 / 岗位 / SME 标识过滤后出现在 detail `operations[]`

## 旧系统分发

- 宿主: `WCS/war/base/task/taskview.jsp` → `operateList` → `invokeBar` / `openWin`
- JS: `WCS/war/ui/scripts/taskview.js`

```text
STAG_TRANS → showDialog(480×280) → base/task/stagetransfer.jsp
  ?objectName=StageTransfer&objectEvent=PreStageTransfer + params
```

- 弹窗 JSP: `WCS/war/base/task/stagetransfer.jsp`
- 审批页（延期）: `WCS/war/base/task/stagetransferAppr.jsp`
- WebAction: `WCS/src/net/atos/wcs/task/web/StageTransferWebAction.java`
- objectEvent 映射
  - `PreStageTransfer` → 装载当前阶段/上级审批人/ABS
  - `Check` → 同案是否已有 `BD_STAGE_APPLICATION`
  - `StageTransfer` → `ProcessRuntimeService.startProcess(STAGE_TRAN)` + 写申请
  - `PreApprove` / `Approve` / `Reject` → **本次延期**
- 成功: `type=saved` → `parent.closeDialog()`（不刷新、不 getNextTask）
- 运行参数: `taskId`, `caseId`, `taskTypeId`, `contractNo`, `fromPage` 等

## JSP 功能盘点（申请侧）

- 当前催收阶段（只读）：案型中文/队列中文
- 当前用户（只读）：委托取受托人，否则任务处理人
- 目标阶段 radio 必选：`FIELD_COLL` / `OUTSR_COLL` / `LITIG_COLL` / `PRE-WRTOFF` / `INF_REPAIR`
- 审批人 select 必选：当前岗位上级岗位用户
- 备注 textarea：maxLength 500
- 校验: ABS=Y 禁转核销；同案重复申请；阶段/审批人必选

## 旧 → 新映射

| 旧 objectEvent | 新 API |
|---|---|
| `PreStageTransfer` | `GET /case-manager/collection-tasks/{taskId}/stage-transfer-options` |
| `Check` + `StageTransfer` | `POST /case-manager/collection-tasks/{taskId}/stage-transfer` |
| `PreApprove` / `Approve` / `Reject` | **延期** |

## 新前端

- 分发: `wcs_frontend/src/features/case-manager/collection-tasks/TaskOperationDrawer.tsx`（`operateCode === 'STAG_TRANS'`）
- 抽屉: `wcs_frontend/src/features/operate-button/stage-transfer/index.tsx`
- API/类型: `operate-button/stage-transfer/api.ts`、`types.ts`
  - `getCollectionTaskStageTransferOptions`
  - `submitCollectionTaskStageTransfer`
- 成功后关闭申请抽屉与功能操作列表；**不**刷新详情、**不**走 next-task
- 注释: 抽屉与 ABS/PRE-WRTOFF 职责已补中文说明

## 新后端

- Controller: `CollectionTaskController`
  - `GET /{taskId}/stage-transfer-options`
  - `POST /{taskId}/stage-transfer`
- Service: `CollectionStageTransferService`
- DTO:
  - `CollectionStageTransferOptionsResponse`
  - `CollectionStageTransferOptionDto`
  - `CollectionStageTransferRequest`
- 写库（申请成功）:
  - `WF_PROC_INST`：`PROC_DEF_KEY=STAGE_TRAN`，`STATUS=0`，`CURRENT_USER=审批人`，`CURRENT_POSITION=上级岗位`，实例落在首节点的**下一节点**
  - `WF_TRACE`：首节点痕迹，`HANDLE_RESULT=0`，comments=备注
  - `BD_STAGE_APPLICATION`：`TARGET_STAGE=expectedTo`（核销为 `PRE-WRTOFF`）
  - `TH_RU_TASK`：**不变**

## 数据库与访问方式

- `BD_STAGE_APPLICATION`：JPA `StageApplication` / `existsByCaseId`
- `WF_PROC_INST` / `WF_TRACE` / `WF_NODE_DEF`：JPA
- `TH_RU_TASK` / `TH_TASK_CATEGORY` / `TH_CASE_TYPE` / `CM_CASE_SUM`：只读装载
- `SM_POSITION` / `SM_USER_POSITION` / `SM_USER`：上级岗位审批人
- `BD_CASE_ENTRUSTMENT`：委托任务展示受托人
- 业务时间: `SystemBusinessDateService`（案型 `0001`）
- `TITLE` 截断至 90 字符

## 国际化

- `STAG_TRANS` -> 转阶段申请 -> Stage Transfer
- `CurrCollectionStage` -> 当前催收阶段 -> Collection Stage
- `CurrentUser` -> 当前用户 -> Current User
- `ExpectedTransTo` -> 转催收阶段至 -> Transfer to
- `field` / `outsourcing` / `pendingLitigation` / `pendingwriteOff` / `infoRepair`
- `Approver` / `memo`
- `selelctStage` -> 请选择转入阶段！
- `selelctApprover` -> 请选择审批人！
- `ApplicationHasBeenSubmited` -> 请勿重复提交申请！
- ABS 硬编码中文: `ABS标识为“Y”,该案件不能申请转核销`
- 前端以中文 key `t('中文')` 为主

## 注释状态

- Service / Controller / 抽屉关键分支（ABS、重复申请、流程首节点推进、成功不刷新）已写中文注释

## 延期项

- `stagetransferAppr.jsp`：`PreApprove` / `Approve` / `Reject`
- `StageTransferHelper.transfer`：SME 队列映射、关旧建新、非 SME 核销 `createNewCaseTask` + `MAN_WRITEOFF_COLL`、委托作废、写 `BD_STAGE_APPLICATION_RECORD`
- 审批页旁路催记 `CustCollection.Save`
- 通用流程待办列表入口（旧 `procinstlist.jsp`）

## 验证清单

- 详情有 `STAG_TRANS`，点击打开转阶段申请抽屉（非「暂未迁移」）
- 选项展示当前阶段、审批人列表、五档目标阶段
- ABS=Y + 待核销被拒绝
- 同案已有申请再次提交被拒绝
- 提交后抽屉关闭、任务仍打开；DB 有 `WF_PROC_INST(STAGE_TRAN)` + `BD_STAGE_APPLICATION` + 首节点 `WF_TRACE`
- 审批/转队列副作用：本批不测（延期）

## 关联文档

- 菜单宿主: `docs/menu_migration_logs/0000000201_任务处理_default-case-manager-collection-tasks.md`
- Skill 目录: `docs/skills/wcs-operate-migration/references/old_operate.md`
