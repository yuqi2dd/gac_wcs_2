package net.atos.wcs.entity.repayentrywriteoff;

// default package

import java.util.Date;

import workbench.utils.DateUtils;

/**
 * RepayEntryDetail entity. @author MyEclipse Persistence Tools
 */

public class RepayEntryDetail implements java.io.Serializable {

	// Fields

	private String id;
	private String caseId;
	private Double repaymentAmt;
	private String repaymentType;
	private Date createTime;
	private String entryId;
	private String memo;

	// Constructors

	/** default constructor */
	public RepayEntryDetail() {
		// this.createTime = new Date();
		// this.createTime = DateUtils.getBusinessDate("0001");
	}

	/** full constructor */
	public RepayEntryDetail(String caseId, Double repaymentAmt, String repaymentType, Date createTime, String entryId, String memo) {
		this.caseId = caseId;
		this.repaymentAmt = repaymentAmt;
		this.repaymentType = repaymentType;
		this.entryId = entryId;
		this.memo = memo;

		this.createTime = DateUtils.getBusinessDate("0001");
	}

	// Property accessors

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getCaseId() {
		return this.caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public Double getRepaymentAmt() {
		return this.repaymentAmt;
	}

	public void setRepaymentAmt(Double repaymentAmt) {
		this.repaymentAmt = repaymentAmt;
	}

	public String getRepaymentType() {
		return this.repaymentType;
	}

	public void setRepaymentType(String repaymentType) {
		this.repaymentType = repaymentType;
	}

	public Date getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getEntryId() {
		return this.entryId;
	}

	public void setEntryId(String entryId) {
		this.entryId = entryId;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

}