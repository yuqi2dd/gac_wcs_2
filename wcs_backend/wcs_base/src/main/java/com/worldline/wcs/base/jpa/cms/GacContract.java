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
@Table(name = "CONTRACT")
public class GacContract {

    @Id
    @Column(name = "CONTRACT_ID")
    private Long contractId;

    @Column(name = "STATE_CDE", length = 5)
    private String stateCde;

    @Column(name = "REQUEST_TYPE_CDE", length = 5)
    private String requestTypeCde;

    @Column(name = "REQUEST_STATUS_CDE", length = 5)
    private String requestStatusCde;

    @Column(name = "CITY_CDE", length = 5)
    private String cityCde;

    @Column(name = "LOAN_GRADE_CDE", length = 5)
    private String loanGradeCde;

    @Column(name = "LEASE_AGREEMENT_ID")
    private Long leaseAgreementId;

    @Column(name = "RENTAL_AGREEMENT_ID")
    private Long rentalAgreementId;

    @Column(name = "PAYMENT_MODE_CDE", length = 5)
    private String paymentModeCde;

    @Column(name = "EXTERNAL_CONTRACT_NBR", length = 20)
    private String externalContractNbr;

    @Column(name = "CONTRACT_TRM")
    private Integer contractTrm;

    @Column(name = "CONTRACT_MINIMUM_TRM")
    private Integer contractMinimumTrm;

    @Column(name = "ACT_IND", length = 1)
    private String actInd;

    @Temporal(TemporalType.DATE)
    @Column(name = "CONTRACT_START_DTE")
    private Date contractStartDte;

    @Temporal(TemporalType.DATE)
    @Column(name = "CONTRACT_END_DTE")
    private Date contractEndDte;

    @Temporal(TemporalType.DATE)
    @Column(name = "CONTRACT_ACTIVATION_DTE")
    private Date contractActivationDte;

    @Temporal(TemporalType.DATE)
    @Column(name = "CONTRACT_CREATION_DTE")
    private Date contractCreationDte;

    @Column(name = "PROPOSAL_NBR", length = 20)
    private String proposalNbr;

    @Temporal(TemporalType.DATE)
    @Column(name = "PROPOSAL_CREATION_DTE")
    private Date proposalCreationDte;

    @Temporal(TemporalType.DATE)
    @Column(name = "PROPOSAL_END_DTE")
    private Date proposalEndDte;

    @Column(name = "PROPOSAL_AMT", precision = 18, scale = 5)
    private BigDecimal proposalAmt;

    @Temporal(TemporalType.DATE)
    @Column(name = "SETTLEMENT_START_DTE")
    private Date settlementStartDte;

    @Temporal(TemporalType.DATE)
    @Column(name = "SETTLEMENT_END_DTE")
    private Date settlementEndDte;

    @Column(name = "COLLATERAL_SECURITY_IND", length = 1)
    private String collateralSecurityInd;

    @Column(name = "OVERDUE_INTEREST_IND", length = 1)
    private String overdueInterestInd;

    @Column(name = "INVOICE_IND", length = 1)
    private String invoiceInd;

    @Column(name = "PAYMENT_DD")
    private Integer paymentDd;

    @Temporal(TemporalType.DATE)
    @Column(name = "BOS_EXPIRY_DTE")
    private Date bosExpiryDte;

    @Temporal(TemporalType.DATE)
    @Column(name = "EXECUTION_DTE")
    private Date executionDte;

    @Column(name = "INSERTED_BY", length = 20)
    private String insertedBy;

    @Column(name = "GENERAL_PROVISION_RTE", precision = 7, scale = 4)
    private BigDecimal generalProvisionRte;

    @Column(name = "GENERAL_PROVISION_AMT", precision = 18, scale = 5)
    private BigDecimal generalProvisionAmt;

    @Temporal(TemporalType.DATE)
    @Column(name = "GENERAL_PROVISION_DTE")
    private Date generalProvisionDte;

    @Column(name = "SP_VALUE_AMT", precision = 18, scale = 5)
    private BigDecimal spValueAmt;

    @Column(name = "SPECIFIC_PROVISION_RTE", precision = 7, scale = 4)
    private BigDecimal specificProvisionRte;

    @Column(name = "SPECIFIC_PROVISION_AMT", precision = 18, scale = 5)
    private BigDecimal specificProvisionAmt;

    @Temporal(TemporalType.DATE)
    @Column(name = "SPECIFIC_PROVISION_DTE")
    private Date specificProvisionDte;

    @Column(name = "SUBSIDY_TRM")
    private Integer subsidyTrm;

    @Column(name = "SP_REVERSAL_AMT", precision = 18, scale = 5)
    private BigDecimal spReversalAmt;

    @Column(name = "SUBSIDY_AMT", precision = 18, scale = 5)
    private BigDecimal subsidyAmt;

    @Column(name = "OLD_REQUESTSTATUS_CDE", length = 5)
    private String oldRequeststatusCde;

    @Column(name = "OLD_REQUESTTYPE_CDE", length = 5)
    private String oldRequesttypeCde;

    @Temporal(TemporalType.DATE)
    @Column(name = "OLD_EXECUTION_DTE")
    private Date oldExecutionDte;

    @Column(name = "NUMBEROF_MODIFICATION_MSR")
    private Integer numberofModificationMsr;

    @Temporal(TemporalType.DATE)
    @Column(name = "NEXT_RENTALDUE_DTE")
    private Date nextRentaldueDte;

    @Column(name = "OVERDUE_DD")
    private Integer overdueDd;

    @Column(name = "LIVE_STS", length = 1)
    private String liveSts;

    @Column(name = "COSTOF_FUND_RTE", precision = 7, scale = 4)
    private BigDecimal costofFundRte;

    @Column(name = "INSTALLMENT_AMT", precision = 18, scale = 5)
    private BigDecimal installmentAmt;

    @Temporal(TemporalType.DATE)
    @Column(name = "CONTRACT_MATURITY_DTE")
    private Date contractMaturityDte;

    @Column(name = "SHORTFALL_AMT", precision = 18, scale = 5)
    private BigDecimal shortfallAmt;

    @Column(name = "WRITEOFF_AMT", precision = 18, scale = 5)
    private BigDecimal writeoffAmt;

    @Temporal(TemporalType.DATE)
    @Column(name = "CONTRACT_CLOSING_DTE")
    private Date contractClosingDte;

    @Column(name = "CONTRACT_TYP", length = 1)
    private String contractTyp;

    @Column(name = "REFUND_AMT", precision = 18, scale = 5)
    private BigDecimal refundAmt;

    @Column(name = "FIRSTRENTAL_DEDUCTION_AMT", precision = 18, scale = 5)
    private BigDecimal firstrentalDeductionAmt;

    @Column(name = "CHARGE_DEDUCTION_AMT", precision = 18, scale = 5)
    private BigDecimal chargeDeductionAmt;

    @Column(name = "REFUND_STS", length = 1)
    private String refundSts;

    @Column(name = "INCOME_SUSPENSE_IND", length = 1)
    private String incomeSuspenseInd;

    @Temporal(TemporalType.DATE)
    @Column(name = "INCOME_SUSPENSE_DTE")
    private Date incomeSuspenseDte;

    @Column(name = "INCOME_SUSPENSE_AMT", precision = 18, scale = 5)
    private BigDecimal incomeSuspenseAmt;

    @Column(name = "FIRSTRENTAL_DEDUCTION_IND", length = 1)
    private String firstrentalDeductionInd;

    @Column(name = "CHARGE_DEDUCTION_IND", length = 1)
    private String chargeDeductionInd;

    @Column(name = "ASSET_MARKSTATUS_CDE", length = 5)
    private String assetMarkstatusCde;

    @Column(name = "REMINDER_TYPE_CDE", length = 5)
    private String reminderTypeCde;

    @Temporal(TemporalType.DATE)
    @Column(name = "REMINDER_DTE")
    private Date reminderDte;

    @Column(name = "CLOSING_IND", length = 1)
    private String closingInd;

