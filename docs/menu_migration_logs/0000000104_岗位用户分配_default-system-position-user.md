# 岗位用户分配迁移日志

## 菜单信息

- MODEL_ID: `0000000104`
- 菜单名称: 岗位用户分配
- 旧 WCS URL: `base/general/position/positionuser_mgr.jsp?objectName=TreeFromList&objectEvent=OrgPositonTree&org=TFS01CD000`
- 新 Angular 路由: `/default/system/position-user`
- 前端目录: `wcs_frontend/src/app/pages/system/position-user/`
- 后端入口: `PositionController` / `PositionService`
- 菜单来源: `SM_MODEL_NEW`

## 前端实现

- 路由定义在 `wcs_frontend/src/app/pages/system/system-routing.ts`，路径为 `position-user`。
- 页面复用岗位树组件，选择岗位后加载该岗位已分配用户。
- 前端继续使用 `wcs_frontend/src/app/pages/system/position/position.service.ts` 中的岗位服务方法。
- 弹窗查询未分配用户时复用用户管理查询能力。

## 后端接口

统一响应结构为 `{ code, message, data, traceId }`，成功 `code = 200`。

- `GET /position/{positionId}/users`: 查询岗位已分配用户。
- `PUT /position/{positionId}/users`: 全量覆盖岗位用户。
- `POST /position/{positionId}/users/add`: 增量新增岗位用户。
- `DELETE /position/{positionId}/users/delete/{userId}`: 删除单个岗位用户关系。
- `PUT /position/{positionId}/users/update-power/{userId}`: 修改岗位用户权重。

查询返回字段：

- `userId`
- `employeeNum`
- `userNameCn`
- `userNameEn`
- `phoneNum`
- `power`

## 数据库依赖

- `SM_POSITION`: 校验岗位是否存在。
- `SM_USER`: 校验用户是否存在，查询用户展示字段。
- `SM_USER_POSITION`: 维护岗位用户关系。

当前真实库 `SM_USER_POSITION` 写入字段为：

- `POSITION_ID`
- `USER_ID`
- `POWER`

不要写入 `CAPACITY`。前端或请求 DTO 可以兼容 `capacity` 字段，但当前插入 SQL 不使用该列。

## 迁移决策

- 岗位用户关系使用 `JdbcTemplate` 直接维护，不引入复杂 JPA 多对多关系。
- 新增分配默认 `power = 1`。
- 全量覆盖接口兼容 `users: [{ userId, power }]` 和 `userIds: string[]`。
- 同一请求内重复 `userId` 去重。
- 删除不存在的岗位用户关系按幂等处理，不报错。
- 修改权重只更新 `POWER`。
- 旧 JSP 菜单 URL 在 `/home` 菜单转换中映射到 `/default/system/position-user`。

## 问题记录

- 新增岗位用户时曾出现 `BadSqlGrammarException`，原因是 SQL 写入 `CAPACITY`，但真实 `SM_USER_POSITION` 表没有该字段。
- 修复后插入语句改为 `insert into SM_USER_POSITION (POSITION_ID, USER_ID, POWER) values (?, ?, ?)`。
- 后续迁移旧关系表时必须先确认真实库字段，不能完全按初稿 DTO 或旧假设写 SQL。

## 验证清单

- 登录后访问 `/home`，菜单中“岗位用户分配”的 URL 为 `/default/system/position-user`。
- 点击菜单进入岗位用户分配页面，左侧岗位树正常加载。
- 选择岗位后触发 `GET /position/{positionId}/users`。
- 新增用户后列表刷新，数据库只写 `POSITION_ID`、`USER_ID`、`POWER`。
- 修改 `power` 后列表刷新。
- 删除岗位用户关系后列表刷新。
- 不存在岗位、不存在用户、负数权重应返回业务错误。
