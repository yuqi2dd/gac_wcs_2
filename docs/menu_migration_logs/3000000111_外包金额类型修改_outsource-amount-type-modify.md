# 3000000111 外包金额类型修改 -> `/outsource/amount-type-modify`

## 菜单信息

- `MODEL_ID`: `3000000111`
- 菜单名称: `外包金额类型修改`
- 旧 WCS URL: `collection/outsorc/outsourceTypeEditQuery.jsp?objectName=OutCaseTransmit&objectEvent=View&queryType=OutCaseModify`
- 新路由: `/outsource/amount-type-modify`
- 菜单 SQL: `db_script/init_sm_model_new_menu.sql` 已配置（本任务未改共享文件）
- 说明: 与「外包案件转派」共用旧 `OutCaseTransmitWebAction`，但本菜单在新系统独立包实现，未改 `case-transmit` 目录

## 旧系统入口与动作映射

- 查询入口 JSP: `WCS/war/collection/outsorc/outsourceTypeEditQuery.jsp`
- 结果页 JSP: `WCS/war/collection/outsorc/queryOutTypeModifyResult.jsp`
- `objectName`: `OutCaseTransmit`
- `queryType`: `OutCaseModify`（查询定义见 `WCS/config/spring_query_gac.xml`）
- WebAction: `WCS/src/net/atos/wcs/outsorc/web/OutCaseTransmitWebAction.java`
- 旧 `objectEvent` 到新接口
  - `View` -> `GET /outsource/amount-type-modify/init`
  - `DoQueryPlacType` -> `POST /outsource/amount-type-modify/query`
  - `ModifyType` -> `POST /outsource/amount-type-modify/modify`
- 核心业务: `OutCaseHandler.batchOutTypeModify` / `modifyPlacType`
- 金额计算: `OutSourceHelper.getCasePlacAmount` / `getPlacETAmt`，`TaskHelper.getContractEtAmt`

## JSP 功能盘点

- 查询字段
  - 外包公司 `AgentInfomation.agentId`（`agentList`）
  - 任务队列 `OutsourceCase.taskCategoryId`（`taskTypeName`）
  - 退案日期1/2（运算符 `=` / `<=` / `>=`）
  - 案件 ID
  - 车牌号（`=` / `like` / `in`）
  - 当事人（`=` / `like`）
  - 合同号（`=` / `in` / `like`）
  - 城市 / 省份（`=` / `in` / `like`）
  - 区域代码（必填，`cityRegionList`，排除未授权区域）
  - 外包类型（`outTypeList`）
  - 用户 / 岗位（旧页只读回填；新系统由请求头注入，不展示可改）
  - 排序字段（退案日期）+ 升序/倒序
- 列表列（勾选值为 `caseId`）
  - 区域、城市、省份、当事人、合同号、逾期天数、逾期金额
  - 外包公司、手别、外包日期、外包类型（A/O/C 文案）、退案日期、外包金额、任务队列名称
- 按钮与行为
  - 查询 / 重置
  - 本页全选 / 全选（查询结果全选）
  - 选择目标委外金额类型后点「确定」批量修改
  - 返回查询（新系统留在同一页，通过重新查询承接）
- 条件与交互
  - 区域代码为空禁止查询
  - 未勾选且非全选时禁止提交
  - 修改后重算外包金额，并同步 `PM_AGENT_COMMISSION_INFO`（若存在）

## 国际化清单

- `collectionCaseQuery -> 催收案件查询 -> Collection Case Query`（旧页标题；新页用菜单名）
- `AgentInfomation.agentId -> 外包公司 -> Agent ID`
- `OutsourceCase.taskCategoryId -> 任务队列 -> Task Category ID`
- `OutsourceCase.dueDate1/2 -> 退案日期1/2 -> Due Date2/3`
- `CaseSumNew.caseId -> 案件ID -> Case ID`
- `CaseSumNew.vehicleRegNbr -> 车牌号 -> Vehicle register No.`
- `CaseSumNew.bpMain.businessPartnerNme -> 当事人 -> Business Partner Name`
- `CaseSumNew.contractNo -> 合同号 -> Contract No.`
- `CaseSumNew.cityNme -> 城市 -> City Name`
- `CaseSumNew.stateNme -> 省份 -> Province Name`
- `CaseSumNew.regionCde -> 区域代码 -> Region Code`
- `OutsourceCase.placType -> 外包类型 -> Outsourcing Type`
- `CsUserArea.id.userId -> 用户 -> User`
- `CsUserArea.id.positionId -> 岗位 -> Position`
- `setOrderField -> 设置排序字段 -> Set Ordering Field`
- `OutsourceCase.dueDate -> 退案日期 -> Due Date`
- `CityRegion.regionName -> 区域 -> Region Name`
- `CaseSumNew.overdueDD -> 逾期天数 -> Overdue Days`
- `CaseSumNew.totalOdAmt -> 逾期金额 -> Total Overdue Amount`
- `OutsourceCase.hand -> 手别 -> Hand`
- `OutsourceCase.placDate -> 外包日期 -> Outsourcing Date`
- `OutsourceCase.placAmount -> 外包金额 -> Outsourcing Amount`
- `TaskCategory.taskCategoryNameCn -> 任务队列名称 -> Task Category Name`
- `placAmtType -> 委外金额类型 -> Outsourcing Amount Type`
- `ocaa -> 外包收全款 -> OCA(Total Overdue Amount)`
- `ocah -> 外包收逾期款 -> OCR(Residue Total Amount`
- `ocrp -> 外包收车 -> (zh only key; ListEnum label 外包收车)`
- `selectAllInpage -> 本页全选 -> Select All in Current Page`
- `SelectAll -> 全选 -> Select All`
- `selectOp -> 选择 -> Select`
- `OK -> 确定 -> OK`（结果页按钮）
- `returnBackCaseQuery -> 返回案件查询 -> Back to Case Query`
- `areaCodeNull -> 区域代码不能为空，请确认已分配专员处理区域！ -> Area code can not be null!`
- `Query / Reset / PleaseWaiting` 使用前端通用文案

