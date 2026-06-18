package com.worldline.wcs.base.jpa.legacycss;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "CT_CREDIT_RATE")
public class CreditRate {

    @Id
    @Column(name = "CONFIG_ID", length = 32)
    private String configId;

    @Column(name = "CREDIT_YEAR", nullable = false)
    private Integer creditYear;

    @Column(name = "CREDIT_RATE")
    private Float creditRate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MODIFY_TIME")
    private Date modifyTime;

    @Column(name = "OPERATE_USER_ID", nullable = false)
    private String operateUserId;

    public String getConfigId() {
        return configId;
    }

    public void setConfigId(String configId) {
        this.configId = configId;
    }

    public Integer getCreditYear() {
        return creditYear;
    }

    public void setCreditYear(Integer creditYear) {
        this.creditYear = creditYear;
    }

    public Float getCreditRate() {
        return creditRate;
    }

    public void setCreditRate(Float creditRate) {
        this.creditRate = creditRate;
    }

    public Date getModifyTime() {
        return modifyTime;
    }

    public void setModifyTime(Date modifyTime) {
        this.modifyTime = modifyTime;
    }

    public String getOperateUserId() {
        return operateUserId;
    }

    public void setOperateUserId(String operateUserId) {
        this.operateUserId = operateUserId;
    }
}
