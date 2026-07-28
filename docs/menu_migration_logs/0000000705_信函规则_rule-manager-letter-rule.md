# 0000000705 信函规则

## 菜单信息

| 项 | 值 |
|----|----|
| MODEL_ID | 0000000705 |
| MODEL_TYPE_ID | 20000096 |
| MODEL_NAME | 信函规则 |
| MODEL_NAME_ENG | Letter Rule |
| 旧 MODEL_URL | `base/dataselector/ListCondition.jsp?objectName=DataSelector&objectEvent=QueryTable&tableId=TAB_002` |
| 新 MODEL_URL | `/rule-manager/letter-rule` |
| 菜单 SQL | 已写入 `db_script/init_sm_model_new_menu.sql` |
| tableId | TAB_002 |
| tableType / obType | 1002（信函） |

## 旧系统入口

- JSP：与短信规则相同（`ListCondition` / `AddCondition` / `UpdateCondition`）
- WebAction：`DataSelectorWebAction`（同上）
- `actQueryModel`：tableType=1002 → `FormatTemplate`（templateType=1002）
- Helper / DataSelector.xml：与短信规则共用

## JSP 功能清单

与短信规则相同，差异仅在：

- 结果下拉：`templateCode,templateName`（FormatTemplate）
- 批处理消费方：`LetterAutoRuleJob`（本菜单不迁）

## 国际化（key → zh → en）

与 [0000000704 短信规则](0000000704_短信规则_rule-manager-sms-rule.md) 相同。

## 新前端

- 共享：`wcs_frontend/src/features/rule-manager/data-selector/`
- 入口：`features/rule-manager/letter-rule/`、`pages/rule-manager/letter-rule/`
- 路由 `/rule-manager/letter-rule`，权限 `rule-manager.letter-rule.execute`

## 新后端

- Controller：`LetterRuleController` `/rule-manager/letter-rule/*`
- 共享：`DataSelectorConditionService` / `DataSelectorWhereSqlBuilder` / `DataSelectorConditionDefs`
- 结果模板：`FormatTemplateRepository.findByTemplateTypeOrderByTemplateCodeAsc("1002")`
- API 形态与短信规则镜像

## 数据库依赖

- `CT_DATA_SELECTOR_TABLE`（须已有 TAB_002）
- `CT_DATA_SELECTOR_ROW` / `CT_DATA_SELECTOR_COLUMN`
- `TM_FORMAT_TEMPLATE`
- WHERE 校验：`CM_CASE_SUM`

## 注释状态

与短信规则共用实现，注释已覆盖。

## 问题与延后

- 同短信规则：token、批处理、TAB_002 种子、ROW_RESULTNAME 长度
- 信函模板改名是否同步 ROW_RESULTNAME：旧短信模板服务有同步，FormatTemplate 管理若未迁则本轮不扩展

## 验证清单

- [x] 与短信规则共用后端单测已通过
- [ ] 菜单进入列表（需库内 TAB_002）
- [ ] 新增/编辑结果下拉为信函 FormatTemplate
- [ ] 删除与 WHERE 校验
- [ ] 与短信规则互不影响（tableId 隔离）

### 验证说明

同短信规则日志：编译与共享单测已过；端到端待联调环境。
