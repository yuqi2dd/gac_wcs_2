package com.worldline.wcs.base.jpa.entrustment;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_CASE_ENTRUSTMENT")
public class CaseEntrustment {

    @Id
    @Column(name = "ENTRUSTMENT_ID", length = 32)
    private String entrustmentId;

    @Column(name = "OLDUSER_ID")
    private String olduserId;

    @Column(name = "NEWUSER_ID")
    private String newuserId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ENTRUSTMENT_DATE")
    private Date entrustmentDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ENTRUSTMENT_END_DATE")
    private Date entrustmentEndDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ARTCANCEL_DATE")
    private Date artcancelDate;

    @Column(name = "USER_ID")
    private String userId;

    @Column(name = "VALID", length = 1)
    private String valid;

    @Column(name = "REMARK", length = 500)
    private String remark;

    @Column(name = "POSITION_ID", length = 10)
    private String positionId;

    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String caseSumNew;

    @Column(name = "TASK_ID", nullable = false, length = 32)
    private String ruTask;

    public String getEntrustmentId() {
        return entrustmentId;
    }

    public void setEntrustmentId(String entrustmentId) {
        this.entrustmentId = entrustmentId;
    }

    public String getOlduserId() {
        return olduserId;
    }

    public void setOlduserId(String olduserId) {
        this.olduserId = olduserId;
    }

    public String getNewuserId() {
        return newuserId;
    }

    public void setNewuserId(String newuserId) {
        this.newuserId = newuserId;
    }

    public Date getEntrustmentDate() {
        return entrustmentDate;
    }

    public void setEntrustmentDate(Date entrustmentDate) {
        this.entrustmentDate = entrustmentDate;
    }

    public Date getEntrustmentEndDate() {
        return entrustmentEndDate;
    }

    public void setEntrustmentEndDate(Date entrustmentEndDate) {
        this.entrustmentEndDate = entrustmentEndDate;
    }

    public Date getArtcancelDate() {
        return artcancelDate;
    }

    public void setArtcancelDate(Date artcancelDate) {
        this.artcancelDate = artcancelDate;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getValid() {
        return valid;
    }

    public void setValid(String valid) {
        this.valid = valid;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getPositionId() {
        return positionId;
    }

    public void setPositionId(String positionId) {
        this.positionId = positionId;
    }

    public String getCaseSumNew() {
        return caseSumNew;
    }

    public void setCaseSumNew(String caseSumNew) {
        this.caseSumNew = caseSumNew;
    }

    public String getRuTask() {
        return ruTask;
    }

    public void setRuTask(String ruTask) {
        this.ruTask = ruTask;
    }
}
