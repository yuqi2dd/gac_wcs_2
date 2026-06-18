package com.worldline.wcs.base.jpa.litiga;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "PM_LITIGA_FEE")
public class LitigaFee {

    @Id
    @Column(name = "FEE_ID")
    private String feeId;

    @Column(name = "CONTRACT_NO")
    private String contractNo;

    @Column(name = "FEE_TYPE", nullable = false)
    private String feeType;

    @Column(name = "FEE_AMOUNT", nullable = false)
    private BigDecimal feeAmount;

    @Temporal(TemporalType.DATE)
    @Column(name = "FEE_DATE", nullable = false)
    private Date feeDate;

    @Column(name = "ENTER_USER_ID", nullable = false)
    private String enterUserId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ENTER_TIME", nullable = false)
    private Date enterTime;

    @Column(name = "PAYMENT_USER", length = 20)
    private String paymentUser;

    @Column(name = "PAYMENT_METHOD")
    private String paymentMethod;

    @Column(name = "INVOICE_REIMBURSEMENT_STATUS")
    private String invoiceReimbursementStatus;

    @Column(name = "INVOICE_SUBMITED_STATUS")
    private String invoiceSubmitedStatus;

    @Column(name = "REFOUND_STATUS")
    private String refundStatus;

    @Column(name = "CAN_RETURN_MONEY")
    private String canReturnMoney;

    @Column(name = "MEMO", length = 500)
    private String memo;

    @Temporal(TemporalType.DATE)
    @Column(name = "INVOICE2_FINANCE_DATE")
    private Date invoice2FinanceDate;

    @Temporal(TemporalType.DATE)
    @Column(name = "REFOUND_DATE")
    private Date refundDate;

    @Column(name = "REFOUND_AMOUNT")
    private BigDecimal refundAmount;

    @Column(name = "ACCOUNT_FLAG")
    private String accountFlag;

    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String caseSumNew;

    public String getFeeId() {
        return feeId;
    }

    public void setFeeId(String feeId) {
        this.feeId = feeId;
    }

    public String getContractNo() {
        return contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }

    public String getFeeType() {
        return feeType;
    }

    public void setFeeType(String feeType) {
        this.feeType = feeType;
    }

    public BigDecimal getFeeAmount() {
        return feeAmount;
    }

    public void setFeeAmount(BigDecimal feeAmount) {
        this.feeAmount = feeAmount;
    }

    public Date getFeeDate() {
        return feeDate;
    }

    public void setFeeDate(Date feeDate) {
        this.feeDate = feeDate;
    }

    public String getEnterUserId() {
        return enterUserId;
    }

    public void setEnterUserId(String enterUserId) {
        this.enterUserId = enterUserId;
    }

    public Date getEnterTime() {
        return enterTime;
    }

    public void setEnterTime(Date enterTime) {
        this.enterTime = enterTime;
    }

    public String getPaymentUser() {
        return paymentUser;
    }

    public void setPaymentUser(String paymentUser) {
        this.paymentUser = paymentUser;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getInvoiceReimbursementStatus() {
        return invoiceReimbursementStatus;
    }

    public void setInvoiceReimbursementStatus(String invoiceReimbursementStatus) {
        this.invoiceReimbursementStatus = invoiceReimbursementStatus;
    }

    public String getInvoiceSubmitedStatus() {
        return invoiceSubmitedStatus;
    }

    public void setInvoiceSubmitedStatus(String invoiceSubmitedStatus) {
        this.invoiceSubmitedStatus = invoiceSubmitedStatus;
    }

    public String getRefundStatus() {
        return refundStatus;
    }

    public void setRefundStatus(String refundStatus) {
        this.refundStatus = refundStatus;
    }

    public String getCanReturnMoney() {
        return canReturnMoney;
    }

    public void setCanReturnMoney(String canReturnMoney) {
        this.canReturnMoney = canReturnMoney;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }

    public Date getInvoice2FinanceDate() {
        return invoice2FinanceDate;
    }

    public void setInvoice2FinanceDate(Date invoice2FinanceDate) {
        this.invoice2FinanceDate = invoice2FinanceDate;
    }

    public Date getRefundDate() {
        return refundDate;
    }

    public void setRefundDate(Date refundDate) {
        this.refundDate = refundDate;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }

    public String getAccountFlag() {
        return accountFlag;
    }

    public void setAccountFlag(String accountFlag) {
        this.accountFlag = accountFlag;
    }

    public String getCaseSumNew() {
        return caseSumNew;
    }

    public void setCaseSumNew(String caseSumNew) {
        this.caseSumNew = caseSumNew;
    }
}
