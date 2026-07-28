# 短信日志记录迁移日志

## 菜单信息

- MODEL_ID: `0000000107`
- 菜单名称: `短信日志记录`
- MODEL_NAME_ENG: `SMS LOG`
- 旧 WCS URL: `base/sms/SmsRecordList.jsp?objectName=SMSRecord&objectEvent=Query`
- 新路由: `/system/sms-record`
- 前端目录: `wcs_frontend/src/features/system/sms-record/`、`wcs_frontend/src/pages/system/sms-record/`
- 后端入口: `SmsRecordController` / `SmsRecordService`
- 菜单 SQL: 已加入 `db_script/init_sm_model_new_menu.sql`

## 旧系统入口与行为

- 入口 JSP: `WCS/war/base/sms/SmsRecordList.jsp`（本菜单唯一业务页，无详情/弹窗/导出）
- objectName: `SMSRecord`
- objectEvent: `Query` → `SMSRecordWebAction.actQuery()`
- 旧查询逻辑: `CCSMSService.getSmsRecord(contractNo, bpFullname, phoneNo)`
- Spring Bean: `SMSRecordWebAction`（`entityName=DBChannelRecord`，`metaName=ChannelRecord`）
- Meta: `WCS/config/resource/MetaData/ChannelRecordnew.xml`（readOnly）

旧页只包含只读查询与列表分页，没有新增、编辑、删除、导出、详情弹窗。

## JSP 功能盘点

- 查询条件（均可空，LIKE）
  - `contractNo` → `CM_CASE_SUM.CONTRACT_NO`
  - `bpFullname` → `BD_CHANNEL_RECORD.BP_FULLNAME`
  - `phoneNo` → `BD_CHANNEL_RECORD.SMS_PHONE`
- 表格列（Meta `visible` + `listable`）
  - `CONTRACT_NO`（合同号）
  - `SEND_TIME`（发送时间）
  - `BP_FULLNAME`（发送人）
  - `TEMPLATE_ID`（模板编号）
  - `TEMPLATE_NAME`（模板名称）
  - `SMS_PHONE`（发送号码）
  - `SEND_TYPE`（发送类型，**派生列**：`USER_ID='system'` → 自动，否则人工；不是表字段 `SEND_TYPE`）
- 按钮
  - Search / 分页（上一页、下一页、跳页）
- 未迁移功能：无（旧页本身无增删改、导出、详情）

## 国际化盘点

| key | zh | en | 新系统用法 |
|---|---|---|---|
| （菜单名） | 短信日志记录 | SMS LOG | 页面标题 |
| ChannelRecord | 渠道日志记录 | Channel Log Record | **不采用**（旧 Meta fallback，与菜单名不一致） |
| contractNo | 合同号 | Contract No. | 查询区 + 表头 |
| bpFullname | 接收人名称 | Customer Name | **仅查询区**；表头用 Meta「发送人」 |
| phoneNo | 手机号 | Mobile Phone | **仅查询区**；表头用 Meta「发送号码」 |
| sendTime | 发送时间 | Send Time | 表头 |
| TemplateID | 模板代码 | Template ID | 表头用 Meta「模板编号」 |
| TemplateName | 模板名称 | Template Name | 表头 |
| sendType | 发送类型 | Send Type | 表头 |
| Search | 搜索 | Search | ProTable 内置搜索 |

文案不一致已按旧 UI 实际展示保留：查询区用 i18n，列表表头用 Meta `showName`。

## 新系统实现

- 后端接口
  - `POST /sms-record/query`
  - 请求体: `SearchCommonVO<SmsRecordFilterDto>`
  - 返回: `ApiResponse<PageInfo<SmsRecordDto>>`
- 查询条件：三字段 trim 后 LIKE `%value%`
- 排序：`B.SEND_TIME desc nulls last, B.RECORD_ID asc`（旧 SQL 无 order by；日志页补默认时间倒序）
- 前端能力：查询、重置、刷新、分页；`PageContainer` + `ProTable`
- 权限：`system.sms-record.view`（由菜单 URL `/system/sms-record` 推导）

## 数据依赖与访问决策

- 表: `BD_CHANNEL_RECORD` JOIN `CM_CASE_SUM`
- 已有 JPA 实体: `DBChannelRecord`、`CaseSumNew`（仅作表映射参考）
- 查询使用 `NamedParameterJdbcTemplate`：多表 JOIN + `SEND_TYPE` 计算列，不宜用单实体 Specification；原因记录于此
- 未新增表、未修改表结构

## 注释状态

- 后端 Controller / Service / DTO 类与关键方法已加中文注释
- 前端页面职责与查询区/表头文案差异已加中文注释

## 问题与说明

- 展示 `SEND_TYPE` ≠ 表列 `SEND_TYPE`，必须按 `USER_ID` 派生。
- 菜单标题用「短信日志记录」，不用 Meta `ChannelRecord`（渠道日志记录）。
- 旧页 `openWin` / `reflush` 未绑定任何控件，不迁移。

## 验证清单

- [x] 菜单 SQL 存在且 `MODEL_URL=/system/sms-record`
- [x] 前端路由、access、legacy-api 权限映射一致
- [x] 后端主代码 `mvn -pl wcs_web -am compile` 通过（含本菜单新增类）
- [x] 前端 `tsc` 无本菜单 `sms-record` 相关报错（仓库另有无关既有 TS 错误）
- [ ] `SmsRecordServiceTest`：因仓库内其他无关测试/主代码编译错误，当前无法通过全量 `test-compile` 执行；测试类已落地，待环境可编译后补跑
- [ ] 联调：`POST /sms-record/query` 分页与三条件 LIKE、列表 `SEND_TYPE` 显示「自动/人工」
