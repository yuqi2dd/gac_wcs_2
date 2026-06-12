package com.atos.batch;

import net.atos.wcs.batch.GacBatchConstants;
import org.apache.log4j.Logger;
import workbench.apps.css.job.TfsBatchConstants;
import workbench.functions.quartznew.SchedulerConstant;

/**
 * 发送 WcsDbArchiveJob 停止信号的入口。
 */
public class ArchiveBatchStopRunner {
    private static final Logger logger = Logger.getLogger(ArchiveBatchStopRunner.class);

    public static void main(String[] args) throws Exception {
        logger.info("======= 开始发送归档任务停止信号 =======");

        ApplicationInstance.init();
        BatchRunListener.updateJobTaskStatus(
                TfsBatchConstants.BATCH_DAY_OPEN,
                GacBatchConstants.JOB_WCS_DB_ARCHIVE,
                SchedulerConstant.JOB_STATUS_STOPPED,
                "2");

        logger.info("======= 归档任务停止信号发送完成 =======");
    }
}
