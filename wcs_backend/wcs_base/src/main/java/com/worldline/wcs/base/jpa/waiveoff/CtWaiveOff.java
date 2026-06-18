package com.worldline.wcs.base.jpa.waiveoff;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "CT_WAIVE_OFF")
public class CtWaiveOff {

    @Id
    @Column(name = "SEQ", length = 32)
    private String seq;

    @Column(name = "CASE_TYPE_ID", length = 32)
    private String caseTypeId;

    @Column(name = "USER_TYPE", length = 32)
    private String userType;

    @Column(name = "POSITION_ID", length = 32)
    private String positionId;

    @Column(name = "ISVALID", length = 1)
    private String isvalid;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATE_DT")
    private Date createDt;

@Column(name = "MAX_WAIVE_AMT")
    private Double maxWaiveAmt;

    public String getSeq() {
        return seq;
    }

    public void setSeq(String seq) {
        this.seq = seq;
    }

    public String getCaseTypeId() {
        return caseTypeId;
    }

    public void setCaseTypeId(String caseTypeId) {
        this.caseTypeId = caseTypeId;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public String getPositionId() {
        return positionId;
    }

    public void setPositionId(String positionId) {
        this.positionId = positionId;
    }

    public String getIsvalid() {
        return isvalid;
    }

    public void setIsvalid(String isvalid) {
        this.isvalid = isvalid;
    }

    public Date getCreateDt() {
        return createDt;
    }

    public void setCreateDt(Date createDt) {
        this.createDt = createDt;
    }

    public Double getMaxWaiveAmt() {
        return maxWaiveAmt;
    }

    public void setMaxWaiveAmt(Double maxWaiveAmt) {
        this.maxWaiveAmt = maxWaiveAmt;
    }
}
