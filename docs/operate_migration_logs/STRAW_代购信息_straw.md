# STRAW 代购信息

## Operate 信息

- `OPERATE_CODE`: `STRAW`
- 中文名称: `代购信息`
- 英文名称: `Straw Buyer`
- 宿主菜单: `0000000201` 任务处理（详情工作台功能操作）
- `BUTTON_ICON`: `cust_info.png`
- `DISPLAY_FLAG`: `0`

## 可见性

- 配置表: `CT_CASE_OPERATE` / `CT_CASE_OPERATE_LINK`
- 链接类型: `T`（任务详情）
- 运行时由详情接口 `operations[]` 返回，前端在功能操作抽屉中按 `operateCode=STRAW` 分发

## 旧系统分发

- 宿主: `WCS/war/base/task/taskview.jsp` → `invokeBar` / `openWin`
- JS: `WCS/war/ui/scripts/taskview.js`

```text
STRAW → showDialog(700×350) → collection/cases/actions/StrawBuyerInfoMaintain.jsp
  ?objectName=StrawBuyerInfo&objectEvent=PreUpdate + params
```

- 旧 WebAction: `WCS/css_src/workbench/apps/css/functions/cases/web/StrawBuyerInfoWebAction.java`
- 旧事件映射
  - `PreUpdate`：按 `caseId` 装载代购信息
  - `Update`：保存 `BD_STRAW_BUYER` 并同步 `CM_CASE_SUM.STRAWBUYER_FLAG`

## JSP 功能盘点（关键字段）

- `hasStrawbuyer`：代购标识（`T/F`）
- 代购人明细：姓名、证件号、联系电话、居住地址、工作地址、单位地址
- 交互规则：
  - `hasStrawbuyer=F`：前端禁用并清空全部明细字段
  - `hasStrawbuyer=T`：允许编辑明细字段
- 校验规则（旧页）：
  - 证件号、联系电话不可输入全角字符
  - 姓名/证件号/电话 `max=50`，地址 `max=100`
- 保存成功后：`parent.closeDialog()` + `parent.handleReturn("Refresh")`

## 旧 → 新映射

| 旧 objectEvent | 新 API |
|---|---|
| `PreUpdate` | `GET /case-manager/collection-tasks/{taskId}/straw-options` |
| `Update` | `POST /case-manager/collection-tasks/{taskId}/straw` |

## 新前端

- 分发: `wcs_frontend/src/features/case-manager/collection-tasks/TaskOperationDrawer.tsx`
  - `MIGRATED_OPERATE_CODES` 新增 `STRAW`
  - 新增 `StrawDrawer` 分支
- 抽屉: `wcs_frontend/src/features/operate-button/straw/index.tsx`
- API/类型:
  - `wcs_frontend/src/features/operate-button/straw/api.ts`
  - `wcs_frontend/src/features/operate-button/straw/types.ts`
- 保存成功回调：
  - 返回 `refreshScope=detail`
  - 抽屉关闭后刷新详情（不触发 `next-task`）

## 新后端

- Controller: `wcs_backend/wcs_web/src/main/java/com/worldline/wcs/web/casemanager/straw/controller/StrawController.java`
  - `GET /{taskId}/straw-options`
  - `POST /{taskId}/straw`
- Service: `wcs_backend/wcs_web/src/main/java/com/worldline/wcs/web/casemanager/straw/service/StrawService.java`
- DTO:
  - `StrawOptionsResponse`
  - `StrawRequest`
  - `StrawSubmitResponse`

## 数据库与副作用（已实现）

- 主保存表：`BD_STRAW_BUYER`
  - 按 `caseId` 查找记录，执行 upsert（无记录插入，有记录更新）
- 同步表：`CM_CASE_SUM`
  - 同步 `STRAWBUYER_FLAG` 为 `T/F`
- 不涉及：
  - `BD_CASE_FLAG.STRAW_BUYER_ON/STRAW_BUYER`（该字段属于 `FLAG` 标识维护）

## 关键规则说明

- `hasStrawbuyer` 仅允许 `T/F`
- `hasStrawbuyer=F` 时，服务端保存时清空明细字段（与旧前端行为对齐）
- 服务端增加防御校验：
  - 证件号/联系电话拒绝全角字符
  - 长度按实体列上限保护（避免 Oracle 列超长）

## 注释状态

- 前端抽屉、后端 Controller/Service 已补中文职责注释
- 关键分支（`F` 清空策略、实体列长保护）已补中文说明

## 验证清单

- 前端
  - `TaskOperationDrawer` 可识别并打开 `STRAW` 抽屉
  - `T/F` 联动、校验与保存成功提示正常
- 后端
  - 新增 `StrawControllerTest` 覆盖 options/save 接口响应
  - 新增 `StrawServiceTest` 覆盖默认值、`F` 清空、非法标识与全角校验
  - 当前仓库存在既有编译问题，模块级 `mvn test` 无法仅验证本改动（见菜单日志“残余风险”）

## 关联文档

- 菜单宿主: `docs/menu_migration_logs/0000000201_任务处理_default-case-manager-collection-tasks.md`
- 参考清单: `docs/skills/wcs-operate-migration/references/old_operate.md`
