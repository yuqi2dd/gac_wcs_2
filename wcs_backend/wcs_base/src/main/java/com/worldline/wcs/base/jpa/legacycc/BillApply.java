package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "CM_BILL_APPLY")
public class BillApply {

    @Id
    @Column(name = "APPLY_SYS_ID", length = 14)
    private String applySysId;

    @Column(name = "LOCK_USER")
    private String lockUser;

    @Column(name = "CASE_ID", length = 20)
    private String caseId;

    @Column(name = "TASK_ID", length = 20)
    private String taskId;

    @Column(name = "CUSTOMER_ID", length = 20)
    private String customerId;

    @Column(name = "APPLIER", length = 10)
    private String applier;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "APPLY_TIME")
    private Date applyTime;

    @Column(name = "APPROVER_ID", length = 10)
    private String approverId;

    @Column(name = "APPROVE_RESULT", length = 1)
    private String approveResult;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "APPROVE_TIME")
    private Date approveTime;

    public String getApplySysId() {
        return applySysId;
    }

    public void setApplySysId(String applySysId) {
        this.applySysId = applySysId;
    }

    public String getLockUser() {
        return lockUser;
    }

    public void setLockUser(String lockUser) {
        this.lockUser = lockUser;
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

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getApplier() {
        return applier;
    }

    public void setApplier(String applier) {
        this.applier = applier;
    }

    public Date getApplyTime() {
        return applyTime;
    }

    public void setApplyTime(Date applyTime) {
        this.applyTime = applyTime;
    }

    public String getApproverId() {
        return approverId;
    }

    public void setApproverId(String approverId) {
        this.approverId = approverId;
    }

    public String getApproveResult() {
        return approveResult;
    }

    public void setApproveResult(String approveResult) {
        this.approveResult = approveResult;
    }

    public Date getApproveTime() {
        return approveTime;
    }

    public void setApproveTime(Date approveTime) {
        this.approveTime = approveTime;
    }

}
