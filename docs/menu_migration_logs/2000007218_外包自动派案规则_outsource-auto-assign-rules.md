# 2000007218 外包自动派案规则

## 菜单信息

- `MODEL_ID`: `2000007218`
- 旧菜单名称: `外包自动派案规则`
- 旧 URL: `collection/outautoassign/list.jsp?objectName=OutAutoAssignConf&objectEvent=Query`
- 新路由: `/outsource/auto-assign-rules`
- 菜单脚本: 已存在于 `db_script/init_sm_model_new_menu.sql`（本任务未改共享文件）
- 同模块「外包自动派案记录」`2000007219` 由其他 agent 负责，本任务仅提供跳转入口，不改 `auto-assign-logs/**`

## 旧系统入口

- 入口 JSP: `WCS/war/collection/outautoassign/list.jsp`
- 关联 JSP:
  - `confnew.jsp` / `confedit.jsp`
  - `ocalist.jsp` / `ocanew.jsp` / `ocaedit.jsp`
  - `loglist.jsp`（派案记录，属另一菜单，仅跳转）
- `objectName`: `OutAutoAssignConf`
- WebAction: `OutAutoAssignConfWebAction`
- `objectEvent` 映射:
  - `Query -> actQuery`
  - `PreAdd -> actPreAdd`
  - `Add -> actAdd`
  - `PreEdit -> actPreEdit`
  - `Edit -> actEdit`
  - `Remove -> actRemove`
  - `CheckOverdueOverlap -> actCheckOverdueOverlap`
  - `QueryOca -> actQueryOca`
  - `PreAddOca -> actPreAddOca`
  - `AddOca -> actAddOca`
  - `PreEditOca -> actPreEditOca`
  - `EditOca -> actEditOca`
  - `RemoveOca -> actRemoveOca`

## JSP 功能清单

- 规则列表无查询区、无分页；按逾期天数始升序。
- 列表列: 规则编号、逾期天数始/止、外包方式、权重条件、权重口径、退案日期、派案频次。
- 操作: 新增、编辑、删除（级联删 OCA）、OCA、派案记录跳转。
- 新增/编辑字段: overdueDdStart/End、weightCondition、placType、weightScope、returnDate（可空且须大于当天）、assignFrequency（必填正整数）。
- 保存前 AJAX 检查逾期区间与 STATUS=1 规则是否重叠。
- OCA 列表列: 规则ID、公司ID/名称、岗位ID、权重；支持新增/编辑权重/删除。
- OCA 新增仅展示 `PARTNER_SHIP='合作中正常派案'` 且未配置到当前规则的公司岗位。

## 国际化盘点

- 本菜单 JSP 多为硬编码中文，无 `fmt:message` / `showNameKey`。
- 新前端统一 `t('中文')`：
  - `外包自动派案规则` / `Out Auto Assign Conf List`
  - `逾期天数始`、`逾期天数止`、`外包方式`、`权重条件`、`权重口径`、`退案日期`、`派案频次`
  - `OCA明细配置`、`新增OCA`、`派案记录` 等

## 枚举迁移

| 旧来源 | 类型 | 新承接 | 调用位置 | 中文 label |
| --- | --- | --- | --- | --- |
| `outTypeList`（ListEnum） | ResourceManual | `EnumLoader` + 已有 `ListEnum.xml` | `AutoAssignRulesService.options/query` | 是 |
| 权重条件 HAND_TYPE/RISK_LEVEL/OUTSRC_AMT/OUTSRC_CNT | JSP 硬编码 | 显式 options（非 ListEnum） | `AutoAssignRulesService` 常量 | 是 |
| 权重口径 CURRENT_MONTH/CURRENT_DAY | JSP 硬编码 | 显式 options（非 ListEnum） | `AutoAssignRulesService` 常量 | 是 |

## 新前端入口

- 页面: `wcs_frontend/src/features/outsource/auto-assign-rules/`
- 路由入口: `wcs_frontend/src/pages/outsource/auto-assign-rules/index.tsx`
- 路由/权限: 共享文件已配置，本任务未改
- 权限码:
  - `outsource.auto-assign-rules.view`
  - `outsource.auto-assign-rules.manage`

## 新后端入口

- Controller: `com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesController`
- Service: `com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesService`
- DTO: `AutoAssignRulesDtos`
- Repository:
  - `OutAutoAssignConfRepository`
  - `OutAutoAssignOcaRepository`
- API:
  - `POST /outsource/auto-assign-rules/query`
  - `GET /outsource/auto-assign-rules/options`
  - `GET /outsource/auto-assign-rules/detail/{id}`
  - `POST /outsource/auto-assign-rules/check-overdue-overlap`
  - `POST /outsource/auto-assign-rules/create`
  - `PUT /outsource/auto-assign-rules/update/{id}`
  - `DELETE /outsource/auto-assign-rules/delete/{id}`
  - `GET /outsource/auto-assign-rules/{ruleId}/oca/query`
  - `GET /outsource/auto-assign-rules/{ruleId}/oca/preadd`
  - `POST /outsource/auto-assign-rules/{ruleId}/oca/create`
  - `PUT /outsource/auto-assign-rules/{ruleId}/oca/update`
  - `DELETE /outsource/auto-assign-rules/{ruleId}/oca/delete?agentId=&positionId=`

## 数据库依赖与数据访问

- 表: `PM_OUT_AUTOASSIGN_CONF`、`PM_OUT_AUTOASSIGN_OCA`；关联读 `BD_AGENT_INFOMATION`
- 主键序列: `seq_auto_assign_rule`
- 数据访问: JPA CRUD + Repository native query（重叠检查、OCA 联表、可用公司岗位、序列 nextval）
- native query 原因: 重叠条件与旧 SQL 一致；OCA 列表需联表公司名；可用岗位过滤使用 Oracle 元组 `NOT IN`

## 注释状态

- 后端 Controller/Service/DTO/Repository 已补中文类与方法注释；重叠校验、级联删除、退案日期约束有行内说明。
- 前端页面、api、RuleModal、OcaDrawer 已补中文职责注释。

## 问题与暂缓

- 列表页「派案记录」仅 `history.push('/outsource/auto-assign-logs')`，记录页实现不在本任务范围。
- 未改 `routes.ts` / `access.ts` / `legacy-api.ts` / 菜单 SQL（共享已配置）。

## 验证清单

- [x] 后端主代码已编译进 `wcs_web/target/classes/.../autoassignrules/`
- [~] 后端单测已编写（`AutoAssignRulesServiceTest` / `AutoAssignRulesControllerTest`）；当前仓库其他模块 `testCompile` 失败导致 surefire 未能完整执行，待全仓测试编译恢复后复跑
- [ ] 前端页面打开 `/outsource/auto-assign-rules`（需本地联调）
- [ ] 规则新增/编辑/删除与重叠提示
- [ ] OCA 新增/编辑/删除
- [ ] 无 manage 权限时隐藏写操作
- [ ] 「派案记录」跳转另一菜单
