package net.atos.wcs.entity.repossmemo;

import java.util.Date;

/**
 * RepossMemo entity. @author MyEclipse Persistence Tools
 */

public class RepossMemo implements java.io.Serializable {

	// Fields

	private String repossMemoId;
	private String caseId;
	private String repossMemo;
	private Date addTime;
	private String operator;
	private String contractNo;
	
	// Constructors

	/** default constructor */
	public RepossMemo() {
	}

	/** minimal constructor */
	public RepossMemo(String caseId) {
		this.caseId = caseId;
	}

	/** full constructor */
	public RepossMemo(String caseId, String repossMemo, Date addTime,
			String operator) {
		this.caseId = caseId;
		this.repossMemo = repossMemo;
		this.addTime = addTime;
		this.operator = operator;
	}

	// Property accessors

	public String getRepossMemoId() {
		return this.repossMemoId;
	}

	public void setRepossMemoId(String repossMemoId) {
		this.repossMemoId = repossMemoId;
	}

	public String getCaseId() {
		return this.caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public String getRepossMemo() {
		return this.repossMemo;
	}

	public void setRepossMemo(String repossMemo) {
		this.repossMemo = repossMemo;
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