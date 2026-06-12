package net.atos.wcs.entity.collectioncode;

import java.math.BigDecimal;
import java.util.Date;

/**
 * BdCustCollection entity. @author MyEclipse Persistence Tools
 */

public class CustCollection implements java.io.Serializable {

	// Fields

	private String collectionId;
	private String collectionCodeId;
	private String collectionCodeName;
	private String collectionCodeComment;
	private String collectionUser;
	private java.sql.Timestamp createDatetime;
	private java.sql.Timestamp closeDatetime;
	private String isfinished;
	private String collectionResult;
	private String collectionComment;
	private String taskId;
	private String caseId;
	private String positionId;
	private String contactPerson;
	private Date commitDate;
	private java.sql.Timestamp notifyTime;
	private String contactType;
	private String contractNo;
	private BigDecimal commitAmount;
	private String ptpFlag;
	private Long contractId;		//ºÏÍ¬ID
	private BigDecimal paymentAmount;
	// Constructors

	/** default constructor */
	public CustCollection() {
	}

	public String getCollectionId() {
		return collectionId;
	}

	public void setCollectionId(String collectionId) {
		this.collectionId = collectionId;
	}

	public String getCollectionCodeId() {
		return collectionCodeId;
	}

	public void setCollectionCodeId(String collectionCodeId) {
		this.collectionCodeId = collectionCodeId;
	}

	public String getCollectionCodeName() {
		return collectionCodeName;
	}

	public void setCollectionCodeName(String collectionCodeName) {
		this.collectionCodeName = collectionCodeName;
	}

	public String getCollectionCodeComment() {
		return collectionCodeComment;
	}

	public void setCollectionCodeComment(String collectionCodeComment) {
		this.collectionCodeComment = collectionCodeComment;
	}

	public String getCollectionUser() {
		return collectionUser;
	}

	public void setCollectionUser(String collectionUser) {
		this.collectionUser = collectionUser;
	}

	public java.sql.Timestamp getCreateDatetime() {
		return createDatetime;
	}

	public void setCreateDatetime(java.sql.Timestamp createDatetime) {
		this.createDatetime = createDatetime;
	}

	public java.sql.Timestamp getCloseDatetime() {
		return closeDatetime;
	}

	public void setCloseDatetime(java.sql.Timestamp closeDatetime) {
		this.closeDatetime = closeDatetime;
	}

	public String getIsfinished() {
		return isfinished;
	}

	public void setIsfinished(String isfinished) {
		this.isfinished = isfinished;
	}

	public String getCollectionResult() {
		return collectionResult;
	}

	public void setCollectionResult(String collectionResult) {
		this.collectionResult = collectionResult;
	}

	public String getCollectionComment() {
		return collectionComment;
	}

	public void setCollectionComment(String collectionComment) {
		this.collectionComment = collectionComment;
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

	public String getPositionId() {
		return positionId;
	}

	public void setPositionId(String positionId) {
		this.positionId = positionId;
	}

	public String getContactPerson() {
		return contactPerson;
	}

	public void setContactPerson(String contactPerson) {
		this.contactPerson = contactPerson;
	}

	public Date getCommitDate() {
		return commitDate;
	}

	public void setCommitDate(Date commitDate) {
		this.commitDate = commitDate;
	}

	public java.sql.Timestamp getNotifyTime() {
		return notifyTime;
	}

	public void setNotifyTime(java.sql.Timestamp notifyTime) {
		this.notifyTime = notifyTime;
	}

	public String getContactType() {
		return contactType;
	}

	public void setContactType(String contactType) {
		this.contactType = contactType;
	}

	public String getContractNo() {
		return contractNo;
	}

	public void setContractNo(String contractNo) {
		this.contractNo = contractNo;
	}

	public BigDecimal getCommitAmount() {
		return commitAmount;
	}

	public void setCommitAmount(BigDecimal commitAmount) {
		this.commitAmount = commitAmount;
	}

	public String getPtpFlag() {
		return ptpFlag;
	}

	public void setPtpFlag(String ptpFlag) {
		this.ptpFlag = ptpFlag;
	}

	public Long getContractId() {
		return contractId;
	}

	public void setContractId(Long contractId) {
		this.contractId = contractId;
	}

	public BigDecimal getPaymentAmount() {
		return paymentAmount;
	}

	public void setPaymentAmount(BigDecimal paymentAmount) {
		this.paymentAmount = paymentAmount;
	}
}