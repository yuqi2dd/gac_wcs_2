/*
 * Created on Mar 13, 2007
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.functions.quartznew;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.quartz.CronTrigger;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.SimpleTrigger;
import org.quartz.Trigger;

import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.core.services.EntityManager;
import workbench.entities.generated.JobTaskControl;
import workbench.entities.generated.JobTaskInfo;
import workbench.entities.generated.JobTaskInfoId;
import workbench.functions.reui.helper.DroolsHelper;
import workbench.utils.DateUtils;

/**
 * Stand alone scheduler.
 * Only one application can run jobs, which depends on the running mode.
 * All status are stored in database.
 * @author Wang Tao 
 * @date 2010-09-19
 *
 */
public class StandAloneSchedulerService implements SchedulerConstant ,IScheduler{

	private Scheduler scheduler = null;

	private JobDefinitions jobDefinitions = null;

	private final Map jobInfoMap =Collections.synchronizedMap(new HashMap());

	private final List jobIdList = new ArrayList();

	JobTaskControlHandler jobTaskControlHandler;
	
	private static boolean runningMode= false;//Only stand alone application can be in runningMode. 
									//web server can be in running mode if no stand alone application.
	
	public static boolean isRunningMode() {
		return runningMode;
	}

	public static void setRunningMode(boolean runningMode) {
		StandAloneSchedulerService.runningMode = runningMode;
	}

	public JobDefinitions getJobDefinitions() {
		return jobDefinitions;
	}

	public void setJobDefinitions(JobDefinitions jobDefinitions) {
		this.jobDefinitions = jobDefinitions;
	}

	public void setScheduler(Scheduler scheduler) {
		this.scheduler = scheduler;
	}

	public StandAloneSchedulerService() throws SchedulerException {
		
	}

	public void init() throws SchedulerException {
		jobTaskControlHandler=JobTaskControlHandler.getInstance();

		jobIdList.clear();
		jobInfoMap.clear();
		
		/** 
		 * add a Global Job Listener
		 */
		scheduler.addGlobalJobListener(new StandAloneJobStatusListener());

		if(!isRunningMode())
			scheduler.standby();
		else {
			scheduler.standby();
			scheduler.start();
		}
		/**
		 * initialize
		 */
		for (Iterator iter = jobDefinitions.getJobs().iterator(); iter
		.hasNext();) {
			Object obj = iter.next();
			if (!(obj instanceof MultipleTaskJobDetail))
				continue;
			MultipleTaskJobDetail jobDetail = (MultipleTaskJobDetail) obj;

			/*
			 * set jobDetail' attributes
			 */
			jobDetail.setGroup(DEFAULT_JOB_GROUP);
			jobDetail.setDurability(false);
			jobDetail.getJobDataMap().put(JOB_PARAMS_TASKS, jobDetail.getTasks());
			jobDetail.getJobDataMap().put(JOB_PARAMS_CASE_TYPE_ID, jobDetail.getCaseTypeId());
			jobDetail.getJobDataMap().put(JOB_PARAMS_JOB_FULL_NAME, jobDetail.getFullName());
			jobDetail.getJobDataMap().put(JOB_PARAMS_BIZ_DATE_RELATED_FLAG, jobDetail.getBizDateRelated());
			jobDetail.initTask();
			jobDetail.tasksValidate();
			jobDetail.setTrigger(null);//no trigger required.
			/*
			 * create JobInfo and initialize jobInfoMap
			 */
			JobInfo jobInfo = new JobInfo();
			jobInfo.setJobDetail(jobDetail);
			jobInfo.setJobFullName(jobDetail.getFullName());
			jobInfo.setJobName(jobDetail.getJobName());

			/**
			 * set jobInfo's status and execute type
			 */
			/* comment by WT 2010-10-11
			 * if (jobDetail.getTrigger() instanceof CronTrigger) {
				jobDetail.getTrigger().setMisfireInstruction(CronTrigger.MISFIRE_INSTRUCTION_DO_NOTHING);
				jobInfo.setStatus(JOB_STATUS_WAITING);
				jobInfo.setExecuteType(JOB_EXEC_TYPE_AUTO);
			} else {
				jobInfo.setStatus(JOB_STATUS_STOPPED);
				jobInfo.setExecuteType(JOB_EXEC_TYPE_MANUAL);
			}*/

			/**
			 * schedule automatic Job
			 */
			/* comment by WT 2010-10-11
			 * if((jobDetail.getTrigger() instanceof CronTrigger)&& isRunningMode()){
				schedule(jobDetail, jobDetail.getTrigger());
				jobInfo.setNextFireTime(jobDetail.getTrigger().getNextFireTime());
			}*/

			jobDetail.setJobInfo(jobInfo);
			jobIdList.add(jobInfo.getJobFullName());
			jobInfoMap.put(jobInfo.getJobFullName(), jobInfo);
		}
	}


