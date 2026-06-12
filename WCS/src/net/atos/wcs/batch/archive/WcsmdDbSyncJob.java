package net.atos.wcs.batch.archive;

import com.atos.batch.BatchRunListener;
import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.batch.GacBatchHandler;
import org.apache.log4j.Logger;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.PreparedStatementSetter;
import org.springframework.jdbc.core.RowCallbackHandler;
import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;
import workbench.functions.sys.SysParamHandler;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * WCS中间库数据同步任务
 * 实现BP白名单数据从归档库同步到生产中间库
 */
public class WcsmdDbSyncJob extends JobTask implements GacBatchConstants {

    private static final Logger logger = Logger.getLogger(WcsmdDbSyncJob.class);

    // 配置参数
    private static final int DEFAULT_SYNC_BATCH_SIZE = 1000;  // 默认同步批量大小
    private static final int DEFAULT_WHITELIST_PAGE_SIZE = 5000;  // 白名单分页大小
    private static final int DEFAULT_SCROLL_FETCH_SIZE = 1000;  // 流式读取 JDBC fetchSize
    private static final String WCS_MD_SYNC_ENABLE_PARAM = "WCS_MD_SYNC_ENABLE"; // 是否执行WCS中间库同步任务
    // 与 WcsDbArchiveJob 对齐的归档宽限期配置，用于将"即将被归档"的非SME合同也纳入BP白名单
    private static final int DEFAULT_GRACE_PERIOD_DAYS = 60;
    private static final String PARAM_GRACE_PERIOD_DAYS = "ARCHIVE_GRACE_DAYS";

    private String currentBatchId;

    // BP表配置
    private static final String[] BP_TABLES = {
            "BP_EMAIL", "BP_EMPLOYMENT", "BP_INDIVIDUAL", "BP_MAIN", "BP_BANK", "BP_PHONE", "BP_OTHR_CNCT_PRSN"
    };

    /**
     * 非web应用调用此函数开始任务
     */
    public void wcsmdDbSyncJob(ApplicationContext ctx) throws Exception {
        this.setSeq(3015);
        this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
        this.setTaskKey(GacBatchConstants.JOB_WCS_MD_SYNC);
        this.setTaskName(GacBatchConstants.JOB_WCS_MD_SYNC);

        BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_WCS_MD_SYNC,
                SchedulerConstant.JOB_STATUS_RUNNING, "1");
        run(null);

        BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_WCS_MD_SYNC,
                SchedulerConstant.JOB_STATUS_STOPPED, "2");
    }

    @Override
    public void run(JobExecutionContext context) throws Exception {
        if (!shouldRunWcsMdSyncJob()) {
            logger.info("WCS中间库数据同步任务开关关闭，跳过执行。参数: " + WCS_MD_SYNC_ENABLE_PARAM);
            this.addMessage("WCS中间库数据同步任务开关关闭，跳过执行");
            return;
        }

        logger.info("=== WCS中间库数据同步任务开始 ===");
        this.addMessage("WCS中间库数据同步任务开始");

        try {
            // 生成批次ID
            currentBatchId = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
            logger.info("同步批次ID: " + currentBatchId);
            this.addMessage("同步批次ID: " + currentBatchId);

            // 获取配置参数
            int syncBatchSize = getSyncBatchSize();

            logger.info("同步配置 - 批量大小: " + syncBatchSize);
            this.addMessage("同步配置 - 批量大小: " + syncBatchSize);

            // 执行BP白名单数据同步流程
            boolean result = executeBpWhitelistSyncProcess(syncBatchSize);

            logger.info("=== WCS中间库数据同步任务完成，结果: " + (result ? "成功" : "失败") + " ===");
            this.addMessage("WCS中间库数据同步任务完成，结果: " + (result ? "成功" : "失败"));

            if (!result) {
                throw new RuntimeException("WCS中间库数据同步任务执行失败，需要终止作业！");
            }
        } catch (Exception e) {
            logger.error("同步任务执行异常", e);
            this.addMessage("同步任务执行异常: " + e.getMessage());
            throw e;
        }
    }

    @Override
    public void rollBack(JobExecutionContext context) throws Exception {
        // 回滚操作实现
        logger.info("同步任务回滚开始");
        // TODO: 实现具体的回滚逻辑
        logger.info("同步任务回滚完成");
    }

    /**
     * 执行BP白名单数据同步流程
     */
    private boolean executeBpWhitelistSyncProcess(int syncBatchSize) {
        try {
            logger.info("================== 开始BP白名单数据同步流程 ==================");

            // 1. 查询生产库获取BI_ID白名单清单并写入临时表（按业务日记录状态，避免重复执行）
            Date bizDate = GacBatchHandler.getWcsCutOver().getCurrDate();
            int bpWhitelistCount;
            boolean runFlag = GacBatchHandler.getInstance().checkJobHasBeanRun("dbSyncJob_PM_SYSNC_BP_TEMP", bizDate);
            if (runFlag) {
                bpWhitelistCount = querySyncBpTempCount();
                logger.info("白名单临时表填充步骤已执行，跳过: " + "dbSyncJob_PM_SYSNC_BP_TEMP" + "，当前记录数: " + bpWhitelistCount);
                this.addMessage("白名单临时表填充步骤已执行，当前记录数: " + bpWhitelistCount);
            } else {
                Calendar calStart = Calendar.getInstance();
                bpWhitelistCount = populateSyncBpTemp();
                Calendar calEnd = Calendar.getInstance();
                BatchRunListener.updateGacDataTaskLog(HibernateTemplateEx.getInstance(),
                        "dbSyncJob_PM_SYSNC_BP_TEMP", bizDate, calStart, calEnd,
                        "同步条数: " + bpWhitelistCount);
            }

            if (bpWhitelistCount < 1) {
                logger.info("没有需要同步的BP白名单数据");
                this.addMessage("没有需要同步的BP白名单数据");
                return true;
            }
            this.addMessage("待同步BP白名单数量: " + bpWhitelistCount);

            // 3. 并行对7张表进行白名单数据筛查和同步处理
            boolean result = syncBpTablesInParallel(syncBatchSize);

            if (!result) {
                logger.error("BP表同步过程中出现失败，终止同步任务");
                this.addMessage("BP表同步过程中出现失败，终止同步任务");
                return false;
            }

            // 4. 输出同步汇总结果
            logger.info("=============== 同步流程完成汇总 ===============");
            logger.info("BP白名单数量: " + bpWhitelistCount);
            logger.info("成功同步表数: " + BP_TABLES.length);
            logger.info("===============================================");
            this.addMessage("同步汇总 - BP白名单数量: " + bpWhitelistCount + ", 成功同步表数: " + BP_TABLES.length);

            return true;

        } catch (Exception e) {
            logger.error("执行BP白名单数据同步流程失败", e);
            this.addMessage("执行BP白名单数据同步流程失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 查询生产库获取BI_ID白名单清单并写入临时表
     */
    private int populateSyncBpTemp() {
        try {
            logger.info("======== 步骤1: 查询生产库获取BI_ID白名单清单并写入临时表 ========");

            // 1. 先清空临时表
            truncateSyncBpTemp();

            // 2. JDBC 双端搬运：生产库流式读取白名单 -> 归档库批量写入临时表
            final int gracePeriodDays = getGracePeriodDays();
            final String baseSql = buildBpWhitelistSql(gracePeriodDays);
            logger.info("查询生产库白名单SQL: " + baseSql);

            final int batchSize = DEFAULT_WHITELIST_PAGE_SIZE;
            final List<Object> buffer = new ArrayList<Object>(batchSize);
            final int[] totalProcessed = new int[]{0};

            JdbcTemplateEx.getInstance().query(
                    baseSql,
                    new PreparedStatementSetter() {
                        public void setValues(PreparedStatement ps) throws SQLException {
                            ps.setFetchSize(DEFAULT_SCROLL_FETCH_SIZE);
                        }
                    },
                    new RowCallbackHandler() {
                        public void processRow(ResultSet rs) throws SQLException {
                            buffer.add(rs.getObject(1));
                            if (buffer.size() >= batchSize) {
                                batchInsertToSyncBpTemp(buffer);
                                totalProcessed[0] += buffer.size();
                                logger.info("白名单JDBC搬运累计处理: " + totalProcessed[0] + " 条");
                                buffer.clear();
                            }
                        }
                    }
            );

            if (!buffer.isEmpty()) {
                batchInsertToSyncBpTemp(buffer);
                totalProcessed[0] += buffer.size();
                buffer.clear();
            }

            logger.info("JDBC搬运完成，总处理记录数: " + totalProcessed[0]);
            this.addMessage("白名单JDBC搬运完成，总处理记录数: " + totalProcessed[0]);

            // 4. 统计写入的记录数
            int count = querySyncBpTempCount();
            logger.info("成功写入BP白名单临时表记录数: " + count);
            this.addMessage("成功写入BP白名单临时表记录数: " + count);
            return count;

        } catch (Exception e) {
            logger.error("填充BP白名单临时表失败", e);
            this.addMessage("填充BP白名单临时表失败: " + e.getMessage());
            throw new RuntimeException("填充BP白名单临时表失败", e);
        }
    }

    private int querySyncBpTempCount() {
        SQL countSql = new SQL("SELECT COUNT(*) FROM PmSyncBpTemp");
        return HibernateTemplateEx.getInstanceWcsMdBackUp().findInt(countSql, 0);
    }

    /**
     * 批量插入白名单数据到归档库临时表
     */
    private void batchInsertToSyncBpTemp(final List<?> whitelistData) {
        try {
            final Timestamp createTime = new Timestamp(System.currentTimeMillis());
            final String insertSql = "INSERT INTO PM_SYSNC_BP_TEMP (BUSINESS_PARTNER_ID, CREATE_TIME) VALUES (?, ?)";

            JdbcTemplateEx.getInstanceWcsMdBackup().batchUpdate(insertSql, new BatchPreparedStatementSetter() {
                public void setValues(PreparedStatement ps, int i) throws SQLException {
                    String businessPartnerId = String.valueOf(whitelistData.get(i)); // 可能是Long类型，转为String
                    ps.setString(1, businessPartnerId);
                    ps.setTimestamp(2, createTime);
                }

                public int getBatchSize() {
                    return whitelistData.size();
                }
            });

            logger.info("批量插入 " + whitelistData.size() + " 条记录到归档库临时表");

        } catch (Exception e) {
            logger.error("批量插入白名单数据到归档库临时表失败", e);
            throw new RuntimeException("批量插入白名单数据失败", e);
        }
    }

    /**
     * 清空BP同步临时表
     */
    private void truncateSyncBpTemp() {
        try {
            logger.info("清空BP同步临时表 PM_SYSNC_BP_TEMP");
            JdbcTemplateEx.getInstanceWcsMdBackup().execute("TRUNCATE TABLE PM_SYSNC_BP_TEMP");
            logger.info("临时表清空完成");
        } catch (Exception e) {
            logger.error("清空BP同步临时表失败", e);
            throw new RuntimeException("清空BP同步临时表失败", e);
        }
    }

    /**
     * 构建BP白名单查询SQL
     *
     * 由于 CM_CONTRACT_SUM 在批次执行时数据可能尚未生成，直接基于上游表重建等价集合：
     *   - SME 合同：来自 GAC_CONTRACT_COMPAY（通过 union_certificate 关联 cm_case_sum，
     *               并通过 CONTRACT_BP role_cde='00003' 取得主 BP），不限制 display_flag。
     *   - 非 SME 合同：来自 GAC_COLLECT_CONTRACT(sme_flag='N')，并通过 contract_id 关联 cm_case_sum，
     *               满足以下任一即纳入：
     *                 a) ccs.DISPLAY_FLAG='Y'（仍在展示中）；
     *                 b) ccs.DISPLAY_FLAG='N' AND ccs.OUTPUT_DATE <= SYSDATE - gracePeriodDays
     *                    （即将被 WcsDbArchiveJob 归档，需提前将其 BP 同步到中间库）。
     * 该逻辑参考 update_contract_basic_info.prc 中 CM_CONTRACT_SUM 的两段插入，
     * 以及 WcsDbArchiveJob.buildArchiveCaseQuery 的归档筛选条件。
     */
    private String buildBpWhitelistSql(int gracePeriodDays) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT DISTINCT x.BUSINESS_PARTNER_ID ");
        sql.append("FROM (");
        sql.append("  SELECT cb.BUSINESS_PARTNER_ID ");
        sql.append("  FROM CONTRACT_BP cb ");
        sql.append("  INNER JOIN (");
        sql.append("    SELECT gcc.CONTRACT_ID ");
        sql.append("    FROM GAC_CONTRACT_COMPAY gcc ");
        sql.append("    INNER JOIN CM_CASE_SUM ccs ON gcc.UNION_CERTIFICATE = ccs.UNION_CERTIFICATE ");
        sql.append("    INNER JOIN CONTRACT_BP cb2 ON cb2.CONTRACT_ID = gcc.CONTRACT_ID AND cb2.ROLE_CDE = '00003' ");
        sql.append("    UNION ");
        sql.append("    SELECT gcc.CONTRACT_ID ");
        sql.append("    FROM GAC_COLLECT_CONTRACT gcc ");
        sql.append("    INNER JOIN CM_CASE_SUM ccs ON gcc.CONTRACT_ID = ccs.CONTRACT_ID ");
        sql.append("    WHERE gcc.SME_FLAG = 'N' AND ccs.DISPLAY_FLAG = 'Y' ");
        sql.append("    UNION ");
        sql.append("    SELECT gcc.CONTRACT_ID ");
        sql.append("    FROM CM_CONTRACT_SUM gcc ");
        sql.append("    INNER JOIN CM_CASE_SUM ccs ON gcc.CONTRACT_ID = ccs.CONTRACT_ID ");
        sql.append("    WHERE gcc.SME_FLAG = 'N' AND (ccs.DISPLAY_FLAG = 'Y'  OR (ccs.DISPLAY_FLAG = 'N' AND ccs.OUTPUT_DATE >= SYSDATE - " + gracePeriodDays + ")) ");
        sql.append("  ) cs ON cb.CONTRACT_ID = cs.CONTRACT_ID ");
        sql.append("  UNION ALL ");
        sql.append("  SELECT CASE ");
        sql.append("           WHEN br.BP_PRIMARY_ID = cs.PRIMARY_BP THEN br.BP_SECONDARY_ID ");
        sql.append("           ELSE br.BP_PRIMARY_ID ");
        sql.append("         END AS BUSINESS_PARTNER_ID ");
        sql.append("  FROM (");
        sql.append("    SELECT cb.BUSINESS_PARTNER_ID AS PRIMARY_BP ");
        sql.append("    FROM GAC_CONTRACT_COMPAY gcc ");
        sql.append("    INNER JOIN CM_CASE_SUM ccs ON gcc.UNION_CERTIFICATE = ccs.UNION_CERTIFICATE ");
        sql.append("    INNER JOIN CONTRACT_BP cb ON cb.CONTRACT_ID = gcc.CONTRACT_ID AND cb.ROLE_CDE = '00003' ");
        sql.append("    UNION ");
        sql.append("    SELECT gcc.BUSINESS_PARTNER_ID AS PRIMARY_BP ");
        sql.append("    FROM GAC_COLLECT_CONTRACT gcc ");
        sql.append("    INNER JOIN CM_CASE_SUM ccs ON gcc.CONTRACT_ID = ccs.CONTRACT_ID ");
        sql.append("    WHERE gcc.SME_FLAG = 'N' AND ccs.DISPLAY_FLAG = 'Y' ");
        sql.append("    UNION ");
        sql.append("    SELECT gcc.BUSINESS_PARTNER_ID ");
        sql.append("    FROM CM_CONTRACT_SUM gcc ");
        sql.append("    INNER JOIN CM_CASE_SUM ccs ON gcc.CONTRACT_ID = ccs.CONTRACT_ID ");
        sql.append("    WHERE gcc.SME_FLAG = 'N' AND (ccs.DISPLAY_FLAG = 'Y'  OR (ccs.DISPLAY_FLAG = 'N' AND ccs.OUTPUT_DATE >= SYSDATE - " + gracePeriodDays + ")) ");
        sql.append("  ) cs ");
        sql.append("  INNER JOIN BP_RELATIONSHIP br ");
        sql.append("    ON (br.BP_PRIMARY_ID = cs.PRIMARY_BP OR br.BP_SECONDARY_ID = cs.PRIMARY_BP) ");
        sql.append(") x ");
        sql.append("WHERE x.BUSINESS_PARTNER_ID IS NOT NULL");
        return sql.toString();
    }

    /**
     * 获取归档宽限期天数（与 WcsDbArchiveJob 取值口径一致，确保归档与白名单"对齐"）。
     * 宽限期不能小于默认值，避免误把仍在产生服务费用的合同剔除。
     */
    private int getGracePeriodDays() {
        try {
            String value = SysParamHandler.getInstance()
                    .getParamValueWithDefault(PARAM_GRACE_PERIOD_DAYS, String.valueOf(DEFAULT_GRACE_PERIOD_DAYS));
            return Math.max(Integer.parseInt(value.trim()), DEFAULT_GRACE_PERIOD_DAYS);
        } catch (Exception e) {
            logger.warn("获取归档宽限期参数失败，使用默认值: " + DEFAULT_GRACE_PERIOD_DAYS, e);
            return DEFAULT_GRACE_PERIOD_DAYS;
        }
    }

    /**
     * 并行对7张表进行白名单数据筛查和同步处理
     */
    private boolean syncBpTablesInParallel(int syncBatchSize) {
        logger.info("======== 步骤2: 并行对7张表进行白名单数据筛查和同步处理 ========");

        List<SyncThread> threads = new ArrayList<SyncThread>();
        Date bizDate = GacBatchHandler.getWcsCutOver().getCurrDate();

        // 启动所有同步线程
        for (String tableName : BP_TABLES) {
            boolean runFlag = GacBatchHandler.getInstance().checkJobHasBeanRun("dbSyncJob_" + tableName, bizDate);
            if (runFlag) {
                logger.info(tableName + " 表已同步成功，跳过启动同步线程");
                continue;
            }
            SyncThread thread = new SyncThread(tableName, syncBatchSize, bizDate);
            threads.add(thread);
            thread.start();
            logger.info("启动 " + tableName + " 表同步线程");
        }

        // 等待所有线程完成
        boolean allSuccess = true;
        for (SyncThread thread : threads) {
            try {
                thread.join();

                if (!thread.isSuccess()) {
                    logger.error(thread.getTableName() + " 表同步失败: " + thread.getErrorMessage());
                    this.addMessage(thread.getTableName() + " 表同步失败: " + thread.getErrorMessage());
                    allSuccess = false;
                }
            } catch (InterruptedException e) {
                logger.error("等待 " + thread.getTableName() + " 表同步线程完成时被中断", e);
                this.addMessage("等待 " + thread.getTableName() + " 表同步线程完成时被中断");
                allSuccess = false;
            }
        }

        return allSuccess;
    }

    /**
     * 同步单个BP表的数据
     * @return 同步成功返回实际同步条数（>=0），失败返回 -1
     */
    private int syncSingleBpTable(String tableName, int syncBatchSize) {
        try {
            logger.info("--- 开始同步 " + tableName + " 表 ---");

            // 1. 清理生产中间库中的表数据
            if (!cleanArchiveTable(tableName)) {
                logger.error("清理生产中间库 " + tableName + " 表失败");
                return -1;
            }

            // 2. 仅保留 JDBC 双端搬运实现。
            return syncDataWithJdbc(tableName, syncBatchSize);

        } catch (Exception e) {
            logger.error("同步 " + tableName + " 表失败", e);
            return -1;
        }
    }

    /**
     * 通过 JDBC 进行双端搬运：
     * - 源端（归档中间库）按白名单条件流式读取；
     * - 目标端（生产中间库）批量插入。
     * 该方式不经过 Hibernate Session，可避免 NonUniqueObjectException。
     */
    private int syncDataWithJdbc(final String tableName, final int batchSize) {
        try {
            final String filterSql = buildBpTableFilterSql(tableName);
            logger.info(tableName + " 表开始JDBC同步，批大小: " + batchSize);
            logger.info(tableName + " 表筛查SQL: " + filterSql);

            final List<Object[]> buffer = new ArrayList<Object[]>(batchSize);
            final String[] insertSqlHolder = new String[]{null};
            final int[] columnCountHolder = new int[]{0};
            final int[] counter = new int[]{0};

            JdbcTemplateEx.getInstanceWcsMdBackup().query(
                    filterSql,
                    new PreparedStatementSetter() {
                        public void setValues(PreparedStatement ps) throws SQLException {
                            ps.setFetchSize(DEFAULT_SCROLL_FETCH_SIZE);
                        }
                    },
                    new RowCallbackHandler() {
                        public void processRow(ResultSet rs) throws SQLException {
                            if (insertSqlHolder[0] == null) {
                                ResultSetMetaData meta = rs.getMetaData();
                                columnCountHolder[0] = meta.getColumnCount();
                                insertSqlHolder[0] = buildInsertSql(tableName, meta, columnCountHolder[0]);
                            }

                            Object[] row = new Object[columnCountHolder[0]];
                            for (int i = 1; i <= columnCountHolder[0]; i++) {
                                row[i - 1] = rs.getObject(i);
                            }
                            buffer.add(row);

                            if (buffer.size() >= batchSize) {
                                batchInsertRows(insertSqlHolder[0], buffer, columnCountHolder[0]);
                                counter[0] += buffer.size();
                                logger.info(tableName + " 表JDBC同步累计: " + counter[0] + " 条");
                                buffer.clear();
                            }
                        }
                    }
            );

            if (!buffer.isEmpty()) {
                batchInsertRows(insertSqlHolder[0], buffer, columnCountHolder[0]);
                counter[0] += buffer.size();
                buffer.clear();
            }

            logger.info(tableName + " 表JDBC同步完成，总记录数: " + counter[0]);
            return counter[0];
        } catch (Exception e) {
            logger.error(tableName + " 表JDBC同步失败", e);
            return -1;
        }
    }

    private String buildBpTableFilterSql(String tableName) {
        if ("BP_MAIN".equals(tableName)) {
            return buildBpMainFilterSql();
        }
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT DISTINCT t.* FROM ").append(tableName).append(" t ");
        sql.append("INNER JOIN (");
        sql.append("  SELECT DISTINCT BUSINESS_PARTNER_ID FROM PM_SYSNC_BP_TEMP");
        sql.append(") temp ON ").append(buildBpTableFilterCondition(tableName));
        return sql.toString();
    }

    /**
     * BP_MAIN 特殊筛查SQL：
     * 先计算需要保留的 BUSINESS_PARTNER_ID 集合，再与 BP_MAIN 做等值连接。
     * 该方式避免相关子查询 EXISTS，在大数据量下更容易命中索引。
     */
    private String buildBpMainFilterSql() {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT DISTINCT t.* FROM BP_MAIN t ");
        sql.append("INNER JOIN (");
        sql.append("  SELECT DISTINCT temp.BUSINESS_PARTNER_ID ");
        sql.append("  FROM PM_SYSNC_BP_TEMP temp ");
        sql.append("  UNION ");
        sql.append("  SELECT DISTINCT bb.BP_PRIMARY_ID AS BUSINESS_PARTNER_ID ");
        sql.append("  FROM BP_BANK bb ");
        sql.append("  INNER JOIN PM_SYSNC_BP_TEMP temp ");
        sql.append("    ON (bb.BUSINESS_PARTNER_ID = temp.BUSINESS_PARTNER_ID ");
        sql.append("        OR bb.BP_PRIMARY_ID = temp.BUSINESS_PARTNER_ID ");
        sql.append("        OR bb.BP_SECONDARY_ID = temp.BUSINESS_PARTNER_ID) ");
        sql.append("  UNION ");
        sql.append("  SELECT DISTINCT bb.BP_SECONDARY_ID AS BUSINESS_PARTNER_ID ");
        sql.append("  FROM BP_BANK bb ");
        sql.append("  INNER JOIN PM_SYSNC_BP_TEMP temp ");
        sql.append("    ON (bb.BUSINESS_PARTNER_ID = temp.BUSINESS_PARTNER_ID ");
        sql.append("        OR bb.BP_PRIMARY_ID = temp.BUSINESS_PARTNER_ID ");
        sql.append("        OR bb.BP_SECONDARY_ID = temp.BUSINESS_PARTNER_ID) ");
        sql.append(") temp ON t.BUSINESS_PARTNER_ID = temp.BUSINESS_PARTNER_ID");
        return sql.toString();
    }

    private String buildBpTableFilterCondition(String tableName) {
        if ("BP_EMPLOYMENT".equals(tableName)) {
            return "(t.BP_PRIMARY_ID = temp.BUSINESS_PARTNER_ID OR t.BP_SECONDARY_ID = temp.BUSINESS_PARTNER_ID)";
        } else if ("BP_BANK".equals(tableName)) {
            return "(t.BUSINESS_PARTNER_ID = temp.BUSINESS_PARTNER_ID "
                    + "OR t.BP_PRIMARY_ID = temp.BUSINESS_PARTNER_ID "
                    + "OR t.BP_SECONDARY_ID = temp.BUSINESS_PARTNER_ID)";
        } else if ("BP_MAIN".equals(tableName)
                || "BP_PHONE".equals(tableName)
                || "BP_EMAIL".equals(tableName)
                || "BP_INDIVIDUAL".equals(tableName)
                || "BP_OTHR_CNCT_PRSN".equals(tableName)) {
            return "t.BUSINESS_PARTNER_ID = temp.BUSINESS_PARTNER_ID";
        } else {
            throw new IllegalArgumentException("无法识别的表名: " + tableName);
        }
    }

    private String buildInsertSql(String tableName, ResultSetMetaData meta, int columnCount) throws SQLException {
        StringBuilder cols = new StringBuilder();
        StringBuilder vals = new StringBuilder();
        for (int i = 1; i <= columnCount; i++) {
            if (i > 1) {
                cols.append(", ");
                vals.append(", ");
            }
            cols.append(meta.getColumnName(i));
            vals.append("?");
        }
        return "INSERT INTO " + tableName + " (" + cols + ") VALUES (" + vals + ")";
    }

    private void batchInsertRows(final String insertSql, final List<Object[]> rows, final int columnCount) {
        if (rows == null || rows.isEmpty() || insertSql == null) {
            return;
        }
        JdbcTemplateEx.getInstanceWcsMd().batchUpdate(insertSql, new BatchPreparedStatementSetter() {
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                Object[] row = rows.get(i);
                for (int c = 0; c < columnCount; c++) {
                    ps.setObject(c + 1, row[c]);
                }
            }

            public int getBatchSize() {
                return rows.size();
            }
        });
    }

    /**
     * 清理生产中间库中的表数据
     */
    private boolean cleanArchiveTable(String tableName) {
        try {
            logger.info("开始清理生产中间库 " + tableName + " 表数据");

            // 构建清理SQL - 使用TRUNCATE清空表
            String deleteSql = "TRUNCATE TABLE " + tableName;
            // 执行清理操作
            JdbcTemplateEx.getInstanceWcsMd().execute(deleteSql);

            logger.info("成功清理生产中间库 " + tableName + " 表数据");
            return true;

        } catch (Exception e) {
            logger.error("清理生产中间库 " + tableName + " 表数据失败", e);
            return false;
        }
    }

    /**
     * 获取同步批量大小
     */
    private int getSyncBatchSize() {
        // TODO: 从配置文件或数据库获取
        return DEFAULT_SYNC_BATCH_SIZE;
    }

    /**
     * 读取系统参数判断是否执行WCS中间库数据同步任务
     * 默认执行：参数不存在、为空或异常时都返回true
     */
    private boolean shouldRunWcsMdSyncJob() {
        try {
            String enableStr = SysParamHandler.getInstance().getParamValueDbWithDefault(WCS_MD_SYNC_ENABLE_PARAM, "Y");
            String normalized = enableStr.trim().toUpperCase();
            if ("N".equals(normalized)) {
                return false;
            }
            if ("Y".equals(normalized)) {
                return true;
            }
            logger.warn("系统参数 " + WCS_MD_SYNC_ENABLE_PARAM + " 值不合法: " + enableStr + "，按默认执行处理");
            return true;
        } catch (Exception e) {
            logger.warn("读取系统参数 " + WCS_MD_SYNC_ENABLE_PARAM + " 失败，按默认执行处理", e);
            return true;
        }
    }

    /**
     * 同步线程类
     */
    private class SyncThread extends Thread {
        private final String tableName;
        private final int syncBatchSize;
        private final Date bizDate;
        private boolean success = false;
        private int syncedCount = 0;
        private String errorMessage = null;

        public SyncThread(String tableName, int syncBatchSize, Date bizDate) {
            this.tableName = tableName;
            this.syncBatchSize = syncBatchSize;
            this.bizDate = bizDate;
            this.setName("SyncThread-" + tableName);
        }

        @Override
        public void run() {
            try {
                Calendar calStart = Calendar.getInstance();
                int count = syncSingleBpTable(tableName, syncBatchSize);
                Calendar calEnd = Calendar.getInstance();
                if (count >= 0) {
                    this.syncedCount = count;
                    this.success = true;
                    logger.info(this.tableName + " 表同步成功，条数: " + this.syncedCount);
                    WcsmdDbSyncJob.this.addMessage(this.tableName + " 表同步成功，条数: " + this.syncedCount);
                    BatchRunListener.updateGacDataTaskLog(HibernateTemplateEx.getInstance(),
                            "dbSyncJob_" + this.tableName, this.bizDate, calStart, calEnd,
                            "同步条数: " + this.syncedCount);
                } else {
                    this.success = false;
                }
            } catch (Exception e) {
                this.errorMessage = e.getMessage();
                this.success = false;
            }
        }

        public boolean isSuccess() {
            return success;
        }

        public int getSyncedCount() {
            return syncedCount;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public String getTableName() {
            return tableName;
        }

    }
}