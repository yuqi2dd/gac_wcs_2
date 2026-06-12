package net.atos.wcs.entity.assessestimate;

import java.util.Date;

/**
 * AssessEstimate entity. @author MyEclipse Persistence Tools
 */

public class AssessEstimate implements java.io.Serializable {

	// Fields

	private String estimateId;
	private String caseId;
	private String assessCompany;
	private Double assessPrice;
	private Date estimateDate;
	private String assessRecord;
	private String assessMode;
	private Date addTime;
	private String operator;

	private String contractNo;
	// Constructors

	/** default constructor */
	public AssessEstimate() {
	}

	/** minimal constructor */
	public AssessEstimate(String caseId) {
		this.caseId = caseId;
	}

	/** full constructor */
	public AssessEstimate(String caseId, String assessCompany,
			Double assessPrice, Date estimateDate, String assessRecord,
			String assessMode, Date addTime, String operator) {
		this.caseId = caseId;
		this.assessCompany = assessCompany;
		this.assessPrice = assessPrice;
		this.estimateDate = estimateDate;
		this.assessRecord = assessRecord;
		this.assessMode = assessMode;
		this.addTime = addTime;
		this.operator = operator;
	}

	// Property accessors

	public String getEstimateId() {
		return this.estimateId;
	}

	public void setEstimateId(String estimateId) {
		this.estimateId = estimateId;
	}

	public String getCaseId() {
		return this.caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public String getAssessCompany() {
		return this.assessCompany;
	}

	public void setAssessCompany(String assessCompany) {
		this.assessCompany = assessCompany;
	}

	public Double getAssessPrice() {
		return this.assessPrice;
	}

	public void setAssessPrice(Double assessPrice) {
		this.assessPrice = assessPrice;
	}

	public Date getEstimateDate() {
		return this.estimateDate;
	}

	public void setEstimateDate(Date estimateDate) {
		this.estimateDate = estimateDate;
	}

	public String getAssessRecord() {
		return this.assessRecord;
	}

	public void setAssessRecord(String assessRecord) {
		this.assessRecord = assessRecord;
	}

	public String getAssessMode() {
		return this.assessMode;
	}

	public void setAssessMode(String assessMode) {
		this.assessMode = assessMode;
	}

	public Date getAddTime() {
		return this.addTime;
	}

	public void setAddTime(Date addTime) {
		this.addTime = addTime;
	}

	public String getOperator() {
		return this.operator;
	}

	public void setOperator(String operator) {
		this.operator = operator;
	}

	public String getContractNo() {
		return contractNo;
	}

	public void setContractNo(String contractNo) {
		this.contractNo = contractNo;
	}

	
}