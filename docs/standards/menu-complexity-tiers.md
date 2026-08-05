# 菜单迁移复杂度分级（L1–L4）

每次迁移前先定级，按级别选择交付包与验收标准。禁止把 L4 菜单按 L1 流程「赶完」。

## 分级定义

| 级别 | 典型形态 | 交付要求 | 验收标准 |
|------|----------|----------|----------|
| **L1** 纯 CRUD | 代码表、参数、映射、模板权限类 | 必须用 [`CrudPage`](../../wcs_frontend/src/shared/crud/)（或等价配置驱动）；禁止再复制 modal/view 状态机 | 查/增/改/删 + 权限无菜单不可见；i18n `t('中文')`；迁移日志完整 |
| **L2** 查询 + 导出 | 日志、列表查询、只读记录 | ProTable + [`adaptItemsPage`/`adaptPageInfo`](../../wcs_frontend/src/shared/http/index.ts)；导出用 [`downloadBlob`](../../wcs_frontend/src/utils/file.ts) | 筛选/分页/导出；无写操作或写操作显式延期 |
| **L3** 多步工作流 | 派案、延案、转派、导入结果页 | `index.tsx` 按 view/step 拆到 `components/`；单文件建议 &lt;400 行 | 主路径闭环；弹窗/结果页在日志登记；大文件门禁 |
| **L4** 平台依赖 | 规则引擎、自动分配、核销、审批待办链 | **先**挂 [platform-debt-backlog](../migration/platform-debt-backlog.md) 任务；菜单可标「阻塞」 | 平台能力就绪后再标「主流程可用」；禁止用不可维护近似冒充完成 |

## 判定启发式

- 仅有 Query/PreAdd/Add/Update/Delete → **L1**
- 以 Query + Export/Download 为主 → **L2**
- 多 JSP 跳转、预览结果、批量确认 → **L3**
- 依赖 Drools / AssigneeDecider / 审批待办 / 跨菜单批处理 → **L4**

## 与接线清单的关系

不论级别，菜单接线均需：

1. `db_script/init_sm_model_new_menu.sql`
2. `wcs_frontend/config/routes.ts`
3. `wcs_frontend/src/access.ts`（如需）
4. `wcs_frontend/src/services/auth/provider/menu-permission-map.ts`
5. `docs/menu_migration_logs/...`

提交前跑：

```bash
node scripts/migration/check-menu-wiring.mjs
node scripts/migration/generate-progress-ledger.mjs
```
