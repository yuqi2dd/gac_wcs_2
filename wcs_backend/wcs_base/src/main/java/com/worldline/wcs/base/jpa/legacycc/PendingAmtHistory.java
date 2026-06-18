package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@IdClass(PendingAmtHistoryId.class)
@Table(name = "PM_PENDING_AMT_HISTORY")
public class PendingAmtHistory {

    @Id
    @Column(name = "ACCT_ENTITY_ID", length = 20)
    private String acctEntityId;

    @Id
    @Temporal(TemporalType.DATE)
    @Column(name = "RECORD_DATE")
    private Date recordDate;

    @Column(name = "PLC_PENDING_AMT", precision = 15)
    private BigDecimal plcPendingAmt;

    @Column(name = "NUMBER")
    private Integer number;

    @Column(name = "PAYMENT", precision = 15)
    private BigDecimal payment;

    @Column(name = "DEBIT_NUMBER")
    private Integer debitNumber;

    @Column(name = "DEBIT_AMOUNT", precision = 15)
    private BigDecimal debitAmount;

    public String getAcctEntityId() {
        return acctEntityId;
    }

    public void setAcctEntityId(String acctEntityId) {
        this.acctEntityId = acctEntityId;
    }

    public Date getRecordDate() {
        return recordDate;
    }

    public void setRecordDate(Date recordDate) {
        this.recordDate = recordDate;
    }

    public BigDecimal getPlcPendingAmt() {
        return plcPendingAmt;
    }

    public void setPlcPendingAmt(BigDecimal plcPendingAmt) {
        this.plcPendingAmt = plcPendingAmt;
    }

    public Integer getNumber() {
        return number;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }

    public BigDecimal getPayment() {
        return payment;
    }

    public void setPayment(BigDecimal payment) {
        this.payment = payment;
    }

    public Integer getDebitNumber() {
        return debitNumber;
    }

    public void setDebitNumber(Integer debitNumber) {
        this.debitNumber = debitNumber;
    }

    public BigDecimal getDebitAmount() {
        return debitAmount;
    }

    public void setDebitAmount(BigDecimal debitAmount) {
        this.debitAmount = debitAmount;
    }
}
