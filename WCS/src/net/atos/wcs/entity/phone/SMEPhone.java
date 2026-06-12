package net.atos.wcs.entity.phone;

/**
 * @author a613642
 */

public class SMEPhone implements java.io.Serializable {

	// Fields

	private String application_number;
	private String identification_code;
	private String applicant_name;
	private String address_code;
	private String phone_seq_id;
	private String phone_number;
	private String phone_type;

	// Constructors

	/** default constructor */
	public SMEPhone() {
	}

	public SMEPhone(String application_number, String identification_code,
			String applicant_name, String address_code, String phone_seq_id,
			String phone_number, String phone_type) {
		super();
		this.application_number = application_number;
		this.identification_code = identification_code;
		this.applicant_name = applicant_name;
		this.address_code = address_code;
		this.phone_seq_id = phone_seq_id;
		this.phone_number = phone_number;
		this.phone_type = phone_type;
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

	public String getAddress_code() {
		return address_code;
	}

	public void setAddress_code(String address_code) {
		this.address_code = address_code;
	}

	public String getPhone_seq_id() {
		return phone_seq_id;
	}

	public void setPhone_seq_id(String phone_seq_id) {
		this.phone_seq_id = phone_seq_id;
	}

	public String getPhone_number() {
		return phone_number;
	}

	public void setPhone_number(String phone_number) {
		this.phone_number = phone_number;
	}

	public String getPhone_type() {
		return phone_type;
	}

	public void setPhone_type(String phone_type) {
		this.phone_type = phone_type;
	}

	public boolean equals(Object other) {
		if ((this == other))
			return true;
		if ((other == null))
			return false;
		if (!(other instanceof SMEPhone))
			return false;
		SMEPhone castOther = (SMEPhone) other;

		return ((this.getPhone_number() == castOther.getPhone_number()) || (this
				.getPhone_number() != null
				&& castOther.getPhone_number() != null && this
				.getPhone_number().equals(castOther.getPhone_number())));
	}

	public int hashCode() {
		int result = 17;
		result = 37
				* result
				+ (getPhone_number() == null ? 0 : this.getPhone_number()
						.hashCode());
		return result;
	}

}