package net.atos.wcs.batch.archive.handlerjdbc;

import net.atos.wcs.batch.archive.handler.ArchiveHandlerRegistry;

import java.sql.Connection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 渠道记录归档处理器。
 * 三层关系如下：
 * 1. `BD_CHANNEL_RECORD` 顶层
 * 2. `BD_MIDDLE_SMS` 依赖 `BD_CHANNEL_RECORD.RECORD_ID`
 * 3. `BD_MIDDLE_SMS_RECORD` 依赖 `BD_MIDDLE_SMS.ID`
 */
public class ChannelRecordArchiveHandler extends AbstractArchiveHandler {

    private static final String HANDLER_NAME = "ChannelRecordArchiveHandler";
    private static final String TABLE_NAME = "BD_CHANNEL_RECORD+SMS+RECORD";
    private static final String TABLE_CHANNEL_RECORD = "BD_CHANNEL_RECORD";
    private static final String TABLE_MIDDLE_SMS = "BD_MIDDLE_SMS";
    private static final String TABLE_MIDDLE_SMS_RECORD = "BD_MIDDLE_SMS_RECORD";

    // 顶层表直接按案件定位。
    private static final String CHANNEL_WHERE = "CASE_ID = ?";
    // 中间层通过与顶层表 JOIN 回案件
    private static final String MIDDLE_SMS_WHERE =
            "EXISTS (SELECT 1 FROM BD_CHANNEL_RECORD CR " +
                    "WHERE CR.RECORD_ID = BD_MIDDLE_SMS.DB_CHANNEL_RECORD_ID AND CR.CASE_ID = ?)";
    // 底层通过中间层 JOIN 顶层后再回案件
    private static final String MIDDLE_SMS_RECORD_WHERE =
            "EXISTS (SELECT 1 FROM BD_MIDDLE_SMS MS " +
                    "INNER JOIN BD_CHANNEL_RECORD CR ON CR.RECORD_ID = MS.DB_CHANNEL_RECORD_ID " +
                    "WHERE MS.ID = BD_MIDDLE_SMS_RECORD.DB_MIDDLE_SMS_ID AND CR.CASE_ID = ?)";

    // 该表组在部分场景仅归档，不允许恢复。
    private final boolean restoreEnabled;

    public ChannelRecordArchiveHandler() {
        this(true);
    }

