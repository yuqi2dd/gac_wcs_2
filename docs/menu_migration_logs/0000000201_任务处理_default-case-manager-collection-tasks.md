# 0000000201 任务处理 -> `/default/case-manager/collection-tasks`

## 菜单信息

- `MODEL_ID`: `0000000201`
- 菜单名称: `任务处理`
- 旧 WCS URL: `base/task/tasklist.jsp?objectName=TaskManager&objectEvent=QueryTaskList`
- 新路由: `/case-manager/collection-tasks`
- 菜单 SQL: `db_script/init_sm_model_new_menu.sql` 已存在 `0000000201 -> /case-manager/collection-tasks`

## 旧系统入口与动作映射

- 入口 JSP: `WCS/war/base/task/tasklist.jsp`
- 详情工作台: `WCS/war/base/task/taskview.jsp`
- WebAction: `WCS/src/net/atos/wcs/task/web/TaskManagerWebAction.java`
- 催收行动 WebAction: `WCS/src/net/atos/wcs/collectioncode/web/CustCollectionWebAction.java`
- 车辆信息导入: `WCS/src/net/atos/wcs/carInfo/CarInfoWebAction.java` + `CarInfoImportHandler.java`
- 旧 `objectEvent` 到新接口
  - `QueryTaskList` -> `POST /case-manager/collection-tasks/query`（响应含 `csUser`）
  - `QueryTask` / `TaskSearch` -> `GET /case-manager/collection-tasks/detail/{taskId}`
  - `GetNextTask` -> `GET /case-manager/collection-tasks/next-task`
  - `PreTransfer` -> `GET /case-manager/collection-tasks/transfer-options`
  - `Transfer` -> `POST /case-manager/collection-tasks/transfer`
  - `CloseManualTask` -> `POST /case-manager/collection-tasks/close-manual`
  - `CloseClosingTask` -> `POST /case-manager/collection-tasks/close-closing`
  - `DesensitizationAuth.BatchApply` -> `POST /case-manager/collection-tasks/batch-desensitization`
  - `CustCollection.Save` -> `POST /case-manager/collection-tasks/{taskId}/collection-action`
  - `CustCollection.Skip` -> 前端直接调 next-task（旧 Skip 不落库）
  - 催收行动选项（旧 getTask 装载）-> `GET /case-manager/collection-tasks/{taskId}/action-options`
  - `CarInfo.PreImport` / `ImportCollection` / `DownloadTemp`（tasklist 入口）
    - `GET /case-manager/collection-tasks/car-info-import/template`
    - `POST /case-manager/collection-tasks/car-info-import`（multipart：`file` + `taskCategoryId` + `type`）

## JSP 功能盘点

- 查询字段
  - `bpName`
  - `contractNo`
  - `createTime`
  - `province`
  - `city`
  - `actionCode`
  - `overdueDD1` / `overdueDD2`
  - `outstandingAmt1` / `outstandingAmt2`
  - `scoreCard1` / `scoreCard2`
  - `m2RiskLevel`
  - `repossStatus`
  - `jlFlag`
  - 条件字段 `lawstep`
  - 双排序字段 `firstOrderField` / `firstSort` / `secondOrderField` / `secondSort`
- 列表能力
  - 队列概览切换
  - 分页
  - 条件排序
  - 行底色高亮
  - 勾选多条任务
  - 进入“办理”工作台
- 列表工具栏按钮
  - `批量脱敏申请`
  - `导入车辆信息`：仅 `iscsuser=true` 时显示；`onclick=importCarInfo(taskCategoryId, assignMethod, 'tasklist')`
  - `导入诉讼信息`：仅 `LIT_INTRNL` / `OUT_LAWYER` 队列（本次仍未迁）
- 导入车辆信息弹窗（旧 `preImportCarInfo.jsp`）
  - 下载模板（旧 key `downloadLitigaTemp`）
  - 选择 `.xls` / `.xlsx` 上传
  - 导入结果成功一句 / 失败红字明细
