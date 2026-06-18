# 2000004020 新增强制入催 -> `/default/case-manager/mandatory-coll/create`

## 菜单信息

- `MODEL_ID`: `2000004020`
- 菜单名称: `新增强制入催`
- 旧 WCS URL: `base/mandatoryColl/contractquery.jsp?objectName=ContractQueryMC&objectEvent=View&queryType=McContract`
- 新路由: `/case-manager/mandatory-coll/create`
- 菜单 SQL: `db_script/init_sm_model_new_menu.sql` 已新增 `2000004020 -> /case-manager/mandatory-coll/create`
- 关联菜单: `2000004021 强制入催管理`，管理侧说明见对应迁移日志

## 旧系统入口与动作映射

- 入口 JSP: `WCS/war/base/mandatoryColl/contractquery.jsp`
- 结果 JSP: `WCS/war/base/mandatoryColl/contractqueryresult.jsp`
- `objectName`: `ContractQueryMC`
- 入口 `objectEvent`: `View`
- 查询定义: `queryType=McContract`
- WebAction: `WCS/src/net/atos/wcs/base/mandatoryColl/web/ContractQueryMCWebAction.java`
- 旧动作映射
  - `View` -> 新前端创建页入口
  - 查询 `McContract` -> `POST /wcs/case-manager/mandatory-coll/create/query`
  - 批量强制入催 -> `POST /wcs/case-manager/mandatory-coll/create/submit`
  - 入催阶段下拉 -> `GET /wcs/case-manager/mandatory-coll/stages`
  - 行内 `查看` -> 复用现有 `/wcs/case-manager/collection-tasks/detail/{taskId}` 详情能力

## JSP 功能盘点

- 查询字段
  - 合同号
  - 合同申请号
  - 客户名称
  - 手机号
  - 证件类型
  - 证件号码
  - 车牌号
  - 城市代码
  - 合同状态
- 旧查询操作符
  - 合同号: `=` / `like` / `in`
  - 合同申请号: `=` / `like` / `in`
  - 客户名称: `=`
  - 手机号: `=`
  - 证件号码: `=`
  - 车牌号: `=` / `like`
  - 合同状态: `=` / `>`
- 结果列
  - `查看`
  - `合同号`
  - `客户名称`
  - `合同状态`
  - `金融产品名称`
- 批量操作
  - 结果表多选
  - 选择入催阶段
  - 点击 `强制入催`
- 其它行为
  - 支持分页
  - 支持重置
  - 旧查询定义固定排除已入催合同、已出现在案件汇总中的合同，并限制借款人角色与逾期条件

## 国际化盘点

- 旧页存在或本次补齐的关键语义
  - `newMandatory -> 新增强制入催 -> Create Mandatory Collection`
  - `stageTag -> 入催阶段 -> Mandatory Collection Stage`
  - `View -> 查看 -> View`
  - `Search -> 查询 -> Query`
  - `Reset -> 重置 -> Reset`
- 旧页大量列头直接写中文，本次补齐英文
  - `合同号 -> Contract No.`
  - `合同申请号 -> Proposal No.`
  - `客户名称 -> Customer Name`
  - `手机号 -> Phone No.`
  - `证件类型 -> ID Type`
  - `证件号码 -> ID No.`
  - `车牌号 -> Plate No.`
  - `城市代码 -> City Code`
  - `合同状态 -> Contract Status`
  - `金融产品名称 -> Financial Product Name`
  - `强制入催 -> Mandatory Collection`

## 新前端入口

- 路由: `wcs_frontend/config/routes.ts`
- 页面入口: `wcs_frontend/src/pages/case-manager/mandatory-coll/create/index.tsx`
- 实际实现: `wcs_frontend/src/features/case-manager/mandatory-coll/create/index.tsx`
- 权限
  - 新路由权限: `case-manager.mandatory-coll.create.execute`
  - 旧 JSP URL 权限映射: `src/services/auth/provider/legacy-api.ts`
- 页面能力
  - 按旧 `McContract` 条件查询
  - 重置、分页、多选
  - 下拉选择入催阶段
  - 批量提交强制入催
  - 行内 `查看` 跳现有任务详情；无当前任务时禁用并提示

## 新后端入口

- Controller: `com.worldline.wcs.web.casemanager.mandatorycoll.controller.MandatoryCollController`
- Service: `com.worldline.wcs.web.casemanager.mandatorycoll.service.MandatoryCollService`
- DTO
  - `MandatoryCollCreateQueryRequest`
  - `MandatoryCollCreateRow`
  - `MandatoryCollSubmitRequest`
  - `MandatoryCollBatchActionResult`
  - `MandatoryCollStageOption`
- API
  - `GET /wcs/case-manager/mandatory-coll/stages`
  - `POST /wcs/case-manager/mandatory-coll/create/query`
  - `POST /wcs/case-manager/mandatory-coll/create/submit`

## 数据库依赖与访问方式

- 查询依赖
  - `CONTRACT`
  - `CONTRACT_BP`
  - `BP_MAIN`
  - `REQUEST_STATUS_CODE`
  - `FINANCIAL_PRODUCT`
  - `CM_CASE_SUM`
- 写入依赖
  - `BD_MANDATORY_CONTRACT`
  - `BD_MANDATORY_OP`
- 查看跳转解析
  - `TH_RU_TASK`
- 数据访问决策
  - 使用 `NamedParameterJdbcTemplate`
  - 原因: 旧逻辑强依赖旧表结构、批量入库和排除条件，直接保留显式 SQL 更容易对齐旧查询定义并控制批量更新行为

## 创建规则迁移说明

- 仅允许对当前未在 `BD_MANDATORY_CONTRACT` 中的合同发起强制入催
- 提交时必须选择入催阶段且至少选中一条记录
- 成功写入
  - `BD_MANDATORY_CONTRACT`
  - `BD_MANDATORY_OP`
- 本次会补写 `CONTRACT_ID`
- 操作表创建类型写 `C`

## 验证清单

- 后端
  - 创建页查询返回旧结果列和分页结构
  - 空选择、缺少阶段值时返回业务错误
  - 批量强制入催成功写主表和操作表，并回填 `CONTRACT_ID`
  - 重复入催合同被拦截
- 前端
  - 访问 `/default/case-manager/mandatory-coll/create` 正常渲染
  - 查询、重置、分页、多选可用
  - 未选阶段或未选记录时按钮状态和提示正确
  - `查看` 能跳现有任务详情页

## 问题与说明

- 旧系统 `查看` 进入旧案件/任务视图，新系统未单独新建合同详情页，统一复用现有任务详情页。
- 本次仅迁移普通合同强制入催，不包含 SME 变体 `2000004050/2000004051`。
