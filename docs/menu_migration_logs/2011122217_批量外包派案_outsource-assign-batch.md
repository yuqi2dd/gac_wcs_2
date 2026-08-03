# 2011122217 批量外包派案 -> `/outsource/assign-batch`

## 菜单信息

- `MODEL_ID`: `2011122217`
- 菜单名称: `批量外包派案`
- 旧 WCS URL: `collection/outsorc/preassignlistBatch.jsp?objectName=OutsourceAssign&objectEvent=Query`
- 结果页: `preassignresultBatch.jsp`
- 派案结果页: `assignresult.jsp`（`from=batch`）
- 新路由: `/outsource/assign-batch`
- 菜单 SQL: `db_script/init_sm_model_new_menu.sql` 已配置（本菜单迁移未改共享文件）
- 明确跳过: 单笔「外包派案」`preassignlist.jsp`（非本菜单范围）

## 旧系统入口与动作映射

- WebAction: `WCS/src/net/atos/wcs/outsorc/web/OutsourceAssignWebAction.java`
- Helper: `OutSourceHelper` / `AgentHelper` / `OutsourceCommand`
- 旧 `objectEvent` → 新 API

| objectEvent | 新接口 |
| --- | --- |
| Query | `GET /outsource/assign-batch/regions` |
| PreAssign | `POST /outsource/assign-batch/pre-assign` |
| ViewAssignResultBatch | `POST /outsource/assign-batch/result/query` + `GET /outsource/assign-batch/options` |
| UpdatePosition | `POST /outsource/assign-batch/update-position` |
| UpdatePositionBatch | `POST /outsource/assign-batch/update-position-batch` |
| UpdateDueDate | `POST /outsource/assign-batch/update-due-date` |
| UpdateDueDateBatch | `POST /outsource/assign-batch/update-due-date-batch` |
| UpdatePlacType | `POST /outsource/assign-batch/update-plac-type` |
| UpdatePlacTypeBatch | `POST /outsource/assign-batch/update-plac-type-batch` |
| CheckAssign | `POST /outsource/assign-batch/check-assign` |
| Assign (`from=batch`) | `POST /outsource/assign-batch/assign` |
| CancleAssign | `POST /outsource/assign-batch/cancel` |
| DownloadAssignResult | `POST /outsource/assign-batch/download` |

## JSP 功能盘点

### preassignlistBatch.jsp

- 列表: 区域代码 / 件数 / 金额（checkbox `regionCde`）
- 外包退案日期 `dueDate`（当天起 +180 天）
- 按钮: 派案（预派案）
- 链接: 已执行预派案案件数量 → 结果页
- 校验: 必须选区域；`dueDate` 长度 10；若预派数量等于首行件数则禁用派案按钮

### preassignresultBatch.jsp

- 筛选: 区域、省份、城市（联动）、手别、外包类型、逾期天数区间、外包金额区间、欺诈/核销/VPS/ABS/收车/免抵押/风险标识
- 列表列: 勾选、合同号、省份、客户、任务队列、逾期天数、外包类型(可改)、外包金额、岗位(可改)、ABS、退案日期(可改)
- ABS 列表区块（只读展示 ABS=Y）
- 批量三要素: 外包类型 / 岗位 / 退案日期
- 重复合同提示: 批量改岗位时与上次同公司重复
- 按钮: 派所有 / 派选中 / 取消预派案
- 派案前: `CheckAssign`（合同有效期）+ ABS 二次确认
- 错误列表: `errorList`（预派案未匹配）

### assignresult.jsp（batch）

- 列: 合同号、省份、客户、任务队列、外包类型、金额、岗位、是否成功
- 按钮: 返回、下载 Excel

## 国际化清单

- `preAssignList` -> 外包派案列表 -> Agent Pre-assign Case List
- `cityRegionCode` -> 区域代码 -> Region Code
- `outsourceRebackDate` -> 外包退案日期 -> Outsourcing Reback Date
- `preAssignedCount` -> 已执行预派案案件数量 -> Has been prepare assigned case amount
- `AssignALL` -> 派所有案件 -> assign all
- `AssignSelected` -> 派选中案件 -> assign selected
- `CalcleAssign` -> 取消预派案 -> Cancle prepare assign
- `isAssignedSuccess` -> 是否成功 -> is assigned success
- `dueDateNullError` -> 退案日期不可为空... -> Due date can not be null...
- `AbsCaseAssign` -> 案件中有abs案件，是否继续派案? -> have abs cases...
- `absCaseList` -> abs案件列表 -> ABS Case List
- `mortageFlag` -> 免抵押标识
- 其余字段（合同号/省份/客户/岗位/外包类型等）沿用旧 key 中英文含义，前端页面内以中文文案落地

