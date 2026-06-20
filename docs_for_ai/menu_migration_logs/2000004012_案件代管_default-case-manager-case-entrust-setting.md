# 2000004012 案件代管 -> `/default/case-manager/case-entrust-setting`

## 菜单信息

- `MODEL_ID`: `2000004012`
- 菜单名称: `案件代管`
- 旧 WCS URL: `base/entrustment/entrustmentQuery.jsp?objectName=TaskEntrustment&objectEvent=PreQuery`
- 新路由: `/case-manager/case-entrust-setting`
- 菜单 SQL: `db_script/init_sm_model_new_menu.sql` 已补 `2000004012 -> /case-manager/case-entrust-setting`

## 旧系统入口与动作映射

- 入口 JSP: `WCS/war/base/entrustment/entrustmentQuery.jsp`
- 列表 JSP: `WCS/war/base/entrustment/entrustmentlist.jsp`
- 代管弹窗: `WCS/war/base/entrustment/entrustmentset.jsp`
- WebAction: `WCS/src/net/atos/wcs/entrustment/web/TaskEntrustmentWebAction.java`
- 旧 `objectEvent` 到新接口
  - `PreQuery` -> `GET /case-manager/case-entrust-setting/init`
  - `QueryTaskList` -> `POST /case-manager/case-entrust-setting/query`
  - `PreEntrustment` -> `POST /case-manager/case-entrust-setting/pre-entrust`
  - `EntrustmentSave` -> `POST /case-manager/case-entrust-setting/entrust`
  - `EntrustmentCancel` -> `POST /case-manager/case-entrust-setting/cancel`

## JSP 功能盘点

- 查询字段
  - 任务队列 `taskCategoryId`
  - 手机号 `phoneNbr`
  - 车牌号 `vehicleRegistrationNbr`
  - 证件号码 `businessPartnerId`
  - 客户名称 `bpName`
  - 合同号 `contractNo`
  - 逾期天数起止 `dueDateFrom/dueDateTo`
  - 还款状态 `paymentStatus`
  - ET 状态 `etStatus`
  - 重组标识 `restructureFlag`
  - PTP 结果 `ptpBroken`
  - 当前租期起止 `rentalTermsMin/rentalTermsMax`
  - 未还租期起止 `rentalUnPaidMin/rentalUnPaidMax`
  - 城市区域 `regionCode`
  - 付款日起止 `od1DueDaysMin/od1DueDaysMax`
  - 省份 `stateNme`
  - 是否代管 `isEntrustment`
  - 代管用户 `mandataryUser`
- 列表能力
  - 勾选任务
  - 全选/取消全选
  - 批量设置代管
  - 批量取消代管
  - 分页
- 代管弹窗能力
  - 选择岗位
  - 选择多个代管用户
  - 设置代管天数
  - 录入备注
- 业务约束
  - 已代管任务不能再次设置代管
  - 未代管任务不能取消代管
  - 备注最多 300 个中文字符

## 国际化

- `entrustmentError -> 当前选中案件已设置代管，不能设置代管！ -> Current selected case has beend entrusted,can not entrust again!`
- `entrustmentSelect -> 请选择需要代管的案件！ -> Please select case of need entrustment!`
- `entrustmentCancelError -> 当前选中案件未代管，不能取消代管！ -> Current selected case does not entrust,can not cancel!`
- `entrustmentCancelSelect -> 请选择需要取消代管的案件！ -> Please select case of need cancel entrustment!`
- 其余字段展示按新前端 `t('中文')` 管理，中英文案落在 `wcs_frontend/src/locales/index.ts`

## 新前端入口

- 路由: `wcs_frontend/config/routes.ts`
- 权限: `case-manager.case-entrust-setting.execute`
- 页面入口: `wcs_frontend/src/pages/case-manager/case-entrust-setting/index.tsx`
- 实际实现: `wcs_frontend/src/features/case-manager/case-entrust-setting/`

## 新后端入口

- Controller: `com.worldline.wcs.web.casemanager.caseEntrust.controller.CaseEntrustSettingController`
- Service: `com.worldline.wcs.web.casemanager.caseEntrust.service.CaseEntrustSettingService`
- API
  - `GET /case-manager/case-entrust-setting/init`
  - `POST /case-manager/case-entrust-setting/query`
  - `POST /case-manager/case-entrust-setting/pre-entrust`
  - `POST /case-manager/case-entrust-setting/entrust`
  - `POST /case-manager/case-entrust-setting/cancel`

## 数据库依赖与访问方式

- 核心表
  - `TH_RU_TASK`
  - `BD_CASE_ENTRUSTMENT`
  - `CM_CASE_SUM`
  - `CONTRACT`
  - `BP_INDIVIDUAL`
  - `PHONE_VIEW`
  - `CT_REGION`
  - `TH_TASK_CATEGORY`
  - `TH_TASK_CATEGORY_POSITION`
  - `SM_POSITION`
  - `SM_USER_POSITION`
  - `SM_USER`
- 数据访问决策
  - 多表列表查询与批量更新使用 `NamedParameterJdbcTemplate`
  - 代管记录持久化复用 `CaseEntrustmentRepository`
  - 岗位/用户候选复用现有 `PositionRepository`、`UserRepository`、`UserPositionRepository`

## 问题与差异

- 不迁移旧 `SM_USER.IS_ENTRUSTMENT` 全局锁人副作用，新系统只以 `TH_RU_TASK.IS_ENTRUSTMENT + BD_CASE_ENTRUSTMENT.VALID` 判断代管状态。
- 旧系统写 `SysCollection/BENT` 的附带记录本轮未承接，当前迁移范围只覆盖菜单显式要求的查询、设置代管和取消代管。

## 验证清单

- 菜单进入 `/case-manager/case-entrust-setting`
- 默认查询仅显示未代管任务
- 设置代管成功后任务不再出现在默认查询列表
- 取消代管成功后任务重新回到默认查询列表
- 混选状态不一致的任务会被前后端双重拦截
