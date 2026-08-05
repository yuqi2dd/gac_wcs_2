# 菜单和路由规范

## 菜单数据

- 已迁移菜单使用 `SM_MODEL_NEW` 作为菜单来源。
- `MODEL_ID`、菜单名称、菜单类型等基础字段应从原菜单数据继承。
- `MODEL_URL` 写新 React 路由（与 `wcs_frontend/config/routes.ts` 一致）。
- `ICON` 使用前端可识别的图标名。

## 路由格式

- 菜单 URL 使用 `SM_MODEL_NEW.MODEL_URL` 中的有效业务路由，例如 `/system/user`。
- React 子路由保持业务域分组，例如 `system/user`、`system/position`。
- 新菜单脚本、前端路由、`menu-permission-map.ts` 必须对齐；提交前跑 `node scripts/migration/check-menu-wiring.mjs`。

## 首页菜单

- `/home` 根据当前用户和岗位返回：
  - `positions`
  - `position`
  - `menuMap`
  - `businessDate`
- 岗位切换后必须按新岗位重新加载菜单。
- 前端缓存菜单时必须以岗位为维度，避免渲染上一个岗位的菜单。

## 菜单脚本

- `db_script/init_sm_model_new_menu.sql` 只维护已迁移菜单。
- 新增菜单时同时记录 `MODEL_ID`、菜单名称、新路由和图标。
- 脚本字段不要无关改动，避免影响未迁移菜单。

## 菜单迁移日志

- 一个菜单对应一个 Markdown 文件。
- 文件命名：`{MODEL_ID}_{model_name}_{route_slug}.md`。
- `route_slug` 由新路由去掉开头 `/` 后将 `/` 替换为 `-`。
