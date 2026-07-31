# LETTER 信函

## Operate 信息

- `OPERATE_CODE`: `LETTER`
- 中文名称: `信函`
- 英文名称: `Letter`
- 宿主菜单: `0000000201` 任务处理（详情工作台功能操作）
- Icon: `cust_info.png`（旧）

## 可见性

- 配置表: `CT_CASE_OPERATE` / `CT_CASE_OPERATE_LINK`
- 链接类型: `T`（任务详情）
- 按案型 / 队列 / 岗位 / SME 标识过滤后出现在 detail `operations[]`

## 旧系统分发

- 宿主: `WCS/war/base/task/taskview.jsp` → `operateList` → `invokeBar` / `openWin`
- JS: `WCS/war/ui/scripts/taskview.js`

```text
LETTER → showDialog → collection/cases/actions/Letter.jsp
  ?objectName=CCLetter&objectEvent=PreSendLetter + params
```

- 弹窗 JSP: `WCS/war/collection/cases/actions/Letter.jsp`
- WebAction: `WCS/src/net/atos/wcs/letter/web/CCLetterWebAction.java`
- Service: `WCS/src/net/atos/wcs/letter/service/CCLetterService.java`
- objectEvent 映射
  - `PreSendLetter` → 信函模板列表 + 合同通讯地址
  - `SendLetter` → 组装参数 → `exportLetterDoc`（写 `CM_LETTER_CONTENT` + Word 落盘）
- 运行参数: `taskId`, `caseId`, `contractNo` 等

## JSP 功能盘点

- 模板 Select：`TM_FORMAT_TEMPLATE` 且 `template_type=1002`
- 地址 Radio：`CONTRACT_BP` × `BP_ADDRESS`（`address_type_cde=00001`），角色借款人/共借/担保
- 无正文预览；提交后生成 `.docx`
- 输出路径：`LETTER_PATH\{yyyyMMdd}\{templateName}\{contract}_{templateId}_{ts}_{name}_{random}.docx`

## 旧 → 新映射

| 旧 objectEvent | 新 API |
|---|---|
| `PreSendLetter` | `GET /case-manager/collection-tasks/{taskId}/letter-options` |
| `SendLetter` / `exportLetterDoc` | `POST /case-manager/collection-tasks/{taskId}/letter` |
| （新）下载 | `GET /case-manager/collection-tasks/{taskId}/letter/download?file=` |

## 新前端

- 分发: `TaskOperationDrawer.tsx`（`operateCode === 'LETTER'`）
- 抽屉: `wcs_frontend/src/features/operate-button/letter/index.tsx`
- API/类型: `operate-button/letter/api.ts`、`types.ts`
  - `getCollectionTaskLetterOptions`
  - `submitCollectionTaskLetter`
  - `downloadCollectionTaskLetter`
- 成功后自动触发下载，关闭功能操作抽屉并刷新详情

## 新后端

- Controller: `CollectionTaskController`
  - `GET /{taskId}/letter-options`
  - `POST /{taskId}/letter`
  - `GET /{taskId}/letter/download`
- Service: `CollectionLetterService`
- Word: `WordPlaceholderReplacer`（`<key>` 替换，覆盖跨 run；支持 Path / InputStream）
- 配置: `wcs.letter.output-path`（等价 LETTER_PATH；模板无配置目录）
- 模板加载: 对齐旧 Web `DocTemplateEntry` → `classpath:/docTemplate/{TEMPLATE_PATH}`
- 已迁入催收信函模板（来自旧 `WCS/config/resource/docTemplate`）:
  - `CollectionLetter Master_Template.docx`
  - `CollectionLetter Master_Borrower_Template.docx`
  - `CollectionLetter Master_Coborrower_Template.docx`
  - `CollectionLetter Master_Guarantor_Template.docx`
  - 位置: `wcs_backend/wcs_web/src/main/resources/docTemplate/`
- DTO: `CollectionLetterOptionsResponse` / `CollectionLetterRequest` / `CollectionLetterSendResponse` 等

## 数据库与访问方式

- `TM_FORMAT_TEMPLATE`：模板（JPA）
- `CASE_SUM_LETTER`：信函汇总（JPA）
- `CM_LETTER_CONTENT`：发送内容记录（JPA，`SEQ`=uuid.hex）
- `REPAYMENT_PLAN`：当月租金（JdbcTemplate）
- `CONTRACT_BP` / `BP_ADDRESS` / 地址码表：收件人（JdbcTemplate）
- `BP_INDIVIDUAL`：模板 `30D_0003` 性别覆盖（JdbcTemplate）

## Word 占位符

`DueDay`, `postalcode`, `address`, `borrower`, `gender`, `overduePeriod`, `ContractNumber`, `InstallmentAmt`, `date`, `OverdueAmt`, `FinancedAmount`(/10000), `Co.borrower`, `guarantor`

## 国际化

- `LETTER` -> 信函 -> Letter
- `lastsendletter_template` -> 信函模板
- `SelectTemplate` -> 请选择模板
- `custmaddr` -> 通讯地址
- 前端以中文 key `t('中文')` 为主

## 验证清单

- 详情有 `LETTER` 可打开抽屉
- 提交后 `CM_LETTER_CONTENT` 有记录；`output-path` 下生成 docx
- 前端可下载且占位已替换
- 下载路径穿越校验生效
- 关键类/方法/落盘与替换逻辑有中文注释

## 延期项

- 批处理 Jasper PDF 信函管线
- 带条码图片版 Word（`replaceTemplatePlaceHoldersWithPic`）

## 关联文档

- 菜单宿主: `docs/menu_migration_logs/0000000201_任务处理_default-case-manager-collection-tasks.md`
- 信函规则: `docs/menu_migration_logs/0000000705_信函规则_...`
- Skill 目录: `docs/skills/wcs-operate-migration/references/old_operate.md`
