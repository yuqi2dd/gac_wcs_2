/*
 * Created on Mar 13, 2007
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.functions.quartznew;

import java.util.Calendar;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;

import net.atos.wcs.batch.GacBatchHandler;

import org.apache.log4j.Logger;
import org.quartz.JobExecutionContext;
import org.springframework.beans.factory.BeanNameAware;

import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.entities.generated.JobTaskLog;
import workbench.utils.DateUtils;

/**
 * @author Ivan Yang
 * 
 */
public abstract class JobTask implements BeanNameAware, SchedulerConstant {

	static Logger logger = Logger.getLogger(JobTask.class);
	
	public abstract void run(JobExecutionContext context) throws Exception;

	public abstract void rollBack(JobExecutionContext context) throws Exception;

	private String taskKey;

	private String taskName;
	
	private String jobFullName;
	
	private String caseTypeId;

	private Integer seq;

	private List dependentTasks;
	
	private boolean ignoreLog = false;
	
	private boolean holidayJobTask = false;

	protected void addMessage(Date bizDate, String message) {
		
		if (message != null)
			logger.info(message);
		else 
			return;
		
		if (isIgnoreLog()) return;
		
		JobTaskLog info = new JobTaskLog();
		info.setJobFullName(getJobFullName());
		info.setBizDate(bizDate);
		info.setLogTime(new Date());
		String st=null;
		if(message.length()>=490){
			byte[] b=message.getBytes();
			if(b.length>500){
				st=new String(b,0,500);
				message=st;
			}
			
		}
		info.setMessage(message);
		info.setTaskKey(getTaskKey());
		TaskInfoStore.getInstance().save(info);
	}

	protected void addMessage(String message) {
		
		if (message != null)
			logger.info(message);
		else 
			return;
		
		if (isIgnoreLog()) return;
		
		JobTaskLog info = new JobTaskLog();
		info.setJobFullName(getJobFullName());
		//info.setBizDate(TfsBatchHandler.getInstance().getCurrBatchDate());
		info.setBizDate(GacBatchHandler.getWcsCutOver().getCurrDate());
		
		info.setLogTime(new Date());
		String st=null;
		if(message.length()>=490){
			byte[] b=message.getBytes();
			
			if(b.length>500){
				st=new String(b,0,500);
				message=st;
			}
			
		}
		info.setMessage(message);
		info.setTaskKey(getTaskKey());
		TaskInfoStore.getInstance().save(info);
	}
	
protected void addMessagePreDate(String message) {
		
		if (message != null)
			logger.info(message);
		else 
			return;
		
		if (isIgnoreLog()) return;
		
		JobTaskLog info = new JobTaskLog();
		info.setJobFullName(getJobFullName());
		//info.setBizDate(TfsBatchHandler.getInstance().getCurrBatchDate());
		info.setBizDate(GacBatchHandler.getWcsCutOver().getPreDate());
		
		info.setLogTime(new Date());
		String st=null;
		if(message.length()>=490){
			byte[] b=message.getBytes();
			
			if(b.length>500){
				st=new String(b,0,500);
				message=st;
			}
			
		}
		info.setMessage(message);
		info.setTaskKey(getTaskKey());
		TaskInfoStore.getInstance().save(info);
	}
	
	public void addMessages(String message) {
		this.addMessage(message);
	}
	
	public List getDependentTasks() {
		return dependentTasks;
	}

	public void setDependentTasks(List dependentTasks) {
		this.dependentTasks = dependentTasks;
	}

	public Integer getSeq() {
		return seq;
	}

	public void setSeq(Integer seq) {
		this.seq = seq;
	}

	public String getTaskName() {
		return taskName;
	}

	public void setTaskName(String taskName) {
		this.taskName = taskName;
	}

	public void setBeanName(String name) {
		setTaskKey(name);
	}

	public String getTaskKey() {
		return taskKey;
	}

	public void setTaskKey(String taskKey) {
		this.taskKey = taskKey;
	}

	public String getCaseTypeId() {
		return caseTypeId;
	}

	public void setCaseTypeId(String caseTypeId) {
		this.caseTypeId = caseTypeId;
	}

	public String getJobFullName() {
		return jobFullName;
	}

	public void setJobFullName(String jobFullName) {
		this.jobFullName = jobFullName;
	}


	/**
	 * 获得当前业务日期
	 * 
	 * @return
	 */
	public final Date getBizDate(){
		return SchedulerService.getBizDate(getCaseTypeId());
	}


	/**
	 * 获得当前业务日期
	 * 
	 * @return
	 */
	public final Date getBizDate(String caseTypeId){
		return SchedulerService.getBizDate(caseTypeId);
	}
	/**
	 * 获得下一业务日期
	 * 
	 * @return
	 */
	public final Date getNextBizDate(){
		if (true) throw new RuntimeException("Invalid Method!");
		return SchedulerService.getNextBizDate(getCaseTypeId());
	}
	

	/**
	 * 获得上一业务日期
	 * 
	 * @return
	 */
	public final Date getPreBizDate(){
		return SchedulerService.getPreBizDate(getCaseTypeId());
	}
	
	/**
	 * 获得上一业务日期
	 * 
	 * @return
	 */
	public final Date getPreBizDate(String caseTypeId){
		return SchedulerService.getPreBizDate(caseTypeId);
	}
	
	/**
	 * 获得上一业务日期至当前业务日期的所有业务日期（不包含当前业务日期）
	 * 
	 * @return
	 */
	public final LinkedList getBizDates(){
		LinkedList list = new LinkedList();
		Date bizDate = getBizDate();
		Date preBizDate = getPreBizDate();
		if(preBizDate.after(bizDate)||preBizDate.equals(bizDate)) return list;
		while(true){
			list.add(preBizDate);
			Calendar calendar = DateUtils.getCalendar(preBizDate);
			calendar.add(Calendar.DATE, 1);
			preBizDate = calendar.getTime();
			if(DateUtils.format(bizDate, "yyyyMMdd").equals(DateUtils.format(preBizDate, "yyyyMMdd"))) break;
		}
		return list;
	}
	
	/**
	 * 获得上一业务日期至当前业务日期的所有业务日期（不包含上一业务日期）
	 * 
	 * @return
	 */
	public final LinkedList getCurBizDates(){
		LinkedList list = new LinkedList();
		Date bizDate = getBizDate();
		Date preBizDate = getPreBizDate();
		if(preBizDate.after(bizDate)||preBizDate.equals(bizDate)) return list;
		while(true){
			Calendar calendar = DateUtils.getCalendar(preBizDate);
			calendar.add(Calendar.DATE, 1);
			preBizDate = calendar.getTime();
			list.add(preBizDate);
			if(DateUtils.format(bizDate, "yyyyMMdd").equals(DateUtils.format(preBizDate, "yyyyMMdd"))) break;
			
		}
		return list;
	}
	
	public HibernateTemplateEx getJobHibernateTemplate(){
		return HibernateTemplateEx.getInstance();
	}

	public boolean isIgnoreLog() {
		return ignoreLog;
	}

	public void setIgnoreLog(boolean ignoreLog) {
		this.ignoreLog = ignoreLog;
	}
	
	private String forceStopMessage;
	
	public void setForceStopMessage(String forceStopMessage) {
		this.forceStopMessage = forceStopMessage;
	}
	
	public String getForceStopMessage() {
		 return this.forceStopMessage;
	}

	public boolean isHolidayJobTask() {
		return holidayJobTask;
	}

	public void setHolidayJobTask(boolean holidayJobTask) {
		this.holidayJobTask = holidayJobTask;
	}
	
}
