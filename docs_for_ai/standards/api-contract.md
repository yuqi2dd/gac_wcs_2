# API 契约规范

## 统一响应

业务接口统一返回：

```json
{
  "code": 200,
  "message": "success",
  "data": {},
  "traceId": "..."
}
```

- 成功固定 `code = 200`。
- 业务失败返回非 200 code，并提供可展示的 `message`。
- 异常响应必须带 `traceId`，便于前端错误和后端日志关联。

## 鉴权和请求头

- 登录成功返回 `accessToken`。
- 前端请求头使用 `Authorization: Bearer <accessToken>`。
- 前端公共请求头携带：
  - `X-User-Id`
  - `X-Position-Id`
- `/login/**` 放行，其余业务接口默认需要 JWT。

## 分页约定

分页列表优先返回：

```json
{
  "list": [],
  "total": 0,
  "page": 1,
  "size": 10
}
```

- 前端查询参数保留当前页面已有字段命名。
- 后端 DTO 负责适配前端契约，不把数据库字段直接暴露给页面。

## HTTP 方法

- 查询列表：`POST /xxx/query`
- 查询详情：`GET /xxx/detail/{id}`
- 新增：`POST /xxx/create`
- 更新：`PUT /xxx/update/{id}`
- 删除：`DELETE /xxx/delete/{id}`
- 覆盖型关系保存：`PUT /xxx/{id}/relations`

## 错误处理

- 参数错误、数据不存在、删除受限等使用业务异常。
- 数据库异常由全局异常处理统一转换响应。
- 日志不输出密码、token、密钥、数据库账号、密文等敏感信息。
