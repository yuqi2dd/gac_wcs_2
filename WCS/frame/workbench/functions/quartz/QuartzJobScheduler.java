package workbench.functions.quartz;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.quartz.JobDetail;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.Trigger;



import workbench.exceptions.Debug;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.quartz.job.IJobScheduler;
import workbench.functions.quartz.job.JobConstants;
import workbench.functions.quartz.job.JobDescriptor;
import workbench.functions.quartz.util.PeriodicConfig;

public class QuartzJobScheduler implements IJobScheduler, JobConstants{
	static Log logger = LogFactory.getLog(QuartzJobScheduler.class);
	String name;
	Scheduler scheduler;
	boolean supportManual;
	
	public String getName(){
		return name;
	}
	
	public void setName(String name){
		this.name = name;
	}
	
	public void setQuartzScheduler(Scheduler scheduler){
		this.scheduler = scheduler;
	}
	
	public Scheduler getQuartzScheduler(){
		return scheduler;
	}

	public void clear() {
		QuartzUtils.clearJob(scheduler);
	}
	
	public void validatePeriodicConfig(PeriodicConfig config){
		QuartzUtils.makeTrigger(config);
	}

	public boolean existsJob(String groupName, String jobName) {
		try{
			JobDetail detail = scheduler.getJobDetail(jobName,groupName);
			return detail != null;
		}catch(Exception e){
			logger.trace("job.err_existsJob",e);
			return false;
		}
	}
	
	public boolean isJobScheduled(String jobGroup, String jobName){
		try{
			return scheduler.getTrigger(jobName,jobGroup) != null;
		}catch(Exception e){
			logger.debug(e);
			return false;
		}
	}

