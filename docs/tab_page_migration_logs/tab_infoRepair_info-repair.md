# tab_infoRepair -> `/case-manager/tabs/info-repair`

## Tab 信息

- `TAB_PAGE_CODE`: `tab_infoRepair`
- 中文名: `信息修复`
- 英文名: `infoRepair`
- 旧脚本说明: `信息修复TAB页`
- 旧 URL: `base/infoRepair/infoRepairProcess.jsp?objectName=InfoRepairPro&objectEvent=Query`
- 新路由: `/case-manager/tabs/info-repair`
- SQL 状态: 已写入 `db_script/update_tab_page.sql`

## 可见性规则

- 来源页签定义: `docs/skills/wcs-tab-page-migration/references/old_tab_page.md`
- 任务处理工作台挂载入口:
  - `WCS/war/base/task/taskview.jsp`（硬编码 tab 列表中已注释，新系统由 `CT_TAB_PAGE_LINK` 驱动）
  - `WCS/war/collection/agent/cs/caseview.jsp`
- 运行时拼参:
  - `taskId`
  - `caseId`
  - `contractNo`
  - `taskTypeId`
- 本次新页签实际消费:
  - `caseId`（必需）
  - `contractNo`（SME/合同维度可选）
  - `taskId`（保留在任务详情上下文，状态保存接口不依赖短信通知逻辑）

## Legacy mapping

- WebAction:
  - `WCS/src/net/atos/wcs/infoRepair/web/InfoRepairProWebAction.java`
  - `WCS/src/net/atos/wcs/infoRepair/web/SMEInfoRepairProWebAction.java`
- 主入口 JSP: `WCS/war/base/infoRepair/infoRepairProcess.jsp`
- 弹窗 JSP:
  - `infoRepairPhoneNew.jsp` / `infoRepairPhoneEdit.jsp`
  - `infoRepairAddressNew.jsp` / `infoRepairAddressEdit.jsp`
  - `infoRepairOutsocNew.jsp` / `infoRepairOutsocEdit.jsp`
  - `infoRepairFeedback.jsp`
- 旧 `objectEvent`:
  - `Query -> actQuery`
  - `AddCarRemark -> actAddCarRemark`
  - `PreAddPhone/AddPhone/PreEditPhone/EditPhone`
  - `PreAddAddress/AddAddress/PreEditAddress/EditAddress`
  - `PreAddOutsoc/AddOutsoc/PreEditOutsoc/EditOutsoc`
  - `PreFeedback/Feedback`
  - `LoadTown/SearchArea`
  - `AddStatus -> actAddStatus`

## JSP 功能盘点

- 已迁移
  - 贷款信息只读展示
  - 车辆信息展示与备注保存（零售模式）
  - 电话栏折叠列表、添加/编辑、使用反馈
  - 地址栏折叠列表、添加/编辑、使用反馈
  - 外包栏折叠列表、添加/编辑、使用反馈
  - 行政区域省/市/区镇/街道检索
  - 社保、公积金参考表
  - 信息修复状态下拉保存，并同步 `CaseSumNew.repairStatus`
- 明确差异
  - 旧 JSP 多个 `showDialog` 弹窗统一为 React `Modal`
  - SME 模式通过 `contractNo + ContractSum` 识别，前端隐藏车辆信息区块
  - 旧 `CustomerInfo.LoadProvince/LoadCity` 改为 Tab 专用 `/regions/*` 接口

## Internationalization inventory

- `infoRepair -> 信息修复 -> Information Repair`
- `openList -> 展开列表`
- `closeList -> 收起列表`
- `townArea -> 区/镇`
- `villageStreet -> 村委/街道`
- `socialSecurity -> 社保`
- `accumulationFund -> 公积金`
- `administrativeArea -> 行政区域`
- `repairStatus -> 信息修复状态`
- 说明: 前端沿用现有模块习惯使用 `t('中文')`

## New implementation

- 前端
  - 注册表: `wcs_frontend/src/features/tab-page/registry.tsx`
  - 组件: `wcs_frontend/src/features/tab-page/infoRepair/index.tsx`
  - API: `wcs_frontend/src/features/tab-page/infoRepair/api.ts`
  - 类型: `wcs_frontend/src/features/tab-page/infoRepair/types.ts`
- 后端
  - Controller: `InfoRepairTabController`
  - Service: `InfoRepairTabService`
  - DTO: `InfoRepairTabDto`
  - Requests: `InfoRepairTabRequests`
- 接口
  - `GET /case-manager/tabs/info-repair/detail`
  - `PUT /case-manager/tabs/info-repair/car-remark`
  - `POST/PUT /case-manager/tabs/info-repair/phones[/id]`
  - `POST/PUT /case-manager/tabs/info-repair/addresses[/id]`
  - `POST/PUT /case-manager/tabs/info-repair/outsocs[/id]`
  - `GET/POST /case-manager/tabs/info-repair/feedback`
  - `PUT /case-manager/tabs/info-repair/status`
  - `GET /case-manager/tabs/info-repair/regions/provinces|cities|towns`
  - `GET /case-manager/tabs/info-repair/admin-area/search`

## Data access decision

- `ct_info_repair_phone/address/outsoc/feedback/car/status` 使用 JPA 实体/Repository。
- `ct_info_repair_data` 联查 `STATE_CODE`/`CITY_CODE`、`CUSTOMER_VIEW`、`BD_CAR_INFO` 使用 `NamedParameterJdbcTemplate`。
- 原因: 旧 SQL 对联表、按城市过滤、颜色兜底查询依赖 Oracle 表结构，JdbcTemplate 更接近旧语义。

## Commenting status

- 后端 `InfoRepairTabService`、`InfoRepairTabController` 已补充类级/方法级中文注释。
- 前端 `InfoRepairTab` 已补充组件职责注释。

## Problems and deferrals

- 旧 `actAddStatus` 中已注释的信息修复成功短信通知（`MessageManager` + `SKIP_TRACE`）未迁入新系统。
- 旧 `taskview.jsp` 硬编码 tab 中 infoRepair 被注释，不影响新系统动态 tab 配置。

## Verification checklist

- 后端单元测试: `InfoRepairTabServiceTest`（本地 Maven 因既有 `wcs_base`/`wcs_web` 编译环境问题未能完整执行）
- 前端 Biome: `infoRepair` 目录与 `registry.tsx` 已通过
- 前端 tsc: 仓库内存在与本次改动无关的既有 TS 报错（`repossHandleInfo`、`process-definition`）
- 人工联调: 待执行