- 工作台核心动作
  - 下一条
  - 转派
  - 手工关闭
  - 关闭关闭队列任务
  - 批量脱敏申请
  - 催收行动（`taskview.jsp` 底部表单）
    - 字段：行动代码、承诺金额、承诺日期、联系人、联系方式、约会时间、备注
    - 选中行动码：PTP=`Y` 启用承诺字段；按 `appointDay` 预填约会时间
    - 按钮：确认 / 确认&处理下一任务 / 跳过&处理下一任务 / 关闭该任务
    - 校验：行动代码必填；PTP 时承诺金额（最多两位小数）与承诺日期必填
- 动态配置
  - 详情页功能按钮来自 `CT_CASE_OPERATE_LINK` / `CT_CASE_OPERATE`
  - 详情页页签来自 `CT_TAB_PAGE_LINK` / `CT_TAB_PAGE`

## 新前端入口

- 路由: `wcs_frontend/config/routes.ts`
- 权限: `case-manager.collection-tasks.execute`
- 页面入口: `wcs_frontend/src/pages/case-manager/collection-tasks/index.tsx`
- 实际实现: `wcs_frontend/src/features/case-manager/collection-tasks/`
- 导入弹窗: `CarInfoImportModal.tsx`
- 催收行动抽屉: `CollectionActionDrawer.tsx`
- 前端实现状态
  - 已迁: 队列概览、查询表单、任务列表、工作台壳子、核心动作按钮、动态按钮展示、动态页签展示、批量脱敏申请、**导入车辆信息**、**催收行动（选项+保存+跳过）**
  - 已接入的新页签
    - 静态工作台页签 `任务概览`
    - 对 `collectionInfo/caseInfo/ViewCollectionInfo` 类 URL 走本地概览映射
  - 暂缓
    - 导入诉讼信息
    - 其余 legacy iframe 页签不再跳转旧 JSP，仅在新系统中展示为“已识别但未迁移”
    - 动态按钮元数据已展示，但未映射到新动作的按钮保持禁用
    - 催收行动特殊分支：`TaskHelper.outSourceCaseReasign`、`OutInfRepairHandler.infRepairSendMsg`
  - 注释状态: 导入弹窗、催收行动抽屉与对应 Service 已补中文职责说明

## 新后端入口

- Controller: `com.worldline.wcs.web.casemanager.collectiontasks.controller.CollectionTaskController`
- Service:
  - `CollectionTaskService`（含 `isCsUser` / `ownsContractInTaskList`）
  - `CollectionActionService`（催收行动选项与保存）
  - `CarInfoImportService`（模板生成 + Excel 解析入库）
- DTO:
  - `CollectionTaskQueryRequest`
  - `CollectionTaskListItem`
  - `CollectionTaskDetailDto`
  - `CollectionTaskOperationDto`
  - `CollectionTaskTabPageDto`
  - `CollectionTaskTransferOptionsResponse`
  - `CollectionActionOptionsResponse` / `CollectionActionOptionDto`
  - `CollectionActionRequest` / `CollectionActionResponse`
  - `CarInfoImportResultDto`
- API
  - `GET /case-manager/collection-tasks/categories`
  - `POST /case-manager/collection-tasks/query`（`csUser`）
  - `GET /case-manager/collection-tasks/detail/{taskId}`
  - `GET /case-manager/collection-tasks/{taskId}/flag-options`
  - `POST /case-manager/collection-tasks/{taskId}/flag`
  - `GET /case-manager/collection-tasks/{taskId}/action-options`
  - `POST /case-manager/collection-tasks/{taskId}/collection-action`
  - `GET /case-manager/collection-tasks/next-task`
  - `GET /case-manager/collection-tasks/transfer-options`
  - `POST /case-manager/collection-tasks/transfer`
  - `POST /case-manager/collection-tasks/close-manual`
  - `POST /case-manager/collection-tasks/close-closing`
  - `POST /case-manager/collection-tasks/batch-desensitization`
  - `GET /case-manager/collection-tasks/{taskId}/field-export-options`
  - `POST /case-manager/collection-tasks/{taskId}/field-export`
  - `GET /case-manager/collection-tasks/{taskId}/field-export/download`
  - `GET /case-manager/collection-tasks/car-info-import/template`
  - `POST /case-manager/collection-tasks/car-info-import`

