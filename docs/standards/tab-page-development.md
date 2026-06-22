# WCS 任务详情 Tab 页开发规范

本规范约束 `wcs_frontend/src/features/tab-page/**` 与 `wcs_backend/wcs_web/.../tabpage/**` 的实现方式。复杂可编辑 Tab 以 **infoRepair** 为参考模板。

## 必读

1. `docs/skills/wcs-tab-page-migration/SKILL.md`
2. 本规范
3. 目标 Tab 的 `docs/tab_page_migration_logs/{tab_page_code}_{slug}.md`
4. `wcs_frontend/docs/frontend-development-standards.md`（前端细节）
5. `wcs_backend/docs/standards/rest-api.md`、`security-logging-exception.md`（后端细节）

## 前端目录结构

简单只读 Tab 可维持 `index.tsx + api.ts + types.ts` 三文件。

复杂可编辑 Tab（含 CRUD、多区块、弹窗）推荐：

```text
src/features/tab-page/<tabSlug>/
  index.tsx                 # Empty（缺参）+ Skeleton（首屏）+ 组装 Panel / Modals
  use<Tab>Tab.ts            # 状态、API、弹窗开关与提交
  <Tab>Panel.tsx            # 主视图：只读区、表格、查询区
  components/               # RecordFormModal、FeedbackModal、RecordTableSection 等
  api.ts
  types.ts
  constants.ts              # 枚举 code → i18n key（中文作 key）
  use<Tab>Labels.ts         # hook：t() 生成 label 映射与 Select options
```

注册：`src/features/tab-page/registry.tsx` 中 `tabPageCode -> 组件`。

### 前端硬规则

- 入口 `index.tsx` 保持薄；业务逻辑进 Hook，视图进 Panel / Modal。
- 复用 `src/features/tab-page/styles.ts`（`useTabPageStyles`）的 `sectionHeader`、`sectionActions`、`root` / `rootDense`。
- 枚举展示：`constants.ts` 只存 code→key，`use<Tab>Labels` 内 `useMemo` + `t()` 生成 options；禁止在 `constants.ts` 硬编码最终展示中文。
- 英文翻译写入 `src/locales/index.ts`（中文 key → 英文 value）。
- 弹窗提交成功后调用完整 `closeXxxModal()`，清理 `editingRecord`、`feedbackDetail` 等状态；异步加载弹窗数据时使用 `loading` + `Spin`。
- 表格审计字段分列展示：`操作用户`（`updateUser`）、`操作时间`（`updateTime`），与反馈历史表一致。
- 小型 render 辅助（如 `formatLabel`）放在 `Panel` / `Modal` 文件内即可，**不**为单 Tab 单独建 `utils.ts`。
- Tab API 从任务详情 DTO 取真实入参（常见 `caseId`、`contractNo`）；不要假设所有 Tab 都有 `taskId`。
- SME / 多合同 Tab：读写在 Payload 中带 `contractNo`，与后端 `resolveContractNo` 对齐。

### 参考实现

- 复杂可编辑：`src/features/tab-page/infoRepair/`
- 只读单文件：`src/features/tab-page/caseInfo/`

## 后端目录结构

```text
wcs_web/.../tabpage/<tabSlug>/
  <Tab>TabController.java
  <Tab>TabService.java
  <Tab>TabDto.java              # record + 嵌套 record 分区
  <Tab>TabRequests.java         # final 容器类 + 写请求 record
```

JPA 实体与 Repository 放 `wcs_base/.../jpa/`，按业务域分子包。

### 后端硬规则

- Controller 只做 HTTP 入参与 `ApiResponse` 包装；**不写**业务逻辑。
- 写操作用户：Service 内 `CurrentRequestContextService.currentUserId()`；Tab Controller **不传** `X-User-Id`（与 CollectionHistory、infoRepair 一致）。
- 校验、领域、实体缺失错误码使用 **模块前缀**，例如 `INFO_REPAIR_BAD_REQUEST`、`INFO_REPAIR_CASE_NOT_FOUND`；避免通用 `VALIDATION_ERROR`、`CASE_NOT_FOUND`。
- 写操作常见流程：`validate*Request` → `apply*`（含 `isNew`）→ `repository.save` → `return detail(...)` 刷新全页。
- Entity → DTO 映射留在 Service 内 private 方法；record DTO 存在字段改名（如 `bussinessName`→`businessName`）、日期格式化时，不用 `BeanUtils.copyProperties`。
- 工具类优先用 `wcs_base` 的 `WcsValidation`、`WcsStrings`、`WcsIds`、`WcsDates`。
- 反馈类接口校验 `feedbackType` 等领域枚举（如 `P|A|O`）。

### API 路径

任务详情 Tab 统一前缀：

```text
/case-manager/tabs/<tab-slug>/...
```

示例见 `InfoRepairTabController`（detail、分资源 CRUD、regions、feedback 等）。

### 参考实现

- `com.worldline.wcs.web.tabpage.inforepair.*`
- 单测：`InfoRepairTabServiceTest`

## 数据访问

按 `docs/standards/backend-data-access.md` 选型：

- 单表 CRUD → JPA Repository
- 旧系统复杂联表、Oracle 特有 SQL → `NamedParameterJdbcTemplate`
- 选定后写入 Tab 迁移日志，避免 JPA 与 JDBC 双轨维护同一查询

## 迁移与验证

- Tab 路由 SQL：`db_script/update_tab_page.sql` → `CT_TAB_PAGE_NEW.TAB_PAGE_URL`
- 迁移日志：`docs/tab_page_migration_logs/tab_<code>_<slug>.md`
- 后端：`mvn -pl wcs_web -am compile`；目标 Service 单测（JDK 21）
- 前端：`npx biome check src/features/tab-page/<tabSlug>`；枚举中英文切换冒烟

## 复制清单（新 Tab 自检）

| 项 | 前端 | 后端 |
|----|------|------|
| 目录分层 | index / hook / panel / components | Controller / Service / Dto / Requests |
| 样式 | `tab-page/styles.ts` | — |
| i18n | constants + useLabels + locales | 异常 message 中文 |
| 写用户 | — | CurrentRequestContextService |
| 错误码 | 展示后端 message | `<MODULE>_*` 前缀 |
| 单测 | Biome | Service 核心路径 |
