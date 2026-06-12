package net.atos.wcs.entity.stageapply;

import java.util.UUID;

public class StageApplication {
	private String procInstId;
	private String targetStage;
	private String taskCategoryId;
	private String taskId;
	private String caseId;
	private String contractNo;
	private String currentStage;
	private String approvedStage;
	
	public String getProcInstId() {
		return procInstId;
	}
	public void setProcInstId(String procInstId) {
		this.procInstId = procInstId;
	}
	public String getTargetStage() {
		return targetStage;
	}
	public void setTargetStage(String targetStage) {
		this.targetStage = targetStage;
	}
	public String getTaskCategoryId() {
		return taskCategoryId;
	}
	public void setTaskCategoryId(String taskCategoryId) {
		this.taskCategoryId = taskCategoryId;
	}
	public String getTaskId() {
		return taskId;
	}
	public void setTaskId(String taskId) {
		this.taskId = taskId;
	}
	public String getCaseId() {
		return caseId;
	}
	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}
	public String getContractNo() {
		return contractNo;
	}
	public void setContractNo(String contractNo) {
		this.contractNo = contractNo;
	}
	public String getCurrentStage() {
		return currentStage;
	}
	public void setCurrentStage(String currentStage) {
		this.currentStage = currentStage;
	}
	public String getApprovedStage() {
		return approvedStage;
	}
	public void setApprovedStage(String approvedStage) {
		this.approvedStage = approvedStage;
	}
	
}
