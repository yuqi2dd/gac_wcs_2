# `tab_collectionHistory` 催收历史 -> `/case-manager/collection-tasks/tabs/collection-history`

## 页签信息

- `TAB_PAGE_CODE`: `tab_collectionHistory`
- 中文名: `催收历史`
- 英文名: `collectionHistory`
- 脚本说明: `催收历史TAB页`
- 旧 URL: `base/caseinfo/viewcollectHS.jsp?objectName=Case&objectEvent=ViewCollectHS`
- 新 route: `/case-manager/collection-tasks/tabs/collection-history`
- SQL 状态: `db_script/update_tab_page.sql` 已更新为最终新 route

## 可见范围与入口

- 旧调用点
  - `WCS/war/base/task/taskview.jsp`
  - `WCS/war/base/collectionCaseQuery/caseview.jsp`
  - `WCS/war/base/SMECaseQuery/caseview.jsp`
  - `WCS/war/collection/agent/cs/caseview.jsp`
  - `WCS/war/base/task/stat/caseview.jsp`
- 运行时参数结论
  - 旧入口会统一附加 `taskId`、`caseId`、`taskTypeId`、`contractNo`，案件视图还会附加 `isCaseView`
  - 本 tab 实际只消费 `caseId`
  - tab 内查询表单额外消费 `userid`、`actionCode`、`memo`、`collectionDate1`、`collectionDate2`
- `CT_TAB_PAGE_LINK`
  - 仓库内未展开具体初始化数据
  - 本次不调整 link 关系，只承接现有 `TAB_PAGE_CODE` 和解析结果

## 旧 JSP / WebAction 证据

- JSP: `WCS/war/base/caseinfo/viewcollectHS.jsp`
- `objectName`: `Case`
- `objectEvent`: `ViewCollectHS`
- WebAction
  - `WCS/src/net/atos/wcs/task/web/CaseWebAction.java#actViewCollectHS`
  - `WCS/src/net/atos/wcs/task/web/SMECaseWebAction.java#actViewCollectHS`
- 备注保存
  - 旧 Ajax: `base/ajaxpage.jsp?objectName=Case&objectEvent=SavMemo`
  - WebAction
    - `CaseWebAction.actSavMemo`
    - `SMECaseWebAction.actSavMemo`

## JSP 功能盘点

### 1. 顶部备注区

- 展示最新 `BD_CASE_MEMO` 备注内容
- 展示备注用户与时间
- 保存按钮可新增/覆写最新一条备注
- 旧页删除按钮默认隐藏，本次不迁移，记为 deferred

### 2. 任务轨迹

- 非外包岗位显示
- 数据来自 `TH_RU_TASK + SM_POSITION + BD_CASE_ENTRUSTMENT`
- 字段
  - 用户ID
  - 实际处理人
  - 代管人
  - 任务队列ID
  - 队列名称
  - 岗位
  - 任务类型
  - 创建时间
  - 关闭日期

### 3. 行动代码历史

- 始终显示
- 数据来自 `SYS_COLLECTION`
- 字段
  - 用户ID
  - 催收代码
  - 催收备注
  - 录入日期

### 4. 催收历史

- 查询字段
  - `userid`
  - `actionCode`
  - `memo`
  - `collectionDate1`
  - `collectionDate2`
- 列表字段
  - 催收日期
  - 联系方式
  - 联系人
  - 催收代码
  - 催收结果
  - 催收备注
  - 约会时间
  - 承诺金额
  - 承诺日期
  - 合同号
  - 用户ID
  - 展开行备注 `collectionComment`

## 国际化对照

