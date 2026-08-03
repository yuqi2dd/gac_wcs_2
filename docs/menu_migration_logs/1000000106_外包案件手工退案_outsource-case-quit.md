# 1000000106 外包案件手工退案 -> `/outsource/case-quit`

## 菜单信息

- `MODEL_ID`: `1000000106`
- 菜单名称: `外包案件手工退案`
- 旧 WCS URL: `collection/outsorc/outsourceQuitQuery.jsp?objectName=OutCaseDefer&objectEvent=View&queryType=OutCase`
- 新路由: `/outsource/case-quit`
- 菜单 SQL: `db_script/init_sm_model_new_menu.sql` 已配置（本任务禁止改共享文件）
- 共享路由/权限: `routes.ts` / `access.ts` / `legacy-api.ts` 已配置（本任务禁止改）

## 旧系统入口与动作映射

- 入口 JSP: `WCS/war/collection/outsorc/outsourceQuitQuery.jsp`
- 结果 JSP: `WCS/war/collection/outsorc/queryQuitResult.jsp`
- WebAction: `WCS/src/net/atos/wcs/outsorc/web/OutCaseDeferWebAction.java`
- Handler: `WCS/src/net/atos/wcs/outsorc/helper/OutCaseHandler.java`
- QueryDefinition: `WCS/config/spring_query_gac.xml` → `OutCase`
- 旧 `objectEvent` 到新接口
  - `View` -> `GET /outsource/case-quit/init`
  - `DoQuery` -> `POST /outsource/case-quit/query`
  - `OutQuitCase` -> `POST /outsource/case-quit/quit`

说明：同 WebAction 的延案/审批能力由菜单 `外包延案`（case-defer）承担，本菜单不迁入。

## JSP 功能盘点

### 查询页 `outsourceQuitQuery.jsp`

- 查询字段（含运算符）
  - 外包公司 `AgentInfomation.agentId`（enum `agentList`）
  - 任务队列 `OutsourceCase.taskCategoryId`（enum `taskTypeName`）
  - 退案日期1/2 `OutsourceCase.dueDate1/2`
  - 案件ID、车牌号、当事人、合同号、城市、省份
  - 区域代码 `CaseSumNew.regionCde`（必填；未管辖区域从下拉剔除）
  - 用户/岗位只读回填当前会话
  - 排序字段 `OutsourceCase.dueDate` + 升降序
- 按钮
  - 查询 / 重置

### 结果页 `queryQuitResult.jsp`

- 列表列（跳过隐藏的 taskId/caseId 后展示）
  - 区域名称、城市、省份、当事人、合同号、逾期天数、逾期金额
  - 外包公司、手别、外包日期、退案日期、外包金额、任务队列名称
- 选择
  - 本页全选 / 全部全选 / 取消全选
  - 行勾选值为 `OutsourceCase.taskId`
- 按钮
  - 外包退案
  - 返回案件查询

## 国际化字段

| key | zh | en |
| --- | --- | --- |
| collectionCaseQuery | 催收案件查询 | Collection Case Query |
| OutCaseQuit | 外包退案 | Outsourcing Case Reback |
| AgentInfomation.agentId | 外包公司 | Agent ID |
| OutsourceCase.taskCategoryId | 任务队列 | （同 key 体系） |
| OutsourceCase.dueDate / dueDate1 / dueDate2 | 退案日期 / 退案日期1 / 退案日期2 | Due Date / Due Date2 / Due Date3 |
| CaseSumNew.caseId | 案件ID | （同 key 体系） |
| CaseSumNew.vehicleRegNbr | 车牌号 | （同 key 体系） |
| CaseSumNew.bpMain.businessPartnerNme | 当事人 | （同 key 体系） |
| CaseSumNew.contractNo | 合同号 | （同 key 体系） |
| CaseSumNew.cityNme / stateNme / regionCde | 城市 / 省份 / 区域代码 | （同 key 体系） |
| CsUserArea.id.userId / positionId | 用户 / 岗位 | User / Position |
| setOrderField | 设置排序字段 | Set Ordering Field |
| selectAllInpage / SelectAll | 本页全选 / 全选 | Select All in Current Page / Select All |
| returnBackCaseQuery | 返回案件查询 | Back to Case Query |
| areaCodeNull | 区域代码不能为空，请确认已分配专员处理区域！ | Area code can not be null! |
| PleaseWaiting | 请等待… | （同 key 体系） |

新前端采用 `t('中文')` 中文 key。

## 枚举迁移

