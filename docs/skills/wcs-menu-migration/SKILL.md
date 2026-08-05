---
name: wcs-menu-migration
description: Migrate one legacy WCS menu from the old JSP/Spring WebAction system into the new React wcs_frontend and Spring Boot wcs_backend. Use when Codex is asked to migrate, inspect, plan, document, or verify a WCS menu, including tracing old MODEL_ID/MODEL_URL/objectName/objectEvent, JSP page functionality, workbench_strings internationalization keys, backend APIs, frontend routes, menu SQL, menu-permission-map, and menu migration logs.
---

# WCS Menu Migration

Use this skill for one menu at a time. Treat `WCS/` as read-only source evidence and implement only in `wcs_frontend`, `wcs_backend`, `db_script`, and `docs/menu_migration_logs`.

## Required Reading

Read in this order before changing code:

1. `docs/README.md`
2. `docs/standards/wcs-migration-workflow.md`
3. `WCS/README.md`
4. `docs/standards/api-contract.md`
5. `docs/standards/backend-data-access.md`
6. `docs/standards/menu-routing.md`
7. `docs/standards/commenting.md`
8. Target frontend/backend `docs/README.md` when editing that side.
9. Existing menu migration log, if present.

## Commenting Requirement

Treat comments as part of the migration deliverable.

- New frontend pages, components, hooks, services, and complex state logic must include Chinese comments for responsibilities and hard-to-follow behavior.
- New backend classes, public methods, transaction methods, and high-risk logic must include Chinese comments for responsibilities, input/output meaning, and side effects.
- Critical branches, calculations, state transitions, fallback behavior, and non-obvious mappings must include inline comments that explain why the logic exists.
- Do not submit migrated code that only works functionally but leaves classes, methods, or critical logic undocumented.

## Menu Discovery

Start from `旧系统菜单l.sql`.

- Locate by `MODEL_ID` or menu name.
- Record `MODEL_ID`, `MODEL_TYPE_ID`, `MODEL_NAME`, `MODEL_URL`, `MODEL_NAME_ENG`, `MODEL_KEY`.
- Parse `MODEL_URL` into JSP path, `objectName`, `objectEvent`, and query parameters.
- Decide the new route using the active route groups in `db_script/init_sm_model_new_menu.sql`, for example `/<domain>/<feature>`.
- Check `db_script/init_sm_model_new_menu.sql` for existing migrated menu data.

Useful commands:

```powershell
rg -n "MODEL_ID|菜单名称|objectName|objectEvent" "旧系统菜单l.sql"
rg -n "objectName|objectEvent" WCS\war -g "*.jsp"
rg -n "<bean id=\"ObjectNameWebAction\"|ObjectName" WCS\config WCS\src WCS\app_src
```

## Legacy JSP Inventory

Inventory the entry JSP and all directly reachable JSPs, dialogs, result pages, iframe targets, and export/download pages.

Capture every visible or triggerable function:

- Search fields, hidden fields, default values, validation, reset, sort, pagination.
- Table columns, detail fields, enum labels, formatting, totals, selected rows.
- Buttons and links: query, create, edit, delete, detail, save, back, assign, authorize, import, export, print, download.
- JavaScript behavior: `onclick`, form submit, `window.open`, `showModalDialog`, iframe updates, synchronous Ajax, asynchronous Ajax.
- Conditions: session/request/transient variables, permission checks, readonly/disabled logic, feature flags.
- All `objectEvent` values and the parameters passed to each event.

Do not mark a menu complete until every JSP function is implemented in the new system or explicitly listed in the migration log as intentionally deferred.

## Internationalization

When JSP fields use keys, resolve them before designing the new UI.

Look for:

- `<fmt:message key="..."/>`
- `showNameKey`
- JS strings containing `<fmt:message ...>`
- XML metadata display keys

Resolve keys from:

- `references/workbench_strings_zh.properties`

