# AGENTS.md — WCS React Frontend

## 项目真相

- 技术栈：React 19 + Umi Max + Ant Design Pro v6 + ProComponents
- 业务代码在 `src/features/<domain>/<feature>/`（`api.ts` / `types.ts` / `index.tsx` + 可选 `components/`）
- `src/pages/**` 仅为薄路由 re-export：`export { default } from '@/features/...'`
- HTTP：`@/shared/http`（`getApi`/`postApi`/`adaptItemsPage`/`adaptPageInfo`）
- L1 CRUD：`@/shared/crud` 的 `CrudPage`（禁止再复制一套 modal/view 状态机）
- 下载：`@/utils/file` 的 `downloadBlob` / `parseContentDisposition`
- 权限：`menu-permission-map.ts` 表驱动 → `derivePermissions`；`access.ts` 暴露 `canView*` / `canManage*`
- 鉴权与菜单：`src/services/auth` + 后端 `GET /home` 的 `menuMap`（旧 JSP 并行期）

## 禁止

- 不要按 Ant Design Pro 模板写 `src/pages/**/service.ts` + `_mock.ts` 作为业务页模式
- 不要编辑 `src/services/ant-design-pro/`（OpenAPI 生成的 Pro demo，不是 WCS API）
- 不要把 Cloudflare Worker / 根目录 `mock/` 当成 WCS 业务 mock
- 不要在未更新 `menu-permission-map.ts` + SQL + routes + access 的情况下声称菜单已迁完

## 菜单迁移必读

1. `docs/standards/wcs-migration-workflow.md`
2. `docs/skills/wcs-menu-migration/SKILL.md`
3. `docs/standards/menu-complexity-tiers.md`
4. `docs/migration/README.md`（进度 ledger）

校验：

```bash
npm run check:menu-wiring
npm run gen:migration-ledger
```

（脚本在仓库根目录 `scripts/migration/`，也可直接 `node ../scripts/migration/...`）
