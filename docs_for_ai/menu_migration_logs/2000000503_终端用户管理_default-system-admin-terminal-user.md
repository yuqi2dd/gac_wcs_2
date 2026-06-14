# 2000000503 终端用户管理

## 菜单信息

- MODEL_ID: `2000000503`
- MODEL_TYPE_ID: `20000005`
- 菜单名称: `终端用户管理`
- 旧入口: `base/terminalUser/terminaluserlist.jsp?objectName=TerminalUserManager&objectEvent=QueryList`
- 新路由: `/default/system-admin/terminal-user`
- 菜单 SQL: `db_script/init_sm_model_new_menu.sql` 已补充

## 旧系统入口与事件

- JSP:
  - `WCS/war/base/terminalUser/terminaluserlist.jsp`
  - `WCS/war/base/terminalUser/terminalUserNew.jsp`
  - `WCS/war/base/terminalUser/terminalUserEdit.jsp`
- objectName: `TerminalUserManager`
- objectEvent:
  - `QueryList`
  - `PreAdd`
  - `Add`
  - `PreUpdate`
  - `Update`
  - `Delete`
  - `CheckExists`
- WebAction: `WCS/src/net/atos/wcs/terminalUser/web/TerminalUserManagerWebAction.java`

## JSP 功能盘点

- 列表展示字段:
  - `userId`
  - `terminalId`
  - `positionId`
  - `isValid`
  - `isMonitor`
  - `isLeader`
  - `createDatetime`
  - `createUser`
  - `updateDatetime`
  - `updateUser`
- 页面操作:
  - 列表查询
  - 新增
  - 编辑
  - 删除
  - 返回列表刷新
- 新增校验:
  - 调用 `CheckExists`
  - 唯一规则为 `userId + terminalId`
- 旧页面未发现:
  - 导出
  - 批量操作
  - 详情查看

## 国际化盘点

- `terminalUser.userId` -> `用户号` -> `userId`
- `terminalUser.terminalId` -> `终端号` -> `terminalId`
- `terminalUser.positionId` -> `岗位ID` -> legacy en missing
- `terminalUser.isValid` -> `是否有效` -> `isValid`
- `terminalUser.isMonitor` -> `是否监控` -> legacy en missing
- `terminalUser.isLeader` -> `是否主管` -> legacy en missing
- `terminalUser.createDatetime` -> `创建日期` -> `createDatetime`
- `terminalUser.createUser` -> `创建用户` -> `createUser`
- `terminalUser.updateDatetime` -> `更新日期` -> `updateDatetime`
- `terminalUser.updateUser` -> `更新用户` -> `updateUser`
- `terminaluserlist` -> `终端用户列表` -> `terminaluserlist`
- 旧 JSP 写死文案:
  - `有效 / 无效`
  - `监控 / 不监控`
  - `主管 / 非主管`
- 新前端按中文 i18n key 落地，未新增英文点号 key

## 新系统实现

### 前端

- 路由: `wcs_frontend/src/app/pages/system-admin/system-admin-routing.ts`
- 页面目录: `wcs_frontend/src/app/pages/system-admin/terminal-user/`
- 页面文件:
  - `terminal-user.component.ts`
  - `terminal-user.component.html`
  - `terminal-user.service.ts`
  - `terminal-user-form.ts`
- i18n:
  - `wcs_frontend/src/assets/i18n/messages.json`

### 后端

- Controller: `wcs_backend/wcs_web/src/main/java/com/worldline/wcs/web/system/terminaluser/controller/TerminalUserController.java`
- Service: `wcs_backend/wcs_web/src/main/java/com/worldline/wcs/web/system/terminaluser/service/TerminalUserService.java`
- Repository: `wcs_backend/wcs_web/src/main/java/com/worldline/wcs/web/system/terminaluser/repository/TerminalUserRepository.java`
- Entity: `wcs_backend/wcs_web/src/main/java/com/worldline/wcs/web/system/terminaluser/entity/TerminalUser.java`
- DTO: `wcs_backend/wcs_web/src/main/java/com/worldline/wcs/web/system/terminaluser/dto/`

## 新接口映射

- `GET /terminal-user/query`
  - 对应旧 `QueryList`
- `GET /terminal-user/preadd`
  - 对应旧 `PreAdd`
- `POST /terminal-user/add`
  - 对应旧 `Add`
- `GET /terminal-user/preupdate?id=...`
  - 对应旧 `PreUpdate`
- `POST /terminal-user/update`
  - 对应旧 `Update`
- `POST /terminal-user/delete`
  - 对应旧 `Delete`
- `GET /terminal-user/checkadd`
  - 对应旧 `CheckExists`

## 数据库依赖

- 主表: `SM_TERMINAL_USER`
- 字段:
  - `ID`
  - `USER_ID`
  - `TERMINAL_ID`
  - `POSITION_ID`
  - `IS_VALID`
  - `IS_MONITOR`
  - `IS_LEADER`
  - `CREATE_USER`
  - `CREATE_DATETIME`
  - `UPDATE_USER`
  - `UPDATE_DATETIME`
- 访问方式:
  - 使用 JPA Repository
  - 重复校验使用 repository count query

## 问题与处理

- 旧系统英文资源缺失:
  - `positionId / isMonitor / isLeader` 的 legacy 英文不完整
  - 新系统在 `messages.json` 中补齐中英文翻译
- 展示职责:
  - 后端返回原始值与中文 `labelKey`
  - 前端统一负责翻译和显示

## 验证清单

- [ ] 菜单路由 `/default/system-admin/terminal-user` 可打开
- [ ] 列表可分页查询 `SM_TERMINAL_USER`
- [ ] 新增成功并写入 `createUser/createDatetime`
- [ ] 重复 `userId + terminalId` 被拦截
- [ ] 编辑成功并写入 `updateUser/updateDatetime`
- [ ] 删除成功
- [ ] `isValid/isMonitor/isLeader` 通过前端 i18n 展示
- [ ] 前端构建通过
- [ ] 后端编译或测试通过
