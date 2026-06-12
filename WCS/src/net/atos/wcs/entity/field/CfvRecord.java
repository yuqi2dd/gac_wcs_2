package net.atos.wcs.entity.field;

import java.sql.Timestamp;

/**
 * CfvRecord entity. @author MyEclipse Persistence Tools
 */

public class CfvRecord implements java.io.Serializable {

	// Fields

	private String cfvRecordId;
	private String caseId;
	private String cfvUserId;
	private String contactedBfVisit;
	private Timestamp visitDate;
	private String visitType;
	private Double odAmountWhenVisit;
	private String nextAction;
	private String detailOfNextAction;
	private Timestamp nextReviewDate;

	// Constructors

	/** default constructor */
	public CfvRecord() {
	}

	/** minimal constructor */
	public CfvRecord(String caseId, String cfvUserId, Timestamp visitDate) {
		this.caseId = caseId;
		this.cfvUserId = cfvUserId;
		this.visitDate = visitDate;
	}

	/** full constructor */
	public CfvRecord(String caseId, String cfvUserId, String contactedBfVisit,
			Timestamp visitDate, String visitType, Double odAmountWhenVisit,
			String nextAction, String detailOfNextAction,
			Timestamp nextReviewDate) {
		this.caseId = caseId;
		this.cfvUserId = cfvUserId;
		this.contactedBfVisit = contactedBfVisit;
		this.visitDate = visitDate;
		this.visitType = visitType;
		this.odAmountWhenVisit = odAmountWhenVisit;
		this.nextAction = nextAction;
		this.detailOfNextAction = detailOfNextAction;
		this.nextReviewDate = nextReviewDate;
	}

	// Property accessors

	public String getCfvRecordId() {
		return this.cfvRecordId;
	}

	public void setCfvRecordId(String cfvRecordId) {
		this.cfvRecordId = cfvRecordId;
	}

	public String getCaseId() {
		return this.caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public String getCfvUserId() {
		return this.cfvUserId;
	}

	public void setCfvUserId(String cfvUserId) {
		this.cfvUserId = cfvUserId;
	}

	public String getContactedBfVisit() {
		return this.contactedBfVisit;
	}

	public void setContactedBfVisit(String contactedBfVisit) {
		this.contactedBfVisit = contactedBfVisit;
	}

	public Timestamp getVisitDate() {
		return this.visitDate;
	}

	public void setVisitDate(Timestamp visitDate) {
		this.visitDate = visitDate;
	}

	public String getVisitType() {
		return this.visitType;
	}

	public void setVisitType(String visitType) {
		this.visitType = visitType;
	}

	public Double getOdAmountWhenVisit() {
		return this.odAmountWhenVisit;
	}

	public void setOdAmountWhenVisit(Double odAmountWhenVisit) {
		this.odAmountWhenVisit = odAmountWhenVisit;
	}

	public String getNextAction() {
		return this.nextAction;
	}

	public void setNextAction(String nextAction) {
		this.nextAction = nextAction;
	}

	public String getDetailOfNextAction() {
		return this.detailOfNextAction;
	}

	public void setDetailOfNextAction(String detailOfNextAction) {
		this.detailOfNextAction = detailOfNextAction;
	}

	public Timestamp getNextReviewDate() {
		return this.nextReviewDate;
	}

	public void setNextReviewDate(Timestamp nextReviewDate) {
		this.nextReviewDate = nextReviewDate;
	}

}