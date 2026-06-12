package com.atos.batch;

import java.sql.Timestamp;

import net.atos.wcs.batch.GacBatchConstants;

import org.apache.log4j.Logger;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.entities.generated.JobTaskControl;
import workbench.functions.quartznew.JobTask;

public class EndBatchRunner  extends JobTask implements GacBatchConstants {
	private static Logger logger = Logger.getLogger(BatchRunListener.class);
	public static void main(String args[]) throws Exception{
		
		// commons.jar为Hibernate
		// 开始初始化加载资源
		// spring.jar,common
		logger.info("*******开始更改关门批次状态*******!");
		
		ApplicationInstance.init();
		 ApplicationContext ctx = ApplicationInstance
				.getApplicationContextInstance();
		 HibernateTemplateEx templateEx = (HibernateTemplateEx) ctx
				.getBean("hibernateTemplateEx");
		 JobTaskControl endJobTaskControl = (JobTaskControl) templateEx.get(
					JobTaskControl.class, BATCH_DAY_END);
		 endJobTaskControl.setStatus(TASK_STATUS_WAITING);
		 endJobTaskControl.setNextScheduleTime(new Timestamp(System.currentTimeMillis()));
			templateEx.saveOrUpdate(endJobTaskControl);
			templateEx.flush();
			//更新中间库状态
			MiddleJobStatusUtil.createOrUpdateMDBatchStatus(BATCH_DAY_END, MD_JOB_STATUS_WAITTING);
		logger.info("*******关门批次状态修改成功，等待关门批次运行*******!");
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
