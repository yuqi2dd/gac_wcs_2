package net.atos.wcs.entity.cmsDataMigra;

import java.math.BigDecimal;
import java.util.Date;

/**
 * CollectionFollowupDetail entity - COLLECTION_FOLLOWUP_DETAIL
 * 催收历史明细表
 */
public class CollectionFollowupDetail implements java.io.Serializable {

	// Fields

	private String id; // SEQ_ID
	private Long contractId; // CONTRACT_ID
	private String activityCde; // ACTIVITY_CDE
	private String contactCde; // CONTACT_CDE
	private String contactBpCde; // CONTACT_BP_CDE
	private String resultCde; // RESULT_CDE
	private Date promiseDte; // PROMISE_DTE
	private Date reviewDte; // REVIEW_DTE
	private BigDecimal promiseAmt; // PROMISE_AMT
	private Date creationDte; // CREATION_DTE
	private String feildVisitInd; // FEILD_VISIT_IND
	private Date feildVisitDte; // FEILD_VISIT_DTE
	private String specialCaseInd; // SPECIAL_CASE_IND
	private String strawBuyerInd; // STRAW_BUYER_IND
	private String strawBuyerNme; // STRAW_BUYER_NME
	private String strawBuyerNbr; // STRAW_BUYER_NBR
	private String collectorCommentTxt; // COLLECTOR_COMMENT_TXT
	private String specialNoteTxt; // SPECIAL_NOTE_TXT
	private Date executionDte; // EXECUTION_DTE
	private String insertedBy; // INSERTED_BY
	private String sourceCode; // SOURCE_CODE
	private Date etlDate; // ETL_DATE

	// Constructors

	/** default constructor */
	public CollectionFollowupDetail() {
	}

	// Property accessors

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public Long getContractId() {
		return this.contractId;
	}

	public void setContractId(Long contractId) {
		this.contractId = contractId;
	}

	public String getActivityCde() {
		return this.activityCde;
	}

	public void setActivityCde(String activityCde) {
		this.activityCde = activityCde;
	}

	public String getContactCde() {
		return this.contactCde;
	}

	public void setContactCde(String contactCde) {
		this.contactCde = contactCde;
	}

	public String getContactBpCde() {
		return this.contactBpCde;
	}

	public void setContactBpCde(String contactBpCde) {
		this.contactBpCde = contactBpCde;
	}

	public String getResultCde() {
		return this.resultCde;
	}

	public void setResultCde(String resultCde) {
		this.resultCde = resultCde;
	}

	public Date getPromiseDte() {
		return this.promiseDte;
	}

	public void setPromiseDte(Date promiseDte) {
		this.promiseDte = promiseDte;
	}

	public Date getReviewDte() {
		return this.reviewDte;
	}

	public void setReviewDte(Date reviewDte) {
		this.reviewDte = reviewDte;
	}

	public BigDecimal getPromiseAmt() {
		return this.promiseAmt;
	}

	public void setPromiseAmt(BigDecimal promiseAmt) {
		this.promiseAmt = promiseAmt;
	}

	public Date getCreationDte() {
		return this.creationDte;
	}

	public void setCreationDte(Date creationDte) {
		this.creationDte = creationDte;
	}

	public String getFeildVisitInd() {
		return this.feildVisitInd;
	}

	public void setFeildVisitInd(String feildVisitInd) {
		this.feildVisitInd = feildVisitInd;
	}

	public Date getFeildVisitDte() {
		return this.feildVisitDte;
	}

	public void setFeildVisitDte(Date feildVisitDte) {
		this.feildVisitDte = feildVisitDte;
	}

	public String getSpecialCaseInd() {
		return this.specialCaseInd;
	}

	public void setSpecialCaseInd(String specialCaseInd) {
		this.specialCaseInd = specialCaseInd;
	}

	public String getStrawBuyerInd() {
		return this.strawBuyerInd;
	}

	public void setStrawBuyerInd(String strawBuyerInd) {
		this.strawBuyerInd = strawBuyerInd;
	}

	public String getStrawBuyerNme() {
		return this.strawBuyerNme;
	}

	public void setStrawBuyerNme(String strawBuyerNme) {
		this.strawBuyerNme = strawBuyerNme;
	}

	public String getStrawBuyerNbr() {
		return this.strawBuyerNbr;
	}

	public void setStrawBuyerNbr(String strawBuyerNbr) {
		this.strawBuyerNbr = strawBuyerNbr;
	}

	public String getCollectorCommentTxt() {
		return this.collectorCommentTxt;
	}

	public void setCollectorCommentTxt(String collectorCommentTxt) {
		this.collectorCommentTxt = collectorCommentTxt;
	}

	public String getSpecialNoteTxt() {
		return this.specialNoteTxt;
	}

	public void setSpecialNoteTxt(String specialNoteTxt) {
		this.specialNoteTxt = specialNoteTxt;
	}

	public Date getExecutionDte() {
		return this.executionDte;
	}

	public void setExecutionDte(Date executionDte) {
		this.executionDte = executionDte;
	}

	public String getInsertedBy() {
		return this.insertedBy;
	}

	public void setInsertedBy(String insertedBy) {
		this.insertedBy = insertedBy;
	}

	public String getSourceCode() {
		return this.sourceCode;
	}

	public void setSourceCode(String sourceCode) {
		this.sourceCode = sourceCode;
	}

	public Date getEtlDate() {
		return this.etlDate;
	}

	public void setEtlDate(Date etlDate) {
		this.etlDate = etlDate;
	}

}

