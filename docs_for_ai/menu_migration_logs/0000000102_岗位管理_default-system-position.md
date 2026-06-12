# 岗位管理迁移日志

## 菜单信息

- MODEL_ID: `0000000102`
- 菜单名称: 岗位管理
- 旧 WCS URL: `base/general/position/uptreebeanfromlist.jsp?objectName=TreeFromList&objectEvent=OrgPositonTree&org=TFS01CD000`
- 新 Angular 路由: `/default/system/position`
- 前端目录: `wcs_frontend/src/app/pages/system/position/`
- 后端入口: `PositionController` / `PositionService`
- 菜单来源: `SM_MODEL_NEW`

## 前端实现

- 路由定义在 `wcs_frontend/src/app/pages/system/system-routing.ts`，路径为 `position`。
- 页面使用岗位树组件加载左侧树，选择岗位后加载岗位详情和子岗位列表。
- `PositionService` 是岗位 CRUD、岗位用户分配、岗位角色分配的共用前端服务。

## 后端接口

统一响应结构为 `{ code, message, data, traceId }`，成功 `code = 200`。

- `GET /position/tree`: 查询岗位树，返回扁平节点。
- `GET /position/detail/{positionId}`: 查询岗位详情。
- `POST /position/create`: 新增子岗位。
- `PUT /position/update/{positionId}`: 编辑岗位。
- `DELETE /position/delete/{positionId}`: 删除岗位。

树节点字段：

- `id`
- `parentId`
- `name`
- `nameEn`
- `desc`
- `isOutsource`

详情字段：

- `positionId`
- `positionName`
- `positionNameEn`
- `positionDesc`
- `parentPositionId`
- `isOutsource`

## 数据库依赖

- `SM_POSITION`: 岗位主表。
- `SM_USER_POSITION`: 删除岗位前检查是否存在用户绑定。
- `SM_ROLE_POSITION`: 删除岗位前检查是否存在角色绑定。

## 迁移决策

- 岗位 CRUD 复用 `SM_POSITION` JPA entity。
- 新增岗位必须指定存在的 `parentPositionId`，并继承父岗位 `ORG_ID`。
- 编辑岗位禁止把自己设为自己的父岗位。
- 删除岗位采用安全策略：
  - 存在子岗位时禁止删除。
  - 存在用户绑定时禁止删除。
  - 存在角色绑定时禁止删除。
  - 不自动清理关联关系。
- 旧 JSP 菜单 URL 在 `/home` 菜单转换中映射到 `/default/system/position`。

## 问题记录

- 旧 URL 中 `OrgPositonTree` 存在拼写历史问题，映射时按旧系统真实 URL 兼容。
- 岗位树接口返回扁平结构，由前端树组件组装展示。
- 岗位删除必须先解除岗位用户和岗位角色关系，否则后续菜单权限链路可能产生残留数据。

## 验证清单

- 登录后访问 `/home`，菜单中“岗位管理”的 URL 为 `/default/system/position`。
- 点击菜单进入岗位管理页面，左侧岗位树正常加载。
- 选择岗位后详情和子岗位列表刷新。
- 新增子岗位后树和子岗位列表刷新。
- 编辑岗位后详情和树节点名称刷新。
- 删除存在子岗位、用户绑定或角色绑定的岗位应返回业务错误。
- 删除无子岗位且无绑定的岗位成功。