    public ChannelRecordArchiveHandler(boolean restoreEnabled) {
        this.restoreEnabled = restoreEnabled;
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
        logger.info("========== 开始归档渠道记录 [BD_CHANNEL_RECORD + BD_MIDDLE_SMS + BD_MIDDLE_SMS_RECORD] 案件: " + caseId + " ==========");
        try {
            final Object[] params = new Object[]{caseId};
            final List<Map<String, Object>> channelRows = queryRows(getProductionJdbcTemplate(),
                    "SELECT * FROM " + TABLE_CHANNEL_RECORD + " WHERE " + CHANNEL_WHERE, params);
            if (channelRows == null || channelRows.isEmpty()) {
                recordArchiveDetails(caseId, contractNo, contractId, true, "无数据", "CHANNEL_ARCHIVE", 0, 0, 0);
                return true;
            }

            final List<Map<String, Object>> middleSmsRows = queryRows(getProductionJdbcTemplate(),
                    "SELECT * FROM " + TABLE_MIDDLE_SMS + " WHERE " + MIDDLE_SMS_WHERE, params);
            final List<Map<String, Object>> middleSmsRecordRows = queryRows(getProductionJdbcTemplate(),
                    "SELECT * FROM " + TABLE_MIDDLE_SMS_RECORD + " WHERE " + MIDDLE_SMS_RECORD_WHERE, params);

            final TableMeta channelArchiveMeta = getTableMeta(getArchiveJdbcTemplate(), TABLE_CHANNEL_RECORD);
            final TableMeta middleArchiveMeta = getTableMeta(getArchiveJdbcTemplate(), TABLE_MIDDLE_SMS);
            final TableMeta recordArchiveMeta = getTableMeta(getArchiveJdbcTemplate(), TABLE_MIDDLE_SMS_RECORD);

            final Set<String> existingChannelKeys = queryExistingKeys(getArchiveJdbcTemplate(), channelArchiveMeta,
                    TABLE_CHANNEL_RECORD, CHANNEL_WHERE, params);
            final Set<String> existingMiddleKeys = queryExistingKeys(getArchiveJdbcTemplate(), middleArchiveMeta,
                    TABLE_MIDDLE_SMS, MIDDLE_SMS_WHERE, params);
            final Set<String> existingRecordKeys = queryExistingKeys(getArchiveJdbcTemplate(), recordArchiveMeta,
                    TABLE_MIDDLE_SMS_RECORD, MIDDLE_SMS_RECORD_WHERE, params);

            executeInTransaction(getArchiveJdbcTemplate(), new ConnectionWork() {
                public void execute(Connection conn) throws Exception {
                    // 写入时严格按 顶层 -> 中间层 -> 底层 顺序，避免引用关系不完整。
                    upsertRows(conn, channelArchiveMeta, channelRows, existingChannelKeys, true);
                    upsertRows(conn, middleArchiveMeta, middleSmsRows, existingMiddleKeys, true);
                    upsertRows(conn, recordArchiveMeta, middleSmsRecordRows, existingRecordKeys, true);
                }
            });

            executeInTransaction(getProductionJdbcTemplate(), new ConnectionWork() {
                public void execute(Connection conn) throws Exception {
                    // 删除顺序反过来，先底层再顶层。
                    executeUpdate(conn, "DELETE FROM " + TABLE_MIDDLE_SMS_RECORD + " WHERE " + MIDDLE_SMS_RECORD_WHERE, params);
                    executeUpdate(conn, "DELETE FROM " + TABLE_MIDDLE_SMS + " WHERE " + MIDDLE_SMS_WHERE, params);
                    executeUpdate(conn, "DELETE FROM " + TABLE_CHANNEL_RECORD + " WHERE " + CHANNEL_WHERE, params);
                }
            });

            recordArchiveDetails(caseId, contractNo, contractId, true, "归档成功", "CHANNEL_ARCHIVE",
                    channelRows.size(), middleSmsRows.size(), middleSmsRecordRows.size());
            logger.info("========== 案件 " + caseId + " 渠道记录归档成功 ==========");
            return true;
        } catch (Exception e) {
            logger.error("========== 案件 " + caseId + " 渠道记录归档失败 ==========", e);
            recordArchiveDetails(caseId, contractNo, contractId, false,
                    "归档失败: " + e.getMessage(), "CHANNEL_ARCHIVE", 0, 0, 0);
            return false;
        }
    }