	/**
	 * get jobInfos
	 * 
	 * @return
	 * @throws SchedulerException
	 */
	public List getJobInfos() throws SchedulerException {
		ArrayList list = new ArrayList(jobIdList.size());
		Iterator it=jobIdList.iterator();
		while(it.hasNext()){
			String jobFullName=(String)it.next();
			JobTaskControl jobTaskControl = jobTaskControlHandler.getJobTaskControl(jobFullName);
			JobInfo jobInfo = (JobInfo) jobInfoMap.get(jobFullName);
			jobInfo.setStatus(jobTaskControl.getStatus());
			jobInfo.setExecuteType(jobTaskControl.getMode());
			jobInfo.setNextFireTime(jobTaskControl.getNextScheduleTime());
			jobInfo.setLastFireTime(jobTaskControl.getLastScheduleTime());
			jobInfo.setDayEndTime(jobTaskControl.getDayEndTime());
			jobInfo.setDayStartTime(jobTaskControl.getDayStartTime());
			jobInfo.setIntervalTime(jobTaskControl.getIntervalTime());
			list.add(jobInfo);
		}
		return list;
/*		for(int i=0;i<jobIdList.size();i++){
			list.add(jobInfoMap.get(jobIdList.get(i)));
		}
		ArrayList list = new ArrayList(jobInfoMap.values());
		Collections.sort(list, new Comparator() {
			public int compare(Object o1, Object o2) {
				try {
					return ((JobInfo) o1).getJobFullName().compareTo(
							((JobInfo) o2).getJobFullName());
				} catch (Exception e) {
					return -1;
				}
			}
		});
		return list;*/
	}

	/**
	 * get JobInfo
	 * 
	 * @param jobKey
	 * @return
	 * @throws SchedulerException
	 */
	public JobInfo getJobInfo(String jobKey) throws SchedulerException {
		return (JobInfo) jobInfoMap.get(jobKey);
	}

	/**
	 * 
	 * @param jobKey
	 * @param bizDate
	 * @return
	 */
	public List getTaskInfos(String jobFullName, Date bizDate) {
		MultipleTaskJobDetail jobDetail = getJobDetail(jobFullName);
		if (bizDate == null)
			bizDate = getBizDate(jobDetail);
		List tasks = jobDetail.getTasks();
		List taskInfos = new ArrayList();
		for (Iterator iter = tasks.iterator(); iter.hasNext();) {
			JobTask task = (JobTask) iter.next();
			JobTaskInfo taskInfo = (JobTaskInfo) EntityManager.get(JobTaskInfo.class,
					new JobTaskInfoId(jobFullName, bizDate, task.getTaskKey()));
			if (taskInfo == null) {
				taskInfo = new JobTaskInfo(bizDate, jobFullName, task.getTaskKey());
			}
			taskInfo.setDependentSeq(getDependentStr(task));
			taskInfo.setTaskName(task.getTaskName());
			taskInfo.setSeq(task.getSeq());
			taskInfos.add(taskInfo);
		}
		return taskInfos;
	}
	
