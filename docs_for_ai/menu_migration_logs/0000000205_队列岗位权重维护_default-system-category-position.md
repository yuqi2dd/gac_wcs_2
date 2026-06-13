# 队列岗位权重维护迁移日志

## 菜单信息

- MODEL_ID: `0000000205`
- 菜单名称: 队列岗位权重维护
- 新系统显示名: 队列岗位权重
- 旧 WCS URL: `base/categoryposition/categorylist.jsp?objectName=CategoryPosition&objectEvent=QueryCategory`
- 新 Angular 路由: `/default/system/category-position`
- 前端目录: `wcs_frontend/src/app/pages/system/category-position/`
- 后端入口: `CategoryPositionController` / `CategoryPositionService`
- 菜单来源: `SM_MODEL_NEW`

## 前端实现

- 路由定义在 `wcs_frontend/src/app/pages/system/system-routing.ts`。
- 页面沿用现有左树右表结构，左侧选择任务队列，右侧维护该队列下的岗位权重。
- 前端服务使用既有 `category-position.service.ts`，请求路径保持 `/category-position/*`。
- 本轮不改页面结构，只接通真实后端接口。

## 后端接口

统一响应结构为 `{ success, code, message, data, traceId, timestamp }`，成功 `code = 200`。

- `GET /category-position/categories`: 查询任务队列列表。
- `GET /category-position/list?taskCategoryId=...`: 查询指定队列下的岗位权重映射。
- `GET /category-position/pre-add?taskCategoryId=...`: 查询新增映射时可选岗位。
- `POST /category-position/create`: 新增队列岗位权重映射。
- `GET /category-position/detail/{taskCategoryId}/{positionId}`: 查询单条映射详情。
- `PUT /category-position/update/{taskCategoryId}/{positionId}`: 更新权重。
- `DELETE /category-position/delete/{taskCategoryId}/{positionId}`: 删除映射。

## 数据库依赖

- `TH_TASK_CATEGORY`: 任务队列表。
- `SM_POSITION`: 岗位表。
- `TH_TASK_CATEGORY_POSITION`: 队列与岗位映射表，使用字段 `TASK_CATEGORY_ID`、`POSITION_ID`、`POWER`。

## 迁移决策

- 复用现有 `TaskCategoryPosition` JPA entity，并补齐 `POWER` 字段映射。
- 新增时校验任务队列存在、岗位存在、映射不存在。
- 编辑只允许修改 `POWER`。
- `POWER` 范围统一限制为 `0-999` 整数，与前端输入规则保持一致。
- 候选岗位列表只返回当前队列尚未绑定的岗位。

## 问题记录

- 新菜单脚本已存在 `0000000205 -> /default/system/category-position`，本轮无需再改菜单 SQL。
- 旧系统页面名称为“队列岗位权重维护”，新系统菜单名已简化为“队列岗位权重”，日志里同时保留两者，避免后续对照时混淆。
- 前端页面与接口契约已先行存在，本轮重点是补齐真实后端而不是重做页面。

## 验证清单

- 登录后访问 `/home`，菜单“队列岗位权重”跳转到 `/default/system/category-position`。
- 左侧任务队列树能正常加载。
- 选择队列后右侧列表能显示当前映射。
- 新增时候选岗位不包含当前队列已绑定岗位。
- 新增重复映射返回业务错误。
- 编辑权重后列表刷新且新值生效。
- 删除映射后列表刷新，岗位重新出现在可选列表中。
- `POWER` 超出 `0-999` 时返回业务错误。
