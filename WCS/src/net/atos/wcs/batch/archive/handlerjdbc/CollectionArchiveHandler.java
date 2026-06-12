package net.atos.wcs.batch.archive.handlerjdbc;

import net.atos.wcs.batch.archive.handler.ArchiveHandlerRegistry;

import java.sql.Connection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 催收记录归档处理器。
 * 处理：
 * 1. BD_CUST_COLLECTION
 * 2. BD_PTP_COLLECTION
 * 其中 `BD_PTP_COLLECTION` 依赖 `BD_CUST_COLLECTION.COLLECTION_ID`，
 * 因此归档和恢复都必须按父子顺序读写。
 */
public class CollectionArchiveHandler extends AbstractArchiveHandler {

    private static final String HANDLER_NAME = "CollectionArchiveHandler";
    private static final String TABLE_NAME = "BD_CUST_COLLECTION+PTP";
    private static final String TABLE_CUST_COLLECTION = "BD_CUST_COLLECTION";
    private static final String TABLE_PTP_COLLECTION = "BD_PTP_COLLECTION";

    // 父表直接按案件过滤。
    private static final String CUST_WHERE = "CASE_ID = ?";
    // 子表通过父表的 COLLECTION_ID 间接定位。
    private static final String PTP_WHERE =
            "COLLECTION_ID IN (SELECT COLLECTION_ID FROM BD_CUST_COLLECTION WHERE CASE_ID = ?)";

    public CollectionArchiveHandler() {
        ArchiveHandlerRegistry.getInstance().registerHandler(this);
    }

    @Override
    public String getHandlerName() {
        return HANDLER_NAME;
    }

    @Override
    public String getTableName() {
        return TABLE_NAME;
    }

    @Override
    public boolean archiveBySingleCase(final String caseId, final String contractNo, final String contractId) {
        logger.info("========== 开始归档催收记录 [BD_CUST_COLLECTION + BD_PTP_COLLECTION] 案件: " + caseId + " ==========");
        try {
            final Object[] params = new Object[]{caseId};
            final List<Map<String, Object>> custRows = queryRows(getProductionJdbcTemplate(),
                    "SELECT * FROM " + TABLE_CUST_COLLECTION + " WHERE " + CUST_WHERE, params);
            if (custRows == null || custRows.isEmpty()) {
                logger.info("案件 " + caseId + " 在 BD_CUST_COLLECTION 中没有数据，跳过");
                recordCaseArchiveDetail(caseId, contractNo, contractId, true, "无数据", "COLLECTION_ARCHIVE", 0);
                return true;
            }

            final List<Map<String, Object>> ptpRows = queryRows(getProductionJdbcTemplate(),
                    "SELECT * FROM " + TABLE_PTP_COLLECTION + " WHERE " + PTP_WHERE, params);

            final TableMeta custArchiveMeta = getTableMeta(getArchiveJdbcTemplate(), TABLE_CUST_COLLECTION);
            final TableMeta ptpArchiveMeta = getTableMeta(getArchiveJdbcTemplate(), TABLE_PTP_COLLECTION);
            final Set<String> existingCustKeys = queryExistingKeys(getArchiveJdbcTemplate(), custArchiveMeta,
                    TABLE_CUST_COLLECTION, CUST_WHERE, params);
            final Set<String> existingPtpKeys = queryExistingKeys(getArchiveJdbcTemplate(), ptpArchiveMeta,
                    TABLE_PTP_COLLECTION, PTP_WHERE, params);

            executeInTransaction(getArchiveJdbcTemplate(), new ConnectionWork() {
                public void execute(Connection conn) throws Exception {
                    // 先写父表再写子表，避免目标端外键校验失败。
                    upsertRows(conn, custArchiveMeta, custRows, existingCustKeys, true);
                    upsertRows(conn, ptpArchiveMeta, ptpRows, existingPtpKeys, true);
                }
            });

            executeInTransaction(getProductionJdbcTemplate(), new ConnectionWork() {
                public void execute(Connection conn) throws Exception {
                    // 删除顺序与写入相反，先删子表再删父表。
                    executeUpdate(conn, "DELETE FROM " + TABLE_PTP_COLLECTION + " WHERE " + PTP_WHERE, params);
                    executeUpdate(conn, "DELETE FROM " + TABLE_CUST_COLLECTION + " WHERE " + CUST_WHERE, params);
                }
            });

            int totalCount = custRows.size() + ptpRows.size();
            recordCaseArchiveDetail(caseId, contractNo, contractId, true,
                    "归档成功: CustCollection=" + custRows.size() + ", PtpCollection=" + ptpRows.size(),
                    "COLLECTION_ARCHIVE", totalCount);
            logger.info("========== 案件 " + caseId + " 催收记录归档成功 ==========");
            return true;
        } catch (Exception e) {
            logger.error("========== 案件 " + caseId + " 催收记录归档失败 ==========", e);
            recordCaseArchiveDetail(caseId, contractNo, contractId, false,
                    "归档失败: " + e.getMessage(), "COLLECTION_ARCHIVE", 0);
            return false;
        }
    }

