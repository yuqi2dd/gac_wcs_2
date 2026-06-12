package workbench.functions.quartz.monitor;

import workbench.functions.quartz.job.JobDescriptor;

public class MonitorJobArgs extends JobDescriptor{
	String caseId;
	String taskId;
	
	public MonitorJobArgs(){}
	
	public MonitorJobArgs(String caseId, String taskId, Class jobClass){
		setCaseId(caseId);
		setTaskId(taskId);
		setJobClass(jobClass);
	}
	
	public String getCaseId() {
		return caseId;
	}


	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public String getTaskId() {
		return taskId;
	}

	public void setTaskId(String taskId) {
		this.taskId = taskId;
	}
}
