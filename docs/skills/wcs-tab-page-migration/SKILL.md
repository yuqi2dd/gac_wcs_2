---
name: wcs-tab-page-migration
description: Migrate legacy WCS dynamic tab pages from CT_TAB_PAGE / CT_TAB_PAGE_LINK into the new React wcs_frontend and Spring Boot wcs_backend. Use when Codex is asked to migrate, inspect, plan, document, or verify a task-detail or case-detail tab page, including parsing old TAB_PAGE_URL JSP paths, objectName/objectEvent parameters, JSP behavior, backend WebAction logic, frontend tab components, CT_TAB_PAGE_NEW.TAB_PAGE_URL SQL updates, and tab migration logs.
---

# WCS Tab Page Migration

Use this skill for one legacy tab page at a time. Treat `WCS/` as read-only source evidence and implement only in `wcs_frontend`, `wcs_backend`, `db_script`, and `docs`.

## Required Reading

Read in this order before changing code:

1. `docs/README.md`
2. `docs/standards/tab-page-development.md`
3. `docs/standards/wcs-migration-workflow.md`
4. `WCS/README.md`
5. `docs/standards/api-contract.md`
6. `docs/standards/backend-data-access.md`
7. `docs/standards/commenting.md`
8. `references/old_tab_page.md`
9. `docs/menu_migration_logs/0000000201_任务处理_default-case-manager-collection-tasks.md` when migrating task handling tabs.
10. Existing tab migration log, if present.

## Commenting Requirement

Treat comments as required output for every migrated tab.

- New tab components, hooks, API helpers, and state-linkage logic must include Chinese comments for responsibilities and tricky behavior.
- New backend classes, public methods, DTO assembly logic, and tab-specific high-risk logic must include Chinese comments.
- Add inline comments before non-obvious parameter parsing, runtime value mapping, fallback behavior, permission rules, and data transformation logic.
- A tab migration is not complete if the code works but key classes, methods, and difficult logic remain undocumented.

## Tab Page Discovery

Start from `references/old_tab_page.md` or the database tables `CT_TAB_PAGE` and `CT_TAB_PAGE_LINK`.

- Locate the target `TAB_PAGE_CODE`.
- Record `TAB_PAGE_CODE`, `TAB_PAGE_NAME`, `TAB_PAGE_NAME_EN`, `TAB_PAGE_SCRIPT`, and `TAB_PAGE_URL`.
- Identify where the tab appears by tracing `CT_TAB_PAGE_LINK`: type, case type, task category, position, SME flag, and page order.
- Check the new task detail shell in `wcs_frontend/src/features/case-manager/collection-tasks/detail.tsx` and the backend tab resolver before deciding how to attach the new tab.

Useful commands:

```powershell
rg -n "TAB_PAGE_CODE|tab_caseInfo|objectName|objectEvent" docs\skills\wcs-tab-page-migration\references\old_tab_page.md WCS\war WCS\src WCS\config
rg -n "CT_TAB_PAGE|CT_TAB_PAGE_LINK|TabPageResolveService|tabPages" wcs_backend wcs_frontend db_script
rg -n "tabPageCode|tabPageUrl|isSupportedTab|Tabs" wcs_frontend\src\features\case-manager\collection-tasks
```

## Legacy Tab URL Parsing

Parse `TAB_PAGE_URL` before designing new code.

- Split the URL into JSP path, `objectName`, `objectEvent`, and fixed query parameters.
- Locate every caller that appends runtime parameters to the tab URL. Common callers include:
  - `WCS/war/base/task/taskview.jsp`
  - `WCS/war/collection/agent/cs/caseview.jsp`
  - `WCS/war/base/collectionCaseQuery/caseview.jsp`
  - `WCS/war/base/SMECaseQuery/caseview.jsp`
- Do not assume `taskId` exists. Confirm actual inputs from the JSP and caller parameter string, such as `caseId`, `contractNo`, `contractId`, `taskTypeId`, `fromPage`, `isCaseView`, and portfolio-specific parameters.
- Preserve only parameters the migrated tab actually needs. If a value is unavailable in the current detail DTO, either add it to the detail API or create a tab-specific API.

## Legacy JSP Inventory

Inventory the entry JSP and all directly reachable JSPs, dialogs, result pages, iframe targets, and export/download pages.

Capture every visible or triggerable function:

- Query fields, hidden fields, default values, validation, reset, sort, pagination.
- Tables, detail fields, enum labels, formatting, totals, selected rows.
- Buttons and links: query, create, edit, delete, detail, save, back, approve, export, print, download.
- JavaScript behavior: `onclick`, form submit, `window.open`, `showDialog`, iframe updates, synchronous Ajax, asynchronous Ajax.
- Conditions: session/request/transient variables, permission checks, readonly/disabled logic, feature flags.
- All `objectEvent` values and the parameters passed to each event.

Do not mark a tab complete until every JSP function is implemented in the new system or explicitly listed in the migration log as intentionally deferred.

## Internationalization

When JSP fields use keys, resolve them before designing the new UI.

Look for:

- `<fmt:message key="..."/>`
- `showNameKey`
- JS strings containing `<fmt:message ...>`
- XML metadata display keys

Resolve keys from:

- `WCS/config/workbench_strings_zh.properties`
- `WCS/config/workbench_strings_en.properties`

Record each field as `key -> zh -> en`. Preserve both Chinese and English in the new frontend i18n/config. If a key is missing or inconsistent, record it in the migration log.

