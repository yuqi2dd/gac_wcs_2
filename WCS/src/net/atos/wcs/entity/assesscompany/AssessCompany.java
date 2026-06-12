package net.atos.wcs.entity.assesscompany;

/**
 * CmAssessCompany entity. @author MyEclipse Persistence Tools
 */

public class AssessCompany implements java.io.Serializable {

	// Fields

	private String acaId;
	private String company;
	private String contact;
	private String mobile;
	private String phone;
	private String address;
	private String email;
	private String area;
	private String acaDesc;
	private String assessner;

	// Constructors

	/** default constructor */
	public AssessCompany() {
	}

	/** minimal constructor */
	public AssessCompany(String company, String contact) {
		this.company = company;
		this.contact = contact;
	}

	/** full constructor */
	public AssessCompany(String company, String contact, String mobile,
			String phone, String address, String email, String area,
			String acaDesc, String assessner) {
		this.company = company;
		this.contact = contact;
		this.mobile = mobile;
		this.phone = phone;
		this.address = address;
		this.email = email;
		this.area = area;
		this.acaDesc = acaDesc;
		this.assessner = assessner;
	}

	// Property accessors

	public String getAcaId() {
		return this.acaId;
	}

	public void setAcaId(String acaId) {
		this.acaId = acaId;
	}

	public String getCompany() {
		return this.company;
	}

	public void setCompany(String company) {
		this.company = company;
	}

	public String getContact() {
		return this.contact;
	}

	public void setContact(String contact) {
		this.contact = contact;
	}

	public String getMobile() {
		return this.mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getPhone() {
		return this.phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getAddress() {
		return this.address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getEmail() {
		return this.email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getArea() {
		return this.area;
	}

	public void setArea(String area) {
		this.area = area;
	}

	public String getAcaDesc() {
		return this.acaDesc;
	}

	public void setAcaDesc(String acaDesc) {
		this.acaDesc = acaDesc;
	}

	public String getAssessner() {
		return this.assessner;
	}

	public void setAssessner(String assessner) {
		this.assessner = assessner;
	}

}