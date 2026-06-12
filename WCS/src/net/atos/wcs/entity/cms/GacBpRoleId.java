package net.atos.wcs.entity.cms;

/**
 * GacBpRoleId entity. @author MyEclipse Persistence Tools
 */

public class GacBpRoleId implements java.io.Serializable {

	// Fields

	private Long businessPartnerId;
	private String roleCde;

	// Constructors

	/** default constructor */
	public GacBpRoleId() {
	}

	/** full constructor */
	public GacBpRoleId(Long businessPartnerId, String roleCde) {
		this.businessPartnerId = businessPartnerId;
		this.roleCde = roleCde;
	}

	// Property accessors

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
		if (!(other instanceof GacBpRoleId))
			return false;
		GacBpRoleId castOther = (GacBpRoleId) other;

		return ((this.getBusinessPartnerId() == castOther
				.getBusinessPartnerId()) || (this.getBusinessPartnerId() != null
				&& castOther.getBusinessPartnerId() != null && this
				.getBusinessPartnerId()
				.equals(castOther.getBusinessPartnerId())))
				&& ((this.getRoleCde() == castOther.getRoleCde()) || (this
						.getRoleCde() != null && castOther.getRoleCde() != null && this
						.getRoleCde().equals(castOther.getRoleCde())));
	}

	public int hashCode() {
		int result = 17;

		result = 37
				* result
				+ (getBusinessPartnerId() == null ? 0 : this
						.getBusinessPartnerId().hashCode());
		result = 37 * result
				+ (getRoleCde() == null ? 0 : this.getRoleCde().hashCode());
		return result;
	}

}