# 前端构建和联调规范

## 常用命令

```powershell
cd D:\IdeaProjects\worldline\wcs_codex\wcs_frontend
npm run build
```

开发启动：

```powershell
npm start
```

默认端口为 `4201`。

## 联调检查

- 登录成功后进入 `/default/home`。
- 菜单能显示目标页面。
- 点击菜单后路由和页面组件正确加载。
- 查询接口只触发一次，避免初始化和分页事件重复请求。
- 新增、编辑、删除、保存后列表刷新。
- 后端错误能展示 `message`。
- 无 token 请求业务接口触发统一退出或登录过期处理。

## 构建前检查

- 没有硬编码可展示文案。
- 新增 service 使用 `BaseHttpService`。
- 路径参数使用 `encodeURIComponent`。
- 表格数据更新使用新引用，避免 loading 或列表不刷新。
