package net.atos.wcs.entity.financialProduct;
// default package

import java.math.BigDecimal;
import java.util.Date;


/**
 * FinancialProductId entity. @author MyEclipse Persistence Tools
 */

public class FinancialProduct  implements java.io.Serializable {


    // Fields    

     private BigDecimal financialProductId;
     private BigDecimal financialParameterId;
     private String licenseTaxCode;
     private BigDecimal fpGroupId;
     private String fuelTaxCode;
     private String sapFpCde;
     private String costCode;
     private String financialProductNme;
     private String costmodelCode;
     private String financialProductDsc;
     private String maintenancePackageCode;
     private String promotionalInd;
     private String insurancePackageCode;
     private String fixVariableTyp;
     private String assetNonassetInd;
     private Date validFromDte;
     private Date validToDte;
     private String revisionFrq;
     private String effectiveFromdteTyp;
     private String structuredRentalInd;
     private String subsidyAdjustTyp;
     private String subsidyAmortizationMtd;
     private String genderSts;
     private String financedCompanyownedInd;
     private String etActammortMtd;
     private String etNonactammortMtd;
     private String prActammortMtd;
     private String prNonactammortMtd;
     private BigDecimal etActrebatePct;
     private BigDecimal etNonactrebatePct;
     private BigDecimal reviewAfterMm;
     private String productTyp;
     private Date executionDte;
     private BigDecimal overdueActRte;
     private BigDecimal overdueNonactRte;
     private String insertedBy;
     private BigDecimal minimumRedemptionAmt;
     private BigDecimal minimumIncometransferAmt;
     private String commissionCalcbaseTyp;
     private String rentalCalculationMtd;
     private String dealerStatementplanInd;
     private String subsidyReceiptTyp;
     private String subsidyApplicationTyp;
     private String commissionAmortizationMtd;
     private String etCalculationMtd;
     private String amortizationMtd;
     private String recoverUnamortcommInd;
     private BigDecimal overdueMarginRte;
     private BigDecimal contractMinimumTrm;
     private BigDecimal etNonactcommPct;
     private BigDecimal etNonactcommAmt;
     private BigDecimal etNonactnoncommAmt;
     private BigDecimal etNonactnoncommPct;
     private String lastrentalRoundingInd;
     private BigDecimal overdueNonactmarginRte;
     private BigDecimal deductibleMm;
     private BigDecimal etCushionDd;
     private String recoverUnamortcommTyp;
     private String sdRequired;
     private String prepaidrentalRequired;
     private String rvRequired;
     private String rvChangeable;
     private BigDecimal yeardays;
     private String active;
     private String insuranceRequired;
     private String maintenanceRequired;
     private String rentalNegotiated;
     private String fueltaxIncluded;
     private String licensetaxIncluded;
     private String subsidyChangeable;
     private String prepaidDepositRequired;
     private BigDecimal dealDays;
     private String financierCode;
     private String incomeCalculationTyp;
     private String maximumSubsidySts;
     private BigDecimal maximumSubsidyAmt;
     private BigDecimal maximumSubsidycontractMsr;
     private String subsidyPreferenceSts;
     private String subsidyFixSts;
     private String autoNonautoSts;
     private String leaseTyp;
     private String rentAsincomeInd;
     private String etFeeamortizationMtd;
     private String referenceTrm;
     private String revsFinanceTypeCde;
     private String regulationInd;
     private String zeroInterestrteInd;
     private String fppCode;
     private BigDecimal irateMin;
     private BigDecimal irateMax;
     private BigDecimal irateDefault;
     private String psFlag;
     private BigDecimal lmsProductId;
     private String gstEarlypayoutInd;
     private String gstRvexclusiveInd;
     private String rvGstInd;
     private BigDecimal reduceEtpenaltyAmt;
     private String freeManualallocationInd;
     private BigDecimal downPaymentPct;
     private BigDecimal downPaymentAmt;
     private BigDecimal retailPriceAmt;
     private BigDecimal rvPct;
     private BigDecimal fvPct;
     private BigDecimal fvAmt;
     private String financialTyp;
     private BigDecimal mileageKmMsr;
     private BigDecimal mileageAllowanceAmt;
     private String assetConditionTyp;
     private String manufacturerYy;
     private BigDecimal dealerSubsidyPct;
     private BigDecimal dealerSubsidyAmt;
     private BigDecimal manufacturerSubsidyPct;
     private BigDecimal manufacturerSubsidyAmt;
     private BigDecimal rvAmt;
     private BigDecimal dealerCommissionPct;
     private BigDecimal dcltCommissionPct;
     private String assetMakeCde;
     private String assetModelCde;
     private String interestMarginInd;
     private String nfaVolcommInd;
     private String commissionSubsidyInd;
     private BigDecimal contractTrm;
     private BigDecimal interestRte;
     private String ownershipTransferInd;
     private BigDecimal ownershipTransferDd;
     private String withholdingTaxInd;
     private BigDecimal exceptionrateLimitMsr;
     private String immediateRentalmodifyInd;
     private String futureValueTyp;
     private BigDecimal imediateRentalmodificationDd;
     private String baseratePriorityTyp;
     private String odCalcbaseSts;
     private BigDecimal odInterestPct;
     private BigDecimal commissionRte;
     private BigDecimal usedcarCommPct;
     private String listCarpriceInd;
     private String interestRteInd;
     private String zeroRentalInd;
     private String equalPrincipalInd;
     private BigDecimal noOfzeroRental;
     private String structuredRentalTyp;
     private String fleetCompIndivInd;
     private BigDecimal gracePeriod;
     private String autoLoanInd;
     private String productAreaTyp;
     private String restructureFixtovarInd;
     private String restructureOdinterestInd;
     private String restructureOdrateTyp;
     private BigDecimal restructureOdinterestPct;
     private String handlingFeeInd;
     private String overdueRateTyp;
     private String glFpCde;
     private String sourceCode;
     private Date etlDate;


    

