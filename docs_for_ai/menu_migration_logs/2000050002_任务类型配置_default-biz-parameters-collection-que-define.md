# 任务类型配置迁移日志

## 菜单信息

- MODEL_ID: `2000050002`
- 菜单名称: 任务类型配置
- 旧 WCS URL: `base/taskcategory/taskcategorylist.jsp?objectName=TaskCategory&objectEvent=Query`
- 新 Angular 路由: `/default/biz-parameters/collection-que-define`
- 前端目录: `wcs_frontend/src/app/pages/biz-parameters/collection-que-define/`
- 后端入口: `TaskCategoryController` / `TaskCategoryService`
- 菜单来源: `SM_MODEL_NEW`

## 前端实现

- 路由位于 `wcs_frontend/src/app/pages/biz-parameters/biz-parameters-routing.ts`。
- 页面复用 `app-data-list` 展示任务类型列表。
- 弹窗表单复用 `FormModalService`。
- 接口服务为 `collection-que-define.service.ts`，路径保持 `/wcs/task/taskcategory/*`。
- 页面标题、表格列、弹窗标题和删除确认文案统一为“任务类型配置”。

## 后端接口

统一响应结构为 `{ code, message, data, traceId }`，成功 `code = 200`。

- `GET /wcs/task/taskcategory/query`: 分页查询任务类型。
- `GET /wcs/task/taskcategory/preadd`: 获取新增表单案件类型下拉。
- `POST /wcs/task/taskcategory/add`: 新增任务类型。
- `GET /wcs/task/taskcategory/preupdate`: 获取编辑表单数据。
- `POST /wcs/task/taskcategory/update`: 更新任务类型。
- `GET /wcs/task/taskcategory/viewdetail`: 查询任务类型详情。
- `DELETE /wcs/task/taskcategory/remove/{taskCategoryId}`: 删除任务类型。

## 数据库依赖

- `TH_TASK_CATEGORY`: 任务类型主表。
- `TH_CASE_TYPE`: 案件类型下拉表。
- `TH_TASK_CATEGORY_POSITION`: 删除任务类型前检查岗位权重映射。

关键字段：

- `TASK_CATEGORY_ID`
- `CASE_TYPE_ID`
- `TASK_CATEGORY_NAME_CN`
- `TASK_CATEGORY_NAME_EN`
- `HANGUP_FLAG`
- `ASSIGN_METHOD`
- `ASSIGN_STRATEGY`
- `HAND`
- `IS_SYS_CATEGORY`

## 迁移决策

- 本轮只做任务类型 CRUD 和案件类型下拉。
- 不迁移任务类型-岗位映射弹窗；岗位权重关系由“队列岗位权重”页面维护。
- 删除任务类型时若存在岗位权重映射，则禁止删除。
- 前端保留当前目录和 service 路径，只修正文案、类型和刷新逻辑。
- 业务代码注释只描述当前类和方法职责，迁移背景保留在本文档。

## 问题记录

- 当前页面文件已有正常 UTF-8 中文内容，但 PowerShell 默认编码读取时会显示乱码；排查时应显式使用 UTF-8。
- 页面原显示名为“催收队列配置”，本轮按菜单目标统一为“任务类型配置”。
- 当前页面只使用 CRUD 接口，不需要实现 `viewposition`、`presetmapping`、`updateposition`。

## 验证清单

- 登录后访问 `/home`，菜单中“任务类型配置”的 URL 为 `/default/biz-parameters/collection-que-define`。
- 点击菜单进入任务类型配置页面。
- 列表加载成功，分页和刷新可用。
- 新增弹窗能加载案件类型下拉并保存成功。
- 查看详情显示案件类型名称。
- 编辑保存后列表刷新。
- 删除无绑定任务类型成功。
- 删除存在岗位权重映射的任务类型返回业务错误。
- 页面无乱码文案。
## 查询条件

- 前端查询表单支持：任务队列ID、任务类型、任务队列名称、任务队列名称（英）、暂挂标识、是否系统队列。
- `/wcs/task/taskcategory/query` 支持同名 GET 参数；任务队列ID和中英文名称为模糊匹配，任务类型、暂挂标识、是否系统队列为精确匹配。
- 接口继续保留 `sys_query_field` / `sys_query_value` 白名单查询能力，便于兼容已有调用方。
