# WCS Frontend React AI 索引

开始修改 `wcs_frontend` 前，默认按这个顺序阅读：

1. `AGENTS.md`（本包 AI 入口）
2. `docs/README.md`
3. `docs/frontend-development-standards.md`
4. `../../docs/migration/README.md`（菜单进度 ledger）
5. `../../docs/standards/menu-complexity-tiers.md`
6. `src/services/auth/**`
7. `src/requestErrorConfig.ts`
8. 目标页面对应的业务实现与服务层

## 优先文档

- `docs/frontend-development-standards.md`
  - React 项目的通用开发规范入口
  - 包含页面组件、Hook、服务层、复杂副作用的注释硬规则
- `docs/standards/wcs-migration-workflow.md`
  - 页面迁移前后的默认执行顺序与检查项
- `src/services/auth/**`
  - 登录、会话恢复、岗位切换、修改密码、登出
- `src/requestErrorConfig.ts`
  - 401 处理、请求头注入、全局错误处理
- `src/locales/index.ts`
  - 中文 key 国际化、ProComponents 通用文案接管

## 当前项目约束

- 登录、会话恢复、401 清会话、岗位切换都统一走 `src/services/auth/**`
- 请求层统一负责 token、`X-User-Id`、`X-Position-Id` 注入
- 真实接口统一响应默认先拆 `ApiResponse.data`
- 业务页面优先落在 `src/features/**`
- `src/pages/**` 只作为路由入口或薄包装
- L1 CRUD 优先用 `@/shared/crud` 的 `CrudPage`；分页用 `adaptItemsPage`/`adaptPageInfo`；导出用 `downloadBlob`
- 新菜单权限写 `src/services/auth/provider/menu-permission-map.ts`，并跑 `npm run check:menu-wiring`
- UI 尽量使用 Ant Design / ProComponents：https://ant.design/components/ 、https://procomponents.ant.design/components
- 菜单、按钮、提示、空态、表格工具栏文案统一走 `react-i18next`
- 页面必须实现国际化，不允许新增只支持单语言的页面
- 中文作为 key，统一写法 `t('中文')`
- 操作列如果超出列宽，优先去掉 icon，默认使用文本按钮
- 新增页面、组件、Hook、服务函数和复杂逻辑时必须补齐中文注释

## 当前参考实现

- `src/features/system-admin/model-type`
- `src/features/system-admin/model`
- `src/features/system/user`
- `src/features/system/position`
- `src/features/system/role`
