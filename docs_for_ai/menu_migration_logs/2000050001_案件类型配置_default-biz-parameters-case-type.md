# 案件类型配置迁移日志

## 菜单信息

- MODEL_ID: `2000050001`
- 菜单名称: 案件类型配置
- 旧 WCS URL: `base/casetype/casetypelist.jsp?objectName=TaskCaseType&objectEvent=Query`
- 新 Angular 路由: `/default/biz-parameters/case-type`
- 前端目录: `wcs_frontend/src/app/pages/biz-parameters/case-type/`
- 后端入口: `CaseTypeController` / `CaseTypeService`
- 菜单来源: `SM_MODEL_NEW`

## 前端实现

- 路由位于 `wcs_frontend/src/app/pages/biz-parameters/biz-parameters-routing.ts`。
- 页面复用 `app-data-list` 展示案件类型列表。
- 查询表单支持案件类型ID、案件类型名称、案件类型名称（英）。
- 新增、编辑、查看弹窗复用 `FormModalService`。
- 接口服务为 `case-type.service.ts`，路径为 `/wcs/task/casetype/*`。

## 后端接口

统一响应结构为 `{ code, message, data, traceId }`，成功 `code = 200`。

- `GET /wcs/task/casetype/query`: 分页查询案件类型。
- `GET /wcs/task/casetype/preadd`: 新增前置接口。
- `POST /wcs/task/casetype/add`: 新增案件类型。
- `GET /wcs/task/casetype/preupdate`: 获取编辑表单数据。
- `POST /wcs/task/casetype/update`: 更新案件类型。
- `GET /wcs/task/casetype/viewdetail`: 查询案件类型详情。
- `DELETE /wcs/task/casetype/remove/{caseTypeId}`: 删除案件类型。

## 数据库依赖

- `TH_CASE_TYPE`: 案件类型主表。
- `TH_TASK_CATEGORY`: 删除案件类型前检查任务类型引用。

关键字段：

- `CASE_TYPE_ID`
- `CASE_TYPE_NAME_CN`
- `CASE_TYPE_NAME_EN`

## 迁移决策

- 本轮只迁移案件类型基础 CRUD。
- 不修改旧系统 `WCS/` 代码。
- 不新增数据库表结构。
- 不额外插入 `SM_ROLE_MODEL`，继续沿用旧 `MODEL_ID=2000050001` 的授权链路。
- 删除案件类型时若存在 `TH_TASK_CATEGORY.CASE_TYPE_ID` 引用，则禁止删除。

## 验证清单

- 登录后访问 `/home`，菜单中“案件类型配置”的 URL 为 `/default/biz-parameters/case-type`。
- 点击菜单进入案件类型配置页面。
- 列表加载成功，分页、查询、刷新可用。
- 新增案件类型保存成功。
- 查看详情显示三项字段。
- 编辑保存后列表刷新。
- 删除未被任务类型引用的案件类型成功。
- 删除已被任务类型引用的案件类型返回业务错误。
- 页面无乱码文案。