    public BigDecimal getFinancialProductId() {
        return this.financialProductId;
    }
    
    public void setFinancialProductId(BigDecimal financialProductId) {
        this.financialProductId = financialProductId;
    }

    public BigDecimal getFinancialParameterId() {
        return this.financialParameterId;
    }
    
    public void setFinancialParameterId(BigDecimal financialParameterId) {
        this.financialParameterId = financialParameterId;
    }

    public String getLicenseTaxCode() {
        return this.licenseTaxCode;
    }
    
    public void setLicenseTaxCode(String licenseTaxCode) {
        this.licenseTaxCode = licenseTaxCode;
    }

    public BigDecimal getFpGroupId() {
        return this.fpGroupId;
    }
    
    public void setFpGroupId(BigDecimal fpGroupId) {
        this.fpGroupId = fpGroupId;
    }

    public String getFuelTaxCode() {
        return this.fuelTaxCode;
    }
    
    public void setFuelTaxCode(String fuelTaxCode) {
        this.fuelTaxCode = fuelTaxCode;
    }

    public String getSapFpCde() {
        return this.sapFpCde;
    }
    
    public void setSapFpCde(String sapFpCde) {
        this.sapFpCde = sapFpCde;
    }

    public String getCostCode() {
        return this.costCode;
    }
    
    public void setCostCode(String costCode) {
        this.costCode = costCode;
    }

    public String getFinancialProductNme() {
        return this.financialProductNme;
    }
    
    public void setFinancialProductNme(String financialProductNme) {
        this.financialProductNme = financialProductNme;
    }

    public String getCostmodelCode() {
        return this.costmodelCode;
    }
    
    public void setCostmodelCode(String costmodelCode) {
        this.costmodelCode = costmodelCode;
    }

    public String getFinancialProductDsc() {
        return this.financialProductDsc;
    }
    
    public void setFinancialProductDsc(String financialProductDsc) {
        this.financialProductDsc = financialProductDsc;
    }

    public String getMaintenancePackageCode() {
        return this.maintenancePackageCode;
    }
    
    public void setMaintenancePackageCode(String maintenancePackageCode) {
        this.maintenancePackageCode = maintenancePackageCode;
    }

    public String getPromotionalInd() {
        return this.promotionalInd;
    }
    
    public void setPromotionalInd(String promotionalInd) {
        this.promotionalInd = promotionalInd;
    }

    public String getInsurancePackageCode() {
        return this.insurancePackageCode;
    }
    
    public void setInsurancePackageCode(String insurancePackageCode) {
        this.insurancePackageCode = insurancePackageCode;
    }

    public String getFixVariableTyp() {
        return this.fixVariableTyp;
    }
    
    public void setFixVariableTyp(String fixVariableTyp) {
        this.fixVariableTyp = fixVariableTyp;
    }

    public String getAssetNonassetInd() {
        return this.assetNonassetInd;
    }
    
    public void setAssetNonassetInd(String assetNonassetInd) {
        this.assetNonassetInd = assetNonassetInd;
    }

    public Date getValidFromDte() {
        return this.validFromDte;
    }
    
    public void setValidFromDte(Date validFromDte) {
        this.validFromDte = validFromDte;
    }

    public Date getValidToDte() {
        return this.validToDte;
    }
    
    public void setValidToDte(Date validToDte) {
        this.validToDte = validToDte;
    }

    public String getRevisionFrq() {
        return this.revisionFrq;
    }
    
    public void setRevisionFrq(String revisionFrq) {
        this.revisionFrq = revisionFrq;
    }

    public String getEffectiveFromdteTyp() {
        return this.effectiveFromdteTyp;
    }
    
    public void setEffectiveFromdteTyp(String effectiveFromdteTyp) {
        this.effectiveFromdteTyp = effectiveFromdteTyp;
    }

    public String getStructuredRentalInd() {
        return this.structuredRentalInd;
    }
    
    public void setStructuredRentalInd(String structuredRentalInd) {
        this.structuredRentalInd = structuredRentalInd;
    }

    public String getSubsidyAdjustTyp() {
        return this.subsidyAdjustTyp;
    }
    
