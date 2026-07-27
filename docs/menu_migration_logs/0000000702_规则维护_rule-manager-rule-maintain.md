# 0000000702 规则维护

## 菜单信息

| 项 | 值 |
|----|----|
| MODEL_ID | 0000000702 |
| MODEL_NAME | 规则维护 |
| 旧 MODEL_URL | `base/reui/editRules.jsp?objectName=RuleEngine&objectEvent=ViewRules` |
| 新 MODEL_URL | `/rule-manager/rule-maintain` |
| 菜单 SQL | 已写入 |

## 旧系统入口

- JSP：`editRules.jsp`、`editRule.jsp`、`editTable.jsp`、`editTableCondition.jsp`、`ruleHistory.jsp`、`testRuleScript.jsp`
- WebAction：`RuleEngineWebAction`、`RuleSetEditWebAction`（全部 act*）
- 忽略：`decisionTable.jsp`（静态原型，未接入）

## JSP 功能清单

- 列表：编辑、历史
- 详情：建删表、条件列、进表编辑、Reset、DeployApply/Cancel、脚本测试
- 条件列：增删上下移
- 决策表：行增删改恢复复制上下移 MoveTo、改表名
- 历史：浏览并进入历史版本编辑
- 脚本：DRL 预览 + parseCheck

## 新前端

- `features/rule-manager/rule-maintain/`
- 权限 `rule-manager.rule-maintain.execute`

## 新后端

- `RuleMaintainController` `/rule-manager/rule-maintain/*`
- `RuleSetEditSessionService`（Caffeine 替代 EHCache）
- `DroolsScriptService.parseCheck`
- 编辑内容仅会话内，审批前不写 `RM_*` 内容

## 注释状态

已补中文注释。

## 问题与延后

- 编辑会话为单机 Caffeine，多实例需另评估共享缓存
- 运算符编辑目前用文本输入简单类名，未做按参数类型下拉全集

## 验证清单

- [ ] 打开编辑、放弃修改
- [ ] 表/条件列/行 CRUD
- [ ] 申请发布后进入审批列表
- [ ] 脚本校验
