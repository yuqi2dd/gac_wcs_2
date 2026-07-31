# TRANS 转发

## Operate 信息

- `OPERATE_CODE`: `TRANS`
- 中文名称: `转发`
- 英文名称: `Transfer`
- 宿主菜单: `0000000201` 任务处理（详情工作台功能操作）
- `BUTTON_ICON`: `trans.png`
- `DISPLAY_FLAG`: `0`（非 SME 专用）

## 可见性

- 配置表: `CT_CASE_OPERATE` / `CT_CASE_OPERATE_LINK`
- 链接类型: `T`（任务详情）
- 按案型 / 队列 / 岗位 / SME 标识过滤后出现在 detail `operations[]`

## 旧系统分发

- 宿主: `WCS/war/base/task/taskview.jsp` → `operateList` → `invokeBar` / `openWin`
- JS: `WCS/war/ui/scripts/taskview.js`

```text
TRANS → showDialog → base/task/casetransfer.jsp
  ?objectName=TaskManager&objectEvent=PreTransfer + params + taskCategoryId
```

- 弹窗 JSP: `WCS/war/base/task/casetransfer.jsp`
- WebAction: `WCS/src/net/atos/wcs/task/web/TaskManagerWebAction.java`
- objectEvent 映射
  - `PreTransfer` → 同案型队列候选
  - 岗位 Ajax: `BatchTransfer.QueryPosition`
  - 用户 Ajax: `ReassignTask.QueryUser`
  - `Transfer` → `TaskEngineFactory.transferCase`（关旧建新）
- 成功: `result=getNextTask` → 下一任务或回列表
- 运行参数: `taskId`, `caseId`, `taskTypeId`, `contractNo`, `taskCategoryId` 等

## JSP 功能盘点

- 目标任务队列（选项带 `assign=USER|GROUP`）
- 目标岗位（级联）
- 目标用户（`USER` 必选；`GROUP` 不选）
- 校验: 队列/岗位必选；USER 时用户必选
- 无 confirm 文案

## 旧运行时语义（transferCase）

1. `TaskStateCheckRule` — `lastUpdateTime` 乐观锁
2. `StepUniqueTaskRule` — 自转禁止 + 同案同案型未关闭唯一性（SME 外包特例）
3. `TransferCloseTaskRule` — 关闭原任务：`STATUS=0500`、`CLOSED_TIME`、`HANDLER`（不写 `CLOSE_BY`）
4. `newTask` — INSERT：`STATUS=0300`、`CREATE_TYPE=M`、新 `TASK_ID`
5. `afterTransfer` — 内存 collector ±1（**本次延期**）
6. `PRE_WRTOFF` 事件 — 写 `CM_CASE_SUM.WRITE_OFF_FLAG=W` + `BD_WRITEOFFS`

## 旧 → 新映射

| 旧 objectEvent | 新 API |
|---|---|
| `PreTransfer` + 岗位/用户 Ajax | `GET /case-manager/collection-tasks/transfer-options` |
| `Transfer` | `POST /case-manager/collection-tasks/transfer` |
| `getNextTask` | 前端成功后调既有 `POST .../next-task` |

## 新前端

- 分发: `wcs_frontend/src/features/case-manager/collection-tasks/TaskOperationDrawer.tsx`（`operateCode === 'TRANS'`）
- 抽屉: `wcs_frontend/src/features/operate-button/transfer/index.tsx`
- API/类型: `operate-button/transfer/api.ts`、`types.ts`（对齐 parallel 模块内聚）
  - `getCollectionTaskTransferOptions`
  - `transferCollectionTask`（含 `lastUpdateTime`）
- 成功后关闭功能操作抽屉并走 `handleNext`（对齐 getNextTask）
- 注释: 抽屉与 USER/GROUP / 乐观锁职责已补中文说明

## 新后端

- Controller: `CollectionTaskController`
  - `GET /transfer-options`
  - `POST /transfer`
- Service: `TransferService.transferOptions` / `transfer`（自 `CollectionTaskService` 抽出）
- DTO:
  - `CollectionTaskTransferOptionsResponse`（含 `lastUpdateTime`、队列 `assignMethod`）
  - `CollectionTaskTransferOptionDto`
  - `CollectionTaskTransferRequest`（含 `lastUpdateTime`）
- 写库:
  - 关旧: JDBC UPDATE `STATUS=0500` + `CLOSED_TIME` + `HANDLER`
  - 建新: JPA `RuTask` save（`STATUS=0300`、`CREATE_TYPE=M`）
  - `PRE_WRTOFF`: JPA `CaseSumNew` + `Writeoffs`

## 数据库与访问方式

- `TH_RU_TASK`：关旧 + 新建；`CREATE_TYPE` 列长 1（`M`/`S`）
- `TH_TASK_CATEGORY`：同案型过滤 + `ASSIGN_METHOD`
- `TH_TASK_CATEGORY_POSITION` / `SM_POSITION` / `SM_USER_POSITION` / `SM_USER`：岗位用户级联
- `CM_CASE_SUM` / `BD_WRITEOFFS`：PRE_WRTOFF 核销事件
- 业务时间: `SystemBusinessDateService`（案型 `0001`）

## 国际化

- `TRANS` -> 转发 -> Transfer
- `TaskCategory` -> 任务队列 -> Task Category
- `selectCategory` / `selPosition` / `selUser` 对应前端必填提示
- 前端以中文 key `t('中文')` 为主

## 验证清单

- 后端编译 `wcs_web` 通过
- options：同案型队列含 `assignMethod`；GROUP 无用户候选；带回 `lastUpdateTime`
- 提交：旧任务 `STATUS=0500` + `CLOSED_TIME`；新任务新 `TASK_ID`、`STATUS=0300`、`CREATE_TYPE=M`
- USER 未选人拒绝；同队列同岗（USER 同人）自转拒绝；乐观锁失败拒绝
- 同案同案型未关闭唯一性（含 SME 外包例外）
- 目标 `PRE_WRTOFF` 时写核销标记（有条件环境）
- 前端：成功后进入下一任务或回列表，不停留在已关详情

## 延期项

- 内存任务数 collector（`PositionTaskCountCollector` / `UserTaskCountCollector`）
  - 旧系统用于分配器负载；新列表靠 SQL 实时统计
  - 不在本日志完成范围内

## 关联文档

- 菜单宿主: `docs/menu_migration_logs/0000000201_任务处理_default-case-manager-collection-tasks.md`
- Skill 目录: `docs/skills/wcs-operate-migration/references/old_operate.md`
- 对照实现: `docs/operate_migration_logs/ASSIST_并行催收_parallel.md`
