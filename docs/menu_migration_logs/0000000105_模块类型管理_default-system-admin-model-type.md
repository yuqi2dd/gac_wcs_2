# 0000000105 模块类型管理

## 菜单信息

- MODEL_ID: `0000000105`
- MODEL_TYPE_ID: `20000005`
- 菜单名称: `模块类型管理`
- 旧入口: `base/modeltype/modeltypelist.jsp?objectName=ModelType&objectEvent=Query`
- 新路由: `/system-admin/model-type`

## 旧系统入口与事件

- Angular 页面目录: `wcs_frontend/src/app/pages/system-admin/model-type/`
- 旧接口:
  - `POST /model-type/query`
  - `GET /model-type/detail/{modelTypeId}`
  - `GET /model-type/options`
  - `POST /model-type/create`
  - `PUT /model-type/update/{modelTypeId}`
  - `DELETE /model-type/delete/{modelTypeId}`

## React 实现

- 页面入口: `wcs_frontend_react/src/pages/system-admin/model-type/index.tsx`
- 业务目录: `wcs_frontend_react/src/features/system-admin/model-type/`
- 交互模式:
  - `ProTable` 查询列表
  - `ModalForm` 新增/编辑
  - `Drawer + ProDescriptions` 查看详情

## 字段与校验

- 查询字段:
  - `modelTypeId`
  - `modeltypeName`
- 表单字段:
  - `modelTypeId`
  - `modeltypeName`
  - `modeltypeNameEn`
  - `isvalid`
  - `icon`
  - `sort`

## 验证清单

- [ ] 菜单 `/system-admin/model-type` 可打开
- [ ] 列表查询、分页正常
- [ ] 详情可查看
- [ ] 新增成功写入
- [ ] 编辑成功更新
- [ ] 删除成功或按后端业务限制提示失败
- [ ] `GET /model-type/options` 可供模块管理复用
