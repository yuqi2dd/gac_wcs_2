package net.atos.wcs.agent;

public abstract class AbstractAgentCase {
	private String caseId;
	private String contractNo;
	private String taskCategoryId;
	private String taskId;
	private String positionId;
	private String userId;
	private String operator;
	private String operatePosition;
	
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
	public String getPositionId() {
		return positionId;
	}
	public void setPositionId(String positionId) {
		this.positionId = positionId;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getOperator() {
		return operator;
	}

	public void setOperator(String operator) {
		this.operator = operator;
	}
	public String getOperatePosition() {
		return operatePosition;
	}
	public void setOperatePosition(String operatePosition) {
		this.operatePosition = operatePosition;
	}
	public abstract int getAssignFlag();
}
