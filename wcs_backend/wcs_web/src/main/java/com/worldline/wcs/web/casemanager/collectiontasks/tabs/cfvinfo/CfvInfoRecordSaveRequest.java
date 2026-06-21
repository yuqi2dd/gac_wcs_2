package com.worldline.wcs.web.casemanager.collectiontasks.tabs.cfvinfo;

public class CfvInfoRecordSaveRequest {

    private String caseId;
    private String contactedBfVisit;
    private String visitDate;
    private String visitType;
    private Double odAmountWhenVisit;
    private String nextAction;
    private String detailOfNextAction;
    private String nextReviewDate;

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getContactedBfVisit() {
        return contactedBfVisit;
    }

    public void setContactedBfVisit(String contactedBfVisit) {
        this.contactedBfVisit = contactedBfVisit;
    }

    public String getVisitDate() {
        return visitDate;
    }

    public void setVisitDate(String visitDate) {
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

    public String getNextReviewDate() {
        return nextReviewDate;
    }

    public void setNextReviewDate(String nextReviewDate) {
        this.nextReviewDate = nextReviewDate;
    }
}
