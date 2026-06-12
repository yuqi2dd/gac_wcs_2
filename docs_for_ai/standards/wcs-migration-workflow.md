# WCS 菜单迁移流程

## 目标

每次迁移只围绕一个明确菜单或一个紧密相关的菜单组，保证前端页面、后端接口、菜单路由、权限和验证步骤闭环。

## 标准流程

1. 确认菜单信息：`MODEL_ID`、菜单名称、旧 URL、新 Angular 路由。
2. 检查 `db_script/init_sm_model_new_menu.sql` 是否已有新菜单数据。
3. 检查 `docs_for_ai/menu_migration_logs/` 是否已有菜单日志。
4. 阅读目标前端页面目录和 service，确认现有交互。
5. 阅读目标后端 Controller、Service、DTO、Repository，确认接口边界。
6. 按后端数据访问规范确认 JPA、Repository native query 或 `JdbcTemplate` 方案，并评估列函数、索引和数据量风险。
7. 实现或调整后端接口，统一返回 `{ code, message, data, traceId }`。
8. 只做必要前端适配，优先复用现有页面结构和公共组件。
9. 联调菜单点击、查询、新增、编辑、删除、授权或分配等主流程。
10. 更新菜单迁移日志，记录接口、表、问题和验证清单。

## 范围控制

- 不在一个菜单任务里顺带迁移无关页面。
- 不把未完成页面伪装成已完成。
- 不直接修改初稿目录，初稿只作为参考。
- 数据库脚本、后端接口、前端路由三者必须保持一致。

## 迁移日志要求

每个菜单日志至少包含：

- 菜单信息：`MODEL_ID`、菜单名称、新路由。
- 前端入口：页面目录、service、关键组件。
- 后端入口：Controller、Service、接口列表。
- 数据库依赖：核心表和关键关系。
- 数据访问：JPA、Repository native query 或 `JdbcTemplate`；若使用 native query、`JdbcTemplate`、列侧函数，需记录原因和性能考虑。
- 问题记录：本菜单迁移中出现过的错误和处理方式。
- 验证清单：后端 smoke test 和前端联调路径。
