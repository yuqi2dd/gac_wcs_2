package workbench.functions.quartz;

import java.io.Serializable;

import org.quartz.JobDetail;
import org.quartz.Trigger;

import workbench.exceptions.Debug;
import workbench.functions.quartz.job.JobDescriptor;
import workbench.functions.quartz.job.JobScheduler;

public class QuartzJobDescriptor implements Serializable{
    private static final long serialVersionUID = -2904243490805975571L;
	
    String schedulerName = JobScheduler.DEFAULT_JOB_SCHEDULER;
	JobDetail jobDetail;
	Trigger trigger;
	
	public QuartzJobDescriptor(){}
	
	public QuartzJobDescriptor(JobDescriptor descriptor){
		Debug.check(descriptor);
		this.trigger = QuartzUtils.makeTrigger(descriptor.getPeriodicConfig());
		this.jobDetail = QuartzUtils.makeJobDetail(descriptor.getJobGroup(),descriptor.getJobName(),descriptor.getJobClass(), descriptor.getArgs(),descriptor.isDurable());
	    trigger.setJobName(jobDetail.getName());
	    trigger.setJobGroup(jobDetail.getGroup());
	    trigger.setName(jobDetail.getName());
	    trigger.setGroup(jobDetail.getGroup());
	    
	    if(descriptor.getSchedulerName() != null)
	    	this.schedulerName = descriptor.getSchedulerName();
	    
/*	    
	    if(descriptor.getContinuation() != null){
	    	JobDataMap jobDataMap = jobDetail.getJobDataMap();
	    	IContinuation cont = descriptor.getContinuation();
	    	if(cont instanceof JobDescriptor)
	    		cont = new QuartzJobDescriptor((JobDescriptor)cont);
	    	jobDataMap.put(JobConstants.CONTINUATION_NAME, cont);
	    }
*/	    
	}
	
	public String getSchedulerName() {
		return schedulerName;
	}

	public void setSchedulerName(String schedulerName) {
		Debug.check(schedulerName);
		this.schedulerName = schedulerName;
	}

	public JobDetail getJobDetail() {
		return jobDetail;
	}
	
	public void setJobDetail(JobDetail jobDetail) {
		Debug.check(jobDetail);
		this.jobDetail = jobDetail;
	}
	
	public Trigger getTrigger() {
		return trigger;
	}
	
	public void setTrigger(Trigger trigger) {
		Debug.check(trigger);
		this.trigger = trigger;
	}	
}