    @Column(name = "TOTAL_SUBSIDY_AMT", precision = 18, scale = 5)
    private BigDecimal totalSubsidyAmt;

    @Column(name = "LEASE_AGREEMENT_IND", length = 1)
    private String leaseAgreementInd;

    @Column(name = "RENTAL_AGREEMENT_IND", length = 1)
    private String rentalAgreementInd;

    @Column(name = "PRIVATE_SALE_IND", length = 1)
    private String privateSaleInd;

    @Column(name = "TOTAL_INSTALLMENT_NBR", length = 50)
    private String totalInstallmentNbr;

    @Column(name = "LEGAL_REFERENCE_NBR", length = 50)
    private String legalReferenceNbr;

    @Column(name = "BPAY_NBR", length = 20)
    private String bpayNbr;

    @Temporal(TemporalType.DATE)
    @Column(name = "CONTRACT_AGREEMENT_DTE")
    private Date contractAgreementDte;

    @Column(name = "HISTORY_IND", length = 1)
    private String historyInd;

    @Column(name = "OPENING_BALANCE_AMT", precision = 18, scale = 5)
    private BigDecimal openingBalanceAmt;

    @Temporal(TemporalType.DATE)
    @Column(name = "OPENING_BALANCE_DTE")
    private Date openingBalanceDte;

    @Column(name = "ET_QUOTATION_ID")
    private Long etQuotationId;

    @Column(name = "PAYABLE_STS", length = 1)
    private String payableSts;

    @Column(name = "INCOME_AMT", precision = 18, scale = 5)
    private BigDecimal incomeAmt;

    @Column(name = "NET_REFUND_AMT", precision = 18, scale = 5)
    private BigDecimal netRefundAmt;

    @Column(name = "OLD_SUSPENSE_AMT", precision = 18, scale = 5)
    private BigDecimal oldSuspenseAmt;

    @Column(name = "SUSPENSE_MONTHEFFECT_AMT", precision = 18, scale = 5)
    private BigDecimal suspenseMontheffectAmt;

    @Column(name = "SUSPENSE_REVERSAL_AMT", precision = 18, scale = 5)
    private BigDecimal suspenseReversalAmt;

    @Temporal(TemporalType.DATE)
    @Column(name = "SECURITIZATION_DTE")
    private Date securitizationDte;

    @Column(name = "SECURITIZATION_IND", length = 1)
    private String securitizationInd;

    @Temporal(TemporalType.DATE)
    @Column(name = "MONITORING_DTE")
    private Date monitoringDte;

    @Column(name = "MONITORING_IND", length = 1)
    private String monitoringInd;

    @Temporal(TemporalType.DATE)
    @Column(name = "FIMIS_REVIEW_DTE")
    private Date fimisReviewDte;

    @Column(name = "VIR_UNEARNED_AMT", precision = 18, scale = 5)
    private BigDecimal virUnearnedAmt;

    @Column(name = "VARIABLE_POS_AMT", precision = 18, scale = 5)
    private BigDecimal variablePosAmt;

    @Column(name = "SUSPENSE_RENTAL_MSR")
    private Integer suspenseRentalMsr;

    @Column(name = "DEALER_REFUND_AMT", precision = 18, scale = 5)
    private BigDecimal dealerRefundAmt;

    @Column(name = "VARIPLUS_ADJUSTMENT_AMT", precision = 18, scale = 5)
    private BigDecimal variplusAdjustmentAmt;

    @Column(name = "SECONDARY_PAYMODE_IND", length = 1)
    private String secondaryPaymodeInd;

    @Column(name = "MULTIPLE_ASSET_IND", length = 1)
    private String multipleAssetInd;

    @Column(name = "EXTERNAL_REFINANCE_IND", length = 1)
    private String externalRefinanceInd;

    @Column(name = "SECONDARY_PAYMENT_MODE_CDE", length = 5)
    private String secondaryPaymentModeCde;

    @Column(name = "ET_FORMULA_TYP", length = 3)
    private String etFormulaTyp;

    @Column(name = "BUYBACK_IND", length = 1)
    private String buybackInd;

    @Column(name = "GSTCLAIM_SHORTFALL_AMT", precision = 18, scale = 5)
    private BigDecimal gstclaimShortfallAmt;

    @Column(name = "BROKER_IND", length = 1)
    private String brokerInd;

    @Column(name = "SUBSIDY_CALC_MTD", length = 1)
    private String subsidyCalcMtd;

    @Column(name = "SUBSIDY_RTE", precision = 7, scale = 4)
    private BigDecimal subsidyRte;

    @Column(name = "SUBSIDIZED_IRR_RTE", precision = 7, scale = 4)
    private BigDecimal subsidizedIrrRte;

    @Column(name = "PROPOSAL_RECOMMENDED_BY", length = 20)
    private String proposalRecommendedBy;

    @Column(name = "PROPOSAL_APPROVED_BY", length = 20)
    private String proposalApprovedBy;

    @Column(name = "POINT_SCORE_STS", length = 1)
    private String pointScoreSts;

    @Column(name = "WEEK_DAY")
    private Long weekDay;

    @Column(name = "PRINCIPAL_WRITEOFF_AMT", precision = 18, scale = 5)
    private BigDecimal principalWriteoffAmt;

    @Column(name = "RENTAL_WRITEOFF_AMT", precision = 18, scale = 5)
    private BigDecimal rentalWriteoffAmt;

    @Column(name = "PAYMENT_FREQUENCY_CDE", length = 5)
    private String paymentFrequencyCde;

    @Temporal(TemporalType.DATE)
    @Column(name = "REPOSSESSLETTER_REPLY_DTE")
    private Date repossessletterReplyDte;

    @Temporal(TemporalType.DATE)
    @Column(name = "MATURITYLETTER_REPLY_DTE")
    private Date maturityletterReplyDte;

    @Column(name = "WRITEOFF_SETTLE_AMT", precision = 18, scale = 5)
    private BigDecimal writeoffSettleAmt;

    @Temporal(TemporalType.DATE)
    @Column(name = "CONTRACT_OVERDUE_DTE")
    private Date contractOverdueDte;

    @Temporal(TemporalType.DATE)
    @Column(name = "CONTRACT_DEFAULT_DTE")
    private Date contractDefaultDte;

    @Temporal(TemporalType.DATE)
    @Column(name = "CONTRACT_REMARKETING_DTE")
    private Date contractRemarketingDte;

    @Column(name = "SEND_REMINDERS_IND", length = 1)
    private String sendRemindersInd;

    @Temporal(TemporalType.DATE)
    @Column(name = "LAST_OVERDUEREMINDER_DTE")
    private Date lastOverduereminderDte;

    @Temporal(TemporalType.DATE)
    @Column(name = "LAST_DEFAULTREMINDER_DTE")
    private Date lastDefaultreminderDte;

    @Column(name = "CREDIT_RATING_CDE", length = 5)
    private String creditRatingCde;

    @Column(name = "OVER_MILLION_IND", length = 1)
    private String overMillionInd;

    @Column(name = "CLAWBACK_RECOVERED_IND", length = 1)
    private String clawbackRecoveredInd;

    @Column(name = "REFUND_PAYMENTMODE_CDE", length = 5)
    private String refundPaymentmodeCde;

    @Column(name = "REPOSSESSION_REGISTER_AMT", precision = 18, scale = 5)
    private BigDecimal repossessionRegisterAmt;

    @Column(name = "ASSET_SALE_AMT", precision = 18, scale = 5)
    private BigDecimal assetSaleAmt;

    @Temporal(TemporalType.DATE)
    @Column(name = "REDEMPTION_EXPIRY_DTE")
    private Date redemptionExpiryDte;

    @Column(name = "BP_ACCOUNT_SEQ")
    private Integer bpAccountSeq;

    @Column(name = "CTR_TOTAL_REFUND_AMT", precision = 18, scale = 5)
    private BigDecimal ctrTotalRefundAmt;

