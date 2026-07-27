# 0000000701 规则查询

## 菜单信息

| 项 | 值 |
|----|----|
| MODEL_ID | 0000000701 |
| MODEL_TYPE_ID | 20000096 |
| MODEL_NAME | 规则查询 |
| 旧 MODEL_URL | `base/reui/viewRules.jsp?objectName=RuleEngine&objectEvent=ViewRules` |
| 新 MODEL_URL | `/rule-manager/rule-query` |
| 菜单 SQL | 已写入 `db_script/init_sm_model_new_menu.sql` |

## 旧系统入口

- JSP：`viewRules.jsp` → `viewRule.jsp` → `viewTable.jsp`；导出经 `blank.jsp` + `ExportRuleDetail`
- WebAction：`RuleEngineWebAction.actViewRules`，`RuleSetViewWebAction.actViewRuleDetail/ViewTable/ExportRuleDetail`
- 忽略：`showTable.jsp`（未接入本菜单路径）

## JSP 功能清单

- 列表：名称/版本/描述、查看
- 详情：规则集信息、决策表列表、导出、回主菜单、查看决策表
- 决策表：只读网格、返回
- 导出：多 sheet `.xls`

## 国际化（key → zh → en）

- View → 查看 → View
- Rulesets → 规则集 → Rulesets
- name → 名称 → Name
- version → 版本 → Version
- Description/description → 描述 → Description
- export → 导出 → Export
- Mainmenu → 主菜单 → Main Menu
- RulesetInfo → 规则集信息 → Ruleset Info
- deployType → 发布方式 → Deploy Type
- deployTime → 发布时间 → Deploy Time
- modificationInfo → 修改信息 → Modification Info
- ApprovalInfo → 审批信息 → Approval Info
- decisionTable → 决策表 → Decision Table
- Status → 状态 → Status
- Back → 返回 → Back
- Operation → 操作 → Operation
- rule.unmodified → 未修改 → Unmodified

## 新前端

- `wcs_frontend/src/features/rule-manager/rule-query/`
- `wcs_frontend/src/pages/rule-manager/rule-query/`
- 路由 `/rule-manager/rule-query`，权限 `rule-manager.rule-query.view`

## 新后端

- `RuleQueryController`：`/rule-manager/rule-query/list|detail|table|export`
- 共享：`RuleSetDefService` / `RuleSetContentService` / `RuleSetAssemblyService` / `RuleSetExportService`
- 表：`RM_RULESET_TYPE`、`RM_RULESET`、`RM_TABLE`、`RM_CONDITION_DEF`、`RM_ROW`、`RM_CONDITION`、`RM_RESULT`
- 注意：JPA `@Table` 须用 Oracle 折叠后的全大写名（`RM_RULESET_TYPE` / `RM_RULESET`），不能写旧 HBM 的 `RM_RuleSet_Type`，否则 Spring 命名策略会变成 `rm_rule_set_type` 触发 ORA-00942
- ruleDef：`classpath:resource/ruleDef/*.xml`

## 注释状态

类与公开方法已补中文注释。

## 问题与延后

- 枚举 title 未接 EnumLoader，结果列展示原始值
- Drools 使用 7.x（旧系统 3.x），语法校验/部署行为可能与旧版不完全一致
- 短信规则不在本菜单范围

## 验证清单

- [ ] 菜单进入列表
- [ ] 详情/决策表与旧当前发布版一致
- [ ] 导出可下载
