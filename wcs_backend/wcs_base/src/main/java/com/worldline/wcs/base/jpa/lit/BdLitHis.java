package com.worldline.wcs.base.jpa.lit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "BD_LIT_HIS")
public class BdLitHis {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Column(name = "ORDER_SEQ", length = 10)
    private String orderSeq;

    @Column(name = "OUTSOURCING_DATE", length = 10)
    private String outsourcingDate;

    @Column(name = "CONTRACT_NO", length = 20)
    private String contractNo;

    @Column(name = "APPLICATION_NO", length = 20)
    private String applicationNo;

    @Column(name = "CUSTOMER_NAME")
    private String customerName;

    @Column(name = "COURT_INSTITUTION")
    private String courtInstitution;

    @Column(name = "OUTSOURCING_FIRMS")
    private String outsourcingFirms;

    @Column(name = "FIRMS_FOLLOW_STATUS", length = 20)
    private String firmsFollowStatus;

    @Column(name = "CASE_STATUS", length = 20)
    private String caseStatus;

    @Column(name = "TER_DATE", length = 10)
    private String terDate;

    @Column(name = "ARBITRATION_TIME", length = 25)
    private String arbitrationTime;

    @Column(name = "REGISTRATION_DATE", length = 10)
    private String registrationDate;

    @Column(name = "ONE_CASE_NO", length = 50)
    private String oneCaseNo;

    @Column(name = "FIRST_TIME_LITFEES_TIME", length = 25)
    private String firstTimeLitfeesTime;

    @Column(name = "PRE_LITFEES_AMT", length = 20)
    private String preLitfeesAmt;

    @Column(name = "PAY_COURT_COSTS_TIME", length = 25)
    private String payCourtCostsTime;

    @Column(name = "PAY_COURT_COSTS", length = 20)
    private String payCourtCosts;

    @Column(name = "ARBITRATION_MEDIATION_DATE", length = 25)
    private String arbitrationMediationDate;

    @Column(name = "APPLICATION_DATE", length = 25)
    private String applicationDate;

    @Column(name = "EXECUTE_CASE_NO", length = 25)
    private String executeCaseNo;

    @Column(name = "EXECUTE_COURT")
    private String executeCourt;

    @Column(name = "REMARK")
    private String remark;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOrderSeq() {
        return orderSeq;
    }

    public void setOrderSeq(String orderSeq) {
        this.orderSeq = orderSeq;
    }

    public String getOutsourcingDate() {
        return outsourcingDate;
    }

    public void setOutsourcingDate(String outsourcingDate) {
        this.outsourcingDate = outsourcingDate;
    }

    public String getContractNo() {
        return contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }

    public String getApplicationNo() {
        return applicationNo;
    }

    public void setApplicationNo(String applicationNo) {
        this.applicationNo = applicationNo;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCourtInstitution() {
        return courtInstitution;
    }

    public void setCourtInstitution(String courtInstitution) {
        this.courtInstitution = courtInstitution;
    }

    public String getOutsourcingFirms() {
        return outsourcingFirms;
    }

    public void setOutsourcingFirms(String outsourcingFirms) {
        this.outsourcingFirms = outsourcingFirms;
    }

    public String getFirmsFollowStatus() {
        return firmsFollowStatus;
    }

    public void setFirmsFollowStatus(String firmsFollowStatus) {
        this.firmsFollowStatus = firmsFollowStatus;
    }

    public String getCaseStatus() {
        return caseStatus;
    }

    public void setCaseStatus(String caseStatus) {
        this.caseStatus = caseStatus;
    }

    public String getTerDate() {
        return terDate;
    }

    public void setTerDate(String terDate) {
        this.terDate = terDate;
    }

    public String getArbitrationTime() {
        return arbitrationTime;
    }

    public void setArbitrationTime(String arbitrationTime) {
        this.arbitrationTime = arbitrationTime;
    }

    public String getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(String registrationDate) {
        this.registrationDate = registrationDate;
    }

    public String getOneCaseNo() {
        return oneCaseNo;
    }

    public void setOneCaseNo(String oneCaseNo) {
        this.oneCaseNo = oneCaseNo;
    }

    public String getFirstTimeLitfeesTime() {
        return firstTimeLitfeesTime;
    }

    public void setFirstTimeLitfeesTime(String firstTimeLitfeesTime) {
        this.firstTimeLitfeesTime = firstTimeLitfeesTime;
    }

    public String getPreLitfeesAmt() {
        return preLitfeesAmt;
    }

    public void setPreLitfeesAmt(String preLitfeesAmt) {
        this.preLitfeesAmt = preLitfeesAmt;
    }

    public String getPayCourtCostsTime() {
        return payCourtCostsTime;
    }

    public void setPayCourtCostsTime(String payCourtCostsTime) {
        this.payCourtCostsTime = payCourtCostsTime;
    }

    public String getPayCourtCosts() {
        return payCourtCosts;
    }

    public void setPayCourtCosts(String payCourtCosts) {
        this.payCourtCosts = payCourtCosts;
    }

    public String getArbitrationMediationDate() {
        return arbitrationMediationDate;
    }

    public void setArbitrationMediationDate(String arbitrationMediationDate) {
        this.arbitrationMediationDate = arbitrationMediationDate;
    }

    public String getApplicationDate() {
        return applicationDate;
    }

    public void setApplicationDate(String applicationDate) {
        this.applicationDate = applicationDate;
    }

    public String getExecuteCaseNo() {
        return executeCaseNo;
    }

    public void setExecuteCaseNo(String executeCaseNo) {
        this.executeCaseNo = executeCaseNo;
    }

    public String getExecuteCourt() {
        return executeCourt;
    }

    public void setExecuteCourt(String executeCourt) {
        this.executeCourt = executeCourt;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
