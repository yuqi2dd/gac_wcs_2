# 用户管理迁移日志

## 菜单信息

- MODEL_ID: `0000000103`
- 菜单名称: 用户管理
- 旧 WCS URL: `base/general/user/userlists.jsp?objectName=User&objectEvent=ViewList&orgId=TFS01CD000`
- 新 Angular 路由: `/default/system/user`
- 前端目录: `wcs_frontend/src/app/pages/system/user/`
- 后端入口: `UserController` / `UserService`
- 菜单来源: `SM_MODEL_NEW`

## 前端实现

- 路由定义在 `wcs_frontend/src/app/pages/system/system-routing.ts`，路径为 `user`。
- 页面使用当前 `system/user` 目录，不继续修改两套初稿目录。
- 登录成功后前端保存 `accessToken`，请求通过 `Authorization: Bearer ...` 携带 JWT。
- 公共请求头会带上 `X-User-Id`、`X-Position-Id`，供 `/home` 和业务接口读取当前用户与岗位。

## 后端接口

统一响应结构为 `{ code, message, data, traceId }`，成功 `code = 200`。

- `POST /user/query`: 用户分页查询。
- `GET /user/detail/{userId}`: 用户详情。
- `POST /user/create`: 新增用户。
- `PUT /user/update/{userId}`: 编辑用户。
- `DELETE /user/delete/{userId}`: 删除用户。
- `GET /user/positions/{userId}`: 查询用户岗位。
- `GET /user/roles/{userId}`: 查询用户角色。
- `POST /user/password/check-history/{userId}`: 校验密码历史。
- `PUT /user/psd`: 修改密码兼容接口。

## 数据库依赖

- `SM_USER`: 用户主表。
- `SM_USER_POSITION`: 用户岗位关系。
- `SM_ROLE_POSITION`: 岗位角色关系，查询用户角色时会间接使用。
- `SM_ROLE`: 角色主表。
- `SM_USER_PASSWORD`: 用户密码历史。
- `SM_LOGON_HIS`: 登录历史。

密码规则沿用旧 WCS：`MD5(password + userId)`，写入 `SM_USER.PASSWORD`，密码历史写入 `SM_USER_PASSWORD`。日志中不输出明文密码或密文。

## 迁移决策

- 用户页面只对接当前 Angular 页面，不直接复制初稿页面。
- 用户 CRUD 使用 JPA entity/repository，对旧关联表的查询通过 repository 或 JDBC 查询补齐。
- 删除用户时会清理 `SM_USER_POSITION` 等用户相关关系，避免残留岗位绑定影响菜单。
- 旧 JSP 菜单 URL 在 `/home` 菜单转换中映射到 `/default/system/user`。

## 问题记录

- `/login/public-key` 403: 实际原因是前后端端口配置不一致，后端最终使用 `8088`。
- CORS 拦截: 后端 `SecurityConfig` 增加 localhost/127.0.0.1 端口通配 CORS 配置。
- `ORA-17056: ZHS16GBK`: Oracle 驱动缺少 `orai18n.jar`，后端补依赖后解决。
- 业务异常输出: 增加全局异常处理，数据库异常带 `traceId`，方便从前端错误关联后端日志。

## 验证清单

- 登录后访问 `/home`，菜单中“用户管理”的 URL 为 `/default/system/user`。
- 点击菜单进入用户管理页面，触发 `POST /user/query`。
- 验证用户查询、详情、新增、编辑、删除。
- 验证用户岗位、用户角色弹窗能正常加载。
- 验证密码历史接口不会在日志输出明文或密文。
- 无 token 访问 `/user/query` 应返回 401。
