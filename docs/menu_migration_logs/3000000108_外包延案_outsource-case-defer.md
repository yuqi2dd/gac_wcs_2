# 3000000108 外包延案迁移日志

## 菜单信息

| 项 | 值 |
| --- | --- |
| MODEL_ID | 3000000108 |
| 菜单名称 | 外包延案 |
| 旧 URL | `collection/outsorc/outsourceDeferQuery.jsp?objectName=OutCaseDefer&objectEvent=View&queryType=OutCase` |
| 新路由 | `/outsource/case-defer` |
| 菜单 SQL | `db_script/init_sm_model_new_menu.sql` 已配置（本任务未改共享文件） |
| 前端权限 | `outsource.case-defer.view` / `outsource.case-defer.manage`（共享 `access.ts` / `legacy-api.ts` 已配置） |

## 复杂度与范围说明

本菜单含 **查询 + 延案申请工作流启动**，复杂度高。

| 范围 | 状态 |
| --- | --- |
| View / DoQuery（查询页 + 结果列表） | 已迁移 |
| CheckDefer（合同有效期校验） | 已迁移 |
| PreApply / Apply（选复核人并启动 `OUTSOURCE_DEFER`） | 已迁移 |
| 在途高亮禁选（`WF_PROC_INST` 活实例） | 已迁移 |
| PreApprove / Approve / Reject | **暂缓**（属延案待办列表 `ProcessInstDefer` / `procinstlist_defer.jsp`，非本菜单入口） |
| actDefer 直接改期（无流程） | **暂缓**（当前 JSP 链路走申请流程，不调用直改） |
| SME 延案 `DeferSME` / `SmeOutCase` | **暂缓**（本菜单 `queryType=OutCase`，非 SME） |
| 退案 Quit 相关事件 | **禁止/不迁**（属 `case-quit`，本任务不碰） |

审批通过后的 `batchOutTaskDefer`（改 `PM_OUTSOURCE_CASE.DUE_DATE` + 写系统催记）随 Approve 暂缓，待延案待办菜单迁移时承接。

## 旧系统入口

- 入口 JSP：`WCS/war/collection/outsorc/outsourceDeferQuery.jsp`
- 结果 JSP：`WCS/war/collection/outsorc/queryDeferResult.jsp`
- 申请弹窗：`WCS/war/collection/outsorc/outsourceDeferApply.jsp`
- objectName：`OutCaseDefer`
- objectEvent：`View` / `DoQuery` / `CheckDefer` / `PreApply` / `Apply`（另有 Approve 链路见暂缓）
- WebAction：`WCS/src/net/atos/wcs/outsorc/web/OutCaseDeferWebAction.java`
- 查询定义：`WCS/config/spring_query_gac.xml` → `OutCase`
- Handler：`OutCaseHandler.csUserManagerArea`；审批落地用 `batchOutTaskDefer`（本菜单暂不调用）
- 流程：`ProcessRuntimeService.startProcessForDefer`，`procDefKey=OUTSOURCE_DEFER`
- 系统参数：`OUT_DEFER_CHECK`（复核岗位）、`OUT_DEFER_APPROVE`（审批岗位，属 Approve 暂缓）

## JSP 功能清单

### outsourceDeferQuery.jsp

- 动态查询字段（OutCase）：外包公司、任务队列、退案日期1/2、案件ID、车牌、当事人、合同号、城市、省份、区域、用户、岗位
- 区域必填；用户/岗位只读回填当前会话
- 排除未分配专员区域的区域选项
- 排序字段 / 升降序；查询 / 重置

### queryDeferResult.jsp

- 本页全选 / 全选 / 取消全选
- 延案日期 +「外包延案」按钮
- 前端：延案日期非空且必须大于当天
- Ajax `CheckDefer` 通过后弹申请窗；失败提示合同有效期或「请选择合同」
- 列表列（旧 begin=2）：区域、城市、省份、当事人、合同号、逾期天数、逾期金额、外包公司、手别、外包日期、退案日期、外包金额、任务队列
- 在途延案案件黄底且不可勾选
- 返回查询

### outsourceDeferApply.jsp

- 展示延案日期
- 复核人下拉（`OUT_DEFER_CHECK` 岗位用户）
- 备注（最长 500）
- 提交 `Apply`；成功关闭弹窗并提示「已成功申请延案」

## 国际化字段

