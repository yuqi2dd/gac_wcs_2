package workbench.functions.quartz;

import java.util.Set;

import org.quartz.Calendar;
import org.quartz.JobDetail;
import org.quartz.JobPersistenceException;
import org.quartz.ObjectAlreadyExistsException;
import org.quartz.SchedulerConfigException;
import org.quartz.SchedulerException;
import org.quartz.Trigger;
import org.quartz.core.SchedulingContext;
import org.quartz.impl.jdbcjobstore.JobStoreSupport;
import org.quartz.simpl.RAMJobStore;
import org.quartz.spi.ClassLoadHelper;
import org.quartz.spi.JobStore;
import org.quartz.spi.SchedulerSignaler;
import org.quartz.spi.TriggerFiredBundle;

import workbench.exceptions.Debug;
import workbench.exceptions.global.exceptions.Exceptions;

public class CacheJobStore implements JobStore{
	JobStore ramStore;
	JobStore persistStore;
	
	public CacheJobStore(JobStore ramStore, JobStore persistStore){
		Debug.check(ramStore);
		Debug.check(persistStore);
		this.ramStore = ramStore;
		this.persistStore = persistStore;
	}
	
	public CacheJobStore(JobStoreSupport persistStore){
		this(new RAMJobStore(), persistStore);
	}
	
	public void init() throws JobPersistenceException{
		new QuartzStore(persistStore).exportTo(ramStore,true);
		/*
		SchedulingContext ctxt = new SchedulingContext();
		String[] groupNames = persistStore.getJobGroupNames(ctxt);
		String[] calNames = persistStore.getCalendarNames(ctxt);
		persistStore.getJobNames(ctxt,groupName);
		persistStore.getPausedTriggerGroups(ctxt);
		persistStore.getTriggerGroupNames(ctxt);
		persistStore.getTriggerNames(ctxt,groupName);
		persistStore.getTriggersForJob(ctxt,jobName,groupName);
		persistStore.retrieveCalendar(ctxt,calName);
		persistStore.retrieveJob(ctxt,jobName,groupName);
		persistStore.retrieveTrigger(ctxt,triggerName,groupName);
		persistStore.storeCalendar(ctxt,name);
		persistStore.storeJob(ctxt,job);
		persistStore.storeJobAndTrigger(ctxt,newJob,newTrigger);
		persistStore.storeTrigger(ctxt,newTrigger,replaceExisting);
		*/
	}
	
	public Trigger acquireNextTrigger(SchedulingContext ctxt, long noLaterThan) throws JobPersistenceException {
		return ramStore.acquireNextTrigger(ctxt,noLaterThan);
	}
	
	public String[] getCalendarNames(SchedulingContext ctxt) throws JobPersistenceException {
		return ramStore.getCalendarNames(ctxt);
	}
	
	public String[] getJobGroupNames(SchedulingContext ctxt) throws JobPersistenceException {
		return ramStore.getJobGroupNames(ctxt);
	}
	
	public String[] getJobNames(SchedulingContext ctxt, String groupName) throws JobPersistenceException {
		return ramStore.getJobNames(ctxt,groupName);
	}
	
	public int getNumberOfCalendars(SchedulingContext ctxt) throws JobPersistenceException {
		return ramStore.getNumberOfCalendars(ctxt);
	}
	
	public int getNumberOfJobs(SchedulingContext ctxt) throws JobPersistenceException {
		return ramStore.getNumberOfJobs(ctxt);
	}
	
	public int getNumberOfTriggers(SchedulingContext ctxt) throws JobPersistenceException {
		return ramStore.getNumberOfTriggers(ctxt);
	}
	
	public Set getPausedTriggerGroups(SchedulingContext ctxt) throws JobPersistenceException {
		return ramStore.getPausedTriggerGroups(ctxt);
	}
	
