# 2000000109 经销商信息维护 -> /biz-parameters/dealer

## 菜单信息
- MODEL_ID: `2000000109`
- 菜单名称: `经销商信息维护`
- 旧 URL: `base/dealer/dealerlist.jsp?objectName=Dealer&objectEvent=Query`
- 新路由: `/biz-parameters/dealer`
- 菜单脚本: `db_script/init_sm_model_new_menu.sql`（已写入）
- 复杂度: L1（查询 / 查看 / 编辑；无导出）
- ICON: `shop`

## 旧系统入口与事件
- 入口 JSP:
  - `WCS/war/base/dealer/dealerlist.jsp`
  - `WCS/war/base/dealer/dealerview.jsp`
  - `WCS/war/base/dealer/dealerupdate.jsp`
  - `WCS/war/base/dealer/dealernew.jsp`（列表 New 已注释，仅备用）
- 元数据: `WCS/config/resource/MetaData/Dealernew.xml`
- objectName: `Dealer`
- objectEvent:
  - `Query`（活跃）
  - `ViewDetail`（活跃，`DealerWebAction` 鉴权）
  - `PreUpdate` / `Update`（活跃；Update 含副作用）
  - `PreAdd` / `Add` / `Remove`（列表按钮已注释）
- 旧 WebAction: `WCS/src/net/atos/wcs/dealer/web/DealerWebAction.java`（继承 `DaoWebAction`）

## JSP 功能盘点与迁移映射
| 旧功能 | 新实现 | 状态 |
| --- | --- | --- |
| 按经销商名称 like 查询 + 分页 | `GET /dealer/query` + ProTable 搜索 | 已实现 |
| 列表列：名称/电话/地址/联系人/联系人电话/邮箱/FA·FC·DM 姓名电话/是否修改 | ProTable 同列 | 已实现 |
| View | 详情 Drawer | 已实现 |
| Edit / Save | 编辑 Modal + `POST /dealer/update` | 已实现 |
| Update 置 `isModify=Y` 并同步 `cm_case_sum.dealer_nme` | Service 事务内保存 + `CaseSumNewRepository.updateDealerNameByDealerId` | 已实现 |
| 详情/编辑中的协助标志字段 | Modal / Drawer select | 已实现 |
| New / Add | — | **延期**：旧列表按钮已注释 |
| Remove | — | **延期**：旧列表按钮已注释 |
| `DealerWebAction.validateAuth` | 菜单权限 `canViewDealers` / `canManageDealers` | 由新权限模型承接 |
| 日切 `UpdateDealerDataJobTask` / `DealerHandler` | — | **延期**：非本菜单 UI |

## 国际化字段
| key / 文案 | zh | en |
| --- | --- | --- |
| （metadata 直书）经销商名称 | 经销商名称 | Dealer Name |
| 经销店电话 | 经销店电话 | Dealer Phone |
| 经销店地址 | 经销店地址 | Dealer Address |
| 联系人 | 联系人 | Contact |
| 经销店联系人电话 | 经销店联系人电话 | Dealer Contact Phone |
| 经销商联系邮箱 | 经销商联系邮箱 | Dealer Email |
| FA/FC/DM 姓名与电话 | （见 locales） | （见 locales） |
| 协助标志 9 项 | （见 locales） | （见 locales） |
| 是否修改 | 是否修改 | Modified |
| 数据创建时间 | 数据创建时间 | Created Time |
| View / Edit / Save / Back | 查看 / 编辑 / 保存 / 返回 | （前端既有） |
| Search 按钮（旧硬编码 Search） | 查询（ProTable） | Search |

旧 JSP 字段 label 主要来自 metadata 中文 `showName`，非 `fmt:message` / `showNameKey`。

## 枚举迁移
| 旧枚举名 | 类型 | 新承接 | 调用位置 |
| --- | --- | --- | --- |
| YesOrNo | manual | 已有 `ListEnum.xml` 复用 | `DealerService.preUpdate`；前端 select/valueEnum |
| BlankOrYesOrNo | manual | 按需拷贝到新 `ListEnum.xml` | 同上 |

`id` → `value`，`value` → `label`。前端协助标志另映射展示为 是/否/（空）。

## 新实现入口

### 前端
- 路由页: `wcs_frontend/src/pages/biz-parameters/dealer/index.tsx`
- Feature: `wcs_frontend/src/features/biz-parameters/dealer/`
  - `index.tsx`（`CrudPage` 配置：`enableCreate/enableDelete=false`，`enableSearch=true`）
  - `api.ts` / `types.ts`
- 共享扩展: `wcs_frontend/src/shared/crud` 支持 `enableCreate` / `enableDelete` / `enableSearch`
- 权限: `canViewDealers` / `canManageDealers`
- 路由: `/biz-parameters/dealer`
- permission-map: `biz-parameters.dealer.view|manage`

### 后端
- `wcs_backend/wcs_web/.../bizparameters/dealer/`
  - `DealerController`
  - `DealerService`
  - `DealerDtos`
- JPA 复用: `wcs_base/.../jpa/dealer/Dealer` + `DealerRepository`（表 `BD_DEALER`）
- 副作用: `CaseSumNewRepository.updateDealerNameByDealerId`（表 `CM_CASE_SUM`）

### API
- `GET /dealer/query?page&size&dealerName`
- `GET /dealer/detail?id=`
- `GET /dealer/preupdate?id=`
- `POST /dealer/update`

## 数据与校验
- 表: `BD_DEALER`，主键 `DEALER_ID` → `id`
- `dealerName` 必填，最大 100
- 电话/地址/邮箱/FA·FC·DM 等按 metadata maxLength；联系人相关可空
- 协助标志：空 / Y / N
- 更新后强制 `isModify='Y'`，并参数化更新 `CM_CASE_SUM.dealer_nme`

## 数据访问决策
- 列表/详情/更新主路径：JPA Repository + Specification
- 案件名称同步：Repository `@Modifying` JPQL（已有 `CaseSumNew` 实体，避免散落 `JdbcTemplate`）

## 注释状态
- Controller / Service / 关键副作用与鉴权替代逻辑已补中文注释
- 前端页面组件已补职责注释

## 问题与延期
1. 新增/删除：旧列表 UI 已注释，本次不开放；日志登记延期。
2. 日切批处理同步经销商主数据：不属于本菜单页面范围，不迁。
3. 旧 SQL 字符串拼接更新 `cm_case_sum` 已改为参数化 JPQL。
4. 队列原标 L2，按启发式纠正为 L1（无导出，主路径 Query/View/Update）。

## 验证清单
- [x] `node scripts/migration/check-menu-wiring.mjs` 通过
- [x] `node scripts/migration/generate-progress-ledger.mjs` 已刷新（ledger 标记主流程可用 / L1）
- [ ] 有菜单权限时可见 `/biz-parameters/dealer`
- [ ] 按经销商名称模糊查询与分页
- [ ] 查看详情含协助标志与创建时间
- [ ] 编辑保存后 `isModify=Y`，且同 `dealer_id` 案件 `dealer_nme` 已更新
- [ ] 无权限用户菜单不可见