    public void setSubsidyAdjustTyp(String subsidyAdjustTyp) {
        this.subsidyAdjustTyp = subsidyAdjustTyp;
    }

    public String getSubsidyAmortizationMtd() {
        return this.subsidyAmortizationMtd;
    }
    
    public void setSubsidyAmortizationMtd(String subsidyAmortizationMtd) {
        this.subsidyAmortizationMtd = subsidyAmortizationMtd;
    }

    public String getGenderSts() {
        return this.genderSts;
    }
    
    public void setGenderSts(String genderSts) {
        this.genderSts = genderSts;
    }

    public String getFinancedCompanyownedInd() {
        return this.financedCompanyownedInd;
    }
    
    public void setFinancedCompanyownedInd(String financedCompanyownedInd) {
        this.financedCompanyownedInd = financedCompanyownedInd;
    }

    public String getEtActammortMtd() {
        return this.etActammortMtd;
    }
    
    public void setEtActammortMtd(String etActammortMtd) {
        this.etActammortMtd = etActammortMtd;
    }

    public String getEtNonactammortMtd() {
        return this.etNonactammortMtd;
    }
    
    public void setEtNonactammortMtd(String etNonactammortMtd) {
        this.etNonactammortMtd = etNonactammortMtd;
    }

    public String getPrActammortMtd() {
        return this.prActammortMtd;
    }
    
    public void setPrActammortMtd(String prActammortMtd) {
        this.prActammortMtd = prActammortMtd;
    }

    public String getPrNonactammortMtd() {
        return this.prNonactammortMtd;
    }
    
    public void setPrNonactammortMtd(String prNonactammortMtd) {
        this.prNonactammortMtd = prNonactammortMtd;
    }

    public BigDecimal getEtActrebatePct() {
        return this.etActrebatePct;
    }
    
    public void setEtActrebatePct(BigDecimal etActrebatePct) {
        this.etActrebatePct = etActrebatePct;
    }

    public BigDecimal getEtNonactrebatePct() {
        return this.etNonactrebatePct;
    }
    
    public void setEtNonactrebatePct(BigDecimal etNonactrebatePct) {
        this.etNonactrebatePct = etNonactrebatePct;
    }

    public BigDecimal getReviewAfterMm() {
        return this.reviewAfterMm;
    }
    
    public void setReviewAfterMm(BigDecimal reviewAfterMm) {
        this.reviewAfterMm = reviewAfterMm;
    }

    public String getProductTyp() {
        return this.productTyp;
    }
    
    public void setProductTyp(String productTyp) {
        this.productTyp = productTyp;
    }

    public Date getExecutionDte() {
        return this.executionDte;
    }
    
    public void setExecutionDte(Date executionDte) {
        this.executionDte = executionDte;
    }

    public BigDecimal getOverdueActRte() {
        return this.overdueActRte;
    }
    
    public void setOverdueActRte(BigDecimal overdueActRte) {
        this.overdueActRte = overdueActRte;
    }

    public BigDecimal getOverdueNonactRte() {
        return this.overdueNonactRte;
    }
    
    public void setOverdueNonactRte(BigDecimal overdueNonactRte) {
        this.overdueNonactRte = overdueNonactRte;
    }

    public String getInsertedBy() {
        return this.insertedBy;
    }
    
    public void setInsertedBy(String insertedBy) {
        this.insertedBy = insertedBy;
    }

    public BigDecimal getMinimumRedemptionAmt() {
        return this.minimumRedemptionAmt;
    }
    
    public void setMinimumRedemptionAmt(BigDecimal minimumRedemptionAmt) {
        this.minimumRedemptionAmt = minimumRedemptionAmt;
    }

    public BigDecimal getMinimumIncometransferAmt() {
        return this.minimumIncometransferAmt;
    }
    
    public void setMinimumIncometransferAmt(BigDecimal minimumIncometransferAmt) {
        this.minimumIncometransferAmt = minimumIncometransferAmt;
    }

    public String getCommissionCalcbaseTyp() {
        return this.commissionCalcbaseTyp;
    }
    
    public void setCommissionCalcbaseTyp(String commissionCalcbaseTyp) {
        this.commissionCalcbaseTyp = commissionCalcbaseTyp;
    }

    public String getRentalCalculationMtd() {
        return this.rentalCalculationMtd;
    }
    
    public void setRentalCalculationMtd(String rentalCalculationMtd) {
        this.rentalCalculationMtd = rentalCalculationMtd;
    }

    public String getDealerStatementplanInd() {
        return this.dealerStatementplanInd;
    }
    
    public void setDealerStatementplanInd(String dealerStatementplanInd) {
        this.dealerStatementplanInd = dealerStatementplanInd;
    }

    public String getSubsidyReceiptTyp() {
        return this.subsidyReceiptTyp;
    }
    
    public void setSubsidyReceiptTyp(String subsidyReceiptTyp) {
        this.subsidyReceiptTyp = subsidyReceiptTyp;
    }

