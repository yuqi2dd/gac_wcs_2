# 权限模型演进说明

## 现状（已落地）

- 后端按 `SM_MODEL_NEW` + 岗位角色授权，`GET /home` 返回 `menuMap`（URL 树）。
- 前端用表驱动规则 [`menu-permission-map.ts`](../../wcs_frontend/src/services/auth/provider/menu-permission-map.ts) 将 URL（及少量旧 JSP matcher）映射为 `.view` / `.manage` / `.execute` 权限码。
- `derivePermissions` 只做匹配；`access.ts` 暴露路由 `access` 字段。
- 接线校验：`node scripts/migration/check-menu-wiring.mjs`。

## 中期目标

后端 `/home`（或独立 `/permissions`）直接下发 `permissionCodes: string[]`，前端：

1. 不再根据 URL 猜测权限；
2. `menu-permission-map.ts` 退化为兼容层或删除；
3. 菜单可见性仍可由 `menuMap` 驱动，按钮级权限用 codes。

迁移期新菜单仍必须同时更新 SQL、routes、access、permission-map，直到后端下发就绪。