| key | zh | en |
| --- | --- | --- |
| agent.Prolong | 外包延案 | Prolong Outsourcing |
| ProlongDate | 延案日期 | Prolong Date |
| checkUser | 复核人 | Checking User |
| NotNull | 不可为空 | (en) |
| mustLargeCurr | 必须大于当前日期 | Date must be later than the current date |
| areaCodeNull | 区域代码不能为空，请确认已分配专员处理区域！ | Area code can not be null! |
| selectAllInpage | 本页全选 | Select All in Current Page |
| SelectAll | 全选 | (en) |
| selectOp | 选择 | Select |
| setOrderField | 设置排序字段 | Set Ordering Field |
| returnBackCaseQuery | 返回案件查询 | Back to Case Query |
| AgentInfomation.agentId | 外包公司 | Agent ID |
| OutsourceCase.dueDate / dueDate1 / dueDate2 | 退案日期… | Due Date… |
| CaseSumNew.regionCde | 区域代码 | Region Code |
| CaseSumNew.bpMain.businessPartnerNme | 当事人 | Business Partner Name |
| CsUserArea.id.userId / positionId | 用户 / 岗位 | (zh) |
| ASC / DESC | 升序 / 倒序 | (en) |
| Query / Reset | 查询 / 重置 | (en) |

申请页「备注」旧 JSP 乱码硬编码，新页面统一为「备注」。

## 枚举 / 字典

| 旧枚举名 | 类型 | 新承接 | 调用位置 |
| --- | --- | --- | --- |
| agentList | sql（ListEnum） | EnumLoader + ListEnum.xml 已有 | `CaseDeferService.options` |
| taskTypeName | sql | 同上 | 同上 |
| cityRegionList | sql | 同上，并按未分配区域过滤 | 同上 |

非 ListEnum：复核人列表来自 `OUT_DEFER_CHECK` 岗位 + `UserPosition` / `User`。

## 新前端入口

- 路由：`/outsource/case-defer`（共享 `routes.ts` 已配置，未改）
- Feature：`wcs_frontend/src/features/outsource/case-defer/`
  - `index.tsx` 查询 + 列表 + 申请弹窗
  - `api.ts` / `types.ts` / `config.ts`
- 薄入口：`wcs_frontend/src/pages/outsource/case-defer/index.tsx`

## 新后端入口

- 包：`com.worldline.wcs.web.outsource.casedefer`
- Controller：`CaseDeferController` → `/outsource/case-defer`
- Service：`CaseDeferService`
- DTO：`CaseDeferDtos`
- 测试：`CaseDeferControllerTest`

### API

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/outsource/case-defer/options` | 选项 + 当前用户岗位 + 排除区域 |
| POST | `/outsource/case-defer/query` | 分页查询 |
| POST | `/outsource/case-defer/check` | CheckDefer |
| POST | `/outsource/case-defer/pre-apply` | PreApply |
| POST | `/outsource/case-defer/apply` | Apply 启动流程 |

## 数据库依赖

- `CM_CASE_SUM`、`PM_OUTSOURCE_CASE`、`TH_TASK_CATEGORY`、`TH_CASE_TYPE`、`TH_RU_TASK`
- `CT_REGION`、`CT_CSUSER_AREA`、`BD_AGENT_INFOMATION`
- `WF_PROC_INST`、`WF_TRACE`、`WF_NODE_DEF`
- 系统参数 `OUT_DEFER_CHECK`

## 数据访问决策

- 列表/全选/合同期校验：`NamedParameterJdbcTemplate`（旧 OutCase 多表动态条件 + Oracle 分页，不宜 Specification）
- 流程实例与痕迹：JPA（`WfProcInstRepository` / `WfTraceRepository` / `NodeDefRepository`）
- 在途案件：`WfProcInstRepository.findCaseIdsByProcDefKeyAndStatus`
- 外包案件 / 代理人 Repository 增补只读方法，供后续 Approve 复用；本菜单 Apply 不落改期

## 注释状态

- 后端 Controller / Service / 关键 public 方法含中文 Javadoc
- 校验、岗位参数、流程 memo/trace.memo、区域必填等关键分支含行内中文注释
- 前端页面组件与关键提交逻辑含中文注释

## 问题与暂缓

1. **Approve / Reject / PreApprove**：入口在延案待办列表，不在本菜单；日志暂缓，后续菜单承接并调用 `batchOutTaskDefer`。
2. **SME 延案**：独立 queryType，不在本菜单。
3. **当事人过滤**：旧定义经 `CONTRACT_BP`/`bpMain` 关联；新查询用 `CM_CASE_SUM.BUSINESS_PARTNER_NME`（与 Apply 取名一致）。若生产存在摘要名与主借人名字不一致，需再对齐联表。
4. **共享文件**：未修改 `routes.ts`、`access.ts`、`legacy-api.ts`、`init_sm_model_new_menu.sql`、`case-quit`。

## 验证清单

- [x] 后端主代码 `compiler:compile` 通过（含 `CaseDeferController` / `CaseDeferService`）
- [ ] 后端 Controller smoke test（`CaseDeferControllerTest` 已写；当前仓库其他无关测试类 testCompile 失败，未能在本环境整包跑通）
- [ ] 联调：options → query（区域必填）→ 勾选 → 选延案日期 → check → pre-apply → apply
- [ ] 在途案件黄底不可选
- [ ] 全选按当前条件排除在途后批量申请
- [ ] 延案日期不在外包公司合同期内返回旧式提示文案
- [ ] 审批待办菜单后续验收流程落地改期
