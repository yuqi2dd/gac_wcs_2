package workbench.functions.quartz.job;

import java.util.Date;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.quartz.CronTrigger;
import org.quartz.InterruptableJob;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.quartz.SchedulerException;
import org.quartz.SimpleTrigger;
import org.quartz.Trigger;
import org.quartz.UnableToInterruptJobException;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.MutablePropertyValues;

import workbench.core.services.IContinuation;
import workbench.exceptions.global.exceptions.Exceptions;

public abstract class AbstractBasicJob implements Runnable, Job, InterruptableJob, JobConstants{
	protected  Log logger = LogFactory.getLog(this.getClass());
	
	private JobExecutionContext context;
	
	private int retryNum;
	
	private boolean firstCall = false;
	private boolean lastCall = false;
	
	private boolean unscheduleAllTriggers = false;
	private boolean unscheduleFiringTrigger = false;
	
	/**
	 * all triggers will be stoped if the job is finished successfully
	 */
	private boolean finishOnSuccess = false;
	
	private String jobCategory;
	
	public boolean isFinishOnSuccess(){
		return finishOnSuccess;
	}
	
	public void setFinishOnSuccess(boolean finishOnSuccess){
		this.finishOnSuccess = finishOnSuccess;
	}
	
	public final int getRetryNum(){
		return retryNum;
	}
	
	public void setRetryNum(int retryNum){
		this.retryNum = retryNum;
	}
	
	public String getJobInfo(Runnable job){
		return job.toString();
	}
	
	public Log getLogger(){
		return logger;
	}
	
	public Runnable getJobInstance(){
		return this;
	}
	
	public final Map getJobDataMap(){
		return context.getJobDetail().getJobDataMap();
	}
	
	public String getJobGroup(){
		if(context == null)
			return JobConstants.DEFAULT_JOB_GROUP;
		return context.getJobDetail().getGroup();
	}
	
	public String getJobName(){
		return context.getJobDetail().getName();
	}
	
	public String getJobCategory(){
		return jobCategory;
	}
	
	public void setJobCategory(String jobCategory){
		this.jobCategory = jobCategory;
	}
	
	void _setRetryNum(JobExecutionContext context){
		if(context == null)
			return;
		Map dataMap = context.getJobDetail().getJobDataMap();
		Object o = dataMap.get(RETRY_NUM_NAME);
		if(o == null)
			return;
		setRetryNum(Integer.parseInt(o.toString().trim()));
	}
	
	public void setFirstCall(boolean firstCall){
		this.firstCall = firstCall;
	}
	
	public void setLastCall(boolean lastCall){
		this.lastCall = lastCall;
	}

	public boolean isLastCall(){
		return lastCall;
	}
	
	public int getTimesCalled(){
		Trigger trigger = context.getTrigger();
		if(trigger instanceof SimpleTrigger)
			return ((SimpleTrigger)trigger).getTimesTriggered();
		throw Exceptions.notAllowed();
	}
	
	public Date getPrevCalledTime(){
		return context.getTrigger().getPreviousFireTime();
	}
	
	public Date getNextCalledTime(){
		return context.getTrigger().getNextFireTime();
	}
	
	public boolean isRecovering(){
		if(context == null)
			return false;
		return context.isRecovering();
	}
	
	static boolean isLastCall(JobExecutionContext context){
		return !context.getTrigger().mayFireAgain();
	}
	
	static boolean isFirstCall(JobExecutionContext context){
		Trigger trigger = context.getTrigger();
		if(trigger instanceof SimpleTrigger){
			return ((SimpleTrigger)trigger).getTimesTriggered() == 1;
		}
		// start time may be different from previous time even at the first call
		// if considering misfire, there is no stable way for determining the first call
		Date nextTimeA = trigger.getFireTimeAfter(trigger.getStartTime());
		Date nextTimeB = trigger.getFireTimeAfter(trigger.getPreviousFireTime());
		return nextTimeA.equals(nextTimeB);		
	}
	
	public boolean isFirstCall(){
		return firstCall;
	}
	
	public final JobExecutionContext getJobExecutionContext(){
		return context;
	}
	
	public void unscheduleAllTriggers(){
		this.unscheduleAllTriggers = true;		
		this.lastCall = true;
	}
	
	public void unscheduleFiringTrigger(){
		this.unscheduleFiringTrigger = true;
		//@FIXME should lastCall be set false here ???
	}
	
	protected String buildMessage(String msgId, Object msg){
		return new StringBuffer()
			.append('[').append(getJobCategory()).append(']')
			.append(msgId).append("::").append(msg).toString();
	}
	
	public void interrupt() throws UnableToInterruptJobException{
		if(!doInterrupt())
			throw new UnableToInterruptJobException("job.err_not_interrupted");
	}
	
