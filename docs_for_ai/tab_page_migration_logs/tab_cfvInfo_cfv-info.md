# tab_cfvInfo 实地信息

## Tab 信息

- `TAB_PAGE_CODE`: `tab_cfvInfo`
- 中文名称: `实地信息`
- 英文名称: `cfvInfo`
- 旧 URL: `collection/field/CFVInfo.jsp?objectName=cfvInfo&objectEvent=ViewCfvInfo`
- 新承载: 任务详情页动态 tab registry `tab_cfvInfo -> CfvInfoTab`
- 新 API:
  - `GET /wcs/case-manager/collection-tasks/tabs/cfv-info`
  - `PUT /wcs/case-manager/collection-tasks/tabs/cfv-info`
  - `POST /wcs/case-manager/collection-tasks/tabs/cfv-info/records`
  - `PUT /wcs/case-manager/collection-tasks/tabs/cfv-info/records/{cfvRecordId}`
  - `DELETE /wcs/case-manager/collection-tasks/tabs/cfv-info/records/{cfvRecordId}?caseId=...`
- SQL 状态: `db_script/update_tab_page.sql` 已更新 `CT_TAB_PAGE_NEW.TAB_PAGE_URL`

## 可见性规则

- 来源页面: `0000000201 任务处理 -> /case-manager/collection-tasks`
- 动态页签配置来源: `CT_TAB_PAGE_LINK`
- 旧系统挂载方式: 任务详情工作台动态页签
- 任务类型: 实地催收任务场景使用，旧逻辑按 `CFV_FIELD` / `SME_CFV_FI` 任务类别识别最近一条实地任务

## 旧系统证据

- 入口 JSP: `WCS/war/collection/field/CFVInfo.jsp`
- 记录编辑 JSP: `WCS/war/collection/field/editCfvRecord.jsp`
- 调用方 JSP:
  - `WCS/war/base/task/taskview.jsp`
- Spring Bean: `cfvInfo`
- WebAction: `WCS/src/net/atos/wcs/field/web/CFVInfoWebAction.java`
- 旧 `objectEvent`:
  - `ViewCfvInfo -> actViewCfvInfo`
  - `SaveCfvInfo -> actSaveCfvInfo`
  - `PreAddCfvRecord -> actPreAddCfvRecord`
  - `PreEditCfvRecord -> actPreEditCfvRecord`
  - `SaveCfvRecord -> actSaveCfvRecord`
  - `RemoveCfvRecord -> actRemoveCfvRecord`

## 运行参数

- 调用方实际追加参数:
  - `caseId`
  - `taskId`
  - `taskCategoryId`
- 旧页签实际消费:
  - `caseId`: 必需，加载 `CFV_RESULT`、`CFV_RECORD`、案件汇总和合同关联信息
  - `taskId`: 本次新实现不直接使用，仅保留前端透传以兼容任务详情上下文
  - `taskCategoryId`: 本次新实现不直接使用，仅保留前端透传以兼容任务详情上下文
- 新记录接口额外使用:
  - `cfvRecordId`: 编辑/删除记录主键

## JSP 功能盘点

- 已迁移:
  - 顶部摘要信息:
    - CFV 人员
    - 借款人
    - 合同号
    - 是否有共申人
    - 是否有担保人
    - CFV 分配时间
  - 主表单编辑与保存:
    - 一般信息
    - 电话号码信息
    - 地址状态
    - 家庭状况
    - 财务状况
    - PTP 承诺还款
    - 车辆情况
    - 逾期原因
    - 地方仲裁
    - 欺诈
    - 紧急程度
  - 家访记录列表
  - 家访记录新增
  - 家访记录编辑
  - 家访记录删除
  - 只读控制:
    - 非当前实地任务 `cfvUserId` 时整页只读
  - 重复校验:
    - 同一 `caseId + cfvUserId + visitDate + visitType` 不允许重复
  - 无实地任务提示:
    - 返回“该案件没有实地任务，没有实地的相关信息。”
- 当前实现取舍:
  - 旧 JSP 的弹窗编辑已改为 React `Modal`
  - 日期输入目前使用文本框，要求格式:
    - `visitDate`: `YYYY-MM-DD HH:mm`
    - `nextReviewDate`: `YYYY-MM-DD`
    - `ptpDueDate`: `YYYY-MM-DD`
    - `timeLocatedCar`: `YYYY-MM-DD HH:mm`

## 国际化与枚举盘点

