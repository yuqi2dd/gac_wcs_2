# 2000004026 任务跟进人重分配

## 菜单信息

- `MODEL_ID`: `2000004026`
- 菜单名称: `任务跟进人重分配`
- 旧 URL: `base/task/reassign/psList.jsp?objectName=ReassignTask&objectEvent=QueryPSTasks`
- 新路由: `/case-manager/task-reassign`
- 菜单 SQL: 已加入 `db_script/init_sm_model_new_menu.sql`

## 旧系统入口与事件

- 入口 JSP: `WCS/war/base/task/reassign/psList.jsp`
- 弹窗 JSP: `WCS/war/base/task/reassign/reassignPS.jsp`
- `objectName`: `ReassignTask`
- `objectEvent`:
  - `QueryPSTasks`
  - `PreReassignPS`
  - `ReassignPS`
  - `CancelAssign`
- 旧 WebAction: `WCS/src/net/atos/wcs/task/web/ReassignTaskWebAction.java`

## JSP 功能盘点

- 查询条件
  - 案件类型
  - 当事人
  - 省份
  - 城市
  - 区域
  - 处理人/处理岗位
  - 专员
  - 逾期天数范围
  - 逾期金额范围
  - 最近动作代码
  - 合同号
- 列表列
  - 选择
  - 当事人
  - 逾期天数
  - 逾期金额
  - 合同号
  - 队列名称
  - 省份
  - 城市
  - 区域
  - 处理人/处理岗位
  - 最近动作代码
  - 跟进专员
- 批量操作
  - 本页全选
  - 查询结果全选
  - 取消全选
  - 重分配专员
  - 取消重分配
- 条件与交互
  - 未选任务禁止提交
  - 查询结果全量处理要求二次确认
  - 重分配前按案件类型加载专员候选

## 国际化清单

- `GacBpMain.businessPartnerNme -> 当事人 -> business partner name`
- `CaseSum.stateNme -> 省份 -> State Name`
- `CaseSum.cityNme -> 城市 -> City Name`
- `CityRegion -> 区域 -> Region`
- `CaseSumNew.overdueDD -> 逾期天数 -> Overdue Days`
- `CaseSum.totalOdAmt -> 逾期金额 -> Total Overdue Amount`
- `CaseSum.contractNo -> 合同号 -> Contract No.`
- `CategoryName -> 队列名称 -> Category Name`
- `stateCde -> 省份 -> Province Code`
- `selectOp -> 选择 -> Select`
- `selectAllInpage -> 本页全选 -> Select All in Current Page`
- `SelectAll -> 全选 -> Select All`
- `Reassign -> 重分配 -> Re-assign`

## 新系统映射

### 前端

- 路由页: `wcs_frontend/src/pages/case-manager/task-reassign/index.tsx`
- 功能页: `wcs_frontend/src/features/case-manager/task-reassign/index.tsx`
- 接口: `wcs_frontend/src/features/case-manager/task-reassign/api.ts`
- 类型: `wcs_frontend/src/features/case-manager/task-reassign/types.ts`

### 后端

- Controller: `wcs_backend/wcs_web/src/main/java/com/worldline/wcs/web/casemanager/taskreassign/controller/TaskReassignController.java`
- Service: `wcs_backend/wcs_web/src/main/java/com/worldline/wcs/web/casemanager/taskreassign/service/TaskReassignService.java`
- DTO: `wcs_backend/wcs_web/src/main/java/com/worldline/wcs/web/casemanager/taskreassign/dto/*`
- API
  - `POST /case-manager/task-reassign/query`
  - `GET /case-manager/task-reassign/assignees`
  - `POST /case-manager/task-reassign/reassign`
  - `POST /case-manager/task-reassign/cancel`

## 数据依赖与访问方式

- 表
  - `TH_RU_TASK`
  - `CM_CASE_SUM`
  - `TH_TASK_CATEGORY`
  - `CT_REGION`
  - `SM_USER`
  - `SM_POSITION`
  - `CT_CSUSER_AREA`
  - `PS_REASIGN_HISTORY`
- 访问方式
  - 列表查询与专员候选: `NamedParameterJdbcTemplate`
  - 任务更新与历史保存: `RuTaskRepository`、`CaseSumNewRepository`、`PsReasignHistoryRepository`
- 选型原因
  - 列表查询沿用旧 SQL 语义，涉及多表拼接与筛选组合，使用 JDBC 更直接
  - 更新与历史保存复用现有 JPA 映射，降低实体维护成本

## 与旧系统差异

- 不迁移旧系统 `Ehcache` 互斥锁逻辑，改为普通事务批量更新。
- 新前端使用 React `ProTable` 承接旧 JSP 页面的查询与列表交互。
- 本次不迁移 `QueryPSTasksForUser` 个人入口，仅覆盖菜单 `2000004026` 对应功能。

## 验证清单

- 后端
  - 查询接口默认按 `OUTSR_COLL` 过滤
  - 可按查询条件分页返回列表
  - 专员候选按案件类型返回
  - 支持本页任务批量重分配与取消重分配
  - 支持按当前筛选结果全量重分配与取消重分配
  - `PS_REASIGN_HISTORY` 正确写入 `R` / `C`
- 前端
  - 菜单标题与路由一致
  - 查询、重置、分页、选择范围切换可用
  - 本页全选、查询结果全选、取消全选可用
  - 重分配前必须选择目标专员
  - 全量处理前显示确认提示
