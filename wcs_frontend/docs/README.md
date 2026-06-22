# WCS Frontend React AI 索引

开始修改 `wcs_frontend_react` 前，默认按这个顺序阅读：

1. `docs/README.md`
2. `docs/frontend-development-standards.md`
3. 任务详情 Tab：`docs/standards/tab-page-development.md`（仓库根目录）
4. `src/services/auth/**`
4. `src/requestErrorConfig.ts`
5. 目标页面对应的业务实现与服务层

## 优先文档

- `docs/frontend-development-standards.md`
  - React 项目的通用开发规范入口
  - 包含页面组件、Hook、服务层、复杂副作用的注释硬规则
  - 任务详情 Tab 页
- `docs/standards/tab-page-development.md`
  - 本工程 Tab 页速查（链接至仓库根目录完整规范）
- `docs/standards/wcs-migration-workflow.md`
  - 页面迁移前后的默认执行顺序与检查项
- `docs/standards/tab-page-development.md`（仓库根目录）
  - 任务详情 Tab 页前后端目录与硬规则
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
- 菜单、按钮、提示、空态、表格工具栏文案统一走 `react-i18next`
- 页面必须实现国际化，不允许新增只支持单语言的页面
- 中文作为 key，统一写法 `t('中文')`
- 操作列如果超出列宽，优先去掉 icon，默认使用文本按钮
- 新增页面、组件、Hook、服务函数和复杂逻辑时必须补齐中文注释

## 任务详情 Tab 页

- 规范全文：`docs/standards/tab-page-development.md`（仓库根目录）
- 迁移技能：`docs/skills/wcs-tab-page-migration/SKILL.md`
- **复杂可编辑 Tab 参考**：`src/features/tab-page/infoRepair/`（index → hook → panel → modals）
- 公共样式：`src/features/tab-page/styles.ts`
- 注册表：`src/features/tab-page/registry.tsx`
- 枚举 i18n：`constants.ts`（code→key）+ `use<Tab>Labels.ts`；表格审计列分为 `updateUser`、`updateTime`

## 当前参考实现

- `src/features/system-admin/model-type`
- `src/features/system-admin/model`
- `src/features/system/user`
- `src/features/system/position`
- `src/features/system/role`
- `src/features/tab-page/infoRepair`（任务详情 Tab 模板）
