# WCS React 前端迁移规范

## 目标

`wcs_frontend` 作为新的后台前端基座，迁移时优先沉淀可复用的 React 页面模式，而不是继续把模板示例页当业务目录长期使用。

## 目录约束

- 新业务页面实现放到 `src/features/<domain>/<menu>/`
- `src/pages/` 只保留路由入口或极薄包装层
- `src/shared/` 放跨菜单可复用的 http、crud、option、utils
- `src/services/auth/**` 只负责认证、会话、岗位、权限，不承载菜单业务接口
- `src/services/ant-design-pro/**` 不允许新增业务依赖

## 页面模式

- 查询管理页统一采用：
  - `PageContainer`
  - `ProTable`
  - `ModalForm` 或 `DrawerForm`
  - `Drawer + ProDescriptions` 详情视图
- 每个菜单至少拆为：
  - `index.tsx`
  - `api.ts`
  - `types.ts`
  - `components/*`
- 查询条件、表格列、表单字段优先围绕后端 DTO 契约命名，不发明第二套字段名

## 路由与菜单

- 左侧菜单先采用“前端静态路由 + `/home` 权限过滤”
- `config/routes.ts` 固定声明可迁移菜单
- `/home` 返回的 `menuMap.url` 只负责：
  - 菜单显示/隐藏
  - 页面访问准入
  - 权限 key 推导
- React 路由使用当前项目路径体系，例如 `/system-admin/model-type`

## 国际化与接口

- `react-i18next` 中文必须使用中文文案作为 key，例如 `t('模块管理')`
- `en-US` 可逐步补齐；缺失时默认回退中文 key
- 后端统一响应先拆 `ApiResponse.data`
- 列表查询统一沿用：
  - `pageIndex`
  - `pageSize`
  - `filters`
- 新页面接真实接口时，先核对：
  - 过滤 DTO
  - 详情 DTO
  - create/update DTO
  - 删除限制与业务异常提示

## 迁移步骤

1. 先读对应菜单迁移日志
2. 确认旧 Angular 页面的查询、表格、详情、编辑、删除流程
3. 确认后端 DTO 和接口是否已齐
4. 在 `src/features` 落业务页面
5. 在 `src/pages` 建薄入口
6. 在 `config/routes.ts` 加静态路由
7. 在 auth 权限推导里补 URL 到权限 key 的映射
8. 跑 `npm run tsc` 和 `npm run build`

## 任务详情 Tab 页

任务处理等工作台内的动态 Tab 见 `docs/standards/tab-page-development.md`。

- 注册：`src/features/tab-page/registry.tsx`
- 复杂 Tab 目录：`index` + `use<Tab>Tab` + `<Tab>Panel` + `components/`
- 公共样式：`src/features/tab-page/styles.ts`
- 参考：`src/features/tab-page/infoRepair/`
