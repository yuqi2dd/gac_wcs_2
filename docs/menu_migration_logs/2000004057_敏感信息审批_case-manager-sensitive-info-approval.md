# 2000004057 敏感信息审批

## 菜单信息

- `MODEL_ID`: `2000004057`
- `MODEL_TYPE_ID`: `20000040`
- 旧菜单名称: `敏感信息审批`
- 旧 WCS URL: `base/desensitization/approval_list.jsp?objectName=DesensitizationApproval&objectEvent=Query`
- 新路由: `/case-manager/sensitive-info-approval`
- 菜单 SQL: `db_script/init_sm_model_new_menu.sql` 已新增 `2000004057 -> /case-manager/sensitive-info-approval`
- 旧英文名: `Desensitization Approval List`
- 旧 `MODEL_KEY`: `Desensitization Approval List`

## 旧系统入口与功能盘点

- 入口 JSP: `WCS/war/base/desensitization/approval_list.jsp`
- 历史 JSP: `WCS/war/base/desensitization/approval_history.jsp`
- Spring Bean: `WCS/config/spring_web.xml` 中 `DesensitizationApprovalWebAction`
- WebAction: `WCS/src/net/atos/wcs/desensitization/DesensitizationApprovalWebAction.java`
- Entity/HBM:
  - `WCS/src/net/atos/wcs/entity/desensitization/DesensitizationApproval.java`
  - `WCS/src/net/atos/wcs/entity/desensitization/DesensitizationApproval.hbm.xml`
- 旧 `objectEvent` 到新接口:
  - `Query` -> `POST /case-manager/sensitive-info-approval/pending/query`
  - `BatchApprove` -> `POST /case-manager/sensitive-info-approval/approve`
  - `ApprovalHistory` -> `POST /case-manager/sensitive-info-approval/history/query`

## JSP 功能清单

- 待审批查询条件:
  - `applyUserId`: 申请用户ID
  - `applyUserName`: 申请用户姓名
  - `contractNo`: 合同号
- 待审批列表列:
  - 勾选框、申请用户ID、申请用户、合同号、客户姓名、审批状态、申请时间、操作
- 待审批操作:
  - 全部选择、取消全部、批量通过、批量拒绝、单笔通过、单笔拒绝
  - 通过/拒绝前打开审批意见弹窗，`approvalReason` 可为空
  - Ajax 参数为 `approvalIds`, `approvalAction`, `approvalReason`
- 审批历史查询条件:
  - `applyUserName`: 申请用户姓名
  - `contractNo`: 合同号
  - `approvalStatus`: `APPROVED` / `REJECTED`
- 审批历史列表列:
  - 申请用户ID、申请用户、合同号、客户姓名、审批状态、申请时间、审批人、审批时间、审批意见、有效期起、有效期止
  - 旧 JSP 对审批意见做省略和悬浮完整内容展示；新系统用表格 ellipsis/tooltip 承接
- 条件显示:
  - 岗位 `GAC1040005` 可看全部待审批和全部历史
  - 普通岗位待审批仅看当前用户岗位树下属用户提交的记录
  - 普通岗位历史仅看当前用户审批过的记录

## 新系统实现

- 前端:
  - 路由: `wcs_frontend/config/routes.ts`
  - 页面入口: `wcs_frontend/src/pages/case-manager/sensitive-info-approval/index.tsx`
  - 实现目录: `wcs_frontend/src/features/case-manager/sensitive-info-approval/`
  - 权限:
    - `case-manager.sensitive-info-approval.view`
    - `case-manager.sensitive-info-approval.manage`
- 后端:
  - Controller: `com.worldline.wcs.web.casemanager.sensitiveinfoapproval.controller.SensitiveInfoApprovalController`
  - Service: `com.worldline.wcs.web.casemanager.sensitiveinfoapproval.service.SensitiveInfoApprovalService`
  - DTO: `com.worldline.wcs.web.casemanager.sensitiveinfoapproval.dto`
  - 状态枚举: `SensitiveInfoApprovalStatus`
- API:
  - `POST /case-manager/sensitive-info-approval/pending/query`
  - `POST /case-manager/sensitive-info-approval/history/query`
  - `POST /case-manager/sensitive-info-approval/approve`

## 数据库依赖与数据访问

- 核心表:
  - `SM_DESENSITIZATION_APPROVAL`
  - `SM_USER_POSITION`
  - `SM_POSITION`
  - `SM_USER`
- JPA 映射:
  - `com.worldline.wcs.base.jpa.desensitization.DesensitizationApproval`
  - `DesensitizationApprovalRepository`
  - `PositionRepository`
  - `UserPositionRepository`
  - `UserRepository`
- 数据访问决策:
  - 审批记录查询和状态更新使用 JPA Repository + Specification
  - 岗位树和岗位用户使用明确 Repository 方法
  - 本菜单未新增 `JdbcTemplate`

## 国际化与枚举

- 旧 JSP 未使用 `fmt:message` key，文案为页面写死中文。
- 新前端按项目现有模式使用中文 key：`t('敏感信息审批')`、`t('待审批列表')` 等。
- 审批状态固定枚举:
  - `PENDING -> 待审批`
  - `APPROVED -> 审批通过`
  - `REJECTED -> 拒绝`
- 本菜单未使用旧 `ListEnum.xml` 枚举。

## 注释状态

- 新增 Controller、Service、DTO、状态枚举已补中文类/方法注释。
- Service 中岗位树去环、普通岗位可见性、审批状态推进和有效期不写入逻辑已补关键中文注释。
- 前端页面组件、API 方法和审批刷新逻辑已补中文注释。

## 验证清单

- 后端主代码编译: `mvn -pl wcs_web -am "-Dtest=SensitiveInfoApprovalServiceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test` 已通过 `wcs_web` 主代码编译。
- 后端打包编译: `mvn -pl wcs_web -am "-Dmaven.test.skip=true" package` 已通过。
- 后端测试执行: 当前仓库 `wcs_web` testCompile 被既有测试编译错误阻塞，尚未跑到新增 `SensitiveInfoApprovalServiceTest`。
  - `CollectionTaskControllerTest` 中 `CollectionTaskCategoryDto` 构造参数不匹配
  - `CaseFlagTabControllerTest` 中 `CaseFlagTabDto` 构造参数不匹配
  - `ViewLitigationInfoTabServiceTest` 引用不存在的 Litiga repository 方法
- 前端验证:
  - `npm run build` 已通过，构建产物包含 `case-manager\sensitive-info-approval\index.html`。
  - `npx biome check src/features/case-manager/sensitive-info-approval src/pages/case-manager/sensitive-info-approval` 已通过。
  - `npm run test -- src/access.test.ts` 已通过。
  - `npm run tsc` 当前被既有错误阻塞，新增敏感信息审批页面未报错:
    - `src/features/case-manager/collection-tasks/index.tsx(440,11)` 类型不匹配
    - `src/features/system-admin/process-definition/index.tsx(139,50)` 类型不匹配
    - `src/locales/index.ts(550,3)` 重复对象属性
    - `src/locales/index.ts(551,3)` 重复对象属性
- 功能验收:
  - 访问 `/case-manager/sensitive-info-approval`
  - 待审批查询、分页、全部选择、取消全部、单笔通过/拒绝、批量通过/拒绝
  - 审批后待审批与历史列表刷新
  - 审批历史查询、状态筛选、审批意见省略和 tooltip
