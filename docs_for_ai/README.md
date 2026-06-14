# WCS AI 开发索引

本目录保存跨前后端迁移和协作规范。AI 或开发人员开始新菜单迁移、接口联调、问题排查前，应先读取本索引。

## 默认读取顺序

1. `docs_for_ai/standards/wcs-migration-workflow.md`
2. 菜单迁移任务读取 `docs_for_ai/skills/wcs-menu-migration/SKILL.md`
3. `WCS/README.md`
4. `docs_for_ai/standards/api-contract.md`
5. `docs_for_ai/standards/backend-data-access.md`
6. `docs_for_ai/standards/menu-routing.md`
7. `docs_for_ai/standards/commenting.md`
8. 目标菜单对应的 `docs_for_ai/menu_migration_logs/{MODEL_ID}_{model_name}_{route_slug}.md`
9. 后端或前端工程内的 `docs_for_ai/README.md`

## 目录说明

- `standards/`: 跨前后端通用规范。
- `skills/`: 项目内 AI 技能，保存可复用的专项工作流；菜单迁移使用 `skills/wcs-menu-migration/SKILL.md`。
- `menu_migration_logs/`: 菜单级迁移日志，一个菜单一个文件，记录路由、接口、表、问题和验证清单。

## 使用原则

- 规范用于约束后续开发，不替代代码阅读。
- 菜单迁移日志用于保存迁移背景和历史问题，不把这类信息写进业务代码注释。
- 新增或修改菜单时，应同步更新对应菜单迁移日志。
- 前后端新增或修改的源码、脚本、配置和文档默认使用 UTF-8 编码；只有在明确复用历史非 UTF-8 文件且不能切换时，才允许保留原编码并单独说明。
