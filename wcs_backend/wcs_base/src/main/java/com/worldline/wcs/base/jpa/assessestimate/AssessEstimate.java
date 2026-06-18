package com.worldline.wcs.base.jpa.assessestimate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_ASSESS_ESTIMATE")
public class AssessEstimate {

    @Id
    @Column(name = "ESTIMATE_ID", length = 32)
    private String estimateId;

    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String caseId;

    @Column(name = "CONTRACT_NO")
    private String contractNo;

    @Column(name = "ASSESS_COMPANY", length = 50)
    private String assessCompany;

@Column(name = "ASSESS_PRICE")
    private Double assessPrice;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ESTIMATE_DATE")
    private Date estimateDate;

    @Column(name = "ASSESS_RECORD", length = 1)
    private String assessRecord;

    @Column(name = "ASSESS_MODE", length = 20)
    private String assessMode;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ADD_TIME")
    private Date addTime;

    @Column(name = "OPERATOR", length = 20)
    private String operator;

    public String getEstimateId() {
        return estimateId;
    }

    public void setEstimateId(String estimateId) {
        this.estimateId = estimateId;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getContractNo() {
        return contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }

    public String getAssessCompany() {
        return assessCompany;
    }

    public void setAssessCompany(String assessCompany) {
        this.assessCompany = assessCompany;
    }

    public Double getAssessPrice() {
        return assessPrice;
    }

    public void setAssessPrice(Double assessPrice) {
        this.assessPrice = assessPrice;
    }

    public Date getEstimateDate() {
        return estimateDate;
    }

    public void setEstimateDate(Date estimateDate) {
        this.estimateDate = estimateDate;
    }

    public String getAssessRecord() {
        return assessRecord;
    }

    public void setAssessRecord(String assessRecord) {
        this.assessRecord = assessRecord;
    }

    public String getAssessMode() {
        return assessMode;
    }

    public void setAssessMode(String assessMode) {
        this.assessMode = assessMode;
    }

    public Date getAddTime() {
        return addTime;
    }

    public void setAddTime(Date addTime) {
        this.addTime = addTime;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }
}
