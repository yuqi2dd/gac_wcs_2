package net.atos.wcs.batch.archive;

import com.atos.batch.BatchRunListener;
import net.atos.wcs.batch.GacBatchHandler;
import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.batch.archive.handler.ArchiveHandlerRegistry;
import net.atos.wcs.batch.archive.handlerjdbc.ArchiveHandlerInitializer;
import net.atos.wcs.entity.archive.SmArchiveCaseStatus;
import net.atos.wcs.entity.archive.SmArchiveCaseTemp;
import org.apache.log4j.Logger;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;
import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.generated.CutOver;
import workbench.entities.generated.JobTaskInfo;
import workbench.entities.generated.JobTaskInfoId;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;
import workbench.functions.sys.SysParamHandler;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * WCS数据库归档任务 - 新版本
 * 实现单案件循环归档功能，支持串行/并行处理
 */
public class WcsDbArchiveJob extends JobTask implements GacBatchConstants {

    private static final Logger logger = Logger.getLogger(WcsDbArchiveJob.class);

    // 配置参数
    private static final int DEFAULT_ARCHIVE_LIMIT = 5000;  // 默认归档数量
    private static final int DEFAULT_GRACE_PERIOD_DAYS = 60;  // 默认宽限期0天
    private static final String PARAM_ARCHIVE_LIMIT = "ARCHIVE_LIMIT";
    private static final String PARAM_GRACE_PERIOD_DAYS = "ARCHIVE_GRACE_DAYS";

    private String currentBatchId;
    private boolean stoppedByUser = false;

    // 静态初始化块，切换到 JDBC 版处理器实现
    static {
        ArchiveHandlerInitializer.initializeHandlers();
    }

    /**
     * 非web应用调用此函数开始任务
     *
     * @param ctx
     * @throws Exception
     */
    public void wcsArchiveJob(ApplicationContext ctx) throws Exception {
        this.setSeq(3013);
        this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
        this.setTaskKey(GacBatchConstants.JOB_WCS_DB_ARCHIVE);
        this.setTaskName(GacBatchConstants.JOB_WCS_DB_ARCHIVE);

        BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_WCS_DB_ARCHIVE,
                SchedulerConstant.JOB_STATUS_RUNNING, "1");
        run(null);

        BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_WCS_DB_ARCHIVE,
                SchedulerConstant.JOB_STATUS_STOPPED, "2");
    }

    @Override
    public void run(JobExecutionContext context) throws Exception {
        logger.info("=== WCS数据库归档任务开始 ===");
        this.addMessage("WCS数据库归档任务开始");
        this.stoppedByUser = false;

        try {
            // 生成批次ID
            currentBatchId = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
            logger.info("归档批次ID: " + currentBatchId);
            this.addMessage("归档批次ID: " + currentBatchId);

            // 获取配置参数
            int archiveLimit = getArchiveLimit();
            int gracePeriodDays = getGracePeriodDays();

            logger.info("归档配置 - 数量限制: " + archiveLimit + ", 宽限期: " + gracePeriodDays + "天");
            this.addMessage("归档配置 - 数量限制: " + archiveLimit + ", 宽限期: " + gracePeriodDays + "天");

            // 执行单案件循环归档流程
            boolean result = executeSingleCaseArchiveProcess(archiveLimit, gracePeriodDays);

            String finalStatus = stoppedByUser ? "手动停止" : (result ? "成功" : "失败");
            logger.info("=== WCS数据库归档任务完成，结果: " + finalStatus + " ===");
            this.addMessage("WCS数据库归档任务完成，结果: " + finalStatus);

        } catch (Exception e) {
            logger.error("归档任务执行异常", e);
            this.addMessage("归档任务执行异常");
            throw e;
        }
    }

    @Override
    public void rollBack(JobExecutionContext context) throws Exception {
        // 回滚操作实现
        logger.info("归档任务回滚开始");
        // TODO: 实现具体的回滚逻辑
        logger.info("归档任务回滚完成");
    }

    /**
     * 执行单案件循环归档流程
     */
    private boolean executeSingleCaseArchiveProcess(int archiveLimit, int gracePeriodDays) {
        try {
            logger.info("================== 开始单案件循环归档流程 ==================");

            // 1. 查询待归档合同清单并写入临时表
            populateArchiveCaseTemp(archiveLimit, gracePeriodDays);

            // 2. 查询待归档合同清单
            List<SmArchiveCaseTemp> contractsForArchiveList = getContractsForArchive();
            if (contractsForArchiveList == null || contractsForArchiveList.isEmpty()) {
                logger.info("没有需要归档的案件");
                this.addMessage("没有需要归档的案件");
                return true;
            }
            logger.info("查询到待归档案件数量: " + contractsForArchiveList.size());
            this.addMessage("查询到待归档案件数量: " + contractsForArchiveList.size());


            // 2. 获取归档处理器注册器并设置批次ID
            ArchiveHandlerRegistry registry = ArchiveHandlerRegistry.getInstance();
            registry.setCurrentBatchId(currentBatchId);
            registry.setArchiveType("BATCH");

            logger.info("注册的归档处理器数量: " + registry.getHandlerCount());
            this.addMessage("注册的归档处理器数量: " + registry.getHandlerCount());

            // 3. 单个合同循环归档
            int successCount = 0;
            int failCount = 0;

            for (int i = 0; i < contractsForArchiveList.size(); i++) {
                if (isStopRequested()) {
                    stoppedByUser = true;
                    logger.warn("检测到归档任务停止状态，停止后续案件归档。已处理: " + (successCount + failCount) + "/" + contractsForArchiveList.size());
                    this.addMessage("检测到停止指令，归档任务已停止后续处理");
                    break;
                }

                SmArchiveCaseTemp contract = contractsForArchiveList.get(i);
                logger.info("======== 处理案件 " + (i + 1) + "/" + contractsForArchiveList.size() + ": " + contract.getCaseId() + " ========");

                try {
                    // 创建案件归档状态记录
                    SmArchiveCaseStatus caseStatus = createCaseArchiveStatus(contract);

                    // 执行单案件归档
                    ArchiveHandlerRegistry.ArchiveResult result = registry.executeArchiveBySingleCase(
                            contract.getCaseId(), contract.getContractNo(), contract.getContractId());

                    if (result.isAllSuccess()) {
                        successCount++;
                        updateCaseArchiveStatusSuccess(caseStatus);
                        logger.info("案件 " + contract.getCaseId() + " 归档成功");
                    } else {
                        failCount++;
                        updateCaseArchiveStatusFailed(caseStatus, "部分表归档失败: " + result.toString());
                        logger.error("案件 " + contract.getCaseId() + " 归档失败: " + result.toString());
                    }

                } catch (Exception e) {
                    failCount++;
                    logger.error("? 案件 " + contract.getCaseId() + " 归档异常", e);
                }

            }

            // 4. 输出归档汇总结果
            logger.info("=============== 归档流程完成汇总 ===============");
            logger.info("总案件数: " + contractsForArchiveList.size());
            logger.info("成功案件数: " + successCount);
            logger.info("失败案件数: " + failCount);
            logger.info("成功率: " + String.format("%.2f", (double) successCount / contractsForArchiveList.size() * 100) + "%");
            logger.info("===============================================");
            this.addMessage("归档汇总 - 总案件数: " + contractsForArchiveList.size() +
                    ", 成功: " + successCount + ", 失败: " + failCount);

            // 手动停止不视为失败；未手动停止时按失败数量判断。
            return stoppedByUser || failCount == 0;

        } catch (Exception e) {
            logger.error("执行单案件循环归档流程失败", e);
            this.addMessage("执行单案件循环归档流程失败");
            return false;
        }
    }

    /**
     * 查询待归档合同清单
     */
    private List<SmArchiveCaseTemp> getContractsForArchive() {
        SQL sql = new SQL("from SmArchiveCaseTemp");
        List<SmArchiveCaseTemp> list = HibernateTemplateEx.getInstance().findByHQL(sql);
        return list;
    }

    /**
     * 查询待归档合同清单并写入临时表
     *
     * @param archiveLimit    归档数量限制
     * @param gracePeriodDays 宽限期天数
     * @return 写入临时表的记录数
     */
    private void populateArchiveCaseTemp(int archiveLimit, int gracePeriodDays) {
        try {
            logger.info("======== 步骤1: 查询待归档合同清单并写入临时表 ========");

            // 1. 先清空临时表
            truncateArchiveCaseTemp();

            // 2. 查询待归档合同清单
            String sql = buildArchiveCaseQuery(archiveLimit, gracePeriodDays);
            String insertSql = "INSERT INTO SM_ARCHIVE_CASE_TEMP (CASE_ID, CONTRACT_NO, CONTRACT_ID, CREATE_TIME) " +sql;
            logger.info("查询并写入临时表SQL: " + insertSql);

            // 3. 执行查询并写入临时表
            JdbcTemplateEx.getInstance().execute(insertSql);
            this.addMessage("待归档案件清单已写入临时表，计划归档上限: " + archiveLimit);

        } catch (Exception e) {
            logger.error("填充归档案件临时表失败", e);
            this.addMessage("填充归档案件临时表失败");
            throw new RuntimeException("填充归档案件临时表失败", e);
        }
    }

    /**
     * 清空归档案件临时表
     */
    private void truncateArchiveCaseTemp() {
        try {
            logger.info("清空归档案件临时表 SM_ARCHIVE_CASE_TEMP");

            JdbcTemplateEx.getInstance().execute("TRUNCATE TABLE SM_ARCHIVE_CASE_TEMP");

            logger.info("临时表清空完成");

        } catch (Exception e) {
            logger.error("清空归档案件临时表失败", e);
            throw new RuntimeException("清空归档案件临时表失败", e);
        }
    }

    /**
     * 构建归档案件查询SQL
     */
    private String buildArchiveCaseQuery(int archiveLimit, int gracePeriodDays) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT CASE_ID, CONTRACT_NO, CONTRACT_ID, SYSDATE ");
        sql.append("FROM CM_CASE_SUM CCS ");
        sql.append("WHERE DISPLAY_FLAG = 'N' AND SME_FLAG = 'N' ");

        if (gracePeriodDays < 0) {
            logger.warn("宽限期天数为负数，按60天处理: " + gracePeriodDays);
            gracePeriodDays = DEFAULT_GRACE_PERIOD_DAYS;
        }
        sql.append("AND OUTPUT_DATE <= SYSDATE - ").append(gracePeriodDays).append(" ");
        sql.append("AND NOT EXISTS (SELECT 1 FROM SM_ARCHIVE_CASE_STATUS SACS " +
                "WHERE SACS.CASE_ID = CCS.CASE_ID " +
                "AND SACS.LAST_ARCHIVE_RESTORE_FLAG ='ARCHIVE' " +
                "AND ARCHIVE_STATUS ='SUCCESS') ORDER BY OUTPUT_DATE ASC ");
        sql.append("FETCH FIRST ").append(archiveLimit).append(" ROWS ONLY");

        return sql.toString();
    }

    /**
     * 创建案件归档状态记录
     */
    private SmArchiveCaseStatus createCaseArchiveStatus(SmArchiveCaseTemp contract) {
        SmArchiveCaseStatus caseStatus = new SmArchiveCaseStatus();
        caseStatus.setCaseId(contract.getCaseId());
        caseStatus.setContractId(contract.getContractId());
        caseStatus.setContractNo(contract.getContractNo());
        caseStatus.setLastArchiveRestoreFlag("ARCHIVE");
        caseStatus.setArchiveStatus("RUNNING");
        Date date = new Date();
        caseStatus.setArchiveRestoreDate(date);
        caseStatus.setCreateTime(date);
        caseStatus.setUpdateTime(date);

        HibernateTemplateEx.getInstance().saveOrUpdate(caseStatus);
        return caseStatus;
    }

    /**
     * 更新案件归档状态为成功
     */
    private void updateCaseArchiveStatusSuccess(SmArchiveCaseStatus caseStatus) {
        caseStatus.setArchiveStatus("SUCCESS");
        Date date = new Date();
        caseStatus.setLastArchiveRestoreFlag("ARCHIVE");
        caseStatus.setLastArchiveTime(date);
        caseStatus.setUpdateTime(date);
        HibernateTemplateEx.getInstance().update(caseStatus);
    }

    /**
     * 更新案件归档状态为失败
     */
    private void updateCaseArchiveStatusFailed(SmArchiveCaseStatus caseStatus, String errorMsg) {
        caseStatus.setArchiveStatus("FAILED");
        if (errorMsg != null && errorMsg.length() > 500) {
            caseStatus.setRemark(errorMsg.substring(0, 500));
        } else {
            caseStatus.setRemark(errorMsg);
        }
        Date date = new Date();
        caseStatus.setUpdateTime(date);
        HibernateTemplateEx.getInstance().update(caseStatus);
    }



    /**
     * 获取归档数量限制
     */
    private int getArchiveLimit() {
        try {
            String value = SysParamHandler.getInstance()
                    .getParamValueWithDefault(PARAM_ARCHIVE_LIMIT, String.valueOf(DEFAULT_ARCHIVE_LIMIT));
            return Integer.parseInt(value.trim());
        } catch (Exception e) {
            logger.warn("获取归档数量限制参数失败，使用默认值: " + DEFAULT_ARCHIVE_LIMIT, e);
            return DEFAULT_ARCHIVE_LIMIT;
        }
    }

    /**
     * 获取归档宽限期天数
     */
    private int getGracePeriodDays() {
        try {
            String value = SysParamHandler.getInstance()
                    .getParamValueWithDefault(PARAM_GRACE_PERIOD_DAYS, String.valueOf(DEFAULT_GRACE_PERIOD_DAYS));
            // 宽限期天数不能小于默认值60 ,出催30天内还产生服务费用，留一定的冗余时间
            return Math.max(Integer.parseInt(value.trim()), DEFAULT_GRACE_PERIOD_DAYS);
        } catch (Exception e) {
            logger.warn("获取归档宽限期参数失败，使用默认值: " + DEFAULT_GRACE_PERIOD_DAYS, e);
            return DEFAULT_GRACE_PERIOD_DAYS;
        }
    }

    /**
     * 通过任务状态判断是否请求停止。
     */
    private boolean isStopRequested() {
        try {
            CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
            JobTaskInfoId jobTaskInfoId = new JobTaskInfoId(TfsBatchConstants.BATCH_DAY_OPEN,
                    wcsCutOver.getCurrDate(), GacBatchConstants.JOB_WCS_DB_ARCHIVE);
            JobTaskInfo jobTaskInfo = (JobTaskInfo) HibernateTemplateEx.getInstance().get(JobTaskInfo.class, jobTaskInfoId);
            if (jobTaskInfo == null) {
                return false;
            }
            String status = jobTaskInfo.getStatus();
            return SchedulerConstant.JOB_STATUS_STOPPED.equals(status) || TASK_STATUS_STOPPED.equals(status);
        } catch (Exception e) {
            logger.warn("检查归档任务停止状态失败，忽略本次检查", e);
            return false;
        }
    }

}
