package net.atos.wcs.entity.disposal;

/**
 * BdDisposalAssetTypeId entity. @author MyEclipse Persistence Tools
 */

public class BdDisposalAssetType implements java.io.Serializable {

	// Fields

	private String id;
	private String orderSeq;
	private String customerName;
	private String contractId;
	private String vichicleNo;
	private String carType;
	private String assetRegistDate;
	private String repossessedDate;
	private String currentStatus;
	private String executeInfo;
	private String salesProgress;
	private String expectedCompleted;
	private String followInfo;

	// Constructors

	/** default constructor */
	public BdDisposalAssetType() {
	}

	/** full constructor */
	public BdDisposalAssetType(String id, String orderSeq,
			String customerName, String contractId, String vichicleNo,
			String carType, String assetRegistDate, String repossessedDate,
			String currentStatus, String executeInfo, String salesProgress,
			String expectedCompleted, String followInfo) {
		this.id = id;
		this.orderSeq = orderSeq;
		this.customerName = customerName;
		this.contractId = contractId;
		this.vichicleNo = vichicleNo;
		this.carType = carType;
		this.assetRegistDate = assetRegistDate;
		this.repossessedDate = repossessedDate;
		this.currentStatus = currentStatus;
		this.executeInfo = executeInfo;
		this.salesProgress = salesProgress;
		this.expectedCompleted = expectedCompleted;
		this.followInfo = followInfo;
	}

	// Property accessors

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

	public String getCurrentStatus() {
		return this.currentStatus;
	}

	public void setCurrentStatus(String currentStatus) {
		this.currentStatus = currentStatus;
	}

	public String getExecuteInfo() {
		return this.executeInfo;
	}

	public void setExecuteInfo(String executeInfo) {
		this.executeInfo = executeInfo;
	}

	public String getSalesProgress() {
		return this.salesProgress;
	}

	public void setSalesProgress(String salesProgress) {
		this.salesProgress = salesProgress;
	}

	public String getExpectedCompleted() {
		return this.expectedCompleted;
	}

	public void setExpectedCompleted(String expectedCompleted) {
		this.expectedCompleted = expectedCompleted;
	}

	public String getFollowInfo() {
		return this.followInfo;
	}

	public void setFollowInfo(String followInfo) {
		this.followInfo = followInfo;
	}

	public boolean equals(Object other) {
		if ((this == other))
			return true;
		if ((other == null))
			return false;
		if (!(other instanceof BdDisposalAssetType))
			return false;
		BdDisposalAssetType castOther = (BdDisposalAssetType) other;

		return ((this.getId() == castOther.getId()) || (this.getId() != null
				&& castOther.getId() != null && this.getId().equals(
				castOther.getId())))
				&& ((this.getOrderSeq() == castOther.getOrderSeq()) || (this
						.getOrderSeq() != null
						&& castOther.getOrderSeq() != null && this
						.getOrderSeq().equals(castOther.getOrderSeq())))
				&& ((this.getCustomerName() == castOther.getCustomerName()) || (this
						.getCustomerName() != null
						&& castOther.getCustomerName() != null && this
						.getCustomerName().equals(castOther.getCustomerName())))
				&& ((this.getContractId() == castOther.getContractId()) || (this
						.getContractId() != null
						&& castOther.getContractId() != null && this
						.getContractId().equals(castOther.getContractId())))
				&& ((this.getVichicleNo() == castOther.getVichicleNo()) || (this
						.getVichicleNo() != null
						&& castOther.getVichicleNo() != null && this
						.getVichicleNo().equals(castOther.getVichicleNo())))
				&& ((this.getCarType() == castOther.getCarType()) || (this
						.getCarType() != null && castOther.getCarType() != null && this
						.getCarType().equals(castOther.getCarType())))
				&& ((this.getAssetRegistDate() == castOther
						.getAssetRegistDate()) || (this.getAssetRegistDate() != null
						&& castOther.getAssetRegistDate() != null && this
						.getAssetRegistDate().equals(
								castOther.getAssetRegistDate())))
				&& ((this.getRepossessedDate() == castOther
						.getRepossessedDate()) || (this.getRepossessedDate() != null
						&& castOther.getRepossessedDate() != null && this
						.getRepossessedDate().equals(
								castOther.getRepossessedDate())))
				&& ((this.getCurrentStatus() == castOther.getCurrentStatus()) || (this
						.getCurrentStatus() != null
						&& castOther.getCurrentStatus() != null && this
						.getCurrentStatus()
						.equals(castOther.getCurrentStatus())))
				&& ((this.getExecuteInfo() == castOther.getExecuteInfo()) || (this
						.getExecuteInfo() != null
						&& castOther.getExecuteInfo() != null && this
						.getExecuteInfo().equals(castOther.getExecuteInfo())))
				&& ((this.getSalesProgress() == castOther.getSalesProgress()) || (this
						.getSalesProgress() != null
						&& castOther.getSalesProgress() != null && this
						.getSalesProgress()
						.equals(castOther.getSalesProgress())))
				&& ((this.getExpectedCompleted() == castOther
						.getExpectedCompleted()) || (this
						.getExpectedCompleted() != null
						&& castOther.getExpectedCompleted() != null && this
						.getExpectedCompleted().equals(
								castOther.getExpectedCompleted())))
				&& ((this.getFollowInfo() == castOther.getFollowInfo()) || (this
						.getFollowInfo() != null
						&& castOther.getFollowInfo() != null && this
						.getFollowInfo().equals(castOther.getFollowInfo())));
	}

	public int hashCode() {
		int result = 17;

		result = 37 * result + (getId() == null ? 0 : this.getId().hashCode());
		result = 37 * result
				+ (getOrderSeq() == null ? 0 : this.getOrderSeq().hashCode());
		result = 37
				* result
				+ (getCustomerName() == null ? 0 : this.getCustomerName()
						.hashCode());
		result = 37
				* result
				+ (getContractId() == null ? 0 : this.getContractId()
						.hashCode());
		result = 37
				* result
				+ (getVichicleNo() == null ? 0 : this.getVichicleNo()
						.hashCode());
		result = 37 * result
				+ (getCarType() == null ? 0 : this.getCarType().hashCode());
		result = 37
				* result
				+ (getAssetRegistDate() == null ? 0 : this.getAssetRegistDate()
						.hashCode());
		result = 37
				* result
				+ (getRepossessedDate() == null ? 0 : this.getRepossessedDate()
						.hashCode());
		result = 37
				* result
				+ (getCurrentStatus() == null ? 0 : this.getCurrentStatus()
						.hashCode());
		result = 37
				* result
				+ (getExecuteInfo() == null ? 0 : this.getExecuteInfo()
						.hashCode());
		result = 37
				* result
				+ (getSalesProgress() == null ? 0 : this.getSalesProgress()
						.hashCode());
		result = 37
				* result
				+ (getExpectedCompleted() == null ? 0 : this
						.getExpectedCompleted().hashCode());
		result = 37
				* result
				+ (getFollowInfo() == null ? 0 : this.getFollowInfo()
						.hashCode());
		return result;
	}

}