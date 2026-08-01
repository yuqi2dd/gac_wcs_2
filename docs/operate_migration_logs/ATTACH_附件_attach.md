# ATTACH 附件 / ATTACHVIEW 附件查看

## Operate 信息

- `OPERATE_CODE`: `ATTACH`（主） / `ATTACHVIEW`（同批只读）
- 中文名称: `附件` / `附件查看`
- 英文名称: `Attached` / `Attachment View`
- 宿主菜单: `0000000201` 任务处理（详情工作台功能操作）
- Icon: `attach.png`（ATTACH）

## 可见性

- 配置表: `CT_CASE_OPERATE` / `CT_CASE_OPERATE_LINK`
- 链接类型: `T`（任务详情）
- 按案型 / 队列 / 岗位 / SME 标识过滤后出现在 detail `operations[]`

## 旧系统分发

- 宿主: `WCS/war/base/task/taskview.jsp` → `operateList` → `invokeBar` / `openWin`
- JS: `WCS/war/ui/scripts/taskview.js`

```text
ATTACH → showDialog → collection/cases/actions/AttachmentInfo.jsp
  ?objectName=Attachment&objectEvent=PreUpload + params
ATTACHVIEW → showDialog → collection/cases/actions/AttachmentView.jsp
  ?objectName=Attachment&objectEvent=Attachment + params
```

- 列表 iframe: `AttachmentList.jsp`
- WebAction: `WCS/css_src/workbench/apps/css/functions/attachment/web/AttachmentWebAction.java`
- objectEvent 映射
  - `PreUpload` → 附件类型枚举 + 上传表单
  - `Upload` → 落盘 + 写 `CM_ATTACHMENT` + 刷新列表
  - `Attachment` → 按 caseId 列表
  - `Download` / `Delete` → 下载 / 删库+删文件
- 运行参数: `taskId`, `caseId`, `contractNo` 等

## JSP 功能盘点

- 类型 Select：`atmttyplist`（`CT_ATMT_TYPE`）
- 文件选择 + 上传确认
- 校验：类型必填；文件必填；`0021` 仅 PDF；15MB；扩展名白名单；同名重复
- 列表：类型、文件名、上传人、时间；下载/删除
- ATTACHVIEW：无上传区，仅列表

## 旧 → 新映射

| 旧 objectEvent | 新 API |
|---|---|
| `PreUpload` + `Attachment` | `GET /case-manager/collection-tasks/{taskId}/attach-options` |
| `Upload` | `POST /case-manager/collection-tasks/{taskId}/attachments` |
| `Download` | `GET .../attachments/{atmtId}/download` |
| `Delete` | `DELETE .../attachments/{atmtId}` |

## 新前端

- 分发: `TaskOperationDrawer.tsx`（`ATTACH` → `mode=edit`；`ATTACHVIEW` → `mode=view`）
- 抽屉: `wcs_frontend/src/features/operate-button/attach/index.tsx`
- API/类型: `operate-button/attach/api.ts`、`types.ts`
  - `getCollectionTaskAttachOptions`
  - `uploadCollectionTaskAttachment`
  - `downloadCollectionTaskAttachment`
  - `deleteCollectionTaskAttachment`
- 上传/删除后刷新抽屉内列表；不强制关闭功能操作主抽屉

## 新后端

- 包: `com.worldline.wcs.web.casemanager.attachment`
- Controller: `AttachmentController`（路径仍挂 `/case-manager/collection-tasks`）
  - `GET /{taskId}/attach-options`
  - `POST /{taskId}/attachments`
  - `GET /{taskId}/attachments/{atmtId}/download`
  - `DELETE /{taskId}/attachments/{atmtId}`
- Service: `AttachmentService`
- DTO: `AttachOptionsResponse` / `AttachmentRowDto` / `AttachTypeOptionDto`
- 配置: `wcs.attachments.base-path`（与收车页签共用）
- 上传落盘: `{base-path}/{caseId}/{uuid}{ext}`，`FILE_LOCATION` 存完整路径
- 下载兼容双路径：完整文件路径（新） / 目录 + `FILE_NAME`（旧）

## 数据库与访问方式

- `CM_ATTACHMENT`：附件元数据（JPA `Attachment` / `AttachmentRepository`）
- `CT_ATMT_TYPE`：附件类型（JPA `AttachmentType`）
- `CASE_SUM` / `CaseSumNew`：取 `contractNo`
- `TH_RU_TASK`：由 taskId 解析 caseId

## 国际化

- `Attachment.Upload` -> 文件上传 -> Upload
- `Attachment.Type` -> 附件类型 -> Attachment Type
- `Attachment.FileSelect` -> 选择文件 -> Select File
- `Attachment.Upload.ConfirmMsg` -> 是否确认上传此文件？
- `Attachment.Delete.ConfirmMsg` -> 是否确认删除此文件？
- `Attachment.Upload.TypValidMsg` -> 附件类型为空,请选择附件类型？
- `PBOC.Type.Only.PDF` -> PBOC类型只能上传PDF文件
- `duplicateFile` -> 文件重复
- 前端以中文 key `t('中文')` 为主

## 验证清单

- 详情有 `ATTACH` / `ATTACHVIEW`，点击打开对应抽屉（非「暂未迁移」）
- 上传后 `CM_ATTACHMENT` 有记录；`base-path` 下有文件；列表可见
- 可下载、可删除（ATTACH）；ATTACHVIEW 无上传/删除
- `0021` 非 PDF、超 15MB、空类型被拒绝
- 旧库目录+文件名附件仍可下载
- 关键类/方法/校验与双路径下载有中文注释

## 延期项

- IMS 内嵌预览（`ShowImsAttachFrame`）
- `TransferToPdf` / PDF 在线预览
- 压缩包解压预览
- 岗位禁下与外包用户下载限制（`AttachmentHandler.isDownload` / `isOutSr`）

## 关联文档

- 菜单宿主: `docs/menu_migration_logs/0000000201_任务处理_default-case-manager-collection-tasks.md`
- Skill 目录: `docs/skills/wcs-operate-migration/references/old_operate.md`
