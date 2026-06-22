# 任务详情 Tab 页（后端）

完整规范见仓库根目录：[docs/standards/tab-page-development.md](../../../docs/standards/tab-page-development.md)

## 本工程速查

| 项 | 位置 |
|----|------|
| Tab 包 | `wcs_web/.../tabpage/<tabSlug>/` |
| JPA 实体 | `wcs_base/.../jpa/` |
| 公共工具 | `WcsValidation`、`WcsStrings`、`WcsIds`、`WcsDates` |
| 用户上下文 | `CurrentRequestContextService`（Service 内，非 Controller header） |
| 参考实现 | `tabpage/inforepair/`、`InfoRepairTabServiceTest` |

## 提交前

- 错误码使用 `<MODULE>_*` 前缀，message 为简体中文
- `mvn -pl wcs_web -am compile`（JDK 21）
