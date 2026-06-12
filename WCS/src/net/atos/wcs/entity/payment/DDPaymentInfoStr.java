package net.atos.wcs.entity.payment;

import java.util.Date;

public class DDPaymentInfoStr {

	public String valueDte;
	public String paymentAmt;
	public String payerNme;
	public String bankCde;
	public String payerAccountNbr;
	public String transStsCde;
	public String stsReason;
	public String errorDsc;
	public String receiptSts;
	private String jlFlag;//联合贷标识
	private String jntBankRate;//联合贷银行比例
	private String jntGacRate;//联合贷自营比例
	private String bankName;//联合贷银行名称

	public DDPaymentInfoStr(String valueDte, String paymentAmt, String payerNme,
			String bankCde, String payerAccountNbr, String transStsCde,
			String stsReason, String errorDsc,String receiptSts) {
		this.valueDte = valueDte;
		this.paymentAmt = paymentAmt;
		this.payerNme = payerNme;
		this.bankCde = bankCde;
		this.payerAccountNbr = payerAccountNbr;
		this.transStsCde = transStsCde;
		this.stsReason = stsReason;
		this.errorDsc = errorDsc;
		this.receiptSts = receiptSts;
	}

	public String getValueDte() {
		return valueDte;
	}

	public void setValueDte(String valueDte) {
		this.valueDte = valueDte;
	}

	public String getPaymentAmt() {
		return paymentAmt;
	}

	public void setPaymentAmt(String paymentAmt) {
		this.paymentAmt = paymentAmt;
	}

	public String getPayerNme() {
		return payerNme;
	}

	public void setPayerNme(String payerNme) {
		this.payerNme = payerNme;
	}

	public String getBankCde() {
		return bankCde;
	}

	public void setBankCde(String bankCde) {
		this.bankCde = bankCde;
	}

	public String getPayerAccountNbr() {
		return payerAccountNbr;
	}

	public void setPayerAccountNbr(String payerAccountNbr) {
		this.payerAccountNbr = payerAccountNbr;
	}

	public String getTransStsCde() {
		return transStsCde;
	}

	public void setTransStsCde(String transStsCde) {
		this.transStsCde = transStsCde;
	}

	public String getStsReason() {
		return stsReason;
	}

	public void setStsReason(String stsReason) {
		this.stsReason = stsReason;
	}

	public String getErrorDsc() {
		return errorDsc;
	}

	public void setErrorDsc(String errorDsc) {
		this.errorDsc = errorDsc;
	}

	public String getReceiptSts() {
		return receiptSts;
	}

	public void setReceiptSts(String receiptSts) {
		this.receiptSts = receiptSts;
	}

	public String getJlFlag() {
		return jlFlag;
	}

	public void setJlFlag(String jlFlag) {
		this.jlFlag = jlFlag;
	}

	public String getJntBankRate() {
		return jntBankRate;
	}

	public void setJntBankRate(String jntBankRate) {
		this.jntBankRate = jntBankRate;
	}

	public String getJntGacRate() {
		return jntGacRate;
	}

	public void setJntGacRate(String jntGacRate) {
		this.jntGacRate = jntGacRate;
	}

	public String getBankName() {
		return bankName;
	}

	public void setBankName(String bankName) {
		this.bankName = bankName;
	}
}
