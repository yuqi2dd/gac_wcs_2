/*
 * Created on Mar 21, 2007
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.functions.quartznew;

import java.util.Date;

import org.quartz.CronTrigger;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.quartz.JobListener;

import workbench.functions.security.ActionController;

/**
 * @author Ivan Yang
 *
 */
public class StandAloneJobStatusListener implements JobListener, SchedulerConstant {
	private JobTaskControlHandler jobTaskControlHandler = JobTaskControlHandler.getInstance();
	public String getName() {
		return JOB_STATUS_LISTENER;
	}

	public void jobToBeExecuted(JobExecutionContext context) {
		/*MultipleTaskJobDetail jobDetail = (MultipleTaskJobDetail) context
				.getJobDetail();
		jobDetail.getJobInfo().setStatus(JOB_STATUS_RUNNING);
		String jobFullName= jobDetail.getJobInfo().getJobFullName();
		jobTaskControlHandler.updateJobTaskStatus(jobFullName,JOB_STATUS_RUNNING);
		if(jobDetail.getOperateControl().booleanValue()) 
			ActionController.getInstance().addJobKey(jobDetail.getJobName());*/
	}

	public void jobExecutionVetoed(JobExecutionContext context) {
		MultipleTaskJobDetail jobDetail = (MultipleTaskJobDetail) context
				.getJobDetail();
		jobDetail.getJobInfo().setStatus(JOB_STATUS_STOPPED);
		String jobFullName= jobDetail.getJobInfo().getJobFullName();
		jobTaskControlHandler.updateJobTaskStatus(jobFullName,JOB_STATUS_STOPPED);
	}

	public void jobWasExecuted(JobExecutionContext context,
			JobExecutionException jobException) {
		MultipleTaskJobDetail jobDetail = (MultipleTaskJobDetail) context
				.getJobDetail();
		if (jobDetail.getTrigger() != null && jobDetail.getTrigger() instanceof CronTrigger) {
			jobDetail.getJobInfo().setStatus(JOB_STATUS_WAITING);
			String jobFullName= jobDetail.getJobInfo().getJobFullName();
			jobTaskControlHandler.updateJobTaskStatus(jobFullName,JOB_STATUS_WAITING);
			jobDetail.getJobInfo().setLastFireTime(jobDetail.getJobInfo().getNextFireTime());
			jobDetail.getJobInfo().setNextFireTime(jobDetail.getTrigger().getNextFireTime());
			//如果是临时触发的，触发结束后仍然是REMOVED状态
			if(jobDetail.isTmpTrigger()){
				jobDetail.getJobInfo().setStatus(JOB_STATUS_REMOVED);
				jobTaskControlHandler.updateJobTaskStatus(jobFullName,JOB_STATUS_REMOVED);
				jobDetail.getJobInfo().setNextFireTime(null);
				jobDetail.setTmpTrigger(false);
			}
		} else{
			jobDetail.getJobInfo().setStatus(JOB_STATUS_STOPPED);
			String jobFullName= jobDetail.getJobInfo().getJobFullName();
			jobTaskControlHandler.updateJobTaskStatus(jobFullName,JOB_STATUS_STOPPED);
			jobDetail.getJobInfo().setLastFireTime(new Date());
		}
		ActionController.getInstance().removeJobKey(jobDetail.getJobName());
	}
}

