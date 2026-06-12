package net.atos.wcs.entity.cms;

/**
 * BpPhoneId entity. @author MyEclipse Persistence Tools
 */

public class GacBpPhoneId implements java.io.Serializable {

	// Fields

	private GacBpMain bpMain;
	private Integer phoneSeq;

	// Constructors

	/** default constructor */
	public GacBpPhoneId() {
	}

	/** full constructor */
	public GacBpPhoneId(GacBpMain bpMain, Integer phoneSeq) {
		this.bpMain = bpMain;
		this.phoneSeq = phoneSeq;
	}

	// Property accessors

	public GacBpMain getBpMain() {
		return this.bpMain;
	}

	public void setBpMain(GacBpMain bpMain) {
		this.bpMain = bpMain;
	}

	public Integer getPhoneSeq() {
		return this.phoneSeq;
	}

	public void setPhoneSeq(Integer phoneSeq) {
		this.phoneSeq = phoneSeq;
	}

	public boolean equals(Object other) {
		if ((this == other))
			return true;
		if ((other == null))
			return false;
		if (!(other instanceof GacBpPhoneId))
			return false;
		GacBpPhoneId castOther = (GacBpPhoneId) other;

		return ((this.getBpMain() == castOther.getBpMain()) || (this
				.getBpMain() != null && castOther.getBpMain() != null && this
				.getBpMain().equals(castOther.getBpMain())))
				&& ((this.getPhoneSeq() == castOther.getPhoneSeq()) || (this
						.getPhoneSeq() != null
						&& castOther.getPhoneSeq() != null && this
						.getPhoneSeq().equals(castOther.getPhoneSeq())));
	}

	public int hashCode() {
		int result = 17;

		result = 37 * result
				+ (getBpMain() == null ? 0 : this.getBpMain().hashCode());
		result = 37 * result
				+ (getPhoneSeq() == null ? 0 : this.getPhoneSeq().hashCode());
		return result;
	}

}