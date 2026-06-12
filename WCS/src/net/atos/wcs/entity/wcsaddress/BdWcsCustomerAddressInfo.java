package net.atos.wcs.entity.wcsaddress;

/**
 * BdWcsCustomerAddressInfoId entity. @author MyEclipse Persistence Tools
 */

public class BdWcsCustomerAddressInfo implements java.io.Serializable {

	// Fields

	private String id;
	private String caseId;
	private String contractId;
	private String businessPartnerId;
	private String businessPartnerName;
	private String businessPartnerRole;
	private String businessPartnerRoleCde;
	private String addressType;
	private String addressDetail;
	private String msgSource;
	private String postCde;
	private String addressTypeCde;
	private String stateCde;
	private String stateDsc;
	private String cityCde;
	private String cityDsc;
	private String updatedBy;
	private String updateTime;
	private String status;
	private String description;

	// Constructors

	/** default constructor */
	public BdWcsCustomerAddressInfo() {
	}

	/** full constructor */
	public BdWcsCustomerAddressInfo(String id, String caseId, String contractId,
			String businessPartnerId, String businessPartnerName,
			String businessPartnerRole, String businessPartnerRoleCde,
			String addressType, String addressDetail, String msgSource,
			String postCde, String addressTypeCde, String stateCde,
			String stateDsc, String cityCde, String cityDsc, String updatedBy,
			String updateTime, String status, String description) {
		this.id = id;
		this.caseId = caseId;
		this.contractId = contractId;
		this.businessPartnerId = businessPartnerId;
		this.businessPartnerName = businessPartnerName;
		this.businessPartnerRole = businessPartnerRole;
		this.businessPartnerRoleCde = businessPartnerRoleCde;
		this.addressType = addressType;
		this.addressDetail = addressDetail;
		this.msgSource = msgSource;
		this.postCde = postCde;
		this.addressTypeCde = addressTypeCde;
		this.stateCde = stateCde;
		this.stateDsc = stateDsc;
		this.cityCde = cityCde;
		this.cityDsc = cityDsc;
		this.updatedBy = updatedBy;
		this.updateTime = updateTime;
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

	public String getContractId() {
		return this.contractId;
	}

	public void setContractId(String contractId) {
		this.contractId = contractId;
	}

	public String getBusinessPartnerId() {
		return this.businessPartnerId;
	}

	public void setBusinessPartnerId(String businessPartnerId) {
		this.businessPartnerId = businessPartnerId;
	}

	public String getBusinessPartnerName() {
		return this.businessPartnerName;
	}

	public void setBusinessPartnerName(String businessPartnerName) {
		this.businessPartnerName = businessPartnerName;
	}

	public String getBusinessPartnerRole() {
		return this.businessPartnerRole;
	}

	public void setBusinessPartnerRole(String businessPartnerRole) {
		this.businessPartnerRole = businessPartnerRole;
	}

	public String getBusinessPartnerRoleCde() {
		return this.businessPartnerRoleCde;
	}

	public void setBusinessPartnerRoleCde(String businessPartnerRoleCde) {
		this.businessPartnerRoleCde = businessPartnerRoleCde;
	}

	public String getAddressType() {
		return this.addressType;
	}

	public void setAddressType(String addressType) {
		this.addressType = addressType;
	}

	public String getAddressDetail() {
		return this.addressDetail;
	}

	public void setAddressDetail(String addressDetail) {
		this.addressDetail = addressDetail;
	}

	public String getMsgSource() {
		return this.msgSource;
	}

	public void setMsgSource(String msgSource) {
		this.msgSource = msgSource;
	}

	public String getPostCde() {
		return this.postCde;
	}

	public void setPostCde(String postCde) {
		this.postCde = postCde;
	}

	public String getAddressTypeCde() {
		return this.addressTypeCde;
	}

	public void setAddressTypeCde(String addressTypeCde) {
		this.addressTypeCde = addressTypeCde;
	}

	public String getStateCde() {
		return this.stateCde;
	}

	public void setStateCde(String stateCde) {
		this.stateCde = stateCde;
	}

	public String getStateDsc() {
		return this.stateDsc;
	}

	public void setStateDsc(String stateDsc) {
		this.stateDsc = stateDsc;
	}

	public String getCityCde() {
		return this.cityCde;
	}

	public void setCityCde(String cityCde) {
		this.cityCde = cityCde;
	}

	public String getCityDsc() {
		return this.cityDsc;
	}

	public void setCityDsc(String cityDsc) {
		this.cityDsc = cityDsc;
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
		if (!(other instanceof BdWcsCustomerAddressInfo))
			return false;
		BdWcsCustomerAddressInfo castOther = (BdWcsCustomerAddressInfo) other;

		return ((this.getId() == castOther.getId()) || (this.getId() != null
				&& castOther.getId() != null && this.getId().equals(
				castOther.getId())))
				&& ((this.getCaseId() == castOther.getCaseId()) || (this
				.getCaseId() != null
				&& castOther.getCaseId() != null && this
				.getCaseId().equals(castOther.getCaseId())))
				&& ((this.getContractId() == castOther.getContractId()) || (this
						.getContractId() != null
						&& castOther.getContractId() != null && this
						.getContractId().equals(castOther.getContractId())))
				&& ((this.getBusinessPartnerId() == castOther
						.getBusinessPartnerId()) || (this
						.getBusinessPartnerId() != null
						&& castOther.getBusinessPartnerId() != null && this
						.getBusinessPartnerId().equals(
								castOther.getBusinessPartnerId())))
				&& ((this.getBusinessPartnerName() == castOther
						.getBusinessPartnerName()) || (this
						.getBusinessPartnerName() != null
						&& castOther.getBusinessPartnerName() != null && this
						.getBusinessPartnerName().equals(
								castOther.getBusinessPartnerName())))
				&& ((this.getBusinessPartnerRole() == castOther
						.getBusinessPartnerRole()) || (this
						.getBusinessPartnerRole() != null
						&& castOther.getBusinessPartnerRole() != null && this
						.getBusinessPartnerRole().equals(
								castOther.getBusinessPartnerRole())))
				&& ((this.getBusinessPartnerRoleCde() == castOther
						.getBusinessPartnerRoleCde()) || (this
						.getBusinessPartnerRoleCde() != null
						&& castOther.getBusinessPartnerRoleCde() != null && this
						.getBusinessPartnerRoleCde().equals(
								castOther.getBusinessPartnerRoleCde())))
				&& ((this.getAddressType() == castOther.getAddressType()) || (this
						.getAddressType() != null
						&& castOther.getAddressType() != null && this
						.getAddressType().equals(castOther.getAddressType())))
				&& ((this.getAddressDetail() == castOther.getAddressDetail()) || (this
						.getAddressDetail() != null
						&& castOther.getAddressDetail() != null && this
						.getAddressDetail()
						.equals(castOther.getAddressDetail())))
				&& ((this.getMsgSource() == castOther.getMsgSource()) || (this
						.getMsgSource() != null
						&& castOther.getMsgSource() != null && this
						.getMsgSource().equals(castOther.getMsgSource())))
				&& ((this.getPostCde() == castOther.getPostCde()) || (this
						.getPostCde() != null && castOther.getPostCde() != null && this
						.getPostCde().equals(castOther.getPostCde())))
				&& ((this.getAddressTypeCde() == castOther.getAddressTypeCde()) || (this
						.getAddressTypeCde() != null
						&& castOther.getAddressTypeCde() != null && this
						.getAddressTypeCde().equals(
								castOther.getAddressTypeCde())))
				&& ((this.getStateCde() == castOther.getStateCde()) || (this
						.getStateCde() != null
						&& castOther.getStateCde() != null && this
						.getStateCde().equals(castOther.getStateCde())))
				&& ((this.getStateDsc() == castOther.getStateDsc()) || (this
						.getStateDsc() != null
						&& castOther.getStateDsc() != null && this
						.getStateDsc().equals(castOther.getStateDsc())))
				&& ((this.getCityCde() == castOther.getCityCde()) || (this
						.getCityCde() != null && castOther.getCityCde() != null && this
						.getCityCde().equals(castOther.getCityCde())))
				&& ((this.getCityDsc() == castOther.getCityDsc()) || (this
						.getCityDsc() != null && castOther.getCityDsc() != null && this
						.getCityDsc().equals(castOther.getCityDsc())))
				&& ((this.getUpdatedBy() == castOther.getUpdatedBy()) || (this
						.getUpdatedBy() != null
						&& castOther.getUpdatedBy() != null && this
						.getUpdatedBy().equals(castOther.getUpdatedBy())))
				&& ((this.getUpdateTime() == castOther.getUpdateTime()) || (this
						.getUpdateTime() != null
						&& castOther.getUpdateTime() != null && this
						.getUpdateTime().equals(castOther.getUpdateTime())))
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
				+ (getCaseId() == null ? 0 : this.getCaseId()
				.hashCode());
		result = 37
				* result
				+ (getContractId() == null ? 0 : this.getContractId()
						.hashCode());
		result = 37
				* result
				+ (getBusinessPartnerId() == null ? 0 : this
						.getBusinessPartnerId().hashCode());
		result = 37
				* result
				+ (getBusinessPartnerName() == null ? 0 : this
						.getBusinessPartnerName().hashCode());
		result = 37
				* result
				+ (getBusinessPartnerRole() == null ? 0 : this
						.getBusinessPartnerRole().hashCode());
		result = 37
				* result
				+ (getBusinessPartnerRoleCde() == null ? 0 : this
						.getBusinessPartnerRoleCde().hashCode());
		result = 37
				* result
				+ (getAddressType() == null ? 0 : this.getAddressType()
						.hashCode());
		result = 37
				* result
				+ (getAddressDetail() == null ? 0 : this.getAddressDetail()
						.hashCode());
		result = 37 * result
				+ (getMsgSource() == null ? 0 : this.getMsgSource().hashCode());
		result = 37 * result
				+ (getPostCde() == null ? 0 : this.getPostCde().hashCode());
		result = 37
				* result
				+ (getAddressTypeCde() == null ? 0 : this.getAddressTypeCde()
						.hashCode());
		result = 37 * result
				+ (getStateCde() == null ? 0 : this.getStateCde().hashCode());
		result = 37 * result
				+ (getStateDsc() == null ? 0 : this.getStateDsc().hashCode());
		result = 37 * result
				+ (getCityCde() == null ? 0 : this.getCityCde().hashCode());
		result = 37 * result
				+ (getCityDsc() == null ? 0 : this.getCityDsc().hashCode());
		result = 37 * result
				+ (getUpdatedBy() == null ? 0 : this.getUpdatedBy().hashCode());
		result = 37
				* result
				+ (getUpdateTime() == null ? 0 : this.getUpdateTime()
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