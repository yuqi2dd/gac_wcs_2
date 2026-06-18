package com.worldline.wcs.base.jpa.collectioncode;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "BD_CUST_COLLECTION")
public class CustCollection {

    @Id
    @Column(name = "COLLECTION_ID", length = 20)
    private String collectionId;

    @Column(name = "COLLECTION_CODE_ID", nullable = false, length = 16)
    private String collectionCodeId;

    @Column(name = "COLLECTION_CODE_NAME", nullable = false, length = 30)
    private String collectionCodeName;

    @Column(name = "COLLECTION_CODE_COMMENT", nullable = false, length = 60)
    private String collectionCodeComment;

    @Column(name = "COLLECTION_USER", nullable = false, length = 510)
    private String collectionUser;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATE_DATETIME", nullable = false)
    private Date createDatetime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CLOSE_DATETIME")
    private Date closeDatetime;

    @Column(name = "ISFINISHED", nullable = false, length = 2)
    private String isfinished;

    @Column(name = "COLLECTION_RESULT", length = 20)
    private String collectionResult;

    @Column(name = "COLLECTION_COMMENT", length = 1600)
    private String collectionComment;

    @Column(name = "TASK_ID", length = 64)
    private String taskId;

    @Column(name = "CASE_ID", length = 40)
    private String caseId;

    @Column(name = "POSITION_ID", length = 20)
    private String positionId;

    @Column(name = "CONTACT_PERSON", length = 30)
    private String contactPerson;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "COMMIT_DATE")
    private Date commitDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "NOTIFY_TIME")
    private Date notifyTime;

    @Column(name = "CONTACT_TYPE", length = 20)
    private String contactType;

    @Column(name = "CONTRACT_NO", length = 20)
    private String contractNo;

    @Column(name = "COMMIT_AMOUNT", precision = 18, scale = 5)
    private BigDecimal commitAmount;

    @Column(name = "PTP_FLAG")
    private String ptpFlag;

    @Column(name = "CONTRACT_ID")
    private Long contractId;

    @Column(name = "PAYMENT_AMOUNT", precision = 18, scale = 5)
    private BigDecimal paymentAmount;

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

    public Date getCreateDatetime() {
        return createDatetime;
    }

    public void setCreateDatetime(Date createDatetime) {
        this.createDatetime = createDatetime;
    }

    public Date getCloseDatetime() {
        return closeDatetime;
    }

    public void setCloseDatetime(Date closeDatetime) {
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

    public Date getNotifyTime() {
        return notifyTime;
    }

    public void setNotifyTime(Date notifyTime) {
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