    @Column(name = "ET_NETPRESENT_AMT", precision = 18, scale = 5)
    private BigDecimal etNetpresentAmt;

    @Column(name = "WHOLESALE_CONTRA_IND", length = 1)
    private String wholesaleContraInd;

    @Column(name = "PAYEE_NME")
    private String payeeNme;

    @Column(name = "PAYEE_ACCOUNT_NBR", length = 50)
    private String payeeAccountNbr;

    @Column(name = "ACCRUED_GST_AMT", precision = 18, scale = 5)
    private BigDecimal accruedGstAmt;

    @Column(name = "GST_ADJUSTMENT_AMT", precision = 18, scale = 5)
    private BigDecimal gstAdjustmentAmt;

    @Column(name = "ACCRUED_GSTSETTLEMENT_AMT", precision = 18, scale = 5)
    private BigDecimal accruedGstsettlementAmt;

    @Column(name = "INTERNAL_CONTRACT_NBR", length = 20)
    private String internalContractNbr;

    @Column(name = "REFINANCE_DEAL_IND", length = 1)
    private String refinanceDealInd;

    @Column(name = "WRITEOFF_GSTSETTLE_AMT", precision = 18, scale = 5)
    private BigDecimal writeoffGstsettleAmt;

    @Column(name = "SHORTFALL_SETTLE_AMT", precision = 18, scale = 5)
    private BigDecimal shortfallSettleAmt;

    @Column(name = "PAYOUT_INCOME_AMT", precision = 18, scale = 5)
    private BigDecimal payoutIncomeAmt;

    @Column(name = "DEALER_INCOME_AMT", precision = 18, scale = 5)
    private BigDecimal dealerIncomeAmt;

    @Column(name = "TAX_SUBSIDY_AMT", precision = 18, scale = 5)
    private BigDecimal taxSubsidyAmt;

    @Column(name = "AGREEMENT_TYP", length = 1)
    private String agreementTyp;

    @Column(name = "CREATED_BY", length = 20)
    private String createdBy;

    @Temporal(TemporalType.DATE)
    @Column(name = "CREATION_DTE")
    private Date creationDte;

    @Column(name = "GENERATE_COUPON_IND", length = 1)
    private String generateCouponInd;

    @Column(name = "GENERATE_BPAY_IND", length = 1)
    private String generateBpayInd;

    @Column(name = "NEW_CUSTOMER_IND", length = 1)
    private String newCustomerInd;

    @Column(name = "CHEQUE_NBR", length = 50)
    private String chequeNbr;

    @Column(name = "COMPANY_CODE", length = 2)
    private String companyCode;

    @Column(name = "BP_REFUND_ID")
    private Long bpRefundId;

    @Column(name = "REFUND_ROLE_CDE", length = 5)
    private String refundRoleCde;

    @Column(name = "PROPOSAL_IND", length = 1)
    private String proposalInd;

    @Column(name = "SUSPENSE_SUBSIDYREVERSAL_AMT", precision = 18, scale = 5)
    private BigDecimal suspenseSubsidyreversalAmt;

    @Column(name = "SUBSIDY_SUSPENSE_AMT", precision = 18, scale = 5)
    private BigDecimal subsidySuspenseAmt;

    @Column(name = "SUBSIDY_SUSPENSE_IND", length = 1)
    private String subsidySuspenseInd;

    @Column(name = "SUSPENSE_INCOMEREVERSAL_AMT", precision = 18, scale = 5)
    private BigDecimal suspenseIncomereversalAmt;

    @Column(name = "SHORTFALL_NET_AMT", precision = 18, scale = 5)
    private BigDecimal shortfallNetAmt;

    @Column(name = "RENTAL_SUSPENSE_MM")
    private Integer rentalSuspenseMm;

    @Column(name = "VAT_SUSPENSE_AMT", precision = 18, scale = 5)
    private BigDecimal vatSuspenseAmt;

    @Column(name = "SUSPENSE_VATREVERSAL_AMT", precision = 18, scale = 5)
    private BigDecimal suspenseVatreversalAmt;

    @Column(name = "NETTING_OFF_IND", nullable = false, length = 1)
    private String nettingOffInd;

    @Temporal(TemporalType.DATE)
    @Column(name = "CONTRACT_ESTABLISHMENT_DTE")
    private Date contractEstablishmentDte;

    @Temporal(TemporalType.DATE)
    @Column(name = "CONTRACT_SIGN_DTE")
    private Date contractSignDte;

    @Temporal(TemporalType.DATE)
    @Column(name = "CONFIRMATION_LETTER_DTE")
    private Date confirmationLetterDte;

    @Column(name = "LR_GURANTEE_IND", length = 1)
    private String lrGuranteeInd;

    @Column(name = "LR_COMPLETED_IND", length = 1)
    private String lrCompletedInd;

    @Column(name = "INSURANCE_CLAIM_IND", length = 1)
    private String insuranceClaimInd;

    @Column(name = "NORMAL_DDPICK_IND", length = 1)
    private String normalDdpickInd;

    @Column(name = "SP_SAP_IND", length = 1)
    private String spSapInd;

    @Column(name = "SPECIFIC_PROVISION_OLD_AMT", precision = 18, scale = 5)
    private BigDecimal specificProvisionOldAmt;

    @Column(name = "GENERAL_PROVISION_OLD_AMT", precision = 18, scale = 5)
    private BigDecimal generalProvisionOldAmt;

    @Column(name = "OVERDUE_SUSPENSE_AMT", precision = 18, scale = 5)
    private BigDecimal overdueSuspenseAmt;

    @Column(name = "SUSPENSE_OVERDUEREVERSAL_AMT", precision = 18, scale = 5)
    private BigDecimal suspenseOverduereversalAmt;

    @Column(name = "SEQUENCE_NBR")
    private Long sequenceNbr;

    @Column(name = "SUSPENSE_DD")
    private Integer suspenseDd;

    @Column(name = "HIGH_OVERDUE_DD")
    private Integer highOverdueDd;

    @Column(name = "IS_PLETTER_GENERTED", length = 1)
    private String isPletterGenerted;

    @Column(name = "LNCLS_OVERDUE_DD")
    private Integer lnclsOverdueDd;

    @Temporal(TemporalType.DATE)
    @Column(name = "CONSTRUCTION_COMP_DTE")
    private Date constructionCompDte;

    @Column(name = "AREA_TYPE_CDE", length = 5)
    private String areaTypeCde;

    @Column(name = "PAYMENT_TRANCH", length = 1)
    private String paymentTranch;

    @Temporal(TemporalType.DATE)
    @Column(name = "PAYMENT_BASE_DTE")
    private Date paymentBaseDte;

    @Column(name = "LNCLS_MDE", length = 5)
    private String lnclsMde;

    @Column(name = "LNCLS_REASON_CDE", length = 5)
    private String lnclsReasonCde;

    @Column(name = "FC_CONTRACT_ID")
    private Long fcContractId;

    @Column(name = "FC_PROPOSAL_NBR", length = 20)
    private String fcProposalNbr;

    @Column(name = "FC_CONTRACT_NBR", length = 20)
    private String fcContractNbr;

    @Column(name = "RENTAL_MONTHEND_IND", length = 1)
    private String rentalMonthendInd;

    @Column(name = "ADV_COMPANY_ID")
    private Long advCompanyId;

    @Column(name = "GUARANTEE_METHOD_CDE", length = 5)
    private String guaranteeMethodCde;

    @Column(name = "FINANCIAL_PRODUCT_ID")
    private Integer financialProductId;

    @Column(name = "JNT_IND", length = 1)
    private String jntInd;

    @Column(name = "JNT_FNCR_BP_ID")
    private Long jntFncrBpId;

    public Long getContractId() {
        return contractId;
    }

    public void setContractId(Long contractId) {
        this.contractId = contractId;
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
        return loanGradeCde;
    }

    public void setLoanGradeCde(String loanGradeCde) {
        this.loanGradeCde = loanGradeCde;
    }

    public Long getLeaseAgreementId() {
        return leaseAgreementId;
    }

