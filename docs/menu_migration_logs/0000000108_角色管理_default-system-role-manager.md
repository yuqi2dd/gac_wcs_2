# 角色管理迁移日志

## 菜单信息

- MODEL_ID: `0000000108`
- 菜单名称: 角色管理
- 旧 WCS URL: `base/role/rolelist.jsp?objectName=Role&objectEvent=Query`
- 新 Angular 路由: `/default/system/role-manager`
- 前端目录: `wcs_frontend/src/app/pages/system/role/`
- 后端入口: `RoleController` / `RoleService`，菜单授权依赖 `ModelController` / `ModelService`
- 菜单来源: `SM_MODEL_NEW`

## 前端实现

- 路由定义在 `wcs_frontend/src/app/pages/system/system-routing.ts`，路径为 `role-manager`。
- 菜单授权页面路由为 `/default/system/role-model/:roleId`，它不是独立菜单，归入角色管理迁移范围。
- 角色列表使用 `/role/query`。
- 授权弹窗使用 `/model/query` 查询可授权菜单。

## 后端接口

统一响应结构为 `{ code, message, data, traceId }`，成功 `code = 200`。

角色 CRUD：

- `POST /role/query`: 角色分页查询，支持 `roleId`、`roleName` 模糊过滤。
- `GET /role/detail/{roleId}`: 角色详情。
- `POST /role/create`: 新增角色。
- `PUT /role/update/{roleId}`: 编辑角色。
- `DELETE /role/delete/{roleId}`: 删除角色。

角色菜单授权：

- `GET /role/{roleId}/models`: 查询角色已授权菜单。
- `PUT /role/{roleId}/models`: 全量覆盖角色菜单授权。

菜单模型查询：

- `POST /model/query`: 从 `SM_MODEL_NEW` 查询已迁移菜单，供授权页面使用。

## 数据库依赖

- `SM_ROLE`: 角色主表。
- `SM_ROLE_MODEL`: 角色菜单授权关系。
- `SM_ROLE_POSITION`: 角色岗位绑定关系。
- `SM_MODEL_NEW`: 新菜单表，授权时校验 `modelIds` 是否存在。
- `CT_MODEL_TYPE`: 菜单类型，用于 `/model/query` 排序和展示。

`SM_ROLE_MODEL.AUTH` 默认写 `1`，菜单加载只依赖 `ROLE_ID + MODEL_ID` 授权链路。

## 迁移决策

- 新增角色时 `roleId` 必填且不可重复。
- 编辑角色不允许修改 `roleId`。
- 删除角色时，如果存在岗位绑定或菜单授权，禁止删除，提示先解除关联。
- 角色菜单授权采用全量覆盖：先删除旧授权，再插入提交的 `modelIds`。
- `/model/query` 只保证角色授权弹窗可用，不实现完整菜单模型管理闭环。
- 旧 JSP 菜单 URL 在 `/home` 菜单转换中映射到 `/default/system/role-manager`。

## 问题记录

- 点击一次角色菜单曾触发两次 `/role/query`：原因是页面初始化手动查询与表格 `nzQueryParams` 同时触发，修复为保留表格查询入口。
- 角色菜单授权必须使用 `SM_MODEL_NEW`，不能继续校验旧 `SM_MODEL`，否则新路由授权无法生效。
- `/home` 菜单加载链路为 `SM_ROLE_POSITION -> SM_ROLE_MODEL -> SM_MODEL_NEW`，修改角色授权后需要重新登录或切换岗位验证菜单变化。

## 验证清单

- 登录后访问 `/home`，菜单中“角色管理”的 URL 为 `/default/system/role-manager`。
- 点击菜单进入角色管理页面，只触发一次 `/role/query`。
- 验证角色查询、详情、新增、编辑、删除。
- 删除已绑定岗位或菜单的角色应返回业务错误。
- 点击“菜单授权”进入 `/default/system/role-model/{roleId}`。
- 新增、移除授权菜单后刷新列表正确。
- 重新登录或切换岗位后，菜单权限按新授权生效。
