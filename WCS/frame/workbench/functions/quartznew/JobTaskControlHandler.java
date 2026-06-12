package workbench.functions.quartznew;

import java.sql.Timestamp;
import java.util.Calendar;
import java.util.List;

import com.sun.org.apache.bcel.internal.generic.RETURN;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.services.EntityManager;
import workbench.entities.generated.JobTaskControl;
import workbench.exceptions.global.exceptions.Exceptions;

public class JobTaskControlHandler implements SchedulerConstant {
	//waiting for schedule based on schdule time.
//	private static final String SCHEDULE_STATUS_WAITING = "WAITING";
	//already scheduled
//	private static final String SCHEDULE_STATUS_RUNNING = "RUNNING";
	//check after application start, set failed if running.
//	private static final String SCHEDULE_STATUS_FAILED = "FAILED";
	//check after batch ran, set finished if running.
//	private static final String SCHEDULE_STATUS_COMPLETE = "COMPLETE";
//	private static final String MODE_AUTO = "AUTO";
//	private static final String MODE_MANNUAL = "MANNUAL";
	
	//no job will scheduled.
//	private static final String SCHEDULE_STATUS_STOPPED= "STOPPED";

	private static final int NEXT_SCHEDULE_INTERVAL = 1000*60*60*24;//one day interval.
	private static JobTaskControlHandler instance;
	public synchronized static JobTaskControlHandler getInstance() {
		if(instance ==null) {
			instance = new JobTaskControlHandler();
		}
		return instance;
	}
	
	public void manualStartJobTask(String jobFullName,String userName) {
		JobTaskControl jobTaskControl = getJobTaskControl(jobFullName);
		if(JOB_STATUS_RUNNING.equals(jobTaskControl.getStatus())) {
			throw Exceptions.code(JOB_STATUS_RUNNING);
		}
//		jobTaskControl.setJobFullName(jobFullName);
		jobTaskControl.setNextScheduleTime(new Timestamp(System.currentTimeMillis()));
		jobTaskControl.setScheduleUser(userName);
		jobTaskControl.setStatus(JOB_STATUS_WAITING);
		jobTaskControl.setStatusTime(new Timestamp(System.currentTimeMillis()));
		jobTaskControl.setMode(JOB_EXEC_TYPE_MANUAL);
		EntityManager.getInstance().saveOrUpdate(jobTaskControl);
	}
	
	/**
	 * Update current jobTaskControl to running status.
	 * In case of auto jobTask, add new record for next time(same time next day) running.
	 * @param jobFullName
	 * @deprecated
	 */
	public void runJobTask(String jobFullName) {
		JobTaskControl jobTaskControl= getJobTaskControl(jobFullName);
		if(JOB_STATUS_WAITING.equals(jobTaskControl.getStatus())
				&&new Timestamp(System.currentTimeMillis()).after(jobTaskControl.getScheduleTime())) {
			jobTaskControl.setStatus(JOB_STATUS_RUNNING);
			jobTaskControl.setStatusTime(new Timestamp(System.currentTimeMillis()));
			EntityManager.getInstance().save(jobTaskControl);
			if(JOB_EXEC_TYPE_AUTO.equals(jobTaskControl.getMode())){
				long nextTime = jobTaskControl.getScheduleTime().getTime()+NEXT_SCHEDULE_INTERVAL;

				this.autoScheduleJobTask(jobFullName, null, new Timestamp(nextTime));
			}
		}
	}
	

	
	
	
	public void autoScheduleDayTimeJobTask(String jobFullName,String userName, Timestamp scheduleTime, String dayStartTime , String dayEndTime , int intervalTime){
		JobTaskControl jobTaskControl = getJobTaskControl(jobFullName);
		if(JOB_STATUS_RUNNING.equals(jobTaskControl.getStatus())) {
			throw Exceptions.code(JOB_STATUS_RUNNING);
		}
		Timestamp currentTimestamp = new Timestamp(System.currentTimeMillis());
		int  currentMinutes = getMinutesTime(currentTimestamp.getHours(),currentTimestamp.getMinutes());
				
		if( currentMinutes < getMinutesTime(dayStartTime) ) {
			Timestamp modifiedTime = currentTimestamp;

            modifiedTime.setHours(getHour(dayStartTime));
            modifiedTime.setMinutes(getMinute(dayStartTime));
            modifiedTime.setSeconds(0);
            
            jobTaskControl.setNextScheduleTime(modifiedTime);
		}
		else if( currentMinutes >=getMinutesTime(dayEndTime) ){
			
			Timestamp modifiedTime = currentTimestamp;

            modifiedTime.setHours(getHour(dayStartTime));
            modifiedTime.setMinutes(getMinute(dayStartTime));
            modifiedTime.setSeconds(0);
            
            jobTaskControl.setNextScheduleTime(new Timestamp(modifiedTime.getTime()+NEXT_SCHEDULE_INTERVAL));
		}
		else {
			jobTaskControl.setNextScheduleTime(new Timestamp(scheduleTime.getTime()));
		}
		//jobTaskControl.setScheduleTime(scheduleTime);
		jobTaskControl.setIntervalTime(intervalTime);
		jobTaskControl.setDayStartTime(dayStartTime);
		jobTaskControl.setDayEndTime(dayEndTime);

		jobTaskControl.setScheduleUser(userName);
		jobTaskControl.setStatus(JOB_STATUS_WAITING);
		jobTaskControl.setStatusTime(new Timestamp(System.currentTimeMillis()));
		jobTaskControl.setMode(JOB_EXEC_TYPE_AUTO);
		EntityManager.getInstance().saveOrUpdate(jobTaskControl);
	}
	
	
	
