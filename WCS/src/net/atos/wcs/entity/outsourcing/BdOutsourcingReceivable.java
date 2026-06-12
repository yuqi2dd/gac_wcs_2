package net.atos.wcs.entity.outsourcing;

/**
 * BdOutsourcingReceivableId entity. @author MyEclipse Persistence Tools
 */

public class BdOutsourcingReceivable implements java.io.Serializable {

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
	private String isSend;
	private String sevenDayReportDate;
	private String sevenDayReportComment;
	private String thirtyDayReportDate;
	private String thirtyDayReportComment;
	private String fourtyfiveDayReportDate;
	private String fourtyfiveDayReportComment;
	private String fourtyfiveDayAfterComment;
	private String dueDte;
	private String amountCollected;
	private String paymentCollectedDate;
	private String howTimeCollectMoney;
	private String commissionRate;
	private String commissionPaid;
	private String finalOutcome;
	private String followStatus;
	private String followName;

	// Constructors

	public BdOutsourcingReceivable(String id, String outsourcingDate,
			String contractNumber, String customerName, String outsourcingType,
			String outsourcingAmount, String ocaName, String occupation,
			String overdueDays, String whichHand,
			String vehicleIdentificationNumber,
			String carColorOrContractNumber, String terDate, String isSend,
			String sevenDayReportDate, String sevenDayReportComment,
			String thirtyDayReportDate, String thirtyDayReportComment,
			String fourtyfiveDayReportDate, String fourtyfiveDayReportComment,
			String fourtyfiveDayAfterComment, String dueDte,
			String amountCollected, String paymentCollectedDate,
			String howTimeCollectMoney, String commissionRate,
			String commissionPaid, String finalOutcome, String followStatus,
			String followName) {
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
		this.isSend = isSend;
		this.sevenDayReportDate = sevenDayReportDate;
		this.sevenDayReportComment = sevenDayReportComment;
		this.thirtyDayReportDate = thirtyDayReportDate;
		this.thirtyDayReportComment = thirtyDayReportComment;
		this.fourtyfiveDayReportDate = fourtyfiveDayReportDate;
		this.fourtyfiveDayReportComment = fourtyfiveDayReportComment;
		this.fourtyfiveDayAfterComment = fourtyfiveDayAfterComment;
		this.dueDte = dueDte;
		this.amountCollected = amountCollected;
		this.paymentCollectedDate = paymentCollectedDate;
		this.howTimeCollectMoney = howTimeCollectMoney;
		this.commissionRate = commissionRate;
		this.commissionPaid = commissionPaid;
		this.finalOutcome = finalOutcome;
		this.followStatus = followStatus;
		this.followName = followName;
	}

