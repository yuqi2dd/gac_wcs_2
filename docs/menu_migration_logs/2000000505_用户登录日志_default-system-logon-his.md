# 用户登录日志迁移日志

## 菜单信息

- MODEL_ID: `2000000505`
- 菜单名称: `用户登录日志`
- 旧 WCS URL: `base/logonHis/logonHis.jsp?objectName=Login&objectEvent=ViewList`
- 新 Angular 路由: `/default/system/logon-his`
- 前端目录: `wcs_frontend/src/app/pages/system/logon-his/`
- 后端入口: `LogonHisController` / `LogonHisService`
- 菜单 SQL: 已加入 `db_script/init_sm_model_new_menu.sql`

## 旧系统入口与行为

- 入口 JSP: `WCS/war/base/logonHis/logonHis.jsp`
- objectName: `Login`
- objectEvent: `ViewList`
- 旧查询逻辑: `WCS/frame/workbench/functions/common/web/LoginWebAction.actViewList()`
- 旧过滤逻辑: `WCS/frame/workbench/functions/common/web/LoginCheckHandler.getViewList(...)`

旧页只包含只读查询与列表分页，没有新增、编辑、删除、导出、详情弹窗。

## JSP 功能盘点

- 查询条件
  - `userId`
  - `clientIp`
  - `loginTime1`
  - `loginTime2`
- 表格列
  - `userId`
  - `clientIp`
  - `loginTime`
  - `logoutTime`
  - `loginResultMap[logoutType]`
- 排序
  - `order by loginTime desc`

## 国际化盘点

- `logonHis -> 用户登录日志 -> User Login Log`
- `UserID -> 用户ID -> User ID`
- `clientIp -> 客户端IP -> Client IP`
- `loginTime -> 登录时间 -> Login Time`
- `logoutTime -> 退出时间 -> Logout Time`
- `loginResult -> 登录结果 -> Login Result`

登录结果枚举来源旧 `ListEnum.xml` 的 `loginResult`。新系统改为后端维护共用 `LogonResultCode` 码表，并仅返回中文文案作为前端 i18n key，英文翻译由前端资源维护。

## 新系统实现

- 后端接口
  - `POST /logon-his/query`
  - 请求体: `SearchCommonVO<LogonHisFilterDto>`
  - 返回: `ApiResponse<PageInfo<LogonHisDto>>`
- 查询条件
  - `userId` 精确匹配
  - `clientIp` 精确匹配
  - `loginTimeStart/loginTimeEnd` 时间区间
- 前端能力
  - 查询
  - 重置
  - 刷新
  - 分页
  - 登录结果按当前语言翻译后端返回的中文 key

## 数据依赖

- 表: `SM_LOGON_HIS`
- 复用实体: `wcs_backend/.../system/entity/LogonHis.java`
- 未新增表、未修改表结构

## 问题与说明

- 旧系统时间输入使用 JSP 日期控件并支持时分秒；新前端采用时间选择器，继续传 `yyyy-MM-dd HH:mm:ss`。
- 未实现旧页之外的功能，因为旧页本身无新增、编辑、删除、导出或详情能力。
- 未依赖旧 `EnumLoader`，避免把旧枚举装载机制带入新系统。

## 验证清单

- 访问 `/default/system/logon-his` 可以打开页面。
- 无条件查询可返回分页结果。
- `userId`、`clientIp`、时间区间过滤生效。
- 列表按 `loginTime desc` 排序。
- 中英文切换后，“登录结果”列文案正确。
