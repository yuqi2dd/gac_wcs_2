# WCS AI 开发索引

本目录保存跨前后端迁移和协作规范。AI 或开发人员开始新菜单迁移、接口联调、问题排查前，应先读取本索引。

## 默认读取顺序

1. `docs_for_ai/standards/wcs-migration-workflow.md`
2. `docs_for_ai/standards/api-contract.md`
3. `docs_for_ai/standards/backend-data-access.md`
4. `docs_for_ai/standards/menu-routing.md`
5. `docs_for_ai/standards/commenting.md`
6. 目标菜单对应的 `docs_for_ai/menu_migration_logs/{MODEL_ID}_{model_name}_{route_slug}.md`
7. 后端或前端工程内的 `docs_for_ai/README.md`

## 目录说明

- `standards/`: 跨前后端通用规范。
- `menu_migration_logs/`: 菜单级迁移日志，一个菜单一个文件，记录路由、接口、表、问题和验证清单。

## 使用原则

- 规范用于约束后续开发，不替代代码阅读。
- 菜单迁移日志用于保存迁移背景和历史问题，不把这类信息写进业务代码注释。
- 新增或修改菜单时，应同步更新对应菜单迁移日志。
