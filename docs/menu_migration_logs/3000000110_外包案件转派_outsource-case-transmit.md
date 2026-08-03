# 3000000110 外包案件转派

## 菜单信息

- `MODEL_ID`: `3000000110`
- 菜单名称: `外包案件转派`
- 旧 URL: `collection/outsorc/outsourceQuery.jsp?objectName=OutCaseTransmit&objectEvent=View&queryType=OutCase`
- 新路由: `/outsource/case-transmit`
- 菜单 SQL: 已在 `db_script/init_sm_model_new_menu.sql`（共享配置，本次未改）

## 旧系统入口与事件

- 入口 JSP: `WCS/war/collection/outsorc/outsourceQuery.jsp`
- 结果/转派 JSP: `WCS/war/collection/outsorc/queryTransmit.jsp`
- `objectName`: `OutCaseTransmit`
- `objectEvent`:
  - `View` → 查询页初始化（专员区域过滤、用户岗位只读）
  - `DoQuery` → 查询结果
  - `TaskTypes` → Ajax 目标外包队列
  - `AgentPosition` → Ajax 目标外包公司（positionId:agentId）
  - `CheckTransmit` → 转派前校验退案日期 vs 合同有效期
  - `Transmit` → 批量转派
- 旧 WebAction: `WCS/src/net/atos/wcs/outsorc/web/OutCaseTransmitWebAction.java`
- Handler: `OutCaseHandler.batchOutTaskTransmit` / `getTransmitTaskTypeList` / `csUserManagerArea`
- QueryDefinition: `WCS/config/spring_query_gac.xml` bean `OutCase`（GAC）

## JSP 功能盘点

- 查询条件
  - 外包公司、任务队列、退案日期1/2、案件ID、车牌号、当事人、合同号、城市、省份、区域代码（必填）
  - 用户/岗位只读（服务端取当前登录上下文）
  - 排序字段（退案日期）与升降序
- 列表列
  - 选择、区域、城市、省份、当事人、合同号、逾期天数、逾期金额、外包公司、手别、外包日期、退案日期、外包金额、任务队列名称
- 批量操作
  - 本页全选 / 全选 / 取消全选
  - 选择目标外包队列、目标外包公司后点「转派」
  - 转派前 Ajax 校验
- 条件与交互
  - 区域空禁止查询
  - 未选任务禁止转派
  - 目标队列/外包公司必填
  - 等待遮罩（新系统用按钮 loading）

## 国际化清单

- `collectionCaseQuery -> 催收案件查询 -> Collection Case Query`
- `AgentInfomation.agentId -> 外包公司 -> Agent`
- `OutsourceCase.taskCategoryId -> 任务队列 -> Task Category`
- `OutsourceCase.dueDate1/2 -> 退案日期1/2 -> Due Date`
- `CaseSumNew.caseId -> 案件ID -> Case ID`
- `CaseSumNew.vehicleRegNbr -> 车牌号 -> Vehicle Reg No.`
- `CaseSumNew.bpMain.businessPartnerNme -> 当事人 -> Business Partner`
- `CaseSumNew.contractNo -> 合同号 -> Contract No.`
- `CaseSumNew.cityNme -> 城市 -> City`
- `CaseSumNew.stateNme -> 省份 -> State`
- `CaseSumNew.regionCde -> 区域代码 -> Region Code`
- `CityRegion.regionName -> 区域 -> Region`
- `CaseSumNew.overdueDD -> 逾期天数 -> Overdue Days`
- `CaseSumNew.totalOdAmt -> 逾期金额 -> Total Overdue Amount`
- `OutsourceCase.agentCode -> 外包公司 -> Agent Code`
- `OutsourceCase.hand -> 手别 -> Hand`
- `OutsourceCase.placDate -> 外包日期 -> Placement Date`
- `OutsourceCase.dueDate -> 退案日期 -> Due Date`
- `OutsourceCase.placAmount -> 外包金额 -> Placement Amount`
- `TaskCategory.taskCategoryNameCn -> 任务队列名称 -> Task Category Name`
- `TransferTo -> 目标外包队列 -> Transfer To`
- `TransferReason -> 目标外包公司 -> Target Outsource Company`
- `Transfer -> 转派 -> Transfer`
- `selectAllInpage -> 本页全选 -> Select All in Current Page`
- `SelectAll -> 全选 -> Select All`
- `areaCodeNull -> 区域代码不能为空，请确认已分配专员处理区域！`
- `CsUserArea.id.userId -> 用户 -> User`
- `CsUserArea.id.positionId -> 岗位 -> Position`
- `setOrderField -> 设置排序字段 -> Set Order Field`
- `Query / Reset / NotNull / PleaseWaiting / returnBackCaseQuery / selectOp / Cancel`

## 枚举迁移

