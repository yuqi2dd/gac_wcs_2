# 催收员坐席映射管理迁移日志

## 菜单信息

- MODEL_ID: `0100000003`
- MODEL_TYPE_ID: `20000030`
- 菜单名称: `催收员坐席映射管理`
- MODEL_NAME_ENG: `CS-Seat Mapping`
- MODEL_KEY: `UserAgent`
- 旧 WCS URL: `base/useragent/useragentlist.jsp?objectName=UserAgent&objectEvent=Query`
- 新路由: `/biz-parameters/user-agent`
- 菜单来源: `SM_MODEL_NEW`
- 菜单 SQL: `db_script/init_sm_model_new_menu.sql` 已补充 `0100000003 -> /biz-parameters/user-agent`（图标 `customer-service`）

## 旧系统入口与功能

- 入口 JSP:
  - `WCS/war/base/useragent/useragentlist.jsp`
  - `WCS/war/base/useragent/useragentnew.jsp`
  - `WCS/war/base/useragent/useragentupdate.jsp`
  - `WCS/war/base/useragent/useragentview.jsp`
- `objectName`: `UserAgent`
- WebAction: `workbench.functions.uaerAgent.web.UserAgentWebAction`（`spring_web.xml` bean `UserAgentWebAction`）
- Metadata: `WCS/config/resource/MetaData/UserAgentnew.xml`
- `objectEvent` 与旧 Action:
  - `Query` -> 父类 CodeTable 查询分页
  - `PreAdd` -> `UserAgentWebAction.actPreAdd`（未映射用户下拉）
  - `Add` -> `UserAgentWebAction.actAdd`（`userId` 唯一校验 `userAgentExists`，写审计字段）
  - `ViewDetail` -> 父类详情
  - `PreUpdate` -> 父类预更新
  - `Update` -> `UserAgentWebAction.actUpdate`
  - `Remove` -> `UserAgentWebAction.actRemove`
- 旧页面能力:
  - 列表展示 `userId`、`agentId`、`phoneNum`、`modifyUser`、`modifyDatetime`
  - 查询字段：`userId`、`agentId`、`phoneNum`（metadata queriable）
  - 支持 `查看`、`编辑`、`删除`、`新增`、`返回`
  - 新增页催收员下拉仅包含尚未映射用户；`agentId`/`phoneNum` 必填
  - 编辑页 `userId` 不可改；可改 `agentId`/`phoneNum`
  - 删除前 `confirm("Are you sure delete?")`

## 国际化字段

| key | zh | en |
|---|---|---|
| UserAgent | 催收员-坐席映射 | User& Seat Mapping |
| UserID | 用户ID | User ID |
| userAgentId | AD域用户名 | Seat User ID |
| userPhoneNum | 话机号码 | Phone Number（旧 en properties 缺失，新前端补齐） |
| updateUserId | 更新人 | Update User ID |
| updateDt | 更新时间 | Update Time |
| View / Edit / delete / Save / Back | 查看 / 编辑 / 删除 / 保存 / 返回 | View / Edit / Delete / Save / Back |

说明：metadata `userAgentId` 的 showName 为「坐席工号」，与 properties「AD域用户名」不一致，本轮按 properties 落地。

## 新系统实现

### 前端

- Feature: `wcs_frontend/src/features/biz-parameters/user-agent/`
  - `index.tsx`：`PageContainer` + `ProTable` + 查看 `Drawer`/`ProDescriptions`
  - `components/UserAgentModal.tsx`：`ModalForm` 新增/编辑
  - `api.ts` / `types.ts`
- 路由页: `wcs_frontend/src/pages/biz-parameters/user-agent/index.tsx`
- 路由: `config/routes.ts` → `/biz-parameters/user-agent`，`access: canViewUserAgents`
- 权限: `biz-parameters.user-agent.view|manage`（`access.ts`、`legacy-api.ts`、`mock.ts`）
- i18n: 中文作 key；英文写入 `src/locales/en-US/pages.ts`

### 后端

- Controller: `UserAgentController`（`/user-agent`）
- Service: `UserAgentService`
- DTO: `dto/UserAgent*.java`
- Entity/Repo: `com.worldline.wcs.base.jpa.legacycss.UserAgent` / `UserAgentRepository`
- API:
  - `GET /user-agent/query`
  - `GET /user-agent/preadd`
  - `POST /user-agent/add`
  - `GET /user-agent/preupdate`
  - `POST /user-agent/update`
  - `GET /user-agent/viewdetail`
  - `POST /user-agent/remove`

## 数据库与访问方式

- 目标表: `SM_USER_AGENT`
- 主键: `SEQ`（序列 `SEQUENCE_USER_AGENT`）
- 关键字段: `USER_ID`、`AGENT_ID`、`PHONE_NUM`、`UPDATE_USER_ID`、`UPDATE_DT`
- 数据访问: JPA Entity + Repository + Specification；未映射用户用 native query
- `phoneNum` 长度按库列 15（metadata 曾写 20）
- 动态字典 `userIdList`（sql）改为显式 `preadd` 接口，不迁 Java enum

## 注释状态

- 后端 Controller/Service/DTO/Entity/Repository 已补中文类注释与关键方法注释
- 前端页面、Modal、api、types 已补职责说明注释
- 新增查重、审计字段写入、未映射用户过滤等关键分支有说明

## 问题记录

- 旧 metadata 将 `modifyUser`/`modifyDatetime` 标为 updatable；新系统改为服务端自动写入，详情可见、表单不手填（对齐同类业务参数迁移）
- `userAgentId` metadata showName「坐席工号」与 i18n「AD域用户名」不一致，按 i18n 展示
- 旧 en properties 缺少 `userPhoneNum`，新前端补 `Phone Number`
- 删除确认文案由英文硬编码改为中英文 i18n

## 验证清单

- [ ] `/home` 返回菜单包含 `/biz-parameters/user-agent`
- [ ] 点击菜单进入催收员坐席映射管理页面
- [ ] 查询、重置、分页可用（用户ID / AD域用户名 / 话机号码）
- [ ] 查看 Drawer 展示全部字段，含更新人、更新时间
- [ ] 新增时下拉仅未映射用户；重复 userId 返回业务错误
- [ ] 编辑时 userId 只读；可改 AD域用户名与话机号码
- [ ] 删除确认后列表刷新；该用户重新出现在新增下拉
- [ ] 中英文切换后字段标签正常
- [ ] 类/方法/关键逻辑中文注释齐全