| 旧枚举名 | 旧类型 | 新承接 | 调用位置 | 中文 label |
| --- | --- | --- | --- | --- |
| agentList | sql | `EnumLoader` + `ListEnum.xml` 已有 | `CaseQuitService.init` | 是 |
| taskTypeName | sql | 同上 | `CaseQuitService.init` | 是 |
| cityRegionList | sql | 同上，并剔除未管辖区域 | `CaseQuitService.init` | 是 |

## 新前端入口

- 路由: `/outsource/case-quit`（共享文件已配置）
- 权限: `outsource.case-quit.view` / `outsource.case-quit.manage`
- 页面入口: `wcs_frontend/src/pages/outsource/case-quit/index.tsx`
- 实现: `wcs_frontend/src/features/outsource/case-quit/`
  - `index.tsx` 查询 + 勾选 + 退案
  - `api.ts` / `types.ts`
- 已实现
  - init 驱动下拉与当前用户岗位展示
  - 区域必填、分页查询、排序
  - 本页/全部/取消选择
  - 批量退案确认与结果提示
- 交互简化（有意）
  - 查询区不展示独立运算符下拉，后端仍接收运算符字段；前端按旧字段首选项默认（如当事人 `like`、退案日期1 `>=`、退案日期2 `<=`）

## 新后端入口

- Controller: `com.worldline.wcs.web.outsource.casequit.controller.CaseQuitController`
- Service: `com.worldline.wcs.web.outsource.casequit.service.CaseQuitService`
- DTO: `com.worldline.wcs.web.outsource.casequit.dto.CaseQuitDtos`
- API
  - `GET /outsource/case-quit/init`
  - `POST /outsource/case-quit/query`
  - `POST /outsource/case-quit/quit`
- Repository 补充
  - `OutsourceCaseRepository.findFirstByTaskId` / `findFirstByCaseId`
  - `CollectionCodeRepository.findFirstByCollectionCodeName`

## 数据库依赖与访问方式

- 核心表
  - `PM_OUTSOURCE_CASE` / `PM_OUTSOURCE_CASE_HS`
  - `CM_CASE_SUM` / `TH_RU_TASK` / `TH_TASK_CATEGORY`
  - `BD_AGENT_INFOMATION` / `CT_REGION` / `CT_CSUSER_AREA`
  - `CT_COLLECTION_CODE` / `BD_SYS_COLLECTION`
- 退案副作用
  - 关闭原外包任务，新建 `PRE_OUTSOC` 任务（`CREATE_TYPE=S`，操作人语义 SYSTEM）
  - 岗位取自 `CT_CSUSER_AREA`（type=N + 区域 + outsourceLitigaFlag + 案型）
  - 外包案件写历史并将 `STATUS` 置 `R`
  - 写系统催收代码 `USQT`
- 数据访问决策
  - 列表/全选 ID：`NamedParameterJdbcTemplate`（多表动态条件与旧 QueryDefinition 对齐）
  - 退案状态变更：JPA Repository（OutsourceCase/Hs、RuTask、SysCollection、CollectionCode、CsUserArea）
  - 使用原因：旧查询条件复杂且需分页；写路径实体明确，适合 JPA

## 注释状态

- 后端 Controller / Service / 关键分支（岗位解析、唯一任务校验、逐笔事务退案）已补中文注释
- 前端页面组件、筛选组装、退案提交流程已补中文注释

## 问题与处理

- 旧退案依赖 `TaskAssignDepressedMananger` + `TaskEngineFactory.transferCase`；新系统按 `TransferService`/`FlagService` 已沉淀语义重做：关旧建新 + CsUserArea 定岗。
- 查询区运算符 UI 简化为默认值，避免 ProTable 搜索区过度拥挤；后端仍支持运算符参数。
- SME / 延案 / 审批流程不在本菜单范围。

## 验证清单

- [x] 后端主源码编译通过：`mvn -pl wcs_web -am compile -DskipTests`
- [ ] 后端单测：`CaseQuitServiceTest`、`CaseQuitControllerTest`（仓库内并行菜单测试当前阻塞 `testCompile`，待其修复后执行）
- [ ] 登录后菜单可见 `/outsource/case-quit`
- [ ] init 返回过滤后的区域/外包公司/任务队列
- [ ] 未选区域查询被拒绝
- [ ] 分页查询列表字段与旧结果页一致
- [ ] 本页勾选退案成功，任务转 `PRE_OUTSOC`，外包状态变 `R`，出现 `USQT` 系统催收
- [ ] 查询结果全选退案按筛选条件处理
- [ ] 前端页面文案走 `t('中文')`