    public String getSubsidyApplicationTyp() {
        return this.subsidyApplicationTyp;
    }
    
    public void setSubsidyApplicationTyp(String subsidyApplicationTyp) {
        this.subsidyApplicationTyp = subsidyApplicationTyp;
    }

    public String getCommissionAmortizationMtd() {
        return this.commissionAmortizationMtd;
    }
    
    public void setCommissionAmortizationMtd(String commissionAmortizationMtd) {
        this.commissionAmortizationMtd = commissionAmortizationMtd;
    }

    public String getEtCalculationMtd() {
        return this.etCalculationMtd;
    }
    
    public void setEtCalculationMtd(String etCalculationMtd) {
        this.etCalculationMtd = etCalculationMtd;
    }

    public String getAmortizationMtd() {
        return this.amortizationMtd;
    }
    
    public void setAmortizationMtd(String amortizationMtd) {
        this.amortizationMtd = amortizationMtd;
    }

    public String getRecoverUnamortcommInd() {
        return this.recoverUnamortcommInd;
    }
    
    public void setRecoverUnamortcommInd(String recoverUnamortcommInd) {
        this.recoverUnamortcommInd = recoverUnamortcommInd;
    }

    public BigDecimal getOverdueMarginRte() {
        return this.overdueMarginRte;
    }
    
    public void setOverdueMarginRte(BigDecimal overdueMarginRte) {
        this.overdueMarginRte = overdueMarginRte;
    }

    public BigDecimal getContractMinimumTrm() {
        return this.contractMinimumTrm;
    }
    
    public void setContractMinimumTrm(BigDecimal contractMinimumTrm) {
        this.contractMinimumTrm = contractMinimumTrm;
    }

    public BigDecimal getEtNonactcommPct() {
        return this.etNonactcommPct;
    }
    
    public void setEtNonactcommPct(BigDecimal etNonactcommPct) {
        this.etNonactcommPct = etNonactcommPct;
    }

    public BigDecimal getEtNonactcommAmt() {
        return this.etNonactcommAmt;
    }
    
    public void setEtNonactcommAmt(BigDecimal etNonactcommAmt) {
        this.etNonactcommAmt = etNonactcommAmt;
    }

    public BigDecimal getEtNonactnoncommAmt() {
        return this.etNonactnoncommAmt;
    }
    
    public void setEtNonactnoncommAmt(BigDecimal etNonactnoncommAmt) {
        this.etNonactnoncommAmt = etNonactnoncommAmt;
    }

    public BigDecimal getEtNonactnoncommPct() {
        return this.etNonactnoncommPct;
    }
    
    public void setEtNonactnoncommPct(BigDecimal etNonactnoncommPct) {
        this.etNonactnoncommPct = etNonactnoncommPct;
    }

    public String getLastrentalRoundingInd() {
        return this.lastrentalRoundingInd;
    }
    
    public void setLastrentalRoundingInd(String lastrentalRoundingInd) {
        this.lastrentalRoundingInd = lastrentalRoundingInd;
    }

    public BigDecimal getOverdueNonactmarginRte() {
        return this.overdueNonactmarginRte;
    }
    
    public void setOverdueNonactmarginRte(BigDecimal overdueNonactmarginRte) {
        this.overdueNonactmarginRte = overdueNonactmarginRte;
    }

    public BigDecimal getDeductibleMm() {
        return this.deductibleMm;
    }
    
    public void setDeductibleMm(BigDecimal deductibleMm) {
        this.deductibleMm = deductibleMm;
    }

    public BigDecimal getEtCushionDd() {
        return this.etCushionDd;
    }
    
    public void setEtCushionDd(BigDecimal etCushionDd) {
        this.etCushionDd = etCushionDd;
    }

    public String getRecoverUnamortcommTyp() {
        return this.recoverUnamortcommTyp;
    }
    
    public void setRecoverUnamortcommTyp(String recoverUnamortcommTyp) {
        this.recoverUnamortcommTyp = recoverUnamortcommTyp;
    }

    public String getSdRequired() {
        return this.sdRequired;
    }
    
    public void setSdRequired(String sdRequired) {
        this.sdRequired = sdRequired;
    }

    public String getPrepaidrentalRequired() {
        return this.prepaidrentalRequired;
    }
    
    public void setPrepaidrentalRequired(String prepaidrentalRequired) {
        this.prepaidrentalRequired = prepaidrentalRequired;
    }

    public String getRvRequired() {
        return this.rvRequired;
    }
    
    public void setRvRequired(String rvRequired) {
        this.rvRequired = rvRequired;
    }

    public String getRvChangeable() {
        return this.rvChangeable;
    }
    
    public void setRvChangeable(String rvChangeable) {
        this.rvChangeable = rvChangeable;
    }

    public BigDecimal getYeardays() {
        return this.yeardays;
    }
    
    public void setYeardays(BigDecimal yeardays) {
        this.yeardays = yeardays;
    }

    public String getActive() {
        return this.active;
    }
    
    public void setActive(String active) {
        this.active = active;
    }