	public List getTaskInfos(String jobFullName, String bizDate) {
		
		MultipleTaskJobDetail jobDetail = getJobDetail(jobFullName);
		SQL hql = SQL.begin().sql("from JobTaskInfo jt where jt.id.jobFullName = ?",jobFullName)
							.sql(" and jt.id.bizDate = ?",bizDate)
							.sql(" order by jt.status").end();
		//List taskList = HibernateTemplateEx.getInstance().find("from JobTaskInfo jt " +
		//		"where jt.id.jobFullName = '" + jobFullName + "' " +
		//		"and jt.id.bizDate = '" + bizDate + "' " +
		//		"order by jt.status");
		List taskList = HibernateTemplateEx.getInstance().findByHQL(hql);
		
		List tasks = jobDetail.getTasks();
		HashMap jobTaskMap = new HashMap();
		for (Iterator iterator = tasks.iterator(); iterator.hasNext();) {
			JobTask taskInfo = (JobTask) iterator.next();
			jobTaskMap.put(taskInfo.getTaskKey(), taskInfo);
		}
		
		HibernateTemplateEx.getInstance().clear();
		
		for (Iterator iter = taskList.iterator(); iter.hasNext();) {
			JobTaskInfo jobTaskInfo = (JobTaskInfo) iter.next();
			HibernateTemplateEx.getInstance().evict(jobTaskInfo);
			JobTask jobTask = (JobTask) jobTaskMap.get(jobTaskInfo.getId().getTaskKey());
			if(jobTask == null) {
				iter.remove();
				continue;
			}
			jobTaskInfo.getId().setJobFullName(jobDetail.getJobName());
			jobTaskInfo.setDependentSeq(getDependentStr(jobTask));
			jobTaskInfo.setTaskName(jobTask.getTaskName());
			jobTaskInfo.setSeq(jobTask.getSeq());
		}
		return taskList;
	}


	/**
	 * trigger Job
	 * 
	 * @param jobFullName
	 * @throws SchedulerException
	 */
//	public synchronized void triggerCurrently(String jobFullName) throws SchedulerException {
//		JobInfo jobInfo = getJobInfo(jobFullName);
//		MultipleTaskJobDetail jobDetail = jobInfo.getJobDetail();
//		
//		if (!JOB_STATUS_REMOVED.equals(jobInfo.getStatus()))
//			throw new RuntimeException("Job is not removed! jobKey:" + jobFullName + " jobName:" + jobInfo.getJobName());
//		
//		jobDetail.setTmpTrigger(true);
//		
//		Trigger trigger = new SimpleTrigger("TRG_" + jobDetail.getFullName(), DEFAULT_JOB_GROUP, 0, 1000);
//		trigger.setJobName(jobDetail.getName());
//		trigger.setJobGroup(DEFAULT_JOB_GROUP);
//		
//		schedule(jobDetail, trigger);
//	}

	public synchronized void trigger(String jobFullName) throws SchedulerException {
		jobTaskControlHandler.manualStartJobTask(jobFullName, null);
	}
	
	public synchronized void removeAutoJob(String jobFullName) throws SchedulerException {
		jobTaskControlHandler.stopJobTask(jobFullName, null);
	}
	
	public synchronized void scheduleAutoJob(String jobFullName, int interval) throws SchedulerException {
		MultipleTaskJobDetail jobDetail = getJobDetail(jobFullName);
//		jobInfo.setNextFireTime(jobDetail.getTrigger().getNextFireTime());
		jobTaskControlHandler.autoScheduleJobTask(jobFullName, null,new Timestamp(System.currentTimeMillis()+interval*1000*60));
	}
	
	public synchronized void scheduleDayTimeAutoJob(String jobFullName, int interval, String dayStartTime , String dayEndTime , int intervalTime) throws SchedulerException {
//		MultipleTaskJobDetail jobDetail = getJobDetail(jobFullName);
//		jobInfo.setNextFireTime(jobDetail.getTrigger().getNextFireTime());
		
		jobTaskControlHandler.autoScheduleDayTimeJobTask(jobFullName, null, new Timestamp(System.currentTimeMillis()+interval*1000*60), dayStartTime, dayEndTime, intervalTime);
	}
	
