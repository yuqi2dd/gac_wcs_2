package com.worldline.wcs.base.jpa.sms;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CASE_SUM_SMS")
public class CaseSumSms {

    @Id
    @Column(name = "CASE_ID", length = 20)
    private String caseId;

    @Column(name = "BUSINESS_PARTNER_NME")
    private String businessPartnerNme;

    @Column(name = "CONTRACT_ID")
    private Long contractId;

    @Column(name = "GENDER_STS", length = 4)
    private String genderSts;

@Column(name = "TOTAL_OD_AMT")
    private Double totalOdAmt;

    @Column(name = "CONTRACT_NO", length = 20)
    private String contractNo;

    @Column(name = "PAYMENT_DD", length = 2)
    private String paymentDd;

    @Column(name = "accountNbr", length = 2)
    private String accountNbr;

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getBusinessPartnerNme() {
        return businessPartnerNme;
    }

    public void setBusinessPartnerNme(String businessPartnerNme) {
        this.businessPartnerNme = businessPartnerNme;
    }

    public Long getContractId() {
        return contractId;
    }

    public void setContractId(Long contractId) {
        this.contractId = contractId;
    }

    public String getGenderSts() {
        return genderSts;
    }

    public void setGenderSts(String genderSts) {
        this.genderSts = genderSts;
    }

    public Double getTotalOdAmt() {
        return totalOdAmt;
    }

    public void setTotalOdAmt(Double totalOdAmt) {
        this.totalOdAmt = totalOdAmt;
    }

    public String getContractNo() {
        return contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }

    public String getPaymentDd() {
        return paymentDd;
    }

    public void setPaymentDd(String paymentDd) {
        this.paymentDd = paymentDd;
    }

    public String getAccountNbr() {
        return accountNbr;
    }

    public void setAccountNbr(String accountNbr) {
        this.accountNbr = accountNbr;
    }
}
