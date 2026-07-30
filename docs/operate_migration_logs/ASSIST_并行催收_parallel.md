# ASSIST 并行催收

## Operate 信息

- `OPERATE_CODE`: `ASSIST`
- 中文名称: `并行催收`
- 英文名称: `Parallel`
- 宿主菜单: `0000000201` 任务处理（详情工作台功能操作）
- 关联延期码: `SMEASSIST`（SME 并行催收审批流，见文末）

## 可见性

- 配置表: `CT_CASE_OPERATE` / `CT_CASE_OPERATE_LINK`
- 链接类型: `T`（任务详情）
- 按案型 / 队列 / 岗位 / SME 标识过滤后出现在 detail `operations[]`

## 旧系统分发

- 宿主: `WCS/war/base/task/taskview.jsp` → `operateList` → `invokeBar` / `openWin`
- JS: `WCS/war/ui/scripts/taskview.js`

```text
ASSIST → showDialog → base/task/newparallel.jsp
  ?objectName=TaskManager&objectEvent=PreParallel + params
```

- 弹窗 JSP: `WCS/war/base/task/newparallel.jsp`
- WebAction: `WCS/src/net/atos/wcs/task/web/TaskManagerWebAction.java`
- objectEvent 映射
  - `PreParallel` → 装载当前阶段文案、已占用阶段标记、当前处理人
  - `RefreshParallelData`（Ajax，`type=CAT&stage=`）→ 目标队列候选（含 `SME_FLAG` 队列映射）
  - 岗位 Ajax: `BatchTransfer.QueryPosition`
  - 用户 Ajax: `ReassignTask.QueryUser`
  - `ParallelTask` → 直接建并行任务 + CaseMemo + Parallel_Records
- 运行参数（来自 taskview params）: `taskId`, `caseId`, `contractNo` 等

## JSP 功能盘点

- 只读: 当前催收阶段、当前处理人
- 目标阶段 Radio（过滤同案未关闭任务已占用阶段）
  - 电催 `PHONE_COLL` / 实地 `FIELD_COLL` / 外包 `OUTSR_COLL` / 诉讼 `LITIG_COLL` / 信息修复 `INF_REPAIR`
- 级联: 任务队列 → 岗位 → 处理人（`assignMethod=USER` 必选人；`GROUP` 可不选）
- 备注 ≤800
- 确认文案: `当前案件所在催收阶段：{currentStages}确认是否发起并行{目标阶段}?`
- 成功: `type=saved` 关弹窗

## 旧 → 新映射

| 旧 objectEvent | 新 API |
|---|---|
| `PreParallel` + `RefreshParallelData` + 岗位/用户 Ajax | `GET /case-manager/collection-tasks/{taskId}/parallel-options` |
| `ParallelTask` | `POST /case-manager/collection-tasks/{taskId}/parallel` |

## 新前端

- 分发: `wcs_frontend/src/features/case-manager/collection-tasks/TaskOperationDrawer.tsx`（`operateCode === 'ASSIST'`）
- 抽屉: `wcs_frontend/src/features/operate-button/parallel/index.tsx`
- API/类型: `operate-button/parallel/api.ts`、`types.ts`
  - `getCollectionTaskParallelOptions`
  - `submitCollectionTaskParallel`
- 成功后关闭功能操作抽屉并刷新详情
- 注释: 抽屉与级联职责已补中文说明

## 新后端

- Controller: `CollectionTaskController`
  - `GET /{taskId}/parallel-options`
  - `POST /{taskId}/parallel`
- Service: `CollectionParallelService`
- DTO:
  - `CollectionParallelOptionsResponse` / `CollectionParallelOptionDto`
  - `CollectionParallelRequest`
- 建任务语义对齐批量并行（`TaskQueryService`），但 options 额外：
  - 返回 `currentStages` / `currentAssignee`
  - 过滤已占用阶段
  - 按 `CM_CASE_SUM.SME_FLAG` 映射 SME 队列常量

## 数据库与访问方式

- `TH_RU_TASK`：新建并行任务；`CREATE_TYPE=M`（列长 1，勿写 `PARALLEL`）
- `BD_CASE_MEMO`：备注有值时写入（JPA `CaseMemoRepository`）
- `PARALLEL_RECORDS` / `Parallel_Records`：并行记录（JPA `ParallelRecordsRepository`）
- `TH_CASE_TYPE` + 未关闭 `TH_RU_TASK`：当前阶段文案与已占用 `caseTypeId`（JdbcTemplate 查询）
- `CM_CASE_SUM.SME_FLAG`：队列候选映射
- 岗位/用户: `TH_TASK_CATEGORY_POSITION` / `SM_POSITION` / `SM_USER_POSITION` / `SM_USER`（JPA）

## 国际化

- `ASSIST` -> 并行催收 -> Parallel Collection
- `CurrCollectionStage` -> 当前催收阶段
- `CurrentUser` -> 当前处理人
- `TargetStage` -> 目标阶段
- `TaskCategory` -> 任务队列
- `handler` -> 处理人
- `memo` -> 备注
- 前端以中文 key `t('中文')` 为主，英文对照见 `wcs_frontend/src/locales/index.ts`

## 验证清单

- 后端编译 `wcs_web` 通过
- options：已占用阶段不出现；SME 案件队列映射正确
- 提交：写 `TH_RU_TASK`（`CREATE_TYPE=M`）+ `PARALLEL_RECORDS`；同阶段已存在时拒绝
- 备注超 800 拒绝；USER 队列未选人拒绝
- 前端：详情有 `ASSIST` 可打开抽屉；级联/确认/成功刷新正常
- 回归：催收任务查询「批量并行催收」不受影响

## 延期项

- `SMEASSIST` / `SMEnewparallel.jsp` / `SMEParallelTask`
  - 需审批人 + `PARALLEL_COLL` 工作流（`WF_PROC_INST`）
  - 新系统 `TaskOperationDrawer` 仍提示「暂未迁移」
  - 不在本日志完成范围内

## 关联文档

- 菜单宿主: `docs/menu_migration_logs/0000000201_任务处理_default-case-manager-collection-tasks.md`（仅摘要引用）
- 批量并行（任务查询菜单）: `docs/menu_migration_logs/0100000004_催收任务查询_collection-query-task-query.md`
- 并行操作记录查询: `docs/menu_migration_logs/2000004022_并行操作记录_default-case-manager-parallel-records.md`（若存在）
- Skill 目录: `docs/skills/wcs-operate-migration/references/old_operate.md`
