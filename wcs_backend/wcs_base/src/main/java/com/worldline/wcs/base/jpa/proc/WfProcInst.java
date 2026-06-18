package com.worldline.wcs.base.jpa.proc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "WF_PROC_INST")
public class WfProcInst {

    @Id
    @Column(name = "PROC_INST_ID", length = 32)
    private String procInstId;

    @Column(name = "PROC_DEF_KEY", nullable = false, length = 15)
    private String procDefKey;

    @Column(name = "CURR_NODE_DEF_KEY", nullable = false, length = 20)
    private String currNodeDefKey;

    @Column(name = "TITLE", nullable = false, length = 90)
    private String title;

    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String caseId;

    @Column(name = "CONTRACT_NO", nullable = false, length = 20)
    private String contractNo;

    @Column(name = "CURRENT_USER", nullable = false)
    private String currentUser;

    @Column(name = "STATUS", length = 1)
    private String status;

    @Column(name = "INST_RESULT", length = 1)
    private String instResult;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATE_DATE")
    private Date createDate;

    @Column(name = "APPLY_MAN", length = 255)
    private String applyMan;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "LAST_APPROVE_DATE")
    private Date lastApproveDate;

    @Column(name = "CURRENT_POSITION", nullable = false)
    private String currentPosition;

    @Column(name = "MEMO", length = 255)
    private String memo;

    public String getProcInstId() {
        return procInstId;
    }

    public void setProcInstId(String procInstId) {
        this.procInstId = procInstId;
    }

    public String getProcDefKey() {
        return procDefKey;
    }

    public void setProcDefKey(String procDefKey) {
        this.procDefKey = procDefKey;
    }

    public String getCurrNodeDefKey() {
        return currNodeDefKey;
    }

    public void setCurrNodeDefKey(String currNodeDefKey) {
        this.currNodeDefKey = currNodeDefKey;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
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

    public String getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(String currentUser) {
        this.currentUser = currentUser;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getInstResult() {
        return instResult;
    }

    public void setInstResult(String instResult) {
        this.instResult = instResult;
    }

    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    public String getApplyMan() {
        return applyMan;
    }

    public void setApplyMan(String applyMan) {
        this.applyMan = applyMan;
    }

    public Date getLastApproveDate() {
        return lastApproveDate;
    }

    public void setLastApproveDate(Date lastApproveDate) {
        this.lastApproveDate = lastApproveDate;
    }

    public String getCurrentPosition() {
        return currentPosition;
    }

    public void setCurrentPosition(String currentPosition) {
        this.currentPosition = currentPosition;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }
}
