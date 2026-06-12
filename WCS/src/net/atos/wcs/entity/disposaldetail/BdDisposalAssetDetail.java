package net.atos.wcs.entity.disposaldetail;

/**
 * BdDisposalAssetDetailId entity. @author MyEclipse Persistence Tools
 */

public class BdDisposalAssetDetail implements java.io.Serializable {

	// Fields

	private String id;
	private String orderSeq;
	private String customerName;
	private String contractId;
	private String vichicleNo;
	private String carType;
	private String assetRegistDate;
	private String repossessedDate;
	private String carPrice;
	private String amountFinanced;
	private String returnClientDate;
	private String estimatePrice;
	private String thirdpartyEstimatedPrice;
	private String estimatingProblem;
	private String quptation1;
	private String quptation2;
	private String quptation3;
	private String receivedAmount;
	private String etDate;
	private String pricipalAmount;
	private String principalOutstanding;
	private String overdueRentals;
	private String interestReceivables;
	private String etPct;
	private String outstandingOverdueInterest;
	private String totalAmount;
	private String sundryCharges;
	private String storageAddress;
	private String repossessionAgency;
	private String handoverPerson;
	private String keyKeeper;
	private String overdueReason;
	private String nextStep;
	private String status;
	private String notes;
	private String remark;

	// Constructors

	/** default constructor */
	public BdDisposalAssetDetail() {
	}

	/** full constructor */
	public BdDisposalAssetDetail(String id, String orderSeq,
			String customerName, String contractId, String vichicleNo,
			String carType, String assetRegistDate, String repossessedDate,
			String carPrice, String amountFinanced, String returnClientDate,
			String estimatePrice, String thirdpartyEstimatedPrice,
			String estimatingProblem, String quptation1, String quptation2,
			String quptation3, String receivedAmount, String etDate,
			String pricipalAmount, String principalOutstanding,
			String overdueRentals, String interestReceivables, String etPct,
			String outstandingOverdueInterest, String totalAmount,
			String sundryCharges, String storageDays,
			String repossessionAgency, String handoverPerson, String keyKeeper,
			String overdueReason, String nextStep, String status, String notes,
			String remark) {
		this.id = id;
		this.orderSeq = orderSeq;
		this.customerName = customerName;
		this.contractId = contractId;
		this.vichicleNo = vichicleNo;
		this.carType = carType;
		this.assetRegistDate = assetRegistDate;
		this.repossessedDate = repossessedDate;
		this.carPrice = carPrice;
		this.amountFinanced = amountFinanced;
		this.returnClientDate = returnClientDate;
		this.estimatePrice = estimatePrice;
		this.thirdpartyEstimatedPrice = thirdpartyEstimatedPrice;
		this.estimatingProblem = estimatingProblem;
		this.quptation1 = quptation1;
		this.quptation2 = quptation2;
		this.quptation3 = quptation3;
		this.receivedAmount = receivedAmount;
		this.etDate = etDate;
		this.pricipalAmount = pricipalAmount;
		this.principalOutstanding = principalOutstanding;
		this.overdueRentals = overdueRentals;
		this.interestReceivables = interestReceivables;
		this.etPct = etPct;
		this.outstandingOverdueInterest = outstandingOverdueInterest;
		this.totalAmount = totalAmount;
		this.sundryCharges = sundryCharges;
		this.storageAddress = storageAddress;
		this.repossessionAgency = repossessionAgency;
		this.handoverPerson = handoverPerson;
		this.keyKeeper = keyKeeper;
		this.overdueReason = overdueReason;
		this.nextStep = nextStep;
		this.status = status;
		this.notes = notes;
		this.remark = remark;
	}

	// Property accessors

	public String getStorageAddress() {
		return storageAddress;
	}

	public void setStorageAddress(String storageAddress) {
		this.storageAddress = storageAddress;
	}

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getOrderSeq() {
		return this.orderSeq;
	}

	public void setOrderSeq(String orderSeq) {
		this.orderSeq = orderSeq;
	}

