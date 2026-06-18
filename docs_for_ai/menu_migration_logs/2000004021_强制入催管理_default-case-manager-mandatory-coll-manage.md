# 2000004021 强制入催管理 -> `/default/case-manager/mandatory-coll/manage`

## 菜单信息

- `MODEL_ID`: `2000004021`
- 菜单名称: `强制入催管理`
- 旧 WCS URL: `base/mandatoryColl/mandatoryContractList.jsp?objectName=MandatoryCollMana&objectEvent=Query`
- 新路由: `/case-manager/mandatory-coll/manage`
- 菜单 SQL: `db_script/init_sm_model_new_menu.sql` 已新增 `2000004021 -> /case-manager/mandatory-coll/manage`
- 关联菜单: `2000004020 新增强制入催`，创建侧说明见对应迁移日志

## 旧系统入口与动作映射

- 入口 JSP: `WCS/war/base/mandatoryColl/mandatoryContractList.jsp`
- 历史 JSP: `WCS/war/base/mandatoryColl/contractOPList.jsp`
- `objectName`: `MandatoryCollMana`
- 入口 `objectEvent`: `Query`
- WebAction: `WCS/src/net/atos/wcs/base/mandatoryColl/web/MandatoryCollManaWebAction.java`
- 旧动作映射
  - 管理查询 -> `POST /wcs/case-manager/mandatory-coll/manage/query`
  - 批量取消入催 -> `POST /wcs/case-manager/mandatory-coll/manage/cancel`
  - 批量修改入催阶段 -> `POST /wcs/case-manager/mandatory-coll/manage/update-stage`
  - 操作历史 -> `GET /wcs/case-manager/mandatory-coll/manage/history/{contractNo}`
  - 入催阶段下拉 -> `GET /wcs/case-manager/mandatory-coll/stages`
  - 行内 `查看` -> 复用现有 `/wcs/case-manager/collection-tasks/detail/{taskId}` 详情能力

## JSP 功能盘点

- 查询字段
  - 合同号
  - 入催阶段
  - 是否已出催
  - 是否已入案
- 列表列
  - `操作`
  - `合同号`
  - `客户名称`
  - `合同状态`
  - `金融产品名称`
  - `入催阶段`
  - `出催标识`
  - `是否产生案件`
  - `入催设置时间`
  - `更新时间`
  - `更新人`
- 行内动作
  - `查看`
  - `操作历史`
- 批量操作
  - 结果表多选
  - 选择入催阶段后批量 `修改入催标识`
  - 批量 `取消入催`
- 历史页列
  - `合同号`
  - `操作类型`
  - `入催阶段`
  - `操作人`
  - `操作时间`
- 其它行为
  - 支持分页
  - 支持重置
  - 取消入催仅对未出催记录生效
  - 修改入催阶段仅对未出催且未入案记录生效

## 国际化盘点

- 旧页存在或本次补齐的关键语义
  - `mandatoryContractMana -> 强制入催管理 -> Mandatory Collection Management`
  - `stageTag -> 入催阶段 -> Mandatory Collection Stage`
  - `cancelColl -> 取消入催 -> Cancel Mandatory Collection`
  - `updateMandatoryFlag -> 修改入催标识 -> Update Mandatory Collection Flag`
  - `opHistory -> 操作历史 -> Operation History`
  - `View -> 查看 -> View`
- 本次补齐英文
  - `出催标识 -> Out Collection Flag`
  - `是否产生案件 -> In Case Flag`
  - `入催设置时间 -> Set In Time`
  - `更新时间 -> Updated Time`
  - `更新人 -> Updated By`
  - `操作类型 -> Operation Type`
  - `操作人 -> Operator`
  - `操作时间 -> Operation Time`

## 新前端入口

- 路由: `wcs_frontend/config/routes.ts`
- 页面入口: `wcs_frontend/src/pages/case-manager/mandatory-coll/manage/index.tsx`
- 实际实现: `wcs_frontend/src/features/case-manager/mandatory-coll/manage/index.tsx`
- 权限
  - 路由可见权限: `case-manager.mandatory-coll.manage.view`
  - 页内执行权限: `case-manager.mandatory-coll.manage.execute`
  - 旧 JSP URL 权限映射: `src/services/auth/provider/legacy-api.ts`
- 页面能力
  - 查询、重置、分页
  - 多选后批量取消入催
  - 多选后批量修改入催阶段
  - Drawer 查看操作历史
  - 行内 `查看` 跳现有任务详情；无当前任务时禁用并提示

## 新后端入口

- Controller: `com.worldline.wcs.web.casemanager.mandatorycoll.controller.MandatoryCollController`
- Service: `com.worldline.wcs.web.casemanager.mandatorycoll.service.MandatoryCollService`
- DTO
  - `MandatoryCollManageQueryRequest`
  - `MandatoryCollManageRow`
  - `MandatoryCollBatchUpdateRequest`
  - `MandatoryCollBatchActionResult`
  - `MandatoryCollHistoryRow`
  - `MandatoryCollStageOption`
- API
  - `GET /wcs/case-manager/mandatory-coll/stages`
  - `POST /wcs/case-manager/mandatory-coll/manage/query`
  - `POST /wcs/case-manager/mandatory-coll/manage/cancel`
  - `POST /wcs/case-manager/mandatory-coll/manage/update-stage`
  - `GET /wcs/case-manager/mandatory-coll/manage/history/{contractNo}`

## 数据库依赖与访问方式

- 主表
  - `BD_MANDATORY_CONTRACT`
- 历史表
  - `BD_MANDATORY_OP`
- 辅助查询
  - `CONTRACT`
  - `CONTRACT_BP`
  - `BP_MAIN`
  - `REQUEST_STATUS_CODE`
  - `FINANCIAL_PRODUCT`
  - `TH_RU_TASK`
- 数据访问决策
  - 使用 `NamedParameterJdbcTemplate`
  - 原因: 旧页逻辑本身以旧表查询和批量更新为核心，且需要精确保留未出催、未入案等过滤条件，显式 SQL 更直观稳定

## 管理规则迁移说明

- 批量取消入催
  - 仅处理 `OUT_TAG != 'Y'` 的记录
  - 已出催记录计入跳过
- 批量修改入催阶段
  - 仅处理 `OUT_TAG != 'Y'` 且 `IN_CASE != 'Y'` 的记录
  - 已出催或已入案记录计入跳过
  - 成功时更新 `BD_MANDATORY_CONTRACT` 并写 `BD_MANDATORY_OP`
- 操作历史映射
  - `C -> 创建`
  - `U -> 修改`
  - `O -> 出催`

## 验证清单

- 后端
  - 管理页查询支持四个条件组合
  - 取消入催时已出催记录被跳过
  - 修改阶段时已出催或已入案记录被跳过
  - 历史记录按时间倒序返回，`C/U/O` 映射正确
- 前端
  - 访问 `/default/case-manager/mandatory-coll/manage` 正常渲染
  - 查询、重置、分页可用
  - 批量取消、批量修改阶段、历史 Drawer 均可用
  - 无选中记录、未选阶段、接口失败时提示正确

## 问题与说明

- 旧系统操作历史为独立 JSP，本次改为同页 Drawer 展示，功能等价但交互更轻量。
- 旧系统 `查看` 指向旧案件视图，新系统统一复用现有任务详情页。
