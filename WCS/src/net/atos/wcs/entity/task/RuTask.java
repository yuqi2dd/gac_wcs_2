package net.atos.wcs.entity.task;

import java.sql.Timestamp;

public class RuTask {
	private String taskId;
	private String taskCategoryId;
	private String taskCategoryName;
	private String caseId;
	private Timestamp createTime;
	private Timestamp dueTime;
	private String handler;
	private Timestamp lastUpdateTime;
	private Timestamp closedTime;
	private String taskCategoryIdFrom;
	private String taskCategoryNameFrom;
	private String createType;
	private String positionId;
	private String userId;
	private String isentrustment;
	private String status;//0300已创建0410已处理0500已关闭
	private Timestamp appointDate;
	
	private String followUpPs;
	private String closeBy;
	
	public RuTask() {
		this.isentrustment="N";
	}
	
	public RuTask(String taskId) {
		this.taskId = taskId;
	}
	
	public String getTaskId() {
		return taskId;
	}
	public void setTaskId(String taskId) {
		this.taskId = taskId;
	}
	public String getTaskCategoryId() {
		return taskCategoryId;
	}
	public void setTaskCategoryId(String taskCategoryId) {
		this.taskCategoryId = taskCategoryId;
	}
	public String getTaskCategoryName() {
		return taskCategoryName;
	}
	public void setTaskCategoryName(String taskCategoryName) {
		this.taskCategoryName = taskCategoryName;
	}
	public String getCaseId() {
		return caseId;
	}
	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}
	public Timestamp getCreateTime() {
		return createTime;
	}
	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}
	public Timestamp getDueTime() {
		return dueTime;
	}
	public void setDueTime(Timestamp dueTime) {
		this.dueTime = dueTime;
	}
	public String getHandler() {
		return handler;
	}
	public void setHandler(String handler) {
		this.handler = handler;
	}
	public Timestamp getLastUpdateTime() {
		return lastUpdateTime;
	}
	public void setLastUpdateTime(Timestamp lastUpdateTime) {
		this.lastUpdateTime = lastUpdateTime;
	}
	public Timestamp getClosedTime() {
		return closedTime;
	}
	public void setClosedTime(Timestamp closedTime) {
		this.closedTime = closedTime;
	}
	public String getTaskCategoryIdFrom() {
		return taskCategoryIdFrom;
	}
	public void setTaskCategoryIdFrom(String taskCategoryIdFrom) {
		this.taskCategoryIdFrom = taskCategoryIdFrom;
	}
	public String getTaskCategoryNameFrom() {
		return taskCategoryNameFrom;
	}
	public void setTaskCategoryNameFrom(String taskCategoryNameFrom) {
		this.taskCategoryNameFrom = taskCategoryNameFrom;
	}
	public String getCreateType() {
		return createType;
	}
	public void setCreateType(String createType) {
		this.createType = createType;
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
	
	public String getIsentrustment() {
		return isentrustment;
	}
	public void setIsentrustment(String isentrustment) {
		this.isentrustment = isentrustment;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Timestamp getAppointDate() {
		return appointDate;
	}

	public void setAppointDate(Timestamp appointDate) {
		this.appointDate = appointDate;
	}

	public String getFollowUpPs() {
		return followUpPs;
	}

	public void setFollowUpPs(String followUpPs) {
		this.followUpPs = followUpPs;
	}

	public String getCloseBy() {
		return closeBy;
	}

	public void setCloseBy(String closeBy) {
		this.closeBy = closeBy;
	}
}