	protected boolean doInterrupt(){
		return false;
	}

	
	public final void execute(JobExecutionContext context) throws JobExecutionException {
		
		this.context = context;
		
		if(context != null){
			_setRetryNum(context);
			
			firstCall = isFirstCall(context);
			lastCall = isLastCall(context);
		}
		
		this.jobCategory = getJobGroup();
			
		final Runnable job = getJobInstance();

		if(logger.isInfoEnabled())
			logger.info(buildMessage("job.begin_execute",getJobInfo(job)));
		
		final BeanWrapperImpl bw = new BeanWrapperImpl(job);
		try {
			MutablePropertyValues pvs = new MutablePropertyValues();
			pvs.addPropertyValue(FIRST_CALL_NAME, firstCall ? Boolean.TRUE : Boolean.FALSE);
			pvs.addPropertyValue(LAST_CALL_NAME,lastCall ? Boolean.TRUE : Boolean.FALSE);
			if(context != null){
				pvs.addPropertyValue(JOB_EXECUTION_CONTEXT_NAME,context);
				pvs.addPropertyValues(context.getScheduler().getContext());
				pvs.addPropertyValues(context.getJobDetail().getJobDataMap());
			}
			bw.setPropertyValues(pvs, true);		
		}
		catch (SchedulerException ex) {
			logger.debug(ex);
			throw new JobExecutionException(ex);
		}
			
		try{
			executeWithRetry(bw,job);
		}catch(Throwable t){
			if(logger.isErrorEnabled())
			    logger.error(buildMessage("job.err_fail",getJobInfo(job)));	
		}finally{
			if(logger.isInfoEnabled())
				logger.info(buildMessage("job.end_execute",getJobInfo(job)));
		}
		
		if(unscheduleAllTriggers){
			JobExecutionException e = new JobExecutionException();
			e.setUnscheduleAllTriggers(unscheduleAllTriggers);
			throw e;
		}else if(unscheduleFiringTrigger){
			JobExecutionException e = new JobExecutionException();
			e.setUnscheduleFiringTrigger(unscheduleFiringTrigger);
			throw e;
		}
	}
	
	protected void executeWithRetry(BeanWrapperImpl bw, Runnable job){
		int n = 0;
		Log logger = getLogger();
		String jobInfo = getJobInfo(job);
		do{
			try{
				doWork(bw,job);
				break;
			}catch(Throwable t){
				if(logger.isWarnEnabled())
				    logger.warn(buildMessage("job.err_exception",jobInfo),t);
				//n ++;
				if(n ++ < retryNum){
					if(logger.isInfoEnabled())
					    logger.info(buildMessage("job.retry",n+","+jobInfo));
				}else{
					throw Exceptions.source(t);
				}
			}
		}while(true);
	}
	
	protected void doWork(BeanWrapperImpl bw, Runnable job){
		if(isFirstCall())
			onFirstCall();		
		
		executeInternal(job);
		
		if(isLastCall()){
			onLastCall();
		}
		
		callContinuation(bw);		
	}
	
	protected void executeInternal(Runnable job){		
		if(logger.isDebugEnabled())
			logger.debug("---==="+job.getClass().getName()+" triggered ===---");
		job.run();
		if(logger.isDebugEnabled())
			logger.debug("---==="+job.getClass().getName()+" finished ===---");
		if(finishOnSuccess){
			finishTrigger();
		}
	}
	
	protected void onFirstCall(){
		
	}
	
	protected void onLastCall(){
		
	}
	
	protected void finishTrigger(){
		if(context == null)
			return;
		//@FIXME this is hacking of quartz. 
		// we need a more clear way to change the behavior of triggers at run time.
		Trigger trigger = context.getTrigger();
		if(trigger instanceof SimpleTrigger){
			((SimpleTrigger)trigger).setNextFireTime(null);
		}else if(trigger instanceof CronTrigger){
			((CronTrigger)trigger).setNextFireTime(null);
		}else{
			if(logger.isErrorEnabled())
				logger.error(buildMessage("job.err_unknown_trigger_type",trigger));
		}
	}
	
	protected void callContinuation(BeanWrapperImpl job){
		if(context == null)
			return;
		Object o = job.isReadableProperty(CONTINUING_NAME) ? 
					 job.getPropertyValue(CONTINUING_NAME) : null;
		boolean b = o == null ? true : ((Boolean)o).booleanValue();
		if(b){
			IContinuation cont = (IContinuation)context.getJobDetail().getJobDataMap().get(CONTINUATION_NAME);
			if(cont != null){
				cont.continueWith(job.getWrappedInstance());
			}
		}		
	}	
}
