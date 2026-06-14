package com.worldline.wcs.web.bizparameters.systementity.fraudflag;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.sql.Timestamp;

@Entity
@Table(name = "CT_FRAUD")
public class FraudFlag {

    @Id
    @Column(name = "FRAUD_ID", length = 5, nullable = false)
    private String fraudId;

    @Column(name = "FRAUD_NAME", length = 50)
    private String fraudName;

    @Column(name = "DESCRIPTION")
    private String description;

    @Column(name = "UPDATE_USER_ID")
    private String updateUserId;

    @Column(name = "UPDATE_DT")
    private Timestamp updateDt;

    public String getFraudId() {
        return fraudId;
    }

    public void setFraudId(String fraudId) {
        this.fraudId = fraudId;
    }

    public String getFraudName() {
        return fraudName;
    }

    public void setFraudName(String fraudName) {
        this.fraudName = fraudName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUpdateUserId() {
        return updateUserId;
    }

    public void setUpdateUserId(String updateUserId) {
        this.updateUserId = updateUserId;
    }

    public Timestamp getUpdateDt() {
        return updateDt;
    }

    public void setUpdateDt(Timestamp updateDt) {
        this.updateDt = updateDt;
    }
}
