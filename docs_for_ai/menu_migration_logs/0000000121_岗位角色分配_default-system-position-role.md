# 岗位角色分配迁移日志

## 菜单信息

- MODEL_ID: `0000000121`
- 菜单名称: 岗位角色分配
- 旧 WCS URL: `base/general/position/positionrole_mgr.jsp?objectName=TreeFromList&objectEvent=OrgPositonTree&org=TFS01CD000`
- 新 Angular 路由: `/default/system/position-role`
- 前端目录: `wcs_frontend/src/app/pages/system/position-role/`
- 后端入口: `PositionController` / `PositionService`
- 菜单来源: `SM_MODEL_NEW`

## 前端实现

- 路由定义在 `wcs_frontend/src/app/pages/system/system-routing.ts`，路径为 `position-role`。
- 页面复用岗位树组件，选择岗位后加载该岗位已分配角色。
- 前端继续使用 `wcs_frontend/src/app/pages/system/position/position.service.ts` 中的 `getRoles`、`updateRoles`。
- 弹窗查询可分配角色时复用 `/role/query`。

## 后端接口

统一响应结构为 `{ code, message, data, traceId }`，成功 `code = 200`。

- `GET /position/{positionId}/roles`: 查询岗位已分配角色。
- `PUT /position/{positionId}/roles`: 全量覆盖岗位角色。

查询返回字段：

- `roleId`
- `roleName`
- `roleNameEn`

更新请求字段：

- `roleIds: string[]`

## 数据库依赖

- `SM_POSITION`: 校验岗位是否存在。
- `SM_ROLE`: 校验角色是否存在，查询角色展示字段。
- `SM_ROLE_POSITION`: 维护岗位角色关系。
- `SM_ROLE_MODEL`: 岗位角色关系会间接影响 `/home` 菜单授权。
- `SM_MODEL_NEW`: `/home` 最终从新菜单表加载已授权菜单。

`SM_ROLE_POSITION` 插入只写：

- `POSITION_ID`
- `ROLE_ID`

## 迁移决策

- 岗位角色关系使用 `JdbcTemplate` 直接维护，不引入复杂 JPA 多对多关系。
- 更新接口采用全量覆盖：先删除该岗位旧角色，再插入请求中的 `roleIds`。
- `roleIds = null` 或空数组表示清空该岗位角色。
- 同一请求内重复 `roleId` 去重。
- 提交不存在的 `roleId` 时返回业务错误，不做部分写入。
- 旧 JSP 菜单 URL 在 `/home` 菜单转换中映射到 `/default/system/position-role`。

## 问题记录

- 访问 `/position/{positionId}/roles` 曾出现 `No static resource position/.../roles`。
- 排查结论：运行中的 8088 后端进程是旧版本，尚未加载新增 controller mapping。
- 处理方式：重启后端服务后接口 mapping 生效。
- 后续新增后端接口后，若日志显示 `NoResourceFoundException` 且代码中已有 mapping，优先确认运行进程是否已重启。

## 验证清单

- 登录后访问 `/home`，菜单中“岗位角色分配”的 URL 为 `/default/system/position-role`。
- 点击菜单进入岗位角色分配页面，左侧岗位树正常加载。
- 选择岗位后触发 `GET /position/{positionId}/roles`。
- 弹窗查询角色并新增后调用 `PUT /position/{positionId}/roles`。
- 删除角色关系后通过全量覆盖保存。
- 空数组保存可以清空岗位角色。
- 不存在岗位、不存在角色应返回业务错误。
- 重新登录或切换岗位后，菜单权限按新的岗位角色关系生效。