    @Override
    public boolean restoreBySingleCase(final String caseId, final String contractNo, final String contractId) {
        logger.info("========== 开始恢复催收记录 [BD_CUST_COLLECTION + BD_PTP_COLLECTION] 案件: " + caseId + " ==========");
        try {
            final Object[] params = new Object[]{caseId};
            final List<Map<String, Object>> custRows = queryRows(getArchiveJdbcTemplate(),
                    "SELECT * FROM " + TABLE_CUST_COLLECTION + " WHERE " + CUST_WHERE, params);
            if (custRows == null || custRows.isEmpty()) {
                logger.info("案件 " + caseId + " 在归档库 BD_CUST_COLLECTION 中没有数据，跳过");
                recordCaseRestoreDetail(caseId, contractNo, contractId, true, "无数据", "COLLECTION_RESTORE", 0);
                return true;
            }

            final List<Map<String, Object>> ptpRows = queryRows(getArchiveJdbcTemplate(),
                    "SELECT * FROM " + TABLE_PTP_COLLECTION + " WHERE " + PTP_WHERE, params);

            final TableMeta custProdMeta = getTableMeta(getProductionJdbcTemplate(), TABLE_CUST_COLLECTION);
            final TableMeta ptpProdMeta = getTableMeta(getProductionJdbcTemplate(), TABLE_PTP_COLLECTION);
            final Set<String> existingCustKeys = queryExistingKeys(getProductionJdbcTemplate(), custProdMeta,
                    TABLE_CUST_COLLECTION, CUST_WHERE, params);
            final Set<String> existingPtpKeys = queryExistingKeys(getProductionJdbcTemplate(), ptpProdMeta,
                    TABLE_PTP_COLLECTION, PTP_WHERE, params);

            executeInTransaction(getProductionJdbcTemplate(), new ConnectionWork() {
                public void execute(Connection conn) throws Exception {
                    // 恢复时仍按父表 -> 子表顺序落库。
                    upsertRows(conn, custProdMeta, custRows, existingCustKeys, false);
                    upsertRows(conn, ptpProdMeta, ptpRows, existingPtpKeys, false);
                }
            });

            final int totalCount = custRows.size() + ptpRows.size();
            final String runningRemark = "恢复处理中: CustCollection=" + custRows.size()
                    + ", PtpCollection=" + ptpRows.size() + ", 等待异步删除归档库数据";
            final String successRemark = "恢复成功: CustCollection=" + custRows.size()
                    + ", PtpCollection=" + ptpRows.size();
            final String restoreDetailId = recordCaseRestoreDetailWithStatus(caseId, contractNo, contractId,
                    runningRemark, "COLLECTION_RESTORE", totalCount, ARCHIVE_STATUS_RUNNING);

            submitAsyncRestoreCleanupTask("CollectionJdbcArchiveHandler-delete-archive-" + caseId, new Runnable() {
                public void run() {
                    try {
                        executeInTransaction(getArchiveJdbcTemplate(), new ConnectionWork() {
                            public void execute(Connection conn) throws Exception {
                                // 异步清理归档库时仍按子表 -> 父表删除。
                                executeUpdate(conn, "DELETE FROM " + TABLE_PTP_COLLECTION + " WHERE " + PTP_WHERE, params);
                                executeUpdate(conn, "DELETE FROM " + TABLE_CUST_COLLECTION + " WHERE " + CUST_WHERE, params);
                            }
                        });
                        updateCaseArchiveDetail(restoreDetailId, successRemark, totalCount, ARCHIVE_STATUS_SUCCESS);
                    } catch (Exception e) {
                        String partialRemark = "恢复部分成功: CustCollection=" + custRows.size()
                                + ", PtpCollection=" + ptpRows.size()
                                + ", 归档库异步删除失败: " + e.getMessage();
                        updateCaseArchiveDetail(restoreDetailId, partialRemark, totalCount, ARCHIVE_STATUS_PARTIAL);
                        logger.error("案件 " + caseId + " 催收记录异步删除归档数据失败", e);
                    }
                }
            });

            logger.info("========== 案件 " + caseId + " 催收记录恢复成功 ==========");
            return true;
        } catch (Exception e) {
            logger.error("========== 案件 " + caseId + " 催收记录恢复失败 ==========", e);
            recordCaseRestoreDetail(caseId, contractNo, contractId, false,
                    "恢复失败: " + e.getMessage(), "COLLECTION_RESTORE", 0);
            return false;
        }
    }
}
