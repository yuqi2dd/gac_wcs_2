# 后端鉴权、日志和异常规范

## 鉴权

- 登录接口位于 `/login/**`。
- 登录成功返回 `accessToken`。
- 业务接口默认校验 `Authorization: Bearer <token>`。
- CORS 仅放行本地开发需要的来源和必要响应头。

## 日志

- 交易日志必须包含 `traceId`、用户、方法、URI、状态码和耗时。
- 日志不输出密码、token、密钥、数据库账号、密文。
- 业务失败记录可定位信息，不记录敏感数据。

## 异常

- 业务错误使用业务异常。
- 数据库异常由全局异常处理转换为统一响应。
- 未预期异常返回统一错误结构并带 `traceId`。
- 前端报错排查时，优先使用 `traceId` 关联后端日志。

## 配置类注释

Security、Filter、ExceptionHandler、DataSource 等配置类应有类描述，说明当前职责和影响范围。
