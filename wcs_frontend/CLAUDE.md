# CLAUDE.md

## Project

WCS React frontend (`wcs_frontend`) — React 19 / Umi Max / Ant Design Pro v6，承接旧 JSP WCS 菜单迁移。  
包名可能仍显示 `wcs_frontend_react`，目录以 `wcs_frontend` 为准。

## Commands

`npm start` (dev+mock), `npm run dev` (no mock → proxy 真实 backend), `npm run build`, `npm run lint` (Biome+tsc), `npm run test` (Vitest), `npx antd lint ./src`.

Migration tooling（仓库根目录）:

- `node ../scripts/migration/check-menu-wiring.mjs`
- `node ../scripts/migration/generate-progress-ledger.mjs`

也可在本包使用 `npm run check:menu-wiring` / `npm run gen:migration-ledger`。

## Critical Rules

- **业务页在 `src/features/`**，`src/pages/` 只做薄 re-export
- **HTTP 用 `@/shared/http`**，不要为每个 WCS API 手写 unwrap 样板
- **L1 CRUD 用 `@/shared/crud` 的 `CrudPage`**
- **导出用 `@/utils/file` 的 `downloadBlob`**
- **新菜单权限写 `src/services/auth/provider/menu-permission-map.ts`**，不要在 `derivePermissions` 里堆 `if (hasUrl)`
- **Never edit `src/services/ant-design-pro/`** — Pro OpenAPI demo，不是 WCS
- **Biome only** — no ESLint/Prettier
- **`Always `npx antd info <Component>` before writing antd code**
- **`npm run simple` is irreversible** — commit first
- TypeScript strict · Node ≥ 22 · `package-lock.json`

## Architecture Essentials

**Config**: `config/config.ts`, `config/routes.ts`（`access` 门控菜单可见性）。

**Auth**: `src/services/auth` + `getInitialState`；登录后 `/home` → `menuMap` → `derivePermissions` → `access.ts`。

**i18n**: `react-i18next`，文案用 `t('中文')` 作 key（迁移硬规则）。

**Mock**: 根 `mock/` 与 Cloudflare Worker 是 Pro 演示；业务联调使用 `npm run dev` + `localhost:8088`。

## AI Skills

- `.claude/skills/antd` — Ant Design CLI
- `.claude/skills/pro-upgrade` — Pro 模板升级（非菜单迁移）
- 仓库级菜单迁移：`docs/skills/wcs-menu-migration/`

## Behavioral guidelines

Think before coding · Simplicity first · Surgical changes · Goal-driven execution.  
不要假设旧文档里的 “Angular” 路径；当前目标是 React `features/`。
