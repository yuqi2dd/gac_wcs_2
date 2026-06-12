package net.atos.wcs.entity.wcsphone;

/**
 * BdWcsCustomerPhoneInfoId entity. @author MyEclipse Persistence Tools
 */

public class BdWcsCustomerPhoneInfo implements java.io.Serializable {

	// Fields

	private String id;
	private String caseId;
	private String businessPartnerName;
	private String businessPartnerRoleCde;
	private String businessPartnerRole;
	private String contractId;
	private String phoneType;
	private String phoneNbr;
	private String phoneTypeCde;
	private String areaCode;
	private String countryCode;
	private String updatedBy;
	private String updateTime;
	private String otherPhoneNbr;
	private String status;
	private String description;

	// Constructors

	/** default constructor */
	public BdWcsCustomerPhoneInfo() {
	}

	/** full constructor */
	public BdWcsCustomerPhoneInfo(String id, String caseId, String businessPartnerName,
			String businessPartnerRoleCde, String businessPartnerRole,
			String contractId, String phoneType, String phoneNbr,
			String phoneTypeCde, String areaCode, String countryCode,
			String updatedBy, String updateTime, String otherPhoneNbr,
			String status, String description) {
		this.id = id;
		this.caseId = caseId;
		this.businessPartnerName = businessPartnerName;
		this.businessPartnerRoleCde = businessPartnerRoleCde;
		this.businessPartnerRole = businessPartnerRole;
		this.contractId = contractId;
		this.phoneType = phoneType;
		this.phoneNbr = phoneNbr;
		this.phoneTypeCde = phoneTypeCde;
		this.areaCode = areaCode;
		this.countryCode = countryCode;
		this.updatedBy = updatedBy;
		this.updateTime = updateTime;
		this.otherPhoneNbr = otherPhoneNbr;
		this.status = status;
		this.description = description;
	}

	// Property accessors

	public String getId() {
		return this.id;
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

	public String getBusinessPartnerName() {
		return this.businessPartnerName;
	}

	public void setBusinessPartnerName(String businessPartnerName) {
		this.businessPartnerName = businessPartnerName;
	}

	public String getBusinessPartnerRoleCde() {
		return this.businessPartnerRoleCde;
	}

	public void setBusinessPartnerRoleCde(String businessPartnerRoleCde) {
		this.businessPartnerRoleCde = businessPartnerRoleCde;
	}

	public String getBusinessPartnerRole() {
		return this.businessPartnerRole;
	}

	public void setBusinessPartnerRole(String businessPartnerRole) {
		this.businessPartnerRole = businessPartnerRole;
	}

	public String getContractId() {
		return this.contractId;
	}

	public void setContractId(String contractId) {
		this.contractId = contractId;
	}

	public String getPhoneType() {
		return this.phoneType;
	}

	public void setPhoneType(String phoneType) {
		this.phoneType = phoneType;
	}

	public String getPhoneNbr() {
		return this.phoneNbr;
	}

	public void setPhoneNbr(String phoneNbr) {
		this.phoneNbr = phoneNbr;
	}

	public String getPhoneTypeCde() {
		return this.phoneTypeCde;
	}

	public void setPhoneTypeCde(String phoneTypeCde) {
		this.phoneTypeCde = phoneTypeCde;
	}

	public String getAreaCode() {
		return this.areaCode;
	}

	public void setAreaCode(String areaCode) {
		this.areaCode = areaCode;
	}

	public String getCountryCode() {
		return this.countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}

	public String getUpdatedBy() {
		return this.updatedBy;
	}

	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}

	public String getUpdateTime() {
		return this.updateTime;
	}

	public void setUpdateTime(String updateTime) {
		this.updateTime = updateTime;
	}

	public String getOtherPhoneNbr() {
		return this.otherPhoneNbr;
	}

