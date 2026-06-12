package net.atos.wcs.entity.cms;

import java.math.BigDecimal;
import java.util.Date;

/**
 * BpIndividual entity. @author MyEclipse Persistence Tools
 */

public class GacBpIndividual implements java.io.Serializable {

	// Fields

	private long businessPartnerId;
	private String titleCde;
	private String creditRatingCde;
	private String maritalStatusCde;
	private String externalBpNbr;
	private String industryTypeCde;
	private String industrySubtypeCde;
	private String firstNme;
	private String middleNme;
	private String lastNme;
	private String licenseNbr;
	private Date dobDte;
	private Date licenseExpiryDte;
	private String dependentMsr;
	private String privacyActInd;
	private String genderSts;
	private String passportNbr;
	private String nidNbr;
	private String activateInd;
	private String taxRegistrationInd;
	private Date executionDte;
	private String declarationInd;
	private Date creationDte;
	private String insertedBy;
	private String suedInd;
	private String vipInd;
	private String taxNbr;
	private String withholdingTaxInd;
	private String deceasedInd;
	private String loanGradeCde;
	private String driverRatingCde;
	private String sapAccountNbr;
	private String firstNmeMlg;
	private String middleNmeMlg;
	private String lastNmeMlg;
	private String idTypeCde;
	private String nationalityCde;
	private String hokouCde;
	private BigDecimal investmentAmt;
	private Double investmentRatio;
	private String investmentTypeCde;
	private Date idCardexpiryDte;
	private Date idCardissueDte;
	private String educationCde;
	private String employmentTypeCde;
	private String occupationTypeCde;
	private String staffInd;
	private Date vipFromDte;
	private Date vipToDte;
	private String weChatNbr;

	// Constructors

	/** default constructor */
	public GacBpIndividual() {
	}

	/** minimal constructor */
	// Property accessors

	public long getBusinessPartnerId() {
		return this.businessPartnerId;
	}

	public void setBusinessPartnerId(long businessPartnerId) {
		this.businessPartnerId = businessPartnerId;
	}


	public String getTitleCde() {
		return this.titleCde;
	}

	public void setTitleCde(String titleCde) {
		this.titleCde = titleCde;
	}

	public String getCreditRatingCde() {
		return this.creditRatingCde;
	}

	public void setCreditRatingCde(String creditRatingCde) {
		this.creditRatingCde = creditRatingCde;
	}

	public String getMaritalStatusCde() {
		return this.maritalStatusCde;
	}

	public void setMaritalStatusCde(String maritalStatusCde) {
		this.maritalStatusCde = maritalStatusCde;
	}

	public String getExternalBpNbr() {
		return this.externalBpNbr;
	}

	public void setExternalBpNbr(String externalBpNbr) {
		this.externalBpNbr = externalBpNbr;
	}

	public String getIndustryTypeCde() {
		return this.industryTypeCde;
	}

	public void setIndustryTypeCde(String industryTypeCde) {
		this.industryTypeCde = industryTypeCde;
	}

	public String getIndustrySubtypeCde() {
		return this.industrySubtypeCde;
	}

	public void setIndustrySubtypeCde(String industrySubtypeCde) {
		this.industrySubtypeCde = industrySubtypeCde;
	}

	public String getFirstNme() {
		return this.firstNme;
	}

	public void setFirstNme(String firstNme) {
		this.firstNme = firstNme;
	}

	public String getMiddleNme() {
		return this.middleNme;
	}

	public void setMiddleNme(String middleNme) {
		this.middleNme = middleNme;
	}

	public String getLastNme() {
		return this.lastNme;
	}

	public void setLastNme(String lastNme) {
		this.lastNme = lastNme;
	}

	public String getLicenseNbr() {
		return this.licenseNbr;
	}

	public void setLicenseNbr(String licenseNbr) {
		this.licenseNbr = licenseNbr;
	}

	public Date getDobDte() {
		return this.dobDte;
	}

	public void setDobDte(Date dobDte) {
		this.dobDte = dobDte;
	}

	public Date getLicenseExpiryDte() {
		return this.licenseExpiryDte;
	}

	public void setLicenseExpiryDte(Date licenseExpiryDte) {
		this.licenseExpiryDte = licenseExpiryDte;
	}

	public String getDependentMsr() {
		return this.dependentMsr;
	}

	public void setDependentMsr(String dependentMsr) {
		this.dependentMsr = dependentMsr;
	}

	public String getPrivacyActInd() {
		return this.privacyActInd;
	}

	public void setPrivacyActInd(String privacyActInd) {
		this.privacyActInd = privacyActInd;
	}

	public String getGenderSts() {
		return this.genderSts;
	}

	public void setGenderSts(String genderSts) {
		this.genderSts = genderSts;
	}

	public String getPassportNbr() {
		return this.passportNbr;
	}

	public void setPassportNbr(String passportNbr) {
		this.passportNbr = passportNbr;
	}

	public String getNidNbr() {
		return this.nidNbr;
	}

	public void setNidNbr(String nidNbr) {
		this.nidNbr = nidNbr;
	}

	public String getActivateInd() {
		return this.activateInd;
	}

	public void setActivateInd(String activateInd) {
		this.activateInd = activateInd;
	}

	public String getTaxRegistrationInd() {
		return this.taxRegistrationInd;
	}

	public void setTaxRegistrationInd(String taxRegistrationInd) {
		this.taxRegistrationInd = taxRegistrationInd;
	}

	public Date getExecutionDte() {
		return this.executionDte;
	}

