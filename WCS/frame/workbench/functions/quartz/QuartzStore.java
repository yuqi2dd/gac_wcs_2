package workbench.functions.quartz;

import org.quartz.Calendar;
import org.quartz.JobDetail;
import org.quartz.JobPersistenceException;
import org.quartz.Trigger;
import org.quartz.core.SchedulingContext;
import org.quartz.spi.JobStore;

import workbench.exceptions.Debug;

public class QuartzStore {
	JobStore store;
	SchedulingContext ctxt;
	boolean ignoreError = true; 
	
	public QuartzStore(JobStore store){
		Debug.check(store);
		this.store = store;
		//@FIXME it seems that ctxt is not used in quartz interal 
		this.ctxt = new SchedulingContext();
	}
	
	public void exportCalendarTo(JobStore otherStore, boolean replace)throws JobPersistenceException{
		String[] calNames = store.getCalendarNames(ctxt);
		if(calNames != null){
			int i,n=calNames.length;
			for(i=0;i<n;i++){
				String calName = calNames[i];
				exportCalendarTo(calName,otherStore,replace);
			}
		}
	}
	
	public void exportCalendarTo(String calName,JobStore otherStore, boolean replace) throws JobPersistenceException{
		Calendar cal = store.retrieveCalendar(ctxt,calName);
		if(cal != null)
			otherStore.storeCalendar(ctxt,calName,cal,replace,true);
	}
	
	public void exportTriggerTo(JobStore otherStore, boolean replace)throws JobPersistenceException{
		String[] groupNames = store.getTriggerGroupNames(ctxt);
		if(groupNames != null){
			int i,n=groupNames.length;
			for(i=0;i<n;i++){
				String groupName = groupNames[i];
				exportTriggerGroupTo(groupName,otherStore,replace);
			}
		}
	}
	
	public void exportTriggerGroupTo(String groupName,JobStore otherStore, boolean replace) throws JobPersistenceException{
		String[] triggerNames = store.getTriggerNames(ctxt,groupName);
		if(triggerNames != null){
			int i,n=triggerNames.length;
			for(i=0;i<n;i++){
				String triggerName = triggerNames[i];
				exportTriggerTo(groupName,triggerName,otherStore,replace);
			}
		}
	}
	
	public void exportTriggerTo(String groupName, String triggerName, JobStore otherStore, boolean replace) throws JobPersistenceException{
		Trigger trigger = store.retrieveTrigger(ctxt,triggerName,groupName);
		if(trigger != null)
			otherStore.storeTrigger(ctxt,trigger,replace);
	}
	
	
	public void exportJobTo(JobStore otherStore, boolean replace)throws JobPersistenceException{
		String[] groupNames = store.getJobGroupNames(ctxt);
		if(groupNames != null){
			int i,n=groupNames.length;
			for(i=0;i<n;i++){
				String groupName = groupNames[i];
				exportJobGroupTo(groupName,otherStore,replace);
			}
		}
	}
	
	public void exportJobGroupTo(String groupName,JobStore otherStore, boolean replace) throws JobPersistenceException{
		String[] jobNames = store.getJobNames(ctxt,groupName);
		if(jobNames != null){
			int i,n=jobNames.length;
			for(i=0;i<n;i++){
				String jobName = jobNames[i];
				exportJobTo(groupName,jobName,otherStore,replace);
			}
		}
	}
	
	public void exportJobTo(String groupName, String jobName, JobStore otherStore, boolean replace) throws JobPersistenceException{
		try{
			JobDetail jobDetail = store.retrieveJob(ctxt,jobName,groupName);
			if(jobDetail != null)
				otherStore.storeJob(ctxt,jobDetail,replace);
		}catch(JobPersistenceException e){
			e.printStackTrace();
			if(!ignoreError)
				throw e;
		}
	}
		
	public void exportTo(JobStore otherStore, boolean replace) throws JobPersistenceException{
		exportCalendarTo(otherStore,replace);
		exportJobTo(otherStore,replace);		
		exportTriggerTo(otherStore,replace);
	}
}
