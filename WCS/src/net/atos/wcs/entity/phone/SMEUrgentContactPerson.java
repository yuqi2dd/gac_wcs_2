package net.atos.wcs.entity.phone;

/**
 * @author a613642
 */

public class SMEUrgentContactPerson implements java.io.Serializable {

	// Fields

	private String application_number;
	private String identification_code;
	private String applicant_name;
	private String line_id;
	private String name;
	private String address;
	private String land_phone;
	private String relationship;
	private String mobile;

	// Constructors

	/** default constructor */
	public SMEUrgentContactPerson() {
	}


	public String getApplication_number() {
		return application_number;
	}

	public void setApplication_number(String application_number) {
		this.application_number = application_number;
	}

	public String getIdentification_code() {
		return identification_code;
	}

	public void setIdentification_code(String identification_code) {
		this.identification_code = identification_code;
	}

	public String getApplicant_name() {
		return applicant_name;
	}

	public void setApplicant_name(String applicant_name) {
		this.applicant_name = applicant_name;
	}


	public String getLine_id() {
		return line_id;
	}


	public void setLine_id(String line_id) {
		this.line_id = line_id;
	}


	public String getName() {
		return name;
	}


	public void setName(String name) {
		this.name = name;
	}


	public String getAddress() {
		return address;
	}


	public void setAddress(String address) {
		this.address = address;
	}


	public String getLand_phone() {
		return land_phone;
	}


	public void setLand_phone(String land_phone) {
		this.land_phone = land_phone;
	}


	public String getRelationship() {
		return relationship;
	}


	public void setRelationship(String relationship) {
		this.relationship = relationship;
	}


	public String getMobile() {
		return mobile;
	}


	public void setMobile(String mobile) {
		this.mobile = mobile;
	}


	public boolean equals(Object other) {
		if ((this == other))
			return true;
		if ((other == null))
			return false;
		if (!(other instanceof SMEUrgentContactPerson))
			return false;
		SMEUrgentContactPerson castOther = (SMEUrgentContactPerson) other;

		return ((this.getMobile() == castOther.getMobile()) || (this
				.getMobile() != null
				&& castOther.getMobile() != null && this
				.getMobile().equals(castOther.getMobile())));
	}

	public int hashCode() {
		int result = 17;
		result = 37
				* result
				+ (getMobile() == null ? 0 : this.getMobile()
						.hashCode());
		return result;
	}

}