/*
 * Created on Mar 13, 2007
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.functions.quartznew;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import org.quartz.CronTrigger;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.SimpleTrigger;
import org.quartz.Trigger;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.services.BeanLoader;
import workbench.core.services.EntityManager;
import workbench.entities.generated.JobTaskInfo;
import workbench.entities.generated.JobTaskInfoId;
import workbench.utils.DateUtils;

/**
 * @author Ivan Yang
 * 
 */
public class SchedulerService implements SchedulerConstant, IScheduler {

	private Scheduler scheduler = null;

	private JobDefinitions jobDefinitions = null;

	private final HashMap jobInfoMap = new HashMap();
    
	private final List jobIdList = new ArrayList();
	
	private static IScheduler service = null;
 
	public static IScheduler getInstance() throws SchedulerException {
		if (service == null)
			service = new SchedulerService();
		return service;
	}
	
	public void init() throws SchedulerException{

		/** 
		 * add a Global Job Listener
		 */
		scheduler.addGlobalJobListener(new JobStatusListener());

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
			
			/*
			 * create JobInfo and initialize jobInfoMap
			 */
			JobInfo jobInfo = new JobInfo();
			jobInfo.setJobDetail(jobDetail);
			jobInfo.setJobFullName(jobDetail.getFullName());
			jobInfo.setJobName(jobDetail.getJobName());
			/*
			 * set jobInfo's status and execute type
			 */
			if (jobDetail.getTrigger() instanceof CronTrigger) {
				jobDetail.getTrigger().setMisfireInstruction(CronTrigger.MISFIRE_INSTRUCTION_DO_NOTHING);
				jobInfo.setStatus(JOB_STATUS_WAITING);
				jobInfo.setExecuteType(JOB_EXEC_TYPE_AUTO);
			} else {
				jobInfo.setStatus(JOB_STATUS_STOPPED);
				jobInfo.setExecuteType(JOB_EXEC_TYPE_MANUAL);
			}
			
			/*
			 * schedule automatic Job
			 */
			if(jobDetail.getTrigger() instanceof CronTrigger){
				schedule(jobDetail, jobDetail.getTrigger());
				jobInfo.setNextFireTime(jobDetail.getTrigger().getNextFireTime());
			}
			
			jobDetail.setJobInfo(jobInfo);
			jobIdList.add(jobInfo.getJobFullName());
			jobInfoMap.put(jobInfo.getJobFullName(), jobInfo);
		}
	
	}

	public SchedulerService() throws SchedulerException {}


	/* (non-Javadoc)
	 * @see workbench.functions.quartznew.IScheduler#getJobInfos()
	 */
	public List getJobInfos() throws SchedulerException {
		ArrayList list = new ArrayList(jobIdList.size());
		Iterator it=jobIdList.iterator();
		while(it.hasNext()){
			String jobFullname=(String)it.next();
			list.add(jobInfoMap.get(jobFullname));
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

	/* (non-Javadoc)
	 * @see workbench.functions.quartznew.IScheduler#getJobInfo(java.lang.String)
	 */
	public JobInfo getJobInfo(String jobKey) throws SchedulerException {
		return (JobInfo) jobInfoMap.get(jobKey);
	}

	/* (non-Javadoc)
	 * @see workbench.functions.quartznew.IScheduler#getTaskInfos(java.lang.String, java.util.Date)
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
	
	/* (non-Javadoc)
	 * @see workbench.functions.quartznew.IScheduler#getTaskInfos(java.lang.String, java.lang.String)
	 */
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

	
	/* (non-Javadoc)
	 * @see workbench.functions.quartznew.IScheduler#trigger(java.lang.String)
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
		JobInfo jobInfo = getJobInfo(jobFullName);
		MultipleTaskJobDetail jobDetail = jobInfo.getJobDetail();
		
		if (JOB_STATUS_RUNNING.equals(jobInfo.getStatus()) || JOB_STATUS_WAITING.equals(jobInfo.getStatus()))
			throw new RuntimeException("Job is Running! jobKey:" + jobFullName + " jobName:" + jobInfo.getJobName());
			
		if(jobDetail.getTrigger() != null 
				&& jobDetail.getTrigger() instanceof CronTrigger){
			jobDetail.setTmpTrigger(true);
		}
		
		schedule(jobDetail, null);
		
	}
	
	/* (non-Javadoc)
	 * @see workbench.functions.quartznew.IScheduler#removeAutoJob(java.lang.String)
	 */
	public synchronized void removeAutoJob(String jobFullName) throws SchedulerException {
		
		JobInfo jobInfo = getJobInfo(jobFullName);
		MultipleTaskJobDetail jobDetail = jobInfo.getJobDetail();
		if(jobDetail.getTrigger() != null 
				&& jobDetail.getTrigger() instanceof CronTrigger){
			
			if (!JOB_STATUS_WAITING.equals(jobInfo.getStatus()))
				throw new RuntimeException("Cannot remove JobDetal! jobKey:" + jobFullName + " jobName:" + jobInfo.getJobName());

			boolean flag = getScheduler().deleteJob(jobDetail.getName(), DEFAULT_JOB_GROUP);
			
			if(!flag) throw new SchedulerException("remove JobDetal faild! JobGroup:" + jobDetail.getGroup() + " Name:" + jobDetail.getName());
			jobInfo.setNextFireTime(null);
			jobInfo.setStatus(JOB_STATUS_REMOVED);
			
		}
		
	}
	
	/* (non-Javadoc)
	 * @see workbench.functions.quartznew.IScheduler#scheduleAutoJob(java.lang.String, int)
	 */
	public synchronized void scheduleAutoJob(String jobFullName, int interval) throws SchedulerException {
		
		JobInfo jobInfo = getJobInfo(jobFullName);
		MultipleTaskJobDetail jobDetail = jobInfo.getJobDetail();
		if(jobDetail.getTrigger() != null 
				&& jobDetail.getTrigger() instanceof CronTrigger){
			
			if (!JOB_STATUS_REMOVED.equals(jobInfo.getStatus()))
				throw new RuntimeException("Cannot schedule Job Trigger! jobKey:" + jobFullName + " jobName:" + jobInfo.getJobName());
			jobDetail.getTrigger().setStartTime(new Date(System.currentTimeMillis() + interval * 60 * 1000L));
			schedule(jobDetail, jobDetail.getTrigger());
			jobInfo.setNextFireTime(jobDetail.getTrigger().getNextFireTime());
			
			jobInfo.setStatus(JOB_STATUS_WAITING);
			
		}
		
	}
	
	/**
	 * get bizDate
	 * @param jobDetail
	 * @return
	 */
	public static Date getBizDate(MultipleTaskJobDetail jobDetail) {
		DateUtils.reset(jobDetail.getCaseTypeId());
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
		if (true) throw new RuntimeException("Invalid Method!");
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
	
	
	
	/* (non-Javadoc)
	 * @see workbench.functions.quartznew.IScheduler#schedule(workbench.functions.quartznew.MultipleTaskJobDetail, org.quartz.Trigger)
	 */
	public void schedule(MultipleTaskJobDetail jobDetail, Trigger trigger) throws SchedulerException{
		if(trigger == null) {
			trigger = new SimpleTrigger("TRG_" + jobDetail.getFullName(), DEFAULT_JOB_GROUP, 0, 1000);
			trigger.setJobName(jobDetail.getName());
			trigger.setJobGroup(DEFAULT_JOB_GROUP);
		}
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

	public JobDefinitions getJobDefinitions() {
		return jobDefinitions;
	}

	public void setJobDefinitions(JobDefinitions jobDefinitions) {
		this.jobDefinitions = jobDefinitions;
	}

	public void setScheduler(Scheduler scheduler) {
		this.scheduler = scheduler;
	}

	public boolean isStandAlone() {
		// TODO Auto-generated method stub
		return false;
	}

	public String getJobRunning() {
		
		return null;
	}

	public void scheduleDayTimeAutoJob(String jobFullName, int interval,
			String dayStartTime, String dayEndTime, int intervalTime)
			throws SchedulerException {
		// TODO Auto-generated method stub
		
	}

}
