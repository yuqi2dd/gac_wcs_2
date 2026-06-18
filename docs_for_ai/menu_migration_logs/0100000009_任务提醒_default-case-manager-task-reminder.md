# 0100000009 任务提醒 -> `/default/case-manager/task-reminder`

## 菜单信息

- `MODEL_ID`: `0100000009`
- 菜单名称: `任务提醒`
- 旧 WCS URL: `collection/remind/remindInfoList.jsp?objectName=RemindInfo&objectEvent=QueryRemind`
- 新路由: `/case-manager/task-reminder`
- 菜单 SQL: `db_script/init_sm_model_new_menu.sql` 已新增 `0100000009 -> /case-manager/task-reminder`
- 边界: 本次不包含 `2000050003 任务提醒渠道配置`

## 旧系统入口与动作映射

- 入口 JSP
  - `WCS/war/collection/remind/remindInfoList.jsp`
  - `WCS/war/collection/remind/remindView.jsp`
- WebAction
  - `WCS/src/net/atos/wcs/remind/web/RemindInfoWebAction.java`
- `objectEvent` 到新接口
  - `QueryRemind` -> `GET /wcs/case-manager/task-reminder/query`
  - `ViewRemind` -> `POST /wcs/case-manager/task-reminder/open`
  - `DeleteRemind` -> `POST /wcs/case-manager/task-reminder/delete`
  - `Close` -> 旧弹窗关闭动作，新系统不需要独立业务接口

## JSP 功能盘点

- 列表能力
  - 分页
  - 本页多选
  - 批量删除已选提醒
  - 查看提醒内容弹窗
- 列表字段
  - 合同号
  - 客户名称
  - 逾期天数
  - 逾期金额
  - 提醒类型
  - 任务处理岗
  - 创建日期
  - 状态
- 状态规则
  - `STATUS='Y'` 显示已查看
  - `STATUS='N'` 显示未查看
- 旧页面未实现真正的“全量删除”，仅有本页全选/取消全选

## 国际化

- `remindList -> 提醒列表 -> Reminder List`
- `remindContent -> 提醒内容 -> remind content`
- `contractNo -> 合同号 -> Contract No.`
- `createDate -> 创建日期 -> Create Date`
- `IsView -> 已查看 -> Flag of Viewed`
- `NotView -> 未查看 -> Not Viewed Yet`
- `taskPosition -> 任务处理岗 -> task position`
- `selectAllInpage -> 本页全选 -> Select All in Current Page`

## 新系统落地

- 前端
  - 路由: `/default/case-manager/task-reminder`
  - 页面入口: `wcs_frontend/src/pages/case-manager/task-reminder/index.tsx`
  - 实际实现: `wcs_frontend/src/features/case-manager/task-reminder/`
  - 交互: 列表分页、查看并置已读、批量删除、提醒内容抽屉
- 后端
  - Controller: `com.worldline.wcs.web.casemanager.taskreminder.controller.TaskReminderController`
  - Service: `com.worldline.wcs.web.casemanager.taskreminder.service.TaskReminderService`
  - Entity: `com.worldline.wcs.web.casemanager.taskreminder.entity.RemindInfo`
  - Repository: `com.worldline.wcs.web.casemanager.taskreminder.repository.RemindInfoRepository`

## API

- `GET /wcs/case-manager/task-reminder/query?page={page}&size={size}`
- `POST /wcs/case-manager/task-reminder/open`
- `POST /wcs/case-manager/task-reminder/delete`

## 数据库依赖与访问方式

- 核心表
  - `BD_REMIND_INFO`
  - `CM_CASE_SUM`
  - `CT_REMIND`
  - `SM_POSITION`
- 可见范围
  - `(MODULE_TYPE='user' and USER_ID=:userId and POSITION_ID=:positionId)`
  - `or (MODULE_TYPE='group' and POSITION_ID=:positionId)`
- 数据访问决策
  - `RemindInfoRepository` 负责按主键读取、更新状态、批量删除
  - 列表分页和可见性校验使用 `NamedParameterJdbcTemplate`
  - 原因: 旧 SQL 需要保留联表投影和岗位可见范围判断

## 验证清单

- 前端
  - 菜单进入 `/case-manager/task-reminder`
  - 列表展示、分页、多选删除正常
  - 查看提醒后状态更新为已查看
- 后端
  - `query` 返回当前岗位可见的 `user/group` 两类提醒
  - `open` 未读置已读，已读重复打开正常
  - `delete` 对非法 id、越权 id、空列表返回业务错误
- 一致性
  - 菜单 SQL、前端路由、后端接口、迁移日志一致
