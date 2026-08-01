# EXPORT 实地文书导出

## Operate 信息

- `OPERATE_CODE`: `EXPORT`
- 中文名称: `实地文书导出`
- 英文名称: `File Export`
- 宿主菜单: `0000000201` 任务处理（详情工作台功能操作）
- Icon: `disk.png`（旧）

## 可见性

- 配置表: `CT_CASE_OPERATE` / `CT_CASE_OPERATE_LINK`
- 链接类型: `T`（任务详情）
- 按案型 / 队列 / 岗位 / SME 标识过滤后出现在 detail `operations[]`

## 旧系统分发

- 宿主: `WCS/war/base/task/taskview.jsp` -> `invokeBar` / `openWin`
- JS: `WCS/war/ui/scripts/taskview.js`

```text
EXPORT -> showDialog -> collection/field/FieldDocList.jsp
  ?objectName=FieldExport&objectEvent=DocList + params
```

- 弹窗 JSP: `WCS/war/collection/field/FieldDocList.jsp`
- WebAction: `WCS/src/net/atos/wcs/docexport/field/web/FieldExportWebAction.java`
- Service: `WCS/src/net/atos/wcs/docexport/field/service/FieldExportHandler.java`
- objectEvent 映射
  - `DocList` -> 文书类型列表（旧系统静态 `SUA_0001`）
  - `ExportDoc` -> 组装占位符并生成 docx 下载
- 运行参数: 入口附带 `taskId/caseId/contractNo/...`，实际导出核心参数 `caseId + type`

## JSP 功能盘点

- 展示字段: 序号、文书名称、下载链接
- 下载触发: `window.open(blank.jsp?objectName=FieldExport&objectEvent=ExportDoc&caseId=...&type=...)`
- 无表单提交保存，纯即时导出

## 旧 -> 新映射

| 旧 objectEvent | 新 API |
|---|---|
| `DocList` | `GET /case-manager/collection-tasks/{taskId}/field-export-options` |
| `ExportDoc` | `POST /case-manager/collection-tasks/{taskId}/field-export` |
| （新）下载 | `GET /case-manager/collection-tasks/{taskId}/field-export/download?file=` |

## 新前端

- 分发: `wcs_frontend/src/features/case-manager/collection-tasks/TaskOperationDrawer.tsx`
  - `EXPORT` 已加入 `MIGRATED_OPERATE_CODES`
  - `handleOperateClick` 增加 `EXPORT` 分支
- 抽屉: `wcs_frontend/src/features/operate-button/field-export/index.tsx`
- API/类型:
  - `operate-button/field-export/api.ts`
  - `operate-button/field-export/types.ts`
  - `getCollectionTaskFieldExportOptions`
  - `submitCollectionTaskFieldExport`
  - `downloadCollectionTaskFieldExport`
- 成功后自动下载，关闭功能操作抽屉并刷新详情

## 新后端

- Controller: `FieldExportController`
  - `GET /{taskId}/field-export-options`
  - `POST /{taskId}/field-export`
  - `GET /{taskId}/field-export/download`
- Service: `FieldExportService`
  - 复用 `FormatTemplateRepository` 与 `WordPlaceholderReplacer`
  - 按旧 `SUA_0001` 占位符生成映射：
    - `Borrower` / `CoBorrower` / `Guarantor`
    - `BorrowerMPhone` / `CoBorrowerMPhone` / `GuarantorMPhone`
    - `ProposalNo` / `RegistrationNo`
  - 下载接口包含路径穿越校验
- 配置:
  - `wcs.field-export.output-path`
  - 默认 `./data/wcs_field_export`

## 数据库与访问方式

- `TH_RU_TASK`（JPA）：任务校验
- `CM_CASE_SUM`（JPA）：案件与合同基础信息
- `TM_FORMAT_TEMPLATE`（JPA）：模板配置与模板路径
- `CONTRACT_BP` / `BP_MAIN`（JdbcTemplate）：角色姓名
- `BD_CMS_CUSTOMER_PHONE_INFO`（JdbcTemplate）：角色手机号

## 国际化

- `EXPORT` -> 实地文书导出 -> File Export
- 前端弹窗文案采用中文 key `t('中文')`

## 模板资源确认

- 旧模板目录存在 `supplementary_agreement_20140509.docx`（`WCS/config/resource/docTemplate`）。
- 新系统 `wcs_backend/wcs_web/src/main/resources/docTemplate/` 当前仅迁入 `LETTER` 相关模板。
- `SUA_0001` 的 `TEMPLATE_PATH` 仍以 `TM_FORMAT_TEMPLATE` 实际配置为准；若线上指向文件未随包发布，将返回 `FIELD_EXPORT_TEMPLATE_FILE_MISSING`。
- 本次已在日志显式记录来源与校验逻辑，便于后续补齐模板资源发布。

## 验证清单

- 详情有 `EXPORT` 可打开抽屉
- 可见模板后可提交导出并触发下载
- 下载接口路径穿越校验生效
- 模板缺失时返回明确错误码与消息
- 关键类/方法/SQL 分支有中文注释

## 延期项

- 多文书批量打包下载（旧实地文书当前也非 zip）
- 新增更多实地文书模板类型（当前仅 `SUA_0001`）

## 关联文档

- 菜单宿主: `docs/menu_migration_logs/0000000201_任务处理_default-case-manager-collection-tasks.md`
- Skill 目录: `docs/skills/wcs-operate-migration/references/old_operate.md`
