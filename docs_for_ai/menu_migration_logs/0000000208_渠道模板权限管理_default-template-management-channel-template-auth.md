# 渠道模板权限管理迁移日志

## 菜单信息

- MODEL_ID: `0000000208`
- 菜单名称: 渠道模板权限管理
- 旧 WCS URL: `base/channel/tmptasktypeauthlist.jsp?objectName=TmpTaskTypeAuth&objectEvent=Query`
- 新 Angular 路由: `/default/template-management/channel-template-auth`
- 前端目录: `wcs_frontend/src/features/template-management/channel-template-auth/`
- 后端入口: `ChannelTemplateAuthController` / `ChannelTemplateAuthService`
- 菜单来源: `SM_MODEL_NEW`

## 旧系统入口与功能盘点

- 入口 JSP
  - `WCS/war/base/channel/tmptasktypeauthlist.jsp`
  - `WCS/war/base/channel/tmptasktypeauthnew.jsp`
  - `WCS/war/base/channel/tmptasktypeauthupdate.jsp`
  - `WCS/war/base/channel/tmptasktypeauthview.jsp`
- `objectName`: `TmpTaskTypeAuth`
- `objectEvent`
  - `Query`: 列表查询
  - `PreAdd`: 打开新增页
  - `AddTMP`: 保存新增
  - `PreUpdate`: 打开编辑页
  - `Update`: 保存编辑
  - `ViewDetail`: 查看详情
  - `Remove`: 删除记录
- JSP 可见/可触发功能
  - 列表显示字段: `任务队列名称`、`模板名称`
  - 操作: `New`、`View`、`Edit`、`delete`
  - 删除前二次确认: `isDelete`
  - 新增页字段: `任务队列名称`、`模板类型`、`模板名称`
  - 新增页联动: 先选 `模板类型`，再按 `content_type_id` 过滤 `模板名称`
  - 编辑页: 任务队列只读，仅更新模板类型和模板名称
  - 详情页: `任务队列名称`、`模板类型`、`模板名称`
- 旧 WebAction
  - `WCS/src/net/atos/wcs/template/TmpTaskTypeAuthWebAction.java`
  - `actAddTMP`: 校验 `(taskCategoryId, contentTemplateId)` 唯一后新增
  - `actCheck`: 旧 Ajax 检查接口，本轮未见 JSP 实际调用，已并入保存校验

## 国际化与旧枚举

- `TmpChannelAuth -> 渠道模板权限管理 -> Template Channel Authorize`
- `taskTypeName -> 任务队列名称 -> Task Type Name`
- `ContentType -> 模板类型 -> Content Type`
- `TemplateName -> 模板名称 -> Template Name`
- `View -> 查看 -> View`
- `Edit -> 编辑 -> Edit`
- `delete -> 删除 -> delete`
- `Save -> 保存 -> Save`
- `Back -> 返回 -> Back`

旧 `ListEnum.xml` 使用情况:

- `taskTypeName`
  - 类型: `sql`
  - SQL: `select TASK_CATEGORY_ID as id,TASK_CATEGORY_NAME_CN as value from TH_TASK_CATEGORY where CASE_TYPE_ID != 'ENDC'`
  - 新系统承接: `TaskCategoryRepository.findByCaseTypeIdNotOrderByTaskCategoryNameCnDesc`
- `ctType`
  - 类型: `sql`
  - SQL: `select content_type_id as id,content_type_name as value,isxml from TM_CONTENT_TYPE WHERE content_type_id!=1002`
  - 新系统承接: `ContentTypeRepository.findByContentTypeIdNotOrderByContentTypeIdAsc`
- `channelTemplateList`
  - 类型: `sql`
  - SQL: `select a.CONTENT_TEMPLATE_ID as id,a.CONTENT_TEMPLATE_NAME as value,a.content_type_id from TM_CONTENT_TEMPLATE a,TM_CONTENT_TYPE b where b.content_type_id in ('1001','1002','1003','1004') and a.content_type_id=b.content_type_id order by a.content_type_id,a.CONTENT_TEMPLATE_ID`
  - 新系统承接: `ContentTemplateRepository.findAllByOrderByContentTypeAscContentTemplateIdAsc`

## 新前端实现

- 路由位于 `wcs_frontend/config/routes.ts`
- 页面入口: `wcs_frontend/src/pages/template-management/channel-template-auth/index.tsx`
- 页面实现: `wcs_frontend/src/features/template-management/channel-template-auth/`
- 页面形态
  - 无查询表单
  - 列表仅展示 `任务队列名称`、`模板名称`
  - 操作列提供 `查看 / 编辑 / 删除`
  - 新增/编辑弹窗保留模板类型切换后过滤模板名称的旧交互
- 权限
  - `template-management.channel-template-auth.view`
  - `template-management.channel-template-auth.manage`

## 新后端实现

- Controller: `GET /template-management/channel-template-auth/query`
- Controller: `GET /template-management/channel-template-auth/preadd`
- Controller: `GET /template-management/channel-template-auth/preupdate?id=...`
- Controller: `GET /template-management/channel-template-auth/viewdetail?id=...`
- Controller: `POST /template-management/channel-template-auth/add`
- Controller: `POST /template-management/channel-template-auth/update`
- Controller: `DELETE /template-management/channel-template-auth/remove/{id}`
- Service 校验
  - 任务队列必须存在，且 `CASE_TYPE_ID != 'ENDC'`
  - 模板类型必须存在，且不可为 `1002`
  - 模板必须存在，且 `TM_CONTENT_TEMPLATE.CONTENT_TYPE_ID` 与提交的 `contentTypeId` 一致
  - `(taskCategoryId, contentTemplateId)` 组合唯一

## 数据库依赖与访问方式

- `TMP_TASK_AUTH`
  - 主表
  - 关键字段: `ID`、`TASK_CATEGORY_ID`、`TEMPLATE_ID`、`CONTENT_TYPE_ID`
- `TH_TASK_CATEGORY`
  - 任务队列下拉与名称映射
- `TM_CONTENT_TYPE`
  - 模板类型下拉与名称映射
- `TM_CONTENT_TEMPLATE`
  - 模板名称下拉与名称映射
- 访问方式
  - 默认使用 JPA Repository
  - 主数据量较小，列表名称在 Service 层批量装配后排序分页
  - 主键生成复用 Oracle 序列 `SEQ_TASKTYPE_AUTH`

## 问题记录与边界

- 旧系统 `actCheck` 未见 JSP 实际调用，本轮不单独提供 Ajax 接口。
- 旧系统 `ctType` 选项排除了 `1002`，新系统保持同样限制。
- 旧 `channelTemplateList` SQL 虽包含 `1002` 模板，但由于模板类型下拉无法选择 `1002`，前端仍按当前模板类型过滤模板名称，不开放这部分记录的新建。
- 本轮不顺带迁移 `短信模板`、`话术管理` 等其他模板菜单。

## 验证清单

- 菜单 SQL 已新增 `0000000208 -> /template-management/channel-template-auth`
- 登录后访问 `/home`，菜单点击进入 `/default/template-management/channel-template-auth`
- 无管理权限时仅可查看列表和详情
- 新增时可以选择任务队列、模板类型，模板名称会随模板类型过滤
- 编辑时任务队列只读，修改模板类型后需重新选择模板名称
- 重复 `(taskCategoryId, contentTemplateId)` 保存返回业务错误
- 模板类型与模板不匹配时返回业务错误
- 删除成功后列表刷新
- 页面与弹窗中文文案无乱码
