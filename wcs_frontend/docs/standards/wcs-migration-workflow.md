# WCS Migration Workflow

本索引用于迁移 `wcs_frontend_react` 页面时的默认执行顺序与检查项。

## 开始迁移前

默认先阅读以下内容：

1. `docs/README.md`
2. `docs/frontend-development-standards.md`
3. `src/services/auth/**`
4. `src/requestErrorConfig.ts`
5. 目标业务域下现有 `src/features/**` 实现

## 迁移硬规则

- 新页面必须实现国际化，不允许新增只支持单语言的页面。
- 国际化统一使用 `react-i18next`，并使用 `t('中文')` 作为默认写法。
- 业务实现优先落在 `src/features/**`，`src/pages/**` 只作为路由入口或薄包装。
- 登录、会话恢复、401 清会话、岗位切换、修改密码统一走现有认证与请求层。
- 页面不得直接耦合旧 Angular 登录协议、token 存储细节或重复实现请求拦截逻辑。
- 操作列默认使用文本按钮，不默认加 icon。
- 如果操作列按钮超出列宽，必须先去掉 icon，而不是继续压缩列宽。

## 迁移完成后检查

- 菜单、按钮、提示、空态、弹窗标题、表格工具栏文案都已接入国际化。
- 通用文案如 `查询`、`重置`、`请输入`、`请选择` 使用统一 i18n。
- 页面结构清晰分层，避免把查询、表格、弹窗、请求混写在同一块。
- 全局能力如主题、语言、页头状态、页脚、岗位切换复用现有基座实现。

## 任务详情 Tab 页迁移

Tab 页不在菜单迁移日志中单独闭环时，额外阅读：

1. `docs/skills/wcs-tab-page-migration/SKILL.md`
2. `docs/standards/tab-page-development.md`
3. `docs/tab_page_migration_logs/` 下对应 Tab 日志

完成后检查：

- 已在 `registry.tsx` 注册 `tabPageCode`。
- 缺参 Empty、首屏 Skeleton、保存后 Modal 状态清理。
- 枚举经 `use<Tab>Labels` 与 `locales/index.ts` 支持中英文。
- `db_script/update_tab_page.sql` 已更新（如需改路由）。
