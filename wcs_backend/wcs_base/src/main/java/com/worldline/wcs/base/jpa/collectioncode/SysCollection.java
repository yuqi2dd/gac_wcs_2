package com.worldline.wcs.base.jpa.collectioncode;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_SYS_COLLECTION")
public class SysCollection {

    @Id
    @Column(name = "COLLECTION_ID", length = 32)
    private String collectionId;

    @Column(name = "COLLECTION_CODE_ID", nullable = false, length = 16)
    private String collectionCodeId;

    @Column(name = "COLLECTION_CODE_NAME", nullable = false, length = 30)
    private String collectionCodeName;

    @Column(name = "COLLECTION_CODE_COMMENT", length = 120)
    private String collectionCodeComment;

    @Column(name = "COLLECTION_USER", nullable = false, length = 510)
    private String collectionUser;

    @Column(name = "TASK_ID", nullable = false, length = 64)
    private String taskId;

    @Column(name = "CASE_ID", length = 40)
    private String caseId;

    @Column(name = "POSITION_ID", length = 20)
    private String positionId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "COMMIT_DATE")
    private Date commitDate;

    @Column(name = "CONTRACT_NO", length = 20)
    private String contractNo;

@Column(name = "COMMIT_AMOUNT")
    private Double commitAmount;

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

    public Date getCommitDate() {
        return commitDate;
    }

    public void setCommitDate(Date commitDate) {
        this.commitDate = commitDate;
    }

    public String getContractNo() {
        return contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }

    public Double getCommitAmount() {
        return commitAmount;
    }

    public void setCommitAmount(Double commitAmount) {
        this.commitAmount = commitAmount;
    }
}