    public String getInsuranceRequired() {
        return this.insuranceRequired;
    }
    
    public void setInsuranceRequired(String insuranceRequired) {
        this.insuranceRequired = insuranceRequired;
    }

    public String getMaintenanceRequired() {
        return this.maintenanceRequired;
    }
    
    public void setMaintenanceRequired(String maintenanceRequired) {
        this.maintenanceRequired = maintenanceRequired;
    }

    public String getRentalNegotiated() {
        return this.rentalNegotiated;
    }
    
    public void setRentalNegotiated(String rentalNegotiated) {
        this.rentalNegotiated = rentalNegotiated;
    }

    public String getFueltaxIncluded() {
        return this.fueltaxIncluded;
    }
    
    public void setFueltaxIncluded(String fueltaxIncluded) {
        this.fueltaxIncluded = fueltaxIncluded;
    }

    public String getLicensetaxIncluded() {
        return this.licensetaxIncluded;
    }
    
    public void setLicensetaxIncluded(String licensetaxIncluded) {
        this.licensetaxIncluded = licensetaxIncluded;
    }

    public String getSubsidyChangeable() {
        return this.subsidyChangeable;
    }
    
    public void setSubsidyChangeable(String subsidyChangeable) {
        this.subsidyChangeable = subsidyChangeable;
    }

    public String getPrepaidDepositRequired() {
        return this.prepaidDepositRequired;
    }
    
    public void setPrepaidDepositRequired(String prepaidDepositRequired) {
        this.prepaidDepositRequired = prepaidDepositRequired;
    }

    public BigDecimal getDealDays() {
        return this.dealDays;
    }
    
    public void setDealDays(BigDecimal dealDays) {
        this.dealDays = dealDays;
    }

    public String getFinancierCode() {
        return this.financierCode;
    }
    
    public void setFinancierCode(String financierCode) {
        this.financierCode = financierCode;
    }

    public String getIncomeCalculationTyp() {
        return this.incomeCalculationTyp;
    }
    
    public void setIncomeCalculationTyp(String incomeCalculationTyp) {
        this.incomeCalculationTyp = incomeCalculationTyp;
    }

    public String getMaximumSubsidySts() {
        return this.maximumSubsidySts;
    }
    
    public void setMaximumSubsidySts(String maximumSubsidySts) {
        this.maximumSubsidySts = maximumSubsidySts;
    }

    public BigDecimal getMaximumSubsidyAmt() {
        return this.maximumSubsidyAmt;
    }
    
    public void setMaximumSubsidyAmt(BigDecimal maximumSubsidyAmt) {
        this.maximumSubsidyAmt = maximumSubsidyAmt;
    }

    public BigDecimal getMaximumSubsidycontractMsr() {
        return this.maximumSubsidycontractMsr;
    }
    
    public void setMaximumSubsidycontractMsr(BigDecimal maximumSubsidycontractMsr) {
        this.maximumSubsidycontractMsr = maximumSubsidycontractMsr;
    }

    public String getSubsidyPreferenceSts() {
        return this.subsidyPreferenceSts;
    }
    
    public void setSubsidyPreferenceSts(String subsidyPreferenceSts) {
        this.subsidyPreferenceSts = subsidyPreferenceSts;
    }

    public String getSubsidyFixSts() {
        return this.subsidyFixSts;
    }
    
    public void setSubsidyFixSts(String subsidyFixSts) {
        this.subsidyFixSts = subsidyFixSts;
    }

    public String getAutoNonautoSts() {
        return this.autoNonautoSts;
    }
    
    public void setAutoNonautoSts(String autoNonautoSts) {
        this.autoNonautoSts = autoNonautoSts;
    }

    public String getLeaseTyp() {
        return this.leaseTyp;
    }
    
    public void setLeaseTyp(String leaseTyp) {
        this.leaseTyp = leaseTyp;
    }

    public String getRentAsincomeInd() {
        return this.rentAsincomeInd;
    }
    
    public void setRentAsincomeInd(String rentAsincomeInd) {
        this.rentAsincomeInd = rentAsincomeInd;
    }

    public String getEtFeeamortizationMtd() {
        return this.etFeeamortizationMtd;
    }
    
    public void setEtFeeamortizationMtd(String etFeeamortizationMtd) {
        this.etFeeamortizationMtd = etFeeamortizationMtd;
    }

    public String getReferenceTrm() {
        return this.referenceTrm;
    }
    
    public void setReferenceTrm(String referenceTrm) {
        this.referenceTrm = referenceTrm;
    }

    public String getRevsFinanceTypeCde() {
        return this.revsFinanceTypeCde;
    }
    
    public void setRevsFinanceTypeCde(String revsFinanceTypeCde) {
        this.revsFinanceTypeCde = revsFinanceTypeCde;
    }

    public String getRegulationInd() {
        return this.regulationInd;
    }
    
    public void setRegulationInd(String regulationInd) {
        this.regulationInd = regulationInd;
    }

    public String getZeroInterestrteInd() {
        return this.zeroInterestrteInd;
    }
    
