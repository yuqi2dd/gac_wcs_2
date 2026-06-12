/*
 * Created on Mar 13, 2007
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.functions.quartznew;

import java.sql.SQLException;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import net.atos.wcs.batch.GacBatchHandler;

import org.apache.log4j.Logger;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.quartz.Trigger;
import org.springframework.orm.hibernate3.HibernateCallback;
import org.springframework.scheduling.quartz.JobDetailBean;

import workbench.apps.cc.functions.conversion.one.ConvReportHandler;
import workbench.apps.cc.functions.conversion.one.ConvTaskHandler;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.services.EntityManager;
import workbench.entities.generated.JobTaskInfo;
import workbench.entities.generated.JobTaskInfoId;
import workbench.exceptions.Debug;
import workbench.utils.DateUtils;

/**
 * @author Ivan Yang
 *
 */
public class MultipleTaskJobDetail extends JobDetailBean implements SchedulerConstant{

	private static final long serialVersionUID = 6292988011358246766L;

	private static Logger logger = Logger.getLogger(MultipleTaskJobDetail.class);
	
	/*
	 * For AutoGenerateUserKPIInfo  
	 * Add two properties
	 * Liu, Eric 2010-11-24
	 */
    private String intervalTime;
    
	public String getIntervalTime() {
		return intervalTime;
	}

	public void setIntervalTime(String intervalTime) {
		this.intervalTime = intervalTime;
	}

	/*** end ***/

	private List tasks;
	private String jobName;
	private Boolean bizDateRelated = new Boolean(false);
	private String caseTypeId;
	private Trigger trigger;
	private JobInfo jobInfo;
	private boolean tmpTrigger;
	private Boolean operateControl = new Boolean(true);
	
	public MultipleTaskJobDetail(){
		super.setJobClass(MultipleTaskJob.class);
	}
	
	public void init(){
		System.out.println(getFullName());
		tasksValidate();
	}
	
	
	public JobInfo getJobInfo() {
		return jobInfo;
	}

	public void setJobInfo(JobInfo jobInfo) {
		this.jobInfo = jobInfo;
	}

	public Trigger getTrigger() {
		return trigger;
	}

	public void setTrigger(Trigger trigger) {
		this.trigger = trigger;
	}

	public String getCaseTypeId() {
		return caseTypeId;
	}

	public void setCaseTypeId(String caseTypeId) {
		this.caseTypeId = caseTypeId;
	}

	public List getTasks() {
		return tasks;
	}

	public void setTasks(List tasks) {
		this.tasks = tasks;
	}
	
    public Class getJobClass() {
       return MultipleTaskJob.class;
    }

    public void setJobClass(Class jobClass) {
        throw new RuntimeException("Unsupported Method!");
    }
    
	public String getJobName() {
		return jobName;
	}

	public void setJobName(String jobName) {
		this.jobName = jobName;
	}
	
	public Boolean getBizDateRelated() {
		return bizDateRelated;
	}

	public void setBizDateRelated(Boolean bizDateRelated) {
		this.bizDateRelated = bizDateRelated;
	}
	

	public void initTask(){
		for (Iterator iter = getTasks().iterator(); iter.hasNext();) {
			JobTask task = (JobTask) iter.next();
			task.setJobFullName(getFullName());
			task.setCaseTypeId(getCaseTypeId());
		}
	}
	
	public void tasksValidate(){
    	HashMap taskMap = new HashMap();
    	for (Iterator iter = getTasks().iterator(); iter.hasNext();) {
			JobTask task = (JobTask) iter.next();
			if(taskMap.containsKey(task.getSeq())) throw new IllegalArgumentException("Task seq duplicate! task:" + task.getTaskName());
			taskMap.put(task.getSeq(), task);
		}
    	//delete by ouyangtao
/*    	Collections.sort(getTasks(), new Comparator(){
			public int compare(Object o1, Object o2) {
				return ((JobTask) o1).getSeq().compareTo(((JobTask) o2).getSeq());
			}
    	});
    	
    	for (Iterator iter = getTasks().iterator(); iter.hasNext();) {
    		JobTask task = (JobTask) iter.next();
			if(task.getDependentTasks() == null || task.getDependentTasks().size() == 0) continue;
			for (Iterator iterator = task.getDependentTasks().iterator(); iterator.hasNext();) {
				Integer seq = ((JobTask) iterator.next()).getSeq();
				if(seq.intValue() >= task.getSeq().intValue() || !taskMap.containsKey(seq)) throw new IllegalArgumentException("Task dependence error! task:" + task.getTaskName());
			}
		}*/
    
    	List tasks=getTasks();
    	List depList=null;
    	
    	for(int i=0;i<tasks.size();i++){
    		JobTask task=(JobTask)tasks.get(i);
    		depList=task.getDependentTasks();
    		if(depList==null||depList.size()==0) continue;
    		for(int j=0;j<depList.size();j++){
    			JobTask depTask=(JobTask)depList.get(j);
    			if(!taskMap.containsKey(depTask.getSeq())||tasks.indexOf(depTask)>=i){
    				 throw new IllegalArgumentException("Task dependence error! the task:" + task.getTaskName()+" depends on :"+depTask.getTaskName());
    			}
    		}
    	}
    }
    
    public static class MultipleTaskJob implements Job, SchedulerConstant{
		
