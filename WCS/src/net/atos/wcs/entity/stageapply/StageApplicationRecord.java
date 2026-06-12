package net.atos.wcs.entity.stageapply;

import java.util.Date;

/**
 * StageApplicationRecord entity. @author MyEclipse Persistence Tools
 */

public class StageApplicationRecord implements java.io.Serializable {

	// Fields

	private String recordId;
	private String caseId;
	private String fromStage;
	private String targetStage;
	private Date transferTime;
	private String status;
	private String taskId;

	private String type;
	// Constructors

	public String getTaskId() {
		return taskId;
	}

	public void setTaskId(String taskId) {
		this.taskId = taskId;
	}

	/** default constructor */
	public StageApplicationRecord() {
	}

	/** minimal constructor */
	public StageApplicationRecord(String caseId, String fromStage,
			Date transferTime, String status) {
		this.caseId = caseId;
		this.fromStage = fromStage;
		this.transferTime = transferTime;
		this.status = status;
	}

	/** full constructor */
	public StageApplicationRecord(String caseId, String fromStage,
			String targetStage, Date transferTime, String status) {
		this.caseId = caseId;
		this.fromStage = fromStage;
		this.targetStage = targetStage;
		this.transferTime = transferTime;
		this.status = status;
	}

	// Property accessors

	public String getRecordId() {
		return this.recordId;
	}

	public void setRecordId(String recordId) {
		this.recordId = recordId;
	}

	public String getCaseId() {
		return this.caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public String getFromStage() {
		return this.fromStage;
	}

	public void setFromStage(String fromStage) {
		this.fromStage = fromStage;
	}

	public String getTargetStage() {
		return this.targetStage;
	}

	public void setTargetStage(String targetStage) {
		this.targetStage = targetStage;
	}

	public Date getTransferTime() {
		return this.transferTime;
	}

	public void setTransferTime(Date transferTime) {
		this.transferTime = transferTime;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

}