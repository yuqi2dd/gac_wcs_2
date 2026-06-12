package net.atos.wcs.entity.cms;

/**
 * BpAddressId entity. @author MyEclipse Persistence Tools
 */

public class GacBpAddressId implements java.io.Serializable {

	// Fields

	private GacBpMain bpMain;
	private Integer addressSeq;

	// Constructors

	/** default constructor */
	public GacBpAddressId() {
	}

	/** full constructor */
	public GacBpAddressId(GacBpMain bpMain, Integer addressSeq) {
		this.bpMain = bpMain;
		this.addressSeq = addressSeq;
	}

	// Property accessors

	public GacBpMain getBpMain() {
		return this.bpMain;
	}

	public void setBpMain(GacBpMain bpMain) {
		this.bpMain = bpMain;
	}

	public Integer getAddressSeq() {
		return this.addressSeq;
	}

	public void setAddressSeq(Integer addressSeq) {
		this.addressSeq = addressSeq;
	}

	public boolean equals(Object other) {
		if ((this == other))
			return true;
		if ((other == null))
			return false;
		if (!(other instanceof GacBpAddressId))
			return false;
		GacBpAddressId castOther = (GacBpAddressId) other;

		return ((this.getBpMain() == castOther.getBpMain()) || (this
				.getBpMain() != null && castOther.getBpMain() != null && this
				.getBpMain().equals(castOther.getBpMain())))
				&& ((this.getAddressSeq() == castOther.getAddressSeq()) || (this
						.getAddressSeq() != null
						&& castOther.getAddressSeq() != null && this
						.getAddressSeq().equals(castOther.getAddressSeq())));
	}

	public int hashCode() {
		int result = 17;

		result = 37 * result
				+ (getBpMain() == null ? 0 : this.getBpMain().hashCode());
		result = 37
				* result
				+ (getAddressSeq() == null ? 0 : this.getAddressSeq()
						.hashCode());
		return result;
	}

}