# 1000000109 外部催收行动导入 -> /outsource/collection-action-import

## 菜单信息
- MODEL_ID: `1000000109`
- 菜单名称: `外部催收行动导入`
- 旧 URL: `collection/outsorc/import/preImportCustCollection.jsp?objectName=OutImportExport&objectEvent=PreImport`
- 新路由: `/outsource/collection-action-import`
- 菜单脚本: `db_script/init_sm_model_new_menu.sql`（共享文件已配置，本任务未改）
- 前端路由 / 权限: `wcs_frontend/config/routes.ts`、`access.ts`、`legacy-api.ts`（共享文件已配置，本任务未改）

## 旧系统入口与事件
- 入口 JSP:
  - `WCS/war/collection/outsorc/import/preImportCustCollection.jsp`
  - `WCS/war/collection/outsorc/import/importCustCollectionRs.jsp`（导入结果页）
- objectName: `OutImportExport`
- objectEvent（本菜单）:
  - `PreImport` → `actPreImport`（进入上传页）
  - `ImportCollection` → `actImportCollection`（上传并导入）
  - `DownloadTemp` → `actDownloadTemp`（下载模板 `outsourcingCollectionReport.xls`）
- 旧 WebAction: `WCS/src/net/atos/wcs/outsorc/web/OutImportExportWebAction.java`
- 核心 Handler: `WCS/src/net/atos/wcs/outsorc/helper/AgentDataLoadExportHandler#importCollection`
- 说明: 同一 WebAction 还包含案件导出 `ExportCase` / `SmeExportCase` / `DoQuery`，由另一 agent（case-export）负责，本菜单未迁移。

## JSP 功能盘点与迁移映射
| 旧功能 | 说明 | 新实现 |
| --- | --- | --- |
| 页面标题 | `agent.ImportCustomAction` | 页面标题「外部催收行动导入」 |
| 下载模板 | `DownloadTemp`，文件 `outsourcingCollectionReport.xls` | `GET /outsource/collection-action-import/template` |
| 选择文件 | `file1`，必选 | Upload 组件 |
| 导入按钮 | 仅允许 `.xls/.xlsx`，提交后等待遮罩 | `POST /outsource/collection-action-import/import` + loading |
| 结果展示 | `errStr`：成功 / 失败合同号汇总 / 行解析错误 / 导入异常 | 页面结果区展示 `message`，提供「返回」清空结果继续导入 |
| 返回 | 结果页回上传页 | 「返回」按钮 |
| 死代码 | `validateFile` / `del` 属于佣金/其他导入残留，本菜单不触发 | 明确不迁 |

## 国际化字段
| key | zh | en |
| --- | --- | --- |
| agent.ImportCustomAction | 外包催收记录导入 | Agent Collection Action Import |
| downloadTemplate | 下载模板 | download template |
| Attachment.FileSelect | 选择文件 | File Select |
| import | 导入 | Import |
| FileFormatError | 文件格式不符合，请重新下载模板文件！ | File format error ,please download  template file again! |
| PleaseWaiting | 请等待… | Please Waiting... |
| Back | 返回 | Back |

新前端使用中文 key + `en-US` translation（`wcs_frontend/src/locales/index.ts`）。菜单名采用新系统「外部催收行动导入」。

## 枚举迁移
| 旧枚举名 | 旧类型 | 新承接 | 调用位置 | 保留中文 label |
| --- | --- | --- | --- | --- |
| DefaultContactPerson | manual | `EnumLoader` + `ListEnum.xml`（本次补齐） | `CollectionActionImportService#importCollection` | 是（借款人/共同借款人/担保人/实际还款人） |
| DefaultContactType | manual | `EnumLoader` + `ListEnum.xml`（已有） | 同上 | 是 |

Excel 填中文 label，入库写枚举 id（与旧 `getEnumId` 一致）。

## 新实现入口

### 前端
- 路由入口: `wcs_frontend/src/pages/outsource/collection-action-import/index.tsx`
- Feature: `wcs_frontend/src/features/outsource/collection-action-import/`
  - `index.tsx` 页面
  - `api.ts` 下载/导入
  - `types.ts` 结果契约
- i18n: `wcs_frontend/src/locales/index.ts`

### 后端
- 包: `wcs_backend/wcs_web/.../outsource/collectionactionimport/`
  - `CollectionActionImportController`
  - `CollectionActionImportService`
  - `CollectionActionImportResultDto`
- 复用 JPA:
  - `CustCollection` / `CustCollectionRepository`（`SEQ_CUST_COLLECTION.nextval`）
  - `CollectionCode` / `CollectionCodeRepository`
  - `ContractSum` / `ContractSumRepository#findFirstByContractNo`（本次新增）
- 模板资源: `wcs_backend/wcs_web/src/main/resources/resource/importTemplate/outsourcingCollectionReport.xls`
- 单元测试: `CollectionActionImportServiceTest`

### API
- `GET /outsource/collection-action-import/template`
- `POST /outsource/collection-action-import/import`（multipart `file`）

## 数据库与数据访问
- 写入表: `BD_CUST_COLLECTION`
- 校验读: `CT_COLLECTION_CODE`（按 `COLLECTION_CODE_NAME`）、`CM_CONTRACT_SUM`（按 `CONTRACT_NO`）
- 数据访问: JPA Repository；导入解析在 Service 内用 Apache POI（对齐旧 Handler，非散落 CRUD SQL）
- Excel 列（从 0）: 合同号、行动代码、行动备注、承诺金额、承诺日期、行动日期、联系人、联系方式、约会时间、催收员、备注
- 行为对齐旧逻辑:
  - 第 3 列行动备注解析但不落库；`COLLECTION_COMMENT` 取第 11 列备注
  - 行动代码不存在或合同不存在 → 合同号记入失败清单
  - 行动日期或催收员为空 → 合同号记入失败清单
  - 行解析异常 → 「第N条催收行动记录数据有误…」
  - 全部成功 →「导入成功！」；有失败 →「以下合同号行动记录导入失败…」+ 合同号

## 注释状态
- 后端 Controller / Service / DTO、前端页面与 api 均已补中文职责注释
- 关键分支（空合同号、缺行动日期/催收员、备注列映射）有行内说明

## 问题与暂不迁
- 同 WebAction 的案件导出能力不在本菜单范围（case-export agent）
- JSP 内佣金相关死代码 `validateFile`/`del` 不迁
- 旧上传目录落盘逻辑改为直接内存解析 MultipartFile，不落临时附件目录

## 验证清单
- [x] 单元测试: `CollectionActionImportServiceTest`（空文件、扩展名、成功落库、失败合同号；隔离 classpath 跑通 4/4）
- [ ] 全量 `mvn -pl wcs_web -am test`：当前被同仓其他 outsource 未完成类（如 `AssignBatchService` 缺失）阻断，与本菜单无关
- [ ] 联调: 菜单进入 `/outsource/collection-action-import`
- [ ] 联调: 下载模板文件名 `outsourcingCollectionReport.xls`
- [ ] 联调: 合法 Excel 导入成功写入 `BD_CUST_COLLECTION`
- [ ] 联调: 错误行动代码/合同号返回失败合同号文案
- [ ] 联调: 非 xls/xlsx 前端拦截并提示格式错误
