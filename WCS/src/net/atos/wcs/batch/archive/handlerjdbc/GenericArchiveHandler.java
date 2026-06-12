package net.atos.wcs.batch.archive.handlerjdbc;

import net.atos.wcs.batch.archive.handler.ArchiveHandlerRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 通用单表归档处理器。
 * 适用于“按一个 where 条件即可定位整张表待搬运数据”的场景。
 */
public class GenericArchiveHandler extends AbstractArchiveHandler {

    private final String tableName;
    private final String handlerName;
    // 使用轻量模板而不是字段路径推导，便于每张表直接声明自己的筛选 SQL。
    private final String whereClauseTemplate;
    private final boolean restoreEnabled;

    public GenericArchiveHandler(String tableName, String handlerName,
                                 String whereClauseTemplate, boolean restoreEnabled) {
        this.tableName = tableName;
        this.handlerName = handlerName;
        this.whereClauseTemplate = whereClauseTemplate != null ? whereClauseTemplate : "CASE_ID = :caseId";
        this.restoreEnabled = restoreEnabled;
        ArchiveHandlerRegistry.getInstance().registerHandler(this);
    }

    @Override
    public String getHandlerName() {
        return handlerName;
    }

    @Override
    public String getTableName() {
        return tableName;
    }

    @Override
    public boolean archiveBySingleCase(String caseId, String contractNo, String contractId) {
        logger.info("开始归档案件: " + caseId + ", 表: " + getTableName());

        String archiveType = determineArchiveType();
        int retryCount = 0;
        while (retryCount < MAX_RETRY_COUNT) {
            try {
                WhereSpec whereSpec = buildWhereSpec(caseId, contractNo, contractId);
                final String whereClause = whereSpec.whereClause;
                final Object[] params = whereSpec.params;

                List<Map<String, Object>> sourceRows = queryRows(getProductionJdbcTemplate(),
                        "SELECT * FROM " + tableName + " WHERE " + whereClause, params);
                if (sourceRows == null || sourceRows.isEmpty()) {
                    logger.info("案件 " + caseId + " 在表 " + getTableName() + " 中没有数据，跳过归档");
                    recordCaseArchiveDetail(caseId, contractNo, contractId, true,
                            "无数据，跳过归档", archiveType, 0);
                    return true;
                }

                final TableMeta archiveMeta = getTableMeta(getArchiveJdbcTemplate(), tableName);
                final Set<String> existingKeys = queryExistingKeys(getArchiveJdbcTemplate(), archiveMeta,
                        tableName, whereClause, params);
                final List<Map<String, Object>> finalRows = sourceRows;

                executeInTransaction(getArchiveJdbcTemplate(), new ConnectionWork() {
                    public void execute(java.sql.Connection conn) throws Exception {
                        // 先写归档库，确保源数据删除前已经在目标端落库。
                        upsertRows(conn, archiveMeta, finalRows, existingKeys, true);
                    }
                });

                executeInTransaction(getProductionJdbcTemplate(), new ConnectionWork() {
                    public void execute(java.sql.Connection conn) throws Exception {
                        // 归档成功后再删生产库，保持“搬运”语义。
                        executeUpdate(conn, "DELETE FROM " + tableName + " WHERE " + whereClause, params);
                    }
                });

                recordCaseArchiveDetail(caseId, contractNo, contractId, true,
                        "归档成功", archiveType, sourceRows.size());
                logger.info("案件 " + caseId + " 在表 " + getTableName() + "归档成功");
                return true;
            } catch (Exception e) {
                retryCount++;
                logger.error("案件 " + caseId + "归档第 " + retryCount + " 次尝试失败", e);
                if (retryCount >= MAX_RETRY_COUNT) {
                    recordCaseArchiveDetail(caseId, contractNo, contractId, false,
                            "重试 " + MAX_RETRY_COUNT + " 次后仍然失败: " + e.getMessage(), archiveType, 0);
                    return false;
                }
                sleepBeforeRetry();
            }
        }
        return false;
    }