## 枚举迁移

| 旧枚举名 | 旧类型 | 新承接 | Service 调用点 | 中文 label |
| --- | --- | --- | --- | --- |
| `outTypeList` | ResourceManual | `EnumLoader` + `ListEnum.xml` 已有同名定义 | `AmountTypeModifyService.init` / `placTypeLabelMap` | 是（外包收车/收逾期款/收全款） |
| `agentList` | sql | `EnumLoader` 已有 | `init` | 是 |
| `taskTypeName` | sql | `EnumLoader` 已有 | `init` | 是 |
| `cityRegionList` | sql | `EnumLoader` 已有，再按专员区域过滤 | `init` | 是 |

## 新前端入口

- 路由: `wcs_frontend/config/routes.ts`（共享文件已配置，本任务未改）
- 权限: `outsource.amount-type-modify.view` / `manage`（共享 `access.ts` / `legacy-api.ts` 已配置，本任务未改）
- 页面入口: `wcs_frontend/src/pages/outsource/amount-type-modify/index.tsx`
- 实现目录: `wcs_frontend/src/features/outsource/amount-type-modify/`
  - `index.tsx` 查询 + 勾选范围 + 批量修改
  - `api.ts` / `types.ts`
- i18n: `wcs_frontend/src/locales/index.ts`（中文 key）

## 新后端入口

- Controller: `com.worldline.wcs.web.outsource.amounttypemodify.AmountTypeModifyController`
- Service: `com.worldline.wcs.web.outsource.amounttypemodify.AmountTypeModifyService`
- DTO: `...amounttypemodify.dto.AmountTypeModifyDtos`
- API
  - `GET /outsource/amount-type-modify/init`
  - `POST /outsource/amount-type-modify/query`
  - `POST /outsource/amount-type-modify/modify`
- Repository 复用/扩展
  - `OutsourceCaseRepository.findFirstByCaseId`
  - `ContractSumRepository.findFirstByContractNo`
  - `AgentCommissionInfoRepository.findFirstByCaseIdAndTaskId`
  - `WriteoffsRepository.findFirstByContractId`

## 数据库依赖与数据访问

- 核心表: `PM_OUTSOURCE_CASE`、`CM_CASE_SUM`、`CM_CONTRACT_SUM`、`TH_RU_TASK`、`TH_TASK_CATEGORY`、`TH_CASE_TYPE`、`CT_REGION`、`CT_CSUSER_AREA`、`BD_AGENT_INFOMATION`、`PM_AGENT_COMMISSION_INFO`、`BD_WRITEOFFS`、`RECEIVABLE_PAID`、`RENTAL_AMORTIZATION_SCHEDULE`、`SM_CUTOVER`
- 列表查询: `NamedParameterJdbcTemplate`（多表 join + Oracle 分页 + 专员区域权限条件，与延案菜单同口径）
- 修改落库: JPA Repository 更新外包案件与佣金信息
- 金额重算说明
  - `A`/`C`: 核销后取核销打包金额合计；未核销取 ET 结清金额
  - `O`: 取合同逾期总额
  - 佣金信息在 `C` 时改用核销前后不同佣金基数（`getPlacETAmt` 口径）

## 注释状态

- Controller / Service / DTO / 前端页面与 API 已补中文职责注释
- 金额重算、区域必填、范围选择等关键分支有行内中文说明

## 问题与暂缓

- 旧结果页「返回案件查询」在新系统合并为同页重新查询，不单独跳转
- 旧 `ModifyType` 吞异常后仍回查询页；新系统改为业务异常直接返回，便于定位失败案件
- 用户/岗位查询条件不再作为可编辑字段暴露，统一由 `X-User-Id` / `X-Position-Id` 注入

## 验证清单

- [x] 后端主代码编译通过: `mvn -pl wcs_web -am compile`
- [ ] 后端单元测试: 已新增 `AmountTypeModifyControllerTest` / `AmountTypeModifyServiceTest`；当前仓库另有无关测试编译失败，未能在本环境完整跑通 surefire
- [ ] 前端联调: 登录后打开 `/outsource/amount-type-modify`，选区域查询、本页/全部修改 A/O/C
- [ ] 对照旧 JSP: 查询字段、列表列、全选范围、金额类型下拉、区域必填提示
- [x] 未修改共享禁改文件: `routes.ts` / `access.ts` / `legacy-api.ts` / `init_sm_model_new_menu.sql` / `case-transmit/**`
