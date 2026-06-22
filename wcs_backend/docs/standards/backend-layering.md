# 后端分层规范

## 模块职责

- `wcs_base`: 放公共基础能力，避免依赖 Web 层。
- `wcs_web`: 放对外 HTTP 接口、Web DTO、鉴权、异常处理、Swagger、过滤器。
- `wcs_batch`: 只放批处理相关启动和任务代码。

## 包职责

- `controller`: 只处理 HTTP 入参、调用 Service、返回统一响应。
- `service`: 放业务流程、事务边界、权限或关系维护逻辑。
- `dto`: 放前端接口契约，不直接复用数据库 entity 作为接口返回。
- `entity`: 放 JPA 实体。
- `repository`: 放 JPA repository 或明确的只读查询。
- `config`: 放框架配置，配置类应说明影响范围。

## Tab 页包（`tabpage`）

任务详情动态 Tab 位于 `wcs_web/.../tabpage/<tabSlug>/`：

| 类 | 职责 |
|----|------|
| `*TabController` | `/case-manager/tabs/<slug>` 路由，无业务逻辑 |
| `*TabService` | 事务、校验、Entity→DTO、`CurrentRequestContextService` |
| `*TabDto` | 嵌套 record 分区返回 |
| `*TabRequests` | 写请求 record 容器 |

完整约定见 `docs/standards/tab-page-development.md`；参考 `tabpage/inforepair`。

## 依赖方向

- Controller 依赖 Service。
- Service 依赖 Repository、JdbcTemplate 或基础服务。
- DTO 不依赖 Controller。
- `wcs_base` 不依赖 `wcs_web`。

## 变更原则

- 优先保持现有模块风格。
- 不为单个简单接口新增过度抽象。
- 对共享逻辑的改动必须评估已有页面调用。
