package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "PM_BRANCH_MONTH")
public class BranchMonthWeight {

    @Id
    @Column(name = "BRANCH", length = 4)
    private String branch;

    @Column(name = "MONTH1_WEIGHT", precision = 8, scale = 4)
    private BigDecimal month1Weight;

    @Column(name = "MONTH2_WEIGHT", precision = 8, scale = 4)
    private BigDecimal month2Weight;

    @Column(name = "MONTH3_WEIGHT", precision = 8, scale = 4)
    private BigDecimal month3Weight;

    public String getBranch() {
        return branch;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public BigDecimal getMonth1Weight() {
        return month1Weight;
    }

    public void setMonth1Weight(BigDecimal month1Weight) {
        this.month1Weight = month1Weight;
    }

    public BigDecimal getMonth2Weight() {
        return month2Weight;
    }

    public void setMonth2Weight(BigDecimal month2Weight) {
        this.month2Weight = month2Weight;
    }

    public BigDecimal getMonth3Weight() {
        return month3Weight;
    }

    public void setMonth3Weight(BigDecimal month3Weight) {
        this.month3Weight = month3Weight;
    }
}