	public void setOtherPhoneNbr(String otherPhoneNbr) {
		this.otherPhoneNbr = otherPhoneNbr;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getDescription() {
		return this.description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public boolean equals(Object other) {
		if ((this == other))
			return true;
		if ((other == null))
			return false;
		if (!(other instanceof BdWcsCustomerPhoneInfo))
			return false;
		BdWcsCustomerPhoneInfo castOther = (BdWcsCustomerPhoneInfo) other;

		return ((this.getId() == castOther.getId()) || (this.getId() != null
				&& castOther.getId() != null && this.getId().equals(
				castOther.getId())))
				&& ((this.getCaseId() == castOther.getCaseId()) || (this.getCaseId() != null
				&& castOther.getCaseId() != null && this.getCaseId().equals(
						castOther.getCaseId())))
				&& ((this.getBusinessPartnerName() == castOther
						.getBusinessPartnerName()) || (this
						.getBusinessPartnerName() != null
						&& castOther.getBusinessPartnerName() != null && this
						.getBusinessPartnerName().equals(
								castOther.getBusinessPartnerName())))
				&& ((this.getBusinessPartnerRoleCde() == castOther
						.getBusinessPartnerRoleCde()) || (this
						.getBusinessPartnerRoleCde() != null
						&& castOther.getBusinessPartnerRoleCde() != null && this
						.getBusinessPartnerRoleCde().equals(
								castOther.getBusinessPartnerRoleCde())))
				&& ((this.getBusinessPartnerRole() == castOther
						.getBusinessPartnerRole()) || (this
						.getBusinessPartnerRole() != null
						&& castOther.getBusinessPartnerRole() != null && this
						.getBusinessPartnerRole().equals(
								castOther.getBusinessPartnerRole())))
				&& ((this.getContractId() == castOther.getContractId()) || (this
						.getContractId() != null
						&& castOther.getContractId() != null && this
						.getContractId().equals(castOther.getContractId())))
				&& ((this.getPhoneType() == castOther.getPhoneType()) || (this
						.getPhoneType() != null
						&& castOther.getPhoneType() != null && this
						.getPhoneType().equals(castOther.getPhoneType())))
				&& ((this.getPhoneNbr() == castOther.getPhoneNbr()) || (this
						.getPhoneNbr() != null
						&& castOther.getPhoneNbr() != null && this
						.getPhoneNbr().equals(castOther.getPhoneNbr())))
				&& ((this.getPhoneTypeCde() == castOther.getPhoneTypeCde()) || (this
						.getPhoneTypeCde() != null
						&& castOther.getPhoneTypeCde() != null && this
						.getPhoneTypeCde().equals(castOther.getPhoneTypeCde())))
				&& ((this.getAreaCode() == castOther.getAreaCode()) || (this
						.getAreaCode() != null
						&& castOther.getAreaCode() != null && this
						.getAreaCode().equals(castOther.getAreaCode())))
				&& ((this.getCountryCode() == castOther.getCountryCode()) || (this
						.getCountryCode() != null
						&& castOther.getCountryCode() != null && this
						.getCountryCode().equals(castOther.getCountryCode())))
				&& ((this.getUpdatedBy() == castOther.getUpdatedBy()) || (this
						.getUpdatedBy() != null
						&& castOther.getUpdatedBy() != null && this
						.getUpdatedBy().equals(castOther.getUpdatedBy())))
				&& ((this.getUpdateTime() == castOther.getUpdateTime()) || (this
						.getUpdateTime() != null
						&& castOther.getUpdateTime() != null && this
						.getUpdateTime().equals(castOther.getUpdateTime())))
				&& ((this.getOtherPhoneNbr() == castOther.getOtherPhoneNbr()) || (this
						.getOtherPhoneNbr() != null
						&& castOther.getOtherPhoneNbr() != null && this
						.getOtherPhoneNbr()
						.equals(castOther.getOtherPhoneNbr())))
				&& ((this.getStatus() == castOther.getStatus()) || (this
						.getStatus() != null && castOther.getStatus() != null && this
						.getStatus().equals(castOther.getStatus())))
				&& ((this.getDescription() == castOther.getDescription()) || (this
						.getDescription() != null
						&& castOther.getDescription() != null && this
						.getDescription().equals(castOther.getDescription())));
	}

	public int hashCode() {
		int result = 17;

		result = 37 * result + (getId() == null ? 0 : this.getId().hashCode());
		result = 37
				* result
				+ (getCaseId() == null ? 0 : this
				.getCaseId().hashCode());
		result = 37
				* result
				+ (getBusinessPartnerName() == null ? 0 : this
						.getBusinessPartnerName().hashCode());
		result = 37
				* result
				+ (getBusinessPartnerRoleCde() == null ? 0 : this
						.getBusinessPartnerRoleCde().hashCode());
		result = 37
				* result
				+ (getBusinessPartnerRole() == null ? 0 : this
						.getBusinessPartnerRole().hashCode());
		result = 37
				* result
				+ (getContractId() == null ? 0 : this.getContractId()
						.hashCode());
		result = 37 * result
				+ (getPhoneType() == null ? 0 : this.getPhoneType().hashCode());
		result = 37 * result
				+ (getPhoneNbr() == null ? 0 : this.getPhoneNbr().hashCode());
		result = 37
				* result
				+ (getPhoneTypeCde() == null ? 0 : this.getPhoneTypeCde()
						.hashCode());
		result = 37 * result
				+ (getAreaCode() == null ? 0 : this.getAreaCode().hashCode());
		result = 37
				* result
				+ (getCountryCode() == null ? 0 : this.getCountryCode()
						.hashCode());
		result = 37 * result
				+ (getUpdatedBy() == null ? 0 : this.getUpdatedBy().hashCode());
		result = 37
				* result
				+ (getUpdateTime() == null ? 0 : this.getUpdateTime()
						.hashCode());
		result = 37
				* result
				+ (getOtherPhoneNbr() == null ? 0 : this.getOtherPhoneNbr()
						.hashCode());
		result = 37 * result
				+ (getStatus() == null ? 0 : this.getStatus().hashCode());
		result = 37
				* result
				+ (getDescription() == null ? 0 : this.getDescription()
						.hashCode());
		return result;
	}

}