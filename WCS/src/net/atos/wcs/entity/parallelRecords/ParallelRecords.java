package net.atos.wcs.entity.parallelRecords;

import java.sql.Timestamp;

public class ParallelRecords {
	private String caseId;
	private String procInstId; 
	private String oldCasetype;//原任务所在阶段
	private String newCasetype;//新并行任务所在阶段
	private String newCategoryId;//新并行任务所在阶段
	private String newPositionId;//原任务岗位ID
	private String newUserId;//新并行任务处理用户
	private String parallelUser;//并行发起人
	private Timestamp parallelTime;//并行发起时间
	private String memo;//备注
	private String type;//案件状态
	
	public String getCaseId() {
		return caseId;
	}
	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}
	public String getProcInstId() {
		return this.procInstId;
	}

	public void setProcInstId(String procInstId) {
		this.procInstId = procInstId;
	}

	public String getOldCasetype() {
		return oldCasetype;
	}
	public void setOldCasetype(String oldCasetype) {
		this.oldCasetype = oldCasetype;
	}
	public String getNewCasetype() {
		return newCasetype;
	}
	public void setNewCasetype(String newCasetype) {
		this.newCasetype = newCasetype;
	}
	
	public String getNewCategoryId() {
		return newCategoryId;
	}
	public void setNewCategoryId(String newCategoryId) {
		this.newCategoryId = newCategoryId;
	}
	public String getParallelUser() {
		return parallelUser;
	}
	public void setParallelUser(String parallelUser) {
		this.parallelUser = parallelUser;
	}
	
	public Timestamp getParallelTime() {
		return parallelTime;
	}
	public void setParallelTime(Timestamp parallelTime) {
		this.parallelTime = parallelTime;
	}
	public String getMemo() {
		return memo;
	}
	public void setMemo(String memo) {
		this.memo = memo;
	}
	public String getNewPositionId() {
		return newPositionId;
	}
	public void setNewPositionId(String newPositionId) {
		this.newPositionId = newPositionId;
	}
	public String getNewUserId() {
		return newUserId;
	}
	public void setNewUserId(String newUserId) {
		this.newUserId = newUserId;
	}
	
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	
}

