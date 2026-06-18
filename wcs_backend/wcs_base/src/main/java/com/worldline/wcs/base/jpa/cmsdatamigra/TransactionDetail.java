package com.worldline.wcs.base.jpa.cmsdatamigra;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "TRANSACTION_DETAIL")
public class TransactionDetail {

    @Id
    @Column(name = "TRANSACTION_ID")
    private String id;

    @Column(name = "TRANSACTION_TYPE_CDE", length = 5)
    private String transactionTypeCde;

    @Column(name = "DEBIT_AMT", precision = 18, scale = 5)
    private BigDecimal debitAmt;

    @Column(name = "CREDIT_AMT", precision = 18, scale = 5)
    private BigDecimal creditAmt;

    @Column(name = "CONTRACT_ID")
    private Long contractId;

    @Column(name = "AGREEMENT_SEQ")
    private Long agreementSeq;

    @Column(name = "RECEIPT_ID")
    private Long receiptId;

    @Column(name = "RENTAL_ID")
    private Long rentalId;

    @Column(name = "DISBURSEMENT_ID")
    private Long disbursementId;

    @Column(name = "CHARGE_CDE", length = 5)
    private String chargeCde;

    @Column(name = "TRANSACTION_SEQ")
    private Long transactionSeq;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "EXECUTION_DTE")
    private Date executionDte;

    @Column(name = "TRANSACTION_DSC", length = 255)
    private String transactionDsc;

    @Column(name = "DISPLAY_IND", length = 1)
    private String displayInd;

    @Column(name = "INSERTED_BY", length = 20)
    private String insertedBy;

    @Column(name = "PROCESSED_IND", length = 1)
    private String processedInd;

    @Column(name = "TRANSACTION_DSC_MLG", length = 510)
    private String transactionDscMlg;

    @Column(name = "SOURCE_CODE", length = 20)
    private String sourceCode;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ETL_DATE")
    private Date etlDate;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTransactionTypeCde() {
        return transactionTypeCde;
    }

    public void setTransactionTypeCde(String transactionTypeCde) {
        this.transactionTypeCde = transactionTypeCde;
    }

    public BigDecimal getDebitAmt() {
        return debitAmt;
    }

    public void setDebitAmt(BigDecimal debitAmt) {
        this.debitAmt = debitAmt;
    }

    public BigDecimal getCreditAmt() {
        return creditAmt;
    }

    public void setCreditAmt(BigDecimal creditAmt) {
        this.creditAmt = creditAmt;
    }

    public Long getContractId() {
        return contractId;
    }

    public void setContractId(Long contractId) {
        this.contractId = contractId;
    }

    public Long getAgreementSeq() {
        return agreementSeq;
    }

    public void setAgreementSeq(Long agreementSeq) {
        this.agreementSeq = agreementSeq;
    }

    public Long getReceiptId() {
        return receiptId;
    }

    public void setReceiptId(Long receiptId) {
        this.receiptId = receiptId;
    }

    public Long getRentalId() {
        return rentalId;
    }

    public void setRentalId(Long rentalId) {
        this.rentalId = rentalId;
    }

    public Long getDisbursementId() {
        return disbursementId;
    }

    public void setDisbursementId(Long disbursementId) {
        this.disbursementId = disbursementId;
    }

    public String getChargeCde() {
        return chargeCde;
    }

    public void setChargeCde(String chargeCde) {
        this.chargeCde = chargeCde;
    }

    public Long getTransactionSeq() {
        return transactionSeq;
    }

    public void setTransactionSeq(Long transactionSeq) {
        this.transactionSeq = transactionSeq;
    }

    public Date getExecutionDte() {
        return executionDte;
    }

    public void setExecutionDte(Date executionDte) {
        this.executionDte = executionDte;
    }

    public String getTransactionDsc() {
        return transactionDsc;
    }

    public void setTransactionDsc(String transactionDsc) {
        this.transactionDsc = transactionDsc;
    }

    public String getDisplayInd() {
        return displayInd;
    }

    public void setDisplayInd(String displayInd) {
        this.displayInd = displayInd;
    }

    public String getInsertedBy() {
        return insertedBy;
    }

    public void setInsertedBy(String insertedBy) {
        this.insertedBy = insertedBy;
    }

    public String getProcessedInd() {
        return processedInd;
    }

    public void setProcessedInd(String processedInd) {
        this.processedInd = processedInd;
    }

    public String getTransactionDscMlg() {
        return transactionDscMlg;
    }

    public void setTransactionDscMlg(String transactionDscMlg) {
        this.transactionDscMlg = transactionDscMlg;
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