    public void setLeaseAgreementId(Long leaseAgreementId) {
        this.leaseAgreementId = leaseAgreementId;
    }

    public Long getRentalAgreementId() {
        return rentalAgreementId;
    }

    public void setRentalAgreementId(Long rentalAgreementId) {
        this.rentalAgreementId = rentalAgreementId;
    }

    public String getPaymentModeCde() {
        return paymentModeCde;
    }

    public void setPaymentModeCde(String paymentModeCde) {
        this.paymentModeCde = paymentModeCde;
    }

    public String getExternalContractNbr() {
        return externalContractNbr;
    }

    public void setExternalContractNbr(String externalContractNbr) {
        this.externalContractNbr = externalContractNbr;
    }

    public Integer getContractTrm() {
        return contractTrm;
    }

    public void setContractTrm(Integer contractTrm) {
        this.contractTrm = contractTrm;
    }

    public Integer getContractMinimumTrm() {
        return contractMinimumTrm;
    }

    public void setContractMinimumTrm(Integer contractMinimumTrm) {
        this.contractMinimumTrm = contractMinimumTrm;
    }

    public String getActInd() {
        return actInd;
    }

    public void setActInd(String actInd) {
        this.actInd = actInd;
    }

    public Date getContractStartDte() {
        return contractStartDte;
    }

    public void setContractStartDte(Date contractStartDte) {
        this.contractStartDte = contractStartDte;
    }

    public Date getContractEndDte() {
        return contractEndDte;
    }

    public void setContractEndDte(Date contractEndDte) {
        this.contractEndDte = contractEndDte;
    }

    public Date getContractActivationDte() {
        return contractActivationDte;
    }

    public void setContractActivationDte(Date contractActivationDte) {
        this.contractActivationDte = contractActivationDte;
    }

    public Date getContractCreationDte() {
        return contractCreationDte;
    }

    public void setContractCreationDte(Date contractCreationDte) {
        this.contractCreationDte = contractCreationDte;
    }

    public String getProposalNbr() {
        return proposalNbr;
    }

    public void setProposalNbr(String proposalNbr) {
        this.proposalNbr = proposalNbr;
    }

    public Date getProposalCreationDte() {
        return proposalCreationDte;
    }

    public void setProposalCreationDte(Date proposalCreationDte) {
        this.proposalCreationDte = proposalCreationDte;
    }

    public Date getProposalEndDte() {
        return proposalEndDte;
    }

    public void setProposalEndDte(Date proposalEndDte) {
        this.proposalEndDte = proposalEndDte;
    }

    public BigDecimal getProposalAmt() {
        return proposalAmt;
    }

    public void setProposalAmt(BigDecimal proposalAmt) {
        this.proposalAmt = proposalAmt;
    }

    public Date getSettlementStartDte() {
        return settlementStartDte;
    }

    public void setSettlementStartDte(Date settlementStartDte) {
        this.settlementStartDte = settlementStartDte;
    }

    public Date getSettlementEndDte() {
        return settlementEndDte;
    }

    public void setSettlementEndDte(Date settlementEndDte) {
        this.settlementEndDte = settlementEndDte;
    }

    public String getCollateralSecurityInd() {
        return collateralSecurityInd;
    }

    public void setCollateralSecurityInd(String collateralSecurityInd) {
        this.collateralSecurityInd = collateralSecurityInd;
    }

    public String getOverdueInterestInd() {
        return overdueInterestInd;
    }

    public void setOverdueInterestInd(String overdueInterestInd) {
        this.overdueInterestInd = overdueInterestInd;
    }

    public String getInvoiceInd() {
        return invoiceInd;
    }

    public void setInvoiceInd(String invoiceInd) {
        this.invoiceInd = invoiceInd;
    }

    public Integer getPaymentDd() {
        return paymentDd;
    }

    public void setPaymentDd(Integer paymentDd) {
        this.paymentDd = paymentDd;
    }

    public Date getBosExpiryDte() {
        return bosExpiryDte;
    }

    public void setBosExpiryDte(Date bosExpiryDte) {
        this.bosExpiryDte = bosExpiryDte;
    }

    public Date getExecutionDte() {
        return executionDte;
    }

    public void setExecutionDte(Date executionDte) {
        this.executionDte = executionDte;
    }

    public String getInsertedBy() {
        return insertedBy;
    }

    public void setInsertedBy(String insertedBy) {
        this.insertedBy = insertedBy;
    }

    public BigDecimal getGeneralProvisionRte() {
        return generalProvisionRte;
    }

    public void setGeneralProvisionRte(BigDecimal generalProvisionRte) {
        this.generalProvisionRte = generalProvisionRte;
    }

    public BigDecimal getGeneralProvisionAmt() {
        return generalProvisionAmt;
    }

    public void setGeneralProvisionAmt(BigDecimal generalProvisionAmt) {
        this.generalProvisionAmt = generalProvisionAmt;
    }

    public Date getGeneralProvisionDte() {
        return generalProvisionDte;
    }

    public void setGeneralProvisionDte(Date generalProvisionDte) {
        this.generalProvisionDte = generalProvisionDte;
    }

    public BigDecimal getSpValueAmt() {
        return spValueAmt;
    }

    public void setSpValueAmt(BigDecimal spValueAmt) {
        this.spValueAmt = spValueAmt;
    }

    public BigDecimal getSpecificProvisionRte() {
        return specificProvisionRte;
    }

    public void setSpecificProvisionRte(BigDecimal specificProvisionRte) {
        this.specificProvisionRte = specificProvisionRte;
    }

    public BigDecimal getSpecificProvisionAmt() {
        return specificProvisionAmt;
    }

    public void setSpecificProvisionAmt(BigDecimal specificProvisionAmt) {
        this.specificProvisionAmt = specificProvisionAmt;
    }

    public Date getSpecificProvisionDte() {
        return specificProvisionDte;
    }

    public void setSpecificProvisionDte(Date specificProvisionDte) {
        this.specificProvisionDte = specificProvisionDte;
    }

    public Integer getSubsidyTrm() {
        return subsidyTrm;
    }

    public void setSubsidyTrm(Integer subsidyTrm) {
        this.subsidyTrm = subsidyTrm;
    }

    public BigDecimal getSpReversalAmt() {
        return spReversalAmt;
    }

    public void setSpReversalAmt(BigDecimal spReversalAmt) {
        this.spReversalAmt = spReversalAmt;
    }

    public BigDecimal getSubsidyAmt() {
        return subsidyAmt;
    }

    public void setSubsidyAmt(BigDecimal subsidyAmt) {
        this.subsidyAmt = subsidyAmt;
    }

    public String getOldRequeststatusCde() {
        return oldRequeststatusCde;
    }

    public void setOldRequeststatusCde(String oldRequeststatusCde) {
        this.oldRequeststatusCde = oldRequeststatusCde;
    }

    public String getOldRequesttypeCde() {
        return oldRequesttypeCde;
    }

    public void setOldRequesttypeCde(String oldRequesttypeCde) {
        this.oldRequesttypeCde = oldRequesttypeCde;
    }

    public Date getOldExecutionDte() {
        return oldExecutionDte;
    }

    public void setOldExecutionDte(Date oldExecutionDte) {
        this.oldExecutionDte = oldExecutionDte;
    }

    public Integer getNumberofModificationMsr() {
        return numberofModificationMsr;
    }

    public void setNumberofModificationMsr(Integer numberofModificationMsr) {
        this.numberofModificationMsr = numberofModificationMsr;
    }

    public Date getNextRentaldueDte() {
        return nextRentaldueDte;
    }

    public void setNextRentaldueDte(Date nextRentaldueDte) {
        this.nextRentaldueDte = nextRentaldueDte;
    }

    public Integer getOverdueDd() {
        return overdueDd;
    }

    public void setOverdueDd(Integer overdueDd) {
        this.overdueDd = overdueDd;
    }

    public String getLiveSts() {
        return liveSts;
    }

    public void setLiveSts(String liveSts) {
        this.liveSts = liveSts;
    }

