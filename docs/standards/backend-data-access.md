# 后端数据访问规范

## 默认原则

后端数据访问默认优先使用 JPA。只有在 JPA 或 Repository native query 无法清晰表达、性能不可控、或旧表结构不适合建实体时，才使用 `JdbcTemplate`。

Service 层应尽量表达业务流程，不直接散落普通 CRUD SQL。新增 `JdbcTemplate` 依赖时，必须在菜单迁移日志中说明原因。

## 选择矩阵

| 场景 | 推荐方式 | 说明 |
| --- | --- | --- |
| 单表 CRUD、按主键查询、存在性检查 | JPA Repository | 已有实体和 Repository 时必须优先复用。 |
| 简单分页列表、动态查询、模糊查询、排序 | JPA Specification | 优先使用 `JpaSpecificationExecutor`，避免 Service 拼 SQL。 |
| 删除前引用计数、轻量只读投影、少量 join | Repository `@Query` | 仍归属于明确 Repository；可用 JPQL，必要时用 `nativeQuery`。 |
| 旧库字段需要 `trim()`、Oracle 函数、特殊字段名 | Repository native query | 使用前必须评估数据量、索引和执行频率。 |
| 多表复杂报表、复杂动态 SQL、性能计划需要精确控制 | `JdbcTemplate` | SQL 应集中在清晰的方法内，并记录使用原因。 |
| 批量覆盖关系表、旧中间表不值得建 JPA 关联 | `JdbcTemplate` | 例如岗位用户、岗位角色这类批量删除再插入的关系维护。 |
| 无稳定主键、复合旧结构异常、无法安全建实体 | `JdbcTemplate` | 先确认真实表字段，不按初稿或旧假设写 SQL。 |
| 存储过程、数据库特有批处理 | `JdbcTemplate` | 保持调用边界清楚，避免混入普通 CRUD。 |

## 函数和索引

使用 `trim()`、`upper()`、`nvl()`、`to_char()` 等函数前必须评估性能风险。函数作用在列上时，普通索引可能无法使用，容易导致全表扫描。

- 小表、低频接口、后台配置类查询可以接受简单函数，但仍应确认表规模。
- 大表、高频接口、分页列表、定时任务查询不得随意写 `trim(COLUMN) = ?`、`upper(COLUMN) like ?`、`to_char(DATE_COLUMN, ...) = ?`。
- 优先考虑参数侧规范化，例如保存或传入前先 `trim`、统一大小写，而不是对列套函数。
- 如果必须使用列侧函数，应考虑数据清洗、函数索引、虚拟列索引，或改写为可走普通索引的条件。
- 涉及大表或高频接口时，迁移日志应记录数据量判断、索引情况、执行计划或改写理由。

## 示例

- 案件类型、任务类型这类单表配置页面：使用 JPA Repository + Specification 完成列表查询和 CRUD。
- 删除前引用检查：优先放在对应 Repository 的 `@Query` 中；需要 `trim()` 兼容旧数据时使用 native query，并评估表规模和索引影响。
- 岗位用户、岗位角色这类关系表批量覆盖：可以使用 `JdbcTemplate`，避免为了旧中间表建立复杂 JPA 多对多关系。
- 报表或监控类多表聚合：如果 JPQL/Specification 会明显难读，可以使用 `JdbcTemplate`，但 SQL 必须集中、参数化、可 review。

## 禁止做法

- 简单列表查询直接写 `JdbcTemplate`。
- Service 中散落普通 CRUD SQL。
- 没有说明原因就新增 `JdbcTemplate` 依赖。
- 未评估索引影响就写列侧函数条件，例如 `trim(COLUMN) = ?`、`upper(COLUMN) like ?`。
- 为了省事给旧关系表建立复杂 JPA 关联，导致写入行为难以预测。

## Review Checklist

- 新增查询是否可以用 JPA Repository 或 Specification 表达。
- 如使用 native query，是否归属于明确 Repository，是否真的需要数据库特性。
- 如使用 `JdbcTemplate`，是否已在迁移日志记录原因。
- SQL 是否参数化，是否避免字符串拼接用户输入。
- 是否使用了列侧函数；如果使用，是否评估数据量、索引、执行频率。
- 高频或大表查询是否有分页、排序和索引策略。