    @Override
    public boolean restoreBySingleCase(String caseId, String contractNo, String contractId) {
        if (!restoreEnabled) {
            String restoreType = determineRestoreType();
            logger.info("表 " + getTableName() + " 配置为只归档，跳过恢复，案件: " + caseId);
            recordCaseRestoreDetail(caseId, contractNo, contractId, true,
                    "配置为只归档，不执行恢复", restoreType, 0);
            return true;
        }

        logger.info("开始恢复案件: " + caseId + ", 表: " + getTableName());

        String restoreType = determineRestoreType();
        int retryCount = 0;
        while (retryCount < MAX_RETRY_COUNT) {
            try {
                WhereSpec whereSpec = buildWhereSpec(caseId, contractNo, contractId);
                final String whereClause = whereSpec.whereClause;
                final Object[] params = whereSpec.params;

                List<Map<String, Object>> archiveRows = queryRows(getArchiveJdbcTemplate(),
                        "SELECT * FROM " + tableName + " WHERE " + whereClause, params);
                if (archiveRows == null || archiveRows.isEmpty()) {
                    logger.info("案件 " + caseId + " 在归档库表 " + getTableName() + " 中没有数据，跳过恢复");
                    recordCaseRestoreDetail(caseId, contractNo, contractId, true,
                            "无归档数据", restoreType, 0);
                    return true;
                }

                final TableMeta productionMeta = getTableMeta(getProductionJdbcTemplate(), tableName);
                final Set<String> existingKeys = queryExistingKeys(getProductionJdbcTemplate(), productionMeta,
                        tableName, whereClause, params);
                final List<Map<String, Object>> finalRows = archiveRows;

                executeInTransaction(getProductionJdbcTemplate(), new ConnectionWork() {
                    public void execute(java.sql.Connection conn) throws Exception {
                        // 恢复阶段默认只补缺，避免覆盖生产库手工修复过的数据。
                        upsertRows(conn, productionMeta, finalRows, existingKeys, false);
                    }
                });

                executeInTransaction(getArchiveJdbcTemplate(), new ConnectionWork() {
                    public void execute(java.sql.Connection conn) throws Exception {
                        executeUpdate(conn, "DELETE FROM " + tableName + " WHERE " + whereClause, params);
                    }
                });

                recordCaseRestoreDetail(caseId, contractNo, contractId, true,
                        "恢复成功", restoreType, archiveRows.size());
                logger.info("案件 " + caseId + " 在表 " + getTableName() + "恢复成功");
                return true;
            } catch (Exception e) {
                retryCount++;
                logger.error("案件 " + caseId + "恢复第 " + retryCount + " 次尝试失败", e);
                if (retryCount >= MAX_RETRY_COUNT) {
                    recordCaseRestoreDetail(caseId, contractNo, contractId, false,
                            "恢复失败: " + e.getMessage(), restoreType, 0);
                    return false;
                }
                sleepBeforeRetry();
            }
        }
        return false;
    }

    private void sleepBeforeRetry() {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("重试等待被中断", ie);
        }
    }

    private WhereSpec buildWhereSpec(String caseId, String contractNo, String contractId) {
        List<Object> params = new ArrayList<Object>();
        StringBuilder whereClause = new StringBuilder();
        for (int i = 0; i < whereClauseTemplate.length(); ) {
            // 仅支持当前归档/恢复流程需要的 3 个占位符，避免引入过度复杂的 SQL 模板引擎。
            if (whereClauseTemplate.startsWith(":caseId", i)) {
                whereClause.append("?");
                params.add(caseId);
                i += ":caseId".length();
            } else if (whereClauseTemplate.startsWith(":contractNo", i)) {
                whereClause.append("?");
                params.add(contractNo);
                i += ":contractNo".length();
            } else if (whereClauseTemplate.startsWith(":contractId", i)) {
                whereClause.append("?");
                params.add(contractId);
                i += ":contractId".length();
            } else {
                whereClause.append(whereClauseTemplate.charAt(i));
                i++;
            }
        }
        return new WhereSpec(whereClause.toString(), params.toArray(new Object[params.size()]));
    }

    public static GenericArchiveHandler createArchiveOnly(String tableName) {
        return createArchiveOnly(tableName, "CASE_ID = :caseId");
    }

    /**
     * 只注册归档能力，不开放恢复。
     */
    public static GenericArchiveHandler createArchiveOnly(String tableName,
                                                          String whereClauseTemplate) {
        String handlerName = tableName + "JdbcHandler";
        return new GenericArchiveHandler(tableName, handlerName, whereClauseTemplate, false);
    }

    public static GenericArchiveHandler create(String tableName) {
        return create(tableName, "CASE_ID = :caseId");
    }

    public static GenericArchiveHandler create(String tableName,
                                               String whereClauseTemplate) {
        String handlerName = tableName + "JdbcHandler";
        return new GenericArchiveHandler(tableName, handlerName, whereClauseTemplate, true);
    }

    /**
     * 解析后的 where 子句和参数列表。
     */
    private static class WhereSpec {
        private final String whereClause;
        private final Object[] params;

        private WhereSpec(String whereClause, Object[] params) {
            this.whereClause = whereClause;
            this.params = params;
        }
    }
}
