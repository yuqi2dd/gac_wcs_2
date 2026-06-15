package com.worldline.wcs.web.bizparameters.portfoliofreq;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.sql.Timestamp;

@Entity
@Table(name = "PORTFOLIO_FREQ")
public class PortfolioFreq {

    @Id
    @Column(name = "CASE_TYPE_ID", nullable = false, length = 32)
    private String caseTypeId;

    @Column(name = "PFL_FREQ", nullable = false)
    private Integer pflFreq;

    @Column(name = "UPDATE_TIME")
    private Timestamp updateTime;

    @Column(name = "UPDATE_BY", length = 64)
    private String updateBy;

    public String getCaseTypeId() {
        return caseTypeId;
    }

    public void setCaseTypeId(String caseTypeId) {
        this.caseTypeId = caseTypeId;
    }

    public Integer getPflFreq() {
        return pflFreq;
    }

    public void setPflFreq(Integer pflFreq) {
        this.pflFreq = pflFreq;
    }

    public Timestamp getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Timestamp updateTime) {
        this.updateTime = updateTime;
    }

    public String getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(String updateBy) {
        this.updateBy = updateBy;
    }
}
