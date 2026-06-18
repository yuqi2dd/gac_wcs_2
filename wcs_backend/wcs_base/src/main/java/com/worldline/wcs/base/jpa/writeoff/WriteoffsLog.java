package com.worldline.wcs.base.jpa.writeoff;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "WRITEOFFS_LOG")
public class WriteoffsLog {

    @Id
    @Column(name = "ID", length = 42)
    private String id;

    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String caseId;

    @Column(name = "USER_ID", length = 60)
    private String userId;

    @Column(name = "WAIVEOFF_ID", length = 32)
    private String waiveoffId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "OPERATE_TIME")
    private Date operateTime;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getWaiveoffId() {
        return waiveoffId;
    }

    public void setWaiveoffId(String waiveoffId) {
        this.waiveoffId = waiveoffId;
    }

    public Date getOperateTime() {
        return operateTime;
    }

    public void setOperateTime(Date operateTime) {
        this.operateTime = operateTime;
    }
}
