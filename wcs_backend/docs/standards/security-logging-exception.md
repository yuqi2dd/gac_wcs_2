# 后端鉴权、日志和异常规范

## 鉴权

- 登录接口位于 `/login/**`。
- 登录成功返回 `accessToken`。
- 业务接口默认校验 `Authorization: Bearer <token>`。
- CORS 仅放行本地开发需要的来源和必要响应头。

## 日志

- 交易日志必须包含 `traceId`、用户、方法、URI、状态码和耗时。
- 日志不输出密码、token、密钥、数据库账号、密文。
- 业务失败日志必须保留可定位信息，不记录敏感数据。
- 记录业务异常时，日志应同时带上 `traceId`、业务 `code` 和中文 `message`。

## 异常

- 业务错误统一使用 `WcsException`。
- `WcsException.code` 用于程序识别和排障检索，保持英文大写下划线风格，不做本地化。
- `WcsException.message` 必须是面向用户的简体中文，可直接返回前端展示。
- 前端默认直接展示后端返回的中文 `message`，不要在页面层重复写英文再翻译。
- 新增异常时，禁止提交英文用户提示或中英混用提示。
- **Tab 页模块**使用独立前缀（如 `INFO_REPAIR_BAD_REQUEST`），与 `docs/standards/tab-page-development.md` 保持一致。
- 数据库异常由全局异常处理转换为统一响应，外层返回文案使用中文。
- 未预期异常返回统一错误结构并带 `traceId`。
- 前端报错排查时，优先使用 `traceId` 关联后端日志。

## 配置类注释

- `Security`、`Filter`、`ExceptionHandler`、`DataSource` 等配置类应有类描述，说明当前职责和影响范围。
