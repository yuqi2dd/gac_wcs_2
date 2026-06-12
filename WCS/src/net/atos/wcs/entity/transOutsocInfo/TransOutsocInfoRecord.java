package net.atos.wcs.entity.transOutsocInfo;

import java.io.Serializable;
import java.util.Date;

public class TransOutsocInfoRecord implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 2201033624209132222L;
	private String id ;
	private String caseId;
	private String taskId;
	private String taskCategoryId;
	private String positionId;
	private String userId;
	private String contractNo;
	private Date createDate;
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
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
	public String getTaskCategoryId() {
		return taskCategoryId;
	}
	public void setTaskCategoryId(String taskCategoryId) {
		this.taskCategoryId = taskCategoryId;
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
	public String getContractNo() {
		return contractNo;
	}
	public void setContractNo(String contractNo) {
		this.contractNo = contractNo;
	}
	public Date getCreateDate() {
		return createDate;
	}
	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}
	
}
