# 后端 AI 开发索引

本目录保存 `wcs_backend` 的后端开发规范。开始修改后端前，按以下顺序读取。

## 默认读取顺序

1. `docs/README.md`
2. `wcs_backend/AGENT.md`
3. `wcs_backend/docs/standards/backend-layering.md`
4. **任务详情 Tab 页**：仓库根目录 `docs/standards/tab-page-development.md`
5. `wcs_backend/docs/standards/tool-migration.md`
6. `wcs_backend/docs/standards/rest-api.md`
7. `wcs_backend/docs/standards/persistence-oracle.md`
8. `wcs_backend/docs/standards/security-logging-exception.md`
9. `wcs_backend/docs/standards/commenting.md`
10. `wcs_backend/docs/standards/testing.md`
11. 目标菜单迁移日志、Tab 迁移日志和目标代码目录。

## 工程边界

- `wcs_base`: 公共模型、异常、数据库访问、迁移复用代码。
- `wcs_web`: REST Controller、DTO、Security、Swagger、Filter、Web 配置；任务详情 Tab 在 `tabpage/` 包。
- `wcs_batch`: 批处理启动和未来批任务能力。

## 规范索引

- Tab 页（速查）：`docs/standards/tab-page-development.md`
- Tab 页（完整）：仓库根目录 `docs/standards/tab-page-development.md`

## 常用验证

```powershell
$env:JAVA_HOME='D:\software\jdk21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
cd D:\IdeaProjects\worldline\wcs_codex\wcs_backend
mvn -pl wcs_web -am test
```

## 提交前自检

- 新增类、public 方法、事务方法、高风险逻辑是否已补齐注释。
- 关键状态变化、关键计算、关键副作用前是否有中文说明。
- 注释是否解释了业务原因和影响，而不是只复述代码动作。
