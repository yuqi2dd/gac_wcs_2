# 0000000118 催收代码管理

## 菜单信息
- `MODEL_ID`: `0000000118`
- 菜单名称: `催收代码管理`
- 旧 URL: `base/collectioncode/collectioncodelist.jsp?objectName=CollectionCode&objectEvent=Query`
- 新路由: `/default/biz-parameters/collection-code`
- 菜单脚本: `db_script/init_sm_model_new_menu.sql`
- 备注: 本次纠正了新系统中 `0000000118 -> /default/biz-parameters/action-code` 的误占用。

## 旧系统入口与功能盘点
- 入口 JSP
  - `WCS/war/base/collectioncode/collectioncodelist.jsp`
  - `WCS/war/base/collectioncode/collectioncodenew.jsp`
  - `WCS/war/base/collectioncode/collectioncodeupdate.jsp`
  - `WCS/war/base/collectioncode/collectioncodeview.jsp`
- `objectName`: `CollectionCode`
- `objectEvent`
  - `Query`
  - `PreAdd`
  - `Add`
  - `PreUpdate`
  - `Update`
  - `ViewDetail`
  - `Remove`
- 可见功能
  - 列表查询、分页、查看、新增、编辑、删除、返回
  - 列表字段: 催收代码、名称、备注、是否具有承诺金额属性、所属案件类型
  - 表单字段: `collectionCodeId`、`collectionCodeName`、`collectionCodeComment`、`isEffectable`、`isPtpAmount`、`appointmentDay`
  - 复合字段“所属案件类型”由以下 8 个 Y/N 字段组成
    - `blPhoneColl`
    - `blFieldColl`
    - `blOutsrColl`
    - `blLitigColl`
    - `blRepossCol`
    - `blInfRepair`
    - `blOtherBowl`
    - `blPreWrtoff`

## 新系统落地
- 前端
  - 路由: `/default/biz-parameters/collection-code`
  - 页面目录: `wcs_frontend/src/app/pages/biz-parameters/collection-code/`
  - 文件
    - `collection-code.component.ts`
    - `collection-code.component.html`
    - `collection-code.service.ts`
    - `collection-code-form.config.ts`
- 后端
  - Controller: `wcs_backend/wcs_web/src/main/java/com/worldline/wcs/web/bizparameters/collectioncode/CollectionCodeController.java`
  - Service: `.../CollectionCodeService.java`
  - Entity: `.../CollectionCode.java`
  - Repository: `.../CollectionCodeRepository.java`
  - DTO/Request/Response: `.../CollectionCodeDtos.java`
- API
  - `GET /wcs/collectioncode/query`
  - `GET /wcs/collectioncode/preadd`
  - `GET /wcs/collectioncode/detail`
  - `GET /wcs/collectioncode/preupdate`
  - `POST /wcs/collectioncode/add`
  - `POST /wcs/collectioncode/update`
  - `POST /wcs/collectioncode/remove`

## 数据与校验
- 表: `CT_COLLECTION_CODE`
- 主键: `COLLECTION_CODE_ID`
- 默认列策略
  - `SCORE=1`
  - `IS_CONTACTABLE='Y'`
  - `IS_STATBLE='Y'`
  - `TIME_UNIT='d'`
- 校验
  - `collectionCodeId`: 8 位字母或数字，新增时唯一
  - `collectionCodeName`: 必填，最大 15
  - `collectionCodeComment`: 必填，最大 60
  - `appointmentDay`: 非负整数
  - `isEffectable` / `isPtpAmount` / 8 个案件类型标记: `Y` 或 `N`

## 国际化
- 已补充前端文案 key
  - `催收代码管理`
  - `催收代码`
  - `催收代码名称`
  - `催收代码备注`
  - `是否具有承诺金额属性`
  - `所属案件类型`
  - `电话催收`
  - `实地催收`
  - `外包`
  - `诉讼`
  - `车辆处置`
  - `信息修复`
  - `其他`
  - `待核销`
  - `新增催收代码`
  - `编辑催收代码`
  - `催收代码详情`
  - `确认删除催收代码 {id}？`

## 遗留与说明
- 未修改旧 `WCS/` 代码，仅将其作为迁移依据。
- `collectionCodeNameEn`、`collectionCodeCommentEn` 暂未提供前端维护入口；列表和详情优先按当前语言环境返回 I18N 展示值。
- mock 菜单文件若因历史编码问题无法安全补丁更新，需要单独按原编码修正 `action-code -> collection-code`。

## 验证清单
- 菜单 SQL `0000000118` 指向 `/default/biz-parameters/collection-code`
- 前端路由可加载页面
- 列表展示、分页、查看、新增、编辑、删除正常
- 8 个案件类型勾选值与后端字段双向映射正确
- 后端接口完成唯一性、不存在、非法参数校验
