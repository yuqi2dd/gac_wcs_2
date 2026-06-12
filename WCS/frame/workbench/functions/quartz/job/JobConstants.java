package workbench.functions.quartz.job;

public interface JobConstants {
	String DEFAULT_JOB_GROUP = "DEFAULT";
	
	String RETRY_NUM_NAME = "retryNum";
	String FIRST_CALL_NAME = "firstCall";
	String LAST_CALL_NAME = "lastCall";
	String JOB_EXECUTION_CONTEXT_NAME = "jobExecutionContext";
	
	String JOB_CLASS_NAME = "jobClass";
	String FINISH_ON_SUCCESS_NAME = "finishOnSuccess";
	String TRANSACTIONAL_NAME = "transactional";
	
	String CONTINUATION_NAME = "continuation";
	String CONTINUING_NAME = "continuing";
	
	String JOB_CATEGORY_NAME = "jobCategory";
	
	String MANUAL_JOB_PREFIX = "manual.";
	
    public final static String TRIGGER_STATE_WAITING = "WAITING";

    public final static String TRIGGER_STATE_ACQUIRED = "ACQUIRED";

    public final static String TRIGGER_STATE_EXECUTING = "EXECUTING";

    public final static String TRIGGER_STATE_COMPLETE = "COMPLETE";

    public final static String TRIGGER_STATE_BLOCKED = "BLOCKED";

    public final static String TRIGGER_STATE_ERROR = "ERROR";

    public final static String TRIGGER_STATE_PAUSED = "PAUSED";

    public final static String TRIGGER_STATE_PAUSED_BLOCKED = "PAUSED_BLOCKED";

    public final static String TRIGGER_STATE_DELETED = "DELETED";

    public final static String TRIGGER_STATE_MISFIRED = "MISFIRED";
}
