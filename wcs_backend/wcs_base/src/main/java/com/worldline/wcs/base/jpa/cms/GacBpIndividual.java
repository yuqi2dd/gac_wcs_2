package com.worldline.wcs.base.jpa.cms;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "BP_INDIVIDUAL")
public class GacBpIndividual {

    @Id
    @Column(name = "BUSINESS_PARTNER_ID")
    private Long businessPartnerId;

    @Column(name = "TITLE_CDE", length = 5)
    private String titleCde;

    @Column(name = "CREDIT_RATING_CDE", length = 5)
    private String creditRatingCde;

    @Column(name = "MARITAL_STATUS_CDE", length = 5)
    private String maritalStatusCde;

    @Column(name = "EXTERNAL_BP_NBR", length = 20)
    private String externalBpNbr;

    @Column(name = "INDUSTRY_TYPE_CDE", length = 5)
    private String industryTypeCde;

    @Column(name = "INDUSTRY_SUBTYPE_CDE", length = 5)
    private String industrySubtypeCde;

    @Column(name = "FIRST_NME", length = 100)
    private String firstNme;

    @Column(name = "MIDDLE_NME", length = 100)
    private String middleNme;

    @Column(name = "LAST_NME", length = 100)
    private String lastNme;

    @Column(name = "LICENSE_NBR", length = 50)
    private String licenseNbr;

    @Temporal(TemporalType.DATE)
    @Column(name = "DOB_DTE")
    private Date dobDte;

    @Temporal(TemporalType.DATE)
    @Column(name = "LICENSE_EXPIRY_DTE")
    private Date licenseExpiryDte;

    @Column(name = "DEPENDENT_MSR", length = 4)
    private String dependentMsr;

    @Column(name = "PRIVACY_ACT_IND", length = 1)
    private String privacyActInd;

    @Column(name = "GENDER_STS", length = 1)
    private String genderSts;

    @Column(name = "PASSPORT_NBR", length = 50)
    private String passportNbr;

    @Column(name = "NID_NBR", length = 20)
    private String nidNbr;

    @Column(name = "ACTIVATE_IND", length = 1)
    private String activateInd;

    @Column(name = "TAX_REGISTRATION_IND", length = 1)
    private String taxRegistrationInd;

    @Temporal(TemporalType.DATE)
    @Column(name = "EXECUTION_DTE")
    private Date executionDte;

    @Column(name = "DECLARATION_IND", length = 1)
    private String declarationInd;

    @Temporal(TemporalType.DATE)
    @Column(name = "CREATION_DTE")
    private Date creationDte;

    @Column(name = "INSERTED_BY", length = 20)
    private String insertedBy;

    @Column(name = "SUED_IND", length = 1)
    private String suedInd;

    @Column(name = "VIP_IND", length = 1)
    private String vipInd;

    @Column(name = "TAX_NBR", length = 20)
    private String taxNbr;

    @Column(name = "WITHHOLDING_TAX_IND", length = 1)
    private String withholdingTaxInd;

    @Column(name = "DECEASED_IND", length = 1)
    private String deceasedInd;

    @Column(name = "LOAN_GRADE_CDE", length = 5)
    private String loanGradeCde;

    @Column(name = "DRIVER_RATING_CDE", length = 5)
    private String driverRatingCde;

    @Column(name = "SAP_ACCOUNT_NBR", length = 20)
    private String sapAccountNbr;

    @Column(name = "FIRST_NME_MLG")
    private String firstNmeMlg;

    @Column(name = "MIDDLE_NME_MLG", length = 510)
    private String middleNmeMlg;

    @Column(name = "LAST_NME_MLG", length = 510)
    private String lastNmeMlg;

    @Column(name = "ID_TYPE_CDE", length = 5)
    private String idTypeCde;

    @Column(name = "NATIONALITY_CDE", length = 5)
    private String nationalityCde;

    @Column(name = "HOKOU_CDE", length = 5)
    private String hokouCde;

    @Column(name = "INVESTMENT_AMT", precision = 18, scale = 5)
    private BigDecimal investmentAmt;

@Column(name = "INVESTMENT_RATIO")
    private Double investmentRatio;

    @Column(name = "INVESTMENT_TYPE_CDE", length = 5)
    private String investmentTypeCde;

    @Temporal(TemporalType.DATE)
    @Column(name = "ID_CARDEXPIRY_DTE")
    private Date idCardexpiryDte;

    @Temporal(TemporalType.DATE)
    @Column(name = "ID_CARDISSUE_DTE")
    private Date idCardissueDte;

    @Column(name = "EDUCATION_CDE", length = 5)
    private String educationCde;

    @Column(name = "EMPLOYMENT_TYPE_CDE", length = 5)
    private String employmentTypeCde;

