package net.atos.wcs.entity.contractBp;

/**
 * TfsContractBpId entity.
 * 
 * @author MyEclipse Persistence Tools
 */

public class ContractBpId implements java.io.Serializable {

	// Fields

	private String contractId;
	private Long businessPartnerId;
	private String roleCde;

	// Constructors

	/** default constructor */
	public ContractBpId() {
	}

	/** full constructor */
	public ContractBpId(String contractId, Long businessPartnerId,
			String roleCde) {
		this.contractId = contractId;
		this.businessPartnerId = businessPartnerId;
		this.roleCde = roleCde;
	}

	// Property accessors

	public String getContractId() {
		return this.contractId;
	}

	public void setContractId(String contractId) {
		this.contractId = contractId;
	}

	public Long getBusinessPartnerId() {
		return this.businessPartnerId;
	}

	public void setBusinessPartnerId(Long businessPartnerId) {
		this.businessPartnerId = businessPartnerId;
	}

	public String getRoleCde() {
		return this.roleCde;
	}

	public void setRoleCde(String roleCde) {
		this.roleCde = roleCde;
	}

	public boolean equals(Object other) {
		if ((this == other))
			return true;
		if ((other == null))
			return false;
		if (!(other instanceof ContractBpId))
			return false;
		ContractBpId castOther = (ContractBpId) other;

		return ((this.getContractId() == castOther.getContractId()) || (this
				.getContractId() != null
				&& castOther.getContractId() != null && this.getContractId()
				.equals(castOther.getContractId())))
				&& ((this.getBusinessPartnerId() == castOther
						.getBusinessPartnerId()) || (this
						.getBusinessPartnerId() != null
						&& castOther.getBusinessPartnerId() != null && this
						.getBusinessPartnerId().equals(
								castOther.getBusinessPartnerId())))
				&& ((this.getRoleCde() == castOther.getRoleCde()) || (this
						.getRoleCde() != null
						&& castOther.getRoleCde() != null && this.getRoleCde()
						.equals(castOther.getRoleCde())));
	}

	public int hashCode() {
		int result = 17;

		result = 37
				* result
				+ (getContractId() == null ? 0 : this.getContractId()
						.hashCode());
		result = 37
				* result
				+ (getBusinessPartnerId() == null ? 0 : this
						.getBusinessPartnerId().hashCode());
		result = 37 * result
				+ (getRoleCde() == null ? 0 : this.getRoleCde().hashCode());
		return result;
	}

}