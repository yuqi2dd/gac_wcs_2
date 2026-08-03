# 1000000120 外包公司信息管理 -> /outsource/agent-info

## 菜单信息
- MODEL_ID: `1000000120`
- 菜单名称: `外包公司信息管理`
- 旧 URL: `base/agent/agentList.jsp?objectName=AgentInfomation&objectEvent=Query`
- 新路由: `/outsource/agent-info`
- 菜单脚本 / 路由 / access: 已由 Parent 写入，本任务未改共享文件

## 旧系统入口与事件
- 入口 JSP:
  - `WCS/war/base/agent/agentList.jsp`
  - `WCS/war/base/agent/agentnew.jsp`
  - `WCS/war/base/agent/agentupdate.jsp`
  - `WCS/war/base/agent/agentview.jsp`
  - `WCS/war/base/agent/field_inputor.inc`
  - `WCS/war/base/agent/field_updator.inc`
- objectName: `AgentInfomation`
- objectEvent:
  - `Query`（自定义列表 SQL + 条件 + 白名单排序）
  - `PreAdd` / `Add`
  - `PreUpdate` / `Update`
  - `ViewDetail`
  - `Remove`
  - `IsAgentPositionAvai`（Ajax 岗位唯一性）
  - `ExportAgentList`（xls 导出）
- 旧 WebAction: `WCS/src/net/atos/wcs/agent/AgentInfomationWebAction.java`（继承 `CodeTableWebAction`）

## JSP 功能盘点与迁移映射
| 旧功能 | 新实现 |
| --- | --- |
| 查询：名称模糊、终止日期区间、外包类型、合作状态、是否关键外包 | `POST /outsource/agent-info/query` |
| 一级排序字段 + ASC/DESC（旧 AGENT_NAME 用 nlssort） | query 白名单排序；名称排序改为 JPA 属性排序（见问题记录） |
| 列表列：名称/简称/关键外包/类型/合作状态/区域/省份/城市/电话/联系人/备注 | ProTable 同列 |
| New / View / Edit / Delete | 弹窗新增编辑 + 详情 Modal + 删除确认 |
| 岗位唯一性 Ajax | `GET /outsource/agent-info/check-position`（前后端均校验） |
| 合同日期与合作状态校验 | Modal + Service 双重校验 |
| 导出全部列表 xls | `POST /outsource/agent-info/export` |

## 国际化字段
| key | zh | en |
| --- | --- | --- |
| AgentInfomation | 委外机构信息 | Agent Information |
| AgentId | 外包公司ID | Agent ID |
| AgentName | 外包公司名称 | Agent Name |
| shortName | 简称 | Abbreviation |
| isKey | 是否关键外包 | （en 缺失，见问题记录） |
| AgentType | 外包类型 | Outsourcing Type |
| agentPosition | 外包岗位 | Agent Position |
| partnerShip | 合作状态 | Partner Ship |
| partnerStartDate | 合作起始日期 | contract start date |
| partnerEndDate | 合作终止日期 | contract end date |
| CityRegion | 区域 | Region |
| CaseSum.stateNme | 省份 | （沿用旧 key） |
| cityName | 城市 | City Name |
| ContactPhone | 联系电话 | Phone |
| contactPerson | 联系人 | Contact |
| director | 负责人 | Responsible Person |
| directorPhone | 负责人电话 | Responsible Person Phone |
| currentPartner | 目前AFC合作伙伴 | AFC Current partner |
| advantageRegional | 优势区域 | Advantage Region |
| skilled | 擅长 | Skilled |
| isIntroducer | 是否有其他AFC推荐 | Flag of other AFC Introduce |
| evaluate | 其他AFC评价 | AFC Evaluate |
| memo | 备注 | （沿用） |
| exportAgentList | 导出外包公司管理报表 | export agent list |
| firstOrderField | 一级排序 | （沿用） |
| ASC / DESC | 升序 / 倒序 | （沿用） |
| isDelete | 确定要删除此数据？ | （沿用） |

