# 5000000200 佣金计算基数设定 -> /outsource/commission-rate

## 菜单信息
- MODEL_ID: `5000000200`
- 菜单名称: `佣金计算基数设定`
- 旧 URL: `collection/agentcommission/commissionRateList.jsp?objectName=CommissionRate&objectEvent=Query`
- 新路由: `/outsource/commission-rate`
- 菜单脚本: `db_script/init_sm_model_new_menu.sql`（共享文件已配置，本次未改）
- 前端路由/权限共享文件：`routes.ts` / `access.ts` / `legacy-api.ts`（已配置，本次未改）

## 旧系统入口与事件
- 入口 JSP:
  - `WCS/war/collection/agentcommission/commissionRateList.jsp`
  - `WCS/war/collection/agentcommission/commissionRateInfonew.jsp`
  - `WCS/war/collection/agentcommission/commissionRateInfoupdate.jsp`
  - `WCS/war/collection/agentcommission/commissionRateImpResult.jsp`
- objectName: `CommissionRate`
- objectEvent / WebAction:
  - `Query` → `actQuery`
  - `PreAdd` → `actPreAdd`
  - `Add` → `actAdd`
  - `PreUpdate` → `actPreUpdate`
  - `Update` → `actUpdate`
  - `Delete` → `actDelete`
  - `DownloadTemp` → `actDownloadTemp`
  - `ImportTemp` → `actImportTemp`
- 旧 WebAction: `WCS/src/net/atos/wcs/agentcommission/web/CommissionRateWebAction.java`
- 旧 Handler: `WCS/src/net/atos/wcs/agentcommission/service/CommissionRateHandler.java`

## JSP 功能盘点与迁移映射
- 列表筛选：
  - 外包公司（`agentId`）、外包类型（`placType`：A/C/O）
  - 新接口 `GET /outsource/commission-rate/query`
- 列表列：
  - 外包公司名称、外包类型文案、逾期天数区间、收回天数区间、外包费率%
  - 行内编辑 / 删除（删除二次确认）
- 新增：
  - 字段：外包公司、外包类型（默认 C）、逾期 min/max、收回 min/max、费率
  - 前端数字校验；新接口 `GET .../preadd` + `POST .../add`
- 编辑：
  - 回填全部字段；新接口 `GET .../view` + `POST .../update`
- 删除：
  - `POST .../delete`
- Excel 下载模板：
  - 旧逻辑导出当前全量数据；无数据时新实现仍输出表头，便于空白导入
  - `GET .../template` → `CommissionRate.xls`
- Excel 导入：
  - 校验公司名称/代码、外包类型名称/编码、天数区间、费率 0~100
  - 成功：归档到 `PM_COMMISSION_RATE_HIS` → 清空现表 → 批量写入
  - `POST .../import`（multipart）
  - 导入结果消息展示在弹窗中

## 国际化字段
| key | zh | en |
| --- | --- | --- |
| commissionRate | 服务费计算基数设定 | Commission Rate Manager |
| Agent | 外包公司 | Agent（旧 en 未单独核对，前端用「外包公司」） |
| AgentType | 外包类型 | Outsourcing Type |
| CommissionRate.overdue | 委托当天的逾期天数范围 | Commissioned overdue days |
| CommissionRate.reposs | 收回款项/控制车辆的天数 | Repossess days |
| AgentRate | 外包费率 | Agent Rate |
| Query / Edit / delete / Save / Back / import / downloadTemplate | 查询/编辑/删除/保存/返回/导入/下载模板 | Query/Edit/delete/Save/Back/Import/downloadTemplate |
| MustIsDigit / MustOverZero | 必须为数字 / 必须大于0！ | Must be digit / Must over zero |
| Attachment.FileSelect / FileFormatError / Operation_Success / errmsg / isDelete / PleaseWaiting | 选择文件 / 文件格式不符合… / 操作成功！ / 错误原因 / 确认删除… / 请等待… | （沿用旧 en） |

前端采用 `t('中文文案')` 作为 i18n key，保留中英含义。

## 枚举 / 字典
| 旧枚举名 | 旧类型 | 新承接 | 调用位置 | 中文 label |
| --- | --- | --- | --- | --- |
| agentList | sql | `EnumLoader` + `ListEnum.xml` 已有同名定义 | `CommissionRateService.preAdd/query/view/import/download` | 是（库表 AGENT_NAME） |
| outTypeList | ResourceManual | `EnumLoader` + `ListEnum.xml` 已有同名定义 | `CommissionRateService.preAdd` 及 placType 文案映射 | 是（XML 中文） |

## 新实现入口

### 前端
- 路由薄包装: `wcs_frontend/src/pages/outsource/commission-rate/index.tsx`
- 页面目录: `wcs_frontend/src/features/outsource/commission-rate/`
- 主要文件:
  - `index.tsx`
  - `api.ts`
  - `types.ts`
  - `components/CommissionRateModal.tsx`
  - `components/CommissionRateImportModal.tsx`
- 权限: `canViewCommissionRate` / `canManageCommissionRate`（共享 access 已配置）

### 后端
- 包目录: `wcs_backend/wcs_web/src/main/java/com/worldline/wcs/web/outsource/commissionrate/`
- 主要类:
  - `CommissionRateController`
  - `CommissionRateService`
  - `CommissionRateDtos`
- JPA:
  - `wcs_backend/wcs_base/.../agentcommission/CommissionRate.java`
  - `CommissionRateRepository.java`
- 测试: `CommissionRateServiceTest`

## 数据库与数据访问
- 主表: `PM_COMMISSION_RATE`
- 历史表: `PM_COMMISSION_RATE_HIS`（导入归档，无独立 JPA；列不含 `agent_id`，与旧 SQL 一致）
- 关联: `BD_AGENT_INFOMATION`（经 `agentList` 枚举取名称）
- 数据访问决策:
  - 列表/CRUD：JPA Repository + Specification
  - 导入归档：`JdbcTemplate` insert-select（历史表无实体、批量归档）
  - Excel：Apache POI 动态生成/解析

## 注释状态
- Controller / Service / DTO / Entity / Repository / 前端页面与组件均已补充中文职责注释
- 导入全量替换、Excel 名称校验等关键分支已有行内说明

## 问题与决策
1. 旧 `parseFile` 校验收回天数时误用逾期 min/max；新实现按业务语义改为校验 reposs 区间，并在日志记录。
2. 旧导出在无数据时生成空 workbook；新实现无数据仍写表头，保证「下载模板」可用。
3. 共享路由/菜单 SQL 已存在，按任务约束未修改。

## 验证清单
- [x] 后端主代码编译：`mvn -pl wcs_web -am compile`（需临时排除无关残缺文件 `AssignBatchController`；本菜单类已生成 `CommissionRateService.class`）
- [ ] 后端单测：`CommissionRateServiceTest` 已编写；仓库内其他 outsource 测试/类残缺导致 surefire 发现失败，待工作区恢复后执行
- [x] 前端：`biome check src/features/outsource/commission-rate` 通过；`tsc` 对本 feature 无报错
- [ ] 前端联调：列表筛选、新增、编辑、删除、下载模板、导入成功/失败提示
- [ ] 旧 JSP 功能对照：CRUD + DownloadTemp/ImportTemp 全覆盖