	private synchronized String checkJobControlStatus() {
		String job2Run=null;
		for (Iterator iterator = jobIdList.iterator(); iterator.hasNext();) {
			String jobFullName = (String) iterator.next();
			if(jobTaskControlHandler.checkJobTask(jobFullName)){
				job2Run=jobFullName;
				break;
			}
		}
		return job2Run;
	}
	
	public void checkAndScheduleJob() throws SchedulerException {
		if(!isRunningMode()) {
			return;
		}
		String jobFullName = checkJobControlStatus();
		if(jobFullName==null) {
			return;
		}
		JobInfo jobInfo = getJobInfo(jobFullName);
		MultipleTaskJobDetail jobDetail = jobInfo.getJobDetail();
		
		if (JOB_STATUS_RUNNING.equals(jobInfo.getStatus()))
			return;
		if(jobDetail.getTrigger() != null 
				&& jobDetail.getTrigger() instanceof CronTrigger){
			jobDetail.setTmpTrigger(true);
		}
		init();
		schedule(jobDetail, null);
	}
	
	public synchronized void validateJobControlStatus() {
		for (Iterator iterator = jobIdList.iterator(); iterator.hasNext();) {
			String jobFullName = (String) iterator.next();
			jobTaskControlHandler.validateJobTask(jobFullName);
		}
	}
	
	/**
	 * get bizDate
	 * @param jobDetail
	 * @return
	 */
	public static Date getBizDate(MultipleTaskJobDetail jobDetail) {
		 return DateUtils.getBusinessDate(jobDetail.getCaseTypeId());
	}
	
	/**
	 * get bizDate
	 * @param jobDetail
	 * @return
	 */
	public static Date getBizDate(String caseTypeId) {
		return DateUtils.getBusinessDate(caseTypeId);
	}
	
	/**
	 * get bizDate
	 * @param jobDetail
	 * @return
	 */
	public static Date getNextBizDate(String caseTypeId) {
		return DateUtils.getNextBusinessDate(caseTypeId);
	}
	
	/**
	 * get bizDate
	 * @param jobDetail
	 * @return
	 */
	public static Date getPreBizDate(String caseTypeId) {
		return DateUtils.getPreBusinessDate(caseTypeId);
	}
	
	
	public void schedule(MultipleTaskJobDetail jobDetail, Trigger trigger) throws SchedulerException{
		if(!isRunningMode())
			return;
		if(trigger == null) {
			trigger = new SimpleTrigger("TRG_" + jobDetail.getFullName(), DEFAULT_JOB_GROUP, 0, 1000);
			trigger.setJobName(jobDetail.getName());
			trigger.setJobGroup(DEFAULT_JOB_GROUP);
		}
		DateUtils.reset(CCaseConstants.CASE_TYPE_COLLECTION_CASE);
		getScheduler().scheduleJob(jobDetail, trigger);
	}
	
	
	private String getDependentStr(JobTask task) {
		String str = "";
		if(task == null) 
			return str;
		if (task.getDependentTasks() == null)
			return str;
		for (Iterator iter = task.getDependentTasks().iterator(); iter
				.hasNext();) {
			JobTask dTask = (JobTask) iter.next();
			str += dTask.getSeq()+",";
		}
		return str;
	}

	/**
	 * get a single scheduler
	 * 
	 * @return
	 */
	public Scheduler getScheduler() {
		return this.scheduler;
	}
	
	private MultipleTaskJobDetail getJobDetail(String jobFullName) {
		return ((JobInfo) jobInfoMap.get(jobFullName)).getJobDetail();
	}

	public boolean isStandAlone() {
		// TODO Auto-generated method stub
		return true;
	}

	public String getJobRunning() {
		String job2Run=null;
		for (Iterator iterator = jobIdList.iterator(); iterator.hasNext();) {
			String jobFullName = (String) iterator.next();
			if(jobTaskControlHandler.isJobTaskRunning(jobFullName)){
				if(getJobDetail(jobFullName).getBizDateRelated()) {
					job2Run=jobFullName;
					break;
				}else {
					
				}
			}
		}
		return job2Run;
	}

}