	public boolean isShutdown() {
		try{
			return scheduler.isShutdown();
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}

	public void removeGroup(String groupName) {
		if(supportManual){
			QuartzUtils.removeJobGroup(scheduler,MANUAL_JOB_PREFIX+groupName);
		}
		QuartzUtils.removeJobGroup(scheduler,groupName);
	}
	public void removeGroupExcept(String groupName,String exceptJob) {
		if(supportManual){
			QuartzUtils.removeJobGroupExcept(scheduler,MANUAL_JOB_PREFIX+groupName,exceptJob);
		}
		QuartzUtils.removeJobGroupExcept(scheduler, groupName, exceptJob);
	}

	public void removeJob(String groupName, String jobName) {
		Debug.check(groupName);
		Debug.check(jobName);
		try{
			if(supportManual){
				scheduler.deleteJob(jobName,MANUAL_JOB_PREFIX+groupName);
			}
		    scheduler.deleteJob(jobName,groupName);
		}catch(SchedulerException se){
			throw Exceptions.source(se);
		}
	}

	public void resume() {
		try{
			scheduler.resumeAll();
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}

	public void shutdown() {
		try{
			scheduler.shutdown();
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}

	public void start() {
		try{
			scheduler.start();
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}

	public void suspend() {
		try{
			scheduler.pauseAll();
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}
	
	public PeriodicConfig getPeriodicConfig(String groupName, String jobName){
		try{
			Trigger trigger = scheduler.getTrigger(jobName, groupName);
			return QuartzUtils.getPeriodicConfigFromTrigger(trigger);
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}	
	
	JobDescriptor _getFromJobDetail(String groupName, String jobName) throws Exception{
		JobDetail job = scheduler.getJobDetail(jobName,groupName);
		if(job == null)
			return null;
		JobDescriptor jd = QuartzUtils.makeJobDescriptor(job);
		jd.setSchedulerName(getName());
		
		return jd;
	}
	
	public JobDescriptor getJobDescriptor(String groupName, String jobName) {
		try{
			JobDescriptor jd = _getFromJobDetail(groupName, jobName);
			if(jd == null)
				return null;
			// assume trigger name is the same as job name
			Trigger trigger = scheduler.getTrigger(jobName,groupName);
			//if(trigger == null)
			//	return null;
			PeriodicConfig pc = QuartzUtils.getPeriodicConfigFromTrigger(trigger);
			
			jd.setPeriodicConfig(pc);
			
			if(trigger != null){
				jd.setPrevFireTimeValue(trigger.getPreviousFireTime());
				jd.setNextFireTimeValue(trigger.getNextFireTime());
				int triggerState = scheduler.getTriggerState(trigger.getName(),trigger.getGroup());
				jd.setTriggerState(QuartzUtils.triggerStateToString(triggerState));
			}
			return jd;
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}	
	
	public JobDescriptor triggerNow(String jobGroup, String jobName){
		try{
			JobDescriptor jd = _getFromJobDetail(jobGroup,jobName);
			if(jd == null)
				throw Exceptions.code("job.err_missing_job").param(jobGroup).param(jobName);
			// we know that jobDescriptor is copyed
			jd.setJobGroup(JobConstants.MANUAL_JOB_PREFIX+jobGroup);
			jd.setPeriodicConfig(null);
			schedule(jd);
			return jd;
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}
	
	public void schedule(JobDescriptor jd) {
		if(jd.getJobGroup() == null)
			jd.setJobGroup(JobDescriptor.DEFAULT_JOB_GROUP);
		if(jd.getPeriodicConfig() == null)
			jd.setPeriodicConfig(PeriodicConfig.once(null));
		JobDetail jobDetail = QuartzUtils.makeJobDetail(jd);

		Trigger trigger = QuartzUtils.makeTrigger(jd.getPeriodicConfig());
	    trigger.setJobName(jobDetail.getName());
	    trigger.setJobGroup(jobDetail.getGroup());
	    trigger.setName(jobDetail.getName());
	    trigger.setGroup(jobDetail.getGroup());
	    if(supportManual && !jd.getJobGroup().startsWith(MANUAL_JOB_PREFIX)){
	    	removeJob(MANUAL_JOB_PREFIX+jd.getJobGroup(),jd.getJobName());
	    }
	    QuartzUtils.setJob(scheduler, trigger,jobDetail);
	}
	
	public void store(JobDescriptor jd){
		if(jd.getJobGroup() == null)
			jd.setJobGroup(JobDescriptor.DEFAULT_JOB_GROUP);
		jd.setDurable(true);
		if(jd.getPeriodicConfig() != null){
			schedule(jd);
		}else{
			JobDetail jobDetail = QuartzUtils.makeJobDetail(jd);
		    try{
		    	scheduler.addJob(jobDetail,true);
		    }catch(Exception e){
		    	throw Exceptions.source(e);
		    }
		}
	}

	public void updatePeriodicConfig(String jobGroup, String jobName, PeriodicConfig config) {
		if(jobGroup == null)
			jobGroup = JobDescriptor.DEFAULT_JOB_GROUP;
		Trigger trigger = QuartzUtils.makeTrigger(config);
		trigger.setGroup(jobGroup);
		trigger.setName(jobName);
		trigger.setJobName(jobName);
		trigger.setJobGroup(jobGroup);
		try{
			if(scheduler.rescheduleJob(jobName, jobGroup,trigger) == null)
				scheduler.scheduleJob(trigger);
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}

	public void resumeGroup(String jobGroup) {
		try{
			scheduler.resumeJobGroup(jobGroup);
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}

	public void resumeJob(String jobGroup, String jobName) {
		try{
			scheduler.resumeJob(jobName,jobGroup);
		}catch(Exception e){
			throw Exceptions.source(e);
		}		
	}

	public void suspendGroup(String jobGroup) {
		try{
			scheduler.pauseJobGroup(jobGroup);
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}

	public void suspendJob(String jobGroup, String jobName) {
		try{
			scheduler.pauseJob(jobName,jobGroup);
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}	
	
	public boolean interrupt(String jobGroup, String jobName){
		try{
			return scheduler.interrupt(jobName,jobGroup);
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}
}
