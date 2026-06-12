package workbench.functions.quartz.util;

import java.util.List;

import org.springframework.beans.factory.FactoryBean;

import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.quartz.job.IJobScheduler;
import workbench.functions.quartz.job.JobDescriptor;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-2
 */
public class JobSchedulerFactoryBean implements FactoryBean{
	IJobScheduler scheduler;
	List jobs;
	boolean ignoreExisting;
	
	public void setScheduler(IJobScheduler scheduler){
		this.scheduler = scheduler;
	}
	
	public void setJobs(List jobs){
		this.jobs = jobs;
	}
	
	public void setIgnoreExisting(boolean ignoreExisting){
		this.ignoreExisting = ignoreExisting;
	}
	
	public void registerJobs(){
		if(scheduler == null)
			throw Exceptions.code("job.err_scheduler_not_inited");
		int n=jobs.size();
		for(int i=0;i<n;i++){
			JobDescriptor jd = (JobDescriptor)jobs.get(i);
			if(ignoreExisting){
				if(scheduler.existsJob(jd.getJobGroup(),jd.getJobName()))
					continue;
			}
			scheduler.schedule(jd);
		}
	}	

	public void registerJobsFromList(List batchJobs){
		if(scheduler == null)
			throw Exceptions.code("job.err_scheduler_not_inited");
		int i,n=batchJobs.size();
		for(i=0;i<n;i++){
			JobDescriptor jd = (JobDescriptor)batchJobs.get(i);
			if(ignoreExisting){
				if(scheduler.existsJob(jd.getJobGroup(),jd.getJobName()))
					continue;
			}
			scheduler.schedule(jd);
		}
	}
	public void addJobs(List jobList)
	{
		if(jobList!=null)
		{
			this.jobs.addAll(jobList);
		}
		
	}
	public Class getObjectType() {
		return IJobScheduler.class;
	}

	public boolean isSingleton() {
		return true;
	}

	public Object getObject(){
		return scheduler;
	}
}
