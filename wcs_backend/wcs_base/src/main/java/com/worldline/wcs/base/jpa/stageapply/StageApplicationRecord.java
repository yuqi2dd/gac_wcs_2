package com.worldline.wcs.base.jpa.stageapply;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_STAGE_APPLICATION_RECORD")
public class StageApplicationRecord {

    @Id
    @Column(name = "RECORD_ID", length = 32)
    private String recordId;

    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String caseId;

    @Column(name = "TASK_ID", nullable = false, length = 32)
    private String taskId;

    @Column(name = "FROM_STAGE", nullable = false, length = 10)
    private String fromStage;

    @Column(name = "TARGET_STAGE", length = 10)
    private String targetStage;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "TRANSFER_TIME", nullable = false)
    private Date transferTime;

    @Column(name = "STATUS", nullable = false, length = 1)
    private String status;

    @Column(name = "TYPE", length = 1)
    private String type;

    public String getRecordId() {
        return recordId;
    }

    public void setRecordId(String recordId) {
        this.recordId = recordId;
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

    public String getFromStage() {
        return fromStage;
    }

    public void setFromStage(String fromStage) {
        this.fromStage = fromStage;
    }

    public String getTargetStage() {
        return targetStage;
    }

    public void setTargetStage(String targetStage) {
        this.targetStage = targetStage;
    }

    public Date getTransferTime() {
        return transferTime;
    }

    public void setTransferTime(Date transferTime) {
        this.transferTime = transferTime;
    }

    public String getStatus() {
        return status;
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
