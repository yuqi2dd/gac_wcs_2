package workbench.functions.quartz.job;

import workbench.functions.quartz.util.PeriodicConfig;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 */
public interface IJobScheduler {
	
	public String getName();
	
	public void setName(String name);
	
	public void validatePeriodicConfig(PeriodicConfig config);
	
	public JobDescriptor getJobDescriptor(String jobGroup, String jobName);
	
	public JobDescriptor triggerNow(String jobGroup, String jobName);
		
	public PeriodicConfig getPeriodicConfig(String jobGroup, String jobName);
	
	public void updatePeriodicConfig(String jobGroup, String jobName, PeriodicConfig config);
	
	public void schedule(JobDescriptor jd);
	
	public void store(JobDescriptor jd);
	
	public boolean existsJob(String jobGroup, String jobName);
	
	public void removeJob(String jobGroup, String jobName);
	
	public void removeGroupExcept(String jobGroup, String jobName);
	
	public void removeGroup(String jobGroup);
	
	public void suspendJob(String jobGroup, String jobName);
	
	public void suspendGroup(String jobGroup);
	
	public void resumeJob(String jobGroup, String jobName);
	
	public void resumeGroup(String jobGroup);
	
	public boolean interrupt(String jobName, String jobGroup);
	
	public void clear();
	
	public void start();
	
	public void suspend();
	
	public void resume();
	
	public boolean isShutdown();
	
	public void shutdown();
}