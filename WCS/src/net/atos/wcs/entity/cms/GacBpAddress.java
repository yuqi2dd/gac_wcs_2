package net.atos.wcs.entity.cms;

import java.util.Date;

/**
 * BpAddress entity. @author MyEclipse Persistence Tools
 */

public class GacBpAddress implements java.io.Serializable {

	// Fields

	private GacBpAddressId id;
	private String countryCde;
	private String stateCde;
	private String addressTypeCde;
	private String cityCde;
	private String streetTypeCde;
	private String streetNme;
	private String postalCde;
	private String buildingNme;
	private String streetNbr;
	private String unitNbr;
	private String pobInd;
	private String pobAdd;
	private Integer stayInYy;
	private Integer stayInMm;
	private Date executionDte;
	private String insertedBy;
	private String attentionToNme;
	private String streetAddressDsc;
	private String internationalAddressInd;
	private String tambornDscMlg;
	private String amphurDscMlg;
	private String addressSts;
	private Date livingFromDte;

	// Constructors

	/** default constructor */
	public GacBpAddress() {
	}

	/** minimal constructor */
	public GacBpAddress(GacBpAddressId id) {
		this.id = id;
	}

	// Property accessors

	public GacBpAddressId getId() {
		return this.id;
	}

	public void setId(GacBpAddressId id) {
		this.id = id;
	}

	public String getCountryCde() {
		return countryCde;
	}

	public void setCountryCde(String countryCde) {
		this.countryCde = countryCde;
	}

	public String getStateCde() {
		return stateCde;
	}

	public void setStateCde(String stateCde) {
		this.stateCde = stateCde;
	}

	public String getAddressTypeCde() {
		return addressTypeCde;
	}

	public void setAddressTypeCde(String addressTypeCde) {
		this.addressTypeCde = addressTypeCde;
	}

	public String getCityCde() {
		return cityCde;
	}

	public void setCityCde(String cityCde) {
		this.cityCde = cityCde;
	}

	public String getStreetTypeCde() {
		return this.streetTypeCde;
	}

	public void setStreetTypeCde(String streetTypeCde) {
		this.streetTypeCde = streetTypeCde;
	}

	public String getStreetNme() {
		return this.streetNme;
	}

	public void setStreetNme(String streetNme) {
		this.streetNme = streetNme;
	}

	public String getPostalCde() {
		return this.postalCde;
	}

	public void setPostalCde(String postalCde) {
		this.postalCde = postalCde;
	}

	public String getBuildingNme() {
		return this.buildingNme;
	}

	public void setBuildingNme(String buildingNme) {
		this.buildingNme = buildingNme;
	}

	public String getStreetNbr() {
		return this.streetNbr;
	}

	public void setStreetNbr(String streetNbr) {
		this.streetNbr = streetNbr;
	}

	public String getUnitNbr() {
		return this.unitNbr;
	}

	public void setUnitNbr(String unitNbr) {
		this.unitNbr = unitNbr;
	}

	public String getPobInd() {
		return this.pobInd;
	}

	public void setPobInd(String pobInd) {
		this.pobInd = pobInd;
	}

	public String getPobAdd() {
		return this.pobAdd;
	}

	public void setPobAdd(String pobAdd) {
		this.pobAdd = pobAdd;
	}

	public Integer getStayInYy() {
		return this.stayInYy;
	}

	public void setStayInYy(Integer stayInYy) {
		this.stayInYy = stayInYy;
	}

	public Integer getStayInMm() {
		return this.stayInMm;
	}

	public void setStayInMm(Integer stayInMm) {
		this.stayInMm = stayInMm;
	}

	public Date getExecutionDte() {
		return this.executionDte;
	}

	public void setExecutionDte(Date executionDte) {
		this.executionDte = executionDte;
	}

	public String getInsertedBy() {
		return this.insertedBy;
	}

	public void setInsertedBy(String insertedBy) {
		this.insertedBy = insertedBy;
	}

	public String getAttentionToNme() {
		return this.attentionToNme;
	}

	public void setAttentionToNme(String attentionToNme) {
		this.attentionToNme = attentionToNme;
	}

	public String getStreetAddressDsc() {
		return this.streetAddressDsc;
	}

	public void setStreetAddressDsc(String streetAddressDsc) {
		this.streetAddressDsc = streetAddressDsc;
	}

	public String getInternationalAddressInd() {
		return this.internationalAddressInd;
	}

	public void setInternationalAddressInd(String internationalAddressInd) {
		this.internationalAddressInd = internationalAddressInd;
	}

	public String getTambornDscMlg() {
		return this.tambornDscMlg;
	}

	public void setTambornDscMlg(String tambornDscMlg) {
		this.tambornDscMlg = tambornDscMlg;
	}

	public String getAmphurDscMlg() {
		return this.amphurDscMlg;
	}

	public void setAmphurDscMlg(String amphurDscMlg) {
		this.amphurDscMlg = amphurDscMlg;
	}

	public String getAddressSts() {
		return this.addressSts;
	}

	public void setAddressSts(String addressSts) {
		this.addressSts = addressSts;
	}

	public Date getLivingFromDte() {
		return this.livingFromDte;
	}

	public void setLivingFromDte(Date livingFromDte) {
		this.livingFromDte = livingFromDte;
	}

}