    public BigDecimal getCostofFundRte() {
        return costofFundRte;
    }

    public void setCostofFundRte(BigDecimal costofFundRte) {
        this.costofFundRte = costofFundRte;
    }

    public BigDecimal getInstallmentAmt() {
        return installmentAmt;
    }

    public void setInstallmentAmt(BigDecimal installmentAmt) {
        this.installmentAmt = installmentAmt;
    }

    public Date getContractMaturityDte() {
        return contractMaturityDte;
    }

    public void setContractMaturityDte(Date contractMaturityDte) {
        this.contractMaturityDte = contractMaturityDte;
    }

    public BigDecimal getShortfallAmt() {
        return shortfallAmt;
    }

    public void setShortfallAmt(BigDecimal shortfallAmt) {
        this.shortfallAmt = shortfallAmt;
    }

    public BigDecimal getWriteoffAmt() {
        return writeoffAmt;
    }

    public void setWriteoffAmt(BigDecimal writeoffAmt) {
        this.writeoffAmt = writeoffAmt;
    }

    public Date getContractClosingDte() {
        return contractClosingDte;
    }

    public void setContractClosingDte(Date contractClosingDte) {
        this.contractClosingDte = contractClosingDte;
    }

    public String getContractTyp() {
        return contractTyp;
    }

    public void setContractTyp(String contractTyp) {
        this.contractTyp = contractTyp;
    }

    public BigDecimal getRefundAmt() {
        return refundAmt;
    }

    public void setRefundAmt(BigDecimal refundAmt) {
        this.refundAmt = refundAmt;
    }

    public BigDecimal getFirstrentalDeductionAmt() {
        return firstrentalDeductionAmt;
    }

    public void setFirstrentalDeductionAmt(BigDecimal firstrentalDeductionAmt) {
        this.firstrentalDeductionAmt = firstrentalDeductionAmt;
    }

    public BigDecimal getChargeDeductionAmt() {
        return chargeDeductionAmt;
    }

    public void setChargeDeductionAmt(BigDecimal chargeDeductionAmt) {
        this.chargeDeductionAmt = chargeDeductionAmt;
    }

    public String getRefundSts() {
        return refundSts;
    }

    public void setRefundSts(String refundSts) {
        this.refundSts = refundSts;
    }

    public String getIncomeSuspenseInd() {
        return incomeSuspenseInd;
    }

    public void setIncomeSuspenseInd(String incomeSuspenseInd) {
        this.incomeSuspenseInd = incomeSuspenseInd;
    }

    public Date getIncomeSuspenseDte() {
        return incomeSuspenseDte;
    }

    public void setIncomeSuspenseDte(Date incomeSuspenseDte) {
        this.incomeSuspenseDte = incomeSuspenseDte;
    }

    public BigDecimal getIncomeSuspenseAmt() {
        return incomeSuspenseAmt;
    }

    public void setIncomeSuspenseAmt(BigDecimal incomeSuspenseAmt) {
        this.incomeSuspenseAmt = incomeSuspenseAmt;
    }

    public String getFirstrentalDeductionInd() {
        return firstrentalDeductionInd;
    }

    public void setFirstrentalDeductionInd(String firstrentalDeductionInd) {
        this.firstrentalDeductionInd = firstrentalDeductionInd;
    }

    public String getChargeDeductionInd() {
        return chargeDeductionInd;
    }

    public void setChargeDeductionInd(String chargeDeductionInd) {
        this.chargeDeductionInd = chargeDeductionInd;
    }

    public String getAssetMarkstatusCde() {
        return assetMarkstatusCde;
    }

    public void setAssetMarkstatusCde(String assetMarkstatusCde) {
        this.assetMarkstatusCde = assetMarkstatusCde;
    }

    public String getReminderTypeCde() {
        return reminderTypeCde;
    }

    public void setReminderTypeCde(String reminderTypeCde) {
        this.reminderTypeCde = reminderTypeCde;
    }

    public Date getReminderDte() {
        return reminderDte;
    }

    public void setReminderDte(Date reminderDte) {
        this.reminderDte = reminderDte;
    }

    public String getClosingInd() {
        return closingInd;
    }

    public void setClosingInd(String closingInd) {
        this.closingInd = closingInd;
    }

    public BigDecimal getTotalSubsidyAmt() {
        return totalSubsidyAmt;
    }

    public void setTotalSubsidyAmt(BigDecimal totalSubsidyAmt) {
        this.totalSubsidyAmt = totalSubsidyAmt;
    }

    public String getLeaseAgreementInd() {
        return leaseAgreementInd;
    }

    public void setLeaseAgreementInd(String leaseAgreementInd) {
        this.leaseAgreementInd = leaseAgreementInd;
    }

    public String getRentalAgreementInd() {
        return rentalAgreementInd;
    }

    public void setRentalAgreementInd(String rentalAgreementInd) {
        this.rentalAgreementInd = rentalAgreementInd;
    }

    public String getPrivateSaleInd() {
        return privateSaleInd;
    }

    public void setPrivateSaleInd(String privateSaleInd) {
        this.privateSaleInd = privateSaleInd;
    }

    public String getTotalInstallmentNbr() {
        return totalInstallmentNbr;
    }

    public void setTotalInstallmentNbr(String totalInstallmentNbr) {
        this.totalInstallmentNbr = totalInstallmentNbr;
    }

    public String getLegalReferenceNbr() {
        return legalReferenceNbr;
    }

    public void setLegalReferenceNbr(String legalReferenceNbr) {
        this.legalReferenceNbr = legalReferenceNbr;
    }

    public String getBpayNbr() {
        return bpayNbr;
    }

    public void setBpayNbr(String bpayNbr) {
        this.bpayNbr = bpayNbr;
    }

    public Date getContractAgreementDte() {
        return contractAgreementDte;
    }

    public void setContractAgreementDte(Date contractAgreementDte) {
        this.contractAgreementDte = contractAgreementDte;
    }

    public String getHistoryInd() {
        return historyInd;
    }

    public void setHistoryInd(String historyInd) {
        this.historyInd = historyInd;
    }

    public BigDecimal getOpeningBalanceAmt() {
        return openingBalanceAmt;
    }

    public void setOpeningBalanceAmt(BigDecimal openingBalanceAmt) {
        this.openingBalanceAmt = openingBalanceAmt;
    }

    public Date getOpeningBalanceDte() {
        return openingBalanceDte;
    }

    public void setOpeningBalanceDte(Date openingBalanceDte) {
        this.openingBalanceDte = openingBalanceDte;
    }

    public Long getEtQuotationId() {
        return etQuotationId;
    }

    public void setEtQuotationId(Long etQuotationId) {
        this.etQuotationId = etQuotationId;
    }

    public String getPayableSts() {
        return payableSts;
    }

    public void setPayableSts(String payableSts) {
        this.payableSts = payableSts;
    }

    public BigDecimal getIncomeAmt() {
        return incomeAmt;
    }

    public void setIncomeAmt(BigDecimal incomeAmt) {
        this.incomeAmt = incomeAmt;
    }

    public BigDecimal getNetRefundAmt() {
        return netRefundAmt;
    }

    public void setNetRefundAmt(BigDecimal netRefundAmt) {
        this.netRefundAmt = netRefundAmt;
    }

    public BigDecimal getOldSuspenseAmt() {
        return oldSuspenseAmt;
    }

    public void setOldSuspenseAmt(BigDecimal oldSuspenseAmt) {
        this.oldSuspenseAmt = oldSuspenseAmt;
    }

    public BigDecimal getSuspenseMontheffectAmt() {
        return suspenseMontheffectAmt;
    }

    public void setSuspenseMontheffectAmt(BigDecimal suspenseMontheffectAmt) {
        this.suspenseMontheffectAmt = suspenseMontheffectAmt;
    }

    public BigDecimal getSuspenseReversalAmt() {
        return suspenseReversalAmt;
    }

    public void setSuspenseReversalAmt(BigDecimal suspenseReversalAmt) {
        this.suspenseReversalAmt = suspenseReversalAmt;
    }

