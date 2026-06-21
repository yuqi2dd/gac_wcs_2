# Agent Guide

This backend is intentionally a migration framework, not a greenfield rewrite.

## Default Reading Order

Before changing backend code, read these references when they exist:

1. `docs_for_ai/README.md`
2. `wcs_backend/docs_for_ai/README.md`
3. Relevant `docs_for_ai/menu_migration_logs/{MODEL_ID}_{model_name}_{route_slug}.md`
4. Target Controller, Service, DTO, entity, repository, and SQL/script files

## Working Principles

- Preserve WCS business behavior first.
- Prefer moving old service/helper/entity/hbm code in small slices over rewriting broad domains.
- Keep new API boundaries explicit: REST controllers accept DTOs and return `ApiResponse`.
- Use UTF-8 as the default encoding for new or modified backend source files, resources, scripts, and documentation.
- Never commit real database hosts, usernames, passwords, private keys, or JWT secrets.
- Do not migrate old JSP rendering or Struts navigation.
- Treat code comments as required deliverables, not optional polish.
- New or modified backend classes, public methods, transaction methods, and high-risk logic must include Chinese comments that explain responsibility, business intent, and side effects.
- Key branches, state transitions, calculations, and non-obvious data handling must include inline Chinese comments that explain why the logic is written this way.
- Keep migration history and old-menu context in `docs_for_ai/menu_migration_logs/`, not in code comments.

## Module Ownership

- Put shared configuration, database access, legacy adapters, common exceptions, API response types, and reusable migrated business code in `wcs_base`.
- Put REST controllers, web DTOs, JWT/security configuration, Swagger, and filters in `wcs_web`.
- Put only future batch bootstrapping in `wcs_batch` until batch migration is explicitly requested.

## Old WCS Code Migration Checklist

1. Identify one old `WebAction` capability and the frontend workflow that will call it.
2. Move only the needed entity/hbm/service/helper/utils into `wcs_base`.
3. Add or extend compatibility adapters only for methods the migrated code actually uses.
4. Create a REST controller in `wcs_web` with DTOs that model the frontend contract.
5. Add tests for context startup, security, transaction/logging path, and the migrated business behavior.
6. Keep SQL and table interactions compatible with the shared Oracle database because old WCS and the new system will run in parallel.
7. Before finishing, verify that class comments, method comments, and critical inline comments were added or updated together with the code change.

## Validation Commands

```powershell
$env:JAVA_HOME='D:\software\jdk21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
cd D:\IdeaProjects\worldline\wcs_codex\wcs_backend
mvn clean verify
```

For a single module:

```powershell
mvn -pl wcs_web -am test
```
