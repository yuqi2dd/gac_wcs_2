# WCS AI 开发索引

本目录保存跨前后端迁移和协作规范。AI 或开发人员开始新菜单迁移、接口联调、问题排查前，应先读取本索引。

## 默认读取顺序

1. `docs/standards/wcs-migration-workflow.md`
2. 菜单迁移任务读取 `docs/skills/wcs-menu-migration/SKILL.md`
3. **任务详情 Tab 页**读取 `docs/skills/wcs-tab-page-migration/SKILL.md` 与 `docs/standards/tab-page-development.md`
4. `WCS/README.md`
5. `docs/standards/api-contract.md`
6. `docs/standards/backend-data-access.md`
7. `docs/standards/menu-routing.md`
8. `docs/standards/commenting.md`
9. 目标菜单对应的 `docs/menu_migration_logs/{MODEL_ID}_{model_name}_{route_slug}.md`
10. 目标 Tab 对应的 `docs/tab_page_migration_logs/{tab_page_code}_{tab_slug}.md`（如有）
11. 后端或前端工程内的 `docs/README.md`

## 目录说明

- `standards/`: 跨前后端通用规范；任务详情 Tab 见 `standards/tab-page-development.md`。
- `skills/`: 项目内 AI 技能，保存可复用的专项工作流；菜单迁移使用 `skills/wcs-menu-migration/SKILL.md`，Tab 页迁移使用 `skills/wcs-tab-page-migration/SKILL.md`。
- `menu_migration_logs/`: 菜单级迁移日志，一个菜单一个文件，记录路由、接口、表、问题和验证清单。
- `tab_page_migration_logs/`: 任务详情 Tab 页迁移日志；复杂 Tab 参考 `tab_infoRepair_info-repair.md`。

## 使用原则

- 规范用于约束后续开发，不替代代码阅读。
- 菜单迁移日志用于保存迁移背景和历史问题，不把这类信息写进业务代码注释。
- 新增或修改菜单时，应同步更新对应菜单迁移日志。
- 前后端新增或修改的源码、脚本、配置和文档默认使用 UTF-8 编码；只有在明确复用历史非 UTF-8 文件且不能切换时，才允许保留原编码并单独说明。
