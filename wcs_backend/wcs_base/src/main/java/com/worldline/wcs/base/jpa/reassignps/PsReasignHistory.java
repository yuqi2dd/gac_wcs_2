package com.worldline.wcs.base.jpa.reassignps;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "PS_REASIGN_HISTORY")
public class PsReasignHistory {

    @Id
    @Column(name = "ID", length = 64)
    private String id;

    @Column(name = "TASK_ID", length = 64)
    private String taskId;

    @Column(name = "ORG_PS", length = 32)
    private String orgPs;

    @Column(name = "REASIGN_TO", length = 32)
    private String reasignTo;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "REASIGN_TIME")
    private Date reasignTime;

    @Column(name = "REASIGN_BY", length = 64)
    private String reasignBy;

    @Column(name = "OVERDUE_DD")
    private Integer overdueDD;

    @Column(name = "OPERATION_TYPE", length = 1)
    private String operationType;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getOrgPs() {
        return orgPs;
    }

    public void setOrgPs(String orgPs) {
        this.orgPs = orgPs;
    }

    public String getReasignTo() {
        return reasignTo;
    }

    public void setReasignTo(String reasignTo) {
        this.reasignTo = reasignTo;
    }

    public Date getReasignTime() {
        return reasignTime;
    }

    public void setReasignTime(Date reasignTime) {
        this.reasignTime = reasignTime;
    }

    public String getReasignBy() {
        return reasignBy;
    }

    public void setReasignBy(String reasignBy) {
        this.reasignBy = reasignBy;
    }

    public Integer getOverdueDD() {
        return overdueDD;
    }

    public void setOverdueDD(Integer overdueDD) {
        this.overdueDD = overdueDD;
    }

    public String getOperationType() {
        return operationType;
    }

    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }
}
