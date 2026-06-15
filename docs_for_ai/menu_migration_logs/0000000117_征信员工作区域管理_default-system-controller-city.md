# 0000000117 征信员工作区域管理

## 菜单信息

- MODEL_ID: `0000000117`
- 菜单名称: `征信员工作区域管理`
- 旧 URL: `base/controllercity/citylist.jsp?objectName=FieldCity&objectEvent=QueryCity`
- 新路由: `/default/system/controller-city`
- 菜单来源: `SM_MODEL_NEW`
- 菜单 SQL: `db_script/init_sm_model_new_menu.sql` 已补充

## 旧系统入口

- 入口 JSP: `WCS/war/base/controllercity/citylist.jsp`
- 关联 JSP:
  - `WCS/war/base/controllercity/allcitylist.jsp`
  - `WCS/war/base/controllercity/fieldcitylist.jsp`
  - `WCS/war/base/controllercity/fieldcitynew.jsp`
  - `WCS/war/base/controllercity/fieldcityview.jsp`
- objectName: `FieldCity`
- objectEvent:
  - `QueryCity`
  - `QueryAll`
  - `QueryController`
  - `PreAdd`
  - `AddController`
  - `View`
  - `UpdateController`
  - `RemoveController`
- WebAction: `WCS/src/net/atos/wcs/field/web/FieldCityWebAction.java`

## JSP 功能盘点

- 左侧区域:
  - `所有区域` 链接
  - 省份下拉
  - 城市下拉
- 右侧默认页:
  - 所有区域分页列表
  - 列: 城市编码、城市名称、岗位ID、岗位名称、权重
- 右侧单城市页:
  - 列: 岗位ID、岗位名称、权重、操作
  - 操作: 新增、编辑、删除
- 新增页:
  - 岗位下拉
  - 城市只读
  - 权重输入
- 编辑页:
  - 岗位只读
  - 城市/城市编码只读
  - 权重输入
- 冲突提示:
  - `existedPositionInCon`
  - `existedPositionInField`

## 国际化字段

- `controllercity -> 征信员工作区域映射 -> Controller-City Mapping`
- `allcity -> 所有区域 -> All City`
- `CaseSumNew.stateNme -> 省份 -> Province Name`
- `CaseSumNew.cityNme -> 城市 -> City Name`
- `PositionId -> 岗位ID -> Position ID`
- `PositionName -> 岗位名称 -> Position Name`
- `power -> 权重 -> Power`
- `existedPositionInCon -> 此岗位已经在征信员岗位与城市映射功能里分配 -> This controller position has been set the mapping relation with the city`
- `existedPositionInField -> 此岗位已经在实地岗位与城市映射功能里分配 -> This field position has been set the mapping relation with the city`

## 新实现

- 前端:
  - 路由: `/default/system/controller-city`
  - 页面目录: `wcs_frontend/src/app/pages/system/field-city/`
  - 共享页面按 `mappingType=CONTROLLER` 渲染
- 后端:
  - Controller: `FieldCityController`
  - Service: `FieldCityService`
  - DTO: `FieldCity*`
  - Repository: `FieldCityRepository`、`CityCodeRepository`、`StateCodeRepository`
- 共享实现:
  - 与 `0000000115` 共用同一套前后端实现
  - 通过 `FIELD/CONTROLLER` 和 `CT_FIELD_CITY.IS_CONTROLLER = N/Y` 分流

## 数据库依赖

- `CT_FIELD_CITY`
- `CITY_CODE`
- `STATE_CODE`
- `SM_POSITION`

## 验证清单

- [ ] 菜单 `/default/system/controller-city` 可打开
- [ ] 默认展示所有区域分页列表
- [ ] 省份切换后自动带出城市
- [ ] 选择城市后展示单城市岗位映射
- [ ] 新增、编辑、删除成功
- [ ] 冲突提示文案正确
- [ ] `/home` 旧 URL 正确映射到新路由

## 问题记录

- 无
