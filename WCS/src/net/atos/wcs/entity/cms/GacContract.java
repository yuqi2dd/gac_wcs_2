package net.atos.wcs.entity.cms;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

/**
 * Contract entity. @author MyEclipse Persistence Tools
 */

public class GacContract implements java.io.Serializable {

	// Fields

	private Long contractId;
	private GacContract contract;
	private String stateCde;
	private String requestTypeCde;
	private String requestStatusCde;
	private String cityCde;
	private String loanGradeCde;
	private Long leaseAgreementId;
	private Long rentalAgreementId;
	private String paymentModeCde;
	private String externalContractNbr;
	private Integer contractTrm;
	private Integer contractMinimumTrm;
	private String actInd;
	private Date contractStartDte;
	private Date contractEndDte;
	private Date contractActivationDte;
	private Date contractCreationDte;
	private String proposalNbr;
	private Date proposalCreationDte;
	private Date proposalEndDte;
	private Double proposalAmt;
	private Date settlementStartDte;
	private Date settlementEndDte;
	private String collateralSecurityInd;
	private String overdueInterestInd;
	private String invoiceInd;
	private Integer paymentDd;
	private Date bosExpiryDte;
	private Date executionDte;
	private String insertedBy;
	private BigDecimal generalProvisionRte;
	private BigDecimal generalProvisionAmt;
	private Date generalProvisionDte;
	private BigDecimal spValueAmt;
	private BigDecimal specificProvisionRte;
	private BigDecimal specificProvisionAmt;
	private Date specificProvisionDte;
	private Integer subsidyTrm;
	private BigDecimal spReversalAmt;
	private BigDecimal subsidyAmt;
	private String oldRequeststatusCde;
	private String oldRequesttypeCde;
	private Date oldExecutionDte;
	private Integer numberofModificationMsr;
	private Date nextRentaldueDte;
	private Integer overdueDd;
	private String liveSts;
	private BigDecimal costofFundRte;
	private BigDecimal installmentAmt;
	private Date contractMaturityDte;
	private BigDecimal shortfallAmt;
	private BigDecimal writeoffAmt;
	private Date contractClosingDte;
	private String contractTyp;
	private BigDecimal refundAmt;
	private BigDecimal firstrentalDeductionAmt;
	private BigDecimal chargeDeductionAmt;
	private String refundSts;
	private String incomeSuspenseInd;
	private Date incomeSuspenseDte;
	private BigDecimal incomeSuspenseAmt;
	private String firstrentalDeductionInd;
	private String chargeDeductionInd;
	private String assetMarkstatusCde;
	private String reminderTypeCde;
	private Date reminderDte;
	private String closingInd;
	private BigDecimal totalSubsidyAmt;
	private String leaseAgreementInd;
	private String rentalAgreementInd;
	private String privateSaleInd;
	private String totalInstallmentNbr;
	private String legalReferenceNbr;
	private String bpayNbr;
	private Date contractAgreementDte;
	private String historyInd;
	private BigDecimal openingBalanceAmt;
	private Date openingBalanceDte;
	private Long etQuotationId;
	private String payableSts;
	private BigDecimal incomeAmt;
	private BigDecimal netRefundAmt;
	private BigDecimal oldSuspenseAmt;
	private BigDecimal suspenseMontheffectAmt;
	private BigDecimal suspenseReversalAmt;
	private Date securitizationDte;
	private String securitizationInd;
	private Date monitoringDte;
	private String monitoringInd;
	private Date fimisReviewDte;
	private BigDecimal virUnearnedAmt;
	private BigDecimal variablePosAmt;
	private Integer suspenseRentalMsr;
	private BigDecimal dealerRefundAmt;
	private BigDecimal variplusAdjustmentAmt;
	private String secondaryPaymodeInd;
	private String multipleAssetInd;
	private String externalRefinanceInd;
	private String secondaryPaymentModeCde;
	private String etFormulaTyp;
	private String buybackInd;
	private BigDecimal gstclaimShortfallAmt;
	private String brokerInd;
	private String subsidyCalcMtd;
	private BigDecimal subsidyRte;
	private BigDecimal subsidizedIrrRte;
	private String proposalRecommendedBy;
	private String proposalApprovedBy;
	private String pointScoreSts;
	private Long weekDay;
	private BigDecimal principalWriteoffAmt;
	private BigDecimal rentalWriteoffAmt;
	private String paymentFrequencyCde;
	private Date repossessletterReplyDte;
	private Date maturityletterReplyDte;
	private BigDecimal writeoffSettleAmt;
	private Date contractOverdueDte;
	private Date contractDefaultDte;
	private Date contractRemarketingDte;
	private String sendRemindersInd;
	private Date lastOverduereminderDte;
	private Date lastDefaultreminderDte;
	private String creditRatingCde;
	private String overMillionInd;
	private String clawbackRecoveredInd;
	private String refundPaymentmodeCde;
	private BigDecimal repossessionRegisterAmt;
	private BigDecimal assetSaleAmt;
	private Date redemptionExpiryDte;
	private Integer bpAccountSeq;
	private BigDecimal ctrTotalRefundAmt;
	private BigDecimal etNetpresentAmt;
	private String wholesaleContraInd;
	private String payeeNme;
	private String payeeAccountNbr;
	private BigDecimal accruedGstAmt;
	private BigDecimal gstAdjustmentAmt;
	private BigDecimal accruedGstsettlementAmt;
	private String internalContractNbr;
	private String refinanceDealInd;
	private BigDecimal writeoffGstsettleAmt;
	private BigDecimal shortfallSettleAmt;
	private BigDecimal payoutIncomeAmt;
	private BigDecimal dealerIncomeAmt;
	private BigDecimal taxSubsidyAmt;
	private String agreementTyp;
	private String createdBy;
	private Date creationDte;
	private String generateCouponInd;
	private String generateBpayInd;
	private String newCustomerInd;
	private String chequeNbr;
	private String companyCode;
	private Long bpRefundId;
	private String refundRoleCde;
	private String proposalInd;
	private BigDecimal suspenseSubsidyreversalAmt;
	private BigDecimal subsidySuspenseAmt;
	private String subsidySuspenseInd;
	private BigDecimal suspenseIncomereversalAmt;
	private BigDecimal shortfallNetAmt;
	private Integer rentalSuspenseMm;
	private BigDecimal vatSuspenseAmt;
	private BigDecimal suspenseVatreversalAmt;
	private String nettingOffInd;
	private Date contractEstablishmentDte;
	private Date contractSignDte;
	private Date confirmationLetterDte;
	private String lrGuranteeInd;
	private String lrCompletedInd;
	private String insuranceClaimInd;
	private String normalDdpickInd;
	private String spSapInd;
	private BigDecimal specificProvisionOldAmt;
	private BigDecimal generalProvisionOldAmt;
	private BigDecimal overdueSuspenseAmt;
	private BigDecimal suspenseOverduereversalAmt;
	private Long sequenceNbr;
	private Integer suspenseDd;
	private Integer highOverdueDd;
	private String isPletterGenerted;
	private Integer lnclsOverdueDd;
	private Date constructionCompDte;
	private String areaTypeCde;
	private String paymentTranch;
	private Date paymentBaseDte;
	private String lnclsMde;
	private String lnclsReasonCde;
	private Long fcContractId;
	private String fcProposalNbr;
	private String fcContractNbr;
	private String rentalMonthendInd;
	private Long advCompanyId;
	private String guaranteeMethodCde;
	private Integer financialProductId;
	private String jntInd;
	private Long jntFncrBpId;
	//private String absMark;
	//private Date absMarkDate;
	

