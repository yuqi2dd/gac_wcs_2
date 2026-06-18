package com.worldline.wcs.base.jpa.cmsdatamigra;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "COLLECTION_FOLLOWUP_DETAIL")
public class CollectionFollowupDetail {

    @Id
    @Column(name = "SEQ_ID")
    private String id;

    @Column(name = "CONTRACT_ID")
    private Long contractId;

    @Column(name = "ACTIVITY_CDE", length = 5)
    private String activityCde;

    @Column(name = "CONTACT_CDE", length = 5)
    private String contactCde;

    @Column(name = "CONTACT_BP_CDE", length = 5)
    private String contactBpCde;

    @Column(name = "RESULT_CDE", length = 5)
    private String resultCde;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "PROMISE_DTE")
    private Date promiseDte;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "REVIEW_DTE")
    private Date reviewDte;

    @Column(name = "PROMISE_AMT", precision = 18, scale = 5)
    private BigDecimal promiseAmt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATION_DTE")
    private Date creationDte;

    @Column(name = "FEILD_VISIT_IND", length = 1)
    private String feildVisitInd;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "FEILD_VISIT_DTE")
    private Date feildVisitDte;

    @Column(name = "SPECIAL_CASE_IND", length = 1)
    private String specialCaseInd;

    @Column(name = "STRAW_BUYER_IND", length = 1)
    private String strawBuyerInd;

    @Column(name = "STRAW_BUYER_NME", length = 20)
    private String strawBuyerNme;

    @Column(name = "STRAW_BUYER_NBR", length = 20)
    private String strawBuyerNbr;

    @Column(name = "COLLECTOR_COMMENT_TXT", length = 255)
    private String collectorCommentTxt;

    @Column(name = "SPECIAL_NOTE_TXT", length = 255)
    private String specialNoteTxt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "EXECUTION_DTE")
    private Date executionDte;

    @Column(name = "INSERTED_BY", length = 20)
    private String insertedBy;

    @Column(name = "SOURCE_CODE", length = 20)
    private String sourceCode;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ETL_DATE")
    private Date etlDate;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getContractId() {
        return contractId;
    }

    public void setContractId(Long contractId) {
        this.contractId = contractId;
    }

    public String getActivityCde() {
        return activityCde;
    }

    public void setActivityCde(String activityCde) {
        this.activityCde = activityCde;
    }

    public String getContactCde() {
        return contactCde;
    }

    public void setContactCde(String contactCde) {
        this.contactCde = contactCde;
    }

    public String getContactBpCde() {
        return contactBpCde;
    }

    public void setContactBpCde(String contactBpCde) {
        this.contactBpCde = contactBpCde;
    }

    public String getResultCde() {
        return resultCde;
    }

    public void setResultCde(String resultCde) {
        this.resultCde = resultCde;
    }

    public Date getPromiseDte() {
        return promiseDte;
    }

    public void setPromiseDte(Date promiseDte) {
        this.promiseDte = promiseDte;
    }

    public Date getReviewDte() {
        return reviewDte;
    }

    public void setReviewDte(Date reviewDte) {
        this.reviewDte = reviewDte;
    }

    public BigDecimal getPromiseAmt() {
        return promiseAmt;
    }

    public void setPromiseAmt(BigDecimal promiseAmt) {
        this.promiseAmt = promiseAmt;
    }

    public Date getCreationDte() {
        return creationDte;
    }

    public void setCreationDte(Date creationDte) {
        this.creationDte = creationDte;
    }

    public String getFeildVisitInd() {
        return feildVisitInd;
    }

    public void setFeildVisitInd(String feildVisitInd) {
        this.feildVisitInd = feildVisitInd;
    }

    public Date getFeildVisitDte() {
        return feildVisitDte;
    }

    public void setFeildVisitDte(Date feildVisitDte) {
        this.feildVisitDte = feildVisitDte;
    }

    public String getSpecialCaseInd() {
        return specialCaseInd;
    }

    public void setSpecialCaseInd(String specialCaseInd) {
        this.specialCaseInd = specialCaseInd;
    }

    public String getStrawBuyerInd() {
        return strawBuyerInd;
    }

    public void setStrawBuyerInd(String strawBuyerInd) {
        this.strawBuyerInd = strawBuyerInd;
    }

    public String getStrawBuyerNme() {
        return strawBuyerNme;
    }

    public void setStrawBuyerNme(String strawBuyerNme) {
        this.strawBuyerNme = strawBuyerNme;
    }

    public String getStrawBuyerNbr() {
        return strawBuyerNbr;
    }

    public void setStrawBuyerNbr(String strawBuyerNbr) {
        this.strawBuyerNbr = strawBuyerNbr;
    }

    public String getCollectorCommentTxt() {
        return collectorCommentTxt;
    }

    public void setCollectorCommentTxt(String collectorCommentTxt) {
        this.collectorCommentTxt = collectorCommentTxt;
    }

    public String getSpecialNoteTxt() {
        return specialNoteTxt;
    }

    public void setSpecialNoteTxt(String specialNoteTxt) {
        this.specialNoteTxt = specialNoteTxt;
    }

    public Date getExecutionDte() {
        return executionDte;
    }

    public void setExecutionDte(Date executionDte) {
        this.executionDte = executionDte;
    }

    public String getInsertedBy() {
        return insertedBy;
    }

    public void setInsertedBy(String insertedBy) {
        this.insertedBy = insertedBy;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public Date getEtlDate() {
        return etlDate;
    }

    public void setEtlDate(Date etlDate) {
        this.etlDate = etlDate;
    }
}
