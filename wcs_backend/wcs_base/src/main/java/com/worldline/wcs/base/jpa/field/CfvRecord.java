package com.worldline.wcs.base.jpa.field;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "CFV_RECORD")
public class CfvRecord {

    @Id
    @Column(name = "CFV_RECORD_ID", length = 32)
    private String cfvRecordId;

    @Column(name = "CASE_ID", nullable = false, length = 32)
    private String caseId;

    @Column(name = "CFV_USER_ID", nullable = false, length = 32)
    private String cfvUserId;

    @Column(name = "CONTACTED_BF_VISIT", length = 8)
    private String contactedBfVisit;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "VISIT_DATE", nullable = false)
    private Date visitDate;

    @Column(name = "VISIT_TYPE", length = 8)
    private String visitType;

@Column(name = "OD_AMOUNT_WHEN_VISIT")
    private Double odAmountWhenVisit;

    @Column(name = "NEXT_ACTION", length = 8)
    private String nextAction;

    @Column(name = "DETAIL_OF_NEXT_ACTION", length = 1024)
    private String detailOfNextAction;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "NEXT_REVIEW_DATE")
    private Date nextReviewDate;

    public String getCfvRecordId() {
        return cfvRecordId;
    }

    public void setCfvRecordId(String cfvRecordId) {
        this.cfvRecordId = cfvRecordId;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getCfvUserId() {
        return cfvUserId;
    }

    public void setCfvUserId(String cfvUserId) {
        this.cfvUserId = cfvUserId;
    }

    public String getContactedBfVisit() {
        return contactedBfVisit;
    }

    public void setContactedBfVisit(String contactedBfVisit) {
        this.contactedBfVisit = contactedBfVisit;
    }

    public Date getVisitDate() {
        return visitDate;
    }

    public void setVisitDate(Date visitDate) {
        this.visitDate = visitDate;
    }

    public String getVisitType() {
        return visitType;
    }

    public void setVisitType(String visitType) {
        this.visitType = visitType;
    }

    public Double getOdAmountWhenVisit() {
        return odAmountWhenVisit;
    }

    public void setOdAmountWhenVisit(Double odAmountWhenVisit) {
        this.odAmountWhenVisit = odAmountWhenVisit;
    }

    public String getNextAction() {
        return nextAction;
    }

    public void setNextAction(String nextAction) {
        this.nextAction = nextAction;
    }

    public String getDetailOfNextAction() {
        return detailOfNextAction;
    }

    public void setDetailOfNextAction(String detailOfNextAction) {
        this.detailOfNextAction = detailOfNextAction;
    }

    public Date getNextReviewDate() {
        return nextReviewDate;
    }

    public void setNextReviewDate(Date nextReviewDate) {
        this.nextReviewDate = nextReviewDate;
    }
}
