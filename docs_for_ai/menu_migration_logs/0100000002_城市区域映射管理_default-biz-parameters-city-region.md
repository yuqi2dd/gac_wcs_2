# 0100000002 城市区域映射管理

## 菜单信息

- MODEL_ID: `0100000002`
- MODEL_TYPE_ID: `20000030`
- 菜单名称: `城市区域映射管理`
- 旧 WCS URL: `base/cityinfo/cityinfolist.jsp?objectName=CityInfo&objectEvent=Query`
- 新 Angular 路由: `/default/biz-parameters/city-region`
- 前端页面目录: `wcs_frontend/src/app/pages/biz-parameters/system-entity-manage/city-region/`
- 后端入口目录: `wcs_backend/wcs_web/src/main/java/com/worldline/wcs/web/bizparameters/systementity/cityregion/`
- 菜单来源: `SM_MODEL_NEW`
- 菜单 SQL: `db_script/init_sm_model_new_menu.sql` 已新增 `MODEL_ID='0100000002'`

## 旧系统入口与事件

- 入口 JSP: `WCS/war/base/cityinfo/cityinfolist.jsp`
- 关联 JSP:
  - `WCS/war/base/cityinfo/cityinfonew.jsp`
  - `WCS/war/base/cityinfo/cityinfoupdate.jsp`
  - `WCS/war/base/cityinfo/cityinfoview.jsp`
- objectName: `CityInfo`
- objectEvent:
  - `Query`
  - `PreAdd`
  - `Add`
  - `ViewDetail`
  - `PreUpdate`
  - `Update`
  - `Remove`
- WebAction: `WCS/src/net/atos/wcs/cityinfo/web/CityInfoWebAction.java`

## JSP 功能盘点

- 列表页:
  - 顶部 `New`
  - 行内 `View / Edit / delete`
  - 删除前确认框 `Are you sure delete?`
  - 表格字段来源于 `visibleListableFields`
- 新增页:
  - 字段来源于 `visibleAddableFields`
  - `Save / Back`
  - 旧校验包含 `cityCode` 固定 5 位、`cityName` 最大 30 位
- 编辑页:
  - 主键隐藏
  - 字段来源于 `visibleUpdatableFields`
  - `Save / Back`
- 详情页:
  - 字段来源于 `visibleViewableFields`
  - `Edit / Back`

## 新实现映射

- 前端
  - 独立菜单入口：`/default/biz-parameters/city-region`
  - 容器子页入口：`/default/biz-parameters/system-entity-manage/city-region`
  - 两个入口共用 `CityRegionComponent` 与 `CityRegionService`
  - 通过路由 `data.pageTitle` 区分独立菜单标题与子页标题
- 后端
  - Controller: `CityRegionController`
  - Service: `CityRegionService`
  - Entity: `CityRegion`
  - Repository: `CityRegionRepository`
  - API:
    - `GET /wcs/systementity/cityregion/query`
    - `GET /wcs/systementity/cityregion/preadd`
    - `GET /wcs/systementity/cityregion/detail`
    - `GET /wcs/systementity/cityregion/preupdate`
    - `POST /wcs/systementity/cityregion/add`
    - `POST /wcs/systementity/cityregion/update`
    - `POST /wcs/systementity/cityregion/remove`

## 字段与数据说明

- 新实现实际操作表：`CT_REGION`
- 新实现字段：
  - `regionCode`
  - `regionName`
  - `regionDescription`
  - `regionNameEn`
  - `regionDescriptionEn`
  - `isvalid`
- 说明：
  - 旧菜单名称为“城市区域映射管理”，新实现实际沿用代码表域模型 `CityRegion / CT_REGION`
  - 该命名差异已在路由、菜单 SQL 与本日志中显式记录

## 国际化

- 复用现有前端 key：
  - `区域管理`
  - `区域代码`
  - `区域名称`
  - `区域描述`
  - `新增区域`
  - `编辑区域`
  - `区域详情`
  - `确定删除该区域吗？`
- 新增独立菜单标题 key：
  - `城市区域映射管理 -> zh-CN: 城市区域映射管理 -> en-US: City-Region Mapping`

## 复用关系

- `0000000111 代码表管理` 下继续保留 `city-region` 子页
- `0100000002` 作为独立菜单新增入口，不复制页面或接口
- 当前方案为双入口复用，同一套前后端实现服务两个菜单入口

## 验证清单

- [ ] 访问 `/default/biz-parameters/city-region` 可直接打开页面
- [ ] 访问 `/default/biz-parameters/system-entity-manage/city-region` 仍可正常打开
- [ ] 两个入口列表、查看、新增、编辑、删除行为一致
- [ ] 独立入口标题显示“城市区域映射管理”，子页入口标题显示“区域管理”
- [ ] `CityRegionServiceTest` 覆盖非法编码、重复编码、更新不存在、删除被引用场景
- [ ] `db_script/init_sm_model_new_menu.sql` 中 `MODEL_ID='0100000002'` 与新路由一致
