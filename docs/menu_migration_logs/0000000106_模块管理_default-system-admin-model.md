# 0000000106 模块管理

## 菜单信息

- MODEL_ID: `0000000106`
- MODEL_TYPE_ID: `20000005`
- 菜单名称: `模块管理`
- 旧入口: `base/model/modellist.jsp?objectName=Model&objectEvent=Query`
- 新路由: `/default/system-admin/model`
- 菜单 SQL: `db_script/init_sm_model_new_menu.sql` 已存在映射

## 旧系统入口与事件

- JSP:
  - `WCS/war/base/model/modellist.jsp`
  - `WCS/war/base/model/modelnew.jsp`
  - `WCS/war/base/model/modelupdate.jsp`
  - `WCS/war/base/model/modelview.jsp`
- objectName: `Model`
- objectEvent:
  - `Query`
  - `PreAdd`
  - `Add`
  - `PreUpdate`
  - `Update`
  - `ViewDetail`

## 旧页面功能盘点

- 列表页支持按元数据展示模块列表。
- 详情页支持查看单条模块信息。
- 新增页支持录入模块并保存。
- 编辑页支持更新模块信息。
- 旧页面未显式看到删除入口，本次新系统首轮补入删除能力。

## 新系统实现

### 前端

- 路由: `wcs_frontend/src/app/pages/system-admin/system-admin-routing.ts`
- 页面目录: `wcs_frontend/src/app/pages/system-admin/model/`
- 页面文件:
  - `model.component.ts`
  - `model.component.html`
  - `model.service.ts`
  - `model-form.ts`

### 后端

- Controller: `wcs_backend/wcs_web/src/main/java/com/worldline/wcs/web/system/controller/ModelController.java`
- Service: `wcs_backend/wcs_web/src/main/java/com/worldline/wcs/web/system/service/ModelService.java`
- Repository: `wcs_backend/wcs_web/src/main/java/com/worldline/wcs/web/system/repository/ModelRepository.java`
- Entity: `wcs_backend/wcs_web/src/main/java/com/worldline/wcs/web/system/entity/Model.java`
- 依赖:
  - `ModelTypeRepository`
  - `RoleModelRepository`

## 新接口映射

- `POST /model/query`
  - 对应旧系统 `Query`
- `GET /model/detail/{modelId}`
  - 对应旧系统 `ViewDetail`
- `POST /model/create`
  - 对应旧系统 `Add`
- `PUT /model/update/{modelId}`
  - 对应旧系统 `Update`
- `DELETE /model/delete/{modelId}`
  - 新系统补充能力
- `GET /model-type/options`
  - 新系统新增，只用于模块类型下拉

## 数据表依赖

- 主表: `SM_MODEL_NEW`
- 模块类型表: `CT_MODEL_TYPE`
- 角色关联表: `SM_ROLE_MODEL`

字段落点:

- `MODEL_ID`
- `MODEL_TYPE_ID`
- `MODEL_NAME`
- `MODEL_NAME_ENG`
- `MODEL_URL`
- `MODEL_KEY`
- `ICON`

说明:

- `SM_MODEL_NEW` 无模块级 `sort` 字段，新系统已去掉前端伪造的“显示顺序”能力。

## 删除限制

- 删除前检查 `SM_ROLE_MODEL.MODEL_ID` 是否引用当前模块。
- 若已被角色引用，返回业务异常并阻止删除。

## 验证清单

- [ ] 菜单 `/default/system-admin/model` 可打开
- [ ] 列表可按 `modelId`、`modelName` 查询
- [ ] 详情接口返回单条模块数据
- [ ] 新增成功写入 `SM_MODEL_NEW`
- [ ] 重复 `modelId` 新增被拦截
- [ ] 不存在的 `modelTypeId` 被拦截
- [ ] 编辑成功更新 `modelTypeId / modelName / modelNameEng / modelUrl / icon`
- [ ] `modelId`、`modelKey` 在编辑时不可修改
- [ ] 未被引用的模块可删除
- [ ] 已被 `SM_ROLE_MODEL` 引用的模块不可删除
- [ ] 前端模块类型下拉正常加载
- [ ] 前端不再展示 `sort`
