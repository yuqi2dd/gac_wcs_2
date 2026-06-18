package com.worldline.wcs.base.jpa.kcss;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "WCS_VIN_DIM")
public class KcssVin {

    @Id
    @Column(name = "VIN_NO", length = 30)
    private String vinNo;

    @Column(name = "DLR_NAME", length = 400)
    private String dlrName;

    @Column(name = "DLR_CODE", nullable = false, length = 50)
    private String dlrCode;

    @Column(name = "JL_FLAG", length = 5)
    private String jlFlag;

    @Column(name = "PAID_AMT")
    private Double paidAmt;

    @Column(name = "LOAN_STATUS", length = 30)
    private String loanStatus;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "LOAN_GIVEN_DATE")
    private Date loanGivenDate;

    @Column(name = "PAYABLE_AMOUNT")
    private Double payableAmount;

    @Column(name = "PAYER_BANK", length = 4000)
    private String payerBank;

    @Column(name = "PAYER_ACCOUNT_NUMBER", length = 4000)
    private String payerAccountNumber;

    @Column(name = "INTEREST_RATE")
    private Double interestRate;

    @Column(name = "OVERDUE_DAY")
    private Integer overdueDay;

    @Column(name = "PRINCIPAL_OUTSTANDING")
    private Double principalOutstanding;

    @Column(name = "DSP_UNPAID_AMT")
    private Double dspUnpaidAmt;

    @Column(name = "PEN_UNPAID_AMT")
    private Double penUnpaidAmt;

    @Column(name = "UNPAID_AMT")
    private Double unpaidAmt;

    @Column(name = "SOURCE_CODE", length = 5)
    private String sourceCode;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ETL_DATE")
    private Date etlDate;

    public String getVinNo() {
        return vinNo;
    }

    public void setVinNo(String vinNo) {
        this.vinNo = vinNo;
    }

    public String getDlrName() {
        return dlrName;
    }

    public void setDlrName(String dlrName) {
        this.dlrName = dlrName;
    }

    public String getDlrCode() {
        return dlrCode;
    }

    public void setDlrCode(String dlrCode) {
        this.dlrCode = dlrCode;
    }

    public String getJlFlag() {
        return jlFlag;
    }

    public void setJlFlag(String jlFlag) {
        this.jlFlag = jlFlag;
    }

    public Double getPaidAmt() {
        return paidAmt;
    }

    public void setPaidAmt(Double paidAmt) {
        this.paidAmt = paidAmt;
    }

    public String getLoanStatus() {
        return loanStatus;
    }

    public void setLoanStatus(String loanStatus) {
        this.loanStatus = loanStatus;
    }

    public Date getLoanGivenDate() {
        return loanGivenDate;
    }

    public void setLoanGivenDate(Date loanGivenDate) {
        this.loanGivenDate = loanGivenDate;
    }

    public Double getPayableAmount() {
        return payableAmount;
    }

    public void setPayableAmount(Double payableAmount) {
        this.payableAmount = payableAmount;
    }

    public String getPayerBank() {
        return payerBank;
    }

    public void setPayerBank(String payerBank) {
        this.payerBank = payerBank;
    }

    public String getPayerAccountNumber() {
        return payerAccountNumber;
    }

    public void setPayerAccountNumber(String payerAccountNumber) {
        this.payerAccountNumber = payerAccountNumber;
    }

    public Double getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(Double interestRate) {
        this.interestRate = interestRate;
    }

    public Integer getOverdueDay() {
        return overdueDay;
    }

    public void setOverdueDay(Integer overdueDay) {
        this.overdueDay = overdueDay;
    }

    public Double getPrincipalOutstanding() {
        return principalOutstanding;
    }

    public void setPrincipalOutstanding(Double principalOutstanding) {
        this.principalOutstanding = principalOutstanding;
    }

    public Double getDspUnpaidAmt() {
        return dspUnpaidAmt;
    }

    public void setDspUnpaidAmt(Double dspUnpaidAmt) {
        this.dspUnpaidAmt = dspUnpaidAmt;
    }

    public Double getPenUnpaidAmt() {
        return penUnpaidAmt;
    }

    public void setPenUnpaidAmt(Double penUnpaidAmt) {
        this.penUnpaidAmt = penUnpaidAmt;
    }

    public Double getUnpaidAmt() {
        return unpaidAmt;
    }

    public void setUnpaidAmt(Double unpaidAmt) {
        this.unpaidAmt = unpaidAmt;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public Date getEtlDate() {
        return etlDate;
    }

    public void setEtlDate(Date etlDate) {
        this.etlDate = etlDate;
    }
}
