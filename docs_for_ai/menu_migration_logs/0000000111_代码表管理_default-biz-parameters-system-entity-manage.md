# 代码表管理迁移日志

## 菜单信息

- MODEL_ID: `0000000111`
- MODEL_TYPE_ID: `20000030`
- 菜单名称: `代码表管理`
- 旧 WCS URL: `base/systemcode/syatem_entity_manage.jsp`
- 新 Angular 路由: `/default/biz-parameters/system-entity-manage`
- 前端目录: `wcs_frontend/src/app/pages/biz-parameters/system-entity-manage/`
- 后端入口:
  - `AttachmentTypeController`
  - `CityRegionController`
  - `FraudFlagController`
  - `ClientGroupCodeController`
- 菜单来源: `SM_MODEL_NEW`

## 旧系统入口与功能范围

旧入口 JSP `syatem_entity_manage.jsp` 左侧只挂 4 个子功能：

- `attachmenttype/attachmenttypelist.jsp?objectName=AttachmentType&objectEvent=Query`
- `cityregion/cityregionlist.jsp?objectName=CityRegion&objectEvent=Query`
- `fraudcode/fraudcodelist.jsp?objectName=FraudFlag&objectEvent=Query`
- `clientgroupcode/clientgroupcodelist.jsp?objectName=ClientGroupCode&objectEvent=Query`

本次严格按旧入口迁移，不纳入 `overdue-flag`。

## JSP 功能盘点

四个子页的共性功能：

- 列表页显示表格。
- 顶部 `New` 按钮进入新增页。
- 行内 `View / Edit / delete`。
- 删除前弹出确认。
- 新增/编辑页有 `Save / Back`。
- 查看页只读展示记录。

字段范围：

- 附件类型: `typId`、`typName`、`typDesc`、`isvalid`
- 区域: `regionCode`、`regionName`、`regionDesc`、`regionNameEn`、`regionDescEn`、`isvalid`
- 欺诈标识: `fraudId`、`fraudName`、`description`、`updateUserId`、`updateDt`
- 敏感客户群标识: `clientGroupId`、`clientGroupName`、`description`、`updateUserId`、`updateDt`

## 国际化盘点

- `Attachment.Type` -> `附件类型` -> `Attachment Type`
- `Attachment.Type.Id` -> `附件类型代码` -> `Attachment Type ID`
- `Attachment.Type.Name` -> `附件类型名称` -> `Attachment Type Name`
- `Attachment.Type.Desc` -> `附件类型描述` -> `Attachment Type Description`
- `CityRegion` -> `区域` -> `Region`
- `CityRegion.regionCode` -> `区域代码` -> `Region Code`
- `CityRegion.regionName` -> `区域` / `区域名称` -> `Region` / `Region Name`
- `fraudCode` -> `欺诈标识` -> `Fraud Code`
- `ClientGroupCode` -> `敏感客户群标识` -> `Sensitive Client Group Code`
- `View` -> `查看` -> `View`
- `Edit` -> `编辑` -> `Edit`
- `delete` / `Delete` -> `删除` -> `Delete`
- `Save` -> `保存` -> `Save`
- `Back` -> `返回` -> `Back`
- `isDelete` -> `确定要删除此数据？` -> `Are you sure to delete this data?`

说明：

- 新前端优先复用 `messages.json` 里已有的中文 key。
- 旧属性文件里 `CityRegion.regionName` 中文值等于“区域”，而前端表头按现有菜单习惯展示为“区域名称”。

## 新前端实现

- 容器页保留左侧菜单 + 右侧子页承载结构。
- 子路由只保留 4 项：
  - `attachment-type-list`
  - `city-region`
  - `fraud-flag`
  - `client-group-code`
- 默认子路由跳转 `attachment-type-list`。
- 清理了旧草稿中的：
  - 多余 `overdue-flag`
  - 重复子路由
  - 混用旧接口路径
  - 乱码标题/文案

## 新后端实现

统一新增 4 组 REST API，路径前缀均为 `/wcs/systementity/...`：

- 附件类型 `/attachmenttype`
  - `GET /query`
  - `GET /preadd`
  - `GET /detail`
  - `GET /preupdate`
  - `POST /add`
  - `POST /update`
  - `POST /remove`
- 区域 `/cityregion`
  - `GET /query`
  - `GET /preadd`
  - `GET /detail`
  - `GET /preupdate`
  - `POST /add`
  - `POST /update`
  - `POST /remove`
- 欺诈标识 `/fraudflag`
  - `GET /query`
  - `GET /preadd`
  - `GET /detail`
  - `GET /preupdate`
  - `POST /add`
  - `POST /update`
  - `POST /remove`
- 敏感客户群标识 `/clientgroupcode`
  - `GET /query`
  - `GET /preadd`
  - `GET /detail`
  - `GET /preupdate`
  - `POST /add`
  - `POST /update`
  - `POST /remove`

## 数据库依赖与访问决策

- `CT_ATMT_TYPE`
- `CT_REGION`
- `CT_FRAUD`
- `CT_SENSITIVE_CLIENT_GROUP`

实现决策：

- 本次 4 个子功能均采用 JPA Entity + Repository。
- 列表查询使用简单分页排序，不引入 `JdbcTemplate`。
- 删除时若命中数据库约束，统一转成业务错误返回，避免前端假成功。
- 欺诈标识、敏感客户群标识在新增/更新时写入 `X-User-Id` 与当前时间到 `updateUserId` / `updateDt`。

## 问题记录

- 原前端半成品将 `代码表管理` 与额外的 `overdue-flag` 混在一起，不符合旧 JSP 范围。
- 原前端子路由中存在重复定义。
- 原前端 4 个子页分别调用 `/supplement/*`、`/workbench/*`、`/wcs/caseflag/*` 等不同草稿接口，无法与当前仓库后端对应。
- 原前端文件中存在较多乱码标题和按钮文案。

## 菜单 SQL 一致性

- `db_script/init_sm_model_new_menu.sql` 已存在：
  - `MODEL_ID='0000000111'`
  - `MODEL_URL='/default/biz-parameters/system-entity-manage'`
- 本次未修改 `MODEL_ID`、`MODEL_TYPE_ID`、菜单英文名和 icon。

## 验证清单

- 访问 `/default/biz-parameters/system-entity-manage` 能进入容器页。
- 左侧仅显示 4 个子项，顺序与旧 JSP 一致。
- 四个子页列表可加载。
- 新增、查看、编辑、删除流程可走通。
- 删除被引用记录时返回明确错误。
- `overdue-flag` 不再出现在本菜单路由中。
- 前端构建通过。
- 后端单测覆盖新增校验、字段映射和删除约束转换。
