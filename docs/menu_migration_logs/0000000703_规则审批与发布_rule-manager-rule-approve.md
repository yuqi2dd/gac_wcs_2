# 0000000703 规则审批与发布

## 菜单信息

| 项 | 值 |
|----|----|
| MODEL_ID | 0000000703 |
| MODEL_NAME | 规则审批与发布 |
| 旧 MODEL_URL | `base/reui/approveRules.jsp?objectName=RuleSetApprove&objectEvent=ViewRules` |
| 新 MODEL_URL | `/rule-manager/rule-approve` |
| 菜单 SQL | 已写入 |

## 旧系统入口

- JSP：`approveRules.jsp`、`approveRule.jsp`、`approveTable.jsp`、`testRuleScript.jsp`
- WebAction：`RuleSetApproveWebAction`（ViewRules/ViewRuleDetail/ViewTable/ViewScript/Approve/Reject）

## JSP 功能清单

- 列表：仅待审批（旧扫 RULECACHE）
- 详情只读表、脚本测试、Approve/Reject
- 禁止修改人本人审批
- 立即发布：DRL → deploy → 写版本/SCRIPT_CONTENT → content2Db
- 延迟发布：PRE_RULESET_SEQ + 定时任务

## 新前端

- `features/rule-manager/rule-approve/`
- 权限 `rule-manager.rule-approve.execute`

## 新后端

- `RuleApproveController` `/rule-manager/rule-approve/*`
- `RuleApproveService.approve/reject/deployDelayed`
- `DelayedRuleDeployJob`（@Scheduled 每分钟）
- Drools 7.74.1（`drools-compiler` + `drools-mvel`）

## 注释状态

已补中文注释。

## 问题与延后

- 待审列表依赖本机 Caffeine 会话，与旧 EHCache 同级限制
- Drools 3 → 7 升级可能导致部分旧 DRL 语法校验差异

## 验证清单

- [ ] 维护申请后出现在审批列表
- [ ] 通过后查询菜单可见新版本
- [ ] 驳回后可继续维护
- [ ] 延迟发布到期后 CUR_RULESET_SEQ 更新