    public void setZeroInterestrteInd(String zeroInterestrteInd) {
        this.zeroInterestrteInd = zeroInterestrteInd;
    }

    public String getFppCode() {
        return this.fppCode;
    }
    
    public void setFppCode(String fppCode) {
        this.fppCode = fppCode;
    }

    public BigDecimal getIrateMin() {
        return this.irateMin;
    }
    
    public void setIrateMin(BigDecimal irateMin) {
        this.irateMin = irateMin;
    }

    public BigDecimal getIrateMax() {
        return this.irateMax;
    }
    
    public void setIrateMax(BigDecimal irateMax) {
        this.irateMax = irateMax;
    }

    public BigDecimal getIrateDefault() {
        return this.irateDefault;
    }
    
    public void setIrateDefault(BigDecimal irateDefault) {
        this.irateDefault = irateDefault;
    }

    public String getPsFlag() {
        return this.psFlag;
    }
    
    public void setPsFlag(String psFlag) {
        this.psFlag = psFlag;
    }

    public BigDecimal getLmsProductId() {
        return this.lmsProductId;
    }
    
    public void setLmsProductId(BigDecimal lmsProductId) {
        this.lmsProductId = lmsProductId;
    }

    public String getGstEarlypayoutInd() {
        return this.gstEarlypayoutInd;
    }
    
    public void setGstEarlypayoutInd(String gstEarlypayoutInd) {
        this.gstEarlypayoutInd = gstEarlypayoutInd;
    }

    public String getGstRvexclusiveInd() {
        return this.gstRvexclusiveInd;
    }
    
    public void setGstRvexclusiveInd(String gstRvexclusiveInd) {
        this.gstRvexclusiveInd = gstRvexclusiveInd;
    }

    public String getRvGstInd() {
        return this.rvGstInd;
    }
    
    public void setRvGstInd(String rvGstInd) {
        this.rvGstInd = rvGstInd;
    }

    public BigDecimal getReduceEtpenaltyAmt() {
        return this.reduceEtpenaltyAmt;
    }
    
    public void setReduceEtpenaltyAmt(BigDecimal reduceEtpenaltyAmt) {
        this.reduceEtpenaltyAmt = reduceEtpenaltyAmt;
    }

    public String getFreeManualallocationInd() {
        return this.freeManualallocationInd;
    }
    
    public void setFreeManualallocationInd(String freeManualallocationInd) {
        this.freeManualallocationInd = freeManualallocationInd;
    }

    public BigDecimal getDownPaymentPct() {
        return this.downPaymentPct;
    }
    
    public void setDownPaymentPct(BigDecimal downPaymentPct) {
        this.downPaymentPct = downPaymentPct;
    }

    public BigDecimal getDownPaymentAmt() {
        return this.downPaymentAmt;
    }
    
    public void setDownPaymentAmt(BigDecimal downPaymentAmt) {
        this.downPaymentAmt = downPaymentAmt;
    }

    public BigDecimal getRetailPriceAmt() {
        return this.retailPriceAmt;
    }
    
    public void setRetailPriceAmt(BigDecimal retailPriceAmt) {
        this.retailPriceAmt = retailPriceAmt;
    }

    public BigDecimal getRvPct() {
        return this.rvPct;
    }
    
    public void setRvPct(BigDecimal rvPct) {
        this.rvPct = rvPct;
    }

    public BigDecimal getFvPct() {
        return this.fvPct;
    }
    
    public void setFvPct(BigDecimal fvPct) {
        this.fvPct = fvPct;
    }

    public BigDecimal getFvAmt() {
        return this.fvAmt;
    }
    
    public void setFvAmt(BigDecimal fvAmt) {
        this.fvAmt = fvAmt;
    }

    public String getFinancialTyp() {
        return this.financialTyp;
    }
    
    public void setFinancialTyp(String financialTyp) {
        this.financialTyp = financialTyp;
    }

    public BigDecimal getMileageKmMsr() {
        return this.mileageKmMsr;
    }
    
    public void setMileageKmMsr(BigDecimal mileageKmMsr) {
        this.mileageKmMsr = mileageKmMsr;
    }

    public BigDecimal getMileageAllowanceAmt() {
        return this.mileageAllowanceAmt;
    }
    
    public void setMileageAllowanceAmt(BigDecimal mileageAllowanceAmt) {
        this.mileageAllowanceAmt = mileageAllowanceAmt;
    }

    public String getAssetConditionTyp() {
        return this.assetConditionTyp;
    }
    
    public void setAssetConditionTyp(String assetConditionTyp) {
        this.assetConditionTyp = assetConditionTyp;
    }

    public String getManufacturerYy() {
        return this.manufacturerYy;
    }
    
    public void setManufacturerYy(String manufacturerYy) {
        this.manufacturerYy = manufacturerYy;
    }

    public BigDecimal getDealerSubsidyPct() {
        return this.dealerSubsidyPct;
    }
    