| 旧枚举名 | 旧类型 | 新承接 | 调用位置 | 中文 label |
| --- | --- | --- | --- | --- |
| `agentList` | sql | `EnumLoader` + `ListEnum.xml` | `CaseTransmitService.options` | 是 |
| `taskTypeName` | sql | `EnumLoader` + `ListEnum.xml` | `CaseTransmitService.options` | 是 |
| `cityRegionList` | sql | `EnumLoader` + `ListEnum.xml`（再剔除未授权区域） | `CaseTransmitService.options` | 是 |
| `agentInfoPosition` | sql | `EnumLoader` + `ListEnum.xml`（id 改为 `positionId:agentId` 复合键） | `CaseTransmitService.options` | 是 |
| 转派队列列表 | 非 ListEnum（Handler SQL） | 显式 JDBC：`CASE_TYPE_ID=OUTSR_COLL` 且排除 `PRE_OUTSOC`/`SATISFY_QU` | `CaseTransmitService.loadTransmitTaskTypes` | 是 |

## 新系统映射

### 前端

- 路由页: `wcs_frontend/src/pages/outsource/case-transmit/index.tsx`
- 功能页: `wcs_frontend/src/features/outsource/case-transmit/index.tsx`
- 接口: `wcs_frontend/src/features/outsource/case-transmit/api.ts`
- 类型: `wcs_frontend/src/features/outsource/case-transmit/types.ts`
- 路由/权限/菜单 SQL: 共享文件已配置，本次未改

### 后端

- Controller: `wcs_backend/wcs_web/.../outsource/casetransmit/controller/CaseTransmitController.java`
- Service: `wcs_backend/wcs_web/.../outsource/casetransmit/service/CaseTransmitService.java`
- DTO: `wcs_backend/wcs_web/.../outsource/casetransmit/dto/CaseTransmitDtos.java`
- 测试: `wcs_backend/wcs_web/src/test/java/.../casetransmit/CaseTransmitServiceTest.java`
- API
  - `GET /outsource/case-transmit/options`
  - `POST /outsource/case-transmit/query`
  - `POST /outsource/case-transmit/check`
  - `POST /outsource/case-transmit/transmit`

## 数据依赖与访问方式

- 表
  - `PM_OUTSOURCE_CASE` / `PM_OUTSOURCE_CASE_HS`
  - `CM_CASE_SUM` / `CM_CONTRACT_SUM`
  - `TH_RU_TASK` / `TH_TASK_CATEGORY` / `TH_CASE_TYPE`
  - `BD_AGENT_INFOMATION` / `PM_AGENT_COMMISSION_INFO`
  - `CT_REGION` / `CT_CSUSER_AREA`
  - `BD_WRITEOFFS`（核销后 ET 金额）
  - `RECEIVABLE_PAID`（待分配金额）
- 访问方式
  - 列表查询与转派任务关闭：`NamedParameterJdbcTemplate`
  - 任务/外包案/佣金/历史：JPA Repository
- 选型原因
  - 列表沿用旧 GAC QueryDefinition 多表语义，JDBC 更直接
  - 转派写路径复用既有 JPA 实体，降低映射成本

## 注释状态

- Controller / Service / DTO / 前端页面与 API 均已补中文职责注释
- 转派副作用、合同有效期校验、区域必填、ET 金额计算等关键分支有行内说明

## 与旧系统差异 / 范围边界

- 仅覆盖 `queryType=OutCase`（非 SME、非金额类型修改）；SME 与金额类型修改由其他菜单/agent 负责，目录隔离
- 旧页面「返回案件查询」为同菜单查询页刷新，新系统留在当前页即可
- 旧 `Ehcache`/session `searchSQL` 全选改为按 filters 重查 taskId
- `agentInfoPosition` 的 EnumLoader id 直接使用 `positionId:agentId`，避免丢失 agent_id 列

## 问题记录

- 旧 `transferOutCase` 在 `infoHis==null` 时取 `infoHis.getPlacType()` 会 NPE；新实现回退到外包案自身 `placType`
- ET 金额公式对齐旧 `getCasePlacAmount`：核销后取打包金额；非核销用 etCharge+preInterest+逾期+未到期本金-待分配（preInterest 优先读 `CM_CONTRACT_SUM`）

## 验证清单

- [x] 后端主代码编译通过（`CaseTransmitController` / `CaseTransmitService` 已产出 class）
- [~] 后端单测已编写：`CaseTransmitServiceTest`（区域必填、校验失败、转派成功、options）；当前仓库其他并行菜单测试编译失败，阻断 surefire 执行，待环境干净后补跑
- [ ] 前端联调：选区域查询 → 勾选 → 选队列/公司 → 校验拦截/成功转派
- [ ] 对照旧 JSP：查询字段、列表列、本页/全选、转派校验文案
