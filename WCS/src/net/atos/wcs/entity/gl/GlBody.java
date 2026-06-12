package net.atos.wcs.entity.gl;

import java.util.Date;

/**
 * 总账明细实体 GlBody。
 * 由 MyEclipse Persistence Tools 生成。
 */

public class GlBody implements java.io.Serializable {

	// 字段

	private String id;
	private String recordType;
	private Date transactionDate;
	private String transactionSequence;
	private String contractNumber;
	private Date contractStartDate;
	private String companyCode;
	private String dealerCode;
	private String financialProductCode;
	private String autoCategoryLevelCode;
	private String duration;
	private String brandCode;
	private String mainEventType;
	private String subEventType;
	private String amountcode;
	private String accountingCurrency;
	private Double accountingAmount;
	private String bankAccountNumber;
	private String paymentMode;
	private String contractStatus;
	private String loanClassification;
	private String oppositeBankAccountNumber;

	// 构造方法

	/** 无参构造方法 */
	public GlBody() {
	}

	/** 最小构造方法（仅包含 id） */
	public GlBody(String id) {
		this.id = id;
	}

	/** 全量构造方法 */
	public GlBody(String id, String recordType, Date transactionDate,
			String transactionSequence, String contractNumber,
			Date contractStartDate, String companyCode, String dealerCode,
			String financialProductCode, String autoCategoryLevelCode,
			String duration, String brandCode, String mainEventType,
			String subEventType, String amountcode, String accountingCurrency,
			Double accountingAmount, String bankAccountNumber,
			String paymentMode, String contractStatus,
			String loanClassification, String oppositeBankAccountNumber) {
		this.id = id;
		this.recordType = recordType;
		this.transactionDate = transactionDate;
		this.transactionSequence = transactionSequence;
		this.contractNumber = contractNumber;
		this.contractStartDate = contractStartDate;
		this.companyCode = companyCode;
		this.dealerCode = dealerCode;
		this.financialProductCode = financialProductCode;
		this.autoCategoryLevelCode = autoCategoryLevelCode;
		this.duration = duration;
		this.brandCode = brandCode;
		this.mainEventType = mainEventType;
		this.subEventType = subEventType;
		this.amountcode = amountcode;
		this.accountingCurrency = accountingCurrency;
		this.accountingAmount = accountingAmount;
		this.bankAccountNumber = bankAccountNumber;
		this.paymentMode = paymentMode;
		this.contractStatus = contractStatus;
		this.loanClassification = loanClassification;
		this.oppositeBankAccountNumber = oppositeBankAccountNumber;
	}

	// 属性访问器

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getRecordType() {
		return this.recordType;
	}

	public void setRecordType(String recordType) {
		this.recordType = recordType;
	}

	public Date getTransactionDate() {
		return this.transactionDate;
	}

	public void setTransactionDate(Date transactionDate) {
		this.transactionDate = transactionDate;
	}

	public String getTransactionSequence() {
		return this.transactionSequence;
	}

	public void setTransactionSequence(String transactionSequence) {
		this.transactionSequence = transactionSequence;
	}

	public String getContractNumber() {
		return this.contractNumber;
	}

	public void setContractNumber(String contractNumber) {
		this.contractNumber = contractNumber;
	}

	public Date getContractStartDate() {
		return this.contractStartDate;
	}

	public void setContractStartDate(Date contractStartDate) {
		this.contractStartDate = contractStartDate;
	}

	public String getCompanyCode() {
		return this.companyCode;
	}

	public void setCompanyCode(String companyCode) {
		this.companyCode = companyCode;
	}

	public String getDealerCode() {
		return this.dealerCode;
	}

	public void setDealerCode(String dealerCode) {
		this.dealerCode = dealerCode;
	}

	public String getFinancialProductCode() {
		return this.financialProductCode;
	}

	public void setFinancialProductCode(String financialProductCode) {
		this.financialProductCode = financialProductCode;
	}