    public void setDealerSubsidyPct(BigDecimal dealerSubsidyPct) {
        this.dealerSubsidyPct = dealerSubsidyPct;
    }

    public BigDecimal getDealerSubsidyAmt() {
        return this.dealerSubsidyAmt;
    }
    
    public void setDealerSubsidyAmt(BigDecimal dealerSubsidyAmt) {
        this.dealerSubsidyAmt = dealerSubsidyAmt;
    }

    public BigDecimal getManufacturerSubsidyPct() {
        return this.manufacturerSubsidyPct;
    }
    
    public void setManufacturerSubsidyPct(BigDecimal manufacturerSubsidyPct) {
        this.manufacturerSubsidyPct = manufacturerSubsidyPct;
    }

    public BigDecimal getManufacturerSubsidyAmt() {
        return this.manufacturerSubsidyAmt;
    }
    
    public void setManufacturerSubsidyAmt(BigDecimal manufacturerSubsidyAmt) {
        this.manufacturerSubsidyAmt = manufacturerSubsidyAmt;
    }

    public BigDecimal getRvAmt() {
        return this.rvAmt;
    }
    
    public void setRvAmt(BigDecimal rvAmt) {
        this.rvAmt = rvAmt;
    }

    public BigDecimal getDealerCommissionPct() {
        return this.dealerCommissionPct;
    }
    
    public void setDealerCommissionPct(BigDecimal dealerCommissionPct) {
        this.dealerCommissionPct = dealerCommissionPct;
    }

    public BigDecimal getDcltCommissionPct() {
        return this.dcltCommissionPct;
    }
    
    public void setDcltCommissionPct(BigDecimal dcltCommissionPct) {
        this.dcltCommissionPct = dcltCommissionPct;
    }

    public String getAssetMakeCde() {
        return this.assetMakeCde;
    }
    
    public void setAssetMakeCde(String assetMakeCde) {
        this.assetMakeCde = assetMakeCde;
    }

    public String getAssetModelCde() {
        return this.assetModelCde;
    }
    
    public void setAssetModelCde(String assetModelCde) {
        this.assetModelCde = assetModelCde;
    }

    public String getInterestMarginInd() {
        return this.interestMarginInd;
    }
    
    public void setInterestMarginInd(String interestMarginInd) {
        this.interestMarginInd = interestMarginInd;
    }

    public String getNfaVolcommInd() {
        return this.nfaVolcommInd;
    }
    
    public void setNfaVolcommInd(String nfaVolcommInd) {
        this.nfaVolcommInd = nfaVolcommInd;
    }

    public String getCommissionSubsidyInd() {
        return this.commissionSubsidyInd;
    }
    
    public void setCommissionSubsidyInd(String commissionSubsidyInd) {
        this.commissionSubsidyInd = commissionSubsidyInd;
    }

    public BigDecimal getContractTrm() {
        return this.contractTrm;
    }
    
    public void setContractTrm(BigDecimal contractTrm) {
        this.contractTrm = contractTrm;
    }

    public BigDecimal getInterestRte() {
        return this.interestRte;
    }
    
    public void setInterestRte(BigDecimal interestRte) {
        this.interestRte = interestRte;
    }

    public String getOwnershipTransferInd() {
        return this.ownershipTransferInd;
    }
    
    public void setOwnershipTransferInd(String ownershipTransferInd) {
        this.ownershipTransferInd = ownershipTransferInd;
    }

    public BigDecimal getOwnershipTransferDd() {
        return this.ownershipTransferDd;
    }
    
    public void setOwnershipTransferDd(BigDecimal ownershipTransferDd) {
        this.ownershipTransferDd = ownershipTransferDd;
    }

    public String getWithholdingTaxInd() {
        return this.withholdingTaxInd;
    }
    
    public void setWithholdingTaxInd(String withholdingTaxInd) {
        this.withholdingTaxInd = withholdingTaxInd;
    }

    public BigDecimal getExceptionrateLimitMsr() {
        return this.exceptionrateLimitMsr;
    }
    
    public void setExceptionrateLimitMsr(BigDecimal exceptionrateLimitMsr) {
        this.exceptionrateLimitMsr = exceptionrateLimitMsr;
    }

    public String getImmediateRentalmodifyInd() {
        return this.immediateRentalmodifyInd;
    }
    
    public void setImmediateRentalmodifyInd(String immediateRentalmodifyInd) {
        this.immediateRentalmodifyInd = immediateRentalmodifyInd;
    }

    public String getFutureValueTyp() {
        return this.futureValueTyp;
    }
    
    public void setFutureValueTyp(String futureValueTyp) {
        this.futureValueTyp = futureValueTyp;
    }

    public BigDecimal getImediateRentalmodificationDd() {
        return this.imediateRentalmodificationDd;
    }
    
    public void setImediateRentalmodificationDd(BigDecimal imediateRentalmodificationDd) {
        this.imediateRentalmodificationDd = imediateRentalmodificationDd;
    }

    public String getBaseratePriorityTyp() {
        return this.baseratePriorityTyp;
    }
    