## 枚举迁移

- `DefaultContactPerson`：复用已有 Java enum `toOptions()`（非 ListEnum）
- `DefaultContactType`：`manual`，已写入 `wcs_backend/.../enums/ListEnum.xml`，由 `EnumLoader.loadByName` 承接，保留中文 label；调用位置 `CollectionActionService.actionOptions`
- 行动代码：显式 `CollectionCodeRepository` 查询 `is_effectable=Y` + 按 `caseTypeId` 的 `BL_*` 过滤（非 ListEnum 全量接口）

## 数据库依赖与访问方式

- 核心任务与案件
  - `TH_RU_TASK`
  - `TH_TASK_CATEGORY`
  - `CM_CASE_SUM`
  - `CONTRACT`
  - `BP_MAIN`
  - `CT_REGION`
  - `PM_LITIGA_DETAIL`
- 车辆信息导入
  - `BD_CAR_INFO`
  - `BD_CARINFO_IMPORT_LOG`
  - `BD_CAR_INFO_MAIN`
  - `SM_SYSTEM_PARAM` / `SM_ROLE_POSITION`（`isCsUser`）
- 动态配置
  - `CT_CASE_OPERATE_LINK`
  - `CT_CASE_OPERATE`
  - `CT_TAB_PAGE_LINK`
  - `CT_TAB_PAGE`
- 转派候选
  - `TH_TASK_CATEGORY_POSITION`
  - `SM_POSITION`
  - `SM_USER_POSITION`
  - `SM_USER`
- 脱敏申请
  - `SM_DESENSITIZATION_APPROVAL`
- 催收行动
  - `CT_COLLECTION_CODE`
  - `BD_CUST_COLLECTION`（`SEQ_CUST_COLLECTION`）
  - `BD_PTP_COLLECTION`
  - `bd_lose_collection_record`
  - `SM_SYSTEM_PARAM.P_SKIP_TASKCATEGORY`
- 数据访问决策
  - `TaskCategory`、岗位、用户、动态按钮定义、动态页签配置、车辆实体、催收代码/记录复用现有 JPA Repository
  - 任务列表、下一条、批量脱敏申请、关闭与转派、导入权限校验、任务已处理/转 INF_STOCK 使用集中化 `NamedParameterJdbcTemplate`
  - Excel 用 POI 解析/生成模板
  - 原因: 旧任务处理 SQL 与 Oracle 兼容条件较重，直接沿用查询语义比拆分 JPA 更安全

## 国际化

- 旧 JSP 使用了大量 `fmt:message` key；本次先在 React 页面使用中文 key 走 `t('中文')`
- 已明确使用的旧字段含义
  - `GacBpMain.businessPartnerNme` -> 客户名称
  - `CaseSum.contractNo` -> 合同号
  - `CaseSum.stateNme` -> 省份
  - `CaseSum.cityNme` -> 城市
  - `CaseSum.lstActionName` -> 最后行动代码
  - `CaseSumNew.overdueDD` -> 逾期天数
  - `CaseSum.totalOdAmt` -> 逾期金额
  - `CaseSumNew.scoreCard` -> 评分卡
  - `importCarInfo` -> 导入车辆信息 -> Import Car Info
  - `CarInfo.ImportCarInfo` -> 车辆信息导入 -> Import Car Info
  - `downloadLitigaTemp`（旧模板下载文案，新系统用「下载模板」）
  - `Attachment.FileSelect` -> 请选择文件
  - `import` -> 导入
  - `FileFormatError` -> 文件格式错误
  - `ActionCode` -> 行动代码
  - `CommitAmount` -> 承诺金额
  - `CommitDate` -> 承诺日期
  - `contactPerson` -> 联系人
  - `ContactType` -> 联系方式
  - `NotifyTime` -> 约会时间
  - `OKClose` -> 确认&处理下一任务
  - `skip` -> 跳过&处理下一任务
  - `closeMenuTask` -> 关闭该任务
