package net.atos.wcs.batch.outAutoAssign;

import com.atos.batch.BatchRunListener;
import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.outAutoAssign.OutAutoAssignConf;
import net.atos.wcs.entity.outAutoAssign.OutAutoAssignOca;
import org.apache.log4j.Logger;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;
import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * 外包自动派案作业
 * 根据配置的规则自动将案件分配给合适的外包机构
 */
public class OutAutoAssignJob extends JobTask implements GacBatchConstants {

    private static Logger logger = Logger.getLogger(OutAutoAssignJob.class);

    // 缓存管理器
    private OutAutoAssignCacheManager cacheManager = OutAutoAssignCacheManager.getInstance();

    // 业务服务类
    private OutAutoAssignService assignService;

    // 通知服务类
    private AutoAssignNotificationService notificationService;

    /**
     * 非web应用调用此函数开始任务
     *
     * @param ctx
     * @throws Exception
     */
    public void outAutoAssignJob(ApplicationContext ctx) throws Exception {
        this.setSeq(3012);
        this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
        this.setTaskKey(GacBatchConstants.JOB_OUT_AUTO_ASSIGN);
        this.setTaskName(GacBatchConstants.JOB_OUT_AUTO_ASSIGN);

        BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_OUT_AUTO_ASSIGN,
                SchedulerConstant.JOB_STATUS_RUNNING, "1");
        run(null);

        BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_OUT_AUTO_ASSIGN,
                SchedulerConstant.JOB_STATUS_STOPPED, "2");
    }

    @Override
    public void run(JobExecutionContext context) throws Exception {
        logger.info("开始执行外包自动派案作业");
        this.addMessage("开始执行外包自动派案作业");

        // 使用缓存管理器初始化所有缓存
        cacheManager.initializeAllCaches();
        logDefaultCountMaps("缓存初始化后");

        // 初始化业务服务类
        assignService = new OutAutoAssignService(cacheManager);
        notificationService = new AutoAssignNotificationService(cacheManager);

        // 获取待派案列表（数量由系统参数OUT_ASSIGN_CASE_CNT控制，默认0，9999999表示全量）
        List<?> autoAssignList = assignService.getAutoAssignList();
        logger.info("待派案案件数量: " + autoAssignList.size());
        this.addMessage("待派案案件数量: " + autoAssignList.size());

        // 获取有效的派案规则和机构配置
        final List<OutAutoAssignConf> confList = getActiveAssignConfigs();
        final List<OutAutoAssignOca> ocaList = getActiveOcaConfigs();
        this.addMessage("有效派案规则数: " + confList.size() + ", 有效机构配置数: " + ocaList.size());

        // 多线程处理待派案，但机构选择和统计缓存维护在服务层做串行保护。
        int successCount = 0;
        int failureCount = 0;
        ExecutorService executor = Executors.newFixedThreadPool(5);
        List<Future<CaseExecutionResult>> futures = new ArrayList<Future<CaseExecutionResult>>();

        try {
            for (int i = 0; i < autoAssignList.size(); i++) {
                final Object obj = autoAssignList.get(i);
                futures.add(executor.submit(new Callable<CaseExecutionResult>() {
                    public CaseExecutionResult call() {
                        try {
                            boolean result = assignService.processAssignmentCase(obj, confList, ocaList);
                            return CaseExecutionResult.success(obj, result);
                        } catch (Exception e) {
                            return CaseExecutionResult.failure(obj, e);
                        }
                    }
                }));
            }

            for (Future<CaseExecutionResult> future : futures) {
                try {
                    CaseExecutionResult result = future.get();
                    if (result.success) {
                        successCount++;
                    } else {
                        failureCount++;
                        logCaseFailure(result.caseObj, result.exception);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    failureCount++;
                    logger.error("等待自动派案线程完成时被中断", e);
                } catch (ExecutionException e) {
                    failureCount++;
                    logger.error("自动派案线程执行异常", e);
                }
            }
        } finally {
            executor.shutdown();
        }

        logger.info("外包自动派案作业执行完成 - 总案件数: " + autoAssignList.size() +
                ", 成功处理: " + successCount +
                ", 失败处理: " + failureCount);
        this.addMessage("外包自动派案作业执行完成 - 总案件数: " + autoAssignList.size() +
                ", 成功处理: " + successCount +
                ", 失败处理: " + failureCount);

        // 发送派案成功的消息通知
        if (successCount > 0) {
            try {
                this.addMessage("开始发送自动派案通知，成功案件数: " + successCount);
                notificationService.sendAutoAssignNotifications();
                this.addMessage("自动派案通知发送完成");
            } catch (Exception e) {
                logger.error("发送自动派案消息通知失败", e);
                this.addMessage("自动派案通知发送失败: " + e.getMessage());
            }
        }

        logDefaultCountMaps("作业结束清理前");

        // 清理缓存，避免影响下次执行
        cacheManager.clearAllCaches();
        cacheManager.clearSuccessfulAssignments();
    }

    private void logDefaultCountMaps(String stage) {
        Map<String, Integer> monthlyDefaultCountMap = cacheManager.getDefaultCountMap("CURRENT_MONTH");
        Map<String, Integer> dailyDefaultCountMap = cacheManager.getDefaultCountMap("CURRENT_DAY");
        Map<String, BigDecimal> monthlyDefaultAmountMap = cacheManager.getDefaultAmountMap("CURRENT_MONTH");
        Map<String, BigDecimal> dailyDefaultAmountMap = cacheManager.getDefaultAmountMap("CURRENT_DAY");
        logger.info(stage + " monthlyDefaultCountMap size=" + monthlyDefaultCountMap.size()
                + ", data=" + monthlyDefaultCountMap);
        logger.info(stage + " dailyDefaultCountMap size=" + dailyDefaultCountMap.size()
                + ", data=" + dailyDefaultCountMap);
        logger.info(stage + " monthlyDefaultAmountMap size=" + monthlyDefaultAmountMap.size()
                + ", data=" + monthlyDefaultAmountMap);
        logger.info(stage + " dailyDefaultAmountMap size=" + dailyDefaultAmountMap.size()
                + ", data=" + dailyDefaultAmountMap);
    }

    private void logCaseFailure(Object obj, Exception e) {
        try {
            Object[] object = (Object[]) obj;
            CaseSumNew caseSum = (CaseSumNew) object[0];
            logger.error("处理案件失败 - 案件ID: " + caseSum.getCaseId() +
                    ", 合同号: " + caseSum.getContractNo() +
                    ", 错误信息: " + (e != null ? e.getMessage() : "处理返回失败"), e);
        } catch (Exception ex) {
            logger.error("处理案件失败，且无法获取案件信息: " + (e != null ? e.getMessage() : "处理返回失败"), e);
        }
    }

    private static class CaseExecutionResult {
        private final Object caseObj;
        private final boolean success;
        private final Exception exception;

        private CaseExecutionResult(Object caseObj, boolean success, Exception exception) {
            this.caseObj = caseObj;
            this.success = success;
            this.exception = exception;
        }

        private static CaseExecutionResult success(Object caseObj, boolean success) {
            return new CaseExecutionResult(caseObj, success, null);
        }

        private static CaseExecutionResult failure(Object caseObj, Exception exception) {
            return new CaseExecutionResult(caseObj, false, exception);
        }
    }

    @Override
    public void rollBack(JobExecutionContext context) throws Exception {
        // 回滚操作实现
    }

    /**
     * 获取有效的自动派案配置规则
     */
    @SuppressWarnings("unchecked")
    private List<OutAutoAssignConf> getActiveAssignConfigs() {
        return HibernateTemplateEx.getInstance().find(
                "from OutAutoAssignConf where status = '1'");
    }

    /**
     * 获取有效的OCA机构配置
     */
    @SuppressWarnings("unchecked")
    private List<OutAutoAssignOca> getActiveOcaConfigs() {
        return HibernateTemplateEx.getInstance().find(
                "from OutAutoAssignOca oca where oca.id.ruleId in " +
                        "(select conf.id from OutAutoAssignConf conf where conf.status = '1')");
    }

}
