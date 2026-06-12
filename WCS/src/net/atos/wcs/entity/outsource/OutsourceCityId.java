package net.atos.wcs.entity.outsource;

/**
 * CtOutsourceCityId entity. @author MyEclipse Persistence Tools
 */

public class OutsourceCityId implements java.io.Serializable {

	// Fields

	private String cityCde;
	private String positionId;

	// Constructors

	/** default constructor */
	public OutsourceCityId() {
	}

	/** full constructor */
	public OutsourceCityId(String cityCde, String positionId) {
		this.cityCde = cityCde;
		this.positionId = positionId;
	}

	// Property accessors

	public String getCityCde() {
		return this.cityCde;
	}

	public void setCityCde(String cityCde) {
		this.cityCde = cityCde;
	}

	public String getPositionId() {
		return this.positionId;
	}

	public void setPositionId(String positionId) {
		this.positionId = positionId;
	}

	public boolean equals(Object other) {
		if ((this == other))
			return true;
		if ((other == null))
			return false;
		if (!(other instanceof OutsourceCityId))
			return false;
		OutsourceCityId castOther = (OutsourceCityId) other;

		return ((this.getCityCde() == castOther.getCityCde()) || (this
				.getCityCde() != null && castOther.getCityCde() != null && this
				.getCityCde().equals(castOther.getCityCde())))
				&& ((this.getPositionId() == castOther.getPositionId()) || (this
						.getPositionId() != null
						&& castOther.getPositionId() != null && this
						.getPositionId().equals(castOther.getPositionId())));
	}

	public int hashCode() {
		int result = 17;

		result = 37 * result
				+ (getCityCde() == null ? 0 : this.getCityCde().hashCode());
		result = 37
				* result
				+ (getPositionId() == null ? 0 : this.getPositionId()
						.hashCode());
		return result;
	}

}