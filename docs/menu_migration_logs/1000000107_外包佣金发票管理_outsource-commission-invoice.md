# 1000000107 外包佣金发票管理 -> /outsource/commission-invoice

## 菜单信息
- MODEL_ID: `1000000107`
- MODEL_TYPE_ID: `20000072`
- 菜单名称: `外包佣金发票管理`
- 旧 URL: `collection/agentcommission/agentcommissionlist.jsp?objectName=AgentCommission&objectEvent=Query`
- 新路由: `/outsource/commission-invoice`
- 菜单脚本: `db_script/init_sm_model_new_menu.sql`（已配置，本次未改）

## 旧系统入口与事件
- 入口 JSP:
  - `WCS/war/collection/agentcommission/agentcommissionlist.jsp`
  - `WCS/war/collection/agentcommission/agentcommissionnew.jsp`
- objectName: `AgentCommission`
- objectEvent:
  - `Query`
  - `PreAdd`
  - `AddCommission`
  - `Download`
  - `Delete`
- 旧 WebAction: `WCS/src/net/atos/wcs/agentcommission/web/AgentCommissionWebAction.java`

## JSP 功能盘点与迁移映射
- 列表:
  - 列：外包公司名称、结算服务费金额、结算服务费月份、服务费提交日期、佣金发票附件名
  - 查询：公司名称模糊、结算月份模糊（旧 MetaData search）
  - 新接口 `GET /outsource/commission-invoice/query`
- 新增:
  - 选择外包公司、金额、月份、上传附件
  - 校验：必填、金额为数字且 >= 0、文件必选、扩展名白名单、大小 <= 3.5M、上传确认
  - 新接口 `GET /outsource/commission-invoice/preadd` + `POST /outsource/commission-invoice/add`（multipart）
- 下载:
  - 行内下载附件
  - 新接口 `GET /outsource/commission-invoice/{seq}/download`
- 删除:
  - 仅创建人可见/可删，二次确认
  - 新接口 `DELETE /outsource/commission-invoice/{seq}`

## 国际化
- `AgentCommission` -> 外包服务费信息 -> Agent Commission
- `companyId` -> 外包公司名称 -> Agent Name
- `settlementAmt` -> 结算服务费金额 -> Settlement Amount
- `settlementMonth` -> 结算服务费月份 -> Settlement Month
- `createDt` -> 服务费提交日期 -> Commission Submit Date
- `atmtName` -> 佣金发票附件名 -> Attachment file Name
- `downLoad` -> 下载 -> Down Load
- `delete` / `Attachment.Delete.ConfirmMsg` -> 删除 / 是否确认删除此文件？
- `Attachment.FileSelect` / `Attachment.Upload.ConfirmMsg` -> 选择文件 / 是否确认上传此文件？
- `Save` / `Back` / `New` -> 保存 / 返回 / 新增（新 UI 合并进弹窗）

## 枚举迁移
- 旧枚举名: `agentList`
- 旧类型: `sql`
- 新承接: `EnumLoader` + `wcs_backend/wcs_base/src/main/resources/enums/ListEnum.xml` 同名定义
- 调用位置: `CommissionInvoiceService.preAdd`
- label: 直接使用 SQL 返回的 `AGENT_NAME`（中文）

## 新实现入口

### 前端
- 路由入口（共享已配，未改）: `wcs_frontend/config/routes.ts` -> `/outsource/commission-invoice`
- 页面:
  - `wcs_frontend/src/pages/outsource/commission-invoice/index.tsx`
  - `wcs_frontend/src/features/outsource/commission-invoice/`
- 主要文件:
  - `index.tsx`
  - `api.ts`
  - `types.ts`
  - `components/CommissionInvoiceModal.tsx`
- 权限（共享已配，未改）: `canViewCommissionInvoice` / `canManageCommissionInvoice`

### 后端
- 包目录: `wcs_backend/wcs_web/src/main/java/com/worldline/wcs/web/outsource/commissioninvoice/`
- 主要类:
  - `CommissionInvoiceController`
  - `CommissionInvoiceService`
  - `CommissionInvoiceDtos`
- JPA:
  - `AgentCommission` / `AgentCommissionRepository`（已有）
  - `AgentInfoRepository.findAgentIdsByNameLike`（本次新增）
- 测试:
  - `CommissionInvoiceServiceTest`
  - `CommissionInvoiceControllerTest`

## 数据库与数据访问
- 主表: `BD_AGENT_COMMISSION`
- 关联表: `BD_AGENT_INFOMATION`（公司名称展示与模糊查询）
- 数据访问决策:
  - 主体 CRUD / 分页：JPA Repository + Specification
  - 公司名反查 ID：`AgentInfoRepository` JPQL
  - 外包公司下拉：`EnumLoader.loadByName("agentList")`
  - 附件落盘：`wcs.attachments.base-path` + `agent/{yyyy}/{M}/{d}`，文件名 `{companyId}_0001.ext`

## 注释状态
- 后端 Controller / Service / 关键方法与落盘、删除权限分支已补中文注释
- 前端页面、弹窗、api 职责注释已补

## 迁移问题与决策
- 旧 hbm 主键 generator 为 `native`，新系统新增记录统一使用 `WcsIds.newUuidHex()`（32 位）。
- 旧页金额 `< 0` 拒绝，`0` 允许；新系统保持一致。
- 列表不展示 `createUser`（旧 MetaData 未 listable），但返回 `canDelete` 供前端控制删除按钮。
- 共享文件（`routes.ts` / `access.ts` / `legacy-api.ts` / 菜单 SQL）已存在配置，本次禁止修改。

## 验证清单
- [x] 菜单 SQL 存在 `1000000107 -> /outsource/commission-invoice`
- [x] 前端路由/权限共享配置已存在
- [x] 列表查询 / 新增上传 / 下载 / 创建人删除已实现
- [x] `agentList` 已写入新 `ListEnum.xml`
- [x] `CommissionInvoiceServiceTest` 通过（6/6）
- [ ] `CommissionInvoiceControllerTest`：仓库内其他无关测试编译失败阻断全量 testCompile，待环境干净后补跑
- [ ] 前端 targeted 手工联调
