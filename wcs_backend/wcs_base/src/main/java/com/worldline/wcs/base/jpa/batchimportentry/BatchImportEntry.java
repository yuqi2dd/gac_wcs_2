package com.worldline.wcs.base.jpa.batchimportentry;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "bd_importentry_batch")
public class BatchImportEntry {

    @Id
    @Column(name = "batch_account_id", length = 32)
    private String batchAccountId;

    @Column(name = "import_seq_no", nullable = true, length = 20)
    private String importSeqNo;

    @Column(name = "pay_account_name", nullable = true, length = 200)
    private String payAccountName;

    @Column(name = "pay_account", nullable = true, length = 50)
    private String payAccount;

    @Column(name = "transaction_seq_no", nullable = true, length = 50)
    private String transactionSeqNo;

    @Column(name = "remittance_time_seq_no", nullable = true, length = 100)
    private String remittanceTimeSeqNo;

    @Column(name = "amount", nullable = true, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "contract_no", nullable = true, length = 20)
    private String contractNo;

    @Column(name = "customer_name", nullable = true, length = 100)
    private String customerName;

    @Column(name = "cms_person", nullable = true, length = 50)
    private String cmsPerson;

    @Column(name = "reviewer_person", nullable = true, length = 50)
    private String reviewerPerson;

    @Column(name = "input_person", nullable = true, length = 50)
    private String inputPerson;

    @Column(name = "payee_bank_name", nullable = true, length = 200)
    private String payeeBankName;

    @Column(name = "payee_branch_name", length = 200)
    private String payeeBranchName;

    @Column(name = "bsb", length = 50)
    private String bsb;

    @Column(name = "payee_account", length = 50)
    private String payeeAccount;

    @Column(name = "writeoff_status", nullable = true, length = 1)
    private String writeoffStatus;

    @Column(name = "submit_result", length = 1)
    private String submitResult;

    @Column(name = "entry_result", length = 1)
    private String entryResult;

    @Column(name = "remark", length = 1000)
    private String remark;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "entry_date")
    private Date entryDate;

    @Column(name = "create_user", length = 20)
    private String createUser;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "create_time")
    private Date createTime;

    @Column(name = "update_user", length = 20)
    private String updateUser;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "update_time")
    private Date updateTime;

    public String getBatchAccountId() {
        return batchAccountId;
    }

    public void setBatchAccountId(String batchAccountId) {
        this.batchAccountId = batchAccountId;
    }

    public String getImportSeqNo() {
        return importSeqNo;
    }

    public void setImportSeqNo(String importSeqNo) {
        this.importSeqNo = importSeqNo;
    }

    public String getPayAccountName() {
        return payAccountName;
    }

    public void setPayAccountName(String payAccountName) {
        this.payAccountName = payAccountName;
    }

    public String getPayAccount() {
        return payAccount;
    }

    public void setPayAccount(String payAccount) {
        this.payAccount = payAccount;
    }

    public String getTransactionSeqNo() {
        return transactionSeqNo;
    }

    public void setTransactionSeqNo(String transactionSeqNo) {
        this.transactionSeqNo = transactionSeqNo;
    }

    public String getRemittanceTimeSeqNo() {
        return remittanceTimeSeqNo;
    }

    public void setRemittanceTimeSeqNo(String remittanceTimeSeqNo) {
        this.remittanceTimeSeqNo = remittanceTimeSeqNo;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getContractNo() {
        return contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCmsPerson() {
        return cmsPerson;
    }

    public void setCmsPerson(String cmsPerson) {
        this.cmsPerson = cmsPerson;
    }

    public String getReviewerPerson() {
        return reviewerPerson;
    }

    public void setReviewerPerson(String reviewerPerson) {
        this.reviewerPerson = reviewerPerson;
    }

    public String getInputPerson() {
        return inputPerson;
    }

    public void setInputPerson(String inputPerson) {
        this.inputPerson = inputPerson;
    }

    public String getPayeeBankName() {
        return payeeBankName;
    }

    public void setPayeeBankName(String payeeBankName) {
        this.payeeBankName = payeeBankName;
    }

    public String getPayeeBranchName() {
        return payeeBranchName;
    }

    public void setPayeeBranchName(String payeeBranchName) {
        this.payeeBranchName = payeeBranchName;
    }

    public String getBsb() {
        return bsb;
    }

    public void setBsb(String bsb) {
        this.bsb = bsb;
    }

    public String getPayeeAccount() {
        return payeeAccount;
    }

    public void setPayeeAccount(String payeeAccount) {
        this.payeeAccount = payeeAccount;
    }

    public String getWriteoffStatus() {
        return writeoffStatus;
    }

    public void setWriteoffStatus(String writeoffStatus) {
        this.writeoffStatus = writeoffStatus;
    }

    public String getSubmitResult() {
        return submitResult;
    }

    public void setSubmitResult(String submitResult) {
        this.submitResult = submitResult;
    }

    public String getEntryResult() {
        return entryResult;
    }

    public void setEntryResult(String entryResult) {
        this.entryResult = entryResult;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Date getEntryDate() {
        return entryDate;
    }

    public void setEntryDate(Date entryDate) {
        this.entryDate = entryDate;
    }

    public String getCreateUser() {
        return createUser;
    }

    public void setCreateUser(String createUser) {
        this.createUser = createUser;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getUpdateUser() {
        return updateUser;
    }

    public void setUpdateUser(String updateUser) {
        this.updateUser = updateUser;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}
