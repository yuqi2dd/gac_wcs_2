package net.atos.wcs.entity.repossessionprocess;

import java.util.Date;

/**
 * RepossProcess entity. @author MyEclipse Persistence Tools
 */

public class RepossProcess implements java.io.Serializable {

	// Fields

	private String id;
	private String caseId;
	private String collectionPart;
	private Double clinchPrice;
	private Integer sellvehicledays;
	private Integer daysFromStandardsell;
	private String carHandleMode;
	private Date carPutTime;
	private String buyerName;
	private String buyerPhone;
	private String buyerWorkUnit;
	private String buyerId;
	private String signContract;
	private String dischargeMode;
	private Double sellDebtAgio;
	private Double reduceFees;
	private Double reduceInt;
	private Double writeOffInt;
	private Double writeOffBalance;
	private String debtExpect;
	private String violateRegulationInfo;
	private String userId;
	private Date carSellTime;
	private String collectionPartInfo;//收车方信息
	private String contractNo;
	private Double estimateValue;//评估价
	
	// Constructors

	/** default constructor */
	public RepossProcess() {
	}

	/** minimal constructor */
	public RepossProcess(String caseId) {
		this.caseId = caseId;
	}

	/** full constructor */
	public RepossProcess(String caseId, String collectionPart,
			Double clinchPrice, Integer sellvehicledays,
			Integer daysFromStandardsell, String carHandleMode,
			Date carPutTime, String buyerName, String buyerPhone,
			String buyerWorkUnit, String buyerId, String signContract,
			String dischargeMode, Double sellDebtAgio, Double reduceFees,
			Double reduceInt, Double writeOffInt, Double writeOffBalance,
			String debtExpect, String violateRegulationInfo) {
		this.caseId = caseId;
		this.collectionPart = collectionPart;
		this.clinchPrice = clinchPrice;
		this.sellvehicledays = sellvehicledays;
		this.daysFromStandardsell = daysFromStandardsell;
		this.carHandleMode = carHandleMode;
		this.carPutTime = carPutTime;
		this.buyerName = buyerName;
		this.buyerPhone = buyerPhone;
		this.buyerWorkUnit = buyerWorkUnit;
		this.buyerId = buyerId;
		this.signContract = signContract;
		this.dischargeMode = dischargeMode;
		this.sellDebtAgio = sellDebtAgio;
		this.reduceFees = reduceFees;
		this.reduceInt = reduceInt;
		this.writeOffInt = writeOffInt;
		this.writeOffBalance = writeOffBalance;
		this.debtExpect = debtExpect;
		this.violateRegulationInfo = violateRegulationInfo;
	}

	// Property accessors

	public String getCaseId() {
		return this.caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public String getCollectionPart() {
		return this.collectionPart;
	}

	public void setCollectionPart(String collectionPart) {
		this.collectionPart = collectionPart;
	}

	public Double getClinchPrice() {
		return this.clinchPrice;
	}

	public void setClinchPrice(Double clinchPrice) {
		this.clinchPrice = clinchPrice;
	}

	public Integer getSellvehicledays() {
		return this.sellvehicledays;
	}

	public void setSellvehicledays(Integer sellvehicledays) {
		this.sellvehicledays = sellvehicledays;
	}

	public Integer getDaysFromStandardsell() {
		return this.daysFromStandardsell;
	}

	public void setDaysFromStandardsell(Integer daysFromStandardsell) {
		this.daysFromStandardsell = daysFromStandardsell;
	}

	public String getCarHandleMode() {
		return this.carHandleMode;
	}

	public void setCarHandleMode(String carHandleMode) {
		this.carHandleMode = carHandleMode;
	}

	public Date getCarPutTime() {
		return this.carPutTime;
	}

	public void setCarPutTime(Date carPutTime) {
		this.carPutTime = carPutTime;
	}

	public String getBuyerName() {
		return this.buyerName;
	}

	public void setBuyerName(String buyerName) {
		this.buyerName = buyerName;
	}

	public String getBuyerPhone() {
		return this.buyerPhone;
	}

	public void setBuyerPhone(String buyerPhone) {
		this.buyerPhone = buyerPhone;
	}

	public String getBuyerWorkUnit() {
		return this.buyerWorkUnit;
	}

	public void setBuyerWorkUnit(String buyerWorkUnit) {
		this.buyerWorkUnit = buyerWorkUnit;
	}

	public String getBuyerId() {
		return this.buyerId;
	}

	public void setBuyerId(String buyerId) {
		this.buyerId = buyerId;
	}

	public String getSignContract() {
		return this.signContract;
	}

	public void setSignContract(String signContract) {
		this.signContract = signContract;
	}

	public String getDischargeMode() {
		return this.dischargeMode;
	}

	public void setDischargeMode(String dischargeMode) {
		this.dischargeMode = dischargeMode;
	}

	public Double getSellDebtAgio() {
		return this.sellDebtAgio;
	}

	public void setSellDebtAgio(Double sellDebtAgio) {
		this.sellDebtAgio = sellDebtAgio;
	}

	public Double getReduceFees() {
		return this.reduceFees;
	}

	public void setReduceFees(Double reduceFees) {
		this.reduceFees = reduceFees;
	}

	public Double getReduceInt() {
		return this.reduceInt;
	}

	public void setReduceInt(Double reduceInt) {
		this.reduceInt = reduceInt;
	}

	public Double getWriteOffInt() {
		return this.writeOffInt;
	}

	public void setWriteOffInt(Double writeOffInt) {
		this.writeOffInt = writeOffInt;
	}

	public Double getWriteOffBalance() {
		return this.writeOffBalance;
	}

	public void setWriteOffBalance(Double writeOffBalance) {
		this.writeOffBalance = writeOffBalance;
	}

	public String getDebtExpect() {
		return this.debtExpect;
	}

	public void setDebtExpect(String debtExpect) {
		this.debtExpect = debtExpect;
	}

	public String getViolateRegulationInfo() {
		return this.violateRegulationInfo;
	}

	public void setViolateRegulationInfo(String violateRegulationInfo) {
		this.violateRegulationInfo = violateRegulationInfo;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public Date getCarSellTime() {
		return carSellTime;
	}

	public void setCarSellTime(Date carSellTime) {
		this.carSellTime = carSellTime;
	}

	public String getCollectionPartInfo() {
		return collectionPartInfo;
	}

	public void setCollectionPartInfo(String collectionPartInfo2) {
		this.collectionPartInfo = collectionPartInfo2;
	}
	
	public String getContractNo() {
		return contractNo;
	}

	public void setContractNo(String contractNo) {
		this.contractNo = contractNo;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public Double getEstimateValue() {
		return estimateValue;
	}

	public void setEstimateValue(Double estimateValue) {
		this.estimateValue = estimateValue;
	}
	
	

}