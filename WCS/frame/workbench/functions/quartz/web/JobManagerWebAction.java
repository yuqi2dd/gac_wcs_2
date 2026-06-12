package workbench.functions.quartz.web;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.quartz.SimpleTrigger;

import workbench.core.db.SQL;
import workbench.core.java.util.GenericBean;
import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.quartz.job.IJobScheduler;
import workbench.functions.quartz.job.JobConstants;
import workbench.functions.quartz.job.JobDescriptor;
import workbench.functions.quartz.job.JobScheduler;
import workbench.functions.quartz.util.PeriodicConfig;

public class JobManagerWebAction extends DaoWebAction{
	private static final long serialVersionUID = -8650564149878152471L;
	String jobClassName;
	String schedulerName = JobScheduler.DEFAULT_JOB_SCHEDULER;
	
	String jobGroup;
	
	Map defaultArgs;
	
	List argNames;
	
	boolean supportManual;
	
	public JobManagerWebAction(){}
	
	public void setSupportManual(boolean supportManual){
		this.supportManual = supportManual;
	}
	
	public void setJobClassName(String jobClassName){
		this.jobClassName = jobClassName;
	}
	
	public void setJobGroup(String jobGroup){
		this.jobGroup = jobGroup;
	}
	
	public void setSchedulerName(String schedulerName){
		this.schedulerName = schedulerName;
	}
		
	public List getArgNames() {
		return argNames;
	}

	public void setArgNames(List argNames) {
		this.argNames = argNames;
	}

	public Map getDefaultArgs() {
		return defaultArgs;
	}

	public void setDefaultArgs(Map defaultArgs) {
		this.defaultArgs = defaultArgs;
	}
	
	public Map buildArgs(){
		Map args = new HashMap();
		if(defaultArgs != null)
			args.putAll(args);
		if(argNames != null){
			Map argValues = requestExistingVars(argNames);
			args.putAll(argValues);
		}
		return args;
	}