- `tab_collectionHistory -> 催收历史 -> collection history`
- `TaskTrace -> 任务轨迹 -> Task Trace`
- `CollectionCode -> 催收代码 -> Collection Code`
- `CollectionComment -> 催收备注 -> Collection Memo`
- `CollectionDate -> 催收日期 -> Collection Date`
- `ContactType -> 联系方式 -> ContactType`
- `contactPerson -> 联系人 -> Contact`
- `CollectionResult -> 催收结果 -> Collection result`
- `NotifyTime -> 约会时间 -> Appoint`
- `CommitAmount -> 承诺金额 -> Amount`
- `CommitDate -> 承诺日期 -> Date`
- `contractNo -> 合同号 -> Contract No.`
- `Closedtime -> 关闭日期 -> Closed Time`
- `actualHandler -> 实际处理人 -> actual handler`
- `entrustmentUser -> 代管人 -> Entrustment User`
- `CategoryName -> 队列名称 -> Category Name`
- `Position -> 岗位 -> Position`
- `MemoContent -> 备注内容 -> Memo Content`
- `Save -> 保存 -> Save`
- `Query -> 查询 -> Query`
- `openList -> 展开>> -> [legacy only]`
- `closeList -> <<收缩 -> [legacy only]`

## 新实现映射

### 前端

- registry: `wcs_frontend/src/features/tab-page/registry.tsx`
- 组件: `wcs_frontend/src/features/tab-page/collectionHistory/index.tsx`
- API: `wcs_frontend/src/features/tab-page/collectionHistory/api.ts`
- types: `wcs_frontend/src/features/tab-page/collectionHistory/types.ts`

### 后端

- Controller: `CollectionHistoryTabController`
- Service: `CollectionHistoryTabService`
- DTO
  - `CollectionHistoryTabDto`
  - `CollectionHistoryFilter`
  - `CollectionHistoryMemoDto`
  - `CollectionHistoryTaskTraceRow`
  - `CollectionHistoryActionCodeRow`
  - `CollectionHistoryRow`
- 备注写入请求: `CollectionHistoryMemoSaveRequest`
- `BD_CASE_MEMO` 承接
  - `wcs_base/.../memo/CaseMemo.java`
  - `wcs_base/.../memo/CaseMemoRepository.java`
- 固定枚举承接
  - `wcs_base/.../enums/DefaultContactPerson.java`

## 数据访问决策

- `BD_CASE_MEMO`
  - 使用 JPA Repository
  - 原因: 单表最新一条读取与保存，实体清晰
- `BD_CUST_COLLECTION`
  - 使用 `NamedParameterJdbcTemplate`
  - 原因: 典型旧表只读查询，筛选条件直接映射 legacy SQL 更清晰
- `TH_RU_TASK + SM_POSITION + BD_CASE_ENTRUSTMENT`
  - 使用 `NamedParameterJdbcTemplate`
- `SYS_COLLECTION`
  - 使用 `NamedParameterJdbcTemplate`

## 与旧逻辑的差异

- 日期筛选改为“按自然日包含结束日”
  - 新逻辑: `from >= 当天 00:00:00`，`to < 次日 00:00:00`
  - 这是对旧页 `to_date('YYYY-MM-DD')` 上界行为的有意修正
- `contactPerson` 在新页签直接通过固定枚举显示中文标签，不再展示原始代码

## Deferred / 未迁移

- 删除备注按钮
  - 旧页默认隐藏
  - 本次不迁移
- 外包诉讼重分配历史区块
  - 旧页容器默认隐藏
  - 本次不迁移
- `CollectionResult` 更细粒度旧资源 key 翻译
  - 本次先返回旧值
  - 若后续出现代码值不可读，再补专项映射

## 验证清单

- 后端
  - 编译 `wcs_backend/wcs_web`
  - 验证 `GET /wcs/case-manager/collection-tasks/tabs/collection-history`
  - 验证筛选条件组合生效
  - 验证外包岗位不返回任务轨迹
  - 验证 `POST /memo` 可新增和覆写最新备注
- 前端
  - `npm run build`
  - 任务详情打开 `tab_collectionHistory` 不再显示 placeholder
  - 备注保存成功后即时刷新本 tab 状态
  - 催收历史列表可按用户/催收代码/备注/日期范围查询
