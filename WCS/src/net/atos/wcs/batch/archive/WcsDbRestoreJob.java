package net.atos.wcs.batch.archive;

import com.atos.batch.BatchRunListener;
import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.batch.archive.handler.ArchiveHandlerRegistry;
import net.atos.wcs.batch.archive.handlerjdbc.ArchiveHandlerInitializer;
import net.atos.wcs.entity.archive.SmArchiveCaseStatus;
import net.atos.wcs.entity.archive.SmArchiveRestoreCaseTemp;
import org.apache.log4j.Logger;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;
import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * WCS数据库恢复任务
 * 实现单案件循环恢复功能，与归档流程相反：从归档库恢复数据到WCS生产库
 */
public class WcsDbRestoreJob extends JobTask implements GacBatchConstants {

    private static final Logger logger = Logger.getLogger(WcsDbRestoreJob.class);

    // 配置参数
    private static final int DEFAULT_RESTORE_LIMIT = 1000;  // 默认恢复数量

    private String currentBatchId;

    // 静态初始化块，切换到 JDBC 版处理器实现（与归档共用同一套 Handler）
    static {
        ArchiveHandlerInitializer.initializeHandlers();
    }

    /**
     * 非web应用调用此函数开始任务
     */
    public void wcsRestoreJob(ApplicationContext ctx) throws Exception {
        this.setSeq(3014);
        this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
        this.setTaskKey(GacBatchConstants.JOB_WCS_DB_RESTORE);
        this.setTaskName(GacBatchConstants.JOB_WCS_DB_RESTORE);

        BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_WCS_DB_RESTORE,
                SchedulerConstant.JOB_STATUS_RUNNING, "1");
        run(null);

        BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_WCS_DB_RESTORE,
                SchedulerConstant.JOB_STATUS_STOPPED, "2");
    }

    @Override
    public void run(JobExecutionContext context) throws Exception {
        logger.info("=== WCS数据库恢复任务开始 ===");
        this.addMessage("WCS数据库恢复任务开始");

        try {
            // 生成批次ID
            currentBatchId = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
            logger.info("恢复批次ID: " + currentBatchId);
            this.addMessage("恢复批次ID: " + currentBatchId);

            // 执行单案件循环恢复流程
            boolean result = executeSingleCaseRestoreProcess();

            logger.info("=== WCS数据库恢复任务完成，结果: " + (result ? "成功" : "失败") + " ===");
            this.addMessage("WCS数据库恢复任务完成，结果: " + (result ? "成功" : "失败"));

            if (!result) {
                throw new RuntimeException("WCS数据库恢复任务执行失败，需要终止作业！");
            }

        } catch (Exception e) {
            logger.error("恢复任务执行异常", e);
            this.addMessage("恢复任务执行异常");
            throw e;
        }
    }

    @Override
    public void rollBack(JobExecutionContext context) throws Exception {
        // 回滚操作实现
        logger.info("恢复任务回滚开始");
        // TODO: 实现具体的回滚逻辑
        logger.info("恢复任务回滚完成");
    }

    /**
     * 执行单案件循环恢复流程
     */
    private boolean executeSingleCaseRestoreProcess() {
        try {
            logger.info("================== 开始单案件循环恢复流程 ==================");

            // 1. 查询待恢复合同清单并写入临时表
            populateRestoreCaseTemp();

            // 2. 查询待恢复合同清单
            List<SmArchiveRestoreCaseTemp> contractsForRestoreList = getContractsForRestore();
            if (contractsForRestoreList == null || contractsForRestoreList.isEmpty()) {
                logger.info("没有需要恢复的案件");
                this.addMessage("没有需要恢复的案件");
                return true;
            }
            logger.info("查询到待恢复案件数量: " + contractsForRestoreList.size());
            this.addMessage("查询到待恢复案件数量: " + contractsForRestoreList.size());

            // 3. 获取归档处理器注册器并设置批次ID
            ArchiveHandlerRegistry registry = ArchiveHandlerRegistry.getInstance();
            registry.setCurrentBatchId(currentBatchId);
            registry.setRestoreType("BATCH");

            logger.info("注册的恢复处理器数量: " + registry.getHandlerCount());
            this.addMessage("注册的恢复处理器数量: " + registry.getHandlerCount());

            // 4. 单个合同循环恢复
            int successCount = 0;
            int failCount = 0;

            for (int i = 0; i < contractsForRestoreList.size(); i++) {
                SmArchiveRestoreCaseTemp contract = contractsForRestoreList.get(i);
                logger.info("======== 处理案件 " + (i + 1) + "/" + contractsForRestoreList.size() + ": " + contract.getCaseId() + " ========");

                try {
                    // 创建案件恢复状态记录
                    SmArchiveCaseStatus caseStatus = createCaseRestoreStatus(contract);

                    // 执行单案件恢复
                    ArchiveHandlerRegistry.RestoreResult result = registry.executeRestoreBySingleCase(
                            contract.getCaseId(), contract.getContractNo(), contract.getContractId());

                    if (result.isAllSuccess()) {
                        successCount++;
                        updateCaseRestoreStatusSuccess(caseStatus);
                        logger.info("案件 " + contract.getCaseId() + " 恢复成功");
                    } else {
                        failCount++;
                        updateCaseRestoreStatusFailed(caseStatus, "部分表恢复失败: " + result.toString());
                        logger.error("案件 " + contract.getCaseId() + " 恢复失败: " + result.toString());

                        // 按需求，任意表的异常终止，整个job都将终止
                        logger.error("检测到表恢复失败，终止整个恢复任务");
                        this.addMessage("检测到表恢复失败，终止整个恢复任务，失败案件ID: " + contract.getCaseId());
                        return false;
                    }

                } catch (Exception e) {
                    failCount++;
                    logger.error("案件 " + contract.getCaseId() + " 恢复异常", e);

                    // 任意异常都终止整个job
                    logger.error("检测到恢复异常，终止整个恢复任务");
                    this.addMessage("检测到恢复异常，终止整个恢复任务，异常案件ID: " + contract.getCaseId());
                    return false;
                }
            }

            // 5. 输出恢复汇总结果
            logger.info("=============== 恢复流程完成汇总 ===============");
            logger.info("总案件数: " + contractsForRestoreList.size());
            logger.info("成功案件数: " + successCount);
            logger.info("失败案件数: " + failCount);
            logger.info("成功率: " + String.format("%.2f", (double) successCount / contractsForRestoreList.size() * 100) + "%");
            logger.info("===============================================");
            this.addMessage("恢复汇总 - 总案件数: " + contractsForRestoreList.size() +
                    ", 成功: " + successCount + ", 失败: " + failCount);

            return failCount == 0; // 只有全部成功才返回true

        } catch (Exception e) {
            logger.error("执行单案件循环恢复流程失败", e);
            this.addMessage("执行单案件循环恢复流程失败");
            return false;
        }
    }

    /**
     * 查询待恢复合同清单
     */
    private List<SmArchiveRestoreCaseTemp> getContractsForRestore() {
        SQL sql = new SQL("from SmArchiveRestoreCaseTemp");
        List<SmArchiveRestoreCaseTemp> list = HibernateTemplateEx.getInstanceBackup().findByHQL(sql);
        return list;
    }

    /**
     * 查询待恢复合同清单并写入临时表
     */
    private void populateRestoreCaseTemp() {
        try {
            logger.info("======== 步骤1: 查询待恢复合同清单并写入临时表 ========");

            // 1. 先清空临时表
            truncateRestoreCaseTemp();

            // 2. 从归档库查询待恢复合同清单
            String selectSql = buildRestoreCaseQuery();
            logger.info("查询归档库待恢复合同SQL: " + selectSql);

            // 从归档库查询待恢复合同数据
            List<Map<String, Object>> restoreData = JdbcTemplateEx.getInstance().queryForList(selectSql);
            logger.info("从归档库查询到待恢复合同记录数: " + restoreData.size());
            this.addMessage("从归档库查询到待恢复合同记录数: " + restoreData.size());

            // 3. 批量插入到生产库临时表
            if (!restoreData.isEmpty()) {
                String insertSql = "INSERT INTO SM_ARCHIVE_RESTORE_CASE_TEMP (CASE_ID, CONTRACT_NO, CONTRACT_ID, CREATE_TIME) VALUES (?, ?, ?, SYSDATE)";
                int insertedCount = 0;
                for (Map<String, Object> record : restoreData) {
                    Object[] params = new Object[]{
                        record.get("CASE_ID"),
                        record.get("CONTRACT_NO"),
                        record.get("CONTRACT_ID")
                    };
                    JdbcTemplateEx.getInstance4SecondDB().update(insertSql, params);
                    insertedCount++;
                }
                this.addMessage("待恢复清单写入临时表完成，写入记录数: " + insertedCount);
            } else {
                this.addMessage("待恢复清单为空，未写入临时表");
            }

        } catch (Exception e) {
            logger.error("填充恢复案件临时表失败", e);
            this.addMessage("填充恢复案件临时表失败");
            throw new RuntimeException("填充恢复案件临时表失败", e);
        }
    }

    /**
     * 清空恢复案件临时表
     */
    private void truncateRestoreCaseTemp() {
        try {
            logger.info("清空恢复案件临时表 SM_ARCHIVE_RESTORE_CASE_TEMP");

            JdbcTemplateEx.getInstance4SecondDB().execute("TRUNCATE TABLE SM_ARCHIVE_RESTORE_CASE_TEMP");

            logger.info("临时表清空完成");

        } catch (Exception e) {
            logger.error("清空恢复案件临时表失败", e);
            throw new RuntimeException("清空恢复案件临时表失败", e);
        }
    }

    /**
     * 构建恢复案件查询SQL
     */
    private String buildRestoreCaseQuery() {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT CCS.CASE_ID, CCS.CONTRACT_NO, CCS.CONTRACT_ID, SYSDATE ");
        sql.append("FROM CM_CASE_SUM CCS, SM_ARCHIVE_CASE_STATUS SACS ");
        sql.append("WHERE CCS.DISPLAY_FLAG = 'Y' ");
        sql.append("AND CCS.CONTRACT_ID = SACS.CONTRACT_ID ");
        // 允许恢复最后一次归档成功，或最后一次恢复未成功的案件
        sql.append("AND (SACS.LAST_ARCHIVE_RESTORE_FLAG = 'ARCHIVE' " +
            "OR (SACS.LAST_ARCHIVE_RESTORE_FLAG = 'RESTORE' AND (SACS.RESTORE_STATUS IS NULL OR SACS.RESTORE_STATUS <> 'SUCCESS'))) ");


        return sql.toString();
    }

    /**
     * 创建案件恢复状态记录
     */
    private SmArchiveCaseStatus createCaseRestoreStatus(SmArchiveRestoreCaseTemp contract) {
        SmArchiveCaseStatus caseStatus = new SmArchiveCaseStatus();
        caseStatus.setCaseId(contract.getCaseId());
        caseStatus.setContractId(contract.getContractId());
        caseStatus.setContractNo(contract.getContractNo());
        caseStatus.setLastArchiveRestoreFlag("RESTORE");
        caseStatus.setRestoreStatus("RUNNING");
        Date date = new Date();
        caseStatus.setArchiveRestoreDate(date);
        caseStatus.setCreateTime(date);
        caseStatus.setUpdateTime(date);

        HibernateTemplateEx.getInstance().saveOrUpdate(caseStatus);
        return caseStatus;
    }

    /**
     * 更新案件恢复状态为成功
     */
    private void updateCaseRestoreStatusSuccess(SmArchiveCaseStatus caseStatus) {
        caseStatus.setRestoreStatus("SUCCESS");
        Date date = new Date();
        caseStatus.setLastArchiveRestoreFlag("RESTORE");
        caseStatus.setRestoreType("BATCH");  // 设置为批量恢复
        caseStatus.setUpdateTime(date);
        caseStatus.setLastRestoreTime(date);
        HibernateTemplateEx.getInstance().update(caseStatus);
    }

    /**
     * 更新案件恢复状态为失败
     */
    private void updateCaseRestoreStatusFailed(SmArchiveCaseStatus caseStatus, String errorMsg) {
        caseStatus.setLastArchiveRestoreFlag("RESTORE");
        caseStatus.setRestoreStatus("FAILED");
        if (errorMsg != null && errorMsg.length() > 500) {
            caseStatus.setRemark(errorMsg.substring(0, 500));
        } else {
            caseStatus.setRemark(errorMsg);
        }
        Date date = new Date();
        caseStatus.setUpdateTime(date);
        caseStatus.setLastRestoreTime(date);
        HibernateTemplateEx.getInstance().update(caseStatus);
    }

    /**
     * 获取恢复数量限制
     */
    private int getRestoreLimit() {
        // TODO: 从配置文件或数据库获取
        return DEFAULT_RESTORE_LIMIT;
    }
}