	// Constructors

	

	/** default constructor */
	public GacContract() {
	}

	/** minimal constructor */
	public GacContract(Long contractId, String nettingOffInd) {
		this.contractId = contractId;
		this.nettingOffInd = nettingOffInd;
	}

	// Property accessors

	public Long getContractId() {
		return this.contractId;
	}

	public void setContractId(Long contractId) {
		this.contractId = contractId;
	}

	public GacContract getContract() {
		return this.contract;
	}

	public void setContract(GacContract contract) {
		this.contract = contract;
	}

	public Integer getFinancialProductId() {
		return financialProductId;
	}

	public void setFinancialProductId(Integer financialProductId) {
		this.financialProductId = financialProductId;
	}
	public String getStateCde() {
		return stateCde;
	}

	public void setStateCde(String stateCde) {
		this.stateCde = stateCde;
	}

	public String getRequestTypeCde() {
		return requestTypeCde;
	}

	public void setRequestTypeCde(String requestTypeCde) {
		this.requestTypeCde = requestTypeCde;
	}

	public String getRequestStatusCde() {
		return requestStatusCde;
	}

	public void setRequestStatusCde(String requestStatusCde) {
		this.requestStatusCde = requestStatusCde;
	}

	public String getCityCde() {
		return cityCde;
	}

	public void setCityCde(String cityCde) {
		this.cityCde = cityCde;
	}

	public String getLoanGradeCde() {
		return this.loanGradeCde;
	}

	public void setLoanGradeCde(String loanGradeCde) {
		this.loanGradeCde = loanGradeCde;
	}

	public Long getLeaseAgreementId() {
		return this.leaseAgreementId;
	}

	public void setLeaseAgreementId(Long leaseAgreementId) {
		this.leaseAgreementId = leaseAgreementId;
	}

	public Long getRentalAgreementId() {
		return this.rentalAgreementId;
	}

	public void setRentalAgreementId(Long rentalAgreementId) {
		this.rentalAgreementId = rentalAgreementId;
	}

	public String getPaymentModeCde() {
		return this.paymentModeCde;
	}

	public void setPaymentModeCde(String paymentModeCde) {
		this.paymentModeCde = paymentModeCde;
	}

	public String getExternalContractNbr() {
		return this.externalContractNbr;
	}

	public void setExternalContractNbr(String externalContractNbr) {
		this.externalContractNbr = externalContractNbr;
	}

	public Integer getContractTrm() {
		return this.contractTrm;
	}

	public void setContractTrm(Integer contractTrm) {
		this.contractTrm = contractTrm;
	}

	public Integer getContractMinimumTrm() {
		return this.contractMinimumTrm;
	}

	public void setContractMinimumTrm(Integer contractMinimumTrm) {
		this.contractMinimumTrm = contractMinimumTrm;
	}

	public String getActInd() {
		return this.actInd;
	}

	public void setActInd(String actInd) {
		this.actInd = actInd;
	}

	public Date getContractStartDte() {
		return this.contractStartDte;
	}

	public void setContractStartDte(Date contractStartDte) {
		this.contractStartDte = contractStartDte;
	}

	public Date getContractEndDte() {
		return this.contractEndDte;
	}

	public void setContractEndDte(Date contractEndDte) {
		this.contractEndDte = contractEndDte;
	}

	public Date getContractActivationDte() {
		return this.contractActivationDte;
	}

	public void setContractActivationDte(Date contractActivationDte) {
		this.contractActivationDte = contractActivationDte;
	}

	public Date getContractCreationDte() {
		return this.contractCreationDte;
	}

	public void setContractCreationDte(Date contractCreationDte) {
		this.contractCreationDte = contractCreationDte;
	}

	public String getProposalNbr() {
		return this.proposalNbr;
	}

	public void setProposalNbr(String proposalNbr) {
		this.proposalNbr = proposalNbr;
	}

	public Date getProposalCreationDte() {
		return this.proposalCreationDte;
	}

	public void setProposalCreationDte(Date proposalCreationDte) {
		this.proposalCreationDte = proposalCreationDte;
	}

	public Date getProposalEndDte() {
		return this.proposalEndDte;
	}

	public void setProposalEndDte(Date proposalEndDte) {
		this.proposalEndDte = proposalEndDte;
	}

	public Double getProposalAmt() {
		return this.proposalAmt;
	}

	public void setProposalAmt(Double proposalAmt) {
		this.proposalAmt = proposalAmt;
	}

	public Date getSettlementStartDte() {
		return this.settlementStartDte;
	}

	public void setSettlementStartDte(Date settlementStartDte) {
		this.settlementStartDte = settlementStartDte;
	}

	public Date getSettlementEndDte() {
		return this.settlementEndDte;
	}

	public void setSettlementEndDte(Date settlementEndDte) {
		this.settlementEndDte = settlementEndDte;
	}

	public String getCollateralSecurityInd() {
		return this.collateralSecurityInd;
	}

	public void setCollateralSecurityInd(String collateralSecurityInd) {
		this.collateralSecurityInd = collateralSecurityInd;
	}

