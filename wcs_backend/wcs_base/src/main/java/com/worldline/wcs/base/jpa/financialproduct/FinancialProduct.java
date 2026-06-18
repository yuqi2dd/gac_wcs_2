package com.worldline.wcs.base.jpa.financialproduct;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "FINANCIAL_PRODUCT")
public class FinancialProduct {

    @Id
    @Column(name = "FINANCIAL_PRODUCT_ID", precision = 22, scale = 0)
    private BigDecimal financialProductId;

    @Column(name = "FINANCIAL_PARAMETER_ID", precision = 22, scale = 0)
    private BigDecimal financialParameterId;

    @Column(name = "LICENSE_TAX_CODE", length = 10)
    private String licenseTaxCode;

    @Column(name = "FP_GROUP_ID", precision = 22, scale = 0)
    private BigDecimal fpGroupId;

    @Column(name = "FUEL_TAX_CODE", length = 10)
    private String fuelTaxCode;

    @Column(name = "SAP_FP_CDE", length = 10)
    private String sapFpCde;

    @Column(name = "COST_CODE", length = 10)
    private String costCode;

    @Column(name = "FINANCIAL_PRODUCT_NME")
    private String financialProductNme;

    @Column(name = "COSTMODEL_CODE", length = 10)
    private String costmodelCode;

    @Column(name = "FINANCIAL_PRODUCT_DSC")
    private String financialProductDsc;

    @Column(name = "MAINTENANCE_PACKAGE_CODE", length = 10)
    private String maintenancePackageCode;

    @Column(name = "PROMOTIONAL_IND", length = 1)
    private String promotionalInd;

    @Column(name = "INSURANCE_PACKAGE_CODE", length = 10)
    private String insurancePackageCode;

    @Column(name = "FIX_VARIABLE_TYP", length = 1)
    private String fixVariableTyp;

