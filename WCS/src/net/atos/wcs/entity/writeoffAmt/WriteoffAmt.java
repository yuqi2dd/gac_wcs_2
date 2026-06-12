package net.atos.wcs.entity.writeoffAmt;

import java.math.BigDecimal;

public class WriteoffAmt {
	private String id;
	private String caseId;
	private String contractNo; // 合同号
	private BigDecimal odInterestAmt;
	private BigDecimal undueInterestAmt;
	private BigDecimal odPenaltyAmt;
	private BigDecimal etCharge;
	//private BigDecimal odChargeAmt;//逾期费用
	private BigDecimal odCollFeeAmt;//未偿催收工本费
	//private BigDecimal respossFeeAmt;//收车费
	//private BigDecimal legalFeeAmt;//cms录入的诉讼费
	private BigDecimal litiFee;//wcs录入诉讼费
	private BigDecimal parkingFee;//停车费+收车费
	private BigDecimal otherFee;//其他费用=逾期费用-收车费-未偿催收工本费
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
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
	public BigDecimal getOdInterestAmt() {
		return odInterestAmt;
	}
	public void setOdInterestAmt(BigDecimal odInterestAmt) {
		this.odInterestAmt = odInterestAmt;
	}
	public BigDecimal getOdPenaltyAmt() {
		return odPenaltyAmt;
	}
	public void setOdPenaltyAmt(BigDecimal odPenaltyAmt) {
		this.odPenaltyAmt = odPenaltyAmt;
	}
	public BigDecimal getEtCharge() {
		return etCharge;
	}
	public void setEtCharge(BigDecimal etCharge) {
		this.etCharge = etCharge;
	}
	public BigDecimal getLitiFee() {
		return litiFee;
	}
	public void setLitiFee(BigDecimal litiFee) {
		this.litiFee = litiFee;
	}
	public BigDecimal getParkingFee() {
		return parkingFee;
	}
	public void setParkingFee(BigDecimal parkingFee) {
		this.parkingFee = parkingFee;
	}
	public BigDecimal getUndueInterestAmt() {
		return undueInterestAmt;
	}
	public void setUndueInterestAmt(BigDecimal undueInterestAmt) {
		this.undueInterestAmt = undueInterestAmt;
	}
	public BigDecimal getOdCollFeeAmt() {
		return odCollFeeAmt;
	}
	public void setOdCollFeeAmt(BigDecimal odCollFeeAmt) {
		this.odCollFeeAmt = odCollFeeAmt;
	}
	public BigDecimal getOtherFee() {
		return otherFee;
	}
	public void setOtherFee(BigDecimal otherFee) {
		this.otherFee = otherFee;
	}
	
	
}
