# 2000000502 审批流程管理

## 菜单信息

- `MODEL_ID`: `2000000502`
- 旧菜单名称: `审批流程管理`
- 新菜单名称: `审批流程管理`
- 旧 URL: `base/proc/proclist.jsp?objectName=Process&objectEvent=Query`
- 新路由: `/system-admin/process-definition`
- 菜单 SQL: `db_script/init_sm_model_new_menu.sql` 已存在 `MODEL_ID=2000000502`、`MODEL_NAME=审批流程管理`、`MODEL_URL=/system-admin/process-definition`

## 旧系统入口

- 入口 JSP: `WCS/war/base/proc/proclist.jsp`
- 关联 JSP: `WCS/war/base/proc/approvalType.jsp`
- `objectName`: `Process`
- `objectEvent=Query -> ProcessWebAction.actQuery`
- `objectEvent=Privilege -> ProcessWebAction.actPrivilege`
- Spring Bean: `WCS/config/spring_web_ga.xml` 中 `ProcessWebAction`

## JSP 功能清单

- 页面初始化时加载全部 `ProcessDef`，并展示每条流程的中文名、英文名、节点链路与当前 `nodePrivilege`
- 节点按 `WF_NODE_DEF.NODE_SORT ASC` 展示
- 所有节点均显示 `Privilege` 链接
- 点击 `Privilege` 后打开 `approvalType.jsp` 弹窗，选择节点审批权限并回填
- 保存动作提交隐藏字段：
  - `nodeDefKey`
  - `nodePrivilege`
- `actPrivilege` 只更新 `WF_NODE_DEF.NODE_PRIVILEGE`
- 无查询条件、无分页、无新增/编辑/删除流程定义、无流程实例功能

## 国际化与文案

- `approvalType.jsp`
  - `List -> 未在已检索的 workbench_strings_zh/en.properties 中命中，标记为历史缺失`
- legacy 权限选项
  - `PEER -> peer`
  - `POSITION -> Assigned Position`
  - `USER -> Assigned User`
  - `HIGHER -> Higher Level`
- 新前端展示文案
  - `PEER -> 同级岗位审批`
  - `POSITION -> 指定岗位审批`
  - `USER -> 指定用户审批`
  - `HIGHER -> 上级岗位审批`

## 新前端入口

- 路由: `/system-admin/process-definition`
- 页面目录: `wcs_frontend/src/features/system-admin/process-definition/`
- 路由薄入口: `wcs_frontend/src/pages/system-admin/process-definition/index.tsx`
- 接口调用: `wcs_frontend/src/features/system-admin/process-definition/api.ts`
- 类型定义: `wcs_frontend/src/features/system-admin/process-definition/types.ts`

## 新后端入口

- Controller: `wcs_backend/wcs_web/src/main/java/com/worldline/wcs/web/system/processdefinition/controller/ProcessDefinitionController.java`
- Service: `wcs_backend/wcs_web/src/main/java/com/worldline/wcs/web/system/processdefinition/service/ProcessDefinitionService.java`
- DTO:
  - `ProcessDefinitionDto`
  - `ProcessNodeDto`
  - `UpdateNodePrivilegeRequest`
- API:
  - `GET /process-definition/list`
  - `PUT /process-definition/nodes/{nodeDefKey}/privilege`

## 数据库依赖与数据访问

- 主表: `WF_PROC_DEF`
- 子表: `WF_NODE_DEF`
- 关联键: `WF_NODE_DEF.PROC_DEF_KEY -> WF_PROC_DEF.PROC_DEF_KEY`
- 排序字段: `WF_NODE_DEF.NODE_SORT`
- 可写字段: `WF_NODE_DEF.NODE_PRIVILEGE`
- 数据访问方式:
  - `ProcessDefRepository.findAll(Sort.by("procDefKey"))`
  - `NodeDefRepository.findByProcDefInOrderByProcDefAscNodeSortAsc(...)`
- 未引入 `JdbcTemplate`

## 问题与说明

- 旧菜单中文名为“审批流程管理”，但新系统沿用已有菜单脚本名称“审批流程管理”，两者差异已在本日志固定
- `approvalType.jsp` 的 `<fmt:message key="List" />` 未在已检索资源文件中命中，保留为历史 i18n 缺口
- 本轮不扩展流程定义的新增、编辑、删除，仅迁移旧 JSP 已有的展示与节点审批权限修改

## 验证清单

- 后端：
  - `list` 返回流程与节点，节点顺序按 `NODE_SORT ASC`
  - 更新节点权限后再次查询可见新值
  - 不存在节点更新返回业务异常
- 前端：
  - `/system-admin/process-definition` 可展示流程卡片和节点链路
  - 非末节点可打开“权限设置”弹窗
  - 提交后提示成功并刷新页面数据
  - 页面新增文案使用 `t('中文')`