- 页面字段当前沿用中文 label，并通过 `t('中文')` 进入前端 i18n 管线。
- 固定枚举按旧 JSP 选项迁移为接口返回的 `{ value, label }` 列表，未继续复用旧 XML 动态装载。
- 关键旧枚举映射:
  - `phoneVerifyMap0`: `1..6`
  - `phoneVerifyMap1`: `phoneVerifyMap0 + 7=无共申人`
  - `phoneVerifyMap2`: `phoneVerifyMap0 + 8=无担保人`
  - `addrVerifyMap0`: `1..5`
  - `addrVerifyMap1`: `addrVerifyMap0 + 6=已离职 + 7=公司已倒闭`
  - `addrVerifyMap2`: `addrVerifyMap0 + 8=无共申人`
  - `addrVerifyMap3`: `addrVerifyMap1 + 8=无共申人`
  - `addrVerifyMap4`: `addrVerifyMap0 + 9=无担保人`
  - `addrVerifyMap5`: `addrVerifyMap1 + 9=无担保人`
  - `commonMap0`: `Y/N`
  - `commonMap1`: `Y/N/DONT_KNOW`
  - `commonMap2`: `Y/N/NO_GUARANTOR`
  - `addrSureMap`: `Y/N`
  - `visitAddrTypeMap`: `1..10`
  - `cfvNextActionMap`: `1..5`

## 新实现

- 前端:
  - `wcs_frontend/src/features/tab-page/cfvInfo/index.tsx`
  - `wcs_frontend/src/features/tab-page/cfvInfo/api.ts`
  - `wcs_frontend/src/features/tab-page/cfvInfo/types.ts`
  - `wcs_frontend/src/features/tab-page/registry.tsx`
- 后端:
  - `CfvInfoTabController`
  - `CfvInfoTabService`
  - `CfvInfoTabDto`
  - `CfvInfoSaveRequest`
  - `CfvInfoRecordSaveRequest`
  - `CfvRecordRepository`

## 数据库依赖与访问方式

- JPA:
  - `CaseSumNewRepository`
  - `CfvResultRepository`
  - `CfvRecordRepository`
  - `RuTaskRepository`
  - `UserRepository`
- `JdbcTemplate`:
  - 借款人名称查询
  - 共申人/担保人存在性判断
  - 当前月供金额查询
- 原因:
  - 主数据为单表或清晰主键关系，优先使用 JPA
  - 借款人角色、合同参与人和还款计划口径需保留旧 SQL 语义，使用参数化查询更接近旧实现

## 新接口职责

- `GET /case-manager/collection-tasks/tabs/cfv-info`
  - 返回只读标识、warning、摘要、主表单数据、枚举选项、家访记录列表
- `PUT /case-manager/collection-tasks/tabs/cfv-info`
  - 保存 `CFV_RESULT`
- `POST /case-manager/collection-tasks/tabs/cfv-info/records`
  - 新增 `CFV_RECORD`
- `PUT /case-manager/collection-tasks/tabs/cfv-info/records/{cfvRecordId}`
  - 更新 `CFV_RECORD`
- `DELETE /case-manager/collection-tasks/tabs/cfv-info/records/{cfvRecordId}`
  - 删除 `CFV_RECORD`

## 实施计划

1. 旧页签解析与能力盘点
   - 已完成。确认 `tab_cfvInfo` 旧 URL、JSP、编辑弹窗、WebAction 和全部 `objectEvent`。
2. 后端 tab API 建模
   - 已完成。新增 tab 详情、保存、记录增删改接口和 DTO。
3. 数据访问与旧口径对齐
   - 已完成。补齐 `CFV_RESULT` 初始化、最近实地任务识别、记录去重、只读权限和枚举返回。
4. 前端 tab 组件接入
   - 已完成。通过显式 registry 将 `tab_cfvInfo` 渲染为本地 React 组件。
5. SQL 路由切换
   - 已完成。`CT_TAB_PAGE_NEW.TAB_PAGE_URL` 指向 `/case-manager/collection-tasks/tabs/cfv-info`。
6. 文档与验证
   - 进行中。迁移日志已补齐；受仓库现存编译问题影响，仅完成局部校验，待公共编译问题清理后做完整回归。

## 验证清单

- 已完成:
  - 旧 JSP / WebAction / 运行参数核对
  - 前后端文件接入核对
  - SQL 更新
  - 迁移日志补充
- 受阻项:
  - 后端整仓 `mvn -pl wcs_web -am -DskipTests compile`
    - 失败原因是仓库现有 `wcs_base` 多个无关文件存在语法错误，如:
      - `AgentInfoRepository.java`
      - `CategoryPositionRepository.java`
      - `CsUserAreaRepository.java`
    - 本次 `cfv-info` 代码尚未获得整仓编译通过证明
  - 前端 `npm run tsc`
    - 当前命令超时，尚未收集到完整诊断输出

## 风险与待跟进

- 当前日期/时间字段在前端采用文本输入，依赖用户按固定格式填写，后续可替换为统一日期组件。
- 后端整仓存在历史编译问题，影响本次迁移的最终构建验证，需要在公共基线修复后复测。
- 本次枚举直接由 tab 接口返回，未沉淀为公共固定枚举类型；若后续其他页面复用，可再抽公共枚举模型。
