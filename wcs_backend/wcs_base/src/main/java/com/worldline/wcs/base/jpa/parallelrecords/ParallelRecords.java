package com.worldline.wcs.base.jpa.parallelrecords;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "Parallel_Records")
public class ParallelRecords {

    @Id
    @Column(name = "CASE_ID", length = 20)
    private String caseId;

    @Column(name = "PROC_INST_ID")
    private String procInstId;

    @Column(name = "old_Casetype", length = 255)
    private String oldCasetype;

    @Column(name = "new_Casetype", length = 255)
    private String newCasetype;

    @Column(name = "new_Category_Id", length = 255)
    private String newCategoryId;

    @Column(name = "new_position_id", length = 255)
    private String newPositionId;

    @Column(name = "new_user_id", length = 255)
    private String newUserId;

    @Column(name = "parallel_User", length = 255)
    private String parallelUser;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "parallel_Time")
    private Date parallelTime;

    @Column(name = "memo", length = 1000)
    private String memo;

    @Column(name = "TYPE", length = 1)
    private String type;

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getProcInstId() {
        return procInstId;
    }

    public void setProcInstId(String procInstId) {
        this.procInstId = procInstId;
    }

    public String getOldCasetype() {
        return oldCasetype;
    }

    public void setOldCasetype(String oldCasetype) {
        this.oldCasetype = oldCasetype;
    }

    public String getNewCasetype() {
        return newCasetype;
    }

    public void setNewCasetype(String newCasetype) {
        this.newCasetype = newCasetype;
    }

    public String getNewCategoryId() {
        return newCategoryId;
    }

    public void setNewCategoryId(String newCategoryId) {
        this.newCategoryId = newCategoryId;
    }

    public String getNewPositionId() {
        return newPositionId;
    }

    public void setNewPositionId(String newPositionId) {
        this.newPositionId = newPositionId;
    }

    public String getNewUserId() {
        return newUserId;
    }

    public void setNewUserId(String newUserId) {
        this.newUserId = newUserId;
    }

    public String getParallelUser() {
        return parallelUser;
    }

    public void setParallelUser(String parallelUser) {
        this.parallelUser = parallelUser;
    }

    public Date getParallelTime() {
        return parallelTime;
    }

    public void setParallelTime(Date parallelTime) {
        this.parallelTime = parallelTime;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
