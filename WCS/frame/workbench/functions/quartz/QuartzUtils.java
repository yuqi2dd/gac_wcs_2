package workbench.functions.quartz;

import java.util.Date;
import java.util.Map;

import org.quartz.CronTrigger;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobDetail;
import org.quartz.Scheduler;
import org.quartz.SimpleTrigger;
import org.quartz.Trigger;

import workbench.core.services.IContinuation;
import workbench.exceptions.Debug;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.quartz.job.JobConstants;
import workbench.functions.quartz.job.JobDescriptor;
import workbench.functions.quartz.job.JobHolder;
import workbench.functions.quartz.util.PeriodicConfig;
import workbench.functions.quartz.util.PeriodicConstants;

public class QuartzUtils implements PeriodicConstants, JobConstants{
	public static void removeJobGroup(Scheduler scheduler, String groupName){
		Debug.check(groupName);
		try{
			String[] jobs = scheduler.getJobNames(groupName);
			if(jobs != null){
				int i,n=jobs.length;
				for(i=0;i<n;i++){
					String jobName = jobs[i];
					//scheduler.unscheduleJob(jobName,groupName);
					scheduler.deleteJob(jobName,groupName);
				}
			}
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}
	public static void removeJobGroupExcept(Scheduler scheduler,String groupName,String exceptJobName){
		Debug.check(groupName);
		try{
			String[] jobs = scheduler.getJobNames(groupName);
			if(jobs != null){
				int i,n=jobs.length;
				for(i=0;i<n;i++){
					String jobName = jobs[i];
					//scheduler.unscheduleJob(jobName,groupName);
					if(jobName.equals(exceptJobName))//skip the except job
						continue;
					scheduler.deleteJob(jobName,groupName);
				}
			}
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}
	public static void clearJob(Scheduler scheduler){
		try{
			String[] groups = scheduler.getJobGroupNames();
			int i,n=groups.length;
			for(i=0;i<n;i++){
				removeJobGroup(scheduler, groups[i]);
			}
		}catch(Exception e){
			throw Exceptions.source(e);
		}		
	}
	
    public static Trigger makeTrigger(PeriodicConfig config){
    	Trigger trigger;
    	if(isCronTrigger(config)){
    	    trigger = getCronTrigger(config);
    	}else{ 
    		trigger = getSimpleTrigger(config);
    	}
    	if(config.getMisfireInstruction() == DEFAULT_MISFIRE_INSTRUCTION){
    		trigger.setMisfireInstruction(Trigger.MISFIRE_INSTRUCTION_SMART_POLICY);
    	}else{
    		trigger.setMisfireInstruction(config.getMisfireInstruction());
    	}
    	return trigger;
    }
    
    public static JobDescriptor makeJobDescriptor(JobDetail job){
		JobDescriptor jd = new JobDescriptor();
		jd.setJobGroup(job.getGroup());
		jd.setJobName(job.getName());
		jd.setContinuation((IContinuation)job.getJobDataMap().get(CONTINUATION_NAME));
		if(job.getJobClass() == JobHolder.class){
			jd.setJobClass((Class)job.getJobDataMap().get(JOB_CLASS_NAME));
		}else{
			jd.setJobClass(job.getJobClass());
		}
		jd.setArgs(job.getJobDataMap());
		jd.setDescription(job.getDescription());
		jd.setVolatile(job.isVolatile());
		jd.setShouldRecover(job.requestsRecovery());
		jd.setDurable(job.isDurable());
		return jd;
    }
    
    public static JobDetail makeJobDetail(JobDescriptor jd){
		JobDetail jobDetail = QuartzUtils.makeJobDetail(jd.getJobGroup(),jd.getJobName(),jd.getJobClass(), jd.getArgs(),jd.isDurable());
		jobDetail.setVolatility(jd.isVolatile());
		jobDetail.setRequestsRecovery(jd.isShouldRecover());
		jobDetail.setDescription(jd.getDescription());
	    if(jd.getContinuation() != null)
	    	jobDetail.getJobDataMap().put(CONTINUATION_NAME, jd.getContinuation());
	    return jobDetail;
    }
    
    public static JobDetail makeJobDetail(String jobGroup, String jobName, Class jobClass, Map jobArgs,boolean durable){
		Debug.check(jobGroup);
		Debug.check(jobName);
		Debug.check(jobClass);
		
    	JobDetail detail = new JobDetail();
    	detail.setGroup(jobGroup);
		detail.setName(jobName);
		
		if(Job.class.isAssignableFrom(jobClass)){
			detail.setJobClass(jobClass);
			if(jobArgs != null){
				JobDataMap jobDataMap = new JobDataMap();
				jobDataMap.putAll(jobArgs);
				detail.setJobDataMap(jobDataMap);
			}
		}else{
			Debug.check(Runnable.class.isAssignableFrom(jobClass));
			JobDataMap jobDataMap = new JobDataMap();
			jobDataMap.put(JOB_CLASS_NAME,jobClass.getName());
			if(jobArgs != null)
				jobDataMap.putAll(jobArgs);
			detail.setJobDataMap(jobDataMap);
			detail.setJobClass(JobHolder.class);
		}    	
		detail.setDurability(durable);
		return detail;
    }
    
    public static boolean isCronTrigger(PeriodicConfig config){
    	if(MODE_PERIODIC.equals(config.getMode())&&!(PERIODIC_MODE_BY_DAY.equals(config.getPeriodicMode())&&DAY_MODE_INTERVAL.equals(config.getDayMode())))
    		return true;
    	if(MODE_CRON.equals(config.getMode()))
    		return true;
    	return false;
    }
    
    static CronTrigger getCronTrigger(PeriodicConfig config){
    	CronTrigger trigger = new CronTrigger();
    	/*Date startTime = config.getStartTime();
    	Calendar cal = Calendar.getInstance();
    	cal.set(1900+startTime.getYear(),startTime.getMonth(),startTime.getDate(),0,0,0);
    	trigger.setStartTime(cal.getTime());
    	*/
    	Date startTime = config.getStartTime();
    	if(startTime != null)
    		trigger.setStartTime(startTime);
    	trigger.setEndTime(config.getEndTime());
    	try{
    		trigger.setCronExpression(config.toCronExpression());
    	}catch(Exception e){
    		throw Exceptions.source(e);
    	}
    	//Debug.traceErr("**************************************"+config.getCronExpression());
    	return trigger;
    }
    
    static SimpleTrigger getSimpleTrigger(PeriodicConfig config){
    	SimpleTrigger trigger = new SimpleTrigger();
    	Date startTime = config.getStartTime();
    	if(startTime != null){
    //	if(startTime == null)
    //		startTime = new Date();
    	// start time can not be null

    		trigger.setStartTime(startTime);
    	}else{
    		trigger.setStartTime(new Date());
    	}
    	trigger.setRepeatCount(config.getRepeatCount());
    	trigger.setEndTime(config.getEndTime());
    	trigger.setRepeatInterval(config.getInterval());
    	if(MODE_PERIODIC.equals(config.getMode())&&PERIODIC_MODE_BY_DAY.equals(config.getPeriodicMode())&&DAY_MODE_INTERVAL.equals(config.getDayMode())){
    		trigger.setRepeatInterval(((long)config.getIntervalDay())*24*60*60*1000);
    		trigger.setRepeatCount(SimpleTrigger.REPEAT_INDEFINITELY);
    	}
    	return trigger;
    }
    
	public static PeriodicConfig getPeriodicConfigFromTrigger(Trigger trigger){
	    if(trigger == null)
	    	return null;		
		PeriodicConfig config = new PeriodicConfig();
	    config.setStartTime(trigger.getStartTime());
	    config.setEndTime(trigger.getEndTime());
	    if(trigger instanceof SimpleTrigger){
	    	SimpleTrigger st = (SimpleTrigger)trigger;
	    	int repeatCount = st.getRepeatCount();
	    	if(repeatCount == -1){
	    		config.setMode(MODE_PERIODIC);
	    		config.setPeriodicMode(PERIODIC_MODE_BY_DAY);
	    		config.setDayMode(DAY_MODE_INTERVAL);
	    		config.setIntervalDay((int)(st.getRepeatInterval()/(24*60*60*1000)));
	    	}else{
	    		config.setMode(MODE_REPEAT);
	    		config.setRepeatCount(st.getRepeatCount());
	    		config.setInterval(st.getRepeatInterval());
	    	}
	    }else{
	    	CronTrigger ct = (CronTrigger)trigger;
	    	String cronExpression = ct.getCronExpression();
	    	config.fromCronExpression(cronExpression);
	    }
		return config;
	}   
	
	public static void setJob(Scheduler scheduler, Trigger trigger, JobDetail jobDetail){
		try{
		//	if(logger.isDebugEnabled())
		//		logger.debug("job.delete_job::"+jobDetail);
		    if(trigger.getStartTime() == null)
		    {
		    	trigger.setStartTime(new Date());
		    }
			scheduler.deleteJob(jobDetail.getName(),jobDetail.getGroup());//TODO  防止同一个job重复执行
		    
		//	if(logger.isDebugEnabled())
		//		logger.debug("job.schedule_job::"+jobDetail);
		    
			scheduler.scheduleJob(jobDetail,trigger);			
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}	
	
	public static String triggerStateToString(int triggerState){
		if(triggerState ==  Trigger.STATE_NONE)
			return JobConstants.TRIGGER_STATE_DELETED;
		
        if(triggerState ==  Trigger.STATE_COMPLETE)
        	return JobConstants.TRIGGER_STATE_COMPLETE;

        if(triggerState ==  Trigger.STATE_PAUSED)
        	return JobConstants.TRIGGER_STATE_PAUSED;
        
        if(triggerState ==  Trigger.STATE_ERROR)
        	return JobConstants.TRIGGER_STATE_ERROR;

        if(triggerState ==  Trigger.STATE_BLOCKED)
        	return JobConstants.TRIGGER_STATE_BLOCKED;


        return JobConstants.TRIGGER_STATE_WAITING;		
	}
}
