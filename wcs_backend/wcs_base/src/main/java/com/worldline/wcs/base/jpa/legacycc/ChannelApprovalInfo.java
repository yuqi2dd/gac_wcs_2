package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "CM_ACTION_APPROVAL")
public class ChannelApprovalInfo {

    @Id
    @Column(name = "ACTION_APPROVAL_ID")
    private Long approvalId;

    @Column(name = "ACTION_APPLY_ID", nullable = false)
    private Long applyId;

    @Column(name = "APPROVAL_USERID", nullable = true)
    private String approvalUserId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "APPROVAL_DATE", nullable = true)
    private Date approvalDate;

    @Column(name = "APPROVAL_STATE", nullable = false, length = 1)
    private String approvalState;

    @Column(name = "APPROVAL_CONTENT", nullable = true, length = 600)
    private String approvalContent;

    @Column(name = "APPLY_CONTENT", nullable = true, length = 600)
    private String applyContent;

    @Column(name = "FORMERLY_TASK_TYPE_ID", nullable = true, length = 10)
    private String formerlyTaskTypeId;

    @Column(name = "AIM_TASK_TYPE_ID", nullable = true, length = 10)
    private String aimTaskTypeId;

    @Column(name = "ACTION_CODE_ID", nullable = true, length = 8)
    private String actionCodeId;

    public Long getApprovalId() {
        return approvalId;
    }

    public void setApprovalId(Long approvalId) {
        this.approvalId = approvalId;
    }

    public Long getApplyId() {
        return applyId;
    }

    public void setApplyId(Long applyId) {
        this.applyId = applyId;
    }

    public String getApprovalUserId() {
        return approvalUserId;
    }

    public void setApprovalUserId(String approvalUserId) {
        this.approvalUserId = approvalUserId;
    }

    public Date getApprovalDate() {
        return approvalDate;
    }

    public void setApprovalDate(Date approvalDate) {
        this.approvalDate = approvalDate;
    }

    public String getApprovalState() {
        return approvalState;
    }

    public void setApprovalState(String approvalState) {
        this.approvalState = approvalState;
    }

    public String getApprovalContent() {
        return approvalContent;
    }

    public void setApprovalContent(String approvalContent) {
        this.approvalContent = approvalContent;
    }

    public String getApplyContent() {
        return applyContent;
    }

    public void setApplyContent(String applyContent) {
        this.applyContent = applyContent;
    }

    public String getFormerlyTaskTypeId() {
        return formerlyTaskTypeId;
    }

    public void setFormerlyTaskTypeId(String formerlyTaskTypeId) {
        this.formerlyTaskTypeId = formerlyTaskTypeId;
    }

    public String getAimTaskTypeId() {
        return aimTaskTypeId;
    }

    public void setAimTaskTypeId(String aimTaskTypeId) {
        this.aimTaskTypeId = aimTaskTypeId;
    }

    public String getActionCodeId() {
        return actionCodeId;
    }

    public void setActionCodeId(String actionCodeId) {
        this.actionCodeId = actionCodeId;
    }

}