	public void autoScheduleJobTask(String jobFullName,String userName, Timestamp scheduleTime) {
		JobTaskControl jobTaskControl = getJobTaskControl(jobFullName);
		if(JOB_STATUS_RUNNING.equals(jobTaskControl.getStatus())) {
			throw Exceptions.code(JOB_STATUS_RUNNING);
		}
//		jobTaskControl.setJobFullName(jobFullName);
		
		/* 
		 * For Auto GenerateUserKPIInfo Batch Job 
		 * Liu, Eric 2010-11-24 
	    
		 //取GenerateUserKPI中的Schedule_End_Time进行判断，若超过Schedule_End_Time，则将Schedule_Time加一天 
		if(jobTaskControl.getScheduleEndTime() == null || jobTaskControl.getScheduleTime() == null){
			Calendar start = Calendar.getInstance();
	        start.set( Calendar.HOUR_OF_DAY,8);
	        start.set( Calendar.MINUTE, 0);
	        start.set( Calendar.SECOND,0);

			jobTaskControl.setScheduleTime((new Timestamp(start.getTime().getTime())));
			
	        start.set( Calendar.HOUR_OF_DAY,19);
	        start.set( Calendar.MINUTE, 0);
	        start.set( Calendar.SECOND,0);
			
			jobTaskControl.setScheduleEndTime(new Timestamp(start.getTime().getTime()));
			
			
		}
		if(jobTaskControl.getJobFullName().equals("defaultJobGroup.GenerateUserKPI") && scheduleTime.getTime()>jobTaskControl.getScheduleEndTime().getTime()){
			Timestamp scheduleTimeForNextDay = new Timestamp(jobTaskControl.getScheduleTime().getTime()+ NEXT_SCHEDULE_INTERVAL);
			//jobTaskControl.setScheduleTime(scheduleTimeForNextDay);
			jobTaskControl.setScheduleEndTime(new Timestamp(jobTaskControl.getScheduleEndTime().getTime() + NEXT_SCHEDULE_INTERVAL));
			jobTaskControl.setNextScheduleTime(scheduleTimeForNextDay);
		}
		else {
			
		}/*** end ***/
		
		jobTaskControl.setNextScheduleTime(scheduleTime);
		
		jobTaskControl.setScheduleUser(userName);
		jobTaskControl.setStatus(JOB_STATUS_WAITING);
		jobTaskControl.setStatusTime(new Timestamp(System.currentTimeMillis()));
		jobTaskControl.setMode(JOB_EXEC_TYPE_AUTO);
		EntityManager.getInstance().saveOrUpdate(jobTaskControl);
	}
	