    public Date getSecuritizationDte() {
        return securitizationDte;
    }

    public void setSecuritizationDte(Date securitizationDte) {
        this.securitizationDte = securitizationDte;
    }

    public String getSecuritizationInd() {
        return securitizationInd;
    }

    public void setSecuritizationInd(String securitizationInd) {
        this.securitizationInd = securitizationInd;
    }

    public Date getMonitoringDte() {
        return monitoringDte;
    }

    public void setMonitoringDte(Date monitoringDte) {
        this.monitoringDte = monitoringDte;
    }

    public String getMonitoringInd() {
        return monitoringInd;
    }

    public void setMonitoringInd(String monitoringInd) {
        this.monitoringInd = monitoringInd;
    }

    public Date getFimisReviewDte() {
        return fimisReviewDte;
    }

    public void setFimisReviewDte(Date fimisReviewDte) {
        this.fimisReviewDte = fimisReviewDte;
    }

    public BigDecimal getVirUnearnedAmt() {
        return virUnearnedAmt;
    }

    public void setVirUnearnedAmt(BigDecimal virUnearnedAmt) {
        this.virUnearnedAmt = virUnearnedAmt;
    }

    public BigDecimal getVariablePosAmt() {
        return variablePosAmt;
    }

    public void setVariablePosAmt(BigDecimal variablePosAmt) {
        this.variablePosAmt = variablePosAmt;
    }

    public Integer getSuspenseRentalMsr() {
        return suspenseRentalMsr;
    }

    public void setSuspenseRentalMsr(Integer suspenseRentalMsr) {
        this.suspenseRentalMsr = suspenseRentalMsr;
    }

    public BigDecimal getDealerRefundAmt() {
        return dealerRefundAmt;
    }

    public void setDealerRefundAmt(BigDecimal dealerRefundAmt) {
        this.dealerRefundAmt = dealerRefundAmt;
    }

    public BigDecimal getVariplusAdjustmentAmt() {
        return variplusAdjustmentAmt;
    }

    public void setVariplusAdjustmentAmt(BigDecimal variplusAdjustmentAmt) {
        this.variplusAdjustmentAmt = variplusAdjustmentAmt;
    }

    public String getSecondaryPaymodeInd() {
        return secondaryPaymodeInd;
    }

    public void setSecondaryPaymodeInd(String secondaryPaymodeInd) {
        this.secondaryPaymodeInd = secondaryPaymodeInd;
    }

    public String getMultipleAssetInd() {
        return multipleAssetInd;
    }

    public void setMultipleAssetInd(String multipleAssetInd) {
        this.multipleAssetInd = multipleAssetInd;
    }

    public String getExternalRefinanceInd() {
        return externalRefinanceInd;
    }

    public void setExternalRefinanceInd(String externalRefinanceInd) {
        this.externalRefinanceInd = externalRefinanceInd;
    }

    public String getSecondaryPaymentModeCde() {
        return secondaryPaymentModeCde;
    }

    public void setSecondaryPaymentModeCde(String secondaryPaymentModeCde) {
        this.secondaryPaymentModeCde = secondaryPaymentModeCde;
    }

    public String getEtFormulaTyp() {
        return etFormulaTyp;
    }

    public void setEtFormulaTyp(String etFormulaTyp) {
        this.etFormulaTyp = etFormulaTyp;
    }

    public String getBuybackInd() {
        return buybackInd;
    }

    public void setBuybackInd(String buybackInd) {
        this.buybackInd = buybackInd;
    }

    public BigDecimal getGstclaimShortfallAmt() {
        return gstclaimShortfallAmt;
    }

    public void setGstclaimShortfallAmt(BigDecimal gstclaimShortfallAmt) {
        this.gstclaimShortfallAmt = gstclaimShortfallAmt;
    }

    public String getBrokerInd() {
        return brokerInd;
    }

    public void setBrokerInd(String brokerInd) {
        this.brokerInd = brokerInd;
    }

    public String getSubsidyCalcMtd() {
        return subsidyCalcMtd;
    }

    public void setSubsidyCalcMtd(String subsidyCalcMtd) {
        this.subsidyCalcMtd = subsidyCalcMtd;
    }

    public BigDecimal getSubsidyRte() {
        return subsidyRte;
    }

    public void setSubsidyRte(BigDecimal subsidyRte) {
        this.subsidyRte = subsidyRte;
    }

    public BigDecimal getSubsidizedIrrRte() {
        return subsidizedIrrRte;
    }

    public void setSubsidizedIrrRte(BigDecimal subsidizedIrrRte) {
        this.subsidizedIrrRte = subsidizedIrrRte;
    }

    public String getProposalRecommendedBy() {
        return proposalRecommendedBy;
    }

    public void setProposalRecommendedBy(String proposalRecommendedBy) {
        this.proposalRecommendedBy = proposalRecommendedBy;
    }

    public String getProposalApprovedBy() {
        return proposalApprovedBy;
    }

    public void setProposalApprovedBy(String proposalApprovedBy) {
        this.proposalApprovedBy = proposalApprovedBy;
    }

    public String getPointScoreSts() {
        return pointScoreSts;
    }

    public void setPointScoreSts(String pointScoreSts) {
        this.pointScoreSts = pointScoreSts;
    }

    public Long getWeekDay() {
        return weekDay;
    }

    public void setWeekDay(Long weekDay) {
        this.weekDay = weekDay;
    }

    public BigDecimal getPrincipalWriteoffAmt() {
        return principalWriteoffAmt;
    }

    public void setPrincipalWriteoffAmt(BigDecimal principalWriteoffAmt) {
        this.principalWriteoffAmt = principalWriteoffAmt;
    }

    public BigDecimal getRentalWriteoffAmt() {
        return rentalWriteoffAmt;
    }

    public void setRentalWriteoffAmt(BigDecimal rentalWriteoffAmt) {
        this.rentalWriteoffAmt = rentalWriteoffAmt;
    }

    public String getPaymentFrequencyCde() {
        return paymentFrequencyCde;
    }

    public void setPaymentFrequencyCde(String paymentFrequencyCde) {
        this.paymentFrequencyCde = paymentFrequencyCde;
    }

    public Date getRepossessletterReplyDte() {
        return repossessletterReplyDte;
    }

    public void setRepossessletterReplyDte(Date repossessletterReplyDte) {
        this.repossessletterReplyDte = repossessletterReplyDte;
    }

    public Date getMaturityletterReplyDte() {
        return maturityletterReplyDte;
    }

    public void setMaturityletterReplyDte(Date maturityletterReplyDte) {
        this.maturityletterReplyDte = maturityletterReplyDte;
    }

    public BigDecimal getWriteoffSettleAmt() {
        return writeoffSettleAmt;
    }

    public void setWriteoffSettleAmt(BigDecimal writeoffSettleAmt) {
        this.writeoffSettleAmt = writeoffSettleAmt;
    }

    public Date getContractOverdueDte() {
        return contractOverdueDte;
    }

    public void setContractOverdueDte(Date contractOverdueDte) {
        this.contractOverdueDte = contractOverdueDte;
    }

    public Date getContractDefaultDte() {
        return contractDefaultDte;
    }

    public void setContractDefaultDte(Date contractDefaultDte) {
        this.contractDefaultDte = contractDefaultDte;
    }

    public Date getContractRemarketingDte() {
        return contractRemarketingDte;
    }

    public void setContractRemarketingDte(Date contractRemarketingDte) {
        this.contractRemarketingDte = contractRemarketingDte;
    }

    public String getSendRemindersInd() {
        return sendRemindersInd;
    }

    public void setSendRemindersInd(String sendRemindersInd) {
        this.sendRemindersInd = sendRemindersInd;
    }

    public Date getLastOverduereminderDte() {
        return lastOverduereminderDte;
    }

    public void setLastOverduereminderDte(Date lastOverduereminderDte) {
        this.lastOverduereminderDte = lastOverduereminderDte;
    }

