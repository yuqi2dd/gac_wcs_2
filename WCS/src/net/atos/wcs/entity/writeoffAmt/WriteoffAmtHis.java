package net.atos.wcs.entity.writeoffAmt;

import java.math.BigDecimal;
import java.sql.Timestamp;

import net.atos.wcs.entity.writeoff.Writeoffs;
import net.atos.wcs.entity.writeoff.WriteoffsHis;

public class WriteoffAmtHis {
	private String id;
	private String caseId;
	private BigDecimal odInterestAmt;
	private BigDecimal undueInterestAmt;
	private BigDecimal odPenaltyAmt;
	private BigDecimal etCharge;
	private BigDecimal odCollFeeAmt;
	private BigDecimal litiFee;
	private BigDecimal parkingFee;
	private BigDecimal otherFee;
	private Long contractId;
	private String operateUserid;
	private String operateFlag;
	private String waiveoffId;
	private Timestamp operateTime;
	
	private Integer overdueDD; // ÓâÆÚÌìÊý
	private String status;
	
	public  WriteoffAmtHis() {
	}
	
	public WriteoffAmtHis(Writeoffs writeoffs,WriteoffsHis writoffsHis, WriteoffAmt writeoffAmt,String operateUserid, String operateFlag, String waiveoffId) {
		this.id = writoffsHis.getId();
		this.caseId = writeoffs.getCaseId();
		this.odInterestAmt = writeoffAmt.getOdInterestAmt();
		this.undueInterestAmt = writeoffAmt.getUndueInterestAmt();
		this.odPenaltyAmt = writeoffAmt.getOdPenaltyAmt();
		this.etCharge = writeoffAmt.getEtCharge();
		this.odCollFeeAmt=writeoffAmt.getOdCollFeeAmt();
		this.litiFee = writeoffAmt.getLitiFee();
		this.otherFee = writeoffAmt.getOtherFee();
		this.parkingFee=writeoffAmt.getParkingFee();
		this.contractId = writeoffs.getContractId();

		this.operateUserid = operateUserid;
		this.operateFlag = operateFlag;
		this.waiveoffId = waiveoffId;
		
		this.operateTime = new Timestamp(System.currentTimeMillis());
	}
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
	public BigDecimal getOdInterestAmt() {
		return odInterestAmt;
	}
	public void setOdInterestAmt(BigDecimal odInterestAmt) {
		this.odInterestAmt = odInterestAmt;
	}
	public BigDecimal getUndueInterestAmt() {
		return undueInterestAmt;
	}
	public void setUndueInterestAmt(BigDecimal undueInterestAmt) {
		this.undueInterestAmt = undueInterestAmt;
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
	public Long getContractId() {
		return contractId;
	}
	public void setContractId(Long contractId) {
		this.contractId = contractId;
	}
	public String getOperateUserid() {
		return operateUserid;
	}
	public void setOperateUserid(String operateUserid) {
		this.operateUserid = operateUserid;
	}
	public String getOperateFlag() {
		return operateFlag;
	}
	public void setOperateFlag(String operateFlag) {
		this.operateFlag = operateFlag;
	}
	public String getWaiveoffId() {
		return waiveoffId;
	}
	public void setWaiveoffId(String waiveoffId) {
		this.waiveoffId = waiveoffId;
	}
	public Timestamp getOperateTime() {
		return operateTime;
	}
	public void setOperateTime(Timestamp operateTime) {
		this.operateTime = operateTime;
	}
	public Integer getOverdueDD() {
		return overdueDD;
	}
	public void setOverdueDD(Integer overdueDD) {
		this.overdueDD = overdueDD;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	
	
}