	public String getOverdueInterestInd() {
		return this.overdueInterestInd;
	}

	public void setOverdueInterestInd(String overdueInterestInd) {
		this.overdueInterestInd = overdueInterestInd;
	}

	public String getInvoiceInd() {
		return this.invoiceInd;
	}

	public void setInvoiceInd(String invoiceInd) {
		this.invoiceInd = invoiceInd;
	}

	public Integer getPaymentDd() {
		return this.paymentDd;
	}

	public void setPaymentDd(Integer paymentDd) {
		this.paymentDd = paymentDd;
	}

	public Date getBosExpiryDte() {
		return this.bosExpiryDte;
	}

	public void setBosExpiryDte(Date bosExpiryDte) {
		this.bosExpiryDte = bosExpiryDte;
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

	public BigDecimal getGeneralProvisionRte() {
		return this.generalProvisionRte;
	}

	public void setGeneralProvisionRte(BigDecimal generalProvisionRte) {
		this.generalProvisionRte = generalProvisionRte;
	}

	public BigDecimal getGeneralProvisionAmt() {
		return this.generalProvisionAmt;
	}

	public void setGeneralProvisionAmt(BigDecimal generalProvisionAmt) {
		this.generalProvisionAmt = generalProvisionAmt;
	}

	public Date getGeneralProvisionDte() {
		return this.generalProvisionDte;
	}

	public void setGeneralProvisionDte(Date generalProvisionDte) {
		this.generalProvisionDte = generalProvisionDte;
	}

	public BigDecimal getSpValueAmt() {
		return this.spValueAmt;
	}

	public void setSpValueAmt(BigDecimal spValueAmt) {
		this.spValueAmt = spValueAmt;
	}

	public BigDecimal getSpecificProvisionRte() {
		return this.specificProvisionRte;
	}

	public void setSpecificProvisionRte(BigDecimal specificProvisionRte) {
		this.specificProvisionRte = specificProvisionRte;
	}

	public BigDecimal getSpecificProvisionAmt() {
		return this.specificProvisionAmt;
	}

	public void setSpecificProvisionAmt(BigDecimal specificProvisionAmt) {
		this.specificProvisionAmt = specificProvisionAmt;
	}

	public Date getSpecificProvisionDte() {
		return this.specificProvisionDte;
	}

	public void setSpecificProvisionDte(Date specificProvisionDte) {
		this.specificProvisionDte = specificProvisionDte;
	}

	public Integer getSubsidyTrm() {
		return this.subsidyTrm;
	}

	public void setSubsidyTrm(Integer subsidyTrm) {
		this.subsidyTrm = subsidyTrm;
	}

	public BigDecimal getSpReversalAmt() {
		return this.spReversalAmt;
	}

	public void setSpReversalAmt(BigDecimal spReversalAmt) {
		this.spReversalAmt = spReversalAmt;
	}

	public BigDecimal getSubsidyAmt() {
		return this.subsidyAmt;
	}

	public void setSubsidyAmt(BigDecimal subsidyAmt) {
		this.subsidyAmt = subsidyAmt;
	}

	public String getOldRequeststatusCde() {
		return this.oldRequeststatusCde;
	}

	public void setOldRequeststatusCde(String oldRequeststatusCde) {
		this.oldRequeststatusCde = oldRequeststatusCde;
	}

	public String getOldRequesttypeCde() {
		return this.oldRequesttypeCde;
	}

	public void setOldRequesttypeCde(String oldRequesttypeCde) {
		this.oldRequesttypeCde = oldRequesttypeCde;
	}

	public Date getOldExecutionDte() {
		return this.oldExecutionDte;
	}

	public void setOldExecutionDte(Date oldExecutionDte) {
		this.oldExecutionDte = oldExecutionDte;
	}

	public Integer getNumberofModificationMsr() {
		return this.numberofModificationMsr;
	}

	public void setNumberofModificationMsr(Integer numberofModificationMsr) {
		this.numberofModificationMsr = numberofModificationMsr;
	}

	public Date getNextRentaldueDte() {
		return this.nextRentaldueDte;
	}

	public void setNextRentaldueDte(Date nextRentaldueDte) {
		this.nextRentaldueDte = nextRentaldueDte;
	}

	public Integer getOverdueDd() {
		return this.overdueDd;
	}

	public void setOverdueDd(Integer overdueDd) {
		this.overdueDd = overdueDd;
	}

	public String getLiveSts() {
		return this.liveSts;
	}

	public void setLiveSts(String liveSts) {
		this.liveSts = liveSts;
	}

	public BigDecimal getCostofFundRte() {
		return this.costofFundRte;
	}

	public void setCostofFundRte(BigDecimal costofFundRte) {
		this.costofFundRte = costofFundRte;
	}

	public BigDecimal getInstallmentAmt() {
		return this.installmentAmt;
	}

	public void setInstallmentAmt(BigDecimal installmentAmt) {
		this.installmentAmt = installmentAmt;
	}

	public Date getContractMaturityDte() {
		return this.contractMaturityDte;
	}

	public void setContractMaturityDte(Date contractMaturityDte) {
		this.contractMaturityDte = contractMaturityDte;
	}

	public BigDecimal getShortfallAmt() {
		return this.shortfallAmt;
	}

	public void setShortfallAmt(BigDecimal shortfallAmt) {
		this.shortfallAmt = shortfallAmt;
	}

	public BigDecimal getWriteoffAmt() {
		return this.writeoffAmt;
	}

	public void setWriteoffAmt(BigDecimal writeoffAmt) {
		this.writeoffAmt = writeoffAmt;
	}

	public Date getContractClosingDte() {
		return this.contractClosingDte;
	}

	public void setContractClosingDte(Date contractClosingDte) {
		this.contractClosingDte = contractClosingDte;
	}

	public String getContractTyp() {
		return this.contractTyp;
	}

	public void setContractTyp(String contractTyp) {
		this.contractTyp = contractTyp;
	}

	public BigDecimal getRefundAmt() {
		return this.refundAmt;
	}

	public void setRefundAmt(BigDecimal refundAmt) {
		this.refundAmt = refundAmt;
	}

	public BigDecimal getFirstrentalDeductionAmt() {
		return this.firstrentalDeductionAmt;
	}

	public void setFirstrentalDeductionAmt(BigDecimal firstrentalDeductionAmt) {
		this.firstrentalDeductionAmt = firstrentalDeductionAmt;
	}

	public BigDecimal getChargeDeductionAmt() {
		return this.chargeDeductionAmt;
	}

	public void setChargeDeductionAmt(BigDecimal chargeDeductionAmt) {
		this.chargeDeductionAmt = chargeDeductionAmt;
	}

	public String getRefundSts() {
		return this.refundSts;
	}

	public void setRefundSts(String refundSts) {
		this.refundSts = refundSts;
	}

	public String getIncomeSuspenseInd() {
		return this.incomeSuspenseInd;
	}

	public void setIncomeSuspenseInd(String incomeSuspenseInd) {
		this.incomeSuspenseInd = incomeSuspenseInd;
	}

	public Date getIncomeSuspenseDte() {
		return this.incomeSuspenseDte;
	}

	public void setIncomeSuspenseDte(Date incomeSuspenseDte) {
		this.incomeSuspenseDte = incomeSuspenseDte;
	}

	public BigDecimal getIncomeSuspenseAmt() {
		return this.incomeSuspenseAmt;
	}

	public void setIncomeSuspenseAmt(BigDecimal incomeSuspenseAmt) {
		this.incomeSuspenseAmt = incomeSuspenseAmt;
	}

	public String getFirstrentalDeductionInd() {
		return this.firstrentalDeductionInd;
	}

	public void setFirstrentalDeductionInd(String firstrentalDeductionInd) {
		this.firstrentalDeductionInd = firstrentalDeductionInd;
	}

	public String getChargeDeductionInd() {
		return this.chargeDeductionInd;
	}

	public void setChargeDeductionInd(String chargeDeductionInd) {
		this.chargeDeductionInd = chargeDeductionInd;
	}

	public String getAssetMarkstatusCde() {
		return this.assetMarkstatusCde;
	}

	public void setAssetMarkstatusCde(String assetMarkstatusCde) {
		this.assetMarkstatusCde = assetMarkstatusCde;
	}

	public String getReminderTypeCde() {
		return this.reminderTypeCde;
	}

	public void setReminderTypeCde(String reminderTypeCde) {
		this.reminderTypeCde = reminderTypeCde;
	}

	public Date getReminderDte() {
		return this.reminderDte;
	}

	public void setReminderDte(Date reminderDte) {
		this.reminderDte = reminderDte;
	}

	public String getClosingInd() {
		return this.closingInd;
	}

	public void setClosingInd(String closingInd) {
		this.closingInd = closingInd;
	}

	public BigDecimal getTotalSubsidyAmt() {
		return this.totalSubsidyAmt;
	}

	public void setTotalSubsidyAmt(BigDecimal totalSubsidyAmt) {
		this.totalSubsidyAmt = totalSubsidyAmt;
	}

	public String getLeaseAgreementInd() {
		return this.leaseAgreementInd;
	}

	public void setLeaseAgreementInd(String leaseAgreementInd) {
		this.leaseAgreementInd = leaseAgreementInd;
	}

	public String getRentalAgreementInd() {
		return this.rentalAgreementInd;
	}

	public void setRentalAgreementInd(String rentalAgreementInd) {
		this.rentalAgreementInd = rentalAgreementInd;
	}

	public String getPrivateSaleInd() {
		return this.privateSaleInd;
	}

	public void setPrivateSaleInd(String privateSaleInd) {
		this.privateSaleInd = privateSaleInd;
	}

	public String getTotalInstallmentNbr() {
		return this.totalInstallmentNbr;
	}

	public void setTotalInstallmentNbr(String totalInstallmentNbr) {
		this.totalInstallmentNbr = totalInstallmentNbr;
	}

	public String getLegalReferenceNbr() {
		return this.legalReferenceNbr;
	}

	public void setLegalReferenceNbr(String legalReferenceNbr) {
		this.legalReferenceNbr = legalReferenceNbr;
	}

	public String getBpayNbr() {
		return this.bpayNbr;
	}

	public void setBpayNbr(String bpayNbr) {
		this.bpayNbr = bpayNbr;
	}

	public Date getContractAgreementDte() {
		return this.contractAgreementDte;
	}

	public void setContractAgreementDte(Date contractAgreementDte) {
		this.contractAgreementDte = contractAgreementDte;
	}

	public String getHistoryInd() {
		return this.historyInd;
	}

	public void setHistoryInd(String historyInd) {
		this.historyInd = historyInd;
	}

	public BigDecimal getOpeningBalanceAmt() {
		return this.openingBalanceAmt;
	}

	public void setOpeningBalanceAmt(BigDecimal openingBalanceAmt) {
		this.openingBalanceAmt = openingBalanceAmt;
	}

	public Date getOpeningBalanceDte() {
		return this.openingBalanceDte;
	}

	public void setOpeningBalanceDte(Date openingBalanceDte) {
		this.openingBalanceDte = openingBalanceDte;
	}

	public Long getEtQuotationId() {
		return this.etQuotationId;
	}

	public void setEtQuotationId(Long etQuotationId) {
		this.etQuotationId = etQuotationId;
	}

	public String getPayableSts() {
		return this.payableSts;
	}

	public void setPayableSts(String payableSts) {
		this.payableSts = payableSts;
	}

	public BigDecimal getIncomeAmt() {
		return this.incomeAmt;
	}

	public void setIncomeAmt(BigDecimal incomeAmt) {
		this.incomeAmt = incomeAmt;
	}

	public BigDecimal getNetRefundAmt() {
		return this.netRefundAmt;
	}

	public void setNetRefundAmt(BigDecimal netRefundAmt) {
		this.netRefundAmt = netRefundAmt;
	}

	public BigDecimal getOldSuspenseAmt() {
		return this.oldSuspenseAmt;
	}

	public void setOldSuspenseAmt(BigDecimal oldSuspenseAmt) {
		this.oldSuspenseAmt = oldSuspenseAmt;
	}

	public BigDecimal getSuspenseMontheffectAmt() {
		return this.suspenseMontheffectAmt;
	}

	public void setSuspenseMontheffectAmt(BigDecimal suspenseMontheffectAmt) {
		this.suspenseMontheffectAmt = suspenseMontheffectAmt;
	}

	public BigDecimal getSuspenseReversalAmt() {
		return this.suspenseReversalAmt;
	}

	public void setSuspenseReversalAmt(BigDecimal suspenseReversalAmt) {
		this.suspenseReversalAmt = suspenseReversalAmt;
	}

	public Date getSecuritizationDte() {
		return this.securitizationDte;
	}

	public void setSecuritizationDte(Date securitizationDte) {
		this.securitizationDte = securitizationDte;
	}

	public String getSecuritizationInd() {
		return this.securitizationInd;
	}

	public void setSecuritizationInd(String securitizationInd) {
		this.securitizationInd = securitizationInd;
	}

	public Date getMonitoringDte() {
		return this.monitoringDte;
	}

	public void setMonitoringDte(Date monitoringDte) {
		this.monitoringDte = monitoringDte;
	}

	public String getMonitoringInd() {
		return this.monitoringInd;
	}

	public void setMonitoringInd(String monitoringInd) {
		this.monitoringInd = monitoringInd;
	}

	public Date getFimisReviewDte() {
		return this.fimisReviewDte;
	}

	public void setFimisReviewDte(Date fimisReviewDte) {
		this.fimisReviewDte = fimisReviewDte;
	}

	public BigDecimal getVirUnearnedAmt() {
		return this.virUnearnedAmt;
	}

	public void setVirUnearnedAmt(BigDecimal virUnearnedAmt) {
		this.virUnearnedAmt = virUnearnedAmt;
	}

	public BigDecimal getVariablePosAmt() {
		return this.variablePosAmt;
	}

	public void setVariablePosAmt(BigDecimal variablePosAmt) {
		this.variablePosAmt = variablePosAmt;
	}

	public Integer getSuspenseRentalMsr() {
		return this.suspenseRentalMsr;
	}

	public void setSuspenseRentalMsr(Integer suspenseRentalMsr) {
		this.suspenseRentalMsr = suspenseRentalMsr;
	}

	public BigDecimal getDealerRefundAmt() {
		return this.dealerRefundAmt;
	}

	public void setDealerRefundAmt(BigDecimal dealerRefundAmt) {
		this.dealerRefundAmt = dealerRefundAmt;
	}

	public BigDecimal getVariplusAdjustmentAmt() {
		return this.variplusAdjustmentAmt;
	}

	public void setVariplusAdjustmentAmt(BigDecimal variplusAdjustmentAmt) {
		this.variplusAdjustmentAmt = variplusAdjustmentAmt;
	}

	public String getSecondaryPaymodeInd() {
		return this.secondaryPaymodeInd;
	}

	public void setSecondaryPaymodeInd(String secondaryPaymodeInd) {
		this.secondaryPaymodeInd = secondaryPaymodeInd;
	}

	public String getMultipleAssetInd() {
		return this.multipleAssetInd;
	}

	public void setMultipleAssetInd(String multipleAssetInd) {
		this.multipleAssetInd = multipleAssetInd;
	}

	public String getExternalRefinanceInd() {
		return this.externalRefinanceInd;
	}

	public void setExternalRefinanceInd(String externalRefinanceInd) {
		this.externalRefinanceInd = externalRefinanceInd;
	}

	public String getSecondaryPaymentModeCde() {
		return this.secondaryPaymentModeCde;
	}

	public void setSecondaryPaymentModeCde(String secondaryPaymentModeCde) {
		this.secondaryPaymentModeCde = secondaryPaymentModeCde;
	}

	public String getEtFormulaTyp() {
		return this.etFormulaTyp;
	}

	public void setEtFormulaTyp(String etFormulaTyp) {
		this.etFormulaTyp = etFormulaTyp;
	}

	public String getBuybackInd() {
		return this.buybackInd;
	}

	public void setBuybackInd(String buybackInd) {
		this.buybackInd = buybackInd;
	}

	public BigDecimal getGstclaimShortfallAmt() {
		return this.gstclaimShortfallAmt;
	}

	public void setGstclaimShortfallAmt(BigDecimal gstclaimShortfallAmt) {
		this.gstclaimShortfallAmt = gstclaimShortfallAmt;
	}

	public String getBrokerInd() {
		return this.brokerInd;
	}

	public void setBrokerInd(String brokerInd) {
		this.brokerInd = brokerInd;
	}

	public String getSubsidyCalcMtd() {
		return this.subsidyCalcMtd;
	}

	public void setSubsidyCalcMtd(String subsidyCalcMtd) {
		this.subsidyCalcMtd = subsidyCalcMtd;
	}

	public BigDecimal getSubsidyRte() {
		return this.subsidyRte;
	}

	public void setSubsidyRte(BigDecimal subsidyRte) {
		this.subsidyRte = subsidyRte;
	}

	public BigDecimal getSubsidizedIrrRte() {
		return this.subsidizedIrrRte;
	}

	public void setSubsidizedIrrRte(BigDecimal subsidizedIrrRte) {
		this.subsidizedIrrRte = subsidizedIrrRte;
	}

	public String getProposalRecommendedBy() {
		return this.proposalRecommendedBy;
	}

	public void setProposalRecommendedBy(String proposalRecommendedBy) {
		this.proposalRecommendedBy = proposalRecommendedBy;
	}

	public String getProposalApprovedBy() {
		return this.proposalApprovedBy;
	}

	public void setProposalApprovedBy(String proposalApprovedBy) {
		this.proposalApprovedBy = proposalApprovedBy;
	}

	public String getPointScoreSts() {
		return this.pointScoreSts;
	}

	public void setPointScoreSts(String pointScoreSts) {
		this.pointScoreSts = pointScoreSts;
	}

	public Long getWeekDay() {
		return this.weekDay;
	}

	public void setWeekDay(Long weekDay) {
		this.weekDay = weekDay;
	}

	public BigDecimal getPrincipalWriteoffAmt() {
		return this.principalWriteoffAmt;
	}

	public void setPrincipalWriteoffAmt(BigDecimal principalWriteoffAmt) {
		this.principalWriteoffAmt = principalWriteoffAmt;
	}

	public BigDecimal getRentalWriteoffAmt() {
		return this.rentalWriteoffAmt;
	}

	public void setRentalWriteoffAmt(BigDecimal rentalWriteoffAmt) {
		this.rentalWriteoffAmt = rentalWriteoffAmt;
	}

	public String getPaymentFrequencyCde() {
		return this.paymentFrequencyCde;
	}

	public void setPaymentFrequencyCde(String paymentFrequencyCde) {
		this.paymentFrequencyCde = paymentFrequencyCde;
	}

	public Date getRepossessletterReplyDte() {
		return this.repossessletterReplyDte;
	}

	public void setRepossessletterReplyDte(Date repossessletterReplyDte) {
		this.repossessletterReplyDte = repossessletterReplyDte;
	}

	public Date getMaturityletterReplyDte() {
		return this.maturityletterReplyDte;
	}

	public void setMaturityletterReplyDte(Date maturityletterReplyDte) {
		this.maturityletterReplyDte = maturityletterReplyDte;
	}

	public BigDecimal getWriteoffSettleAmt() {
		return this.writeoffSettleAmt;
	}

	public void setWriteoffSettleAmt(BigDecimal writeoffSettleAmt) {
		this.writeoffSettleAmt = writeoffSettleAmt;
	}

	public Date getContractOverdueDte() {
		return this.contractOverdueDte;
	}

	public void setContractOverdueDte(Date contractOverdueDte) {
		this.contractOverdueDte = contractOverdueDte;
	}

	public Date getContractDefaultDte() {
		return this.contractDefaultDte;
	}

	public void setContractDefaultDte(Date contractDefaultDte) {
		this.contractDefaultDte = contractDefaultDte;
	}

	public Date getContractRemarketingDte() {
		return this.contractRemarketingDte;
	}

	public void setContractRemarketingDte(Date contractRemarketingDte) {
		this.contractRemarketingDte = contractRemarketingDte;
	}

	public String getSendRemindersInd() {
		return this.sendRemindersInd;
	}

	public void setSendRemindersInd(String sendRemindersInd) {
		this.sendRemindersInd = sendRemindersInd;
	}

	public Date getLastOverduereminderDte() {
		return this.lastOverduereminderDte;
	}

	public void setLastOverduereminderDte(Date lastOverduereminderDte) {
		this.lastOverduereminderDte = lastOverduereminderDte;
	}

	public Date getLastDefaultreminderDte() {
		return this.lastDefaultreminderDte;
	}

	public void setLastDefaultreminderDte(Date lastDefaultreminderDte) {
		this.lastDefaultreminderDte = lastDefaultreminderDte;
	}

	public String getCreditRatingCde() {
		return this.creditRatingCde;
	}

	public void setCreditRatingCde(String creditRatingCde) {
		this.creditRatingCde = creditRatingCde;
	}

	public String getOverMillionInd() {
		return this.overMillionInd;
	}

	public void setOverMillionInd(String overMillionInd) {
		this.overMillionInd = overMillionInd;
	}

	public String getClawbackRecoveredInd() {
		return this.clawbackRecoveredInd;
	}

	public void setClawbackRecoveredInd(String clawbackRecoveredInd) {
		this.clawbackRecoveredInd = clawbackRecoveredInd;
	}

	public String getRefundPaymentmodeCde() {
		return this.refundPaymentmodeCde;
	}

	public void setRefundPaymentmodeCde(String refundPaymentmodeCde) {
		this.refundPaymentmodeCde = refundPaymentmodeCde;
	}

	public BigDecimal getRepossessionRegisterAmt() {
		return this.repossessionRegisterAmt;
	}

	public void setRepossessionRegisterAmt(BigDecimal repossessionRegisterAmt) {
		this.repossessionRegisterAmt = repossessionRegisterAmt;
	}

	public BigDecimal getAssetSaleAmt() {
		return this.assetSaleAmt;
	}

	public void setAssetSaleAmt(BigDecimal assetSaleAmt) {
		this.assetSaleAmt = assetSaleAmt;
	}

	public Date getRedemptionExpiryDte() {
		return this.redemptionExpiryDte;
	}

	public void setRedemptionExpiryDte(Date redemptionExpiryDte) {
		this.redemptionExpiryDte = redemptionExpiryDte;
	}

	public Integer getBpAccountSeq() {
		return this.bpAccountSeq;
	}

	public void setBpAccountSeq(Integer bpAccountSeq) {
		this.bpAccountSeq = bpAccountSeq;
	}

	public BigDecimal getCtrTotalRefundAmt() {
		return this.ctrTotalRefundAmt;
	}

	public void setCtrTotalRefundAmt(BigDecimal ctrTotalRefundAmt) {
		this.ctrTotalRefundAmt = ctrTotalRefundAmt;
	}

	public BigDecimal getEtNetpresentAmt() {
		return this.etNetpresentAmt;
	}

	public void setEtNetpresentAmt(BigDecimal etNetpresentAmt) {
		this.etNetpresentAmt = etNetpresentAmt;
	}

	public String getWholesaleContraInd() {
		return this.wholesaleContraInd;
	}

	public void setWholesaleContraInd(String wholesaleContraInd) {
		this.wholesaleContraInd = wholesaleContraInd;
	}

	public String getPayeeNme() {
		return this.payeeNme;
	}

	public void setPayeeNme(String payeeNme) {
		this.payeeNme = payeeNme;
	}

	public String getPayeeAccountNbr() {
		return this.payeeAccountNbr;
	}

	public void setPayeeAccountNbr(String payeeAccountNbr) {
		this.payeeAccountNbr = payeeAccountNbr;
	}

	public BigDecimal getAccruedGstAmt() {
		return this.accruedGstAmt;
	}

	public void setAccruedGstAmt(BigDecimal accruedGstAmt) {
		this.accruedGstAmt = accruedGstAmt;
	}

	public BigDecimal getGstAdjustmentAmt() {
		return this.gstAdjustmentAmt;
	}

	public void setGstAdjustmentAmt(BigDecimal gstAdjustmentAmt) {
		this.gstAdjustmentAmt = gstAdjustmentAmt;
	}

	public BigDecimal getAccruedGstsettlementAmt() {
		return this.accruedGstsettlementAmt;
	}

	public void setAccruedGstsettlementAmt(BigDecimal accruedGstsettlementAmt) {
		this.accruedGstsettlementAmt = accruedGstsettlementAmt;
	}

	public String getInternalContractNbr() {
		return this.internalContractNbr;
	}

	public void setInternalContractNbr(String internalContractNbr) {
		this.internalContractNbr = internalContractNbr;
	}

	public String getRefinanceDealInd() {
		return this.refinanceDealInd;
	}

	public void setRefinanceDealInd(String refinanceDealInd) {
		this.refinanceDealInd = refinanceDealInd;
	}

	public BigDecimal getWriteoffGstsettleAmt() {
		return this.writeoffGstsettleAmt;
	}

	public void setWriteoffGstsettleAmt(BigDecimal writeoffGstsettleAmt) {
		this.writeoffGstsettleAmt = writeoffGstsettleAmt;
	}

	public BigDecimal getShortfallSettleAmt() {
		return this.shortfallSettleAmt;
	}

	public void setShortfallSettleAmt(BigDecimal shortfallSettleAmt) {
		this.shortfallSettleAmt = shortfallSettleAmt;
	}

	public BigDecimal getPayoutIncomeAmt() {
		return this.payoutIncomeAmt;
	}

	public void setPayoutIncomeAmt(BigDecimal payoutIncomeAmt) {
		this.payoutIncomeAmt = payoutIncomeAmt;
	}

	public BigDecimal getDealerIncomeAmt() {
		return this.dealerIncomeAmt;
	}

	public void setDealerIncomeAmt(BigDecimal dealerIncomeAmt) {
		this.dealerIncomeAmt = dealerIncomeAmt;
	}

	public BigDecimal getTaxSubsidyAmt() {
		return this.taxSubsidyAmt;
	}

	public void setTaxSubsidyAmt(BigDecimal taxSubsidyAmt) {
		this.taxSubsidyAmt = taxSubsidyAmt;
	}

	public String getAgreementTyp() {
		return this.agreementTyp;
	}

	public void setAgreementTyp(String agreementTyp) {
		this.agreementTyp = agreementTyp;
	}

	public String getCreatedBy() {
		return this.createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}

	public Date getCreationDte() {
		return this.creationDte;
	}

	public void setCreationDte(Date creationDte) {
		this.creationDte = creationDte;
	}

	public String getGenerateCouponInd() {
		return this.generateCouponInd;
	}

	public void setGenerateCouponInd(String generateCouponInd) {
		this.generateCouponInd = generateCouponInd;
	}

	public String getGenerateBpayInd() {
		return this.generateBpayInd;
	}

	public void setGenerateBpayInd(String generateBpayInd) {
		this.generateBpayInd = generateBpayInd;
	}

	public String getNewCustomerInd() {
		return this.newCustomerInd;
	}

	public void setNewCustomerInd(String newCustomerInd) {
		this.newCustomerInd = newCustomerInd;
	}

	public String getChequeNbr() {
		return this.chequeNbr;
	}

	public void setChequeNbr(String chequeNbr) {
		this.chequeNbr = chequeNbr;
	}

	public String getCompanyCode() {
		return this.companyCode;
	}

	public void setCompanyCode(String companyCode) {
		this.companyCode = companyCode;
	}

	public Long getBpRefundId() {
		return this.bpRefundId;
	}

	public void setBpRefundId(Long bpRefundId) {
		this.bpRefundId = bpRefundId;
	}

	public String getRefundRoleCde() {
		return this.refundRoleCde;
	}

	public void setRefundRoleCde(String refundRoleCde) {
		this.refundRoleCde = refundRoleCde;
	}

	public String getProposalInd() {
		return this.proposalInd;
	}

	public void setProposalInd(String proposalInd) {
		this.proposalInd = proposalInd;
	}

	public BigDecimal getSuspenseSubsidyreversalAmt() {
		return this.suspenseSubsidyreversalAmt;
	}

	public void setSuspenseSubsidyreversalAmt(BigDecimal suspenseSubsidyreversalAmt) {
		this.suspenseSubsidyreversalAmt = suspenseSubsidyreversalAmt;
	}

	public BigDecimal getSubsidySuspenseAmt() {
		return this.subsidySuspenseAmt;
	}

	public void setSubsidySuspenseAmt(BigDecimal subsidySuspenseAmt) {
		this.subsidySuspenseAmt = subsidySuspenseAmt;
	}

	public String getSubsidySuspenseInd() {
		return this.subsidySuspenseInd;
	}

	public void setSubsidySuspenseInd(String subsidySuspenseInd) {
		this.subsidySuspenseInd = subsidySuspenseInd;
	}

	public BigDecimal getSuspenseIncomereversalAmt() {
		return this.suspenseIncomereversalAmt;
	}

	public void setSuspenseIncomereversalAmt(BigDecimal suspenseIncomereversalAmt) {
		this.suspenseIncomereversalAmt = suspenseIncomereversalAmt;
	}

	public BigDecimal getShortfallNetAmt() {
		return this.shortfallNetAmt;
	}

	public void setShortfallNetAmt(BigDecimal shortfallNetAmt) {
		this.shortfallNetAmt = shortfallNetAmt;
	}

	public Integer getRentalSuspenseMm() {
		return this.rentalSuspenseMm;
	}

	public void setRentalSuspenseMm(Integer rentalSuspenseMm) {
		this.rentalSuspenseMm = rentalSuspenseMm;
	}

	public BigDecimal getVatSuspenseAmt() {
		return this.vatSuspenseAmt;
	}

	public void setVatSuspenseAmt(BigDecimal vatSuspenseAmt) {
		this.vatSuspenseAmt = vatSuspenseAmt;
	}

	public BigDecimal getSuspenseVatreversalAmt() {
		return this.suspenseVatreversalAmt;
	}

	public void setSuspenseVatreversalAmt(BigDecimal suspenseVatreversalAmt) {
		this.suspenseVatreversalAmt = suspenseVatreversalAmt;
	}

	public String getNettingOffInd() {
		return this.nettingOffInd;
	}

	public void setNettingOffInd(String nettingOffInd) {
		this.nettingOffInd = nettingOffInd;
	}

	public Date getContractEstablishmentDte() {
		return this.contractEstablishmentDte;
	}

	public void setContractEstablishmentDte(Date contractEstablishmentDte) {
		this.contractEstablishmentDte = contractEstablishmentDte;
	}

	public Date getContractSignDte() {
		return this.contractSignDte;
	}

	public void setContractSignDte(Date contractSignDte) {
		this.contractSignDte = contractSignDte;
	}

	public Date getConfirmationLetterDte() {
		return this.confirmationLetterDte;
	}

	public void setConfirmationLetterDte(Date confirmationLetterDte) {
		this.confirmationLetterDte = confirmationLetterDte;
	}

	public String getLrGuranteeInd() {
		return this.lrGuranteeInd;
	}

	public void setLrGuranteeInd(String lrGuranteeInd) {
		this.lrGuranteeInd = lrGuranteeInd;
	}

	public String getLrCompletedInd() {
		return this.lrCompletedInd;
	}

	public void setLrCompletedInd(String lrCompletedInd) {
		this.lrCompletedInd = lrCompletedInd;
	}

	public String getInsuranceClaimInd() {
		return this.insuranceClaimInd;
	}

	public void setInsuranceClaimInd(String insuranceClaimInd) {
		this.insuranceClaimInd = insuranceClaimInd;
	}

	public String getNormalDdpickInd() {
		return this.normalDdpickInd;
	}

	public void setNormalDdpickInd(String normalDdpickInd) {
		this.normalDdpickInd = normalDdpickInd;
	}

	public String getSpSapInd() {
		return this.spSapInd;
	}

	public void setSpSapInd(String spSapInd) {
		this.spSapInd = spSapInd;
	}

	public BigDecimal getSpecificProvisionOldAmt() {
		return this.specificProvisionOldAmt;
	}

	public void setSpecificProvisionOldAmt(BigDecimal specificProvisionOldAmt) {
		this.specificProvisionOldAmt = specificProvisionOldAmt;
	}

	public BigDecimal getGeneralProvisionOldAmt() {
		return this.generalProvisionOldAmt;
	}

	public void setGeneralProvisionOldAmt(BigDecimal generalProvisionOldAmt) {
		this.generalProvisionOldAmt = generalProvisionOldAmt;
	}

	public BigDecimal getOverdueSuspenseAmt() {
		return this.overdueSuspenseAmt;
	}

	public void setOverdueSuspenseAmt(BigDecimal overdueSuspenseAmt) {
		this.overdueSuspenseAmt = overdueSuspenseAmt;
	}

	public BigDecimal getSuspenseOverduereversalAmt() {
		return this.suspenseOverduereversalAmt;
	}

	public void setSuspenseOverduereversalAmt(BigDecimal suspenseOverduereversalAmt) {
		this.suspenseOverduereversalAmt = suspenseOverduereversalAmt;
	}

	public Long getSequenceNbr() {
		return this.sequenceNbr;
	}

	public void setSequenceNbr(Long sequenceNbr) {
		this.sequenceNbr = sequenceNbr;
	}

	public Integer getSuspenseDd() {
		return this.suspenseDd;
	}

	public void setSuspenseDd(Integer suspenseDd) {
		this.suspenseDd = suspenseDd;
	}

	public Integer getHighOverdueDd() {
		return this.highOverdueDd;
	}

	public void setHighOverdueDd(Integer highOverdueDd) {
		this.highOverdueDd = highOverdueDd;
	}

	public String getIsPletterGenerted() {
		return this.isPletterGenerted;
	}

	public void setIsPletterGenerted(String isPletterGenerted) {
		this.isPletterGenerted = isPletterGenerted;
	}

	public Integer getLnclsOverdueDd() {
		return this.lnclsOverdueDd;
	}

	public void setLnclsOverdueDd(Integer lnclsOverdueDd) {
		this.lnclsOverdueDd = lnclsOverdueDd;
	}

	public Date getConstructionCompDte() {
		return this.constructionCompDte;
	}

	public void setConstructionCompDte(Date constructionCompDte) {
		this.constructionCompDte = constructionCompDte;
	}

	public String getAreaTypeCde() {
		return this.areaTypeCde;
	}

	public void setAreaTypeCde(String areaTypeCde) {
		this.areaTypeCde = areaTypeCde;
	}

	public String getPaymentTranch() {
		return this.paymentTranch;
	}

	public void setPaymentTranch(String paymentTranch) {
		this.paymentTranch = paymentTranch;
	}

	public Date getPaymentBaseDte() {
		return this.paymentBaseDte;
	}

	public void setPaymentBaseDte(Date paymentBaseDte) {
		this.paymentBaseDte = paymentBaseDte;
	}

	public String getLnclsMde() {
		return this.lnclsMde;
	}

	public void setLnclsMde(String lnclsMde) {
		this.lnclsMde = lnclsMde;
	}

	public String getLnclsReasonCde() {
		return this.lnclsReasonCde;
	}

	public void setLnclsReasonCde(String lnclsReasonCde) {
		this.lnclsReasonCde = lnclsReasonCde;
	}

	public Long getFcContractId() {
		return this.fcContractId;
	}

	public void setFcContractId(Long fcContractId) {
		this.fcContractId = fcContractId;
	}

	public String getFcProposalNbr() {
		return this.fcProposalNbr;
	}

	public void setFcProposalNbr(String fcProposalNbr) {
		this.fcProposalNbr = fcProposalNbr;
	}

	public String getFcContractNbr() {
		return this.fcContractNbr;
	}

	public void setFcContractNbr(String fcContractNbr) {
		this.fcContractNbr = fcContractNbr;
	}

	public String getRentalMonthendInd() {
		return this.rentalMonthendInd;
	}

	public void setRentalMonthendInd(String rentalMonthendInd) {
		this.rentalMonthendInd = rentalMonthendInd;
	}

	public Long getAdvCompanyId() {
		return this.advCompanyId;
	}

	public void setAdvCompanyId(Long advCompanyId) {
		this.advCompanyId = advCompanyId;
	}

	public String getGuaranteeMethodCde() {
		return this.guaranteeMethodCde;
	}

	public void setGuaranteeMethodCde(String guaranteeMethodCde) {
		this.guaranteeMethodCde = guaranteeMethodCde;
	}

//	public String getAbsMark() {
//		return this.absMark;
//	}
//
//	public void setAbsMark(String absMark) {
//		this.absMark = absMark;
//	}
//
//	public Date getAbsMarkDate() {
//		return this.absMarkDate;
//	}
//
//	public void setAbsMarkDate(Date absMarkDate) {
//		this.absMarkDate = absMarkDate;
//	}


	public String getJntInd() {
		return jntInd;
	}

	public void setJntInd(String jntInd) {
		this.jntInd = jntInd;
	}

	public Long getJntFncrBpId() {
		return jntFncrBpId;
	}

	public void setJntFncrBpId(Long jntFncrBpId) {
		this.jntFncrBpId = jntFncrBpId;
	}
}