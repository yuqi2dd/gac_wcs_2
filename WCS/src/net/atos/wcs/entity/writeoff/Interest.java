package net.atos.wcs.entity.writeoff;

import java.util.Date;

/**
 * DbInterest entity. @author MyEclipse Persistence Tools
 */

public class Interest implements java.io.Serializable {

	// Fields

	private String interestId;
	private String caseId;				//案件ID
	private Long contractId;			//合同ID
	private Double packagePrincipal;	//冲账后打包本金
	private Double packageInterest;		//冲账后打包利息
	private Double packageCharge;		//冲账后打包费用
	private Double wcsInterest;			//wcs当日跑批利息
	private Double wcsBeforeinterest;	//wcs前一天跑批利息
	private Date wcsDate;				//跑批日期

	// Constructors

	/** default constructor */
	public Interest() {
	}

	/** minimal constructor */
	public Interest(String interestId, String caseId) {
		this.interestId = interestId;
		this.caseId = caseId;
	}

	/** full constructor */
	public Interest(String interestId, String caseId, Long contractId,
			Double packagePrincipal, Double packageInterest,
			Double packageCharge, Double wcsInterest, Date wcsDate) {
		this.interestId = interestId;
		this.caseId = caseId;
		this.contractId = contractId;
		this.packagePrincipal = packagePrincipal;
		this.packageInterest = packageInterest;
		this.packageCharge = packageCharge;
		this.wcsInterest = wcsInterest;
		this.wcsDate = wcsDate;
	}

	// Property accessors

	public String getInterestId() {
		return this.interestId;
	}

	public void setInterestId(String interestId) {
		this.interestId = interestId;
	}

	public String getCaseId() {
		return this.caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public Long getContractId() {
		return this.contractId;
	}

	public void setContractId(Long contractId) {
		this.contractId = contractId;
	}

	public Double getPackagePrincipal() {
		return this.packagePrincipal;
	}

	public void setPackagePrincipal(Double packagePrincipal) {
		this.packagePrincipal = packagePrincipal;
	}

	public Double getPackageInterest() {
		return this.packageInterest;
	}

	public void setPackageInterest(Double packageInterest) {
		this.packageInterest = packageInterest;
	}
	
	public Double getWcsBeforeinterest() {
		return wcsBeforeinterest;
	}

	public void setWcsBeforeinterest(Double wcsBeforeinterest) {
		this.wcsBeforeinterest = wcsBeforeinterest;
	}

	public Double getPackageCharge() {
		return this.packageCharge;
	}

	public void setPackageCharge(Double packageCharge) {
		this.packageCharge = packageCharge;
	}

	public Double getWcsInterest() {
		return this.wcsInterest;
	}

	public void setWcsInterest(Double wcsInterest) {
		this.wcsInterest = wcsInterest;
	}

	public Date getWcsDate() {
		return this.wcsDate;
	}

	public void setWcsDate(Date wcsDate) {
		this.wcsDate = wcsDate;
	}

}