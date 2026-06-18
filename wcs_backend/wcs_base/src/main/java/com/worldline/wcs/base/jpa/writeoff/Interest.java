package com.worldline.wcs.base.jpa.writeoff;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_INTEREST")
public class Interest {

    @Id
    @Column(name = "INTEREST_ID", length = 32)
    private String interestId;

    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String caseId;

    @Column(name = "CONTRACT_ID")
    private Long contractId;

@Column(name = "PACKAGE_PRINCIPAL")
    private Double packagePrincipal;

@Column(name = "PACKAGE_INTEREST")
    private Double packageInterest;

@Column(name = "PACKAGE_CHARGE")
    private Double packageCharge;

@Column(name = "WCS_INTEREST")
    private Double wcsInterest;

@Column(name = "WCS_BEFOREINTEREST")
    private Double wcsBeforeinterest;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "WCS_DATE")
    private Date wcsDate;

    public String getInterestId() {
        return interestId;
    }

    public void setInterestId(String interestId) {
        this.interestId = interestId;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public Long getContractId() {
        return contractId;
    }

    public void setContractId(Long contractId) {
        this.contractId = contractId;
    }

    public Double getPackagePrincipal() {
        return packagePrincipal;
    }

    public void setPackagePrincipal(Double packagePrincipal) {
        this.packagePrincipal = packagePrincipal;
    }

    public Double getPackageInterest() {
        return packageInterest;
    }

    public void setPackageInterest(Double packageInterest) {
        this.packageInterest = packageInterest;
    }

    public Double getPackageCharge() {
        return packageCharge;
    }

    public void setPackageCharge(Double packageCharge) {
        this.packageCharge = packageCharge;
    }

    public Double getWcsInterest() {
        return wcsInterest;
    }

    public void setWcsInterest(Double wcsInterest) {
        this.wcsInterest = wcsInterest;
    }

    public Double getWcsBeforeinterest() {
        return wcsBeforeinterest;
    }

    public void setWcsBeforeinterest(Double wcsBeforeinterest) {
        this.wcsBeforeinterest = wcsBeforeinterest;
    }

    public Date getWcsDate() {
        return wcsDate;
    }

    public void setWcsDate(Date wcsDate) {
        this.wcsDate = wcsDate;
    }
}