	/** default constructor */
	public BdOutsourcingReceivable() {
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

	public String getIsSend() {
		return this.isSend;
	}

	public void setIsSend(String isSend) {
		this.isSend = isSend;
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

	public String getDueDte() {
		return this.dueDte;
	}

	public void setDueDte(String dueDte) {
		this.dueDte = dueDte;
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

	public String getFinalOutcome() {
		return this.finalOutcome;
	}

	public void setFinalOutcome(String finalOutcome) {
		this.finalOutcome = finalOutcome;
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

	public boolean equals(Object other) {
		if ((this == other))
			return true;
		if ((other == null))
			return false;
		if (!(other instanceof BdOutsourcingReceivable))
			return false;
		BdOutsourcingReceivable castOther = (BdOutsourcingReceivable) other;

		return ((this.getOutsourcingDate() == castOther.getOutsourcingDate()) || (this
				.getOutsourcingDate() != null
				&& castOther.getOutsourcingDate() != null && this
				.getOutsourcingDate().equals(castOther.getOutsourcingDate())))
				&& ((this.getContractNumber() == castOther.getContractNumber()) || (this
						.getContractNumber() != null
						&& castOther.getContractNumber() != null && this
						.getContractNumber().equals(
								castOther.getContractNumber())))
				&& ((this.getCustomerName() == castOther.getCustomerName()) || (this
						.getCustomerName() != null
						&& castOther.getCustomerName() != null && this
						.getCustomerName().equals(castOther.getCustomerName())))
				&& ((this.getOutsourcingType() == castOther
						.getOutsourcingType()) || (this.getOutsourcingType() != null
						&& castOther.getOutsourcingType() != null && this
						.getOutsourcingType().equals(
								castOther.getOutsourcingType())))
				&& ((this.getOutsourcingAmount() == castOther
						.getOutsourcingAmount()) || (this
						.getOutsourcingAmount() != null
						&& castOther.getOutsourcingAmount() != null && this
						.getOutsourcingAmount().equals(
								castOther.getOutsourcingAmount())))
				&& ((this.getOcaName() == castOther.getOcaName()) || (this
						.getOcaName() != null && castOther.getOcaName() != null && this
						.getOcaName().equals(castOther.getOcaName())))
				&& ((this.getOccupation() == castOther.getOccupation()) || (this
						.getOccupation() != null
						&& castOther.getOccupation() != null && this
						.getOccupation().equals(castOther.getOccupation())))
				&& ((this.getOverdueDays() == castOther.getOverdueDays()) || (this
						.getOverdueDays() != null
						&& castOther.getOverdueDays() != null && this
						.getOverdueDays().equals(castOther.getOverdueDays())))
				&& ((this.getWhichHand() == castOther.getWhichHand()) || (this
						.getWhichHand() != null
						&& castOther.getWhichHand() != null && this
						.getWhichHand().equals(castOther.getWhichHand())))
				&& ((this.getVehicleIdentificationNumber() == castOther
						.getVehicleIdentificationNumber()) || (this
						.getVehicleIdentificationNumber() != null
						&& castOther.getVehicleIdentificationNumber() != null && this
						.getVehicleIdentificationNumber().equals(
								castOther.getVehicleIdentificationNumber())))
				&& ((this.getCarColorOrContractNumber() == castOther
						.getCarColorOrContractNumber()) || (this
						.getCarColorOrContractNumber() != null
						&& castOther.getCarColorOrContractNumber() != null && this
						.getCarColorOrContractNumber().equals(
								castOther.getCarColorOrContractNumber())))
				&& ((this.getTerDate() == castOther.getTerDate()) || (this
						.getTerDate() != null && castOther.getTerDate() != null && this
						.getTerDate().equals(castOther.getTerDate())))
				&& ((this.getIsSend() == castOther.getIsSend()) || (this
						.getIsSend() != null && castOther.getIsSend() != null && this
						.getIsSend().equals(castOther.getIsSend())))
				&& ((this.getSevenDayReportDate() == castOther
						.getSevenDayReportDate()) || (this
						.getSevenDayReportDate() != null
						&& castOther.getSevenDayReportDate() != null && this
						.getSevenDayReportDate().equals(
								castOther.getSevenDayReportDate())))
				&& ((this.getSevenDayReportComment() == castOther
						.getSevenDayReportComment()) || (this
						.getSevenDayReportComment() != null
						&& castOther.getSevenDayReportComment() != null && this
						.getSevenDayReportComment().equals(
								castOther.getSevenDayReportComment())))
				&& ((this.getThirtyDayReportDate() == castOther
						.getThirtyDayReportDate()) || (this
						.getThirtyDayReportDate() != null
						&& castOther.getThirtyDayReportDate() != null && this
						.getThirtyDayReportDate().equals(
								castOther.getThirtyDayReportDate())))
				&& ((this.getThirtyDayReportComment() == castOther
						.getThirtyDayReportComment()) || (this
						.getThirtyDayReportComment() != null
						&& castOther.getThirtyDayReportComment() != null && this
						.getThirtyDayReportComment().equals(
								castOther.getThirtyDayReportComment())))
				&& ((this.getFourtyfiveDayReportDate() == castOther
						.getFourtyfiveDayReportDate()) || (this
						.getFourtyfiveDayReportDate() != null
						&& castOther.getFourtyfiveDayReportDate() != null && this
						.getFourtyfiveDayReportDate().equals(
								castOther.getFourtyfiveDayReportDate())))
				&& ((this.getFourtyfiveDayAfterComment() == castOther
						.getFourtyfiveDayAfterComment()) || (this
						.getFourtyfiveDayAfterComment() != null
						&& castOther.getFourtyfiveDayAfterComment() != null && this
						.getFourtyfiveDayAfterComment().equals(
								castOther.getFourtyfiveDayAfterComment())))
				&& ((this.getFourtyfiveDayReportComment() == castOther
						.getFourtyfiveDayReportComment()) || (this
						.getFourtyfiveDayReportComment() != null
						&& castOther.getFourtyfiveDayReportComment() != null && this
						.getFourtyfiveDayReportComment().equals(
								castOther.getFourtyfiveDayReportComment())))
				&& ((this.getDueDte() == castOther.getDueDte()) || (this
						.getDueDte() != null && castOther.getDueDte() != null && this
						.getDueDte().equals(castOther.getDueDte())))
				&& ((this.getAmountCollected() == castOther
						.getAmountCollected()) || (this.getAmountCollected() != null
						&& castOther.getAmountCollected() != null && this
						.getAmountCollected().equals(
								castOther.getAmountCollected())))
				&& ((this.getPaymentCollectedDate() == castOther
						.getPaymentCollectedDate()) || (this
						.getPaymentCollectedDate() != null
						&& castOther.getPaymentCollectedDate() != null && this
						.getPaymentCollectedDate().equals(
								castOther.getPaymentCollectedDate())))
				&& ((this.getHowTimeCollectMoney() == castOther
						.getHowTimeCollectMoney()) || (this
						.getHowTimeCollectMoney() != null
						&& castOther.getHowTimeCollectMoney() != null && this
						.getHowTimeCollectMoney().equals(
								castOther.getHowTimeCollectMoney())))
				&& ((this.getCommissionRate() == castOther.getCommissionRate()) || (this
						.getCommissionRate() != null
						&& castOther.getCommissionRate() != null && this
						.getCommissionRate().equals(
								castOther.getCommissionRate())))
				&& ((this.getCommissionPaid() == castOther.getCommissionPaid()) || (this
						.getCommissionPaid() != null
						&& castOther.getCommissionPaid() != null && this
						.getCommissionPaid().equals(
								castOther.getCommissionPaid())))
				&& ((this.getFinalOutcome() == castOther.getFinalOutcome()) || (this
						.getFinalOutcome() != null
						&& castOther.getFinalOutcome() != null && this
						.getFinalOutcome().equals(castOther.getFinalOutcome())))
				&& ((this.getFollowStatus() == castOther.getFollowStatus()) || (this
						.getFollowStatus() != null
						&& castOther.getFollowStatus() != null && this
						.getFollowStatus().equals(castOther.getFollowStatus())))
				&& ((this.getFollowName() == castOther.getFollowName()) || (this
						.getFollowName() != null
						&& castOther.getFollowName() != null && this
						.getFollowName().equals(castOther.getFollowName())));
	}

	public int hashCode() {
		int result = 17;

		result = 37
				* result
				+ (getOutsourcingDate() == null ? 0 : this.getOutsourcingDate()
						.hashCode());
		result = 37
				* result
				+ (getContractNumber() == null ? 0 : this.getContractNumber()
						.hashCode());
		result = 37
				* result
				+ (getCustomerName() == null ? 0 : this.getCustomerName()
						.hashCode());
		result = 37
				* result
				+ (getOutsourcingType() == null ? 0 : this.getOutsourcingType()
						.hashCode());
		result = 37
				* result
				+ (getOutsourcingAmount() == null ? 0 : this
						.getOutsourcingAmount().hashCode());
		result = 37 * result
				+ (getOcaName() == null ? 0 : this.getOcaName().hashCode());
		result = 37
				* result
				+ (getOccupation() == null ? 0 : this.getOccupation()
						.hashCode());
		result = 37
				* result
				+ (getOverdueDays() == null ? 0 : this.getOverdueDays()
						.hashCode());
		result = 37 * result
				+ (getWhichHand() == null ? 0 : this.getWhichHand().hashCode());
		result = 37
				* result
				+ (getVehicleIdentificationNumber() == null ? 0 : this
						.getVehicleIdentificationNumber().hashCode());
		result = 37
				* result
				+ (getCarColorOrContractNumber() == null ? 0 : this
						.getCarColorOrContractNumber().hashCode());
		result = 37 * result
				+ (getTerDate() == null ? 0 : this.getTerDate().hashCode());
		result = 37 * result
				+ (getIsSend() == null ? 0 : this.getIsSend().hashCode());
		result = 37
				* result
				+ (getSevenDayReportDate() == null ? 0 : this
						.getSevenDayReportDate().hashCode());
		result = 37
				* result
				+ (getSevenDayReportComment() == null ? 0 : this
						.getSevenDayReportComment().hashCode());
		result = 37
				* result
				+ (getThirtyDayReportDate() == null ? 0 : this
						.getThirtyDayReportDate().hashCode());
		result = 37
				* result
				+ (getThirtyDayReportComment() == null ? 0 : this
						.getThirtyDayReportComment().hashCode());
		result = 37
				* result
				+ (getFourtyfiveDayReportDate() == null ? 0 : this
						.getFourtyfiveDayReportDate().hashCode());
		result = 37
				* result
				+ (getFourtyfiveDayReportComment() == null ? 0 : this
						.getFourtyfiveDayReportComment().hashCode());
		result = 37
				* result
				+ (getFourtyfiveDayAfterComment() == null ? 0 : this
				.getFourtyfiveDayAfterComment().hashCode());
		result = 37 * result
				+ (getDueDte() == null ? 0 : this.getDueDte().hashCode());
		result = 37
				* result
				+ (getAmountCollected() == null ? 0 : this.getAmountCollected()
						.hashCode());
		result = 37
				* result
				+ (getPaymentCollectedDate() == null ? 0 : this
						.getPaymentCollectedDate().hashCode());
		result = 37
				* result
				+ (getHowTimeCollectMoney() == null ? 0 : this
						.getHowTimeCollectMoney().hashCode());
		result = 37
				* result
				+ (getCommissionRate() == null ? 0 : this.getCommissionRate()
						.hashCode());
		result = 37
				* result
				+ (getCommissionPaid() == null ? 0 : this.getCommissionPaid()
						.hashCode());
		result = 37
				* result
				+ (getFinalOutcome() == null ? 0 : this.getFinalOutcome()
						.hashCode());
		result = 37
				* result
				+ (getFollowStatus() == null ? 0 : this.getFollowStatus()
						.hashCode());
		result = 37
				* result
				+ (getFollowName() == null ? 0 : this.getFollowName()
						.hashCode());
		return result;
	}

}