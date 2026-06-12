package com.atos.batch;

import java.sql.Timestamp;
import java.util.Date;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.EntityManager;
import workbench.entities.generated.CutOver;
import workbench.entities.generated.JobTaskControl;
import workbench.entities.generated.JobTaskInfo;
import workbench.entities.generated.JobTaskInfoId;
import workbench.functions.quartznew.JobTask;
import org.apache.log4j.Logger;
import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.batch.GacBatchHandler;
import net.atos.wcs.batch.importjob.ImportDataJob;
import net.atos.wcs.batch.oddata.CreateCaseJob;
import net.atos.wcs.batch.oddata.PrepareCollectJob;
import net.atos.wcs.batch.oddata.ResetCaseJob;
import net.atos.wcs.batch.oddata.SummaryCaseJob;
import net.atos.wcs.batch.validate.DayOpenPreCheckJob;
import net.atos.wcs.batch.writeoff.WriteoffOverdueDayJob;

public class OpenBatchRunner  extends JobTask implements GacBatchConstants {
	private static Logger logger = Logger.getLogger(BatchRunListener.class);
	public static void main(String args[]) throws Exception{
		
		// commons.jar为Hibernate
		// 开始初始化加载资源
		// spring.jar,common
		logger.info("*******开始更改开门批次状态*******!");
		
		ApplicationInstance.init();
		 ApplicationContext ctx = ApplicationInstance
				.getApplicationContextInstance();
		
		 HibernateTemplateEx templateEx = (HibernateTemplateEx) ctx
				.getBean("hibernateTemplateEx");
		 JobTaskControl openJobTaskControl = (JobTaskControl) templateEx.get(
					JobTaskControl.class, BATCH_DAY_OPEN);
		 openJobTaskControl.setStatus(TASK_STATUS_WAITING);
		 openJobTaskControl.setNextScheduleTime(new Timestamp(System.currentTimeMillis()));
			templateEx.saveOrUpdate(openJobTaskControl);
			templateEx.flush();
			//更新中间库状态
			MiddleJobStatusUtil.createOrUpdateMDBatchStatus(BATCH_DAY_OPEN, MD_JOB_STATUS_WAITTING);
		logger.info("*******开门批次状态修改成功，等待开门批次运行*******!");
		templateEx.flush();
	}
	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		
	}
	@Override
	public void run(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		
	}
}
