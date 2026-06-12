package net.atos.wcs.entity.litiga;

import java.math.BigDecimal;
import java.sql.Date;

import net.atos.wcs.entity.cases.CaseSumNew;

public class LitigaFee implements java.io.Serializable
{
	private static final long serialVersionUID = 2852512552010533532L;

	// Fields
	private String feeId;
	private CaseSumNew caseSumNew;
	private String contractNo;
	private String feeType;
	private BigDecimal feeAmount;
	private Date feeDate;
	private String enterUserId;
	private java.sql.Timestamp enterTime;
	private String caseId;
	private String paymentUser;
	private String paymentMethod;
	private String invoiceReimbursementStatus;
	private String invoiceSubmitedStatus;
	private Date invoice2FinanceDate;
	private String refundStatus;
	private BigDecimal refundAmount;
	private Date refundDate;
	private String canReturnMoney;
	private String memo;
	private String accountFlag;		//入账标识（默认N，核销入账后即为Y）

	public LitigaFee() {
	}

	public String getFeeId()
	{
		return feeId;
	}

	public void setFeeId(String feeId)
	{
		this.feeId = feeId;
	}

	public CaseSumNew getCaseSumNew()
	{
		return caseSumNew;
	}

	public void setCaseSumNew(CaseSumNew caseSumNew)
	{
		this.caseSumNew = caseSumNew;
	}

	public String getContractNo()
	{
		return contractNo;
	}

	public void setContractNo(String contractNo)
	{
		this.contractNo = contractNo;
	}

	public String getFeeType()
	{
		return feeType;
	}

	public void setFeeType(String feeType)
	{
		this.feeType = feeType;
	}

	public BigDecimal getFeeAmount()
	{
		return feeAmount;
	}

	public void setFeeAmount(BigDecimal feeAmount)
	{
		this.feeAmount = feeAmount;
	}

	public Date getFeeDate()
	{
		return feeDate;
	}

	public void setFeeDate(Date feeDate)
	{
		this.feeDate = feeDate;
	}

	public String getEnterUserId()
	{
		return enterUserId;
	}

	public void setEnterUserId(String enterUserId)
	{
		this.enterUserId = enterUserId;
	}

	public java.sql.Timestamp getEnterTime()
	{
		return enterTime;
	}

	public void setEnterTime(java.sql.Timestamp enterTime)
	{
		this.enterTime = enterTime;
	}

	public String getCaseId()
	{
		return caseId;
	}

	public void setCaseId(String caseId)
	{
		this.caseId = caseId;
	}

	public String getPaymentUser()
	{
		return paymentUser;
	}

	public void setPaymentUser(String paymentUser)
	{
		this.paymentUser = paymentUser;
	}

	public String getPaymentMethod()
	{
		return paymentMethod;
	}

	public void setPaymentMethod(String paymentMethod)
	{
		this.paymentMethod = paymentMethod;
	}

	public String getInvoiceReimbursementStatus()
	{
		return invoiceReimbursementStatus;
	}

	public void setInvoiceReimbursementStatus(String invoiceReimbursementStatus)
	{
		this.invoiceReimbursementStatus = invoiceReimbursementStatus;
	}

	public String getInvoiceSubmitedStatus()
	{
		return invoiceSubmitedStatus;
	}

	public void setInvoiceSubmitedStatus(String invoiceSubmitedStatus)
	{
		this.invoiceSubmitedStatus = invoiceSubmitedStatus;
	}

	public Date getInvoice2FinanceDate()
	{
		return invoice2FinanceDate;
	}

	public void setInvoice2FinanceDate(Date invoice2FinanceDate)
	{
		this.invoice2FinanceDate = invoice2FinanceDate;
	}

	public String getRefundStatus()
	{
		return refundStatus;
	}

	public void setRefundStatus(String refundStatus)
	{
		this.refundStatus = refundStatus;
	}

	public BigDecimal getRefundAmount()
	{
		return refundAmount;
	}

	public void setRefundAmount(BigDecimal refundAmount)
	{
		this.refundAmount = refundAmount;
	}

	public Date getRefundDate()
	{
		return refundDate;
	}

	public void setRefundDate(Date refundDate)
	{
		this.refundDate = refundDate;
	}

	public String getCanReturnMoney()
	{
		return canReturnMoney;
	}

	public void setCanReturnMoney(String canReturnMoney)
	{
		this.canReturnMoney = canReturnMoney;
	}

	public String getMemo()
	{
		return memo;
	}

	public void setMemo(String memo)
	{
		this.memo = memo;
	}

	public String getAccountFlag() {
		return accountFlag;
	}

	public void setAccountFlag(String accountFlag) {
		this.accountFlag = accountFlag;
	}
}