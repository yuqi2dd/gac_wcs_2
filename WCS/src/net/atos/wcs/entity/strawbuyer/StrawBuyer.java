package net.atos.wcs.entity.strawbuyer;

import java.util.UUID;

/**
 * StrawBuyer entity. @author MyEclipse Persistence Tools
 */

public class StrawBuyer implements java.io.Serializable {

	// Fields

	private String strawbuyerId;
	private String caseId;
	private String hasStrawbuyer;
	private String strawbuyerName;
	private String strawbuyerIdNumber;
	private String strawbuyerContactPhone;
	private String strawbuyerResidentialAddress;
	private String strawbuyerWorkAddress;
	private String strawbuyerUnitAddress;

	// Constructors

	/** default constructor */
	public StrawBuyer() {
		this.strawbuyerId = UUID.randomUUID().toString().replaceAll("-", "");
	}

	/** full constructor */
	public StrawBuyer(String caseId, String hasStrawbuyer,
			String strawbuyerName, String strawbuyerIdNumber,
			String strawbuyerContactPhone, String strawbuyerResidentialAddress,
			String strawbuyerWorkAddress, String strawbuyerUnitAddress) {
		this.caseId = caseId;
		this.hasStrawbuyer = hasStrawbuyer;
		this.strawbuyerName = strawbuyerName;
		this.strawbuyerIdNumber = strawbuyerIdNumber;
		this.strawbuyerContactPhone = strawbuyerContactPhone;
		this.strawbuyerResidentialAddress = strawbuyerResidentialAddress;
		this.strawbuyerWorkAddress = strawbuyerWorkAddress;
		this.strawbuyerUnitAddress = strawbuyerUnitAddress;
	}

	// Property accessors

	public String getStrawbuyerId() {
		return this.strawbuyerId;
	}

	public void setStrawbuyerId(String strawbuyerId) {
		this.strawbuyerId = strawbuyerId;
	}

	public String getCaseId() {
		return this.caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public String getHasStrawbuyer() {
		return this.hasStrawbuyer;
	}

	public void setHasStrawbuyer(String hasStrawbuyer) {
		this.hasStrawbuyer = hasStrawbuyer;
	}

	public String getStrawbuyerName() {
		return this.strawbuyerName;
	}

	public void setStrawbuyerName(String strawbuyerName) {
		this.strawbuyerName = strawbuyerName;
	}

	public String getStrawbuyerIdNumber() {
		return this.strawbuyerIdNumber;
	}

	public void setStrawbuyerIdNumber(String strawbuyerIdNumber) {
		this.strawbuyerIdNumber = strawbuyerIdNumber;
	}

	public String getStrawbuyerContactPhone() {
		return this.strawbuyerContactPhone;
	}

	public void setStrawbuyerContactPhone(String strawbuyerContactPhone) {
		this.strawbuyerContactPhone = strawbuyerContactPhone;
	}

	public String getStrawbuyerResidentialAddress() {
		return this.strawbuyerResidentialAddress;
	}

	public void setStrawbuyerResidentialAddress(
			String strawbuyerResidentialAddress) {
		this.strawbuyerResidentialAddress = strawbuyerResidentialAddress;
	}

	public String getStrawbuyerWorkAddress() {
		return this.strawbuyerWorkAddress;
	}

	public void setStrawbuyerWorkAddress(String strawbuyerWorkAddress) {
		this.strawbuyerWorkAddress = strawbuyerWorkAddress;
	}

	public String getStrawbuyerUnitAddress() {
		return this.strawbuyerUnitAddress;
	}

	public void setStrawbuyerUnitAddress(String strawbuyerUnitAddress) {
		this.strawbuyerUnitAddress = strawbuyerUnitAddress;
	}

}