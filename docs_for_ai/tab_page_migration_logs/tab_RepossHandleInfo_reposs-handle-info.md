# `tab_RepossHandleInfo` 车辆处置 -> `/case-manager/collection-tasks/tabs/reposs-handle-info`

## 页签信息

- `TAB_PAGE_CODE`: `tab_RepossHandleInfo`
- 中文名: `车辆处置`
- 英文名: `repossHandleInfo`
- 旧 URL: `base/repossession/CCarTaskHandle.jsp?objectName=Reposs&objectEvent=TaskHandle`
- 新 route: `/case-manager/collection-tasks/tabs/reposs-handle-info`
- SQL 状态: `db_script/update_tab_page.sql` 已追加最终 route 更新语句

## 范围结论

- 本轮实现范围: 普通版 `CCarTaskHandle.jsp + RepossWebAction`
- 不含 SME / buyback 分支特化
- 按“完整闭环”迁移
  - 收车信息
  - 车辆处置信息
  - 停放信息
  - 第三方评估
  - 买家报价
  - 备注
  - 附件上传、下载、删除

## 入口与参数

- 旧入口
  - `WCS/war/base/task/taskview.jsp`
  - `WCS/war/collection/agent/cs/caseview.jsp`
- 旧入口会透传
  - `taskId`
  - `caseId`
  - `taskTypeId`
  - `contractNo`
  - `fromPage`
- 本 tab 实际核心参数
  - `caseId`
- 新系统运行参数
  - `detail.caseId`
  - `detail.positionId`

## Legacy 证据

- JSP: `WCS/war/base/repossession/CCarTaskHandle.jsp`
- WebAction: `WCS/src/net/atos/wcs/repossession/web/RepossWebAction.java`
- 关键旧事件
  - `TaskHandle`
  - `Update`
  - `UpdateHandle`
  - `UpdatePut`
  - 第三方评估增删改
  - 买家报价增删改
  - 附件入口 `AttachmentInfo.jsp?objectName=Attachment&objectEvent=PreUpload`
  - 备注新增

## 新实现映射

### 前端

- registry: `wcs_frontend/src/features/tab-page/registry.tsx`
- 组件: `wcs_frontend/src/features/tab-page/repossHandleInfo/index.tsx`
- API: `wcs_frontend/src/features/tab-page/repossHandleInfo/api.ts`
- types: `wcs_frontend/src/features/tab-page/repossHandleInfo/types.ts`

### 后端

- Controller: `RepossHandleInfoTabController`
- Service: `RepossHandleInfoTabService`
- DTO: `RepossHandleInfoTabDto`
- Requests: `RepossHandleInfoRequests`

## API 清单

- `GET /wcs/case-manager/collection-tasks/tabs/reposs-handle-info`
- `PUT /wcs/case-manager/collection-tasks/tabs/reposs-handle-info/reposs-entry`
- `PUT /wcs/case-manager/collection-tasks/tabs/reposs-handle-info/reposs-process`
- `PUT /wcs/case-manager/collection-tasks/tabs/reposs-handle-info/reposs-put`
- `POST /wcs/case-manager/collection-tasks/tabs/reposs-handle-info/estimates`
- `PUT /wcs/case-manager/collection-tasks/tabs/reposs-handle-info/estimates/{estimateId}`
- `DELETE /wcs/case-manager/collection-tasks/tabs/reposs-handle-info/estimates/{estimateId}`
- `POST /wcs/case-manager/collection-tasks/tabs/reposs-handle-info/buyer-prices`
- `PUT /wcs/case-manager/collection-tasks/tabs/reposs-handle-info/buyer-prices/{buyerPriceId}`
- `DELETE /wcs/case-manager/collection-tasks/tabs/reposs-handle-info/buyer-prices/{buyerPriceId}`
- `POST /wcs/case-manager/collection-tasks/tabs/reposs-handle-info/memos`
- `POST /wcs/case-manager/collection-tasks/tabs/reposs-handle-info/attachments`
- `GET /wcs/case-manager/collection-tasks/tabs/reposs-handle-info/attachments/{attachmentId}/download`
- `DELETE /wcs/case-manager/collection-tasks/tabs/reposs-handle-info/attachments/{attachmentId}`

## 数据承接

- `BD_REPOSS_ENTRY`
  - 收车信息主表
- `BD_REPOSS_PROCESS`
  - 车辆处置主表
- `BD_VEHICLE_PUT`
  - 停放信息主表
- `BD_ASSESS_ESTIMATE`
  - 第三方评估
- `BD_BUYER_PRICE`
  - 买家报价
- `BD_REPOSS_MEMO`
  - 备注
- `CM_ATTACHMENT`
  - 附件元数据
- 附件文件目录
  - `${wcs.attachments.base-path}/{caseId}/...`
  - 默认兼容 `Z:/wcs_attachments`

## 旧逻辑对齐点

- `positionId` 命中 `REPOSS_ROLE` 时前端展示为可编辑，否则只读
- 车辆处置信息保存时，兼容旧逻辑回写
  - `handoverWish`
  - `isSeal`
  - `sealPartInfo`
  - `collectionPart`
- 当 `carPutTime` 有值时，兼容旧逻辑将收车状态推进到 `P`
- 汇总区保留
  - 红皮书价格
  - 平均评估价
  - 成交价差额
  - 价差比例

## 本轮未展开项

- 未单独拆 SME / buyback 差异分支
- 未复刻旧页隐藏的杂项脚本行为
- 旧系统更深的停车费 / GL 侧联动未在本次页签迁移中扩展

## 验证记录

- 前端
  - `npm run build` 通过
- 后端
  - 尝试执行 `mvn -pl wcs_web -am -DskipTests compile`
  - 被仓库内既有 `wcs_base` 编译错误阻断，错误集中在与本次改动无关的旧文件
    - `AgentInfoRepository.java`
    - `CategoryPositionRepository.java`
    - `CsUserAreaRepository.java`
    - 多个 `*Id.java`

## 回归建议

- 打开任务详情页，确认 `tab_RepossHandleInfo` 不再落入 placeholder
- 校验只读岗位与可编辑岗位的差异
- 分别验证三块主表保存
- 验证评估、报价、备注、附件完整闭环
- 验证附件目录写入权限与下载响应头文件名
