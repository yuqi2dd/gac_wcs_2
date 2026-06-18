package com.worldline.wcs.base.jpa.litiga;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "PM_LITIGA_HISTORY")
public class LitigaHistory {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Column(name = "CASE_ID", length = 20)
    private String caseId;

    @Column(name = "PARM_ID", length = 50)
    private String pramId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPDATE_TIME")
    private Date updateTime;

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

    public String getPramId() {
        return pramId;
    }

    public void setPramId(String pramId) {
        this.pramId = pramId;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}
