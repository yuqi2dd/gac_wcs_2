# 话术管理迁移日志

## 菜单信息

- MODEL_ID: `4000000101`
- 菜单名称: 话术管理
- 旧 WCS URL: `base/templatemg/templatemglist.jsp?objectName=TemplateMG&objectEvent=Query&contentType=1004`
- 新 Angular 路由: `/default/template-management/script-management`
- 前端目录: `wcs_frontend/src/features/template-management/script-management/`
- 后端入口: `ScriptManagementController` / `ScriptManagementService`
- 菜单来源: `SM_MODEL_NEW`

## 旧系统入口与功能盘点

- 入口 JSP
  - `WCS/war/base/templatemg/templatemglist.jsp`
  - `WCS/war/base/templatemg/templatemgnew.jsp`
  - `WCS/war/base/templatemg/templatemgupdate.jsp`
  - `WCS/war/base/templatemg/templatemgview.jsp`
- `objectName`: `TemplateMG`
- 旧 `objectEvent`
  - `Query`: 列表查询，固定 `contentType=1004`
  - `PreAdd`: 打开新增页
  - `Add`: 保存新增
  - `PreUpdate`: 打开编辑页
  - `Update`: 保存编辑
  - `ViewDetail`: 查看详情
  - `Remove`: 删除记录
- JSP 可见/可触发功能
  - 列表列: `模板代码`、`模板名称`
  - 列表操作: `New`、`View`、`Edit`、`delete`
  - 列表页底部通用搜索: 最终落为固定字段 `模板代码`、`模板名称`
  - 新增页字段: `模板代码`、`模板类型(固定话术)`、`模板名称`、`模板内容`
  - 编辑页字段: `模板代码只读`、`模板名称`、`模板内容`
  - 详情页字段: `模板代码`、`模板类型`、`模板名称`、`模板内容`
  - 模板内容支持“属性插入”，旧页通过 `propertyListNew.jsp` 选择字段并插入 `[[fieldName]]`
  - 删除前二次确认: `isDelete`
  - `disableFlag` 在 `contentType=1004` 场景下列表、详情、新增、编辑全部隐藏；更新时旧页固定提交 `N`
- 旧 WebAction
  - `WCS/src/net/atos/wcs/template/TemplateMGWebAction.java`
  - `actAdd`: 按 `CONTENT_TEMPLATE_ID` 校验重复
  - `actUpdate`: 保存后同步 `CT_DATA_SELECTOR_ROW.ROW_RESULTNAME`
  - `actRemove`: 删除前校验 `TMP_TASK_AUTH` 是否引用
  - `actGetProperty` 实际通过 `TemplateMgmtWebAction` 为模板内容提供字段占位符列表
- 相关旧实现说明
  - `旧系统菜单l.sql` 中该菜单 `MODEL_KEY=Scripts`
  - 仓库中另有 `WCS/war/base/scripts/*.jsp` 与 `ScriptsWebAction`，但旧菜单入口实际指向 `templatemg*.jsp + TemplateMG + contentType=1004`，本轮按真实菜单入口迁移

## 国际化与字段解析

- `1004 -> 话术 -> Collection Scripts`
- `ContentTemplate -> 内容模板 -> Content Template`
- `TemplateID -> 模板代码 -> Template ID`
- `TemplateType -> 模板类型 -> Template Type`
- `TemplateName -> 模板名称 -> Template Name`
- `TemplateDocument -> 模板内容 -> Template Document`
- `disableFlag -> 停用标识 -> disable flag`
- `Save -> 保存 -> Save`
- `Back -> 返回 -> Back`
- `View -> 查看 -> View`
- `Edit -> 编辑 -> Edit`
- `delete -> 删除 -> Delete`
- `isDelete -> 确定要删除此数据？ -> Are you sure to delete this data?`
- `EntityProperty -> 实体属性列表 -> Entity Property`

属性插入来源 `CaseSumSms` 元数据:

- `caseId -> 案件ID -> Case ID`
- `businessPartnerNme -> 借款人 -> Business Partner Name`
- `genderSts -> 称呼 -> Calling Title`
- `totalOdAmt -> 逾期应收款总计 -> Total OD Amount`
- `contractNo -> 合同号 -> Contract No.`
- `paymentDd -> 合同还款日 -> Payment Date`
- `accountNbr -> 银行账号 -> Bank Account No.`

## 新前端实现

- 父路由入口: `wcs_frontend/src/features/template-management/index.tsx`
- 页面入口: `wcs_frontend/src/pages/template-management/script-management/index.tsx`
- 页面实现: `wcs_frontend/src/features/template-management/script-management/`
- 共享能力
  - `wcs_frontend/src/features/template-management/content-template/`
  - 与 `短信模板` 共用查询、弹窗、详情、API helper 和类型定义