	public void stopJobTask(String jobFullName, String userName) {
		JobTaskControl jobTaskControl = (JobTaskControl) EntityManager.get(JobTaskControl.class,jobFullName);
		if(jobTaskControl==null) {
			jobTaskControl= new JobTaskControl();
			jobTaskControl.setJobFullName(jobFullName);
		}
		if(JOB_STATUS_RUNNING.equals(jobTaskControl.getStatus())) {
			throw Exceptions.code(JOB_STATUS_RUNNING);
		}
		jobTaskControl.setNextScheduleTime(null);
		jobTaskControl.setScheduleUser(userName);
		jobTaskControl.setStatus(JOB_STATUS_REMOVED);
		jobTaskControl.setStatusTime(new Timestamp(System.currentTimeMillis()));
		jobTaskControl.setMode(JOB_EXEC_TYPE_AUTO);
		EntityManager.getInstance().saveOrUpdate(jobTaskControl);
	}

	/**
	 * Check whether JobTask is ready for running.
	 * Check jobTaskContrl status to determine whether is to be runned.
	 * @param jobFullName
	 * @return
	 */
	public boolean checkJobTask(String jobFullName) {
		JobTaskControl jobTaskControl= (JobTaskControl) EntityManager.get(JobTaskControl.class, jobFullName);
		if(jobTaskControl==null)
			return false;
		if(JOB_STATUS_WAITING.equals(jobTaskControl.getStatus())
				&&jobTaskControl.getNextScheduleTime()!=null&&new Timestamp(System.currentTimeMillis()).after(jobTaskControl.getNextScheduleTime())) {
			
			if(jobTaskControl.getIntervalTime()!=null){
		        Timestamp currentTimestamp = new Timestamp(System.currentTimeMillis());
				int  currentMinutes = getMinutesTime(currentTimestamp.getHours(),currentTimestamp.getMinutes());
				
				if(jobTaskControl.getDayStartTime()== null || jobTaskControl.getDayEndTime() == null ) 
					return false;
				else if(currentMinutes >= getMinutesTime(jobTaskControl.getDayEndTime()) || currentMinutes <getMinutesTime(jobTaskControl.getDayStartTime()))
					return false;
				else
					return true;
						
			}else{
				return true;
			}

//			if(jobTaskControl.getNextScheduleTime().getHours()>=jobTaskControl.getDayEndTime()) return false;
//			if(jobTaskControl.getNextScheduleTime().getHours()<jobTaskControl.getDayStartTime()) return false;
		}
		return false;
	}
	public boolean isJobTaskRunning(String jobFullName) {
		JobTaskControl jobTaskControl= (JobTaskControl)EntityManager.get(JobTaskControl.class, jobFullName);
		if(jobTaskControl==null)
			return false;
		if(JOB_STATUS_RUNNING.equals(jobTaskControl.getStatus())) {
			return true;
		}
		return false;
	}
	/**
	 * ValidateJobTask Status while init SchedulerMonitor
	 * @param jobFullName
	 */
	public void validateJobTask(String jobFullName) {
		JobTaskControl jobTaskControl= (JobTaskControl)getJobTaskControl(jobFullName);
		if(JOB_STATUS_RUNNING.equals(jobTaskControl.getStatus())
				&&jobTaskControl.getLastScheduleTime()!=null&&new Timestamp(System.currentTimeMillis()).after(jobTaskControl.getLastScheduleTime())) {
			jobTaskControl.setStatus(JOB_STATUS_STOPPED);
			jobTaskControl.setStatusTime(new Timestamp(System.currentTimeMillis()));
			EntityManager.getInstance().save(jobTaskControl);
		}
	}
	public JobTaskControl getJobTaskControl(String jobFullName) {
		JobTaskControl jobTaskControl = (JobTaskControl) EntityManager.get(JobTaskControl.class, jobFullName);
		if(jobTaskControl==null) {
			updateJobTaskStatus(jobFullName, JOB_STATUS_WAITING);
			jobTaskControl = (JobTaskControl) EntityManager.get(JobTaskControl.class, jobFullName);
		}
		return jobTaskControl;
	}

