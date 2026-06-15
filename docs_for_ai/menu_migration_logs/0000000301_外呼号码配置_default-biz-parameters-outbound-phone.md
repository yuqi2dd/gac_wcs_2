# 外呼号码配置迁移日志

## 菜单信息

- MODEL_ID: `0000000301`
- 菜单名称: 外呼号码配置
- 旧 WCS URL: `base/agentPhone/agentPhonelists.jsp?objectName=AgentPhone&objectEvent=ViewList`
- 新 Angular 路由: `/default/biz-parameters/outbound-phone`
- 前端目录: `wcs_frontend/src/app/pages/biz-parameters/outbound-phone/`
- 后端入口: `OutboundPhoneController` / `OutboundPhoneService`
- 菜单 SQL: `db_script/init_sm_model_new_menu.sql` 已存在 `/default/biz-parameters/outbound-phone`

## 旧系统入口与功能

- 主页面 JSP:
  - `agentPhonelists.jsp`: 列表、查看、编辑、删除、跳转映射页
  - `agentphonenew.jsp`: 新增
  - `agentphoneupdate.jsp`: 编辑
  - `agentphoneviews.jsp`: 详情
- 映射页面 JSP:
  - `phoneCategoryList.jsp`: 映射列表、删除
  - `phoneCategorynew.jsp`: 新增映射
- WebAction: `WCS/src/net/atos/wcs/agentphone/AgentPhoneWebAction.java`
  - `actViewList`
  - `actViewDetail`
  - `actPreAdd`
  - `actAdd`
  - `actPreUpdate`
  - `actUpdate`
  - `actRemove`
  - `actCheckPhoneNoExists`
  - `actPreAddPhoneCategory`
  - `actAddPhoneCategory`
  - `actPhoneCategoryList`
  - `actDelPhoneCategory`

## 新系统实现

- 前端:
  - 主页面支持查询、分页、查看、新增、编辑、删除
  - 页面按钮“号码队列配置”打开映射管理模态框
  - 映射模态框支持列表、新增、删除
  - 创建/编辑时前端先调用唯一性校验接口，再提交保存
- 后端:
  - `GET /wcs/bizparameters/outbound-phone/query`
  - `GET /wcs/bizparameters/outbound-phone/preadd`
  - `POST /wcs/bizparameters/outbound-phone/add`
  - `GET /wcs/bizparameters/outbound-phone/preupdate`
  - `POST /wcs/bizparameters/outbound-phone/update`
  - `GET /wcs/bizparameters/outbound-phone/viewdetail`
  - `DELETE /wcs/bizparameters/outbound-phone/remove/{sapId}`
  - `GET /wcs/bizparameters/outbound-phone/check-phone-no`
  - `GET /wcs/bizparameters/outbound-phone/category-mapping/query`
  - `GET /wcs/bizparameters/outbound-phone/category-mapping/preadd`
  - `POST /wcs/bizparameters/outbound-phone/category-mapping/add`
  - `DELETE /wcs/bizparameters/outbound-phone/category-mapping/remove/{id}`

## 数据库依赖

- `SM_AGENT_PHONE`
  - `SAP_ID`
  - `PHONE_NO`
  - `IS_VALID`
  - `UPDATE_USER_ID`
  - `UPDATE_DT`
- `SM_PHONE_CATEGORY`
  - `ID`
  - `PHONE`
  - `CATEGORY`
- `TH_TASK_CATEGORY`
  - 用于 `PHONE_COLL` 队列下拉和映射列表名称展示

## 国际化

- 旧系统关键 key:
  - `AgentPhone -> 外呼号码配置 -> Agent Phone`
  - `AgentPhone.phoneNo -> 外呼号码 -> phone number`
  - `agentPhoneCategory -> 外呼号码队列配置 -> agentPhoneTaskCategoryConfig`
  - `backToagentPhone -> 返回外呼号码列表 -> backToAgentPhoneList`
- 新页面标题、按钮和弹窗统一使用“外呼号码配置 / Outbound Phone Configuration”语义

## 迁移决策

- 完整迁移旧页可见能力，不拆第二个菜单、不拆独立映射路由
- 删除外呼号码前检查是否存在 `SM_PHONE_CATEGORY` 绑定，避免悬挂映射
- 不迁移旧系统 `actGetRandomExtension` 与缓存刷新副作用；当前新系统以数据库为唯一事实源

## 验证清单

- 菜单 URL 指向 `/default/biz-parameters/outbound-phone`
- 主列表可查询、分页、查看、新增、编辑、删除
- `phoneNo` 仅允许 1 到 8 位数字，重复号码保存失败
- 映射模态框可打开、加载、添加、删除
- 映射新增仅允许有效号码与 `PHONE_COLL` 队列
- 中英文切换后页面标题、表头、弹窗文案无乱码