    @Column(name = "OCCUPATION_TYPE_CDE", length = 5)
    private String occupationTypeCde;

    @Column(name = "STAFF_IND", length = 1)
    private String staffInd;

    @Temporal(TemporalType.DATE)
    @Column(name = "VIP_FROM_DTE")
    private Date vipFromDte;

    @Temporal(TemporalType.DATE)
    @Column(name = "VIP_TO_DTE")
    private Date vipToDte;

    @Column(name = "WE_CHAT_NBR", length = 20)
    private String weChatNbr;

    public Long getBusinessPartnerId() {
        return businessPartnerId;
    }

    public void setBusinessPartnerId(Long businessPartnerId) {
        this.businessPartnerId = businessPartnerId;
    }

    public String getTitleCde() {
        return titleCde;
    }

    public void setTitleCde(String titleCde) {
        this.titleCde = titleCde;
    }

    public String getCreditRatingCde() {
        return creditRatingCde;
    }

    public void setCreditRatingCde(String creditRatingCde) {
        this.creditRatingCde = creditRatingCde;
    }

    public String getMaritalStatusCde() {
        return maritalStatusCde;
    }

    public void setMaritalStatusCde(String maritalStatusCde) {
        this.maritalStatusCde = maritalStatusCde;
    }

    public String getExternalBpNbr() {
        return externalBpNbr;
    }

    public void setExternalBpNbr(String externalBpNbr) {
        this.externalBpNbr = externalBpNbr;
    }

    public String getIndustryTypeCde() {
        return industryTypeCde;
    }

    public void setIndustryTypeCde(String industryTypeCde) {
        this.industryTypeCde = industryTypeCde;
    }

    public String getIndustrySubtypeCde() {
        return industrySubtypeCde;
    }

    public void setIndustrySubtypeCde(String industrySubtypeCde) {
        this.industrySubtypeCde = industrySubtypeCde;
    }

    public String getFirstNme() {
        return firstNme;
    }

    public void setFirstNme(String firstNme) {
        this.firstNme = firstNme;
    }

    public String getMiddleNme() {
        return middleNme;
    }

    public void setMiddleNme(String middleNme) {
        this.middleNme = middleNme;
    }

    public String getLastNme() {
        return lastNme;
    }

    public void setLastNme(String lastNme) {
        this.lastNme = lastNme;
    }

    public String getLicenseNbr() {
        return licenseNbr;
    }

    public void setLicenseNbr(String licenseNbr) {
        this.licenseNbr = licenseNbr;
    }

    public Date getDobDte() {
        return dobDte;
    }

    public void setDobDte(Date dobDte) {
        this.dobDte = dobDte;
    }

    public Date getLicenseExpiryDte() {
        return licenseExpiryDte;
    }

    public void setLicenseExpiryDte(Date licenseExpiryDte) {
        this.licenseExpiryDte = licenseExpiryDte;
    }

    public String getDependentMsr() {
        return dependentMsr;
    }

    public void setDependentMsr(String dependentMsr) {
        this.dependentMsr = dependentMsr;
    }

    public String getPrivacyActInd() {
        return privacyActInd;
    }

    public void setPrivacyActInd(String privacyActInd) {
        this.privacyActInd = privacyActInd;
    }

    public String getGenderSts() {
        return genderSts;
    }

    public void setGenderSts(String genderSts) {
        this.genderSts = genderSts;
    }

    public String getPassportNbr() {
        return passportNbr;
    }

    public void setPassportNbr(String passportNbr) {
        this.passportNbr = passportNbr;
    }

    public String getNidNbr() {
        return nidNbr;
    }

    public void setNidNbr(String nidNbr) {
        this.nidNbr = nidNbr;
    }

    public String getActivateInd() {
        return activateInd;
    }

    public void setActivateInd(String activateInd) {
        this.activateInd = activateInd;
    }

    public String getTaxRegistrationInd() {
        return taxRegistrationInd;
    }

    public void setTaxRegistrationInd(String taxRegistrationInd) {
        this.taxRegistrationInd = taxRegistrationInd;
    }

    public Date getExecutionDte() {
        return executionDte;
    }

    public void setExecutionDte(Date executionDte) {
        this.executionDte = executionDte;
    }

    public String getDeclarationInd() {
        return declarationInd;
    }

    public void setDeclarationInd(String declarationInd) {
        this.declarationInd = declarationInd;
    }

    public Date getCreationDte() {
        return creationDte;
    }

    public void setCreationDte(Date creationDte) {
        this.creationDte = creationDte;
    }

    public String getInsertedBy() {
        return insertedBy;
    }

    public void setInsertedBy(String insertedBy) {
        this.insertedBy = insertedBy;
    }

    public String getSuedInd() {
        return suedInd;
    }