	public String getAutoCategoryLevelCode() {
		return this.autoCategoryLevelCode;
	}

	public void setAutoCategoryLevelCode(String autoCategoryLevelCode) {
		this.autoCategoryLevelCode = autoCategoryLevelCode;
	}

	public String getDuration() {
		return this.duration;
	}

	public void setDuration(String duration) {
		this.duration = duration;
	}

	public String getBrandCode() {
		return this.brandCode;
	}

	public void setBrandCode(String brandCode) {
		this.brandCode = brandCode;
	}

	public String getMainEventType() {
		return this.mainEventType;
	}

	public void setMainEventType(String mainEventType) {
		this.mainEventType = mainEventType;
	}

	public String getSubEventType() {
		return this.subEventType;
	}

	public void setSubEventType(String subEventType) {
		this.subEventType = subEventType;
	}

	public String getAmountcode() {
		return this.amountcode;
	}

	public void setAmountcode(String amountcode) {
		this.amountcode = amountcode;
	}

	public String getAccountingCurrency() {
		return this.accountingCurrency;
	}

	public void setAccountingCurrency(String accountingCurrency) {
		this.accountingCurrency = accountingCurrency;
	}

	public Double getAccountingAmount() {
		return this.accountingAmount;
	}

	public void setAccountingAmount(Double accountingAmount) {
		this.accountingAmount = accountingAmount;
	}

	public String getBankAccountNumber() {
		return this.bankAccountNumber;
	}

	public void setBankAccountNumber(String bankAccountNumber) {
		this.bankAccountNumber = bankAccountNumber;
	}

	public String getPaymentMode() {
		return this.paymentMode;
	}

	public void setPaymentMode(String paymentMode) {
		this.paymentMode = paymentMode;
	}

	public String getContractStatus() {
		return this.contractStatus;
	}

	public void setContractStatus(String contractStatus) {
		this.contractStatus = contractStatus;
	}

	public String getLoanClassification() {
		return this.loanClassification;
	}

	public void setLoanClassification(String loanClassification) {
		this.loanClassification = loanClassification;
	}

	public String getOppositeBankAccountNumber() {
		return this.oppositeBankAccountNumber;
	}

	public void setOppositeBankAccountNumber(String oppositeBankAccountNumber) {
		this.oppositeBankAccountNumber = oppositeBankAccountNumber;
	}

	/**
	 * 从给定的 GlBody 实例复制除 id 之外的所有属性。
	 * Date 类型字段进行防御性拷贝，避免共享可变状态。
	 *
	 * @param other 源对象；如果为 null 则不执行任何操作
	 */
	public void copyFrom(GlBody other) {
		if (other == null) {
			return;
		}
		this.recordType = other.getRecordType();
		this.transactionDate = other.getTransactionDate() == null ? null
				: new Date(other.getTransactionDate().getTime());
		this.transactionSequence = other.getTransactionSequence();
		this.contractNumber = other.getContractNumber();
		this.contractStartDate = other.getContractStartDate() == null ? null
				: new Date(other.getContractStartDate().getTime());
		this.companyCode = other.getCompanyCode();
		this.dealerCode = other.getDealerCode();
		this.financialProductCode = other.getFinancialProductCode();
		this.autoCategoryLevelCode = other.getAutoCategoryLevelCode();
		this.duration = other.getDuration();
		this.brandCode = other.getBrandCode();
		this.mainEventType = other.getMainEventType();
		this.subEventType = other.getSubEventType();
		this.amountcode = other.getAmountcode();
		this.accountingCurrency = other.getAccountingCurrency();
		this.accountingAmount = other.getAccountingAmount();
		this.bankAccountNumber = other.getBankAccountNumber();
		this.paymentMode = other.getPaymentMode();
		this.contractStatus = other.getContractStatus();
		this.loanClassification = other.getLoanClassification();
		this.oppositeBankAccountNumber = other.getOppositeBankAccountNumber();
	}

}