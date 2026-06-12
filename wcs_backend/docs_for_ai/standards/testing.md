# 后端测试和验证规范

## Maven 命令

完整验证：

```powershell
$env:JAVA_HOME='D:\software\jdk21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
cd D:\IdeaProjects\worldline\wcs_codex\wcs_backend
mvn clean verify
```

单模块验证：

```powershell
mvn -pl wcs_web -am test
```

## Smoke Test

新增菜单接口后至少验证：

- 未登录访问业务接口返回 401。
- 登录成功能拿到 `accessToken`。
- `/home` 菜单包含目标路由。
- 列表查询、详情、新增、编辑、删除主流程可用。
- 删除受限、数据不存在、参数错误能返回业务错误。

## 启动校验

- 应用启动时 JPA、DataSource、Security 不冲突。
- 新增接口后如果出现 `No static resource ...`，先确认运行中的后端进程是否已重启。