    public void setSuedInd(String suedInd) {
        this.suedInd = suedInd;
    }

    public String getVipInd() {
        return vipInd;
    }

    public void setVipInd(String vipInd) {
        this.vipInd = vipInd;
    }

    public String getTaxNbr() {
        return taxNbr;
    }

    public void setTaxNbr(String taxNbr) {
        this.taxNbr = taxNbr;
    }

    public String getWithholdingTaxInd() {
        return withholdingTaxInd;
    }

    public void setWithholdingTaxInd(String withholdingTaxInd) {
        this.withholdingTaxInd = withholdingTaxInd;
    }

    public String getDeceasedInd() {
        return deceasedInd;
    }

    public void setDeceasedInd(String deceasedInd) {
        this.deceasedInd = deceasedInd;
    }

    public String getLoanGradeCde() {
        return loanGradeCde;
    }

    public void setLoanGradeCde(String loanGradeCde) {
        this.loanGradeCde = loanGradeCde;
    }

    public String getDriverRatingCde() {
        return driverRatingCde;
    }

    public void setDriverRatingCde(String driverRatingCde) {
        this.driverRatingCde = driverRatingCde;
    }

    public String getSapAccountNbr() {
        return sapAccountNbr;
    }

    public void setSapAccountNbr(String sapAccountNbr) {
        this.sapAccountNbr = sapAccountNbr;
    }

    public String getFirstNmeMlg() {
        return firstNmeMlg;
    }

    public void setFirstNmeMlg(String firstNmeMlg) {
        this.firstNmeMlg = firstNmeMlg;
    }

    public String getMiddleNmeMlg() {
        return middleNmeMlg;
    }

    public void setMiddleNmeMlg(String middleNmeMlg) {
        this.middleNmeMlg = middleNmeMlg;
    }

    public String getLastNmeMlg() {
        return lastNmeMlg;
    }

    public void setLastNmeMlg(String lastNmeMlg) {
        this.lastNmeMlg = lastNmeMlg;
    }

    public String getIdTypeCde() {
        return idTypeCde;
    }

    public void setIdTypeCde(String idTypeCde) {
        this.idTypeCde = idTypeCde;
    }

    public String getNationalityCde() {
        return nationalityCde;
    }

    public void setNationalityCde(String nationalityCde) {
        this.nationalityCde = nationalityCde;
    }

    public String getHokouCde() {
        return hokouCde;
    }

    public void setHokouCde(String hokouCde) {
        this.hokouCde = hokouCde;
    }

    public BigDecimal getInvestmentAmt() {
        return investmentAmt;
    }

    public void setInvestmentAmt(BigDecimal investmentAmt) {
        this.investmentAmt = investmentAmt;
    }

    public Double getInvestmentRatio() {
        return investmentRatio;
    }

    public void setInvestmentRatio(Double investmentRatio) {
        this.investmentRatio = investmentRatio;
    }

    public String getInvestmentTypeCde() {
        return investmentTypeCde;
    }

    public void setInvestmentTypeCde(String investmentTypeCde) {
        this.investmentTypeCde = investmentTypeCde;
    }

    public Date getIdCardexpiryDte() {
        return idCardexpiryDte;
    }

    public void setIdCardexpiryDte(Date idCardexpiryDte) {
        this.idCardexpiryDte = idCardexpiryDte;
    }

    public Date getIdCardissueDte() {
        return idCardissueDte;
    }

    public void setIdCardissueDte(Date idCardissueDte) {
        this.idCardissueDte = idCardissueDte;
    }

    public String getEducationCde() {
        return educationCde;
    }

    public void setEducationCde(String educationCde) {
        this.educationCde = educationCde;
    }

    public String getEmploymentTypeCde() {
        return employmentTypeCde;
    }

    public void setEmploymentTypeCde(String employmentTypeCde) {
        this.employmentTypeCde = employmentTypeCde;
    }

    public String getOccupationTypeCde() {
        return occupationTypeCde;
    }

    public void setOccupationTypeCde(String occupationTypeCde) {
        this.occupationTypeCde = occupationTypeCde;
    }

    public String getStaffInd() {
        return staffInd;
    }

    public void setStaffInd(String staffInd) {
        this.staffInd = staffInd;
    }

    public Date getVipFromDte() {
        return vipFromDte;
    }

    public void setVipFromDte(Date vipFromDte) {
        this.vipFromDte = vipFromDte;
    }

    public Date getVipToDte() {
        return vipToDte;
    }

    public void setVipToDte(Date vipToDte) {
        this.vipToDte = vipToDte;
    }

    public String getWeChatNbr() {
        return weChatNbr;
    }

    public void setWeChatNbr(String weChatNbr) {
        this.weChatNbr = weChatNbr;
    }
}
