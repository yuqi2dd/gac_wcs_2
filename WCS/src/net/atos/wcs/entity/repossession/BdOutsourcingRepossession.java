package net.atos.wcs.entity.repossession;

/**
 * BdOutsourcingReceivableId entity. @author MyEclipse Persistence Tools
 */

public class BdOutsourcingRepossession implements java.io.Serializable {

	// Fields
	private String id;
	private String outsourcingDate;
	private String contractNumber;
	private String customerName;
	private String outsourcingType;
	private String outsourcingAmount;
	private String ocaName;
	private String occupation;
	private String overdueDays;
	private String whichHand;
	private String vehicleIdentificationNumber;
	private String carColorOrContractNumber;
	private String terDate;
	private String repossessionDate;
	private String sevenDayReportDate;
	private String sevenDayReportComment;
	private String thirtyDayReportDate;
	private String thirtyDayReportComment;
	private String fourtyfiveDayReportDate;
	private String fourtyfiveDayReportComment;
	private String fourtyfiveDayAfterComment;
	private String amountCollected;
	private String paymentCollectedDate;
	private String howTimeCollectMoney;
	private String commissionRate;
	private String commissionPaid;
	private String followStatus;
	private String followName;
	private String payDate;
	private String repossessionTime;
	private String storageAddress;
	private String handOverContact;
	private String contactName;
	private String key;
	private String remark;

	// Constructors

	
	public BdOutsourcingRepossession(String id, String outsourcingDate,
			String contractNumber, String customerName, String outsourcingType,
			String outsourcingAmount, String ocaName, String occupation,
			String overdueDays, String whichHand,
			String vehicleIdentificationNumber,
			String carColorOrContractNumber, String terDate,
			String repossessionDate, String sevenDayReportDate,
			String sevenDayReportComment, String thirtyDayReportDate,
			String thirtyDayReportComment, String fourtyfiveDayReportDate,
			String fourtyfiveDayReportComment,
			String fourtyfiveDayAfterComment, String amountCollected,
			String paymentCollectedDate, String howTimeCollectMoney,
			String commissionRate, String commissionPaid, String followStatus,
			String followName, String payDate, String repossessionTime,
			String storageAddress, String handOverContact, String contactName,
			String key, String remark) {
		super();
		this.id = id;
		this.outsourcingDate = outsourcingDate;
		this.contractNumber = contractNumber;
		this.customerName = customerName;
		this.outsourcingType = outsourcingType;
		this.outsourcingAmount = outsourcingAmount;
		this.ocaName = ocaName;
		this.occupation = occupation;
		this.overdueDays = overdueDays;
		this.whichHand = whichHand;
		this.vehicleIdentificationNumber = vehicleIdentificationNumber;
		this.carColorOrContractNumber = carColorOrContractNumber;
		this.terDate = terDate;
		this.repossessionDate = repossessionDate;
		this.sevenDayReportDate = sevenDayReportDate;
		this.sevenDayReportComment = sevenDayReportComment;
		this.thirtyDayReportDate = thirtyDayReportDate;
		this.thirtyDayReportComment = thirtyDayReportComment;
		this.fourtyfiveDayReportDate = fourtyfiveDayReportDate;
		this.fourtyfiveDayReportComment = fourtyfiveDayReportComment;
		this.fourtyfiveDayAfterComment = fourtyfiveDayAfterComment;
		this.amountCollected = amountCollected;
		this.paymentCollectedDate = paymentCollectedDate;
		this.howTimeCollectMoney = howTimeCollectMoney;
		this.commissionRate = commissionRate;
		this.commissionPaid = commissionPaid;
		this.followStatus = followStatus;
		this.followName = followName;
		this.payDate = payDate;
		this.repossessionTime = repossessionTime;
		this.storageAddress = storageAddress;
		this.handOverContact = handOverContact;
		this.contactName = contactName;
		this.key = key;
		this.remark = remark;
	}

	/** default constructor */
	public BdOutsourcingRepossession() {
	}

	/** full constructor */
	

	// Property accessors
	
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getOutsourcingDate() {
		return this.outsourcingDate;
	}

	
	public void setOutsourcingDate(String outsourcingDate) {
		this.outsourcingDate = outsourcingDate;
	}

	public String getContractNumber() {
		return this.contractNumber;
	}

	public void setContractNumber(String contractNumber) {
		this.contractNumber = contractNumber;
	}

