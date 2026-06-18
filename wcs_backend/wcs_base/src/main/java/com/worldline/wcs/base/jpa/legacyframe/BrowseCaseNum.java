package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "KM_BROWSE_CASENUM")
public class BrowseCaseNum {

    @Id
    @Column(name = "id")
    private String id;

    @Column(name = "USER_ID")
    private String userId;

    @Column(name = "TASK_TYPE_ID", length = 10)
    private String taskTypeId;

    @Column(name = "POSITION_ID", length = 10)
    private String positionId;

    @Column(name = "CASE_ID")
    private String caseId;

    @Temporal(TemporalType.DATE)
    @Column(name = "RECORD_DATE")
    private Date recordDate;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getTaskTypeId() {
        return taskTypeId;
    }

    public void setTaskTypeId(String taskTypeId) {
        this.taskTypeId = taskTypeId;
    }

    public String getPositionId() {
        return positionId;
    }

    public void setPositionId(String positionId) {
        this.positionId = positionId;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public Date getRecordDate() {
        return recordDate;
    }

    public void setRecordDate(Date recordDate) {
        this.recordDate = recordDate;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

}