- 后续若补全细粒度字段 i18n，可继续从 `workbench_strings_zh/en.properties` 追溯

## 验证清单

- 后端
  - 编译 `wcs_backend/wcs_web` 通过
  - 验证任务列表查询接口能返回分页数据与 `csUser`
  - 验证详情、下一条、转派、关闭、批量脱敏申请接口返回 `ApiResponse`
  - 验证催收行动选项按案型过滤；保存写入 `BD_CUST_COLLECTION` 并将任务置 `0410`
  - 验证 PTP 行动取消同案 pending 并写 `BD_PTP_COLLECTION`
  - 验证模板下载返回 Excel
  - 验证导入：名下合同成功写入；非名下合同行级报错；非 xls/xlsx 拒绝
- 前端
  - 菜单进入 `/case-manager/collection-tasks`
  - CS 岗位可见「导入车辆信息」；非 CS 岗位不可见
  - 队列切换、查询、分页、办理、下一条、转派抽屉、批量脱敏申请提示正常
  - 催收行动：选项加载、PTP 联动校验、确认刷新、确认并下一条、跳过
  - 导入弹窗：下载模板、选文件、提交、结果明细展示
- 残余风险
  - `TRANS` 已从「同任务行内 UPDATE」升级为对齐旧 `TaskEngineFactory.transferCase`（关旧建新 + 三规则 + PRE_WRTOFF）；详见 `docs/operate_migration_logs/TRANS_转发_transfer.md`。内存 collector 统计仍延期
  - `SMS` 短信已迁：详见 `docs/operate_migration_logs/SMS_短信_sms.md`（`sms-options` / `sms`，落库 channel + middle）
  - `LETTER` 信函已迁：详见 `docs/operate_migration_logs/LETTER_信函_letter.md`（`letter-options` / `letter` / `letter/download`，docx 落盘）
  - `ATTACH` / `ATTACHVIEW` 附件已迁：详见 `docs/operate_migration_logs/ATTACH_附件_attach.md`（`attach-options` / `attachments` 上传下载删除；VIEW 只读）
  - `STAG_TRANS` 转阶段申请已迁申请侧：详见 `docs/operate_migration_logs/STAG_TRANS_转阶段申请_stage-transfer.md`（`stage-transfer-options` / `stage-transfer`；Approve/Reject 与真正转队列延期）
  - `FLAG` 标识维护已迁：详见 `docs/operate_migration_logs/FLAG_标识维护_flag.md`（`flag-options` / `flag`，含诉讼联动与外包诉讼重分配）
  - `EXPORT` 实地文书导出已迁：详见 `docs/operate_migration_logs/EXPORT_实地文书导出_field-export.md`（`field-export-options` / `field-export` / `field-export/download`，即时 docx 导出）
  - `STRAW` 代购信息已迁：详见 `docs/operate_migration_logs/STRAW_代购信息_straw.md`（`straw-options` / `straw`，保存 `BD_STRAW_BUYER` 并同步 `CM_CASE_SUM.STRAWBUYER_FLAG`）
  - 催收行动暂缓：外包复联转派 `outSourceCaseReasign`、信息修复站内消息 `infRepairSendMsg`
  - 未迁移的旧 iframe 页签和动态按钮仍需按业务优先级逐项补齐
  - 专员外包案件处理（`caselist` / `queryType=caselist`）导入车辆信息仍 deferred，不在本菜单范围
  - 导入诉讼信息仍 deferred
  - `TaskHelper.outSourceCaseReasign` 等外包转派复杂运行时逻辑尚未整体搬迁