	public String getCustomerName() {
		return this.customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public String getOutsourcingType() {
		return this.outsourcingType;
	}

	public void setOutsourcingType(String outsourcingType) {
		this.outsourcingType = outsourcingType;
	}

	public String getOutsourcingAmount() {
		return this.outsourcingAmount;
	}

	public void setOutsourcingAmount(String outsourcingAmount) {
		this.outsourcingAmount = outsourcingAmount;
	}

	public String getOcaName() {
		return this.ocaName;
	}

	public void setOcaName(String ocaName) {
		this.ocaName = ocaName;
	}

	public String getOccupation() {
		return this.occupation;
	}

	public void setOccupation(String occupation) {
		this.occupation = occupation;
	}

	public String getOverdueDays() {
		return this.overdueDays;
	}

	public void setOverdueDays(String overdueDays) {
		this.overdueDays = overdueDays;
	}

	public String getWhichHand() {
		return this.whichHand;
	}

	public void setWhichHand(String whichHand) {
		this.whichHand = whichHand;
	}

	public String getVehicleIdentificationNumber() {
		return this.vehicleIdentificationNumber;
	}

	public void setVehicleIdentificationNumber(
			String vehicleIdentificationNumber) {
		this.vehicleIdentificationNumber = vehicleIdentificationNumber;
	}

	public String getCarColorOrContractNumber() {
		return this.carColorOrContractNumber;
	}

	public void setCarColorOrContractNumber(String carColorOrContractNumber) {
		this.carColorOrContractNumber = carColorOrContractNumber;
	}

	public String getTerDate() {
		return this.terDate;
	}

	public void setTerDate(String terDate) {
		this.terDate = terDate;
	}

	

	public String getSevenDayReportDate() {
		return this.sevenDayReportDate;
	}

	public void setSevenDayReportDate(String sevenDayReportDate) {
		this.sevenDayReportDate = sevenDayReportDate;
	}

	public String getSevenDayReportComment() {
		return this.sevenDayReportComment;
	}

	public void setSevenDayReportComment(String sevenDayReportComment) {
		this.sevenDayReportComment = sevenDayReportComment;
	}

	public String getThirtyDayReportDate() {
		return this.thirtyDayReportDate;
	}

	public void setThirtyDayReportDate(String thirtyDayReportDate) {
		this.thirtyDayReportDate = thirtyDayReportDate;
	}

	public String getThirtyDayReportComment() {
		return this.thirtyDayReportComment;
	}

	public void setThirtyDayReportComment(String thirtyDayReportComment) {
		this.thirtyDayReportComment = thirtyDayReportComment;
	}

	public String getFourtyfiveDayReportDate() {
		return this.fourtyfiveDayReportDate;
	}

	public void setFourtyfiveDayReportDate(String fourtyfiveDayReportDate) {
		this.fourtyfiveDayReportDate = fourtyfiveDayReportDate;
	}

	public String getFourtyfiveDayReportComment() {
		return this.fourtyfiveDayReportComment;
	}

	public void setFourtyfiveDayReportComment(String fourtyfiveDayReportComment) {
		this.fourtyfiveDayReportComment = fourtyfiveDayReportComment;
	}

	public String getAmountCollected() {
		return this.amountCollected;
	}

	public void setAmountCollected(String amountCollected) {
		this.amountCollected = amountCollected;
	}

	public String getPaymentCollectedDate() {
		return this.paymentCollectedDate;
	}

	public void setPaymentCollectedDate(String paymentCollectedDate) {
		this.paymentCollectedDate = paymentCollectedDate;
	}

	public String getHowTimeCollectMoney() {
		return this.howTimeCollectMoney;
	}

	public void setHowTimeCollectMoney(String howTimeCollectMoney) {
		this.howTimeCollectMoney = howTimeCollectMoney;
	}

	public String getCommissionRate() {
		return this.commissionRate;
	}

	public void setCommissionRate(String commissionRate) {
		this.commissionRate = commissionRate;
	}

	public String getCommissionPaid() {
		return this.commissionPaid;
	}

	public void setCommissionPaid(String commissionPaid) {
		this.commissionPaid = commissionPaid;
	}


	public String getFollowStatus() {
		return this.followStatus;
	}

	public void setFollowStatus(String followStatus) {
		this.followStatus = followStatus;
	}

	public String getFollowName() {
		return this.followName;
	}

	public void setFollowName(String followName) {
		this.followName = followName;
	}

	
	public String getFourtyfiveDayAfterComment() {
		return fourtyfiveDayAfterComment;
	}

	public void setFourtyfiveDayAfterComment(String fourtyfiveDayAfterComment) {
		this.fourtyfiveDayAfterComment = fourtyfiveDayAfterComment;
	}

	public String getRepossessionDate() {
		return repossessionDate;
	}

	public void setRepossessionDate(String repossessionDate) {
		this.repossessionDate = repossessionDate;
	}

	public String getPayDate() {
		return payDate;
	}

	public void setPayDate(String payDate) {
		this.payDate = payDate;
	}

	public String getRepossessionTime() {
		return repossessionTime;
	}

	public void setRepossessionTime(String repossessionTime) {
		this.repossessionTime = repossessionTime;
	}

	public String getStorageAddress() {
		return storageAddress;
	}

	public void setStorageAddress(String storageAddress) {
		this.storageAddress = storageAddress;
	}

	public String getHandOverContact() {
		return handOverContact;
	}

	public void setHandOverContact(String handOverContact) {
		this.handOverContact = handOverContact;
	}

	public String getContactName() {
		return contactName;
	}

	public void setContactName(String contactName) {
		this.contactName = contactName;
	}

	public String getKey() {
		return key;
	}

	public void setKey(String key) {
		this.key = key;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	

}