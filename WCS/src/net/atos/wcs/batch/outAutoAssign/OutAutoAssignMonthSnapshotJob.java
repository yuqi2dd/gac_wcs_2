package net.atos.wcs.batch.outAutoAssign;

import com.atos.batch.BatchRunListener;
import net.atos.wcs.batch.GacBatchConstants;
import org.apache.log4j.Logger;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;
import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;
import workbench.utils.DateUtils;

import java.util.Calendar;
import java.util.Date;

/**
 * 外包自动派案月初快照任务
 * 仅在每月业务日期1号执行，记录案件关键指标
 */
public class OutAutoAssignMonthSnapshotJob extends JobTask implements GacBatchConstants {

    private static final Logger logger = Logger.getLogger(OutAutoAssignMonthSnapshotJob.class);

    private static final String TARGET_TABLE = "PM_OUT_AUTOASSIGN_MONTH_SNAP";

    public void outAutoAssignMonthSnapshotJob(ApplicationContext ctx) throws Exception {
        this.setSeq(3016);
        this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
        this.setTaskKey(GacBatchConstants.JOB_OUT_AUTO_ASSIGN_MONTH_SNAPSHOT);
        this.setTaskName(GacBatchConstants.JOB_OUT_AUTO_ASSIGN_MONTH_SNAPSHOT);

        BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_OUT_AUTO_ASSIGN_MONTH_SNAPSHOT,
                SchedulerConstant.JOB_STATUS_RUNNING, "1");
        run(null);

        BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_OUT_AUTO_ASSIGN_MONTH_SNAPSHOT,
                SchedulerConstant.JOB_STATUS_STOPPED, "2");
    }

    @Override
    public void run(JobExecutionContext context) throws Exception {
        logger.info("外包自动派案月初快照任务开始");
        this.addMessage("外包自动派案月初快照任务开始");

        if (!isFirstDayOfMonth()) {
            logger.info("业务日期非1号，跳过月初快照处理");
            this.addMessage("业务日期非1号，跳过月初快照处理");
            return;
        }

        truncateTargetTable();
        insertMonthlySnapshot();

        logger.info("外包自动派案月初快照任务完成");
        this.addMessage("外包自动派案月初快照任务完成");
    }

    private boolean isFirstDayOfMonth() {
        Date currDt = DateUtils.getBusinessDate("0001");
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(currDt);
        return calendar.get(Calendar.DAY_OF_MONTH) == 1;
    }

    private void truncateTargetTable() {
        logger.info("清空快照表: " + TARGET_TABLE);
        this.addMessage("清空快照表: " + TARGET_TABLE);
        JdbcTemplateEx.getInstance().execute("TRUNCATE TABLE " + TARGET_TABLE);
    }

    private void insertMonthlySnapshot() {
        String insertSql =
                "INSERT INTO PM_OUT_AUTOASSIGN_MONTH_SNAP (\n" +
                "CASE_ID, CONTRACT_NO, WRITE_OFF_FLAG, OVERDUE_DD, M2_RISK_LEVEL, HAND, SME_FLAG, TOTAL_OD_AMT, ET_AMT\n" +
                ") \n" +
                "SELECT poc.CASE_ID,\n" +
                "       poc.CONTRACT_NO,\n" +
                "       t1.WRITE_OFF_FLAG,\n" +
                "       t2.OVERDUE_DD,\n" +
                "       t2.M2_RISK_LEVEL,\n" +
                "       poc.HAND,\n" +
                "       t2.SME_FLAG,\n" +
                "       t2.TOTAL_OD_AMT,\n" +
                "       CASE WHEN t1.WRITE_OFF_FLAG = 'Y' THEN (\n" +
                "           NVL(bw.PACKAGE_PRINCIPAL,0) + NVL(bw.PACKAGE_INTEREST,0) + NVL(bw.WCS_INTEREST,0)\n" +
                "       ) ELSE (\n" +
                "           NVL(t1.ET_CHARGE,0) +\n" +
                "           NVL((SELECT CASE WHEN ras.interest_amt IS NULL THEN 0 ELSE ras.interest_amt END\n" +
                "                FROM rental_amortization_schedule ras\n" +
                "                WHERE ras.contract_id = t1.contract_id\n" +
                "                  AND ras.rental_id = (\n" +
                "                      SELECT CASE\n" +
                "                             WHEN TO_NUMBER(t1.payment_dd) = TO_NUMBER(TO_CHAR(sm.curr_date, 'dd')) THEN t1.curr_rental_id + 1\n" +
                "                             ELSE t1.curr_rental_id\n" +
                "                             END\n" +
                "                      FROM sm_cutover sm WHERE sm.case_type_id = '0001')),0) +\n" +
                "           NVL(t2.TOTAL_OD_AMT,0) +\n" +
                "           NVL(t2.UNDUE_PRINCIPAL_AMT,0) -\n" +
                "           NVL((SELECT SUM(rp.unallocated_amt)\n" +
                "                FROM receivable_paid rp\n" +
                "                WHERE NVL(rp.RECEIPT_STS, 'XXXXX') <> UPPER('C')\n" +
                "                  AND NVL(rp.RECEIPT_TYP, 'XXXXX') NOT IN ('7')\n" +
                "                  AND ((rp.RECEIPT_TYP IN ('R','E') AND rp.CONTRACT_REFERENCE_ID = t1.contract_id)\n" +
                "                       OR (rp.RECEIPT_TYP NOT IN ('R','E') AND rp.CONTRACT_ID = t1.contract_id))),0)\n" +
                "       ) END AS ET_AMT\n" +
                "FROM PM_OUTSOURCE_CASE poc\n" +
                "LEFT JOIN CM_CONTRACT_SUM t1 ON t1.CASE_ID = poc.CASE_ID\n" +
                "LEFT JOIN CM_CASE_SUM t2 ON t2.CASE_ID = poc.CASE_ID\n" +
                "LEFT JOIN BD_WRITEOFFS bw ON bw.CONTRACTNO = poc.CONTRACT_NO\n" +
                "WHERE poc.STATUS ='A'";

        logger.info("执行月初快照插入");
        this.addMessage("执行月初快照插入");
        JdbcTemplateEx.getInstance().execute(insertSql.toString());
        int total = JdbcTemplateEx.getInstance().findInt(new SQL("SELECT COUNT(1) FROM " + TARGET_TABLE));
        logger.info("月初快照插入完成，快照记录数: " + total);
        this.addMessage("月初快照插入完成，快照记录数: " + total);
    }

    @Override
    public void rollBack(JobExecutionContext context) throws Exception {
        logger.info("外包自动派案月初快照任务无需回滚");
    }
}