	public void setExecutionDte(Date executionDte) {
		this.executionDte = executionDte;
	}

	public String getDeclarationInd() {
		return this.declarationInd;
	}

	public void setDeclarationInd(String declarationInd) {
		this.declarationInd = declarationInd;
	}

	public Date getCreationDte() {
		return this.creationDte;
	}

	public void setCreationDte(Date creationDte) {
		this.creationDte = creationDte;
	}

	public String getInsertedBy() {
		return this.insertedBy;
	}

	public void setInsertedBy(String insertedBy) {
		this.insertedBy = insertedBy;
	}

	public String getSuedInd() {
		return this.suedInd;
	}

	public void setSuedInd(String suedInd) {
		this.suedInd = suedInd;
	}

	public String getVipInd() {
		return this.vipInd;
	}

	public void setVipInd(String vipInd) {
		this.vipInd = vipInd;
	}

	public String getTaxNbr() {
		return this.taxNbr;
	}

	public void setTaxNbr(String taxNbr) {
		this.taxNbr = taxNbr;
	}

	public String getWithholdingTaxInd() {
		return this.withholdingTaxInd;
	}

	public void setWithholdingTaxInd(String withholdingTaxInd) {
		this.withholdingTaxInd = withholdingTaxInd;
	}

	public String getDeceasedInd() {
		return this.deceasedInd;
	}

	public void setDeceasedInd(String deceasedInd) {
		this.deceasedInd = deceasedInd;
	}

	public String getLoanGradeCde() {
		return this.loanGradeCde;
	}

	public void setLoanGradeCde(String loanGradeCde) {
		this.loanGradeCde = loanGradeCde;
	}

	public String getDriverRatingCde() {
		return this.driverRatingCde;
	}

	public void setDriverRatingCde(String driverRatingCde) {
		this.driverRatingCde = driverRatingCde;
	}

	public String getSapAccountNbr() {
		return this.sapAccountNbr;
	}

	public void setSapAccountNbr(String sapAccountNbr) {
		this.sapAccountNbr = sapAccountNbr;
	}

	public String getFirstNmeMlg() {
		return this.firstNmeMlg;
	}

	public void setFirstNmeMlg(String firstNmeMlg) {
		this.firstNmeMlg = firstNmeMlg;
	}

	public String getMiddleNmeMlg() {
		return this.middleNmeMlg;
	}

	public void setMiddleNmeMlg(String middleNmeMlg) {
		this.middleNmeMlg = middleNmeMlg;
	}

	public String getLastNmeMlg() {
		return this.lastNmeMlg;
	}

	public void setLastNmeMlg(String lastNmeMlg) {
		this.lastNmeMlg = lastNmeMlg;
	}

	public String getIdTypeCde() {
		return this.idTypeCde;
	}

	public void setIdTypeCde(String idTypeCde) {
		this.idTypeCde = idTypeCde;
	}

	public String getNationalityCde() {
		return this.nationalityCde;
	}

	public void setNationalityCde(String nationalityCde) {
		this.nationalityCde = nationalityCde;
	}

	public String getHokouCde() {
		return this.hokouCde;
	}

	public void setHokouCde(String hokouCde) {
		this.hokouCde = hokouCde;
	}

	public BigDecimal getInvestmentAmt() {
		return this.investmentAmt;
	}

	public void setInvestmentAmt(BigDecimal investmentAmt) {
		this.investmentAmt = investmentAmt;
	}

	public Double getInvestmentRatio() {
		return this.investmentRatio;
	}

	public void setInvestmentRatio(Double investmentRatio) {
		this.investmentRatio = investmentRatio;
	}

	public String getInvestmentTypeCde() {
		return this.investmentTypeCde;
	}

	public void setInvestmentTypeCde(String investmentTypeCde) {
		this.investmentTypeCde = investmentTypeCde;
	}

	public Date getIdCardexpiryDte() {
		return this.idCardexpiryDte;
	}

	public void setIdCardexpiryDte(Date idCardexpiryDte) {
		this.idCardexpiryDte = idCardexpiryDte;
	}

	public Date getIdCardissueDte() {
		return this.idCardissueDte;
	}

	public void setIdCardissueDte(Date idCardissueDte) {
		this.idCardissueDte = idCardissueDte;
	}

	public String getEducationCde() {
		return this.educationCde;
	}

	public void setEducationCde(String educationCde) {
		this.educationCde = educationCde;
	}

	public String getEmploymentTypeCde() {
		return this.employmentTypeCde;
	}

	public void setEmploymentTypeCde(String employmentTypeCde) {
		this.employmentTypeCde = employmentTypeCde;
	}

	public String getOccupationTypeCde() {
		return this.occupationTypeCde;
	}

	public void setOccupationTypeCde(String occupationTypeCde) {
		this.occupationTypeCde = occupationTypeCde;
	}

	public String getStaffInd() {
		return this.staffInd;
	}

	public void setStaffInd(String staffInd) {
		this.staffInd = staffInd;
	}

	public Date getVipFromDte() {
		return this.vipFromDte;
	}

	public void setVipFromDte(Date vipFromDte) {
		this.vipFromDte = vipFromDte;
	}

	public Date getVipToDte() {
		return this.vipToDte;
	}

	public void setVipToDte(Date vipToDte) {
		this.vipToDte = vipToDte;
	}

	public String getWeChatNbr() {
		return this.weChatNbr;
	}

	public void setWeChatNbr(String weChatNbr) {
		this.weChatNbr = weChatNbr;
	}

}