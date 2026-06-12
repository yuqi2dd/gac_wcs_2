package workbench.functions.quartznew;

import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

import org.quartz.SchedulerException;
import org.quartz.Trigger;

public interface IScheduler {

	/**
	 * get jobInfos
	 * 
	 * @return
	 * @throws SchedulerException
	 */
	public abstract List getJobInfos() throws SchedulerException;

	/**
	 * get JobInfo
	 * 
	 * @param jobKey
	 * @return
	 * @throws SchedulerException
	 */
	public abstract JobInfo getJobInfo(String jobKey) throws SchedulerException;

	/**
	 * 
	 * @param jobKey
	 * @param bizDate
	 * @return
	 */
	public abstract List getTaskInfos(String jobFullName, Date bizDate);

	public abstract List getTaskInfos(String jobFullName, String bizDate);

	/**
	 * trigge Job
	 * 
	 * @param jobFullName
	 * @throws SchedulerException
	 */
	//	public synchronized void triggerCurrently(String jobFullName) throws SchedulerException {
	//		JobInfo jobInfo = getJobInfo(jobFullName);
	//		MultipleTaskJobDetail jobDetail = jobInfo.getJobDetail();
	//		
	//		if (!JOB_STATUS_REMOVED.equals(jobInfo.getStatus()))
	//			throw new RuntimeException("Job is not removed! jobKey:" + jobFullName + " jobName:" + jobInfo.getJobName());
	//		
	//		jobDetail.setTmpTrigger(true);
	//		
	//		Trigger trigger = new SimpleTrigger("TRG_" + jobDetail.getFullName(), DEFAULT_JOB_GROUP, 0, 1000);
	//		trigger.setJobName(jobDetail.getName());
	//		trigger.setJobGroup(DEFAULT_JOB_GROUP);
	//		
	//		schedule(jobDetail, trigger);
	//	}
	public abstract void trigger(String jobFullName) throws SchedulerException;

	public abstract void removeAutoJob(String jobFullName)
			throws SchedulerException;

	public abstract void scheduleAutoJob(String jobFullName, int interval)
			throws SchedulerException;

	public abstract void schedule(MultipleTaskJobDetail jobDetail,
			Trigger trigger) throws SchedulerException;
	
	public boolean isStandAlone();
	
	public String getJobRunning();

	public  abstract void scheduleDayTimeAutoJob(String jobFullName,
			int interval, String dayStartTime, String dayEndTime, int intervalTime)
			throws SchedulerException;

}