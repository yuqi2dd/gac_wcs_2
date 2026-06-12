/*
 * Created on Jun 25, 2007
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.apps.cc.functions.hx.web;

import java.math.BigDecimal;

/**
 * @author Ivan Yang
 *
 */
public class HXBean {

	private String acctEntityId;
	
	private String custName;
 
	private String idNumber;

	private String cardNumber;

	private String accountNumber;

	private String branchNumber;

	private String cardType;

	private String currency;

	private BigDecimal hxPrincipal;

	private BigDecimal hxBeginInterest;

	private BigDecimal hxBeginFee;

	private BigDecimal hxLawerFee;

	private String faildReason;
	
	private String caseId;

	public String getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}

	public String getBranchNumber() {
		return branchNumber;
	}

	public void setBranchNumber(String branchNumber) {
		this.branchNumber = branchNumber;
	}

	public String getCardNumber() {
		return cardNumber;
	}

	public void setCardNumber(String cardNumber) {
		this.cardNumber = cardNumber;
	}

	public String getCardType() {
		return cardType;
	}

	public void setCardType(String cardType) {
		this.cardType = cardType;
	}

	public String getCurrency() {
		return currency;
	}

	public void setCurrency(String currency) {
		this.currency = currency;
	}

	public String getCustName() {
		return custName;
	}

	public void setCustName(String custName) {
		this.custName = custName;
	}

	public String getFaildReason() {
		return faildReason;
	}

	public void setFaildReason(String faildReason) {
		this.faildReason = faildReason;
	}

	public BigDecimal getHxBeginFee() {
		return hxBeginFee;
	}

	public void setHxBeginFee(BigDecimal hxBeginFee) {
		this.hxBeginFee = hxBeginFee;
	}

	public BigDecimal getHxBeginInterest() {
		return hxBeginInterest;
	}

	public void setHxBeginInterest(BigDecimal hxBeginInterest) {
		this.hxBeginInterest = hxBeginInterest;
	}

	public BigDecimal getHxLawerFee() {
		return hxLawerFee;
	}

	public void setHxLawerFee(BigDecimal hxLawerFee) {
		this.hxLawerFee = hxLawerFee;
	}

	public BigDecimal getHxPrincipal() {
		return hxPrincipal;
	}

	public void setHxPrincipal(BigDecimal hxPrincipal) {
		this.hxPrincipal = hxPrincipal;
	}

	public String getIdNumber() {
		return idNumber;
	}

	public void setIdNumber(String idNumber) {
		this.idNumber = idNumber;
	}

	public String getAcctEntityId() {
		return acctEntityId;
	}

	public void setAcctEntityId(String acctEntityId) {
		this.acctEntityId = acctEntityId;
	}

	public String getCaseId() {
		return caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}
		
	
}