    @Override
    public boolean restoreBySingleCase(final String caseId, final String contractNo, final String contractId) {
        if (!restoreEnabled) {
            String restoreType = determineRestoreType();
            logger.info("渠道记录表组配置为只归档，跳过恢复，案件: " + caseId);
            recordRestoreDetails(caseId, contractNo, contractId, true,
                    "配置为只归档，不执行恢复", restoreType, 0, 0, 0);
            return true;
        }

        logger.info("========== 开始恢复渠道记录 [BD_CHANNEL_RECORD + BD_MIDDLE_SMS + BD_MIDDLE_SMS_RECORD] 案件: " + caseId + " ==========");
        try {
            final Object[] params = new Object[]{caseId};
            final List<Map<String, Object>> channelRows = queryRows(getArchiveJdbcTemplate(),
                    "SELECT * FROM " + TABLE_CHANNEL_RECORD + " WHERE " + CHANNEL_WHERE, params);
            if (channelRows == null || channelRows.isEmpty()) {
                recordRestoreDetails(caseId, contractNo, contractId, true, "无数据", "CHANNEL_RESTORE", 0, 0, 0);
                return true;
            }

            final List<Map<String, Object>> middleSmsRows = queryRows(getArchiveJdbcTemplate(),
                    "SELECT * FROM " + TABLE_MIDDLE_SMS + " WHERE " + MIDDLE_SMS_WHERE, params);
            final List<Map<String, Object>> middleSmsRecordRows = queryRows(getArchiveJdbcTemplate(),
                    "SELECT * FROM " + TABLE_MIDDLE_SMS_RECORD + " WHERE " + MIDDLE_SMS_RECORD_WHERE, params);

            final TableMeta channelProdMeta = getTableMeta(getProductionJdbcTemplate(), TABLE_CHANNEL_RECORD);
            final TableMeta middleProdMeta = getTableMeta(getProductionJdbcTemplate(), TABLE_MIDDLE_SMS);
            final TableMeta recordProdMeta = getTableMeta(getProductionJdbcTemplate(), TABLE_MIDDLE_SMS_RECORD);

            final Set<String> existingChannelKeys = queryExistingKeys(getProductionJdbcTemplate(), channelProdMeta,
                    TABLE_CHANNEL_RECORD, CHANNEL_WHERE, params);
            final Set<String> existingMiddleKeys = queryExistingKeys(getProductionJdbcTemplate(), middleProdMeta,
                    TABLE_MIDDLE_SMS, MIDDLE_SMS_WHERE, params);
            final Set<String> existingRecordKeys = queryExistingKeys(getProductionJdbcTemplate(), recordProdMeta,
                    TABLE_MIDDLE_SMS_RECORD, MIDDLE_SMS_RECORD_WHERE, params);

            executeInTransaction(getProductionJdbcTemplate(), new ConnectionWork() {
                public void execute(Connection conn) throws Exception {
                    // 恢复时同样保持 顶层 -> 中间层 -> 底层 的插入顺序。
                    upsertRows(conn, channelProdMeta, channelRows, existingChannelKeys, true);
                    upsertRows(conn, middleProdMeta, middleSmsRows, existingMiddleKeys, true);
                    upsertRows(conn, recordProdMeta, middleSmsRecordRows, existingRecordKeys, true);
                }
            });

            // 恢复先保证生产库可用，再异步清理归档库，和旧版 Hibernate 逻辑保持一致。
            final Map<String, String> restoreDetailIdMap = createRestoreDetailRecords(caseId, contractNo, contractId,
                    "恢复处理中，等待异步删除归档库数据", "CHANNEL_RESTORE", ARCHIVE_STATUS_RUNNING,
                    channelRows.size(), middleSmsRows.size(), middleSmsRecordRows.size());

            submitAsyncRestoreCleanupTask("ChannelRecordJdbcArchiveHandler-delete-archive-" + caseId, new Runnable() {
                public void run() {
                    try {
                        executeInTransaction(getArchiveJdbcTemplate(), new ConnectionWork() {
                            public void execute(Connection conn) throws Exception {
                                // 异步删除时仍按 底层 -> 中间层 -> 顶层 顺序清理。
                                executeUpdate(conn, "DELETE FROM " + TABLE_MIDDLE_SMS_RECORD + " WHERE " + MIDDLE_SMS_RECORD_WHERE, params);
                                executeUpdate(conn, "DELETE FROM " + TABLE_MIDDLE_SMS + " WHERE " + MIDDLE_SMS_WHERE, params);
                                executeUpdate(conn, "DELETE FROM " + TABLE_CHANNEL_RECORD + " WHERE " + CHANNEL_WHERE, params);
                            }
                        });

                        updateRestoreDetailRecords(restoreDetailIdMap, "恢复成功", ARCHIVE_STATUS_SUCCESS,
                                channelRows.size(), middleSmsRows.size(), middleSmsRecordRows.size());
                    } catch (Exception e) {
                        updateRestoreDetailRecords(restoreDetailIdMap,
                                "恢复部分成功，归档库异步删除失败: " + e.getMessage(), ARCHIVE_STATUS_PARTIAL,
                                channelRows.size(), middleSmsRows.size(), middleSmsRecordRows.size());
                        logger.error("案件 " + caseId + " 渠道记录异步删除归档数据失败", e);
                    }
                }
            });

            logger.info("========== 案件 " + caseId + " 渠道记录恢复成功 ==========");
            return true;
        } catch (Exception e) {
            logger.error("========== 案件 " + caseId + " 渠道记录恢复失败 ==========", e);
            recordRestoreDetails(caseId, contractNo, contractId, false,
                    "恢复失败: " + e.getMessage(), "CHANNEL_RESTORE", 0, 0, 0);
            return false;
        }
    }

