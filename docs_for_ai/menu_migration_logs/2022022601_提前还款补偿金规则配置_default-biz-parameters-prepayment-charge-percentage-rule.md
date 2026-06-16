# 2022022601 提前还款补偿金规则配置

## 菜单信息

- `MODEL_ID`: `2022022601`
- 旧菜单名称: `提前还款补偿金规则配置`
- 旧 URL: `base/etconfig/etconfiglist.jsp?objectName=EtConfig&objectEvent=Query`
- 新路由: `/default/biz-parameters/prepayment-charge-percentage-rule`
- 菜单脚本: 已补充到 `db_script/init_sm_model_new_menu.sql`

## 旧系统入口

- 入口 JSP: `WCS/war/base/etconfig/etconfiglist.jsp`
- 新增 JSP: `WCS/war/base/etconfig/etconfignew.jsp`
- 编辑 JSP: `WCS/war/base/etconfig/etconfigedit.jsp`
- `objectName`: `EtConfig`
- `objectEvent`:
  - `Query -> EtConfigWebAction.actQuery`
  - `PreAdd -> EtConfigWebAction.actPreAdd`
  - `Add -> EtConfigWebAction.actAdd`
  - `Edit -> EtConfigWebAction.actEdit`
  - `Update -> EtConfigWebAction.actUpdate`
  - `Remove -> EtConfigWebAction.actRemove`

## JSP 功能清单

- 列表页直接展示全部有效规则，无查询区、无分页。
- 列表列:
  `补偿金类型`、`优先级别`、`实际已还款期数-开始/结束`、`客户利率-开始/结束(%)`、`逾期天数-开始/结束`、`合同状态`、`金融产品名称`、`ET违约金的计算比例(%)`、`备注`。
- 操作:
  `新增`、`编辑`、`删除`。
- 新增/编辑字段:
  `etConfigType`、`priorityId`、`rentalIdStart`、`rentalIdEnd`、`customerRteStart`、`customerRteEnd`、`overdueDdStart`、`overdueDdEnd`、`requestStatusDsc`、`financialProductNme`、`etChargePercentage`、`remark`。
- 校验:
  必填 `etConfigType`、`priorityId`、`etChargePercentage`；
  `rentalIdStart <= rentalIdEnd`；
  `customerRteStart <= customerRteEnd`；
  `overdueDdStart <= overdueDdEnd`。
- 删除行为: 软删除，更新 `CT_ET_CONFIG.IS_VALID='N'`。

## 国际化盘点

- `ET_CHARGE_PERCENTAGE_RULE_SETTINGS -> 提前还款补偿金比例规则配置 -> ET Charge Percentage Rule Settings`
- `EtChargeType -> 补偿金类型 -> EtChargeType`
- `EtCharge -> 补偿金 -> EtCharge`
- `EtChargeReference -> 补偿金参考 -> EtChargeReference`
- `priority -> 优先级别 -> priority`
- `RENTAL_ID_START -> 实际已还款期数-开始 -> Rental Paid From`
- `RENTAL_ID_END -> 实际已还款期数-结束 -> Rental Paid To`
- `CUSTOMER_RTE_START -> 客户利率-开始(%) -> Customer Interest Rate From`
- `CUSTOMER_RTE_END -> 客户利率-结束(%) -> Customer Interest Rate From`
- `OVERDUE_DD_START -> 逾期天数-开始 -> OD From`
- `OVERDUE_DD_END -> 逾期天数-结束 -> OD To`
- `REQUEST_STATUS_DSC -> 合同状态 -> Contract Status`
- `FINANCIAL_PRODUCT_NME -> 金融产品名称 -> FP Full Name`
- `ET_CHARGE_PERCENTAGE -> ET违约金的计算比例(%) -> ET Charge Percentage`
- `remark -> 备注 -> Remark`
- 问题记录:
  旧英文 key 多处为占位或不准确文案，新 React 页面按中文语义修正英文显示，并保留该差异记录。

## 新前端入口

- 页面目录: `wcs_frontend_react/src/features/biz-parameters/prepayment-charge-percentage-rule/`
- 路由入口: `wcs_frontend_react/src/pages/biz-parameters/prepayment-charge-percentage-rule/index.tsx`
- 路由配置: `wcs_frontend_react/config/routes.ts`
- 权限接入:
  - `biz-parameters.prepayment-charge-percentage-rule.view`
  - `biz-parameters.prepayment-charge-percentage-rule.manage`
- 接口:
  - `POST /wcs/bizparameters/et-charge-rule/query`
  - `POST /wcs/bizparameters/et-charge-rule/create`
  - `PUT /wcs/bizparameters/et-charge-rule/update/{id}`
  - `DELETE /wcs/bizparameters/et-charge-rule/delete/{id}`

## 新后端入口

- Controller: `com.worldline.wcs.web.bizparameters.etconfig.EtChargeRuleController`
- Service: `com.worldline.wcs.web.bizparameters.etconfig.EtChargeRuleService`
- Repository: `com.worldline.wcs.web.bizparameters.etconfig.EtChargeRuleRepository`
- Entity: `com.worldline.wcs.web.bizparameters.etconfig.EtChargeRule`
- 数据访问: JPA 单表 CRUD + 软删除

## 数据库依赖

- 表: `CT_ET_CONFIG`
- 主键: `ID`
- 关键字段:
  `ET_CONFIG_TYPE`、`PRIORITY_ID`、`RENTAL_ID_START`、`RENTAL_ID_END`、`CUSTOMER_RTE_START`、`CUSTOMER_RTE_END`、`OVERDUE_DD_START`、`OVERDUE_DD_END`、`REQUEST_STATUS_DSC`、`FINANCIAL_PRODUCT_NME`、`ET_CHARGE_PERCENTAGE`、`REMARK`、`IS_VALID`

## 验证清单

- React 页面可通过 `/biz-parameters/prepayment-charge-percentage-rule` 打开。
- 列表默认返回全部有效规则，并按 `etConfigType`、`priorityId` 排序。
- 新增成功后列表刷新。
- 编辑成功后列表刷新。
- 删除后记录不再出现在列表中。
- 无管理权限时不可见新增、编辑、删除操作。
- 已补后端 controller/service 单测、HomeService 菜单路由测试。