    public Date getLastDefaultreminderDte() {
        return lastDefaultreminderDte;
    }

    public void setLastDefaultreminderDte(Date lastDefaultreminderDte) {
        this.lastDefaultreminderDte = lastDefaultreminderDte;
    }

    public String getCreditRatingCde() {
        return creditRatingCde;
    }

    public void setCreditRatingCde(String creditRatingCde) {
        this.creditRatingCde = creditRatingCde;
    }

    public String getOverMillionInd() {
        return overMillionInd;
    }

    public void setOverMillionInd(String overMillionInd) {
        this.overMillionInd = overMillionInd;
    }

    public String getClawbackRecoveredInd() {
        return clawbackRecoveredInd;
    }

    public void setClawbackRecoveredInd(String clawbackRecoveredInd) {
        this.clawbackRecoveredInd = clawbackRecoveredInd;
    }

    public String getRefundPaymentmodeCde() {
        return refundPaymentmodeCde;
    }

    public void setRefundPaymentmodeCde(String refundPaymentmodeCde) {
        this.refundPaymentmodeCde = refundPaymentmodeCde;
    }

    public BigDecimal getRepossessionRegisterAmt() {
        return repossessionRegisterAmt;
    }

    public void setRepossessionRegisterAmt(BigDecimal repossessionRegisterAmt) {
        this.repossessionRegisterAmt = repossessionRegisterAmt;
    }

    public BigDecimal getAssetSaleAmt() {
        return assetSaleAmt;
    }

    public void setAssetSaleAmt(BigDecimal assetSaleAmt) {
        this.assetSaleAmt = assetSaleAmt;
    }

    public Date getRedemptionExpiryDte() {
        return redemptionExpiryDte;
    }

    public void setRedemptionExpiryDte(Date redemptionExpiryDte) {
        this.redemptionExpiryDte = redemptionExpiryDte;
    }

    public Integer getBpAccountSeq() {
        return bpAccountSeq;
    }

    public void setBpAccountSeq(Integer bpAccountSeq) {
        this.bpAccountSeq = bpAccountSeq;
    }

    public BigDecimal getCtrTotalRefundAmt() {
        return ctrTotalRefundAmt;
    }

    public void setCtrTotalRefundAmt(BigDecimal ctrTotalRefundAmt) {
        this.ctrTotalRefundAmt = ctrTotalRefundAmt;
    }

    public BigDecimal getEtNetpresentAmt() {
        return etNetpresentAmt;
    }

    public void setEtNetpresentAmt(BigDecimal etNetpresentAmt) {
        this.etNetpresentAmt = etNetpresentAmt;
    }

    public String getWholesaleContraInd() {
        return wholesaleContraInd;
    }

    public void setWholesaleContraInd(String wholesaleContraInd) {
        this.wholesaleContraInd = wholesaleContraInd;
    }

    public String getPayeeNme() {
        return payeeNme;
    }

    public void setPayeeNme(String payeeNme) {
        this.payeeNme = payeeNme;
    }

    public String getPayeeAccountNbr() {
        return payeeAccountNbr;
    }

    public void setPayeeAccountNbr(String payeeAccountNbr) {
        this.payeeAccountNbr = payeeAccountNbr;
    }

    public BigDecimal getAccruedGstAmt() {
        return accruedGstAmt;
    }

    public void setAccruedGstAmt(BigDecimal accruedGstAmt) {
        this.accruedGstAmt = accruedGstAmt;
    }

    public BigDecimal getGstAdjustmentAmt() {
        return gstAdjustmentAmt;
    }

    public void setGstAdjustmentAmt(BigDecimal gstAdjustmentAmt) {
        this.gstAdjustmentAmt = gstAdjustmentAmt;
    }

    public BigDecimal getAccruedGstsettlementAmt() {
        return accruedGstsettlementAmt;
    }

    public void setAccruedGstsettlementAmt(BigDecimal accruedGstsettlementAmt) {
        this.accruedGstsettlementAmt = accruedGstsettlementAmt;
    }

    public String getInternalContractNbr() {
        return internalContractNbr;
    }

    public void setInternalContractNbr(String internalContractNbr) {
        this.internalContractNbr = internalContractNbr;
    }

    public String getRefinanceDealInd() {
        return refinanceDealInd;
    }

    public void setRefinanceDealInd(String refinanceDealInd) {
        this.refinanceDealInd = refinanceDealInd;
    }

    public BigDecimal getWriteoffGstsettleAmt() {
        return writeoffGstsettleAmt;
    }

    public void setWriteoffGstsettleAmt(BigDecimal writeoffGstsettleAmt) {
        this.writeoffGstsettleAmt = writeoffGstsettleAmt;
    }

    public BigDecimal getShortfallSettleAmt() {
        return shortfallSettleAmt;
    }

    public void setShortfallSettleAmt(BigDecimal shortfallSettleAmt) {
        this.shortfallSettleAmt = shortfallSettleAmt;
    }

    public BigDecimal getPayoutIncomeAmt() {
        return payoutIncomeAmt;
    }

    public void setPayoutIncomeAmt(BigDecimal payoutIncomeAmt) {
        this.payoutIncomeAmt = payoutIncomeAmt;
    }

    public BigDecimal getDealerIncomeAmt() {
        return dealerIncomeAmt;
    }

    public void setDealerIncomeAmt(BigDecimal dealerIncomeAmt) {
        this.dealerIncomeAmt = dealerIncomeAmt;
    }

    public BigDecimal getTaxSubsidyAmt() {
        return taxSubsidyAmt;
    }

    public void setTaxSubsidyAmt(BigDecimal taxSubsidyAmt) {
        this.taxSubsidyAmt = taxSubsidyAmt;
    }

    public String getAgreementTyp() {
        return agreementTyp;
    }