	public String getCustomerName() {
		return this.customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public String getContractId() {
		return this.contractId;
	}

	public void setContractId(String contractId) {
		this.contractId = contractId;
	}

	public String getVichicleNo() {
		return this.vichicleNo;
	}

	public void setVichicleNo(String vichicleNo) {
		this.vichicleNo = vichicleNo;
	}

	public String getCarType() {
		return this.carType;
	}

	public void setCarType(String carType) {
		this.carType = carType;
	}

	public String getAssetRegistDate() {
		return this.assetRegistDate;
	}

	public void setAssetRegistDate(String assetRegistDate) {
		this.assetRegistDate = assetRegistDate;
	}

	public String getRepossessedDate() {
		return this.repossessedDate;
	}

	public void setRepossessedDate(String repossessedDate) {
		this.repossessedDate = repossessedDate;
	}

	public String getCarPrice() {
		return this.carPrice;
	}

	public void setCarPrice(String carPrice) {
		this.carPrice = carPrice;
	}

	public String getAmountFinanced() {
		return this.amountFinanced;
	}

	public void setAmountFinanced(String amountFinanced) {
		this.amountFinanced = amountFinanced;
	}

	public String getReturnClientDate() {
		return this.returnClientDate;
	}

	public void setReturnClientDate(String returnClientDate) {
		this.returnClientDate = returnClientDate;
	}

	public String getEstimatePrice() {
		return this.estimatePrice;
	}

	public void setEstimatePrice(String estimatePrice) {
		this.estimatePrice = estimatePrice;
	}

	public String getThirdpartyEstimatedPrice() {
		return this.thirdpartyEstimatedPrice;
	}

	public void setThirdpartyEstimatedPrice(String thirdpartyEstimatedPrice) {
		this.thirdpartyEstimatedPrice = thirdpartyEstimatedPrice;
	}

	public String getEstimatingProblem() {
		return this.estimatingProblem;
	}

	public void setEstimatingProblem(String estimatingProblem) {
		this.estimatingProblem = estimatingProblem;
	}

	public String getQuptation1() {
		return this.quptation1;
	}

	public void setQuptation1(String quptation1) {
		this.quptation1 = quptation1;
	}

	public String getQuptation2() {
		return this.quptation2;
	}

	public void setQuptation2(String quptation2) {
		this.quptation2 = quptation2;
	}

	public String getQuptation3() {
		return this.quptation3;
	}

	public void setQuptation3(String quptation3) {
		this.quptation3 = quptation3;
	}

	public String getReceivedAmount() {
		return this.receivedAmount;
	}

	public void setReceivedAmount(String receivedAmount) {
		this.receivedAmount = receivedAmount;
	}

	public String getEtDate() {
		return this.etDate;
	}

	public void setEtDate(String etDate) {
		this.etDate = etDate;
	}

	public String getPricipalAmount() {
		return this.pricipalAmount;
	}

	public void setPricipalAmount(String pricipalAmount) {
		this.pricipalAmount = pricipalAmount;
	}

	public String getPrincipalOutstanding() {
		return this.principalOutstanding;
	}

	public void setPrincipalOutstanding(String principalOutstanding) {
		this.principalOutstanding = principalOutstanding;
	}

	public String getOverdueRentals() {
		return this.overdueRentals;
	}

	public void setOverdueRentals(String overdueRentals) {
		this.overdueRentals = overdueRentals;
	}

	public String getInterestReceivables() {
		return this.interestReceivables;
	}

	public void setInterestReceivables(String interestReceivables) {
		this.interestReceivables = interestReceivables;
	}

	public String getEtPct() {
		return this.etPct;
	}

	public void setEtPct(String etPct) {
		this.etPct = etPct;
	}

	public String getOutstandingOverdueInterest() {
		return this.outstandingOverdueInterest;
	}

	public void setOutstandingOverdueInterest(String outstandingOverdueInterest) {
		this.outstandingOverdueInterest = outstandingOverdueInterest;
	}

	public String getTotalAmount() {
		return this.totalAmount;
	}

	public void setTotalAmount(String totalAmount) {
		this.totalAmount = totalAmount;
	}

	public String getSundryCharges() {
		return this.sundryCharges;
	}

	public void setSundryCharges(String sundryCharges) {
		this.sundryCharges = sundryCharges;
	}


	

	public String getRepossessionAgency() {
		return this.repossessionAgency;
	}

	public void setRepossessionAgency(String repossessionAgency) {
		this.repossessionAgency = repossessionAgency;
	}

	public String getHandoverPerson() {
		return this.handoverPerson;
	}

	public void setHandoverPerson(String handoverPerson) {
		this.handoverPerson = handoverPerson;
	}

	public String getKeyKeeper() {
		return this.keyKeeper;
	}

	public void setKeyKeeper(String keyKeeper) {
		this.keyKeeper = keyKeeper;
	}

	public String getOverdueReason() {
		return this.overdueReason;
	}

	public void setOverdueReason(String overdueReason) {
		this.overdueReason = overdueReason;
	}

	public String getNextStep() {
		return this.nextStep;
	}

	public void setNextStep(String nextStep) {
		this.nextStep = nextStep;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getNotes() {
		return this.notes;
	}

	public void setNotes(String notes) {
		this.notes = notes;
	}

	public String getRemark() {
		return this.remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	
}