## case-info 页面参考

路径：`src/app/pages/case-tab/case-info/`

用于展示案件信息的模块化页面，包含多个子模块（联系方式、地址等）。

### 目录结构

- `case-info.component.ts/html/less`
- `case-info.service.ts`
- `case-info-table.config.ts`
- 子模块：
  - `contract-address/`
  - `contract-email/`
  - `contract-phone/`
  - `contract-default/`

### 设计意图

- 通过 `*.config.ts` 管理表格/详情配置
- 子模块按领域拆分，便于复用与维护
- 页面聚合多个子模块的展示与交互

### 扩展建议

- 新增字段或区块时，优先在对应子模块下扩展
- 新增表单/表格配置时，放在同级 `*.config.ts`
- 若新增按钮文案或字段标题，务必同步 `messages.json`
