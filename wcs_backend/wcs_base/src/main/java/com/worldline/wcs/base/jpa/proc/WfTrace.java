package com.worldline.wcs.base.jpa.proc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "WF_TRACE")
public class WfTrace {

    @Id
    @Column(name = "TRACE_ID", length = 32)
    private String traceId;

    @Column(name = "PROC_INST_ID", nullable = false, length = 32)
    private String procInstId;

    @Column(name = "NODE_DEF_KEY", nullable = false)
    private String nodeDefKey;

    @Column(name = "NODE_DEF_NAME", nullable = false)
    private String nodeDefName;

    @Column(name = "HANDLE_USER", nullable = false)
    private String handleUser;

    @Temporal(TemporalType.DATE)
    @Column(name = "HANDLE_TIME", nullable = false)
    private Date handleTime;

    @Column(name = "HANDLE_RESULT", nullable = false, length = 1)
    private String handleResult;

    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String caseId;

    @Column(name = "COMMENTS", length = 500)
    private String comments;

    @Column(name = "MEMO", length = 255)
    private String memo;

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public String getProcInstId() {
        return procInstId;
    }

    public void setProcInstId(String procInstId) {
        this.procInstId = procInstId;
    }

    public String getNodeDefKey() {
        return nodeDefKey;
    }

    public void setNodeDefKey(String nodeDefKey) {
        this.nodeDefKey = nodeDefKey;
    }

    public String getNodeDefName() {
        return nodeDefName;
    }

    public void setNodeDefName(String nodeDefName) {
        this.nodeDefName = nodeDefName;
    }

    public String getHandleUser() {
        return handleUser;
    }

    public void setHandleUser(String handleUser) {
        this.handleUser = handleUser;
    }

    public Date getHandleTime() {
        return handleTime;
    }

    public void setHandleTime(Date handleTime) {
        this.handleTime = handleTime;
    }

    public String getHandleResult() {
        return handleResult;
    }

    public void setHandleResult(String handleResult) {
        this.handleResult = handleResult;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }
}
