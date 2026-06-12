# 前端页面开发规范

## 目录结构

页面放在：

```text
src/app/pages/<domain>/<feature>/
```

常见文件：

- `<feature>.component.ts`
- `<feature>.component.html`
- `<feature>.component.less`
- `<feature>.service.ts`
- `<feature>.config.ts`

## 组件职责

- component 负责页面状态、用户交互和调用 service。
- service 只放 HTTP 请求和接口类型。
- config 放查询表单、表格、弹窗表单配置。
- html 只做展示和事件绑定，不写复杂表达式。

## 状态刷新

- 表格 loading、分页、选中项应集中维护。
- 更新数组或对象时优先替换引用，确保变更检测生效。
- 初始化查询避免和分页事件重复触发。

## 路由

- 页面路由定义在所属 domain 的 routing 文件。
- 菜单 URL 必须和脚本中的 `MODEL_URL` 一致。
- 路径参数传给后端前使用 `encodeURIComponent`。