## 枚举 / 字典

- `outTypeList`（ResourceManual）: 已存在于新 `ListEnum.xml`，Service 经 `EnumLoader.loadByName` 承接（`id→value`，`value→label`）
- 岗位下拉: 非 ListEnum，显式 SQL（合作中正常派案 + 外包岗位，排除诉讼专用岗位）
- 区域/省/市: `CT_REGION` / `STATE_CODE` / `CITY_CODE`

## 新前端入口

- 路由: `/outsource/assign-batch`（共享 `routes.ts` / `access.ts` 已配置，本迁移未改）
- 页面: `wcs_frontend/src/pages/outsource/assign-batch/index.tsx`
- 实现: `wcs_frontend/src/features/outsource/assign-batch/`
  - `index.tsx` / `api.ts` / `types.ts`
- 已实现: 区域汇总、预派案、结果筛选、单笔/批量三要素、Check+Assign、取消、下载、错误列表、重复合同提示
- 暂缓:
  - 合同号弹窗案件详情（旧 `viewCaseInfo` / caseview.jsp），依赖案件工作台弹窗复用，未在本菜单内重做

## 新后端入口

- 包: `com.worldline.wcs.web.outsource.assignbatch`
- Controller: `AssignBatchController`
- Service: `AssignBatchService`
- 测试: `AssignBatchServiceTest`
- JPA 补充:
  - `OutsourceCaseRepository.findFirstByContractNo` / `findByCaseIdInAndStatus`
  - `ContractSumRepository.findByCaseId`
  - `OutsourceCityRepository.findByCityCde`

## 数据库依赖与访问决策

- 核心表: `CM_CASE_SUM`、`TH_RU_TASK`、`PM_OUTSOURCE_CASE`、`PM_OUTSOURCE_CASE_HS`、`PM_AGENT_COMMISSION_INFO`、`BD_AGENT_INFOMATION`、`CT_OUTSOURCE_CITY`、`CT_CSUSER_AREA`、`CT_FRAUD`、`SM_ROLE_MODEL`/`SM_ROLE_POSITION`、`PM_TEMP_OUTSOURCE_LITIGA`
- 访问方式:
  - 区域汇总 / 预派案候选 / 结果筛选 / 权限校验 / 历史重复岗位：`NamedParameterJdbcTemplate`（多表动态条件与 Oracle 分页，日志说明原因）
  - 外包案件、合同、任务、佣金快照：JPA Repository 写入
- 越权校验: 岗位需绑定 `MODEL_ID=2011122217`（对齐 `validateAuth_forBatch`）

## 暂缓与近似说明（重要）

1. **预派案目标队列规则 `calcOutDistCaseRule`**：新后端尚无运行时 Drools 事实类 `CaseSumNewWrapper` 与统一规则执行入口；当前用逾期天数到手别的近似映射 + `OUTSR_COLL` 队列 hand 匹配。结果页可改岗位/类型后继续派案。
2. **外包类型规则 `calcOutTypeRule`**：预派案默认 `O`（外包收逾期款）；用户可在结果页单笔/批量修改（旧流程也允许改）。
3. **岗位权重决策器 `TaskAssignDepressedMananger` + `IAssigneeDecider`**：未迁移任务统计 collector；当前按 `CT_OUTSOURCE_CITY` 手别权重与本批次负载做简化选取。
4. **ET 金额 `TaskHelper.getContractEtAmt`**：非核销场景以「剩余本金+逾期利息」近似；核销场景取打包本息费。
5. **案件详情弹窗 `viewCaseInfo`**：暂缓，见上。
6. **单笔外包派案菜单**：按需求明确跳过。

## 注释状态

- Controller / Service / 前端主页面含中文类与关键职责注释
- 预派案近似策略、区域权限条件、派案事务步骤含行内说明

## 验证清单

- [ ] 菜单进入 `/outsource/assign-batch` 显示区域汇总
- [ ] 勾选区域 + 退案日期 → 预派案 → 进入结果页
- [ ] 结果页筛选各条件生效
- [ ] 单笔/批量改外包类型、岗位、退案日期
- [ ] 批量改岗位时展示重复合同号
- [ ] CheckAssign 拦截合同有效期外退案日期
- [ ] 派所有 / 派选中 → 结果页可下载
- [ ] 取消预派案后列表减少
- [ ] 无菜单权限岗位访问结果接口返回越权错误
- [x] 后端单元测试 `AssignBatchServiceTest`（本地编译验证）
- [ ] 前端页面手工冒烟