    private void recordArchiveDetails(String caseId, String contractNo, String contractId, boolean isSuccess,
                                      String remarkPrefix, String archiveType, int channelCount,
                                      int middleSmsCount, int middleSmsRecordCount) {
        String status = isSuccess ? ARCHIVE_STATUS_SUCCESS : ARCHIVE_STATUS_FAIL;
        createCaseArchiveDetail(caseId, contractId, contractNo, TABLE_CHANNEL_RECORD, ARCHIVE_FLAG,
                buildRemark(remarkPrefix, "ChannelRecord", channelCount), archiveType, channelCount, status);
        createCaseArchiveDetail(caseId, contractId, contractNo, TABLE_MIDDLE_SMS, ARCHIVE_FLAG,
                buildRemark(remarkPrefix, "MiddleSms", middleSmsCount), archiveType, middleSmsCount, status);
        createCaseArchiveDetail(caseId, contractId, contractNo, TABLE_MIDDLE_SMS_RECORD, ARCHIVE_FLAG,
                buildRemark(remarkPrefix, "MiddleSmsRecord", middleSmsRecordCount), archiveType, middleSmsRecordCount, status);
    }

    private void recordRestoreDetails(String caseId, String contractNo, String contractId, boolean isSuccess,
                                      String remarkPrefix, String restoreType, int channelCount,
                                      int middleSmsCount, int middleSmsRecordCount) {
        String status = isSuccess ? ARCHIVE_STATUS_SUCCESS : ARCHIVE_STATUS_FAIL;
        createCaseArchiveDetail(caseId, contractId, contractNo, TABLE_CHANNEL_RECORD, RESTORE_FLAG,
                buildRemark(remarkPrefix, "ChannelRecord", channelCount), restoreType, channelCount, status);
        createCaseArchiveDetail(caseId, contractId, contractNo, TABLE_MIDDLE_SMS, RESTORE_FLAG,
                buildRemark(remarkPrefix, "MiddleSms", middleSmsCount), restoreType, middleSmsCount, status);
        createCaseArchiveDetail(caseId, contractId, contractNo, TABLE_MIDDLE_SMS_RECORD, RESTORE_FLAG,
                buildRemark(remarkPrefix, "MiddleSmsRecord", middleSmsRecordCount), restoreType, middleSmsRecordCount, status);
    }

    private Map<String, String> createRestoreDetailRecords(String caseId, String contractNo, String contractId,
                                                           String remarkPrefix, String restoreType, String status,
                                                           int channelCount, int middleSmsCount,
                                                           int middleSmsRecordCount) {
        // 该表组在页面上按 3 张物理表分别展示恢复状态，因此这里拆成 3 条明细。
        Map<String, String> detailIdMap = new HashMap<String, String>();
        detailIdMap.put(TABLE_CHANNEL_RECORD, createCaseArchiveDetailRecord(caseId, contractId, contractNo,
                TABLE_CHANNEL_RECORD, RESTORE_FLAG, buildRemark(remarkPrefix, "ChannelRecord", channelCount),
                restoreType, channelCount, status));
        detailIdMap.put(TABLE_MIDDLE_SMS, createCaseArchiveDetailRecord(caseId, contractId, contractNo,
                TABLE_MIDDLE_SMS, RESTORE_FLAG, buildRemark(remarkPrefix, "MiddleSms", middleSmsCount),
                restoreType, middleSmsCount, status));
        detailIdMap.put(TABLE_MIDDLE_SMS_RECORD, createCaseArchiveDetailRecord(caseId, contractId, contractNo,
                TABLE_MIDDLE_SMS_RECORD, RESTORE_FLAG,
                buildRemark(remarkPrefix, "MiddleSmsRecord", middleSmsRecordCount),
                restoreType, middleSmsRecordCount, status));
        return detailIdMap;
    }

    private void updateRestoreDetailRecords(Map<String, String> detailIdMap, String remarkPrefix, String status,
                                            int channelCount, int middleSmsCount, int middleSmsRecordCount) {
        updateCaseArchiveDetail(detailIdMap.get(TABLE_CHANNEL_RECORD),
                buildRemark(remarkPrefix, "ChannelRecord", channelCount), channelCount, status);
        updateCaseArchiveDetail(detailIdMap.get(TABLE_MIDDLE_SMS),
                buildRemark(remarkPrefix, "MiddleSms", middleSmsCount), middleSmsCount, status);
        updateCaseArchiveDetail(detailIdMap.get(TABLE_MIDDLE_SMS_RECORD),
                buildRemark(remarkPrefix, "MiddleSmsRecord", middleSmsRecordCount), middleSmsRecordCount, status);
    }

    private String buildRemark(String prefix, String label, int count) {
        if (prefix == null || prefix.length() == 0) {
            return label + "=" + count;
        }
        return prefix + ": " + label + "=" + count;
    }
}
