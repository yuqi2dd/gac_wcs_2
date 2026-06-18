package com.worldline.wcs.base.jpa.stageapply;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "BD_STAGE_APPLICATION")
public class StageApplication {

    @Id
    @Column(name = "PROC_INST_ID")
    private String procInstId;

    @Column(name = "TARGET_STAGE")
    private String targetStage;

    @Column(name = "TASK_CATEGORY_ID")
    private String taskCategoryId;

    @Column(name = "TASK_ID")
    private String taskId;

    @Column(name = "CASE_ID")
    private String caseId;

    @Column(name = "CONTRACT_NO")
    private String contractNo;

    @Column(name = "CURRENT_STAGE")
    private String currentStage;

    @Column(name = "APPROVED_STAGE")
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