	public void updateJobTaskStatus(String jobFullName,String jobStatus) {
		JobTaskControl jobTaskControl= (JobTaskControl) EntityManager.get(JobTaskControl.class, jobFullName);
		if(jobTaskControl==null) {
			stopJobTask(jobFullName,null);
			jobTaskControl= (JobTaskControl) EntityManager.get(JobTaskControl.class, jobFullName);
		} 
		
		if(JOB_STATUS_RUNNING.equals(jobStatus)) {
			if(JOB_EXEC_TYPE_AUTO.equals(jobTaskControl.getMode())){
				if(JOB_STATUS_WAITING.equals(jobTaskControl.getStatus())){
					jobTaskControl.setLastScheduleTime(new Timestamp(System.currentTimeMillis()));
					updateNextSheduleTime(jobTaskControl);
				}
			}else if(JOB_EXEC_TYPE_MANUAL.equals(jobTaskControl.getMode())){
				if(JOB_STATUS_WAITING.equals(jobTaskControl.getStatus())){
					jobTaskControl.setLastScheduleTime(new Timestamp(System.currentTimeMillis()));
					jobTaskControl.setNextScheduleTime(null);
				}
			}
		}
		jobTaskControl.setStatus(jobStatus);
		jobTaskControl.setStatusTime(new Timestamp(System.currentTimeMillis()));
		if(JOB_STATUS_STOPPED.equals(jobStatus)) {
			if(JOB_EXEC_TYPE_AUTO.equals(jobTaskControl.getMode())){
				jobTaskControl.setStatus(JOB_STATUS_WAITING);
			}else if(JOB_EXEC_TYPE_MANUAL.equals(jobTaskControl.getMode())){
				//do nothing
			}
		}
		
		EntityManager.getInstance().saveOrUpdate(jobTaskControl);
	}

	/**
	 * @param jobTaskControl
	 */
	private void updateNextSheduleTime(JobTaskControl jobTaskControl) {
		if(jobTaskControl.getIntervalTime() == null )
			jobTaskControl.setNextScheduleTime(new Timestamp(jobTaskControl.getNextScheduleTime().getTime()+NEXT_SCHEDULE_INTERVAL));
		else{
			Timestamp currentTimestamp = new Timestamp(System.currentTimeMillis());
			int  currentMinutes = getMinutesTime(currentTimestamp.getHours(),currentTimestamp.getMinutes());
			
			if(currentMinutes >= getMinutesTime(jobTaskControl.getDayEndTime()) 
					|| currentMinutes + jobTaskControl.getIntervalTime()  >= getMinutesTime(jobTaskControl.getDayEndTime())  ){
                  
					Calendar start = Calendar.getInstance();
					start.set( Calendar.HOUR_OF_DAY,getHour(jobTaskControl.getDayStartTime()));
					start.set( Calendar.MINUTE, getMinute(jobTaskControl.getDayStartTime()));
					start.set( Calendar.SECOND,0);

					jobTaskControl.setNextScheduleTime(new Timestamp(start.getTime().getTime() + NEXT_SCHEDULE_INTERVAL));

			}
			else if(currentMinutes < getMinutesTime(jobTaskControl.getDayStartTime())){
				Calendar start = Calendar.getInstance();
				start.set( Calendar.HOUR_OF_DAY,getHour(jobTaskControl.getDayStartTime()));
				start.set( Calendar.MINUTE, getMinute(jobTaskControl.getDayStartTime()));
				start.set( Calendar.SECOND,0);

				jobTaskControl.setNextScheduleTime(new Timestamp(start.getTime().getTime()));

			}
			else 
				jobTaskControl.setNextScheduleTime(new Timestamp(currentTimestamp.getTime()+ jobTaskControl.getIntervalTime() * 60 * 1000));
		}
	}
	
	/*
	 * 判断是否有批次在运行中    added by chenzhaoan
	 */
	public Boolean isAnyJobTasksRunning() {
		Boolean isRunning = false;
		SQL sql = SQL.begin().sql("select o from JobTaskControl o").end();
		List<JobTaskControl> jobTaskList = HibernateTemplateEx.getInstance().findByHQL(sql);
		for(JobTaskControl jobTaskControl:jobTaskList){
			if(jobTaskControl.getStatus().equals(JOB_STATUS_RUNNING))
				isRunning = true;
		}
		
		return isRunning;
	}
	
	/*
	 * Liu,Eric 20101126
	 */
	int getMinutesTime(String timeString){
		return getMinutesTime(getHour(timeString),getMinute(timeString));
	}
	
	int getCurrentMinuteTime(){
		Timestamp currentTimestamp = new Timestamp(System.currentTimeMillis());
		return getMinutesTime(currentTimestamp.getHours(), currentTimestamp.getMinutes());
	}

	int getMinutesTime(Integer hour,Integer minute){
		return hour * 60 + minute ;
	}
	
	int getHour(String timeString){
		return Integer.parseInt(timeString.substring(0,2));
	}
	int getMinute(String timeString ){
		return Integer.parseInt(timeString.substring(3));
	}
	
}
