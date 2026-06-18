package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "CM_CASE")
public class MyCase {

    @Id
    @Column(name = "CASE_ID", length = 20)
    private String caseId;

    @Column(name = "WFID")
    private Integer wfid;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATE_DATE")
    private Date createDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CLOSE_DATE")
    private Date closeDate;

    @Column(name = "STATUS_ID", length = 4)
    private String statusId;

    @Column(name = "CASE_TYPE_ID", length = 4)
    private String caseTypeId;

    @Column(name = "UPDATE_FLAG", length = 1)
    private String updateFlag;

    @Column(name = "TASK_COUNT")
    private Integer taskCount;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "LAST_ASSIGN_DATE")
    private Date lastAssignDate;

    @Column(name = "PROJECT_ID", length = 8)
    private String project;

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public Integer getWfid() {
        return wfid;
    }

    public void setWfid(Integer wfid) {
        this.wfid = wfid;
    }

    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    public Date getCloseDate() {
        return closeDate;
    }

    public void setCloseDate(Date closeDate) {
        this.closeDate = closeDate;
    }

    public String getStatusId() {
        return statusId;
    }

    public void setStatusId(String statusId) {
        this.statusId = statusId;
    }

    public String getCaseTypeId() {
        return caseTypeId;
    }

    public void setCaseTypeId(String caseTypeId) {
        this.caseTypeId = caseTypeId;
    }

    public String getUpdateFlag() {
        return updateFlag;
    }

    public void setUpdateFlag(String updateFlag) {
        this.updateFlag = updateFlag;
    }

    public Integer getTaskCount() {
        return taskCount;
    }

    public void setTaskCount(Integer taskCount) {
        this.taskCount = taskCount;
    }

    public Date getLastAssignDate() {
        return lastAssignDate;
    }

    public void setLastAssignDate(Date lastAssignDate) {
        this.lastAssignDate = lastAssignDate;
    }

    public String getProject() {
        return project;
    }

    public void setProject(String project) {
        this.project = project;
    }
}