- 页面形态
  - `ProTable` 列表查询，固定查询字段 `模板代码`、`模板名称`
  - 列表操作: `查看 / 编辑 / 删除`
  - 新增/编辑弹窗保留 `模板代码`、`模板类型`、`模板名称`、`模板内容`
  - 模板内容提供“插入属性”按钮，插入格式保持 `[[fieldName]]`
  - 详情弹窗展示旧页全部可见字段
  - 不渲染 `停用标识`
- 权限
  - `template-management.script-management.view`
  - `template-management.script-management.manage`
- 菜单根页跳转
  - `/template-management` 依次尝试 `channel-template-auth -> sms-template -> script-management`

## 新后端实现

- 共享服务: `wcs_backend/wcs_web/src/main/java/com/worldline/wcs/web/templatemanagement/contenttemplate/service/`
- Script Controller:
  - `GET /template-management/script-management/query`
  - `GET /template-management/script-management/preadd`
  - `GET /template-management/script-management/preupdate?id=...`
  - `GET /template-management/script-management/viewdetail?id=...`
  - `POST /template-management/script-management/add`
  - `POST /template-management/script-management/update`
  - `DELETE /template-management/script-management/remove/{id}`
- 共享校验
  - `CONTENT_TYPE_ID` 固定为 `1004`
  - 模板代码必填，去空格后长度必须等于 `8`
  - 模板代码禁止字符: `[~'!@#$%^&*()-+=:]`
  - 模板名称必填，长度必须小于 `30`
  - 模板内容必填，按旧双字节长度规则必须小于 `500`
  - 删除前检查 `TMP_TASK_AUTH.TEMPLATE_ID`
  - 更新后同步 `CT_DATA_SELECTOR_ROW.ROW_RESULTNAME`
- 1004 特殊行为
  - create/update 忽略请求里的 `disableFlag`
  - 持久化时固定写入 `disableFlag='N'`
  - query/detail/preupdate 响应中不向前端提供 `disableFlag` 展示值

## 数据库依赖与访问方式

- `TM_CONTENT_TEMPLATE`
  - 主表
  - 关键字段: `CONTENT_TEMPLATE_ID`、`CONTENT_TEMPLATE_NAME`、`CONTENT_TEMPLATE_DOCUMENT`、`DISABLE_FLAG`、`CONTENT_TYPE_ID`
- `TM_CONTENT_TYPE`
  - 模板类型展示，固定取 `1004`
- `TMP_TASK_AUTH`
  - 删除前引用校验
- `CT_DATA_SELECTOR_ROW`
  - 更新模板名称后同步 `ROW_RESULTNAME`
- 访问方式
  - 主查询与 CRUD 使用 `ContentTemplateRepository + Specification`
  - 引用校验使用 `TmpTaskTypeAuthRepository`
  - 模板名称同步使用 `DataSelectorRowRepository`
  - 不引入旧系统字符串拼接 SQL

## 问题记录与边界

- 本轮共享化只覆盖 `短信模板(1003)` 与 `话术管理(1004)`，不顺带重构 `渠道模板权限管理` 等其他菜单。
- 前端 legacy 权限桥接按旧完整 URL 区分 `1003` 和 `1004`，不再只按 `base/templatemg/templatemglist.jsp` 裸路径匹配，避免两个菜单串权限。
- 旧 `TemplateMGWebAction` 里的 `enumName` / `ContentSQLManager` 缓存刷新逻辑未在新系统继续迁移，本轮仅保留数据库侧可观察行为。
- 属性插入本轮只覆盖旧页实际使用的 `CaseSumSms` 字段，不扩展为新的通用元数据运行时解析器。

## 验证清单

- 菜单 SQL 已新增 `4000000101 -> /template-management/script-management`
- 登录后访问 `/home`，菜单点击进入 `/default/template-management/script-management`
- 查询支持按模板代码、模板名称分页筛选
- 新增时模板类型固定为话术，模板代码可编辑
- 编辑时模板代码只读
- 模板内容可插入 `[[fieldName]]` 属性占位符
- 页面列表、详情、弹窗不显示 `停用标识`
- create/update 后数据库持久化 `disableFlag='N'`
- 删除已被 `TMP_TASK_AUTH` 引用的模板返回业务错误
- 更新模板名称后同步 `CT_DATA_SELECTOR_ROW.ROW_RESULTNAME`
- legacy 菜单权限桥接能区分 `contentType=1003` 和 `contentType=1004`
