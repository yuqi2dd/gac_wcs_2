# WCS AI 开发索引

本目录保存跨前后端迁移和协作规范。AI 或开发人员开始新菜单迁移、接口联调、问题排查前，应先读取本索引。

## 默认读取顺序

1. `docs/standards/wcs-migration-workflow.md`
2. 菜单迁移任务读取 `docs/skills/wcs-menu-migration/SKILL.md`
3. 页签迁移任务读取 `docs/skills/wcs-tab-page-migration/SKILL.md`
4. 功能操作按钮迁移任务读取 `docs/skills/wcs-operate-migration/SKILL.md`
5. `docs/standards/menu-complexity-tiers.md`（L1–L4 分级）
6. `docs/migration/README.md`（进度 ledger / 平台债 / 剩余队列）
7. `WCS/README.md`
8. `docs/standards/api-contract.md`
9. `docs/standards/backend-data-access.md`
10. `docs/standards/menu-routing.md`
11. `docs/standards/permission-model.md`（URL→权限码与中期后端下发）
12. `docs/standards/commenting.md`
13. 目标菜单对应的 `docs/menu_migration_logs/{MODEL_ID}_{model_name}_{route_slug}.md`
14. 目标页签 / 功能按钮对应的 `docs/tab_page_migration_logs/` 或 `docs/operate_migration_logs/`
15. 后端或前端工程内的 `docs/README.md`

## 目录说明

- `standards/`: 跨前后端通用规范。
- `migration/`: 菜单完成度 ledger、平台债 backlog、剩余迁移队列（脚本生成）；部署见 `migration/deploy-architecture-README.md`、单机开发 [migration/deploy-dev-single.md](migration/deploy-dev-single.md)。
- `skills/`: 项目内 AI 技能，保存可复用的专项工作流。
  - 菜单：`skills/wcs-menu-migration/SKILL.md`
  - 页签：`skills/wcs-tab-page-migration/SKILL.md`
  - 功能操作：`skills/wcs-operate-migration/SKILL.md`
- `menu_migration_logs/`: 菜单级迁移日志。
- `tab_page_migration_logs/`: 动态页签迁移日志。
- `operate_migration_logs/`: 任务详情功能操作按钮迁移日志。

## 迁移工具脚本

```bash
# 接线完整性（SQL / routes / access / permission-map）
node scripts/migration/check-menu-wiring.mjs

# 刷新进度 ledger、平台债、剩余队列
node scripts/migration/generate-progress-ledger.mjs
```

前端包内也可：`npm run check:menu-wiring` / `npm run gen:migration-ledger`。

## 使用原则

- 规范用于约束后续开发，不替代代码阅读。
- 菜单迁移日志用于保存迁移背景和历史问题，不把这类信息写进业务代码注释。
- 新增或修改菜单时，应同步更新对应菜单迁移日志。
- 前后端新增或修改的源码、脚本、配置和文档默认使用 UTF-8 编码；只有在明确复用历史非 UTF-8 文件且不能切换时，才允许保留原编码并单独说明。
