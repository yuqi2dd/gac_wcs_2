# 前端 HTTP、路由和状态规范

## HTTP

- 页面 service 统一使用 `BaseHttpService`。
- 查询类请求默认不弹成功提示。
- 新增、编辑、删除、保存类请求使用 `needSuccessInfo: true`。
- 响应按 `{ code, message, data }` 解析。

## 鉴权

- 登录成功使用 `accessToken`。
- 请求头使用 `Authorization: Bearer <token>`。
- 公共请求头携带 `X-User-Id` 和 `X-Position-Id`。

## 首页菜单

- `/home` 返回菜单、岗位和业务日期。
- 菜单缓存必须按岗位维度维护。
- 岗位切换后清理当前岗位相关缓存并重新渲染菜单。

## 状态管理

- sessionStorage 中的 token、userId、positionId 由登录流程统一维护。
- 业务页面不要自行拼装鉴权头。
- 401 由统一拦截逻辑处理，不在页面重复处理退出。
