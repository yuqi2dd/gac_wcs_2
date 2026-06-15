# 2012010617 外包公司费率管理 -> /default/biz-parameters/agent-rate

## 菜单信息
- MODEL_ID: `2012010617`
- MODEL_TYPE_ID: `20000030`
- 菜单名称: `外包公司费率管理`
- 旧 URL: `base/agentrate/agentratelist.jsp?objectName=AgentRate&objectEvent=Query`
- 新路由: `/default/biz-parameters/agent-rate`
- 菜单脚本: `db_script/init_sm_model_new_menu.sql`

## 旧系统入口与事件
- 入口 JSP:
  - `WCS/war/base/agentrate/agentratelist.jsp`
  - `WCS/war/base/agentrate/agentratenew.jsp`
  - `WCS/war/base/agentrate/agentrateupdate.jsp`
  - `WCS/war/base/agentrate/agentrateview.jsp`
- objectName: `AgentRate`
- objectEvent:
  - `Query`
  - `View`
  - `PreAdd`
  - `Add`
  - `PreUpdate`
  - `Update`
  - `Delete`
- 旧 WebAction: `WCS/src/net/atos/wcs/agent/rate/web/AgentRateWebAction.java`

## JSP 功能盘点与迁移映射
- 列表:
  - 展示外包公司 ID/名称和一手到八手费率
  - 新接口 `GET /wcs/agentrate/query`
- 查看:
  - 行内查看费率明细
  - 新接口 `GET /wcs/agentrate/view?agentId=...`
- 新增:
  - 仅可选择未配置费率的外包公司
  - 维护一手到八手费率
  - 新接口 `GET /wcs/agentrate/preadd` + `POST /wcs/agentrate/add`
- 编辑:
  - 外包公司只读，允许更新一手到八手费率
  - 新接口 `POST /wcs/agentrate/update`
- 删除:
  - 列表行删除，保留确认提示
  - 新接口 `POST /wcs/agentrate/delete`

## 新实现入口

### 前端
- 路由注册:
  - `wcs_frontend/src/app/pages/biz-parameters/biz-parameters-routing.ts`
  - `wcs_frontend/src/app/pages/biz-parameters/agent-rate/agent-rate-routing.ts`
- 页面目录:
  - `wcs_frontend/src/app/pages/biz-parameters/agent-rate/`
- 主要文件:
  - `agent-rate.component.ts`
  - `agent-rate.component.html`
  - `agent-rate.component.less`
  - `agent-rate.service.ts`
  - `agent-rate-form.config.ts`

### 后端
- 包目录:
  - `wcs_backend/wcs_web/src/main/java/com/worldline/wcs/web/bizparameters/agentrate/`
- 主要类:
  - `AgentRateController`
  - `AgentRateService`
  - `AgentRateRepository`
  - `AgentInfoRepository`
  - `AgentRate`
  - `AgentInfo`
  - `AgentRateDtos`
- 兼容回退:
  - `HomeService.mapMenuUrl` 新增旧 JSP 到新路由映射

## 数据库与数据访问
- 主表: `PM_AGENT_RATE`
- 主键字段: `AGENT_ID`
- 费率字段:
  - `RATE_FIRST`
  - `RATE_SECOND`
  - `RATE_THIRD`
  - `RATE_FOUR`
  - `RATE_FIVE`
  - `RATE_SIX`
  - `RATE_SEVEN`
  - `RATE_EIGHT`
- 关联表: `BD_AGENT_INFOMATION`（读取 `AGENT_NAME`）
- 数据访问决策:
  - 主体 CRUD 使用 JPA Repository
  - `preadd` 使用 JPQL `not exists` 查询未配置费率公司

## 国际化
- 旧 key 对照:
  - `AgentRate` -> 外包费率 -> agent rate
  - `AgentId` -> 外包公司ID -> Agent ID
  - `AgentName` -> 外包公司名称 -> Agent Name
  - `rateFirst`~`rateEight` -> 一手费率~八手费率 -> first hand rate~eighth hand rate
- 新增前端 i18n key:
  - `外包公司费率管理`
  - `新增外包公司费率`
  - `编辑外包公司费率`
  - `查看外包公司费率`
  - `外包公司ID`
  - `一手费率`~`八手费率`

## 迁移问题与决策
- 旧系统 `AgentRatenew.xml` 元数据与实际 JSP/实体结构不一致，本次迁移以 JSP + `AgentRateWebAction` + `AgentRate.hbm.xml` 为准。
- 旧系统删除确认与新增按钮存在硬编码英文，新系统统一走 i18n。
- 本菜单仅迁移费率配置 CRUD，不包含费率审批流能力。

## 验证清单
- [ ] 菜单 SQL 存在 `2012010617 -> /default/biz-parameters/agent-rate`
- [ ] 首页菜单返回包含 `2012010617`
- [ ] 菜单点击可进入新路由
- [ ] 列表展示外包公司和一手到八手费率
- [ ] 新增仅可选未配置费率的外包公司
- [ ] 查看/编辑流程可回显完整费率
- [ ] 删除生效且有确认提示
- [ ] 后端测试通过（Service/Controller/HomeService 映射）
- [ ] 前端构建通过
