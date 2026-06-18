package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "PM_CUST_FEE_RATE")
public class AgentCustFeeRate {

    @Id
    @Column(name = "ID", length = 10)
    private String id;

    @Column(name = "FEE_NAME", length = 60)
    private String feeName;

    @Column(name = "FEE_TYPE", length = 1)
    private String feeType;

    @Column(name = "FEE_VALUE")
    private BigDecimal feeValue;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFeeName() {
        return feeName;
    }

    public void setFeeName(String feeName) {
        this.feeName = feeName;
    }

    public String getFeeType() {
        return feeType;
    }

    public void setFeeType(String feeType) {
        this.feeType = feeType;
    }

    public BigDecimal getFeeValue() {
        return feeValue;
    }

    public void setFeeValue(BigDecimal feeValue) {
        this.feeValue = feeValue;
    }
}
