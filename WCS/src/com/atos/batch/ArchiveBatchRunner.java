package com.atos.batch;

import net.atos.wcs.batch.GacBatchHandler;
import org.apache.log4j.Logger;
import org.springframework.context.ApplicationContext;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.entities.generated.CutOver;

/**
 * 单独执行 WcsDbArchiveJob 的入口。
 */
public class ArchiveBatchRunner {
    private static final Logger logger = Logger.getLogger(ArchiveBatchRunner.class);

    public static void main(String[] args) throws Exception {
        logger.info("======= 开始执行独立归档任务 WcsDbArchiveJob =======");

        ApplicationInstance.init();
        ApplicationContext ctx = ApplicationInstance.getApplicationContextInstance();
        HibernateTemplateEx templateEx = HibernateTemplateEx.getInstance();
        CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();

        BatchRunListener.wcsDbArchiveJob(ctx, templateEx, wcsCutOver);

        logger.info("======= 独立归档任务执行完成 =======");
    }
}
