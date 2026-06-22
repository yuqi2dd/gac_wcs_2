# 后端 REST API 规范

## Controller

- 类级别使用清晰的业务路径，例如 `/user`、`/position`、`/role`。
- Controller 不写业务逻辑，只做参数接收、基础注解和统一响应。
- 新接口默认需要登录，除非明确属于 `/login/**`、health 或 Swagger。

## DTO

- 请求和响应使用 DTO。
- 字段名以当前前端契约为准。
- 字段含义不直观时补中文字段注释。
- 不把 JPA entity 直接返回给前端。

## 响应

- 统一返回 `ApiResponse`。
- 成功响应 `code = 200`。
- 业务失败抛业务异常，由全局异常处理转换响应。

## 路径命名

- 列表查询：`POST /module/query`
- 详情：`GET /module/detail/{id}`
- 新增：`POST /module/create`
- 更新：`PUT /module/update/{id}`
- 删除：`DELETE /module/delete/{id}`
- 关系查询：`GET /module/{id}/relations`
- 关系覆盖：`PUT /module/{id}/relations`

## 方法注释

public API 方法建议写 Javadoc，说明：

- 方法用途。
- 关键入参。
- 返回数据。
- 主要失败条件。
