package com.worldline.wcs.base.jpa.gl;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_GL_BODY")
public class GlBody {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Column(name = "RECORD_TYPE", length = 2)
    private String recordType;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "TRANSACTION_DATE")
    private Date transactionDate;

    @Column(name = "TRANSACTION_SEQUENCE", length = 32)
    private String transactionSequence;

    @Column(name = "CONTRACT_NUMBER", length = 25)
    private String contractNumber;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CONTRACT_START_DATE")
    private Date contractStartDate;

    @Column(name = "COMPANY_CODE", length = 20)
    private String companyCode;

    @Column(name = "DEALER_CODE", length = 30)
    private String dealerCode;

    @Column(name = "FINANCIAL_PRODUCT_CODE", length = 25)
    private String financialProductCode;

    @Column(name = "AUTO_CATEGORY_LEVEL_CODE")
    private String autoCategoryLevelCode;

    @Column(name = "DURATION", length = 20)
    private String duration;

    @Column(name = "BRAND_CODE", length = 20)
    private String brandCode;

    @Column(name = "MAIN_EVENT_TYPE", length = 25)
    private String mainEventType;

    @Column(name = "SUB_EVENT_TYPE", length = 25)
    private String subEventType;

    @Column(name = "AMOUNTCODE", length = 10)
    private String amountcode;

    @Column(name = "ACCOUNTING_CURRENCY", length = 10)
    private String accountingCurrency;

@Column(name = "ACCOUNTING_AMOUNT")
    private Double accountingAmount;

    @Column(name = "BANK_ACCOUNT_NUMBER", length = 25)
    private String bankAccountNumber;

    @Column(name = "PAYMENT_MODE", length = 10)
    private String paymentMode;

    @Column(name = "CONTRACT_STATUS", length = 25)
    private String contractStatus;

    @Column(name = "LOAN_CLASSIFICATION", length = 2)
    private String loanClassification;

    @Column(name = "OPPOSITE_BANK_ACCOUNT_NUMBER", length = 25)
    private String oppositeBankAccountNumber;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRecordType() {
        return recordType;
    }

    public void setRecordType(String recordType) {
        this.recordType = recordType;
    }

    public Date getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(Date transactionDate) {
        this.transactionDate = transactionDate;
    }

    public String getTransactionSequence() {
        return transactionSequence;
    }

    public void setTransactionSequence(String transactionSequence) {
        this.transactionSequence = transactionSequence;
    }

    public String getContractNumber() {
        return contractNumber;
    }

    public void setContractNumber(String contractNumber) {
        this.contractNumber = contractNumber;
    }

    public Date getContractStartDate() {
        return contractStartDate;
    }

    public void setContractStartDate(Date contractStartDate) {
        this.contractStartDate = contractStartDate;
    }

    public String getCompanyCode() {
        return companyCode;
    }

    public void setCompanyCode(String companyCode) {
        this.companyCode = companyCode;
    }

    public String getDealerCode() {
        return dealerCode;
    }

    public void setDealerCode(String dealerCode) {
        this.dealerCode = dealerCode;
    }

    public String getFinancialProductCode() {
        return financialProductCode;
    }

    public void setFinancialProductCode(String financialProductCode) {
        this.financialProductCode = financialProductCode;
    }

    public String getAutoCategoryLevelCode() {
        return autoCategoryLevelCode;
    }

    public void setAutoCategoryLevelCode(String autoCategoryLevelCode) {
        this.autoCategoryLevelCode = autoCategoryLevelCode;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getBrandCode() {
        return brandCode;
    }

    public void setBrandCode(String brandCode) {
        this.brandCode = brandCode;
    }

    public String getMainEventType() {
        return mainEventType;
    }

    public void setMainEventType(String mainEventType) {
        this.mainEventType = mainEventType;
    }

    public String getSubEventType() {
        return subEventType;
    }

    public void setSubEventType(String subEventType) {
        this.subEventType = subEventType;
    }

    public String getAmountcode() {
        return amountcode;
    }

    public void setAmountcode(String amountcode) {
        this.amountcode = amountcode;
    }

    public String getAccountingCurrency() {
        return accountingCurrency;
    }

    public void setAccountingCurrency(String accountingCurrency) {
        this.accountingCurrency = accountingCurrency;
    }

    public Double getAccountingAmount() {
        return accountingAmount;
    }

    public void setAccountingAmount(Double accountingAmount) {
        this.accountingAmount = accountingAmount;
    }

    public String getBankAccountNumber() {
        return bankAccountNumber;
    }

    public void setBankAccountNumber(String bankAccountNumber) {
        this.bankAccountNumber = bankAccountNumber;
    }

    public String getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(String paymentMode) {
        this.paymentMode = paymentMode;
    }

    public String getContractStatus() {
        return contractStatus;
    }

    public void setContractStatus(String contractStatus) {
        this.contractStatus = contractStatus;
    }

    public String getLoanClassification() {
        return loanClassification;
    }

    public void setLoanClassification(String loanClassification) {
        this.loanClassification = loanClassification;
    }

    public String getOppositeBankAccountNumber() {
        return oppositeBankAccountNumber;
    }

    public void setOppositeBankAccountNumber(String oppositeBankAccountNumber) {
        this.oppositeBankAccountNumber = oppositeBankAccountNumber;
    }
}
