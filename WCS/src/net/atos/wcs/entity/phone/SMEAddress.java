package net.atos.wcs.entity.phone;

/**
 * @author a613642
 */

public class SMEAddress implements java.io.Serializable {

	// Fields

	private String application_number;
	private String identification_code;
	private String applicant_name;
	private String address_code;
	private String address;
	private String province;
	private String city;
	private String property_type;

	// Constructors

	/** default constructor */
	public SMEAddress() {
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


	public String getAddress() {
		return address;
	}


	public void setAddress(String address) {
		this.address = address;
	}


	public String getProvince() {
		return province;
	}


	public void setProvince(String province) {
		this.province = province;
	}


	public String getCity() {
		return city;
	}


	public void setCity(String city) {
		this.city = city;
	}


	public String getProperty_type() {
		return property_type;
	}


	public void setProperty_type(String property_type) {
		this.property_type = property_type;
	}


	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((address == null) ? 0 : address.hashCode());
		result = prime * result + ((city == null) ? 0 : city.hashCode());
		result = prime * result
				+ ((property_type == null) ? 0 : property_type.hashCode());
		result = prime * result
				+ ((province == null) ? 0 : province.hashCode());
		return result;
	}


	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		SMEAddress other = (SMEAddress) obj;
		if (address == null) {
			if (other.address != null)
				return false;
		} else if (!address.equals(other.address))
			return false;
		if (city == null) {
			if (other.city != null)
				return false;
		} else if (!city.equals(other.city))
			return false;
		if (property_type == null) {
			if (other.property_type != null)
				return false;
		} else if (!property_type.equals(other.property_type))
			return false;
		if (province == null) {
			if (other.province != null)
				return false;
		} else if (!province.equals(other.province))
			return false;
		return true;
	}

	


}