package net.atos.wcs.entity.cms;

import java.util.Date;

/**
 * BpPhone entity. @author MyEclipse Persistence Tools
 */

public class GacBpPhone implements java.io.Serializable {

	// Fields

	private GacBpPhoneId id;
	private String countryCde;
	private String phoneTypeCde;
	private String phoneNbr;
	private String areaCde;
	private Integer addressSeq;
	private String extensionNbr;
	private Date executionDte;
	private String insertedBy;
	private String applicationReportInd;
	private String settlementAuthorityInd;

	// Constructors

	/** default constructor */
	public GacBpPhone() {
	}

	/** minimal constructor */
	public GacBpPhone(GacBpPhoneId id) {
		this.id = id;
	}

	// Property accessors

	public GacBpPhoneId getId() {
		return this.id;
	}

	public void setId(GacBpPhoneId id) {
		this.id = id;
	}

	public String getCountryCde() {
		return countryCde;
	}

	public void setCountryCde(String countryCde) {
		this.countryCde = countryCde;
	}

	public String getPhoneTypeCde() {
		return phoneTypeCde;
	}

	public void setPhoneTypeCde(String phoneTypeCde) {
		this.phoneTypeCde = phoneTypeCde;
	}

	public String getPhoneNbr() {
		return this.phoneNbr;
	}

	public void setPhoneNbr(String phoneNbr) {
		this.phoneNbr = phoneNbr;
	}

	public String getAreaCde() {
		return this.areaCde;
	}

	public void setAreaCde(String areaCde) {
		this.areaCde = areaCde;
	}

	public Integer getAddressSeq() {
		return this.addressSeq;
	}

	public void setAddressSeq(Integer addressSeq) {
		this.addressSeq = addressSeq;
	}

	public String getExtensionNbr() {
		return this.extensionNbr;
	}

	public void setExtensionNbr(String extensionNbr) {
		this.extensionNbr = extensionNbr;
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

	public String getApplicationReportInd() {
		return this.applicationReportInd;
	}

	public void setApplicationReportInd(String applicationReportInd) {
		this.applicationReportInd = applicationReportInd;
	}

	public String getSettlementAuthorityInd() {
		return this.settlementAuthorityInd;
	}

	public void setSettlementAuthorityInd(String settlementAuthorityInd) {
		this.settlementAuthorityInd = settlementAuthorityInd;
	}

}