	public String[] getTriggerGroupNames(SchedulingContext ctxt) throws JobPersistenceException {
		return ramStore.getTriggerGroupNames(ctxt);
	}
	
	public String[] getTriggerNames(SchedulingContext ctxt, String groupName) throws JobPersistenceException {
		return ramStore.getTriggerNames(ctxt,groupName);
	}
	
	public Trigger[] getTriggersForJob(SchedulingContext ctxt, String jobName, String groupName) throws JobPersistenceException {
		return ramStore.getTriggersForJob(ctxt,jobName,groupName);
	}
	
	public int getTriggerState(SchedulingContext ctxt, String triggerName, String triggerGroup) throws JobPersistenceException {
		return ramStore.getTriggerState(ctxt,triggerName,triggerGroup);
	}
	
	public void initialize(ClassLoadHelper loadHelper, SchedulerSignaler signaler) throws SchedulerConfigException {
		class DummySignaler implements SchedulerSignaler{

			public void notifyTriggerListenersMisfired(Trigger trigger) {
				
			}

			public void signalSchedulingChange() {
				
			}
			
		};
		
		persistStore.initialize(loadHelper,new DummySignaler());
	
		ramStore.initialize(loadHelper,signaler);
		
		try{
			init();
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}
	
	public void pauseAll(SchedulingContext ctxt) throws JobPersistenceException {
		ramStore.pauseAll(ctxt);
		persistStore.pauseAll(ctxt);
	}
	
	public void pauseJob(SchedulingContext ctxt, String jobName, String groupName) throws JobPersistenceException {
		ramStore.pauseJob(ctxt,jobName,groupName);
		persistStore.pauseJob(ctxt,jobName,groupName);
	}
	
	public void pauseJobGroup(SchedulingContext ctxt, String groupName) throws JobPersistenceException {
		ramStore.pauseJobGroup(ctxt,groupName);
		persistStore.pauseJobGroup(ctxt,groupName);
	}
	
	public void pauseTrigger(SchedulingContext ctxt, String triggerName, String groupName) throws JobPersistenceException {
		ramStore.pauseTrigger(ctxt,triggerName,groupName);
		persistStore.pauseTrigger(ctxt,triggerName,groupName);
	}
	
	public void pauseTriggerGroup(SchedulingContext ctxt, String groupName) throws JobPersistenceException {
		ramStore.pauseTriggerGroup(ctxt,groupName);
		persistStore.pauseTriggerGroup(ctxt,groupName);
	}
	
	public void releaseAcquiredTrigger(SchedulingContext ctxt, Trigger trigger) throws JobPersistenceException {
		ramStore.releaseAcquiredTrigger(ctxt,trigger);		
	}
	
	public boolean removeCalendar(SchedulingContext ctxt, String calName) throws JobPersistenceException {
		ramStore.removeCalendar(ctxt,calName);
		return persistStore.removeCalendar(ctxt,calName);
	}
	public boolean removeJob(SchedulingContext ctxt, String jobName, String groupName) throws JobPersistenceException {
		ramStore.removeJob(ctxt,jobName,groupName);
		return persistStore.removeJob(ctxt,jobName,groupName);
	}
	
	public boolean removeTrigger(SchedulingContext ctxt, String triggerName, String groupName) throws JobPersistenceException {
		ramStore.removeTrigger(ctxt,triggerName,groupName);
		return persistStore.removeTrigger(ctxt,triggerName,groupName);
	}
	public boolean replaceTrigger(SchedulingContext ctxt, String triggerName, String groupName, Trigger newTrigger) throws JobPersistenceException {
		ramStore.replaceTrigger(ctxt,triggerName,groupName,newTrigger);
		return persistStore.replaceTrigger(ctxt,triggerName,groupName,newTrigger);
	}
	
	public void resumeAll(SchedulingContext ctxt) throws JobPersistenceException {
		persistStore.resumeAll(ctxt);
		ramStore.resumeAll(ctxt);
	}
	public void resumeJob(SchedulingContext ctxt, String jobName, String groupName) throws JobPersistenceException {
		persistStore.resumeJob(ctxt,jobName,groupName);		
		ramStore.resumeJob(ctxt,jobName,groupName);
	}
	
	public void resumeJobGroup(SchedulingContext ctxt, String groupName) throws JobPersistenceException {
		persistStore.resumeJobGroup(ctxt,groupName);
		ramStore.resumeJobGroup(ctxt,groupName);	
	}
	public void resumeTrigger(SchedulingContext ctxt, String triggerName, String groupName) throws JobPersistenceException {
		persistStore.resumeTrigger(ctxt,triggerName,groupName);
		ramStore.resumeTrigger(ctxt,triggerName,groupName);		
	}
	public void resumeTriggerGroup(SchedulingContext ctxt, String groupName) throws JobPersistenceException {
		persistStore.resumeTriggerGroup(ctxt,groupName);
		ramStore.resumeTriggerGroup(ctxt,groupName);
	}
	
	public Calendar retrieveCalendar(SchedulingContext ctxt, String calName) throws JobPersistenceException {
		return ramStore.retrieveCalendar(ctxt,calName);
	}
	
	public JobDetail retrieveJob(SchedulingContext ctxt, String jobName, String groupName) throws JobPersistenceException {
		return ramStore.retrieveJob(ctxt,jobName,groupName);
	}
	
	public Trigger retrieveTrigger(SchedulingContext ctxt, String triggerName, String groupName) throws JobPersistenceException {
		return ramStore.retrieveTrigger(ctxt,triggerName,groupName);
	}
	
	public void schedulerStarted() throws SchedulerException {
		ramStore.schedulerStarted();		
	}
	
	public void shutdown() {
		ramStore.shutdown();		
	}
	
	public void storeCalendar(SchedulingContext ctxt, String name, Calendar calendar, boolean replaceExisting, boolean updateTriggers) throws ObjectAlreadyExistsException, JobPersistenceException {
		persistStore.storeCalendar(ctxt,name,calendar,replaceExisting,updateTriggers);
		ramStore.storeCalendar(ctxt,name,calendar,replaceExisting,updateTriggers);
	}
	
	public void storeJob(SchedulingContext ctxt, JobDetail newJob, boolean replaceExisting) throws ObjectAlreadyExistsException, JobPersistenceException {
		persistStore.storeJob(ctxt,newJob,replaceExisting);
		ramStore.storeJob(ctxt,newJob,replaceExisting);		
	}
	public void storeJobAndTrigger(SchedulingContext ctxt, JobDetail newJob, Trigger newTrigger) throws ObjectAlreadyExistsException, JobPersistenceException {
		persistStore.storeJobAndTrigger(ctxt,newJob,newTrigger);
		ramStore.storeJobAndTrigger(ctxt,newJob,newTrigger);
		
	}
	public void storeTrigger(SchedulingContext ctxt, Trigger newTrigger, boolean replaceExisting) throws ObjectAlreadyExistsException, JobPersistenceException {
		persistStore.storeTrigger(ctxt,newTrigger,replaceExisting);
		ramStore.storeTrigger(ctxt,newTrigger,replaceExisting);
	}
	
	public boolean supportsPersistence() {
		return true;
	}
	
	public void triggeredJobComplete(SchedulingContext ctxt, Trigger trigger, JobDetail jobDetail, int triggerInstCode) throws JobPersistenceException {
		ramStore.triggeredJobComplete(ctxt,trigger,jobDetail,triggerInstCode);
		persistStore.triggeredJobComplete(ctxt,trigger,jobDetail,triggerInstCode);
	}
	
	public TriggerFiredBundle triggerFired(SchedulingContext ctxt, Trigger trigger) throws JobPersistenceException {
		return ramStore.triggerFired(ctxt,trigger);
	}
}
