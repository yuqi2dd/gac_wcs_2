# 2000007219 外包自动派案记录 -> `/outsource/auto-assign-logs`

## 菜单信息

- `MODEL_ID`: `2000007219`
- 菜单名称: `外包自动派案记录`
- 旧 WCS URL: `collection/outautoassign/loglist.jsp?objectName=OutAutoAssignConf&objectEvent=Query`
- 实际 JSP 入口动作: `objectName=OutAutoAssignLog&objectEvent=Query`（以 JSP 为准；菜单 SQL 中的 `OutAutoAssignConf` 为历史误配）
- 新路由: `/outsource/auto-assign-logs`
- 菜单 SQL: `db_script/init_sm_model_new_menu.sql` 已配置（本任务未改共享文件）

## 旧系统入口与动作映射

- 入口 JSP: `WCS/war/collection/outautoassign/loglist.jsp`
- `objectName`: `OutAutoAssignLog`
- WebAction: `WCS/src/net/atos/wcs/outAutoAssign/web/OutAutoAssignLogWebAction.java`
- Spring Bean: `OutAutoAssignLogWebAction`（`WCS/config/spring_web.xml`）
- 旧动作映射
  - `Query` -> `POST /outsource/auto-assign-logs/query`
  - `Export` -> `POST /outsource/auto-assign-logs/export`
  - 默认日期初始化 -> `GET /outsource/auto-assign-logs/defaults`
  - `ExportFromMessage`（消息入口导出，不含命中层级/描述）: **暂不迁移**（非本菜单页面事件）

## JSP 功能盘点

- 查询字段
  - `assignDateStart` / `assignDateEnd`（派案日期区间，默认业务日期往前 1 个月 ~ 业务日期）
  - `isSuccess`（全部 / 1 成功 / 0 失败）
- 前端校验
  - 开始日期不能大于结束日期
- 按钮
  - 查询、重置、导出
- 列表列
  - 委案日期、合同号、逾期天数、BR号、省份、外包类型、外包金额、岗位ID、OCA公司名称、手别、命中层级、命中描述、是否成功、失败原因、退案日期、派案人
- 展示规则
  - 外包类型列表：`O=逾期外包` / `A=全额外包` / `C=部分外包`
  - 外包类型导出：`O=外包收逾期款` / `A=外包收全款` / `C=外包收车`
  - 是否成功：`1=成功(绿)` / `0=失败(红)`
  - 金额千分位两位小数
  - OCA 名称、命中描述、失败原因超长省略 + 悬停全文
- 其它
  - 分页浏览
  - 导出写 `PM_EXPORT_DOWNLOAD_LOG`（功能码 `AUTO_ASSIGN_LOG_EXPORT`）
  - 无新增/编辑/删除

## 国际化盘点

旧 JSP 字段多为直接中文，未使用 `fmt:message`。新前端补英文：

- `外包自动派案记录 -> Outsource Auto Assign Logs`
- `派案日期 -> Assign Date`
- `委案日期 -> Assignment Date`
- `BR号 -> BR No.`
- `省份 -> Province`
- `外包类型 -> Outsource Type`
- `外包金额 -> Outsource Amount`
- `岗位ID -> Position ID`
- `OCA公司名称 -> OCA Company Name`
- `手别 -> Hand`
- `命中层级 -> Hit Level`
- `命中描述 -> Hit Description`
- `是否成功 -> Success Flag`
- `失败原因 -> Failure Reason`
- `退案日期 -> Return Date`
- `派案人 -> Assigner`
- `逾期外包 / 全额外包 / 部分外包 -> Overdue / Full Amount / Partial Outsourcing`
- `成功 / 失败 -> Success / Failure`
- `派案开始日期不能大于结束日期 -> Assign start date cannot be later than end date`
- `导出 / 导出成功 / 导出失败 -> Export / Exported successfully / Export failed`

## 枚举 / 字典

