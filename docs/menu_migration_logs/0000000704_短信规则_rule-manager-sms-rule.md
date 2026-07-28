# 0000000704 短信规则

## 菜单信息

| 项 | 值 |
|----|----|
| MODEL_ID | 0000000704 |
| MODEL_TYPE_ID | 20000096 |
| MODEL_NAME | 短信规则 |
| MODEL_NAME_ENG | SMS Rule |
| 旧 MODEL_URL | `base/dataselector/ListCondition.jsp?objectName=DataSelector&objectEvent=QueryTable&tableId=TAB_001` |
| 新 MODEL_URL | `/rule-manager/sms-rule` |
| 菜单 SQL | 已写入 `db_script/init_sm_model_new_menu.sql` |
| tableId | TAB_001 |
| tableType / obType | 1003（短信） |

## 旧系统入口

- JSP：`ListCondition.jsp` → `AddCondition.jsp` / `UpdateCondition.jsp`
- WebAction：`DataSelectorWebAction`
  - `actQueryTable` / `actPreAddCon` / `actAddCon` / `actPreUpdateCon` / `actUpdateCon` / `actRemoveCon`
  - `actQueryModel`（tableType=1003 → ContentTemplate）
- Helper：`DataSelectorRoleHelper`（条件 CRUD、WHERE 生成与试跑）
- 条件元数据：`WCS/config/DataSelector.xml`
- 未挂接本菜单：表级 CRUD（`actQuery`/`actAdd`/…）、`actQueryUnmatch`

## JSP 功能清单

- 列表：序号、编辑、删除、动态条件列（运算符+值）、选择结果；无分页/查询栏
- 新增：条件列 + 短信模板下拉；逾期天数前端 int 必填
- 编辑：回填条件与结果；必填/类型/单段长度校验；非空条件列最多 7
- 保存：写 `CT_DATA_SELECTOR_ROW/COLUMN`，拼 `WHERE_SQL`（列名末位数字剥离），`CM_CASE_SUM` 试跑
- 删除：先 COLUMN 后 ROW

## 国际化（key → zh → en）

- Seq → 序号 → Sequence
- Operation → 操作 → Operation
- Edit → 编辑 → Edit
- delete → 删除 → Delete
- Add → 添加 → Add（新前端按钮文案用「新增」）
- Back → 返回 → Back
- OK → 确认 → OK
- selectorResult / ob.selectorResult → 选择结果 → Select Result
- PleaseWaiting → 请等待… → Please Waiting...
- 页面写死：风险级别 1–5 级；免电催 是/否/-；列描述来自 DataSelector.xml（风险级别、逾期天数、免电催标识）

## 新前端

- 共享：`wcs_frontend/src/features/rule-manager/data-selector/`
- 入口：`features/rule-manager/sms-rule/`、`pages/rule-manager/sms-rule/`
- 路由 `/rule-manager/sms-rule`，权限 `rule-manager.sms-rule.execute`

## 新后端

- Controller：`SmsRuleController` `/rule-manager/sms-rule/*`
- 共享 Service：`DataSelectorConditionService`
- WHERE：`DataSelectorWhereSqlBuilder`
- 元数据：`DataSelectorConditionDefs`（由 DataSelector.xml 固化）
- JPA：`DataSelectorTable/Row/Column` + Repository
- 结果模板：`ContentTemplateRepository`（contentType=1003）
- API：`list` / `detail/{rowId}` / `create` / `update/{rowId}` / `delete/{rowId}` / `condition-defs` / `result-options`

## 数据库依赖

- `CT_DATA_SELECTOR_TABLE`（须已有 TAB_001）
- `CT_DATA_SELECTOR_ROW` / `CT_DATA_SELECTOR_COLUMN`
- `TM_CONTENT_TEMPLATE`
- WHERE 校验：`CM_CASE_SUM`

## 注释状态

类、公开方法、WHERE 拼接与空运算符跳过等关键逻辑已补中文注释。

## 问题与延后

- 旧 page token 防重复提交改为登录态 + 事务，不迁 token
- 批处理 `SmsAutoRuleJob` 不在本菜单范围
- 仓库无 TAB_001 种子 SQL，库内缺失时列表会报「映射表不存在」
- `ROW_RESULTNAME` JPA length=10 与模板中文名可能不一致；保持与短信模板同步逻辑一致，本轮不改列长
- 表级 DataSelector CRUD 未迁（旧本菜单未挂接）

## 验证清单

- [x] 后端主代码 `mvn -pl wcs_web -am compile` 通过
- [x] 单元测试 `DataSelectorWhereSqlBuilderTest` / `DataSelectorConditionServiceTest` 通过（7/7）
- [ ] 菜单进入列表，列与旧页面一致（需库内存在 TAB_001 + 联调环境）
- [ ] 新增：选短信模板，保存后列表可见
- [ ] 编辑回填与更新
- [ ] 删除确认后移除
- [ ] 非法 WHERE / 缺逾期天数被拒绝
- [ ] 短信模板改名后 ROW_RESULTNAME 仍可由既有同步逻辑更新

### 验证说明

- 全量 `wcs_web` testCompile 因既有无关用例编译失败受阻，本菜单单测通过临时避开后执行。
- 前端 `tsc` 既有报错与本菜单无关；本菜单新增文件无新增 lint。
- 端到端 CRUD / 菜单点击待有 Oracle 与 TAB_001 数据时手工验证。
