package net.atos.wcs.entity.cmsDataMigra;

import java.math.BigDecimal;
import java.util.Date;

/**
 * TransactionDetail entity - TRANSACTION_DETAIL
 * 交易明细表
 */
public class TransactionDetail implements java.io.Serializable {

	// Fields

	private String id; // TRANSACTION_ID
	private String transactionTypeCde; // TRANSACTION_TYPE_CDE
	private BigDecimal debitAmt; // DEBIT_AMT
	private BigDecimal creditAmt; // CREDIT_AMT
	private Long contractId; // CONTRACT_ID
	private Long agreementSeq; // AGREEMENT_SEQ
	private Long receiptId; // RECEIPT_ID
	private Long rentalId; // RENTAL_ID
	private Long disbursementId; // DISBURSEMENT_ID
	private String chargeCde; // CHARGE_CDE
	private Long transactionSeq; // TRANSACTION_SEQ
	private Date executionDte; // EXECUTION_DTE
	private String transactionDsc; // TRANSACTION_DSC
	private String displayInd; // DISPLAY_IND
	private String insertedBy; // INSERTED_BY
	private String processedInd; // PROCESSED_IND
	private String transactionDscMlg; // TRANSACTION_DSC_MLG
	private String sourceCode; // SOURCE_CODE
	private Date etlDate; // ETL_DATE

	// Constructors

	/** default constructor */
	public TransactionDetail() {
	}

	// Property accessors

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getTransactionTypeCde() {
		return this.transactionTypeCde;
	}

	public void setTransactionTypeCde(String transactionTypeCde) {
		this.transactionTypeCde = transactionTypeCde;
	}

	public BigDecimal getDebitAmt() {
		return this.debitAmt;
	}

	public void setDebitAmt(BigDecimal debitAmt) {
		this.debitAmt = debitAmt;
	}

	public BigDecimal getCreditAmt() {
		return this.creditAmt;
	}

	public void setCreditAmt(BigDecimal creditAmt) {
		this.creditAmt = creditAmt;
	}

	public Long getContractId() {
		return this.contractId;
	}

	public void setContractId(Long contractId) {
		this.contractId = contractId;
	}

	public Long getAgreementSeq() {
		return this.agreementSeq;
	}

	public void setAgreementSeq(Long agreementSeq) {
		this.agreementSeq = agreementSeq;
	}

	public Long getReceiptId() {
		return this.receiptId;
	}

	public void setReceiptId(Long receiptId) {
		this.receiptId = receiptId;
	}

	public Long getRentalId() {
		return this.rentalId;
	}

	public void setRentalId(Long rentalId) {
		this.rentalId = rentalId;
	}

	public Long getDisbursementId() {
		return this.disbursementId;
	}

	public void setDisbursementId(Long disbursementId) {
		this.disbursementId = disbursementId;
	}

	public String getChargeCde() {
		return this.chargeCde;
	}

	public void setChargeCde(String chargeCde) {
		this.chargeCde = chargeCde;
	}

	public Long getTransactionSeq() {
		return this.transactionSeq;
	}

	public void setTransactionSeq(Long transactionSeq) {
		this.transactionSeq = transactionSeq;
	}

	public Date getExecutionDte() {
		return this.executionDte;
	}

	public void setExecutionDte(Date executionDte) {
		this.executionDte = executionDte;
	}

	public String getTransactionDsc() {
		return this.transactionDsc;
	}

	public void setTransactionDsc(String transactionDsc) {
		this.transactionDsc = transactionDsc;
	}

	public String getDisplayInd() {
		return this.displayInd;
	}

	public void setDisplayInd(String displayInd) {
		this.displayInd = displayInd;
	}

	public String getInsertedBy() {
		return this.insertedBy;
	}

	public void setInsertedBy(String insertedBy) {
		this.insertedBy = insertedBy;
	}

	public String getProcessedInd() {
		return this.processedInd;
	}

	public void setProcessedInd(String processedInd) {
		this.processedInd = processedInd;
	}

	public String getTransactionDscMlg() {
		return this.transactionDscMlg;
	}

	public void setTransactionDscMlg(String transactionDscMlg) {
		this.transactionDscMlg = transactionDscMlg;
	}

	public String getSourceCode() {
		return this.sourceCode;
	}

	public void setSourceCode(String sourceCode) {
		this.sourceCode = sourceCode;
	}

	public Date getEtlDate() {
		return this.etlDate;
	}

	public void setEtlDate(Date etlDate) {
		this.etlDate = etlDate;
	}

}

