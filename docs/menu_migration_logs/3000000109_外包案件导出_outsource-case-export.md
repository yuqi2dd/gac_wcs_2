# 3000000109 外包案件导出 -> `/outsource/case-export`

## 菜单信息

- `MODEL_ID`: `3000000109`
- 菜单名称: `外包案件导出`
- 旧 WCS URL: `collection/outsorc/export/exportQuery.jsp?objectName=OutImportExport&objectEvent=View&queryType=OutCase`
- 新路由: `/outsource/case-export`
- 菜单 SQL: `db_script/init_sm_model_new_menu.sql` 已配置（共享文件，本次未改）
- 前端路由 / 权限: `routes.ts` / `access.ts` / `legacy-api.ts` 已配置（共享文件，本次未改）

## 旧系统入口与动作映射

- 查询入口 JSP: `WCS/war/collection/outsorc/export/exportQuery.jsp`
- 结果/导出 JSP: `WCS/war/collection/outsorc/export/queryExportResult.jsp`
- WebAction: `WCS/src/net/atos/wcs/outsorc/web/OutImportExportWebAction.java`
- Query 定义: `WCS/config/spring_query_gac.xml` bean `OutCase`
- 导出实现: `WCS/src/net/atos/wcs/outsorc/helper/AgentDataLoadExportHandler.java`
- 区域权限: `OutCaseHandler.csUserManagerArea`
- 旧 `objectEvent` 到新接口
  - `View` -> `GET /outsource/case-export/init`
  - `DoQuery` -> `POST /outsource/case-export/query`
  - `ExportCase` -> `POST /outsource/case-export/export`

## JSP 功能盘点

- 查询字段
  - 外包公司 `AgentInfomation.agentId`（enum `agentList`）
  - 任务队列 `OutsourceCase.taskCategoryId`（enum `taskTypeName`）
  - 退案日期1/2 `OutsourceCase.dueDate1/2`（操作符 `= / <= / >=`）
  - 案件ID、车牌号、当事人、合同号、城市、省份
  - 区域代码（必填，enum `cityRegionList`，剔除未管辖区域）
  - 用户 / 岗位（只读，回填当前会话）
  - 排序字段默认退案日期，升/降序
- 列表列（结果页隐藏 taskId/caseId，仅作勾选值）
  - 区域、城市、省份、当事人、合同号、逾期天数、逾期金额、外包公司名称、手别、外包日期、退案日期、外包金额、任务队列名称
- 按钮与行为
  - 查询 / 重置
  - 本页全选 / 全选 / 取消全选
  - 导出 Excel（`case_export.xls`，Sheet1 合同信息 + Sheet2 联系人信息）
- 校验
  - 区域代码必填（`areaCodeNull`）
  - 文本字段最大长度 1000（`getOurSourceFieldRules`）
- 条件显示
  - 区域下拉剔除 `csUserManagerArea` 返回的未管辖区域
- Deferred / 修正
  - 旧结果页「返回」错误链到退案查询页；新系统留在本菜单，无需返回链
  - 导入催收行动（同 WebAction 的 ImportCollection / DownloadTemp）归属 `collection-action-import`，本次不迁

## 国际化字段

| key | zh | en |
| --- | --- | --- |
| collectionCaseQuery | 催收案件查询 | Collection Case Query |
| outsourcingCaseExport | 外包案件导出 | Outsourcing Cases Export |
| areaCodeNull | 区域代码不能为空，请确认已分配专员处理区域！ | Area code can not be null! |
| setOrderField | 设置排序字段 | Set Ordering Field |
| Query / Reset / export | 查询 / 重置 / 导出 | Query / Reset / Export |
| selectAllInpage / SelectAll | 本页全选 / 全选 | Select All in Current Page / Select All |
| Cancel + SelectAll | 取消全选 | Cancel Select All |
| AgentInfomation.agentId | 外包公司 | Agent ID |
| OutsourceCase.taskCategoryId | 任务队列 | Task Category ID |
| OutsourceCase.dueDate1 / dueDate2 | 退案日期1 / 2 | Due Date2 / Due Date3 |
| CaseSumNew.* | 案件ID / 车牌号 / 当事人 / 合同号 / 城市 / 省份 / 区域代码 | ... |
| CsUserArea.id.userId / positionId | 用户 / 岗位 | User / Position |
| 结果列 | 区域 / 逾期天数 / 逾期金额 / 外包公司名称 / 手别 / 外包日期 / 退案日期 / 外包金额 / 任务队列名称 | ... |

