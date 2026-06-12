package net.atos.wcs.writeoff.bean;

/**
 * @author jiahui wang 
 * GL发送参数Bean
 */
public class GlSendBean {
	
	private Long contractId; // 合同号
	private String mainEventType; // 主事件类型编码
	private String subEventType; // 子事件类型编码
	private String amountCode; // 子子事件类型编码
	private Double accountAmount; // 会计事件金额
	private String transactionSequence;	//表ID
	private String paymentMode; // 还款模式(还款入账时用)
	private String bankAccountNumber; // 还款账号(还款入账时用)

	public Long getContractId() {
		return contractId;
	}

	public void setContractId(Long contractId) {
		this.contractId = contractId;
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

	public String getAmountCode() {
		return amountCode;
	}

	public void setAmountCode(String amountCode) {
		this.amountCode = amountCode;
	}

	public Double getAccountAmount() {
		return accountAmount;
	}

	public void setAccountAmount(Double accountAmount) {
		this.accountAmount = accountAmount;
	}
	
	public String getTransactionSequence() {
		return transactionSequence;
	}

	public void setTransactionSequence(String transactionSequence) {
		this.transactionSequence = transactionSequence;
	}

	public String getPaymentMode() {
		return paymentMode;
	}

	public void setPaymentMode(String paymentMode) {
		this.paymentMode = paymentMode;
	}

	public String getBankAccountNumber() {
		return bankAccountNumber;
	}

	public void setBankAccountNumber(String bankAccountNumber) {
		this.bankAccountNumber = bankAccountNumber;
	}
}