- 本菜单未使用旧 `ListEnum.xml`
- `placType`、`isSuccess` 为页面硬编码映射，前端列表与后端导出分别承接（见上）

## 新前端入口

- 路由: `wcs_frontend/config/routes.ts`（共享已配置，本任务未改）
- 页面入口: `wcs_frontend/src/pages/outsource/auto-assign-logs/index.tsx`
- 实现目录: `wcs_frontend/src/features/outsource/auto-assign-logs/`
  - `index.tsx` 页面
  - `api.ts` 接口
  - `types.ts` 类型
  - `config.tsx` 列与展示映射
- i18n: `wcs_frontend/src/locales/index.ts`
- 权限: `outsource.auto-assign-logs.view` / `manage`（共享已配置）

## 新后端入口

- Controller: `com.worldline.wcs.web.outsource.autoassignlogs.controller.OutAutoAssignLogController`
- Service: `com.worldline.wcs.web.outsource.autoassignlogs.service.OutAutoAssignLogService`
- DTO
  - `OutAutoAssignLogFilterDto`
  - `OutAutoAssignLogRowDto`
  - `OutAutoAssignLogDefaultsDto`
- Repository / Entity
  - `OutAutoAssignLog` / `OutAutoAssignLogRepository`
  - `ExportDownloadLog` / `ExportDownloadLogRepository`（新增 `nextId`）
- API
  - `GET /outsource/auto-assign-logs/defaults`
  - `POST /outsource/auto-assign-logs/query`
  - `POST /outsource/auto-assign-logs/export`
- 测试: `OutAutoAssignLogServiceTest`

## 数据库依赖与数据访问

- 主表: `PM_OUT_AUTOASSIGN_LOG`
- 导出审计表: `PM_EXPORT_DOWNLOAD_LOG`（序列 `seq_export_download_log`）
- 业务日期: `SM_CUTOVER`（经 `SystemBusinessDateService`）
- 数据访问决策
  - 列表/导出使用 JPA Specification（单表条件分页/排序）
  - 导出日志主键取序列 native query
  - 原因: 单表 CRUD/过滤适合 JPA；序列 ID 需 Oracle `nextval`

## 注释状态

- 后端 Controller / Service / DTO / Repository public API 与关键分支已补中文注释
- 前端页面、api、列配置与关键校验/重置逻辑已补中文注释

## 问题记录

1. 菜单 SQL `objectName=OutAutoAssignConf` 与 JSP 实际 `OutAutoAssignLog` 不一致，迁移以 JSP / WebAction 为准。
2. 旧 `actQuery` SQL 选择了 `TASK_CATEGORY_ID`，但 JSP 列表展示 `POSITION_ID`；新实现按页面意图返回 `positionId`。
3. 列表与导出的外包类型中文映射不同，新系统分别保留两套映射以对齐旧行为。
4. `ExportFromMessage` 不在本菜单页面事件内，暂不提供独立接口。

## 验证清单

- [x] 后端单测 `OutAutoAssignLogServiceTest`（`mvn -pl wcs_web surefire:test -Dtest=OutAutoAssignLogServiceTest` 通过）
- [ ] 登录后菜单出现 `/outsource/auto-assign-logs`
- [ ] 默认派案日期为业务日期往前一个月 ~ 业务日期
- [ ] 查询 / 重置 / 分页
- [ ] 是否成功筛选
- [ ] 开始日期大于结束日期提示
- [ ] 导出下载 `派案记录.xls`，并写入导出审计日志
- [ ] 长文本列悬停可见全文

## 验证说明

- 全量 `mvn -pl wcs_web -am test` 曾被并行迁移中其他 outsource 测试（如 agentinfo / commissioninvoice）编译错误阻断；本菜单单测已单独执行通过。
- 前端未跑完整 `tsc`（仓库内存在既有无关报错）；本菜单页面为标准 ProTable 实现，需联调验证。
