package workbench.functions.quartz.util;

import workbench.core.services.IContinuation;
import workbench.functions.quartz.job.JobScheduler;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-17
 */
public class JobContinuation implements IContinuation{
	private static final long serialVersionUID = -2359688551046236112L;

	String schedulerName = JobScheduler.DEFAULT_JOB_SCHEDULER;
	String jobGroup;
	String jobName;
	
	public String getJobGroup() {
		return jobGroup;
	}

	public void setJobGroup(String jobGroup) {
		this.jobGroup = jobGroup;
	}

	public String getJobName() {
		return jobName;
	}



	public void setJobName(String jobName) {
		this.jobName = jobName;
	}



	public String getSchedulerName() {
		return schedulerName;
	}



	public void setSchedulerName(String schedulerName) {
		this.schedulerName = schedulerName;
	}



	public void continueWith(Object result){
		PeriodicConfig config = PeriodicConfig.once(null);
		JobScheduler.getInstance(schedulerName).updatePeriodicConfig(jobGroup,jobName,config);
	}
}