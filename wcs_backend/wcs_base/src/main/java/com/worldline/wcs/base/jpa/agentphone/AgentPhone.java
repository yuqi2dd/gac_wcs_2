package com.worldline.wcs.base.jpa.agentphone;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "SM_AGENT_PHONE")
public class AgentPhone {

    @Id
    @Column(name = "SAP_ID", length = 10)
    private String sapId;

    @Column(name = "PHONE_NO", nullable = false, length = 16)
    private String phoneNo;

    @Column(name = "IS_VALID", nullable = false, length = 1)
    private String isValid;

    @Column(name = "UPDATE_USER_ID")
    private String updateUserId;

    @Temporal(TemporalType.DATE)
    @Column(name = "UPDATE_DT")
    private Date updateDt;

    public String getSapId() {
        return sapId;
    }

    public void setSapId(String sapId) {
        this.sapId = sapId;
    }

    public String getPhoneNo() {
        return phoneNo;
    }

    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
    }

    public String getIsValid() {
        return isValid;
    }

    public void setIsValid(String isValid) {
        this.isValid = isValid;
    }

    public String getUpdateUserId() {
        return updateUserId;
    }

    public void setUpdateUserId(String updateUserId) {
        this.updateUserId = updateUserId;
    }

    public Date getUpdateDt() {
        return updateDt;
    }

    public void setUpdateDt(Date updateDt) {
        this.updateDt = updateDt;
    }
}