    public void setBaseratePriorityTyp(String baseratePriorityTyp) {
        this.baseratePriorityTyp = baseratePriorityTyp;
    }

    public String getOdCalcbaseSts() {
        return this.odCalcbaseSts;
    }
    
    public void setOdCalcbaseSts(String odCalcbaseSts) {
        this.odCalcbaseSts = odCalcbaseSts;
    }

    public BigDecimal getOdInterestPct() {
        return this.odInterestPct;
    }
    
    public void setOdInterestPct(BigDecimal odInterestPct) {
        this.odInterestPct = odInterestPct;
    }

    public BigDecimal getCommissionRte() {
        return this.commissionRte;
    }
    
    public void setCommissionRte(BigDecimal commissionRte) {
        this.commissionRte = commissionRte;
    }

    public BigDecimal getUsedcarCommPct() {
        return this.usedcarCommPct;
    }
    
    public void setUsedcarCommPct(BigDecimal usedcarCommPct) {
        this.usedcarCommPct = usedcarCommPct;
    }

    public String getListCarpriceInd() {
        return this.listCarpriceInd;
    }
    
    public void setListCarpriceInd(String listCarpriceInd) {
        this.listCarpriceInd = listCarpriceInd;
    }

    public String getInterestRteInd() {
        return this.interestRteInd;
    }
    
    public void setInterestRteInd(String interestRteInd) {
        this.interestRteInd = interestRteInd;
    }

    public String getZeroRentalInd() {
        return this.zeroRentalInd;
    }
    
    public void setZeroRentalInd(String zeroRentalInd) {
        this.zeroRentalInd = zeroRentalInd;
    }

    public String getEqualPrincipalInd() {
        return this.equalPrincipalInd;
    }
    
    public void setEqualPrincipalInd(String equalPrincipalInd) {
        this.equalPrincipalInd = equalPrincipalInd;
    }

    public BigDecimal getNoOfzeroRental() {
        return this.noOfzeroRental;
    }
    
    public void setNoOfzeroRental(BigDecimal noOfzeroRental) {
        this.noOfzeroRental = noOfzeroRental;
    }

    public String getStructuredRentalTyp() {
        return this.structuredRentalTyp;
    }
    
    public void setStructuredRentalTyp(String structuredRentalTyp) {
        this.structuredRentalTyp = structuredRentalTyp;
    }

    public String getFleetCompIndivInd() {
        return this.fleetCompIndivInd;
    }
    
    public void setFleetCompIndivInd(String fleetCompIndivInd) {
        this.fleetCompIndivInd = fleetCompIndivInd;
    }

    public BigDecimal getGracePeriod() {
        return this.gracePeriod;
    }
    
    public void setGracePeriod(BigDecimal gracePeriod) {
        this.gracePeriod = gracePeriod;
    }

    public String getAutoLoanInd() {
        return this.autoLoanInd;
    }
    
    public void setAutoLoanInd(String autoLoanInd) {
        this.autoLoanInd = autoLoanInd;
    }

    public String getProductAreaTyp() {
        return this.productAreaTyp;
    }
    
    public void setProductAreaTyp(String productAreaTyp) {
        this.productAreaTyp = productAreaTyp;
    }

    public String getRestructureFixtovarInd() {
        return this.restructureFixtovarInd;
    }
    
    public void setRestructureFixtovarInd(String restructureFixtovarInd) {
        this.restructureFixtovarInd = restructureFixtovarInd;
    }

    public String getRestructureOdinterestInd() {
        return this.restructureOdinterestInd;
    }
    
    public void setRestructureOdinterestInd(String restructureOdinterestInd) {
        this.restructureOdinterestInd = restructureOdinterestInd;
    }

    public String getRestructureOdrateTyp() {
        return this.restructureOdrateTyp;
    }
    
    public void setRestructureOdrateTyp(String restructureOdrateTyp) {
        this.restructureOdrateTyp = restructureOdrateTyp;
    }

    public BigDecimal getRestructureOdinterestPct() {
        return this.restructureOdinterestPct;
    }
    
    public void setRestructureOdinterestPct(BigDecimal restructureOdinterestPct) {
        this.restructureOdinterestPct = restructureOdinterestPct;
    }

    public String getHandlingFeeInd() {
        return this.handlingFeeInd;
    }
    
    public void setHandlingFeeInd(String handlingFeeInd) {
        this.handlingFeeInd = handlingFeeInd;
    }

    public String getOverdueRateTyp() {
        return this.overdueRateTyp;
    }
    
    public void setOverdueRateTyp(String overdueRateTyp) {
        this.overdueRateTyp = overdueRateTyp;
    }

    public String getGlFpCde() {
        return this.glFpCde;
    }
    
    public void setGlFpCde(String glFpCde) {
        this.glFpCde = glFpCde;
    }

    public String getSourceCode() {
        return this.sourceCode;
    }
    
    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public Date getEtlDate() {
        return this.etlDate;
    }
    
    public void setEtlDate(Date etlDate) {
        this.etlDate = etlDate;
    }
   





}