# 任务详情 Tab 页（前端）

完整规范见仓库根目录：[docs/standards/tab-page-development.md](../../../docs/standards/tab-page-development.md)

## 本工程速查

| 项 | 位置 |
|----|------|
| Tab 注册 | `src/features/tab-page/registry.tsx` |
| 公共样式 | `src/features/tab-page/styles.ts` |
| 复杂 Tab 模板 | `src/features/tab-page/infoRepair/` |
| 枚举英文 | `src/locales/index.ts` |
| 开发规范 | `docs/frontend-development-standards.md` §9 |

## 提交前

- `npx biome check src/features/tab-page/<tabSlug>`
- 缺参 Empty、首屏 Skeleton、Modal 关闭后状态已清理
- Select / 表格枚举在英文 locale 下显示正确
