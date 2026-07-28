# 旧工具类迁移清单模板

## 基本信息

- 旧工具类名：
- 所属旧模块：
- 当前菜单 / 功能：
- 旧调用点：

## 判定结果

- 新落位：
  - [ ] 复用已有能力
  - [ ] 新建 service
  - [ ] 新建 adapter
  - [ ] 新建 converter / assembler
  - [ ] 不迁移
- 判定原因：

## 依赖分析

- 是否依赖 JSP / Struts / session / `setTransientVar`：
- 是否依赖 `HibernateTemplateEx` / `JdbcTemplateEx`：
- 是否依赖旧 `workbench.core.model.ds.EnumLoader` / XML 元数据 / 旧分页器：
- 是否包含纯算法 / 文件处理 / 协议封装等可独立迁移能力：
- 是否已被新系统现有能力覆盖（含 `com.worldline.wcs.base.enums.EnumLoader` + `ListEnum.xml`）：

## 替代实现

- 新类 / 新接口：
- 所在模块：
- 输入输出边界：
- 数据访问方式：

## 验证

- [ ] 枚举走现有 `EnumLoader` / `ListEnum.xml`；未另起一套装载器
- [ ] 未新增通用 `*Utils` 大类
- [ ] Controller 未直接暴露 entity 或旧 helper
- [ ] Service 未继续传页面态参数
- [ ] 相关测试已补齐
