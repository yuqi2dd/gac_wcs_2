/*
 * Created on Mar 13, 2007
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.functions.quartznew;

/**
 * @author Ivan Yang
 *
 */
public interface SchedulerConstant {

	public final static String SCHEDULER_FACTORY = "schedulerFactory";

	public final static String JOB_EXEC_TYPE_MANUAL = "manual";
	
	public final static String JOB_EXEC_TYPE_AUTO = "auto";
	
	public final static String JOB_DEFINITIONS = "jobDefinitions";


	public final static String JOB_PARAMS_CASE_TYPE_ID = "caseTypeId";
	
	public final static String JOB_PARAMS_BIZ_DATE = "bizDate";

	public final static String JOB_PARAMS_JOB_FULL_NAME = "jobFullName";

	public final static String JOB_PARAMS_BIZ_DATE_RELATED_FLAG = "bizDateRelated";
	
	public final static String JOB_PARAMS_TASKS = "tasks";
	
	public final static String DEFAULT_JOB_GROUP = "defaultJobGroup";
	
	public final static String JOB_STATUS_LISTENER = "jobStatusListener";

	public final static String JOB_STATUS_RUNNING = "Running";
	public final static String JOB_STATUS_STOPPED = "Stopped";
	public final static String JOB_STATUS_WAITING = "Waiting";
	public final static String JOB_STATUS_REMOVED = "Removed";

	public final static String MD_JOB_STATUS_WAITTING = "waitting";
	public final static String MD_JOB_STATUS_RUNNING = "running";
	public final static String MD_JOB_STATUS_OK = "ok";
	public final static String MD_JOB_STATUS_ERROR = "error";

	public final static String TASK_STATUS_RUNNING = "Running";
	public final static String TASK_STATUS_WAITING = "Waiting";
	public final static String TASK_STATUS_SKIPPED = "Skipped";
	public final static String TASK_STATUS_FAILED = "Failed";
	public final static String TASK_STATUS_STOPPED = "Stopped";
	
}