	protected Class requestJobClass(){
		try{
			return Class.forName(jobClassName);
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}
	
	protected SQL getAppendCond(){
		if(jobGroup == null)
			return null;
		return SQL.begin().sql(" o.jobGroup=? order by JOB_NAME",jobGroup).end();
	}
	
	protected String requestJobGroup(){
		if(jobGroup == null)
			return request("jobGroup").stripedStringValue();
		return jobGroup;
	}
	
	protected String requestJobName(){
		return request("jobName").stripedStringValue(jobClassName);
	}
	
	protected void scheduleJob(JobDescriptor jd){
		JobScheduler.getInstance(schedulerName).schedule(jd);
	}
	
	protected IJobScheduler getScheduler(){
		return JobScheduler.getInstance(schedulerName);
	}
	
	protected PeriodicConfig requestPeriodicConfig(){
		PeriodicConfig pc = new PeriodicConfig();
		requestPeriodicConfig(pc);
		return pc;
	}
	
	public Object actSchedule(){
		Class jobClass = requestJobClass();
		JobDescriptor jd = new JobDescriptor();
		jd.setJobClass(jobClass);
		jd.setSchedulerName(schedulerName);
		String jobGroup = requestJobGroup();
		jd.setJobGroup(jobGroup);
		String jobName = requestJobName();
		if(jobName != null)
			jd.setJobName(jobName);
		PeriodicConfig pc = requestPeriodicConfig();
		jd.setPeriodicConfig(pc);
		Map args = buildArgs();
		jd.setArgs(args);
		
		if(supportManual){
			getScheduler().removeJob(JobConstants.MANUAL_JOB_PREFIX+jobGroup,jobName);
		}
		scheduleJob(jd);
		return success();
	}
	
	public Object actTriggerNow(){
		String jobGroup = requestJobGroup();
		String jobName = requestJobName();
		JobDescriptor jobDescriptor = getScheduler().getJobDescriptor(jobGroup,jobName);
		if(jobDescriptor == null)
			throw Exceptions.code("job.err_missing_job").param(jobGroup).param(jobName);
		thisObj.put("jobDescriptor",jobDescriptor);
		GenericBean bean = new GenericBean(jobDescriptor,false);
		JobDescriptor manualJd = (JobDescriptor)bean.cloneInstance(false);
		manualJd.setJobGroup(JobConstants.MANUAL_JOB_PREFIX+manualJd.getJobGroup());
		manualJd.setPeriodicConfig(PeriodicConfig.once(null));
		thisObj.put("manualJobDescriptor",manualJd);
		scheduleJob(manualJd);	
		return success();
	}
	
	public Object actGetJobDescriptor(){
		String jobGroup = requestJobGroup();
		String jobName = requestJobName();
		JobDescriptor jobDescriptor = getScheduler().getJobDescriptor(jobGroup,jobName);
		thisObj.put("jobDescriptor",jobDescriptor);
		if(supportManual){
			JobDescriptor manualJd = getScheduler().getJobDescriptor(JobConstants.MANUAL_JOB_PREFIX+jobGroup,jobName);
			thisObj.put("manualJobDescriptor",manualJd);
		}
		//JobDescriptor jd = getScheduler();
		return success();
	}
	
	public Object actViewConfig(){
		String jobGroup = requestJobGroup();
		String jobName = requestJobName();
		PeriodicConfig config = getScheduler().getPeriodicConfig(jobGroup,jobName);
		thisObj.put("config",config);
		//JobDescriptor jd = getScheduler();
		return success();		
	}
	
	public Object actRemoveJob(){
		String jobGroup = requestJobGroup();
		String jobName = requestJobName();
		if(supportManual){
			getScheduler().removeJob(JobConstants.MANUAL_JOB_PREFIX+jobGroup,jobName);
			thisObj.remove("manualJobDescriptor");			
		}
		getScheduler().removeJob(jobGroup, jobName);
		thisObj.remove("jobDescriptor");
		return success();
	}
	
	public Object actRemoveManualJob(){
		String jobGroup = requestJobGroup();
		String jobName = requestJobName();
		getScheduler().removeJob(JobConstants.MANUAL_JOB_PREFIX+jobGroup,jobName);
		thisObj.remove("manualJobDescriptor");
		return success();
	}
	
	public Object actRemoveGroup(){
		String jobGroup = requestJobGroup();
		if(supportManual){
			getScheduler().removeGroup(JobConstants.MANUAL_JOB_PREFIX+jobGroup);
			thisObj.remove("manualJobDescriptor");			
		}		
		getScheduler().removeGroup(jobGroup);
		return success();
	}
	
	public Object actClear(){
		getScheduler().clear();
		return success();
	}
	
	public Object actStart(){
		getScheduler().start();
		return success();
	}
	
	public Object actShutdown(){
		getScheduler().shutdown();
		return success();
	}
	
	public Object actSuspend(){
		getScheduler().suspend();
		return success();
	}
	
	public Object actValidatePeriodicConfig(){
		PeriodicConfig pc = requestPeriodicConfig();
		getScheduler().validatePeriodicConfig(pc);
		return success();
	}
	
	public Object actUpdateTrigger(){
		String jobGroup = requestJobGroup();
		String jobName = requestJobName();
		PeriodicConfig pc = requestPeriodicConfig();
		getScheduler().updatePeriodicConfig(jobGroup, jobName, pc);
		return actGetJobDescriptor();
	}
	
	void requestPeriodicConfig(PeriodicConfig periodicConfig){
        periodicConfig.setMode(request("mode").stringValue());
		periodicConfig.setCronExpression(request("cronExpression").stripedStringValue());

		periodicConfig.setDayForMonth(request("dayForMonth").intValue(-2));
        periodicConfig.setDayForYear(request("dayForYear").intValue(-2));
        periodicConfig.setDayOfWeek(getRequest().getParameterValues("dayOfWeek"));
        periodicConfig.setDayMode(request("dayMode").stringValue());
        periodicConfig.setEndTime(request("endTime").dateValue());
        periodicConfig.setInterval(request("interval").longValue(1000));
        periodicConfig.setIntervalDay(request("intervalDay").intValue(-2));
        periodicConfig.setMonthMode(request("monthMode").stringValue());
        periodicConfig.setNumOfMonthForDay(request("numOfMonthForDay").intValue(-2));
        periodicConfig.setNumOfMonthForWeek(request("numOfMonthForWeek").intValue(-2));
        periodicConfig.setPeriodicMode(request("periodicMode").stringValue());
        periodicConfig.setRepeatCount(request("repeatCount").intValue(SimpleTrigger.REPEAT_INDEFINITELY));
        periodicConfig.setStartTime(request("startTime").dateValue());
        periodicConfig.setWeekForMonth(request("weekForMonth").intValue(-2));
        periodicConfig.setWeekForYear(request("weekForYear").intValue(-2));
        periodicConfig.setWeekNumForMonth(request("weekNumForMonth").intValue(-2));
        periodicConfig.setWeekNumForYear(request("weekNumForYear").intValue(-2));
        periodicConfig.setYearMode(request("yearMode").stringValue());   
	}
	
}