Record each field as `key -> zh -> en`. Preserve both Chinese and English in the new frontend i18n/config. If a key is missing or inconsistent, record it in the menu migration log.

## Backend Mapping

Map each old `objectEvent` to a new API.

- Locate Spring Bean in `WCS/config/spring_web*.xml`.
- Map `objectEvent=Query` to `actQuery`, `objectEvent=PreAdd` to `actPreAdd`, and so on.
- Trace WebAction into Handler/Helper/Service/Command code.
- Trace entities through `*.hbm.xml`, table names, fields, HQL, SQL, `JdbcTemplateEx`, `HibernateTemplateEx`, and stored procedures.
- Prefer project-standard JPA repositories for clear CRUD. Use native query or `JdbcTemplate` only when the legacy query shape, performance, or Oracle-specific behavior justifies it.
- Table name  Map JPA:`references/wcs_base_hbm_migration_ledger.csv`
- Expose DTO-based APIs and return the project `ApiResponse` format.
- Old `ListEnum.xml` entries are carried by the existing `EnumLoader` plus `wcs_backend/wcs_base/src/main/resources/enums/ListEnum.xml` (copy missing definitions on demand; map `id`→`value`, `value`→`label`). Details: `docs/standards/wcs-migration-workflow.md`.

## Frontend Mapping

Map the old JSP page set to a new React feature under `wcs_frontend`.

- Place pages under `wcs_frontend/src/features/<domain>/<feature>/` with a thin `src/pages/` route entry.
- Register route in `config/routes.ts` so it matches `SM_MODEL_NEW.MODEL_URL`.
- Add permission rules in `src/services/auth/provider/menu-permission-map.ts` and `access.ts` flags as needed.
- Put HTTP calls and types in the feature `api.ts` / `types.ts` via `@/shared/http`.
- **L1 CRUD**: use `CrudPage` from `@/shared/crud` (do not copy-paste modal/view state machines).
- **L2 export**: use `downloadBlob` from `@/utils/file`.
- Prefer Ant Design and ProComponents for UI: https://ant.design/components/ and https://procomponents.ant.design/components (`PageContainer`, `ProTable`, `ModalForm` / `DrawerForm`, etc.).
- Classify the menu with `docs/standards/menu-complexity-tiers.md` before coding.
- Implement all old visible functions or log explicit deferrals.
- Run `node scripts/migration/check-menu-wiring.mjs` before marking complete.

## Migration Log Checklist

Create or update:

```text
docs/menu_migration_logs/{MODEL_ID}_{model_name}_{route_slug}.md
```

Include:

- Menu information: old URL, new route, menu SQL status.
- Legacy entrypoints: JSPs, `objectName`, `objectEvent`, WebAction methods.
- JSP function inventory: fields, columns, buttons, links, dialogs, AJAX, import/export, validation, conditions.
- Internationalization inventory: key, Chinese value, English value, missing or inconsistent keys.
- Enum / dictionary: old enum name, type (`manual` / `ResourceManual` / `sql`), new handoff via `EnumLoader` + `ListEnum.xml` (or explicit non-ListEnum API), Service call site.
- New frontend entrypoints: route, page directory, service, config, i18n.
- New backend entrypoints: Controller, Service, DTO, Repository, API list.
- Database dependencies and data access decision.
- Commenting status: class comments, method comments, and critical inline comments completed.
- Problems, deferrals, and verification checklist.

## Completion Criteria

A menu migration is complete only when:

- Menu SQL, React route, frontend page, backend API, permission map, and migration log agree.
- Every old JSP visible/triggerable function is implemented or explicitly deferred with reason.
- All JSP i18n keys used by migrated UI are resolved from old zh/en properties or logged as missing.
- New or modified code includes required comments for classes, methods, and critical logic.
- Backend smoke tests and frontend build or targeted manual verification have been run, or any skipped verification is documented with reason.
