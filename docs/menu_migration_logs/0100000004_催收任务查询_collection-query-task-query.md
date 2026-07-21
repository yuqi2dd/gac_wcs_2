# 0100000004 催收任务查询迁移日志

## 菜单与路由

- 旧菜单：`0100000004 催收任务查询`
- 旧入口：`base/taskquery/taskquery.jsp?objectName=TaskQuery&objectEvent=View&queryType=TeleTask`
- 新路由：`/collection-query/task-query`
- 隐藏详情路由：`/collection-query/task-query/detail/:taskId`
- 菜单脚本：`db_script/init_sm_model_new_menu.sql`
- 前端权限：`collection-query.task-query.view`
- 详情执行权限：`case-manager.collection-tasks.execute`

## 旧系统定位

- 查询页：`WCS/war/base/taskquery/taskquery.jsp`
- 查询结果页：`WCS/war/base/taskquery/taskqueryresult.jsp`
- 批量并行弹窗：`WCS/war/base/task/batchParallel.jsp`
- WebAction：`WCS/src/net/atos/wcs/taskquery/web/TaskQueryWebAction.java`
- 查询辅助：`WCS/src/net/atos/wcs/task/helper/TaskQueryHandler.java`
- 并行入口：`WCS/src/net/atos/wcs/task/web/TaskManagerWebAction.java`
- 客户资料导出：`CustInfoExport`

## JSP 功能盘点

- 查询字段
  - 手机号
  - 车牌号
  - 当事人
  - 身份证号
  - 职业
  - 经销商
  - 合同号
  - 任务队列
  - 合同状态
  - ET 状态
  - 展期状态
  - PTP 结果
  - 贷款期数
  - 贷款金额
  - 未偿还期数
  - 还款日
  - 逾期天数区间
  - 合同区域
  - 省份
  - 城市
- 查询操作
  - 合同号、经销商：`= / like / in`
  - 当事人、职业、城市、省份：`= / like`
  - 手机号、身份证号：`=`
  - 车牌号：`= / like`
  - 贷款期数、贷款金额、未偿还期数、还款日、逾期天数：`= / <= / >=`
- 结果列
  - `处理`
  - `省份`
  - `城市`
  - `逾期天数`
  - `当事人`
  - `贷款金额`
  - `未偿本金`
  - `剩余金额`
  - `经销商`
  - `产品`
  - `车型`
  - `首付比例`
  - `合同号`
  - `预约日期`
  - `最近催收代码`
  - `最近催收时间`
  - `任务队列名称`
  - `PTP结果`
  - `任务状态`
  - `职业类型`
  - `收车状态`
  - `核销标识`
- 其它行为
  - 支持分页、排序、重置
  - 支持页内全选与取消全选
  - 支持 `导出案件任务`
  - 支持 `客户资料导出`，单合同导出 docx，多合同导出 zip
  - 支持 `批量并行催收`
  - 详情从结果页跳任务详情并可继续办理

## 国际化盘点

- `taskQuery -> 任务查询 -> Task Query`
- `TaskQuery -> 任务查询 -> Task Query`
- `returnTaskQuery -> 返回任务查询 -> Back to Task Query`
- `exportCaseTask -> 导出案件任务 -> Export Case Tasks`
- `ExportCustomerInfo -> 客户资料导出 -> Export Customer Info`
- `doTask -> 处理 -> Handle`
- `selectAllInpage -> 页内全选 -> Select Current Page`
- `目标阶段 -> 目标阶段 -> Target Stage`
- `任务队列 -> 任务队列 -> Task Queue`
- `处理人 -> 处理人 -> Handler`
- `备注 -> 备注 -> Remark`

## 新前端入口

- 路由：`wcs_frontend/config/routes.ts`
- 页面入口：`wcs_frontend/src/pages/collection-query/task-query/index.tsx`
- 详情入口：`wcs_frontend/src/pages/collection-query/task-query/detail.tsx`
- 实际实现
  - `wcs_frontend/src/features/collection-query/task-query/index.tsx`
  - `wcs_frontend/src/features/collection-query/task-query/api.ts`
  - `wcs_frontend/src/features/collection-query/task-query/config.tsx`
  - `wcs_frontend/src/features/collection-query/task-query/types.ts`
  - `wcs_frontend/src/features/case-manager/collection-tasks/detail.tsx`
- 页面能力
  - 真实查询、重置、分页、排序
  - `处理` 跳转到查询菜单自己的隐藏详情路由
  - 有 `case-manager.collection-tasks.execute` 时显示详情执行按钮，无权限时只读展示
  - `导出案件任务`
  - `客户资料导出`
  - `批量并行催收`
  - 页内全选与取消全选

## 新后端入口

- Controller：`com.worldline.wcs.web.collectionquery.tasks.controller.TaskQueryController`
- Service：`com.worldline.wcs.web.collectionquery.tasks.service.TaskQueryService`
- DTO：`com.worldline.wcs.web.collectionquery.tasks.dto.TaskQueryDtos`
- API
  - `POST /collection-query/tasks/query`
  - `GET /collection-query/tasks/options`
  - `POST /collection-query/tasks/export`
  - `POST /collection-query/tasks/customer-export`
  - `GET /collection-query/tasks/parallel-options`
  - `POST /collection-query/tasks/parallel`

## 数据访问与兼容决策

- 查询与导出统一走 `NamedParameterJdbcTemplate`
- 旧逻辑兼容点
  - 文本条件保留旧字段名与旧操作符
  - 查询口径继续区分普通岗位、专员岗位与外包岗位
  - 专员岗位继续拼接 `FOLLOW_UP_PS`、区域映射与案件阶段约束
  - 批量并行阶段候选仍按旧 `TaskManagerWebAction` 的阶段映射生成
- 详情承接
  - 查询菜单详情不重复造接口，继续复用 `/case-manager/collection-tasks/detail/{taskId}`
  - 前端通过 `readOnly` 与执行权限控制展示差异

## 导出与并行说明

- CSV 导出
  - 查询条件与列表共用同一套 SQL
  - 导出文件名：`collection-task-query.csv`
- 客户资料导出
  - 单合同：`.docx`
  - 多合同：`.zip`
  - 返回二进制附件，不走 `ApiResponse`
- 批量并行催收
  - 候选接口返回目标阶段、任务队列、岗位、处理人
  - 创建结果返回成功数、失败数和失败明细
  - 失败明细至少包含合同号、城市、当前所在任务队列、失败原因

## 延期项与偏差

- 客户资料导出的文档内容目前由新后端直接生成简版 docx，未复刻旧模板引擎版式
- 任务详情页继续复用现有页签迁移进度，未迁移页签仍展示“已识别但未迁移”的占位提示

## 验证清单

- `/home` 菜单数据中 `0100000004` 指向 `/collection-query/task-query`
- `/collection-query/task-query` 不再显示 mock 文案
- 查询、重置、分页、排序、页内全选、取消全选可用
- `导出案件任务`、`客户资料导出`、`批量并行催收` 可触发真实接口
- `处理` 跳转到 `/collection-query/task-query/detail/:taskId`
- 详情页执行按钮按权限显示或隐藏
- 后端执行 `mvn -pl wcs_web -am -DskipTests compile`
- 前端执行 `npm run build`
