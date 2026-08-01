---
name: wcs-operate-migration
description: Migrate legacy WCS dynamic operate buttons from CT_CASE_OPERATE / CT_CASE_OPERATE_LINK and taskview.js openWin into the new React wcs_frontend and Spring Boot wcs_backend. Use when Codex is asked to migrate, inspect, plan, document, or verify a task-detail 功能操作 button, including OPERATE_CODE, openWin dialog/submit targets, objectName/objectEvent, JSP behavior, operate-button drawers, TaskOperationDrawer dispatch, and operate migration logs.
---

# WCS Operate Button Migration

Use this skill for **one** `OPERATE_CODE` at a time. Treat `WCS/` as read-only source evidence and implement only in `wcs_frontend`, `wcs_backend`, `db_script`, and `docs`.

## Required Reading

Read in this order before changing code:

1. `docs/README.md`
2. `docs/standards/wcs-migration-workflow.md`
3. `WCS/README.md`
4. `docs/standards/api-contract.md`
5. `docs/standards/backend-data-access.md`
6. `docs/standards/commenting.md`
7. `references/old_operate.md`
8. `WCS/war/ui/scripts/taskview.js`（`openWin` / `invokeBar`）
9. `docs/menu_migration_logs/0000000201_任务处理_default-case-manager-collection-tasks.md`
10. Existing operate migration log, if present.

## Commenting Requirement

Treat comments as required output for every migrated operate button.

- New operate drawers/modals, hooks, API helpers, and cascade/state logic must include Chinese comments for responsibilities and tricky behavior.
- New backend classes, public methods, transaction methods, and high-risk logic must include Chinese comments.
- Add inline comments before non-obvious parameter parsing, CREATE_TYPE / status codes, stage filters, SME branches, and Oracle column-length constraints.
- An operate migration is not complete if the code works but key classes, methods, and difficult logic remain undocumented.

## Operate Discovery

Start from `references/old_operate.md` or tables `CT_CASE_OPERATE` / `CT_CASE_OPERATE_LINK`.

- Locate the target `OPERATE_CODE`.
- Record `OPERATE_CODE`, `OPERATE_NAME`, `OPERATE_NAME_EN`, `OPERATE_SCRIPT`, `BUTTON_ICON`, `DISPLAY_FLAG`.
- Trace visibility via `CT_CASE_OPERATE_LINK`: type (`T`=任务), case type, task category, position, SME flag (`is_sme`), button order.
- Resolve runtime dispatch from `WCS/war/ui/scripts/taskview.js` → `openWin(id, name, params)` / `OPERATE_SCRIPT` / form submit.
- Check current shell wiring:
  - Frontend: `wcs_frontend/src/features/case-manager/collection-tasks/TaskOperationDrawer.tsx`
  - Shared drawers: `wcs_frontend/src/features/operate-button/`
  - Backend detail operations: `CollectionTaskService` → `operations` on detail DTO

Useful commands:

```powershell
rg -n "OPERATE_CODE|openWin|ASSIST|TRANS" docs\skills\wcs-operate-migration\references\old_operate.md WCS\war\ui\scripts\taskview.js
rg -n "CT_CASE_OPERATE|operateCode|TaskOperationDrawer|operate-button" wcs_backend wcs_frontend
rg -n "objectName=|objectEvent=" WCS\war\base\task WCS\war\collection
```

## Legacy Dispatch Inventory

Before designing new code, classify the old behavior:

| Pattern | Evidence | New shape |
|---|---|---|
| Dialog JSP | `showDialog(... jsp?objectName=...&objectEvent=...)` | Drawer/Modal + options/submit APIs |
| Confirm + form submit | `window.confirm` then `form1.submit` with `objectEvent` | Confirm Modal + POST API |
| Inline script | `OPERATE_SCRIPT` non-null (e.g. `aveLawCase()`, `closeClosingTask()`) | Call existing detail action or migrate script target |

For each `OPERATE_CODE` capture:

- Entry JSP / dialog URL and all reachable JSPs
- `objectName` / `objectEvent` and Ajax refresh events
- Runtime `params` from `taskview.jsp` (typically `taskId`, `caseId`, `contractNo`, `contractId`, `taskTypeId`, …)
- Validation, confirm text, success close/refresh/`getNextTask` behavior
- SME-only variants (`SME*` codes) vs normal codes — migrate separately when approval/workflow differs