		public void execute(final JobExecutionContext context) throws JobExecutionException {
			final List taskList = (List) context.getJobDetail().getJobDataMap().get(JOB_PARAMS_TASKS);
			final String jobFullName = (String) context.getJobDetail().getJobDataMap().get(JOB_PARAMS_JOB_FULL_NAME);
			final Boolean bizDateRelated = (Boolean) context.getJobDetail().getJobDataMap().get(JOB_PARAMS_BIZ_DATE_RELATED_FLAG);
			Debug.check(taskList);
			Debug.check(jobFullName);
			Debug.check(bizDateRelated);
			
/*			Collections.sort(taskList, new Comparator(){
				public int compare(Object o1, Object o2) {
					JobTask task1 = (JobTask) o1;
					JobTask task2 = (JobTask) o2;
					return task1.getSeq().compareTo(task2.getSeq());
				}
			});*/
			
			HibernateTemplateEx.getInstance().executeWithSession(new HibernateCallback(){
				public Object doInHibernate(Session session) throws HibernateException, SQLException {

					HashMap taskInfoSeqMap = new HashMap();
					
					ConvTaskHandler.getInstance().setConvTaskLocked(true);
					
					Date wcsBizDate = DateUtils.getBusinessDate("0001");
					
					for (Iterator iter = taskList.iterator(); iter.hasNext();) {
						try {
							
							JobTask task = (JobTask) iter.next();
							JobTaskInfo taskInfo = (JobTaskInfo) EntityManager.get(JobTaskInfo.class, new JobTaskInfoId(jobFullName, wcsBizDate, task.getTaskKey()));
							if(taskInfo == null) {
								taskInfo = new JobTaskInfo(wcsBizDate, jobFullName, task.getTaskKey());
								TaskStatusHelper.taskWait(taskInfo);
							}
							
//							taskInfoSeqMap.put(task.getSeq(), taskInfo);
							if(bizDateRelated.booleanValue() && isExecuted(taskInfo)) {
								logger.info(taskInfo.getTaskName() + "skip...");
								taskInfoSeqMap.put(task.getSeq(), taskInfo);
								continue;
							}
							
							if(isSkip(taskInfoSeqMap, task, taskInfo)) {
								TaskStatusHelper.taskSkip(taskInfo);
								logger.info(taskInfo.getTaskName() + "skip...");
//								continue;
							}
					// added by linhai 20070730
							else {				
								boolean result = execute(context, task, taskInfo, wcsBizDate);
								task.getJobHibernateTemplate().clear();
								
								if (result && ConvReportHandler.isConvJobTask(taskInfo))
//									if (!ConvReportHandler.flushReport(taskInfo, task))
										break;
									
								if (result && task.getForceStopMessage() != null) {
									task.addMessage(task.getForceStopMessage());
									break;
								}
								
							}
							taskInfoSeqMap.put(task.getSeq(), taskInfo);
							
						} catch (HibernateException e) {
							e.printStackTrace();
						}
					}
					
					ConvTaskHandler.getInstance().setConvTaskLocked(false);
					
					return null;
				}
			});
		}

		private boolean isExecuted(JobTaskInfo taskInfo){
			return TASK_STATUS_STOPPED.equals(taskInfo.getStatus());
		}
		
		
		private boolean isSkip(HashMap taskInfoSeqMap, JobTask task, JobTaskInfo taskInfo){
			if(task.getDependentTasks() == null || task.getDependentTasks().size() == 0) return false;
			for (Iterator iter = task.getDependentTasks().iterator(); iter.hasNext();) {
				Integer dependentSeq = ((JobTask) iter.next()).getSeq();
				JobTaskInfo dependentTaskInfo = (JobTaskInfo) taskInfoSeqMap.get(dependentSeq);
				if(!TASK_STATUS_STOPPED.equals(dependentTaskInfo.getStatus())) return true;
			}
			return false;
		}
		
		private boolean execute(JobExecutionContext context, JobTask task, JobTaskInfo taskInfo, Date batchDate){
//			Date bizDate = null;
			TaskStatusHelper.taskStart(taskInfo);
			try {
//				bizDate = task.getBizDate();
				task.addMessage(batchDate, "任务开始执行...");
				String cacheKey = ConvReportHandler.formatCacheKey(taskInfo);
				if (ConvReportHandler.isConvJobTask(taskInfo))
					ConvTaskHandler.getInstance().handle(ConvTaskHandler.RESET, cacheKey, null);
				/*boolean holidayFlag = "Y".equals(TfsBatchHandler.queryBatchCutOver().getHolidayFlag());
				if (holidayFlag && !task.isHolidayJobTask()) {
					task.addMessage(batchDate, "任务取消!");
				} else {
					task.run(context);
				}*/
				task.run(context);
				if (ConvReportHandler.isConvJobTask(taskInfo))
					ConvTaskHandler.getInstance().handle(ConvTaskHandler.FLUSH, cacheKey, null);
				TaskStatusHelper.taskStop(taskInfo);
				return true;
			} catch (Exception e) {
				e.printStackTrace();
				logger.fatal("Execute JobTask Faild!", e);
				TaskStatusHelper.taskFail(taskInfo);
				String msg = "任务异常退出! 异常信息:" + e.getMessage();
				if(msg.length() > 100) msg = msg.substring(0, 100);
				task.addMessage(batchDate, msg);
				task.addMessage(batchDate, "开始进行任务异常清理...");
				try {
					task.rollBack(context);
					task.addMessage(batchDate, "任务异常清理成功!");
				} catch (Exception e1) {
					logger.fatal("JobTask RollBack Faild!", e1);
					task.addMessage(batchDate, "任务异常清理失败!");
				}
				return false;
			} finally {
				task.addMessage(batchDate, "任务执行结束!");
			}
		}
    }

	public boolean isTmpTrigger() {
		return tmpTrigger;
	}

	public void setTmpTrigger(boolean tmpTrigger) {
		this.tmpTrigger = tmpTrigger;
	}

	public Boolean getOperateControl() {
		return operateControl;
	}

	public void setOperateControl(Boolean optionLimit) {
		this.operateControl = optionLimit;
	}


}

