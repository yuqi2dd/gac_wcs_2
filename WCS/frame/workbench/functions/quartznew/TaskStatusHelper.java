/*
 * Created on Mar 21, 2007
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.functions.quartznew;

import java.util.Date;

import org.apache.log4j.Logger;

import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.entities.generated.JobTaskInfo;

/**
 * @author Ivan Yang
 *
 */
public class TaskStatusHelper implements SchedulerConstant{
	
	private static Logger logger = Logger.getLogger(TaskStatusHelper.class);
	public static void taskStart(JobTaskInfo taskInfo){
		HibernateTemplateEx hibernateTemplateEx=HibernateTemplateEx.getInstance();
		JobTaskInfo tempTaskInfo = (JobTaskInfo) hibernateTemplateEx.get(JobTaskInfo.class, taskInfo.getId());
		if(tempTaskInfo != null) {
			tempTaskInfo.setStatus(TASK_STATUS_RUNNING);
			tempTaskInfo.setStartTime(new Date());
			tempTaskInfo.setStopTime(null);
			hibernateTemplateEx.save(tempTaskInfo);
			taskInfo.setAllValues(tempTaskInfo);
		}else{
			taskInfo.setStatus(TASK_STATUS_RUNNING);
			taskInfo.setStartTime(new Date());
			taskInfo.setStopTime(null);
			hibernateTemplateEx.save(taskInfo);
		}
		hibernateTemplateEx.flush();
		//flushTaskInfo(taskInfo);
	}

	public static void taskSkip(JobTaskInfo taskInfo){
		JobTaskInfo tempTaskInfo = (JobTaskInfo) HibernateTemplateEx.getInstance().get(JobTaskInfo.class, taskInfo.getId());
		if(tempTaskInfo != null) {
			tempTaskInfo.setStatus(TASK_STATUS_SKIPPED);
			tempTaskInfo.setStartTime(null);
			tempTaskInfo.setStopTime(null);
			HibernateTemplateEx.getInstance().save(tempTaskInfo);
			taskInfo.setAllValues(tempTaskInfo);
		}else{
			taskInfo.setStatus(TASK_STATUS_SKIPPED);
			taskInfo.setStartTime(null);
			taskInfo.setStopTime(null);
			HibernateTemplateEx.getInstance().save(taskInfo);
		}
		flushTaskInfo(taskInfo);
	}
	
	public static void taskWait(JobTaskInfo taskInfo){
		JobTaskInfo tempTaskInfo = (JobTaskInfo) HibernateTemplateEx.getInstance().get(JobTaskInfo.class, taskInfo.getId());
		if(tempTaskInfo != null){ 
			tempTaskInfo.setStatus(TASK_STATUS_WAITING);
			tempTaskInfo.setStartTime(null);
			tempTaskInfo.setStopTime(null);
			HibernateTemplateEx.getInstance().save(tempTaskInfo);
			taskInfo.setAllValues(tempTaskInfo);
		}else{
			taskInfo.setStatus(TASK_STATUS_WAITING);
			taskInfo.setStartTime(null);
			taskInfo.setStopTime(null);
			HibernateTemplateEx.getInstance().save(taskInfo);
		}
		flushTaskInfo(taskInfo);
	}
	
	public static void taskFail(JobTaskInfo taskInfo){
		JobTaskInfo tempTaskInfo = (JobTaskInfo) HibernateTemplateEx.getInstance().get(JobTaskInfo.class, taskInfo.getId());
		if(tempTaskInfo != null){
			tempTaskInfo.setStatus(TASK_STATUS_FAILED);
			tempTaskInfo.setStopTime(new Date());
			HibernateTemplateEx.getInstance().save(tempTaskInfo);
			taskInfo.setAllValues(tempTaskInfo);
		}else{
			taskInfo.setStatus(TASK_STATUS_FAILED);
			taskInfo.setStopTime(new Date());
			HibernateTemplateEx.getInstance().save(taskInfo);
		}
		flushTaskInfo(taskInfo);
	}
	
	public static void taskStop(JobTaskInfo taskInfo){
		JobTaskInfo tempTaskInfo = (JobTaskInfo) HibernateTemplateEx.getInstance().get(JobTaskInfo.class, taskInfo.getId());
		if(tempTaskInfo != null){ 
			tempTaskInfo.setStatus(TASK_STATUS_STOPPED);
			tempTaskInfo.setStopTime(new Date());
			HibernateTemplateEx.getInstance().saveOrUpdate(tempTaskInfo);
			taskInfo.setAllValues(tempTaskInfo);
		}else{
			taskInfo.setStatus(TASK_STATUS_STOPPED);
			taskInfo.setStopTime(new Date());
			HibernateTemplateEx.getInstance().saveOrUpdate(taskInfo);
		}
		flushTaskInfo(taskInfo);
	}
	
	public static void flushTaskInfo(JobTaskInfo taskInfo) {
		try {
			HibernateTemplateEx.getInstance().flush();
		} catch (Exception e) {
			logger.error("",e);
			/*HibernateTemplateEx.getInstance().clear();
			HibernateTemplateEx.getInstance().saveOrUpdate(taskInfo);
			*/
			HibernateTemplateEx.getInstance().flush();
		}
	}
}

