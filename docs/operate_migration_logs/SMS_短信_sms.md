# SMS 短信

## Operate 信息

- `OPERATE_CODE`: `SMS`
- 中文名称: `短信`
- 英文名称: `SMS`
- 宿主菜单: `0000000201` 任务处理（详情工作台功能操作）
- Icon: `Letter.png`（旧）

## 可见性

- 配置表: `CT_CASE_OPERATE` / `CT_CASE_OPERATE_LINK`
- 链接类型: `T`（任务详情）
- 按案型 / 队列 / 岗位 / SME 标识过滤后出现在 detail `operations[]`

## 旧系统分发

- 宿主: `WCS/war/base/task/taskview.jsp` → `operateList` → `invokeBar` / `openWin`
- JS: `WCS/war/ui/scripts/taskview.js`

```text
SMS → showDialog → collection/cases/actions/SMS.jsp
  ?objectName=CCSMS&objectEvent=PreSendSMS + params
```

- 弹窗 JSP: `WCS/war/collection/cases/actions/SMS.jsp`
- WebAction: `WCS/src/net/atos/wcs/sms/web/CCSMSWebAction.java`
- Service: `WCS/src/net/atos/wcs/sms/service/CCSMSService.java`
- objectEvent 映射
  - `PreSendSMS` → 按任务队列装载短信模板 + 合同手机号 + 默认预览
  - `ChangeUser`（Ajax）→ 换模板/换人重渲染正文
  - `SendSMS` → 校验后写 `BD_CHANNEL_RECORD` + `BD_MIDDLE_SMS`
- 运行参数: `taskId`, `caseId`, `taskTypeId`（实际为 `taskCategoryId`）, `contractNo`

## JSP 功能盘点

- 模板 Select（`TM_CONTENT_TEMPLATE` type=`1003` + `TMP_TASK_AUTH`）
- 收件人：下拉手机号 / 自定义号码 Radio
- 可编辑短信正文（换模板/换人 Ajax 刷新）
- 校验：内容非空；字节长 ≤1000；自定义号 `^1\d{10}$`
- 成功文案: `短信发送成功！`

## 旧 → 新映射

| 旧 objectEvent | 新 API |
|---|---|
| `PreSendSMS` + `ChangeUser` | `GET /case-manager/collection-tasks/{taskId}/sms-options` |
| `SendSMS` | `POST /case-manager/collection-tasks/{taskId}/sms` |

## 新前端

- 分发: `wcs_frontend/src/features/case-manager/collection-tasks/TaskOperationDrawer.tsx`（`operateCode === 'SMS'`）
- 抽屉: `wcs_frontend/src/features/operate-button/sms/index.tsx`
- API/类型: `operate-button/sms/api.ts`、`types.ts`
  - `getCollectionTaskSmsOptions`
  - `submitCollectionTaskSms`
- 成功后关闭功能操作抽屉并刷新详情

## 新后端

- Controller: `CollectionTaskController`
  - `GET /{taskId}/sms-options`
  - `POST /{taskId}/sms`
- Service: `CollectionSmsService`
- Renderer: `SmsContentRenderer`（`[[field]]` + 日期宏；`((R))` 延期）
- DTO: `CollectionSmsOptionsResponse` / `CollectionSmsOptionDto` / `CollectionSmsReceiverDto` / `CollectionSmsRequest`

## 数据库与访问方式

- `TM_CONTENT_TEMPLATE` + `TMP_TASK_AUTH`：模板候选（JdbcTemplate）
- `CONTRACT_BP` / `BP_PHONE` / `BP_MAIN` / `BP_ROLE_CODE`：手机号（JdbcTemplate）
- `BP_INDIVIDUAL`：性别称谓（JdbcTemplate）
- `CASE_SUM_SMS`：渲染实体（JPA，预览不回写临时字段）
- `BD_CHANNEL_RECORD`：发送日志（JPA，`RECORD_ID`=uuid.hex）
- `BD_MIDDLE_SMS`：网关中间表（JPA，`SEQ_MIDDLE_SMS`）
- 非同步调外部 SMS API

## 国际化

- `SMS` -> 短信 -> SMS
- `SMSTemplate` -> 短信通知模板 -> SMS Template
- `SelectTemplate` -> 请选择模板
- `SelectCellPhoneNbr` -> 请选择手机号码
- `ContentItem` -> 内容栏
- `AddSMSContent` -> 请添加催收短信内容！
- `SMSContentLimit` -> 短信内容不能超过500个字符！（与代码 1000 字节校验并存）
- `PhoneNumError` -> 请输入正确的手机号或电话号码
- `noTemplate` -> 不存在模板
- 前端以中文 key `t('中文')` 为主

## 验证清单

- 详情有 `SMS` 可打开抽屉，非「暂未迁移」
- 换模板/换人预览正确；无模板 / 无手机号提示
- 提交后 `BD_CHANNEL_RECORD` + `BD_MIDDLE_SMS` 有记录；短信日志菜单可查
- 自定义号校验与字节长度校验生效
- 关键类/方法/渲染与落库分支有中文注释

## 延期项

- `((R))` 重复段渲染（现网人工短信模板未依赖）
- `casepopview.js` 案件弹窗 SMS（本次仅任务详情）

## 关联文档

- 菜单宿主: `docs/menu_migration_logs/0000000201_任务处理_default-case-manager-collection-tasks.md`
- 短信模板管理: `docs/menu_migration_logs/0000000901_短信模板_...`
- 短信日志: `docs/menu_migration_logs/0000000107_短信日志记录_...`
- Skill 目录: `docs/skills/wcs-operate-migration/references/old_operate.md`