    public void setAgreementTyp(String agreementTyp) {
        this.agreementTyp = agreementTyp;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public Date getCreationDte() {
        return creationDte;
    }

    public void setCreationDte(Date creationDte) {
        this.creationDte = creationDte;
    }

    public String getGenerateCouponInd() {
        return generateCouponInd;
    }

    public void setGenerateCouponInd(String generateCouponInd) {
        this.generateCouponInd = generateCouponInd;
    }

    public String getGenerateBpayInd() {
        return generateBpayInd;
    }

    public void setGenerateBpayInd(String generateBpayInd) {
        this.generateBpayInd = generateBpayInd;
    }

    public String getNewCustomerInd() {
        return newCustomerInd;
    }

    public void setNewCustomerInd(String newCustomerInd) {
        this.newCustomerInd = newCustomerInd;
    }

    public String getChequeNbr() {
        return chequeNbr;
    }

    public void setChequeNbr(String chequeNbr) {
        this.chequeNbr = chequeNbr;
    }

    public String getCompanyCode() {
        return companyCode;
    }

    public void setCompanyCode(String companyCode) {
        this.companyCode = companyCode;
    }

    public Long getBpRefundId() {
        return bpRefundId;
    }

    public void setBpRefundId(Long bpRefundId) {
        this.bpRefundId = bpRefundId;
    }

    public String getRefundRoleCde() {
        return refundRoleCde;
    }

    public void setRefundRoleCde(String refundRoleCde) {
        this.refundRoleCde = refundRoleCde;
    }

    public String getProposalInd() {
        return proposalInd;
    }

    public void setProposalInd(String proposalInd) {
        this.proposalInd = proposalInd;
    }

    public BigDecimal getSuspenseSubsidyreversalAmt() {
        return suspenseSubsidyreversalAmt;
    }

    public void setSuspenseSubsidyreversalAmt(BigDecimal suspenseSubsidyreversalAmt) {
        this.suspenseSubsidyreversalAmt = suspenseSubsidyreversalAmt;
    }

    public BigDecimal getSubsidySuspenseAmt() {
        return subsidySuspenseAmt;
    }

    public void setSubsidySuspenseAmt(BigDecimal subsidySuspenseAmt) {
        this.subsidySuspenseAmt = subsidySuspenseAmt;
    }

    public String getSubsidySuspenseInd() {
        return subsidySuspenseInd;
    }

    public void setSubsidySuspenseInd(String subsidySuspenseInd) {
        this.subsidySuspenseInd = subsidySuspenseInd;
    }

    public BigDecimal getSuspenseIncomereversalAmt() {
        return suspenseIncomereversalAmt;
    }

    public void setSuspenseIncomereversalAmt(BigDecimal suspenseIncomereversalAmt) {
        this.suspenseIncomereversalAmt = suspenseIncomereversalAmt;
    }

    public BigDecimal getShortfallNetAmt() {
        return shortfallNetAmt;
    }

    public void setShortfallNetAmt(BigDecimal shortfallNetAmt) {
        this.shortfallNetAmt = shortfallNetAmt;
    }

    public Integer getRentalSuspenseMm() {
        return rentalSuspenseMm;
    }

    public void setRentalSuspenseMm(Integer rentalSuspenseMm) {
        this.rentalSuspenseMm = rentalSuspenseMm;
    }

    public BigDecimal getVatSuspenseAmt() {
        return vatSuspenseAmt;
    }

    public void setVatSuspenseAmt(BigDecimal vatSuspenseAmt) {
        this.vatSuspenseAmt = vatSuspenseAmt;
    }

    public BigDecimal getSuspenseVatreversalAmt() {
        return suspenseVatreversalAmt;
    }

    public void setSuspenseVatreversalAmt(BigDecimal suspenseVatreversalAmt) {
        this.suspenseVatreversalAmt = suspenseVatreversalAmt;
    }

    public String getNettingOffInd() {
        return nettingOffInd;
    }

    public void setNettingOffInd(String nettingOffInd) {
        this.nettingOffInd = nettingOffInd;
    }

    public Date getContractEstablishmentDte() {
        return contractEstablishmentDte;
    }

    public void setContractEstablishmentDte(Date contractEstablishmentDte) {
        this.contractEstablishmentDte = contractEstablishmentDte;
    }

    public Date getContractSignDte() {
        return contractSignDte;
    }

    public void setContractSignDte(Date contractSignDte) {
        this.contractSignDte = contractSignDte;
    }

    public Date getConfirmationLetterDte() {
        return confirmationLetterDte;
    }

    public void setConfirmationLetterDte(Date confirmationLetterDte) {
        this.confirmationLetterDte = confirmationLetterDte;
    }

    public String getLrGuranteeInd() {
        return lrGuranteeInd;
    }

    public void setLrGuranteeInd(String lrGuranteeInd) {
        this.lrGuranteeInd = lrGuranteeInd;
    }

    public String getLrCompletedInd() {
        return lrCompletedInd;
    }

    public void setLrCompletedInd(String lrCompletedInd) {
        this.lrCompletedInd = lrCompletedInd;
    }

    public String getInsuranceClaimInd() {
        return insuranceClaimInd;
    }

    public void setInsuranceClaimInd(String insuranceClaimInd) {
        this.insuranceClaimInd = insuranceClaimInd;
    }

    public String getNormalDdpickInd() {
        return normalDdpickInd;
    }

    public void setNormalDdpickInd(String normalDdpickInd) {
        this.normalDdpickInd = normalDdpickInd;
    }

    public String getSpSapInd() {
        return spSapInd;
    }

    public void setSpSapInd(String spSapInd) {
        this.spSapInd = spSapInd;
    }

    public BigDecimal getSpecificProvisionOldAmt() {
        return specificProvisionOldAmt;
    }

    public void setSpecificProvisionOldAmt(BigDecimal specificProvisionOldAmt) {
        this.specificProvisionOldAmt = specificProvisionOldAmt;
    }

    public BigDecimal getGeneralProvisionOldAmt() {
        return generalProvisionOldAmt;
    }

    public void setGeneralProvisionOldAmt(BigDecimal generalProvisionOldAmt) {
        this.generalProvisionOldAmt = generalProvisionOldAmt;
    }

    public BigDecimal getOverdueSuspenseAmt() {
        return overdueSuspenseAmt;
    }

    public void setOverdueSuspenseAmt(BigDecimal overdueSuspenseAmt) {
        this.overdueSuspenseAmt = overdueSuspenseAmt;
    }

    public BigDecimal getSuspenseOverduereversalAmt() {
        return suspenseOverduereversalAmt;
    }

    public void setSuspenseOverduereversalAmt(BigDecimal suspenseOverduereversalAmt) {
        this.suspenseOverduereversalAmt = suspenseOverduereversalAmt;
    }

    public Long getSequenceNbr() {
        return sequenceNbr;
    }

    public void setSequenceNbr(Long sequenceNbr) {
        this.sequenceNbr = sequenceNbr;
    }

    public Integer getSuspenseDd() {
        return suspenseDd;
    }

    public void setSuspenseDd(Integer suspenseDd) {
        this.suspenseDd = suspenseDd;
    }

    public Integer getHighOverdueDd() {
        return highOverdueDd;
    }

    public void setHighOverdueDd(Integer highOverdueDd) {
        this.highOverdueDd = highOverdueDd;
    }

    public String getIsPletterGenerted() {
        return isPletterGenerted;
    }

    public void setIsPletterGenerted(String isPletterGenerted) {
        this.isPletterGenerted = isPletterGenerted;
    }

    public Integer getLnclsOverdueDd() {
        return lnclsOverdueDd;
    }

    public void setLnclsOverdueDd(Integer lnclsOverdueDd) {
        this.lnclsOverdueDd = lnclsOverdueDd;
    }

    public Date getConstructionCompDte() {
        return constructionCompDte;
    }

    public void setConstructionCompDte(Date constructionCompDte) {
        this.constructionCompDte = constructionCompDte;
    }

    public String getAreaTypeCde() {
        return areaTypeCde;
    }

    public void setAreaTypeCde(String areaTypeCde) {
        this.areaTypeCde = areaTypeCde;
    }

    public String getPaymentTranch() {
        return paymentTranch;
    }

    public void setPaymentTranch(String paymentTranch) {
        this.paymentTranch = paymentTranch;
    }

    public Date getPaymentBaseDte() {
        return paymentBaseDte;
    }

    public void setPaymentBaseDte(Date paymentBaseDte) {
        this.paymentBaseDte = paymentBaseDte;
    }

    public String getLnclsMde() {
        return lnclsMde;
    }

    public void setLnclsMde(String lnclsMde) {
        this.lnclsMde = lnclsMde;
    }

    public String getLnclsReasonCde() {
        return lnclsReasonCde;
    }

    public void setLnclsReasonCde(String lnclsReasonCde) {
        this.lnclsReasonCde = lnclsReasonCde;
    }

    public Long getFcContractId() {
        return fcContractId;
    }

    public void setFcContractId(Long fcContractId) {
        this.fcContractId = fcContractId;
    }

    public String getFcProposalNbr() {
        return fcProposalNbr;
    }

    public void setFcProposalNbr(String fcProposalNbr) {
        this.fcProposalNbr = fcProposalNbr;
    }

    public String getFcContractNbr() {
        return fcContractNbr;
    }

    public void setFcContractNbr(String fcContractNbr) {
        this.fcContractNbr = fcContractNbr;
    }

    public String getRentalMonthendInd() {
        return rentalMonthendInd;
    }

    public void setRentalMonthendInd(String rentalMonthendInd) {
        this.rentalMonthendInd = rentalMonthendInd;
    }

    public Long getAdvCompanyId() {
        return advCompanyId;
    }

    public void setAdvCompanyId(Long advCompanyId) {
        this.advCompanyId = advCompanyId;
    }

    public String getGuaranteeMethodCde() {
        return guaranteeMethodCde;
    }

    public void setGuaranteeMethodCde(String guaranteeMethodCde) {
        this.guaranteeMethodCde = guaranteeMethodCde;
    }

    public Integer getFinancialProductId() {
        return financialProductId;
    }

    public void setFinancialProductId(Integer financialProductId) {
        this.financialProductId = financialProductId;
    }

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