前端使用 `t('中文')` 中文 key 模式。

## 枚举迁移

| 旧枚举名 | 旧类型 | 新承接 | 调用位置 | 中文 label |
| --- | --- | --- | --- | --- |
| agentList | sql | EnumLoader + ListEnum.xml（已有） | `CaseExportService.init` | 是 |
| taskTypeName | sql | EnumLoader + ListEnum.xml（已有） | `CaseExportService.init` | 是 |
| cityRegionList | sql | EnumLoader + ListEnum.xml（已有），再按专员区域过滤 | `CaseExportService.init` | 是 |

## 新前端入口

- 路由: `/outsource/case-export`（共享配置已存在）
- 权限: `outsource.case-export.view` / `outsource.case-export.manage`
- 页面入口: `wcs_frontend/src/pages/outsource/case-export/index.tsx`
- 实现: `wcs_frontend/src/features/outsource/case-export/`
  - `index.tsx` 查询 + 勾选/本页/全部导出
  - `api.ts` / `types.ts` / `config.tsx`
- 已实现
  - init 驱动下拉与用户岗位回填
  - 条件查询、分页、排序
  - 本页全选 / 全选 / 勾选导出
  - blob 下载 `case_export.xls`

## 新后端入口

- 包: `com.worldline.wcs.web.outsource.caseexport`
- Controller: `CaseExportController`
- Service: `CaseExportService`
- DTO: `CaseExportDtos`
- API
  - `GET /outsource/case-export/init`
  - `POST /outsource/case-export/query`
  - `POST /outsource/case-export/export`
- 测试
  - `CaseExportControllerTest`
  - `CaseExportServiceTest`

## 数据库依赖与数据访问

- 核心表: `PM_OUTSOURCE_CASE`、`CM_CASE_SUM`、`TH_TASK_CATEGORY`、`CT_REGION`、`BD_AGENT_INFOMATION`、`CT_CSUSER_AREA`、`TH_RU_TASK`、`CM_CONTRACT_SUM`、`CONTRACT_BP`、`BP_MAIN`、`BP_PHONE`、`BP_ADDRESS`
- 访问方式: `NamedParameterJdbcTemplate` 原生 SQL
  - 原因: OutCase 多表关联 + 动态操作符 + Oracle 分页/导出 SQL 与旧语义一致；导出联系人 pivot 依赖 `decode` 聚合
- 列表关联口径对齐已迁菜单「外包案件手工退案」
- 导出 Sheet 口径对齐 `AgentDataLoadExportHandler.export(caseIds, false)`

## 注释状态

- 后端类、public 方法、导出/区域权限关键逻辑已补中文注释
- 前端页面、API、配置与关键交互已补中文注释

## 问题记录

- 旧结果页返回链接指向退案查询，属旧缺陷；新系统不复现
- 同 WebAction 的导入能力不在本菜单范围，禁止改动 `collection-action-import`

## 验证清单

- [x] 主代码 `mvn -pl wcs_web -am compile` 通过
- [x] 已补充 `CaseExportControllerTest` / `CaseExportServiceTest`（当前仓库另有无关测试编译失败，阻塞 surefire 整包执行）
- [ ] 登录后菜单可见 `/outsource/case-export`
- [ ] init 区域下拉仅含可管区域，用户/岗位只读回填
- [ ] 区域为空时查询/导出提示必填
- [ ] 查询分页与旧 OutCase 条件一致
- [ ] 勾选 / 本页 / 全部导出均可下载双 Sheet xls
- [x] 未改共享文件：`routes.ts`、`access.ts`、`legacy-api.ts`、`init_sm_model_new_menu.sql`、`collection-action-import`