Do not mark complete until every dialog field, Ajax cascade, submit side effect, and error path is implemented or explicitly deferred.

## Backend Mapping

Map each old `objectEvent` to a new API under the task-handling domain when the button lives on task detail.

- Locate Spring Bean in `WCS/config/spring_web*.xml` by `objectName`.
- Map `objectEvent=PreX` → `actPreX`, `objectEvent=Save` → `actSave`, etc.
- Trace WebAction → Handler/Helper/Service → HBM/SQL/entities.
- Prefer DTO + Controller + dedicated `*Service` + JPA Repository; use `NamedParameterJdbcTemplate` only when legacy SQL / Oracle behavior requires it.
- Table → JPA: `docs/skills/wcs-menu-migration/references/wcs_base_hbm_migration_ledger.csv`
- Keep APIs under `/case-manager/collection-tasks/...` when the action is task-scoped (examples: `transfer-options` / `transfer`, `{taskId}/parallel-options` / `{taskId}/parallel`).
- Return `ApiResponse`. Watch Oracle column lengths (e.g. `TH_RU_TASK.CREATE_TYPE` length 1 → `M`/`S`, not free-text labels).

## Frontend Mapping

Map the old dialog/submit to a React operate component — not an iframe.

- Keep `TaskOperationDrawer` as the dispatcher: `operateCode` → open drawer / call API / confirm.
- Put reusable UI under `wcs_frontend/src/features/operate-button/<slug>/`.
- Add types/API next to collection-tasks (`api.ts` / `types.ts`) unless a shared operate module already owns them.
- Unmapped codes must stay visible but show「该功能按钮已识别，暂未迁移到新系统。」
- Prefer Ant Design `Drawer` / `Modal` + Form cascades already used by `transfer` and `parallel`.
- i18n: Chinese keys via `t('中文')`; resolve old `fmt:message` from `WCS/config/workbench_strings_zh.properties` / `_en.properties`.

## Already Migrated References

Use these as templates when adding the next button:

| OPERATE_CODE | Frontend | Backend |
|---|---|---|
| `TRANS` | `operate-button/transfer` | `transfer-options` / `transfer` |
| `ASSIST` | `operate-button/parallel` | `{taskId}/parallel-options` / `{taskId}/parallel` |
| `SMS` | `operate-button/sms` | `{taskId}/sms-options` / `{taskId}/sms` |
| `LETTER` | `operate-button/letter` | `{taskId}/letter-options` / `{taskId}/letter` / `{taskId}/letter/download` |
| `ATTACH` / `ATTACHVIEW` | `operate-button/attach` | `casemanager/attachment`：`{taskId}/attach-options` / `{taskId}/attachments` |

Explicitly deferred until a dedicated pass: `SMEASSIST`（审批流 `PARALLEL_COLL`）and any code whose `OPERATE_SCRIPT` still points at unmigrated host-page JS.

## Migration Log Checklist

Create or update:

```text
docs/operate_migration_logs/{OPERATE_CODE}_{slug}.md
```

Include:

- Operate info: code, zh/en names, script, icon, display/SME flag
- Visibility: `CT_CASE_OPERATE_LINK` rules
- Legacy dispatch: `openWin` / script / submit path, JSPs, `objectName`/`objectEvent`
- Runtime params and JSP function inventory
- i18n: key → zh → en
- New frontend: drawer path, `TaskOperationDrawer` branch, api/types
- New backend: Controller/Service/DTO/API list
- DB tables and JPA vs JDBC decision
- Commenting status, deferrals, verification checklist
- Also append a short note to `0000000201` task-handling menu log when the button is exposed there

## Completion Criteria

An operate button migration is complete only when:

- `OPERATE_CODE` is traced from catalog + `openWin`/script to every legacy side effect
- Every dialog/submit function is implemented or deferred with reason
- `TaskOperationDrawer` dispatches the code to a real component/API
- Backend APIs/DTOs exist; Oracle constraints respected
- Required Chinese comments exist on new classes/methods/critical branches
- Operate migration log (+ task menu log note) is updated
- Backend compile and targeted manual/UI verification are done or skip reason documented
