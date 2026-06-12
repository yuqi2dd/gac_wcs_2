/*
 * Created on Mar 20, 2007
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.functions.quartznew;

import java.util.Date;

import workbench.utils.DateUtils;

/**
 * @author Ivan Yang
 *
 */
public class JobInfo {

	private String jobFullName;
	private String jobName;
	private String status;
	private String executeType;
	private Date lastFireTime;
	private Date nextFireTime;
	
	private Integer intervalTime;
	private String dayStartTime;
	private String dayEndTime;	
	
	private MultipleTaskJobDetail jobDetail;
	
	public String getJobFullName() {
		return jobFullName;
	}
	public void setJobFullName(String jobFullName) {
		this.jobFullName = jobFullName;
	}
	public String getJobName() {
		return jobName;
	}
	public void setJobName(String jobName) {
		this.jobName = jobName;
	}
	public Date getNextFireTime() {
		return nextFireTime;
	}
	public void setNextFireTime(Date nextFireTime) {
		this.nextFireTime = nextFireTime;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public MultipleTaskJobDetail getJobDetail() {
		return jobDetail;
	}
	public void setJobDetail(MultipleTaskJobDetail jobDetail) {
		this.jobDetail = jobDetail;
	}
	public String getExecuteType() {
		return executeType;
	}
	public void setExecuteType(String executeType) {
		this.executeType = executeType;
	}
	public Date getLastFireTime() {
		return lastFireTime;
	}
	public void setLastFireTime(Date lastFireTime) {
		this.lastFireTime = lastFireTime;
	}

	public String getLastFireTimeStr() {
		if(getLastFireTime() == null) return "";
		return DateUtils.format(getLastFireTime(), "yyyy-MM-dd HH:mm:ss");
	}
	
	public String getNextFireTimeStr() {
		if(getNextFireTime() == null) return "";
		return DateUtils.format(getNextFireTime(), "yyyy-MM-dd HH:mm:ss");
	}
	
	
	public String getDayStartTimeStr(){
		return this.getJobFullName() + ".DayStartTime";
	}
	
	public String getDayEndTimeStr(){
		return this.getJobFullName() + ".DayEndTime";
	}
	
	public String getIntervalTimeStr(){
		return this.getJobFullName() + ".IntervalTime";
	}
	public Integer getIntervalTime() {
		return intervalTime;
	}
	public void setIntervalTime(Integer intervalTime) {
		this.intervalTime = intervalTime;
	}
	public String getDayStartTime() {
		return dayStartTime;
	}
	public void setDayStartTime(String dayStartTime) {
		this.dayStartTime = dayStartTime;
	}
	public String getDayEndTime() {
		return dayEndTime;
	}
	public void setDayEndTime(String dayEndTime) {
		this.dayEndTime = dayEndTime;
	}
}

