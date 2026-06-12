/*
 * Created on 2008-1-14
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.functions.security;

import java.util.HashSet;

import org.quartz.SchedulerException;

import workbench.core.services.BeanLoader;
import workbench.functions.quartznew.IScheduler;
import workbench.functions.quartznew.SchedulerService;

/**
 * @author Ivan Yang
 *
 */
public class ActionController {

	
	private static final int JOB_RUNNING_INTERVAL = 1000*10;
	private HashSet jobNameSet;
	static ActionController actionController;
	static volatile String jobRunning=null;
	static volatile long jobRunningTime=System.currentTimeMillis();
	private IScheduler scheduler;
	
	private ActionController() throws SchedulerException{
		jobNameSet = new HashSet();
	}
	
	public synchronized static ActionController getInstance(){
		if(actionController == null)
			try {
				actionController = new ActionController();
				actionController.scheduler= (IScheduler) BeanLoader.getBean(SchedulerService.class);
			} catch (SchedulerException e) {
				throw new RuntimeException(e);
			}
		return actionController;
	}
	
	/**
	 * Add standalone scheduler status checking.
	 * @author WangTao
	 * @return
	 */
	public String isJobRunning(){
		if(scheduler.isStandAlone()) {
			if(System.currentTimeMillis()-jobRunningTime>JOB_RUNNING_INTERVAL) {
				jobRunningTime=System.currentTimeMillis();
				jobRunning=scheduler.getJobRunning();
			}
			return jobRunning;
		}else {
			if(jobNameSet.isEmpty()) return null;
			else return (String) jobNameSet.iterator().next();
		}
	}
	
	public synchronized void addJobKey(String jobName){
		jobNameSet.add(jobName);
	}
	
	public synchronized void removeJobKey(String jobName){
		jobNameSet.remove(jobName);
	}
}