    @Column(name = "ASSET_NONASSET_IND", length = 1)
    private String assetNonassetInd;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "VALID_FROM_DTE")
    private Date validFromDte;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "VALID_TO_DTE")
    private Date validToDte;

    @Column(name = "REVISION_FRQ", length = 3)
    private String revisionFrq;

    @Column(name = "EFFECTIVE_FROMDTE_TYP", length = 3)
    private String effectiveFromdteTyp;

    @Column(name = "STRUCTURED_RENTAL_IND", length = 1)
    private String structuredRentalInd;

    @Column(name = "SUBSIDY_ADJUST_TYP", length = 3)
    private String subsidyAdjustTyp;

    @Column(name = "SUBSIDY_AMORTIZATION_MTD", length = 3)
    private String subsidyAmortizationMtd;

    @Column(name = "GENDER_STS", length = 1)
    private String genderSts;

    @Column(name = "FINANCED_COMPANYOWNED_IND", length = 1)
    private String financedCompanyownedInd;

    @Column(name = "ET_ACTAMMORT_MTD", length = 3)
    private String etActammortMtd;

    @Column(name = "ET_NONACTAMMORT_MTD", length = 3)
    private String etNonactammortMtd;

    @Column(name = "PR_ACTAMMORT_MTD", length = 3)
    private String prActammortMtd;

    @Column(name = "PR_NONACTAMMORT_MTD", length = 3)
    private String prNonactammortMtd;

    @Column(name = "ET_ACTREBATE_PCT", precision = 22, scale = 0)
    private BigDecimal etActrebatePct;

    @Column(name = "ET_NONACTREBATE_PCT", precision = 22, scale = 0)
    private BigDecimal etNonactrebatePct;

    @Column(name = "REVIEW_AFTER_MM", precision = 22, scale = 0)
    private BigDecimal reviewAfterMm;

    @Column(name = "PRODUCT_TYP", length = 1)
    private String productTyp;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "EXECUTION_DTE")
    private Date executionDte;

    @Column(name = "OVERDUE_ACT_RTE", precision = 22, scale = 0)
    private BigDecimal overdueActRte;

    @Column(name = "OVERDUE_NONACT_RTE", precision = 22, scale = 0)
    private BigDecimal overdueNonactRte;

    @Column(name = "INSERTED_BY", length = 20)
    private String insertedBy;

    @Column(name = "MINIMUM_REDEMPTION_AMT", precision = 22, scale = 0)
    private BigDecimal minimumRedemptionAmt;

    @Column(name = "MINIMUM_INCOMETRANSFER_AMT", precision = 22, scale = 0)
    private BigDecimal minimumIncometransferAmt;

    @Column(name = "COMMISSION_CALCBASE_TYP", length = 1)
    private String commissionCalcbaseTyp;

    @Column(name = "RENTAL_CALCULATION_MTD", length = 1)
    private String rentalCalculationMtd;

    @Column(name = "DEALER_STATEMENTPLAN_IND", length = 1)
    private String dealerStatementplanInd;

    @Column(name = "SUBSIDY_RECEIPT_TYP", length = 3)
    private String subsidyReceiptTyp;

    @Column(name = "SUBSIDY_APPLICATION_TYP", length = 1)
    private String subsidyApplicationTyp;

    @Column(name = "COMMISSION_AMORTIZATION_MTD", length = 3)
    private String commissionAmortizationMtd;

    @Column(name = "ET_CALCULATION_MTD", length = 3)
    private String etCalculationMtd;

    @Column(name = "AMORTIZATION_MTD", length = 3)
    private String amortizationMtd;

    @Column(name = "RECOVER_UNAMORTCOMM_IND", length = 1)
    private String recoverUnamortcommInd;

    @Column(name = "OVERDUE_MARGIN_RTE", precision = 22, scale = 0)
    private BigDecimal overdueMarginRte;

    @Column(name = "CONTRACT_MINIMUM_TRM", precision = 22, scale = 0)
    private BigDecimal contractMinimumTrm;

    @Column(name = "ET_NONACTCOMM_PCT", precision = 22, scale = 0)
    private BigDecimal etNonactcommPct;

    @Column(name = "ET_NONACTCOMM_AMT", precision = 22, scale = 0)
    private BigDecimal etNonactcommAmt;

    @Column(name = "ET_NONACTNONCOMM_AMT", precision = 22, scale = 0)
    private BigDecimal etNonactnoncommAmt;

    @Column(name = "ET_NONACTNONCOMM_PCT", precision = 22, scale = 0)
    private BigDecimal etNonactnoncommPct;

    @Column(name = "LASTRENTAL_ROUNDING_IND", length = 1)
    private String lastrentalRoundingInd;

    @Column(name = "OVERDUE_NONACTMARGIN_RTE", precision = 22, scale = 0)
    private BigDecimal overdueNonactmarginRte;

    @Column(name = "DEDUCTIBLE_MM", precision = 22, scale = 0)
    private BigDecimal deductibleMm;

    @Column(name = "ET_CUSHION_DD", precision = 22, scale = 0)
    private BigDecimal etCushionDd;

    @Column(name = "RECOVER_UNAMORTCOMM_TYP", length = 1)
    private String recoverUnamortcommTyp;

    @Column(name = "SD_REQUIRED", length = 1)
    private String sdRequired;

    @Column(name = "PREPAIDRENTAL_REQUIRED", length = 1)
    private String prepaidrentalRequired;

    @Column(name = "RV_REQUIRED", length = 1)
    private String rvRequired;

    @Column(name = "RV_CHANGEABLE", length = 1)
    private String rvChangeable;

    @Column(name = "YEARDAYS", precision = 22, scale = 0)
    private BigDecimal yeardays;

    @Column(name = "ACTIVE", length = 1)
    private String active;

    @Column(name = "INSURANCE_REQUIRED", length = 1)
    private String insuranceRequired;

    @Column(name = "MAINTENANCE_REQUIRED", length = 1)
    private String maintenanceRequired;

    @Column(name = "RENTAL_NEGOTIATED", length = 1)
    private String rentalNegotiated;

    @Column(name = "FUELTAX_INCLUDED", length = 1)
    private String fueltaxIncluded;

    @Column(name = "LICENSETAX_INCLUDED", length = 1)
    private String licensetaxIncluded;

    @Column(name = "SUBSIDY_CHANGEABLE", length = 1)
    private String subsidyChangeable;

    @Column(name = "PREPAID_DEPOSIT_REQUIRED", length = 1)
    private String prepaidDepositRequired;

    @Column(name = "DEAL_DAYS", precision = 22, scale = 0)
    private BigDecimal dealDays;

    @Column(name = "FINANCIER_CODE", length = 2)
    private String financierCode;

    @Column(name = "INCOME_CALCULATION_TYP", length = 1)
    private String incomeCalculationTyp;

    @Column(name = "MAXIMUM_SUBSIDY_STS", length = 1)
    private String maximumSubsidySts;

    @Column(name = "MAXIMUM_SUBSIDY_AMT", precision = 22, scale = 0)
    private BigDecimal maximumSubsidyAmt;

    @Column(name = "MAXIMUM_SUBSIDYCONTRACT_MSR", precision = 22, scale = 0)
    private BigDecimal maximumSubsidycontractMsr;

    @Column(name = "SUBSIDY_PREFERENCE_STS", length = 1)
    private String subsidyPreferenceSts;

    @Column(name = "SUBSIDY_FIX_STS", length = 1)
    private String subsidyFixSts;

    @Column(name = "AUTO_NONAUTO_STS", length = 1)
    private String autoNonautoSts;

    @Column(name = "LEASE_TYP", length = 1)
    private String leaseTyp;

    @Column(name = "RENT_ASINCOME_IND", length = 1)
    private String rentAsincomeInd;

    @Column(name = "ET_FEEAMORTIZATION_MTD", length = 3)
    private String etFeeamortizationMtd;

    @Column(name = "REFERENCE_TRM", length = 30)
    private String referenceTrm;

    @Column(name = "REVS_FINANCE_TYPE_CDE", length = 1)
    private String revsFinanceTypeCde;

    @Column(name = "REGULATION_IND", length = 1)
    private String regulationInd;

    @Column(name = "ZERO_INTERESTRTE_IND", length = 1)
    private String zeroInterestrteInd;

    @Column(name = "FPP_CODE", length = 10)
    private String fppCode;

    @Column(name = "IRATE_MIN", precision = 22, scale = 0)
    private BigDecimal irateMin;

    @Column(name = "IRATE_MAX", precision = 22, scale = 0)
    private BigDecimal irateMax;

    @Column(name = "IRATE_DEFAULT", precision = 22, scale = 0)
    private BigDecimal irateDefault;

    @Column(name = "PS_FLAG", length = 1)
    private String psFlag;

    @Column(name = "LMS_PRODUCT_ID", precision = 22, scale = 0)
    private BigDecimal lmsProductId;

    @Column(name = "GST_EARLYPAYOUT_IND", length = 1)
    private String gstEarlypayoutInd;

    @Column(name = "GST_RVEXCLUSIVE_IND", length = 1)
    private String gstRvexclusiveInd;

    @Column(name = "RV_GST_IND", length = 1)
    private String rvGstInd;

    @Column(name = "REDUCE_ETPENALTY_AMT", precision = 22, scale = 0)
    private BigDecimal reduceEtpenaltyAmt;

    @Column(name = "FREE_MANUALALLOCATION_IND", length = 1)
    private String freeManualallocationInd;

    @Column(name = "DOWN_PAYMENT_PCT", precision = 22, scale = 0)
    private BigDecimal downPaymentPct;

    @Column(name = "DOWN_PAYMENT_AMT", precision = 22, scale = 0)
    private BigDecimal downPaymentAmt;

    @Column(name = "RETAIL_PRICE_AMT", precision = 22, scale = 0)
    private BigDecimal retailPriceAmt;

    @Column(name = "RV_PCT", precision = 22, scale = 0)
    private BigDecimal rvPct;

    @Column(name = "FV_PCT", precision = 22, scale = 0)
    private BigDecimal fvPct;

    @Column(name = "FV_AMT", precision = 22, scale = 0)
    private BigDecimal fvAmt;

    @Column(name = "FINANCIAL_TYP", length = 4)
    private String financialTyp;

    @Column(name = "MILEAGE_KM_MSR", precision = 22, scale = 0)
    private BigDecimal mileageKmMsr;

    @Column(name = "MILEAGE_ALLOWANCE_AMT", precision = 22, scale = 0)
    private BigDecimal mileageAllowanceAmt;

    @Column(name = "ASSET_CONDITION_TYP", length = 4)
    private String assetConditionTyp;

    @Column(name = "MANUFACTURER_YY", length = 4)
    private String manufacturerYy;

    @Column(name = "DEALER_SUBSIDY_PCT", precision = 22, scale = 0)
    private BigDecimal dealerSubsidyPct;

    @Column(name = "DEALER_SUBSIDY_AMT", precision = 22, scale = 0)
    private BigDecimal dealerSubsidyAmt;

    @Column(name = "MANUFACTURER_SUBSIDY_PCT", precision = 22, scale = 0)
    private BigDecimal manufacturerSubsidyPct;

    @Column(name = "MANUFACTURER_SUBSIDY_AMT", precision = 22, scale = 0)
    private BigDecimal manufacturerSubsidyAmt;

    @Column(name = "RV_AMT", precision = 22, scale = 0)
    private BigDecimal rvAmt;

    @Column(name = "DEALER_COMMISSION_PCT", precision = 22, scale = 0)
    private BigDecimal dealerCommissionPct;

    @Column(name = "DCLT_COMMISSION_PCT", precision = 22, scale = 0)
    private BigDecimal dcltCommissionPct;

    @Column(name = "ASSET_MAKE_CDE", length = 5)
    private String assetMakeCde;

    @Column(name = "ASSET_MODEL_CDE", length = 5)
    private String assetModelCde;

    @Column(name = "INTEREST_MARGIN_IND", length = 1)
    private String interestMarginInd;

    @Column(name = "NFA_VOLCOMM_IND", length = 1)
    private String nfaVolcommInd;

    @Column(name = "COMMISSION_SUBSIDY_IND", length = 1)
    private String commissionSubsidyInd;

    @Column(name = "CONTRACT_TRM", precision = 22, scale = 0)
    private BigDecimal contractTrm;

    @Column(name = "INTEREST_RTE", precision = 22, scale = 0)
    private BigDecimal interestRte;

    @Column(name = "OWNERSHIP_TRANSFER_IND", length = 1)
    private String ownershipTransferInd;

    @Column(name = "OWNERSHIP_TRANSFER_DD", precision = 22, scale = 0)
    private BigDecimal ownershipTransferDd;

    @Column(name = "WITHHOLDING_TAX_IND", length = 1)
    private String withholdingTaxInd;

    @Column(name = "EXCEPTIONRATE_LIMIT_MSR", precision = 22, scale = 0)
    private BigDecimal exceptionrateLimitMsr;

    @Column(name = "IMMEDIATE_RENTALMODIFY_IND", length = 1)
    private String immediateRentalmodifyInd;

    @Column(name = "FUTURE_VALUE_TYP", length = 1)
    private String futureValueTyp;

    @Column(name = "IMEDIATE_RENTALMODIFICATION_DD", precision = 22, scale = 0)
    private BigDecimal imediateRentalmodificationDd;

    @Column(name = "BASERATE_PRIORITY_TYP", length = 1)
    private String baseratePriorityTyp;

    @Column(name = "OD_CALCBASE_STS", length = 1)
    private String odCalcbaseSts;

    @Column(name = "OD_INTEREST_PCT", precision = 22, scale = 0)
    private BigDecimal odInterestPct;

    @Column(name = "COMMISSION_RTE", precision = 22, scale = 0)
    private BigDecimal commissionRte;

    @Column(name = "USEDCAR_COMM_PCT", precision = 22, scale = 0)
    private BigDecimal usedcarCommPct;

    @Column(name = "LIST_CARPRICE_IND", length = 1)
    private String listCarpriceInd;

    @Column(name = "INTEREST_RTE_IND", length = 1)
    private String interestRteInd;

    @Column(name = "ZERO_RENTAL_IND", length = 1)
    private String zeroRentalInd;

    @Column(name = "EQUAL_PRINCIPAL_IND", length = 1)
    private String equalPrincipalInd;

    @Column(name = "NO_OFZERO_RENTAL", precision = 22, scale = 0)
    private BigDecimal noOfzeroRental;

    @Column(name = "STRUCTURED_RENTAL_TYP", length = 1)
    private String structuredRentalTyp;

    @Column(name = "FLEET_COMP_INDIV_IND", length = 1)
    private String fleetCompIndivInd;

    @Column(name = "GRACE_PERIOD", precision = 22, scale = 0)
    private BigDecimal gracePeriod;

    @Column(name = "AUTO_LOAN_IND", length = 1)
    private String autoLoanInd;

    @Column(name = "PRODUCT_AREA_TYP", length = 5)
    private String productAreaTyp;

    @Column(name = "RESTRUCTURE_FIXTOVAR_IND", length = 1)
    private String restructureFixtovarInd;

    @Column(name = "RESTRUCTURE_ODINTEREST_IND", length = 1)
    private String restructureOdinterestInd;

    @Column(name = "RESTRUCTURE_ODRATE_TYP", length = 1)
    private String restructureOdrateTyp;

    @Column(name = "RESTRUCTURE_ODINTEREST_PCT", precision = 22, scale = 0)
    private BigDecimal restructureOdinterestPct;

    @Column(name = "HANDLING_FEE_IND", length = 1)
    private String handlingFeeInd;

    @Column(name = "OVERDUE_RATE_TYP", length = 1)
    private String overdueRateTyp;

    @Column(name = "GL_FP_CDE", length = 25)
    private String glFpCde;

    @Column(name = "SOURCE_CODE", length = 20)
    private String sourceCode;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ETL_DATE")
    private Date etlDate;

    public BigDecimal getFinancialProductId() {
        return financialProductId;
    }

    public void setFinancialProductId(BigDecimal financialProductId) {
        this.financialProductId = financialProductId;
    }

    public BigDecimal getFinancialParameterId() {
        return financialParameterId;
    }

    public void setFinancialParameterId(BigDecimal financialParameterId) {
        this.financialParameterId = financialParameterId;
    }

    public String getLicenseTaxCode() {
        return licenseTaxCode;
    }

    public void setLicenseTaxCode(String licenseTaxCode) {
        this.licenseTaxCode = licenseTaxCode;
    }

    public BigDecimal getFpGroupId() {
        return fpGroupId;
    }

    public void setFpGroupId(BigDecimal fpGroupId) {
        this.fpGroupId = fpGroupId;
    }

    public String getFuelTaxCode() {
        return fuelTaxCode;
    }

    public void setFuelTaxCode(String fuelTaxCode) {
        this.fuelTaxCode = fuelTaxCode;
    }

    public String getSapFpCde() {
        return sapFpCde;
    }

    public void setSapFpCde(String sapFpCde) {
        this.sapFpCde = sapFpCde;
    }

    public String getCostCode() {
        return costCode;
    }

    public void setCostCode(String costCode) {
        this.costCode = costCode;
    }

    public String getFinancialProductNme() {
        return financialProductNme;
    }

    public void setFinancialProductNme(String financialProductNme) {
        this.financialProductNme = financialProductNme;
    }

    public String getCostmodelCode() {
        return costmodelCode;
    }

    public void setCostmodelCode(String costmodelCode) {
        this.costmodelCode = costmodelCode;
    }

    public String getFinancialProductDsc() {
        return financialProductDsc;
    }

    public void setFinancialProductDsc(String financialProductDsc) {
        this.financialProductDsc = financialProductDsc;
    }

    public String getMaintenancePackageCode() {
        return maintenancePackageCode;
    }

    public void setMaintenancePackageCode(String maintenancePackageCode) {
        this.maintenancePackageCode = maintenancePackageCode;
    }

    public String getPromotionalInd() {
        return promotionalInd;
    }

    public void setPromotionalInd(String promotionalInd) {
        this.promotionalInd = promotionalInd;
    }

    public String getInsurancePackageCode() {
        return insurancePackageCode;
    }

    public void setInsurancePackageCode(String insurancePackageCode) {
        this.insurancePackageCode = insurancePackageCode;
    }

    public String getFixVariableTyp() {
        return fixVariableTyp;
    }

    public void setFixVariableTyp(String fixVariableTyp) {
        this.fixVariableTyp = fixVariableTyp;
    }

    public String getAssetNonassetInd() {
        return assetNonassetInd;
    }

    public void setAssetNonassetInd(String assetNonassetInd) {
        this.assetNonassetInd = assetNonassetInd;
    }

    public Date getValidFromDte() {
        return validFromDte;
    }

    public void setValidFromDte(Date validFromDte) {
        this.validFromDte = validFromDte;
    }

    public Date getValidToDte() {
        return validToDte;
    }

    public void setValidToDte(Date validToDte) {
        this.validToDte = validToDte;
    }

    public String getRevisionFrq() {
        return revisionFrq;
    }

    public void setRevisionFrq(String revisionFrq) {
        this.revisionFrq = revisionFrq;
    }

    public String getEffectiveFromdteTyp() {
        return effectiveFromdteTyp;
    }

    public void setEffectiveFromdteTyp(String effectiveFromdteTyp) {
        this.effectiveFromdteTyp = effectiveFromdteTyp;
    }

    public String getStructuredRentalInd() {
        return structuredRentalInd;
    }

    public void setStructuredRentalInd(String structuredRentalInd) {
        this.structuredRentalInd = structuredRentalInd;
    }

    public String getSubsidyAdjustTyp() {
        return subsidyAdjustTyp;
    }

    public void setSubsidyAdjustTyp(String subsidyAdjustTyp) {
        this.subsidyAdjustTyp = subsidyAdjustTyp;
    }

    public String getSubsidyAmortizationMtd() {
        return subsidyAmortizationMtd;
    }

    public void setSubsidyAmortizationMtd(String subsidyAmortizationMtd) {
        this.subsidyAmortizationMtd = subsidyAmortizationMtd;
    }

    public String getGenderSts() {
        return genderSts;
    }

    public void setGenderSts(String genderSts) {
        this.genderSts = genderSts;
    }

    public String getFinancedCompanyownedInd() {
        return financedCompanyownedInd;
    }

    public void setFinancedCompanyownedInd(String financedCompanyownedInd) {
        this.financedCompanyownedInd = financedCompanyownedInd;
    }

    public String getEtActammortMtd() {
        return etActammortMtd;
    }

    public void setEtActammortMtd(String etActammortMtd) {
        this.etActammortMtd = etActammortMtd;
    }

    public String getEtNonactammortMtd() {
        return etNonactammortMtd;
    }

    public void setEtNonactammortMtd(String etNonactammortMtd) {
        this.etNonactammortMtd = etNonactammortMtd;
    }

    public String getPrActammortMtd() {
        return prActammortMtd;
    }

    public void setPrActammortMtd(String prActammortMtd) {
        this.prActammortMtd = prActammortMtd;
    }

    public String getPrNonactammortMtd() {
        return prNonactammortMtd;
    }

    public void setPrNonactammortMtd(String prNonactammortMtd) {
        this.prNonactammortMtd = prNonactammortMtd;
    }

    public BigDecimal getEtActrebatePct() {
        return etActrebatePct;
    }

    public void setEtActrebatePct(BigDecimal etActrebatePct) {
        this.etActrebatePct = etActrebatePct;
    }

    public BigDecimal getEtNonactrebatePct() {
        return etNonactrebatePct;
    }

    public void setEtNonactrebatePct(BigDecimal etNonactrebatePct) {
        this.etNonactrebatePct = etNonactrebatePct;
    }

    public BigDecimal getReviewAfterMm() {
        return reviewAfterMm;
    }

    public void setReviewAfterMm(BigDecimal reviewAfterMm) {
        this.reviewAfterMm = reviewAfterMm;
    }

    public String getProductTyp() {
        return productTyp;
    }

    public void setProductTyp(String productTyp) {
        this.productTyp = productTyp;
    }

    public Date getExecutionDte() {
        return executionDte;
    }

    public void setExecutionDte(Date executionDte) {
        this.executionDte = executionDte;
    }

    public BigDecimal getOverdueActRte() {
        return overdueActRte;
    }

    public void setOverdueActRte(BigDecimal overdueActRte) {
        this.overdueActRte = overdueActRte;
    }

    public BigDecimal getOverdueNonactRte() {
        return overdueNonactRte;
    }

    public void setOverdueNonactRte(BigDecimal overdueNonactRte) {
        this.overdueNonactRte = overdueNonactRte;
    }

    public String getInsertedBy() {
        return insertedBy;
    }

    public void setInsertedBy(String insertedBy) {
        this.insertedBy = insertedBy;
    }

    public BigDecimal getMinimumRedemptionAmt() {
        return minimumRedemptionAmt;
    }

    public void setMinimumRedemptionAmt(BigDecimal minimumRedemptionAmt) {
        this.minimumRedemptionAmt = minimumRedemptionAmt;
    }

    public BigDecimal getMinimumIncometransferAmt() {
        return minimumIncometransferAmt;
    }

    public void setMinimumIncometransferAmt(BigDecimal minimumIncometransferAmt) {
        this.minimumIncometransferAmt = minimumIncometransferAmt;
    }

    public String getCommissionCalcbaseTyp() {
        return commissionCalcbaseTyp;
    }

    public void setCommissionCalcbaseTyp(String commissionCalcbaseTyp) {
        this.commissionCalcbaseTyp = commissionCalcbaseTyp;
    }

    public String getRentalCalculationMtd() {
        return rentalCalculationMtd;
    }

    public void setRentalCalculationMtd(String rentalCalculationMtd) {
        this.rentalCalculationMtd = rentalCalculationMtd;
    }

    public String getDealerStatementplanInd() {
        return dealerStatementplanInd;
    }

    public void setDealerStatementplanInd(String dealerStatementplanInd) {
        this.dealerStatementplanInd = dealerStatementplanInd;
    }

    public String getSubsidyReceiptTyp() {
        return subsidyReceiptTyp;
    }

    public void setSubsidyReceiptTyp(String subsidyReceiptTyp) {
        this.subsidyReceiptTyp = subsidyReceiptTyp;
    }

    public String getSubsidyApplicationTyp() {
        return subsidyApplicationTyp;
    }

    public void setSubsidyApplicationTyp(String subsidyApplicationTyp) {
        this.subsidyApplicationTyp = subsidyApplicationTyp;
    }

    public String getCommissionAmortizationMtd() {
        return commissionAmortizationMtd;
    }

    public void setCommissionAmortizationMtd(String commissionAmortizationMtd) {
        this.commissionAmortizationMtd = commissionAmortizationMtd;
    }

    public String getEtCalculationMtd() {
        return etCalculationMtd;
    }

    public void setEtCalculationMtd(String etCalculationMtd) {
        this.etCalculationMtd = etCalculationMtd;
    }

    public String getAmortizationMtd() {
        return amortizationMtd;
    }

    public void setAmortizationMtd(String amortizationMtd) {
        this.amortizationMtd = amortizationMtd;
    }

    public String getRecoverUnamortcommInd() {
        return recoverUnamortcommInd;
    }

    public void setRecoverUnamortcommInd(String recoverUnamortcommInd) {
        this.recoverUnamortcommInd = recoverUnamortcommInd;
    }

    public BigDecimal getOverdueMarginRte() {
        return overdueMarginRte;
    }

    public void setOverdueMarginRte(BigDecimal overdueMarginRte) {
        this.overdueMarginRte = overdueMarginRte;
    }

    public BigDecimal getContractMinimumTrm() {
        return contractMinimumTrm;
    }

    public void setContractMinimumTrm(BigDecimal contractMinimumTrm) {
        this.contractMinimumTrm = contractMinimumTrm;
    }

    public BigDecimal getEtNonactcommPct() {
        return etNonactcommPct;
    }

    public void setEtNonactcommPct(BigDecimal etNonactcommPct) {
        this.etNonactcommPct = etNonactcommPct;
    }

    public BigDecimal getEtNonactcommAmt() {
        return etNonactcommAmt;
    }

    public void setEtNonactcommAmt(BigDecimal etNonactcommAmt) {
        this.etNonactcommAmt = etNonactcommAmt;
    }

    public BigDecimal getEtNonactnoncommAmt() {
        return etNonactnoncommAmt;
    }

    public void setEtNonactnoncommAmt(BigDecimal etNonactnoncommAmt) {
        this.etNonactnoncommAmt = etNonactnoncommAmt;
    }

    public BigDecimal getEtNonactnoncommPct() {
        return etNonactnoncommPct;
    }

    public void setEtNonactnoncommPct(BigDecimal etNonactnoncommPct) {
        this.etNonactnoncommPct = etNonactnoncommPct;
    }

    public String getLastrentalRoundingInd() {
        return lastrentalRoundingInd;
    }

    public void setLastrentalRoundingInd(String lastrentalRoundingInd) {
        this.lastrentalRoundingInd = lastrentalRoundingInd;
    }

    public BigDecimal getOverdueNonactmarginRte() {
        return overdueNonactmarginRte;
    }

    public void setOverdueNonactmarginRte(BigDecimal overdueNonactmarginRte) {
        this.overdueNonactmarginRte = overdueNonactmarginRte;
    }

    public BigDecimal getDeductibleMm() {
        return deductibleMm;
    }

    public void setDeductibleMm(BigDecimal deductibleMm) {
        this.deductibleMm = deductibleMm;
    }

    public BigDecimal getEtCushionDd() {
        return etCushionDd;
    }

    public void setEtCushionDd(BigDecimal etCushionDd) {
        this.etCushionDd = etCushionDd;
    }

    public String getRecoverUnamortcommTyp() {
        return recoverUnamortcommTyp;
    }

    public void setRecoverUnamortcommTyp(String recoverUnamortcommTyp) {
        this.recoverUnamortcommTyp = recoverUnamortcommTyp;
    }

    public String getSdRequired() {
        return sdRequired;
    }

    public void setSdRequired(String sdRequired) {
        this.sdRequired = sdRequired;
    }

    public String getPrepaidrentalRequired() {
        return prepaidrentalRequired;
    }

    public void setPrepaidrentalRequired(String prepaidrentalRequired) {
        this.prepaidrentalRequired = prepaidrentalRequired;
    }

    public String getRvRequired() {
        return rvRequired;
    }

    public void setRvRequired(String rvRequired) {
        this.rvRequired = rvRequired;
    }

    public String getRvChangeable() {
        return rvChangeable;
    }

    public void setRvChangeable(String rvChangeable) {
        this.rvChangeable = rvChangeable;
    }

    public BigDecimal getYeardays() {
        return yeardays;
    }

    public void setYeardays(BigDecimal yeardays) {
        this.yeardays = yeardays;
    }

    public String getActive() {
        return active;
    }

    public void setActive(String active) {
        this.active = active;
    }

    public String getInsuranceRequired() {
        return insuranceRequired;
    }

    public void setInsuranceRequired(String insuranceRequired) {
        this.insuranceRequired = insuranceRequired;
    }

    public String getMaintenanceRequired() {
        return maintenanceRequired;
    }

    public void setMaintenanceRequired(String maintenanceRequired) {
        this.maintenanceRequired = maintenanceRequired;
    }

    public String getRentalNegotiated() {
        return rentalNegotiated;
    }

    public void setRentalNegotiated(String rentalNegotiated) {
        this.rentalNegotiated = rentalNegotiated;
    }

    public String getFueltaxIncluded() {
        return fueltaxIncluded;
    }

    public void setFueltaxIncluded(String fueltaxIncluded) {
        this.fueltaxIncluded = fueltaxIncluded;
    }

    public String getLicensetaxIncluded() {
        return licensetaxIncluded;
    }

    public void setLicensetaxIncluded(String licensetaxIncluded) {
        this.licensetaxIncluded = licensetaxIncluded;
    }

    public String getSubsidyChangeable() {
        return subsidyChangeable;
    }

    public void setSubsidyChangeable(String subsidyChangeable) {
        this.subsidyChangeable = subsidyChangeable;
    }

    public String getPrepaidDepositRequired() {
        return prepaidDepositRequired;
    }

    public void setPrepaidDepositRequired(String prepaidDepositRequired) {
        this.prepaidDepositRequired = prepaidDepositRequired;
    }

    public BigDecimal getDealDays() {
        return dealDays;
    }

    public void setDealDays(BigDecimal dealDays) {
        this.dealDays = dealDays;
    }

    public String getFinancierCode() {
        return financierCode;
    }

    public void setFinancierCode(String financierCode) {
        this.financierCode = financierCode;
    }

    public String getIncomeCalculationTyp() {
        return incomeCalculationTyp;
    }

    public void setIncomeCalculationTyp(String incomeCalculationTyp) {
        this.incomeCalculationTyp = incomeCalculationTyp;
    }

    public String getMaximumSubsidySts() {
        return maximumSubsidySts;
    }

    public void setMaximumSubsidySts(String maximumSubsidySts) {
        this.maximumSubsidySts = maximumSubsidySts;
    }

    public BigDecimal getMaximumSubsidyAmt() {
        return maximumSubsidyAmt;
    }

    public void setMaximumSubsidyAmt(BigDecimal maximumSubsidyAmt) {
        this.maximumSubsidyAmt = maximumSubsidyAmt;
    }

    public BigDecimal getMaximumSubsidycontractMsr() {
        return maximumSubsidycontractMsr;
    }

    public void setMaximumSubsidycontractMsr(BigDecimal maximumSubsidycontractMsr) {
        this.maximumSubsidycontractMsr = maximumSubsidycontractMsr;
    }

    public String getSubsidyPreferenceSts() {
        return subsidyPreferenceSts;
    }

    public void setSubsidyPreferenceSts(String subsidyPreferenceSts) {
        this.subsidyPreferenceSts = subsidyPreferenceSts;
    }

    public String getSubsidyFixSts() {
        return subsidyFixSts;
    }

    public void setSubsidyFixSts(String subsidyFixSts) {
        this.subsidyFixSts = subsidyFixSts;
    }

    public String getAutoNonautoSts() {
        return autoNonautoSts;
    }

    public void setAutoNonautoSts(String autoNonautoSts) {
        this.autoNonautoSts = autoNonautoSts;
    }

    public String getLeaseTyp() {
        return leaseTyp;
    }

    public void setLeaseTyp(String leaseTyp) {
        this.leaseTyp = leaseTyp;
    }

    public String getRentAsincomeInd() {
        return rentAsincomeInd;
    }

    public void setRentAsincomeInd(String rentAsincomeInd) {
        this.rentAsincomeInd = rentAsincomeInd;
    }

    public String getEtFeeamortizationMtd() {
        return etFeeamortizationMtd;
    }

    public void setEtFeeamortizationMtd(String etFeeamortizationMtd) {
        this.etFeeamortizationMtd = etFeeamortizationMtd;
    }

    public String getReferenceTrm() {
        return referenceTrm;
    }

    public void setReferenceTrm(String referenceTrm) {
        this.referenceTrm = referenceTrm;
    }

    public String getRevsFinanceTypeCde() {
        return revsFinanceTypeCde;
    }

    public void setRevsFinanceTypeCde(String revsFinanceTypeCde) {
        this.revsFinanceTypeCde = revsFinanceTypeCde;
    }

    public String getRegulationInd() {
        return regulationInd;
    }

    public void setRegulationInd(String regulationInd) {
        this.regulationInd = regulationInd;
    }

    public String getZeroInterestrteInd() {
        return zeroInterestrteInd;
    }

    public void setZeroInterestrteInd(String zeroInterestrteInd) {
        this.zeroInterestrteInd = zeroInterestrteInd;
    }

    public String getFppCode() {
        return fppCode;
    }

    public void setFppCode(String fppCode) {
        this.fppCode = fppCode;
    }

    public BigDecimal getIrateMin() {
        return irateMin;
    }

    public void setIrateMin(BigDecimal irateMin) {
        this.irateMin = irateMin;
    }

    public BigDecimal getIrateMax() {
        return irateMax;
    }

    public void setIrateMax(BigDecimal irateMax) {
        this.irateMax = irateMax;
    }

    public BigDecimal getIrateDefault() {
        return irateDefault;
    }

    public void setIrateDefault(BigDecimal irateDefault) {
        this.irateDefault = irateDefault;
    }

    public String getPsFlag() {
        return psFlag;
    }

    public void setPsFlag(String psFlag) {
        this.psFlag = psFlag;
    }

    public BigDecimal getLmsProductId() {
        return lmsProductId;
    }

    public void setLmsProductId(BigDecimal lmsProductId) {
        this.lmsProductId = lmsProductId;
    }

    public String getGstEarlypayoutInd() {
        return gstEarlypayoutInd;
    }

    public void setGstEarlypayoutInd(String gstEarlypayoutInd) {
        this.gstEarlypayoutInd = gstEarlypayoutInd;
    }

    public String getGstRvexclusiveInd() {
        return gstRvexclusiveInd;
    }

    public void setGstRvexclusiveInd(String gstRvexclusiveInd) {
        this.gstRvexclusiveInd = gstRvexclusiveInd;
    }

    public String getRvGstInd() {
        return rvGstInd;
    }

    public void setRvGstInd(String rvGstInd) {
        this.rvGstInd = rvGstInd;
    }

    public BigDecimal getReduceEtpenaltyAmt() {
        return reduceEtpenaltyAmt;
    }

    public void setReduceEtpenaltyAmt(BigDecimal reduceEtpenaltyAmt) {
        this.reduceEtpenaltyAmt = reduceEtpenaltyAmt;
    }

    public String getFreeManualallocationInd() {
        return freeManualallocationInd;
    }

    public void setFreeManualallocationInd(String freeManualallocationInd) {
        this.freeManualallocationInd = freeManualallocationInd;
    }

    public BigDecimal getDownPaymentPct() {
        return downPaymentPct;
    }

    public void setDownPaymentPct(BigDecimal downPaymentPct) {
        this.downPaymentPct = downPaymentPct;
    }

    public BigDecimal getDownPaymentAmt() {
        return downPaymentAmt;
    }

    public void setDownPaymentAmt(BigDecimal downPaymentAmt) {
        this.downPaymentAmt = downPaymentAmt;
    }

    public BigDecimal getRetailPriceAmt() {
        return retailPriceAmt;
    }

    public void setRetailPriceAmt(BigDecimal retailPriceAmt) {
        this.retailPriceAmt = retailPriceAmt;
    }

    public BigDecimal getRvPct() {
        return rvPct;
    }

    public void setRvPct(BigDecimal rvPct) {
        this.rvPct = rvPct;
    }

    public BigDecimal getFvPct() {
        return fvPct;
    }

    public void setFvPct(BigDecimal fvPct) {
        this.fvPct = fvPct;
    }

    public BigDecimal getFvAmt() {
        return fvAmt;
    }

    public void setFvAmt(BigDecimal fvAmt) {
        this.fvAmt = fvAmt;
    }

    public String getFinancialTyp() {
        return financialTyp;
    }

    public void setFinancialTyp(String financialTyp) {
        this.financialTyp = financialTyp;
    }

    public BigDecimal getMileageKmMsr() {
        return mileageKmMsr;
    }

    public void setMileageKmMsr(BigDecimal mileageKmMsr) {
        this.mileageKmMsr = mileageKmMsr;
    }

    public BigDecimal getMileageAllowanceAmt() {
        return mileageAllowanceAmt;
    }

    public void setMileageAllowanceAmt(BigDecimal mileageAllowanceAmt) {
        this.mileageAllowanceAmt = mileageAllowanceAmt;
    }

    public String getAssetConditionTyp() {
        return assetConditionTyp;
    }

    public void setAssetConditionTyp(String assetConditionTyp) {
        this.assetConditionTyp = assetConditionTyp;
    }

    public String getManufacturerYy() {
        return manufacturerYy;
    }

    public void setManufacturerYy(String manufacturerYy) {
        this.manufacturerYy = manufacturerYy;
    }

    public BigDecimal getDealerSubsidyPct() {
        return dealerSubsidyPct;
    }

    public void setDealerSubsidyPct(BigDecimal dealerSubsidyPct) {
        this.dealerSubsidyPct = dealerSubsidyPct;
    }

    public BigDecimal getDealerSubsidyAmt() {
        return dealerSubsidyAmt;
    }

    public void setDealerSubsidyAmt(BigDecimal dealerSubsidyAmt) {
        this.dealerSubsidyAmt = dealerSubsidyAmt;
    }

    public BigDecimal getManufacturerSubsidyPct() {
        return manufacturerSubsidyPct;
    }

    public void setManufacturerSubsidyPct(BigDecimal manufacturerSubsidyPct) {
        this.manufacturerSubsidyPct = manufacturerSubsidyPct;
    }

    public BigDecimal getManufacturerSubsidyAmt() {
        return manufacturerSubsidyAmt;
    }

    public void setManufacturerSubsidyAmt(BigDecimal manufacturerSubsidyAmt) {
        this.manufacturerSubsidyAmt = manufacturerSubsidyAmt;
    }

    public BigDecimal getRvAmt() {
        return rvAmt;
    }

    public void setRvAmt(BigDecimal rvAmt) {
        this.rvAmt = rvAmt;
    }

    public BigDecimal getDealerCommissionPct() {
        return dealerCommissionPct;
    }

    public void setDealerCommissionPct(BigDecimal dealerCommissionPct) {
        this.dealerCommissionPct = dealerCommissionPct;
    }

    public BigDecimal getDcltCommissionPct() {
        return dcltCommissionPct;
    }

    public void setDcltCommissionPct(BigDecimal dcltCommissionPct) {
        this.dcltCommissionPct = dcltCommissionPct;
    }

    public String getAssetMakeCde() {
        return assetMakeCde;
    }

    public void setAssetMakeCde(String assetMakeCde) {
        this.assetMakeCde = assetMakeCde;
    }

    public String getAssetModelCde() {
        return assetModelCde;
    }

    public void setAssetModelCde(String assetModelCde) {
        this.assetModelCde = assetModelCde;
    }

    public String getInterestMarginInd() {
        return interestMarginInd;
    }

    public void setInterestMarginInd(String interestMarginInd) {
        this.interestMarginInd = interestMarginInd;
    }

    public String getNfaVolcommInd() {
        return nfaVolcommInd;
    }

    public void setNfaVolcommInd(String nfaVolcommInd) {
        this.nfaVolcommInd = nfaVolcommInd;
    }

    public String getCommissionSubsidyInd() {
        return commissionSubsidyInd;
    }

    public void setCommissionSubsidyInd(String commissionSubsidyInd) {
        this.commissionSubsidyInd = commissionSubsidyInd;
    }

    public BigDecimal getContractTrm() {
        return contractTrm;
    }

    public void setContractTrm(BigDecimal contractTrm) {
        this.contractTrm = contractTrm;
    }

    public BigDecimal getInterestRte() {
        return interestRte;
    }

    public void setInterestRte(BigDecimal interestRte) {
        this.interestRte = interestRte;
    }

    public String getOwnershipTransferInd() {
        return ownershipTransferInd;
    }

    public void setOwnershipTransferInd(String ownershipTransferInd) {
        this.ownershipTransferInd = ownershipTransferInd;
    }

    public BigDecimal getOwnershipTransferDd() {
        return ownershipTransferDd;
    }

    public void setOwnershipTransferDd(BigDecimal ownershipTransferDd) {
        this.ownershipTransferDd = ownershipTransferDd;
    }

    public String getWithholdingTaxInd() {
        return withholdingTaxInd;
    }

    public void setWithholdingTaxInd(String withholdingTaxInd) {
        this.withholdingTaxInd = withholdingTaxInd;
    }

    public BigDecimal getExceptionrateLimitMsr() {
        return exceptionrateLimitMsr;
    }

    public void setExceptionrateLimitMsr(BigDecimal exceptionrateLimitMsr) {
        this.exceptionrateLimitMsr = exceptionrateLimitMsr;
    }

    public String getImmediateRentalmodifyInd() {
        return immediateRentalmodifyInd;
    }

    public void setImmediateRentalmodifyInd(String immediateRentalmodifyInd) {
        this.immediateRentalmodifyInd = immediateRentalmodifyInd;
    }

    public String getFutureValueTyp() {
        return futureValueTyp;
    }

    public void setFutureValueTyp(String futureValueTyp) {
        this.futureValueTyp = futureValueTyp;
    }

    public BigDecimal getImediateRentalmodificationDd() {
        return imediateRentalmodificationDd;
    }

    public void setImediateRentalmodificationDd(BigDecimal imediateRentalmodificationDd) {
        this.imediateRentalmodificationDd = imediateRentalmodificationDd;
    }

    public String getBaseratePriorityTyp() {
        return baseratePriorityTyp;
    }

    public void setBaseratePriorityTyp(String baseratePriorityTyp) {
        this.baseratePriorityTyp = baseratePriorityTyp;
    }

    public String getOdCalcbaseSts() {
        return odCalcbaseSts;
    }

    public void setOdCalcbaseSts(String odCalcbaseSts) {
        this.odCalcbaseSts = odCalcbaseSts;
    }

    public BigDecimal getOdInterestPct() {
        return odInterestPct;
    }

    public void setOdInterestPct(BigDecimal odInterestPct) {
        this.odInterestPct = odInterestPct;
    }

    public BigDecimal getCommissionRte() {
        return commissionRte;
    }

    public void setCommissionRte(BigDecimal commissionRte) {
        this.commissionRte = commissionRte;
    }

    public BigDecimal getUsedcarCommPct() {
        return usedcarCommPct;
    }

    public void setUsedcarCommPct(BigDecimal usedcarCommPct) {
        this.usedcarCommPct = usedcarCommPct;
    }

    public String getListCarpriceInd() {
        return listCarpriceInd;
    }

    public void setListCarpriceInd(String listCarpriceInd) {
        this.listCarpriceInd = listCarpriceInd;
    }

    public String getInterestRteInd() {
        return interestRteInd;
    }

    public void setInterestRteInd(String interestRteInd) {
        this.interestRteInd = interestRteInd;
    }

    public String getZeroRentalInd() {
        return zeroRentalInd;
    }

    public void setZeroRentalInd(String zeroRentalInd) {
        this.zeroRentalInd = zeroRentalInd;
    }

    public String getEqualPrincipalInd() {
        return equalPrincipalInd;
    }

    public void setEqualPrincipalInd(String equalPrincipalInd) {
        this.equalPrincipalInd = equalPrincipalInd;
    }

    public BigDecimal getNoOfzeroRental() {
        return noOfzeroRental;
    }

    public void setNoOfzeroRental(BigDecimal noOfzeroRental) {
        this.noOfzeroRental = noOfzeroRental;
    }

    public String getStructuredRentalTyp() {
        return structuredRentalTyp;
    }

    public void setStructuredRentalTyp(String structuredRentalTyp) {
        this.structuredRentalTyp = structuredRentalTyp;
    }

    public String getFleetCompIndivInd() {
        return fleetCompIndivInd;
    }

    public void setFleetCompIndivInd(String fleetCompIndivInd) {
        this.fleetCompIndivInd = fleetCompIndivInd;
    }

    public BigDecimal getGracePeriod() {
        return gracePeriod;
    }

    public void setGracePeriod(BigDecimal gracePeriod) {
        this.gracePeriod = gracePeriod;
    }

    public String getAutoLoanInd() {
        return autoLoanInd;
    }

    public void setAutoLoanInd(String autoLoanInd) {
        this.autoLoanInd = autoLoanInd;
    }

    public String getProductAreaTyp() {
        return productAreaTyp;
    }

    public void setProductAreaTyp(String productAreaTyp) {
        this.productAreaTyp = productAreaTyp;
    }

    public String getRestructureFixtovarInd() {
        return restructureFixtovarInd;
    }

    public void setRestructureFixtovarInd(String restructureFixtovarInd) {
        this.restructureFixtovarInd = restructureFixtovarInd;
    }

    public String getRestructureOdinterestInd() {
        return restructureOdinterestInd;
    }

    public void setRestructureOdinterestInd(String restructureOdinterestInd) {
        this.restructureOdinterestInd = restructureOdinterestInd;
    }

    public String getRestructureOdrateTyp() {
        return restructureOdrateTyp;
    }

    public void setRestructureOdrateTyp(String restructureOdrateTyp) {
        this.restructureOdrateTyp = restructureOdrateTyp;
    }

    public BigDecimal getRestructureOdinterestPct() {
        return restructureOdinterestPct;
    }

    public void setRestructureOdinterestPct(BigDecimal restructureOdinterestPct) {
        this.restructureOdinterestPct = restructureOdinterestPct;
    }

    public String getHandlingFeeInd() {
        return handlingFeeInd;
    }

    public void setHandlingFeeInd(String handlingFeeInd) {
        this.handlingFeeInd = handlingFeeInd;
    }

    public String getOverdueRateTyp() {
        return overdueRateTyp;
    }

    public void setOverdueRateTyp(String overdueRateTyp) {
        this.overdueRateTyp = overdueRateTyp;
    }

    public String getGlFpCde() {
        return glFpCde;
    }

    public void setGlFpCde(String glFpCde) {
        this.glFpCde = glFpCde;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public Date getEtlDate() {
        return etlDate;
    }

    public void setEtlDate(Date etlDate) {
        this.etlDate = etlDate;
    }
}
