# 5000000100 专员区域管理 -> /default/biz-parameters/cs-user-area

## 菜单信息
- MODEL_ID: `5000000100`
- MODEL_TYPE_ID: `20000030`
- 菜单名称: `专员区域管理`
- 旧 URL: `base/csuserarea/csarealist.jsp?objectName=CsUserArea&objectEvent=ListCsUser`
- 新路由: `/default/biz-parameters/cs-user-area`
- 菜单脚本: `db_script/init_sm_model_new_menu.sql`

## 旧系统入口与事件
- 入口 JSP:
  - `WCS/war/base/csuserarea/csarealist.jsp`
  - `WCS/war/base/csuserarea/csuserareanew.jsp`
  - `WCS/war/base/csuserarea/csuserareaedit.jsp`
- objectName: `CsUserArea`
- objectEvent:
  - `ListCsUser`
  - `PreAddCsuserarea`
  - `QueryUser`
  - `AddCsuserarea`
  - `EditCsuserarea`
  - `UpdateCsuserarea`
  - `RemoveCsuserarea`
- 旧 WebAction: `WCS/src/net/atos/wcs/csuserarea/web/CsUserAreaWebAction.java`

## JSP 功能盘点与迁移映射
- 列表查询: 按用户筛选映射记录 -> 新接口 `GET /wcs/csuserarea/query?userId=...`
- 新增:
  - 选择专员类型、岗位、用户、区域、类型、外包诉讼标识、逾期区间
  - 岗位变化触发用户联动
  - 逾期区间校验 `odDaysStart < odDaysEnd`
  - 新接口 `POST /wcs/csuserarea/add`
- 编辑:
  - 旧系统仅允许修改逾期区间
  - 新实现保持一致，仅开放 `odDaysStart` 和 `odDaysEnd`
  - 新接口 `GET /wcs/csuserarea/preupdate` + `POST /wcs/csuserarea/update`
- 删除:
  - 列表行删除指定映射
  - 新接口 `POST /wcs/csuserarea/remove`
- 岗位用户联动:
  - 旧 Ajax `objectEvent=QueryUser`
  - 新接口 `GET /wcs/csuserarea/users-by-position`

## 新实现入口

### 前端
- 路由注册:
  - `wcs_frontend/src/app/pages/biz-parameters/biz-parameters-routing.ts`
  - `wcs_frontend/src/app/pages/biz-parameters/cs-user-area/cs-user-area-routing.ts`
- 页面目录:
  - `wcs_frontend/src/app/pages/biz-parameters/cs-user-area/`
- 主要文件:
  - `cs-user-area.component.ts`
  - `cs-user-area.component.html`
  - `cs-user-area.component.less`
  - `cs-user-area.service.ts`
  - `cs-user-area-form.config.ts`

### 后端
- 包目录:
  - `wcs_backend/wcs_web/src/main/java/com/worldline/wcs/web/bizparameters/csuserarea/`
- 主要类:
  - `CsUserAreaController`
  - `CsUserAreaService`
  - `CsUserAreaRepository`
  - `CsUserArea`
  - `CsUserAreaId`
  - `CsUserAreaDtos`
- 兼容回退:
  - `HomeService.mapMenuUrl` 新增旧 JSP 到新路由映射

## 数据库与数据访问
- 主表: `CT_CSUSER_AREA`
- 复合主键字段:
  - `USER_ID`
  - `AREA_CODE`
  - `TASK_CATEGORY`
  - `POSITION_ID`
  - `TYPE`
  - `OD_DAYS_START`
  - `OD_DAYS_END`
  - `OUTSOURCE_LITIGA_FLAG`
- 关联表:
  - `SM_USER`
  - `SM_POSITION`
  - `SM_USER_POSITION`
  - `CT_REGION`
- 数据访问决策:
  - 主体 CRUD 使用 JPA Repository
  - 更新逾期区间使用 Repository native update，避免在 Service 层拼接 SQL

## 国际化
- 新增前端 i18n key（`wcs_frontend/src/assets/i18n/messages.json`）:
  - `专员区域管理`
  - `新增专员区域映射`
  - `编辑专员区域映射`
  - `专员类型`
  - `外包诉讼标识`
  - `逾期天数起始值`
  - `逾期天数结束值`

## 迁移问题与决策
- 旧系统删除接口未显式传入 `OUTSOURCE_LITIGA_FLAG`，新实现删除请求携带完整复合键字段，避免误删。
- 旧系统编辑页不回显原逾期区间，新实现通过 `preupdate` 回显当前值后再修改。

## 验证清单
- [ ] 菜单 SQL 存在 `5000000100 -> /default/biz-parameters/cs-user-area`
- [ ] 首页菜单点击可进入新路由
- [ ] 列表查询支持按用户筛选
- [ ] 新增支持岗位-用户联动
- [ ] 新增/编辑均校验 `odDaysStart < odDaysEnd`
- [ ] 删除生效且不误删
- [ ] 后端单测通过（`CsUserAreaServiceTest`、`HomeServiceCsUserAreaMenuTest`）
- [ ] 前端构建通过
