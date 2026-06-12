package workbench.functions.quartz.job;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import workbench.core.services.IContinuation;
import workbench.exceptions.Debug;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.quartz.util.PeriodicConfig;

public class JobDescriptor implements JobConstants, IContinuation{

	private static final long serialVersionUID = 398875730725735539L;
	
	String schedulerName = JobScheduler.DEFAULT_JOB_SCHEDULER;
	String jobGroup;
	String jobName;
	Class jobClass;
	Map args;
	
	PeriodicConfig periodicConfig;
	
	IContinuation continuation;
	
	/**
     * Whether or not the <code>Job</code> should remain stored after it is
     * orphaned (no Triggers point to it).
	 */
	boolean durable;
	
	// slave job is triggered as continuation of other job, itself will not be triggered directly
	boolean slave;
	
	/**
     * Whether or not the <code>Job</code> should not be persisted in the
     * JobStore for re-use after program
     * restarts.
	 */
	boolean isVolatile;
	
	/**
     * Set whether or not the the JobScheduler should re-execute
     * the Job if a 'recovery' or 'fail-over' situation is
     * encountered.
     */
    boolean shouldRecover;
	
	private String description;
	private Date nextFireTimeValue;
	private Date prevFireTimeValue;
	private String triggerState;
	
	public boolean isShouldRecover(){
		return shouldRecover;
	}
	
	public void setShouldRecover(boolean shouldRecover){
		this.shouldRecover = shouldRecover;
	}
	
	public boolean isVolatile(){
		return isVolatile;
	}
	
	public void setVolatile(boolean isVolatile){
		this.isVolatile = isVolatile;
	}
	
	public boolean isSlave(){
		return slave;
	}
	
	public void setSlave(boolean slave){
		this.slave = slave;
	}
	
	public boolean isDurable(){
		return durable;
	}
	
	public void setDurable(boolean durable){
		this.durable = durable;
	}
	
	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Date getNextFireTimeValue() {
		return nextFireTimeValue;
	}

	public void setNextFireTimeValue(Date nextFireTimeValue) {
		this.nextFireTimeValue = nextFireTimeValue;
	}

	public Date getPrevFireTimeValue() {
		return prevFireTimeValue;
	}

	public void setPrevFireTimeValue(Date prevFireTimeValue) {
		this.prevFireTimeValue = prevFireTimeValue;
	}
	
	public Date getStartTimeValue(){
		if(periodicConfig == null)
			return null;
		return periodicConfig.getStartTime();
	}
	
	public Date getEndTimeValue(){
		if(periodicConfig == null)
			return null;
		return periodicConfig.getEndTime();
	}

	public String getTriggerState() {
		return triggerState;
	}

	public void setTriggerState(String triggerState) {
		this.triggerState = triggerState;
	}

	public String getSchedulerName(){
		return schedulerName;
	}
	
	public void setSchedulerName(String schedulerName){
		this.schedulerName = schedulerName;
	}

	public Map getArgs() {
		return args;
	}
	
	public void setArgs(Map args){
		this.args = args;
	}

	public JobDescriptor addArg(String name, Object value){
		if(args == null)
			args = new HashMap();
		args.put(name,value);
		return this;
	}
	
	public JobDescriptor addArg(String name, int value){
		return addArg(name, new Integer(value));
	}
	
	public JobDescriptor addArg(String name, double value){
		return addArg(name, new Double(value));
	}
	
	public JobDescriptor addArgs(Map args){
		if(this.args == null)
			this.args = new HashMap();
		this.args.putAll(args);
		return this;
	}
	
	public Class getJobClass() {
		return jobClass;
	}

	public void setJobClass(Class jobClass) {
		Debug.check(jobClass);
		this.jobClass = jobClass;
	}

	public String getJobGroup() {
		return jobGroup;
	}

	public void setJobGroup(String jobGroup) {
		Debug.check(jobGroup);
		this.jobGroup = jobGroup;
	}

	public String getJobName() {
		if(jobName == null){
			//@INFO it is more safe to use full name
			return jobClass.getName();
		}		
		return jobName;
	}

	public void setJobName(String jobName) {
		Debug.check(jobName);
		this.jobName = jobName;
	}

	public PeriodicConfig getPeriodicConfig() {
		return periodicConfig;
	}

	public void setPeriodicConfig(PeriodicConfig periodicConfig) {
		Debug.check(periodicConfig);
		this.periodicConfig = periodicConfig;
	}

	public IContinuation getContinuation() {
		return continuation;
	}

	public void setContinuation(IContinuation continuation) {
		this.continuation = continuation;
	}
	
	public void validate(){
		if(jobName == null)
			throw Exceptions.code("job.err_no_job_name").param(this);
	}
	
	public void continueWith(Object result){
		if(durable){
			PeriodicConfig pc = periodicConfig != null ? periodicConfig : PeriodicConfig.once(null);
			JobScheduler.getInstance(schedulerName).updatePeriodicConfig(jobGroup,jobName,pc);
		}else{
			JobScheduler.getInstance(schedulerName).schedule(this);
		}
	}

}