前端页面文案按中文落地；中英含义已在本日志保留。

## 枚举迁移
| 旧枚举名 | 类型 | 新承接 | 调用位置 |
| --- | --- | --- | --- |
| agentType | manual | `EnumLoader` + `ListEnum.xml` | `AgentInfoService.options` |
| partnerShipStatus | manual | 同上 | 同上 |
| YesOrNo | manual | 已有定义复用 | 同上 |
| agentPosition | sql（`SM_POSITION.is_outsource='Y'`） | 按需拷贝到新 ListEnum | `options` / `loadPositionNameMap` |
| AgentInfomationList | spring 配置提及但旧 ListEnum 无定义 | 未迁移（旧 Query 已绕过通用列表枚举） | - |

`id` → `value`，`value` → `label`；ResourceManual 不适用本菜单。

## 新实现入口

### 前端
- 路由页: `wcs_frontend/src/pages/outsource/agent-info/index.tsx`（re-export）
- Feature: `wcs_frontend/src/features/outsource/agent-info/`
  - `index.tsx` / `api.ts` / `types.ts`
  - `components/AgentInfoModal.tsx`
- 权限: `canViewAgentInfo` / `canManageAgentInfo`（Parent 已配置）

### 后端
- `wcs_backend/wcs_web/.../outsource/agentinfo/`
  - `AgentInfoController`
  - `AgentInfoService`
  - `dto/AgentInfoDtos`
- JPA: 扩展已有 `wcs_base/.../agentrate/AgentInfo` 与 `AgentInfoRepository`（同表 `BD_AGENT_INFOMATION`，避免双实体）
- 测试:
  - `AgentInfoServiceTest`
  - `AgentInfoControllerTest`

## API 列表
- `POST /outsource/agent-info/query`
- `GET /outsource/agent-info/options?agentId=`
- `GET /outsource/agent-info/detail/{agentId}`
- `GET /outsource/agent-info/check-position?positionId=&agentId=`
- `POST /outsource/agent-info/create`
- `PUT /outsource/agent-info/update/{agentId}`
- `DELETE /outsource/agent-info/delete/{agentId}`
- `POST /outsource/agent-info/export`

## 数据库与数据访问
- 主表: `BD_AGENT_INFOMATION`
- 关联: `SM_POSITION`（通过 `agentPosition` sql 枚举）
- 决策:
  - 列表/CRUD 使用 JPA Repository + Specification
  - 终止日期区间在参数侧解析为 Date，避免 `to_char` 列函数
  - 导出使用 Apache POI `HSSFWorkbook`（对齐旧 xls）

## 注释状态
- 后端类/public 方法、前端页面与 Modal 关键校验已补中文注释

## 问题与差异
1. 旧列表对 `AGENT_NAME` 使用 Oracle `nlssort(...PINYIN...)`；新实现改为 JPA 属性排序，配置表规模可接受。
2. `isKey` 英文 properties 缺失，日志已登记；前端展示中文。
3. 旧导出遍历 `HashMap` 列序不稳定；新导出按固定列顺序写出。
4. 旧 spring `enumName=AgentInfomationList` 在旧 ListEnum 中不存在，新系统不依赖该名。

## 验证清单
- [~] 后端单测：
  - 主代码与本菜单测试类已通过隔离 `javac` 编译。
  - `AgentInfoServiceTest` 曾在可编译窗口执行：6 用例中 5 通过；`createRejectsInvalidPartnerShipDuringContract` 因多余 stubbing 失败，已去掉多余 stub。
  - 后续因并行菜单改动导致 `wcs_web` 全局 `testCompile`/`surefire` 不稳定（其他测试/类缺失），未能稳定复跑全套；待仓库可完整编译后补跑 `AgentInfoServiceTest,AgentInfoControllerTest`。
- [ ] 前端联调：菜单进入 `/outsource/agent-info`，查询/新增/编辑/删除/导出/岗位冲突提示
- [x] 旧 JSP 可见功能已映射或记入差异
