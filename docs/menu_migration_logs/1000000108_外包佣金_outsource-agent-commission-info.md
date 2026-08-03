# 1000000108 外包佣金 -> /outsource/agent-commission-info

## 菜单信息
- MODEL_ID: `1000000108`
- MODEL_TYPE_ID: `20000072`
- 菜单名称: `外包佣金`
- MODEL_NAME_ENG: `Agent commission`
- MODEL_KEY: `PmAgentCommission`
- 旧 URL: `collection/agentcommissioninfo/agentcommissioninfolist.jsp?objectName=AgentCommissionInfo&objectEvent=Query`
- 新路由: `/outsource/agent-commission-info`
- 菜单脚本: `db_script/init_sm_model_new_menu.sql`（Parent 已配置，本任务未改）
- 前端路由 / access / legacy-api: Parent 已配置，本任务未改

## 旧系统入口与事件
- 入口 JSP:
  - `WCS/war/collection/agentcommissioninfo/agentcommissioninfolist.jsp`
- 直接关联 JSP: 无（标准 datalist_header / datalist_footer，无新增/编辑/详情页）
- objectName: `AgentCommissionInfo`
- objectEvent:
  - `Query`（菜单入口，`DaoWebAction.actQuery`）
  - `View`（`AgentCommissionInfoWebAction.actView` 存在，但菜单与列表页未引用）
- 旧 WebAction: `WCS/src/net/atos/wcs/agentcommissioninfo/web/AgentCommissionInfoWebAction.java`
- Spring Bean: `spring_web_ga.xml` → `entityName/metaName=PmAgentCommission`
- 元数据: `WCS/config/resource/MetaData/PmAgentCommissionnew.xml`

## JSP 功能盘点与迁移映射

| 旧功能 | 说明 | 新实现 |
| --- | --- | --- |
| 列表展示 | 列：外包公司名称（`agentId`+`agentList` 枚举）、结算佣金金额、结算佣金月份、回款金额 | `POST /agent-commission-info/query`，DTO 含 `agentName` |
| 搜索 | `sys_query_field`=`agentId`（按公司名 like 子查询）或 `commissionMonth`（like）；单条件 | ProTable 支持公司名称、结算月份，可同时过滤（AND，体验增强） |
| 分页 | datalist_footer + pager | ProTable pagination |
| 重置 | 搜索重置 | ProTable 重置 |
| 新增/编辑/删除/详情 | 列表页无按钮；无对应 JSP | 不迁移（只读菜单） |
| `actView` | 自定义 SQL join 全部佣金行，未挂到菜单入口 | 明确不迁；能力已由 query 覆盖 |

## 国际化字段
| key | zh | en | 备注 |
| --- | --- | --- | --- |
| `AgentCommission` | 外包服务费信息 | Agent Commission | 元数据 `showNameKey`；页面标题采用菜单名「外包佣金」 |
| `companyId` | 外包公司名称 | Agent Name | 列表列 |
| `settlementAmt` | 结算服务费金额 | Settlement Amount | 元数据 `showName` 为「结算佣金金额」，新前端采用元数据 showName |
| `settlementMonth` | 结算服务费月份 | Settlement Month | 元数据 `showName` 为「结算佣金月份」，新前端采用元数据 showName |
| `AMOUNT_COLLECTED` | 收回的金额 | Collected amount | 元数据 `showName` 为「回款金额」，新前端采用元数据 showName |

前端 i18n（`en-US/pages.ts`，中文作 key）:
- `外包佣金`
- `查询外包公司按月结算的佣金与回款金额。`
- `外包公司名称`（已有）
- `结算佣金金额` / `结算佣金月份` / `回款金额`
- `请输入外包公司名称` / `请输入结算佣金月份`

## 枚举 / 字典
| 旧枚举名 | 类型 | 新承接 | 调用位置 | 中文 label |
| --- | --- | --- | --- | --- |
| `agentList` | sql | `EnumLoader` + `ListEnum.xml` 已有同名定义 | 列表展示改为关联 `BD_AGENT_INFOMATION` 取 `AGENT_NAME`，不再单独调 `loadByName`；枚举定义保留供其他菜单复用 | 是（库表名称） |

## 新实现入口

### 前端
- 路由入口: `wcs_frontend/src/pages/outsource/agent-commission-info/index.tsx`
- 功能目录: `wcs_frontend/src/features/outsource/agent-commission-info/`
  - `index.tsx` 列表页
  - `api.ts`
  - `types.ts`
- i18n: `wcs_frontend/src/locales/en-US/pages.ts`

### 后端
- 包目录: `wcs_backend/wcs_web/src/main/java/com/worldline/wcs/web/outsource/agentcommissioninfo/`
  - `AgentCommissionInfoController`
  - `AgentCommissionInfoService`
  - `AgentCommissionInfoDtos`
- JPA:
  - `PmAgentCommission` / `PmAgentCommissionRepository`
  - 复用 `AgentInfo` / `AgentInfoRepository`
- 测试:
  - `AgentCommissionInfoServiceTest`
  - `AgentCommissionInfoControllerTest`

## API 列表
| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/agent-commission-info/query` | 分页查询；body: `page/size/agentName/commissionMonth` |

## 数据库与数据访问
- 主表: `PM_AGENT_COMMISSION`
- 关联表: `BD_AGENT_INFOMATION`（`AGENT_NAME`）
- 字段: `SEQ`, `AGENT_ID`, `COMMISSION`, `COMMISSION_MONTH`, `COLLECTION_AMT`, `STAT_DT`（元数据未 listable，页面不展示）
- 数据访问决策:
  - JPA Repository + Specification 分页
  - 公司名条件用 `AgentInfo` 子查询反查 `AGENT_ID`（对齐旧 HQL express）
  - 名称展示批量 `findAllById`，未使用 `JdbcTemplate`

## 注释状态
- 后端 Controller / Service / DTO / Entity / Repository 类与 public 方法已补中文注释
- 前端页面、api、types 已补中文注释
- 关键分支（名称子查询、名称缺失回退 ID）已有行内说明

## 问题与决策
1. objectName=`AgentCommissionInfo` 但 Bean/元数据实体为 `PmAgentCommission`；以 Bean + MetaData + 表 `PM_AGENT_COMMISSION` 为准。
2. 元数据 `showName` 与 `showNameKey` 文案不完全一致（佣金 vs 服务费）；新 UI 采用元数据 showName（佣金口径），并在本日志记录 key 对照。
3. `actView` 未挂菜单，不单独做接口。
4. 旧搜索为单字段；新页面允许名称与月份同时过滤（AND）。
5. 无 CRUD JSP/按钮，按只读查询迁移。

## 验证清单
- [x] 菜单 SQL 存在 `1000000108 -> /outsource/agent-commission-info`（Parent）
- [x] 前端路由 / access / legacy-api 已配置（Parent）
- [x] 列表列：公司名称、结算佣金金额、结算佣金月份、回款金额
- [x] 支持按公司名称、结算月份模糊查询与分页
- [x] 后端主代码编译通过（`mvn -pl wcs_web -am compile`，`agentcommissioninfo` 类已产出）
- [ ] 后端单测执行：仓库并行迁移导致其他模块 testCompile 失败，未能稳定跑通 Surefire；单测源码已就绪
- [ ] 前端构建（按需）
- [ ] 联调：菜单进入、空查、按名称、按月份、分页
