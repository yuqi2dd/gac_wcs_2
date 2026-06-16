# 前端 Agent 指南

本工程是 WCS 前端迁移工程。实现新页面或联调接口前，优先复用现有页面结构、公共组件和 HTTP 封装。

## 默认读取顺序

1. `docs_for_ai/README.md`
2. `wcs_frontend/docs_for_ai/README.md`
3. 相关 `docs_for_ai/menu_migration_logs/{MODEL_ID}_{model_name}_{route_slug}.md`
4. 目标页面目录：`src/app/pages/<domain>/<feature>/`
5. 目标页面 service、config、routing 文件
6. `src/app/core/services/http/base-http.service.ts`
7. `src/assets/i18n/messages.json`
8. 需要时读取 `src/app/shared/components/**`

## 技术栈

- Angular 20，standalone 组件风格为主。
- ng-zorro-antd 20。
- TypeScript 5.8。
- Less + ESLint + Stylelint + Prettier。
- MSW 用于本地 mock。

## 开发原则

- 页面按业务域放在 `src/app/pages/<domain>/<feature>/`。
- HTTP 调用集中在页面 service，统一使用 `BaseHttpService`。
- 前端新增或修改的源码、样式、模板、JSON 和文档默认使用 UTF-8 编码。
- 查询表单优先用 `app-query-form`。
- 列表优先用 `app-data-list`。
- 弹窗表单优先用 `FormModalService`。
- 新增可展示文案写入 `src/assets/i18n/messages.json`，国际化 key 必须使用简体中文展示文案。
- `messages.json` 只维护 `zh-CN` 和 `en-US`，其中 `zh-CN` 必须等于中文 key，不再新增 `zh-TW`。
- 组件中使用 `{{ '确认' | translate }}` 或 `this.i18nService.translate('确认')`，不要新增 `common.button.confirm` 这类英文点号 key。
- 新增或修改关键类、组件、public 方法时，添加必要中文注释。
- 代码注释只描述当前职责和维护要点，不记录迁移历史。

## API 响应

前端默认按以下结构解析后端响应：

```ts
{ code: number; message: string; data: T }
```

新增、编辑、删除、保存类请求可使用 `{ needSuccessInfo: true }`。查询类请求默认不弹成功提示。

## 验证命令

```powershell
cd D:\IdeaProjects\worldline\wcs_codex\wcs_frontend
npm run build
```