## Backend Mapping

Map each old `objectEvent` to a new API.

- Locate the Spring Bean in `WCS/config/spring_web*.xml` by `objectName`.
- Map `objectEvent=Query` to `actQuery`, `objectEvent=ViewCase` to `actViewCase`, `objectEvent=ViewDetail` to `actViewDetail`, and similar WebAction method names.
- Trace WebAction into Handler, Helper, Service, Command, SQL, HBM, and entity code.
- Trace database dependencies through `*.hbm.xml`, table names, fields, HQL, SQL, `JdbcTemplateEx`, `HibernateTemplateEx`, and stored procedures.
- Prefer project-standard DTO + Controller + Service + Repository/JdbcTemplate patterns. Use native query or `JdbcTemplate` when the legacy SQL shape, performance, or Oracle-specific behavior justifies it.
- Table name  Map JPA:`references/wcs_base_hbm_migration_ledger.csv`
- Expose tab-specific APIs only when the existing task detail API does not already provide the needed data.
- Return the project `ApiResponse` format and keep request/response types explicit.

## Frontend Mapping

Map the old JSP tab to a new React tab component, not to an iframe.

- Keep the task detail shell responsible for reading backend `detail.tabPages`.
- Replace fuzzy URL detection with an explicit `tabPageCode -> component` registry.
- Let each tab component declare its own required inputs. Do not hardcode `taskId` as a universal route or prop.
- Pass values from the detail DTO when available; otherwise fetch tab data from a tab-specific API.
- Keep unregistered tabs visible but disabled or rendered as a clear "recognized but not migrated" placeholder.
- Reuse Ant Design Pro patterns already present in `wcs_frontend/src/features/case-manager/collection-tasks/`.
- Add frontend types and API functions beside the target feature unless a shared case-detail module already exists.

### Complex Editable Tab Structure (reference: `infoRepair`)

For tabs with CRUD, modals, and multiple sections, prefer the `infoRepair` layout over a single large `index.tsx`:

```text
features/tab-page/<tabSlug>/
  index.tsx              # Empty + Skeleton + compose Panel + Modals
  use<Tab>Tab.ts         # state, API calls, modal handlers
  <Tab>Panel.tsx         # main view (tables, forms, read-only blocks)
  components/            # RecordFormModal, FeedbackModal, RecordTableSection, ...
  api.ts / types.ts
  constants.ts           # enum code -> i18n key
  use<Tab>Labels.ts      # hook: t() -> labels / Select options
```

小型展示辅助（如 `formatLabel`）放在 `Panel` / `Modal` 内即可，不必单独抽 `utils.ts`。表格审计列按字段分列（如 `updateUser`、`updateTime`），与 `FeedbackModal` 历史表保持一致。

Also reuse `features/tab-page/styles.ts` (`useTabPageStyles`) for section headers and layout.

Backend write operations: `CurrentRequestContextService` in Service (not `X-User-Id` in Controller); error codes with module prefix (`INFO_REPAIR_*`); 

## SQL Update Rules

Update tab routing only after the tab is implemented and verified.

- Append SQL to `db_script/update_tab_page.sql`.
- Use `CT_TAB_PAGE_NEW` as the target table.
- Write one statement per migrated tab:

```sql
UPDATE CT_TAB_PAGE_NEW
   SET TAB_PAGE_URL = '<new-tab-route>'
 WHERE TAB_PAGE_CODE = '<tab-page-code>';
```

- Do not add SQL for tabs that still render placeholders.
- Do not force the new route to include `:taskId`; choose route/query parameters from the tab's real input contract.
- Keep legacy `TAB_PAGE_CODE` stable so `CT_TAB_PAGE_LINK` ordering and visibility rules remain compatible.

## Migration Log Checklist

Create or update a tab migration log under:

```text
docs/tab_page_migration_logs/{tab_page_code}_{tab_slug}.md
```

Include:

- Tab information: code, names, script description, old URL, new route, SQL status.
- Visibility rules: `CT_TAB_PAGE_LINK` type, case type, task category, position, SME flag, order.
- Legacy entrypoints: JSPs, caller JSPs, `objectName`, `objectEvent`, WebAction methods.
- Runtime parameters: values appended by callers and values actually consumed by the tab.
- JSP function inventory: fields, columns, buttons, links, dialogs, AJAX, import/export, validation, conditions.
- Internationalization inventory: key, Chinese value, English value, missing or inconsistent keys.
- New frontend entrypoints: tab registry key, component, route if any, API/types.
- New backend entrypoints: Controller, Service, DTO, Repository/JdbcTemplate queries, API list.
- Database dependencies and data access decision.
- Commenting status: class comments, method comments, and critical inline comments completed.
- Problems, deferrals, and verification checklist.

## Completion Criteria

A tab page migration is complete only when:

- The old `TAB_PAGE_URL` is parsed and every runtime parameter is accounted for.
- Every old JSP visible/triggerable function is implemented or explicitly deferred with reason.
- New frontend tab rendering uses the explicit `TAB_PAGE_CODE` registry.
- New backend APIs and DTOs exist for data not already available from the detail API.
- `db_script/update_tab_page.sql` contains an update for the migrated tab only.
- New or modified code includes required comments for classes, methods, and critical logic.
- The tab migration log records old evidence, new implementation, SQL status, deferrals, and verification results.
- Backend smoke tests and frontend build/type checks or targeted manual verification have been run, or any skipped verification is documented with reason.
