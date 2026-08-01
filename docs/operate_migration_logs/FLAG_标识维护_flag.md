# FLAG 标识维护

## Operate 信息

- `OPERATE_CODE`: `FLAG`
- 中文名称: `标识维护`
- 英文名称: `Flag`
- 宿主菜单: `0000000201` 任务处理（详情工作台功能操作）
- `BUTTON_ICON`: `cust_info.png`
- `DISPLAY_FLAG`: `0`

## 可见性

- 配置表: `CT_CASE_OPERATE` / `CT_CASE_OPERATE_LINK`
- 链接类型: `T`（任务详情）
- 运行时由详情接口 `operations[]` 返回，前端在功能操作抽屉中按 `operateCode=FLAG` 分发

## 旧系统分发

- 宿主: `WCS/war/base/task/taskview.jsp` → `invokeBar` / `openWin`
- JS: `WCS/war/ui/scripts/taskview.js`

```text
FLAG → showDialog(800×480) → base/task/flagmaintain.jsp
  ?objectName=FlagMaintain&objectEvent=PreSetFlag + params
```

- 旧 WebAction: `WCS/src/net/atos/wcs/caseflag/web/FlagMaintainWebAction.java`
- 旧事件映射
  - `PreSetFlag`：装载字典、当前值、诉讼权限、核销标志
  - `SetFlag`：保存标识并触发诉讼联动与外包诉讼重分配

## JSP 功能盘点（关键字段）

- 地址标识：家庭/单位各三组（借款人/共借人/担保人）
- 欺诈标识：多选（`fraudcode[]`）
- 敏感客户群：单选（`clientcode`）
- 代购/实地/车辆标识：各自开关 + 单选
- 独立布尔标识：`GPS`、停催、签署管辖权、手工风险、失联、外包诉讼、死亡
- 诉讼标识：`odLBFlag`（`editPower=Y` 可操作；`odLBFlag=Y` 时锁定）
- 核销后不再追偿：存在 `WRITE_OFF_FLAG='Y'` 才展示

## 旧 → 新映射

| 旧 objectEvent | 新 API |
|---|---|
| `PreSetFlag` | `GET /case-manager/collection-tasks/{taskId}/flag-options` |
| `SetFlag` | `POST /case-manager/collection-tasks/{taskId}/flag` |

## 新前端

- 分发: `wcs_frontend/src/features/case-manager/collection-tasks/TaskOperationDrawer.tsx`
  - `MIGRATED_OPERATE_CODES` 新增 `FLAG`
  - 新增 `FlagDrawer` 分支
- 抽屉: `wcs_frontend/src/features/operate-button/flag/index.tsx`
- API/类型:
  - `wcs_frontend/src/features/operate-button/flag/api.ts`
  - `wcs_frontend/src/features/operate-button/flag/types.ts`
- 成功回调：
  - `refreshScope=detail` → 刷新详情（含页签）
  - `refreshScope=taskList` → 返回任务列表（对齐旧 `type=taskview`）

## 新后端

- Controller: `wcs_backend/wcs_web/src/main/java/com/worldline/wcs/web/casemanager/flag/controller/FlagController.java`
  - `GET /{taskId}/flag-options`
  - `POST /{taskId}/flag`
- Service: `wcs_backend/wcs_web/src/main/java/com/worldline/wcs/web/casemanager/flag/service/FlagService.java`
- DTO:
  - `FlagOptionsResponse`
  - `FlagOptionDto`
  - `FlagRequest`
  - `FlagSubmitResponse`

## 数据库与副作用（已实现）

- 主保存：
  - `BD_CASE_FLAG`（地址/代购/实地/车辆/GPS）
  - `CM_CASE_SUM`（欺诈、敏感客户群、停催、手工风险、签署管辖权、失联、外包诉讼、死亡）
  - `BD_WRITEOFFS`（`NCA_WRITEOFF_FLAG`，存在有效核销记录时更新）
- 诉讼联动（对齐旧 `updateOdLBFlag`）：
  - `BD_LITIGA_RECORD`：写诉讼标识维护记录
  - `BD_MIDDLELITEGATION`：`odLBFlag` 由请求决定 `W/N` 时插入/删除当日记录
- 外包诉讼重分配（对齐旧 `TaskHelper.reAssignPosition`）：
  - 查找最新未关闭 `PRE_OUTSOC` 任务
  - 按 `CT_CSUSER_AREA(type=N,outsourceLitigaFlag,areaCode,taskCategory)` 计算目标岗位
  - 更新任务 `POSITION_ID` 并清空 `USER_ID/FOLLOW_UP_PS`

## 关键规则说明

- `outsourceLitigaFlag` 未变化：返回 `refreshScope=detail`
- `outsourceLitigaFlag` 变化：返回 `refreshScope=taskList`
- `odLBFlag=Y`（已锁定）时不再执行诉讼联动（对齐旧逻辑）
- 地址任一项选 `00003`（虚假地址）时，前端强制包含欺诈码 `10005`

## 注释状态

- 新增 Controller/Service/前端抽屉已补中文职责注释
- 关键分支（诉讼联动、重分配、刷新范围）已补中文说明

## 验证清单

- 前端（已验证）
  - `TaskOperationDrawer` 可识别并打开 `FLAG` 抽屉（不再提示“暂未迁移”）
  - `FlagDrawer` 单文件 lint 通过（`npx biome lint`）
- 后端（受仓库基线影响）
  - 尝试执行 `mvn -pl wcs_web -Dtest=FlagControllerTest test`
  - 当前失败原因为仓库内其他模块/服务存在大量既有编译错误（与 FLAG 变更无关），因此无法在本次通过模块级编译
  - 已新增 `FlagControllerTest` 覆盖 `flag-options` 与 `flag` 接口响应结构

## 关联文档

- 菜单宿主: `docs/menu_migration_logs/0000000201_任务处理_default-case-manager-collection-tasks.md`
- 参考清单: `docs/skills/wcs-operate-migration/references/old_operate.md`
