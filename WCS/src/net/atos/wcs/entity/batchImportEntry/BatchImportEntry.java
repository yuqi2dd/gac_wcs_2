package net.atos.wcs.entity.batchImportEntry;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Date;

/**
 * 批量入账实体类
 * @author System
 * @date 2025-01-18
 */
public class BatchImportEntry {
    private String batchAccountId;          // 主键批量入账ID
    private String importSeqNo;             // 导入批次号
    private String payAccountName;          // 付方账户名称
    private String payAccount;              // 付方账号
    private String transactionSeqNo;        // 交易流水号
    private String remittanceTimeSeqNo;     // 汇款时间+流水号
    private BigDecimal amount;              // 金额
    private String contractNo;              // 入账合同编号
    private String customerName;            // 客户姓名
    private String cmsPerson;               // CMS入账员
    private String reviewerPerson;          // 核销复核员
    private String inputPerson;             // 核销录入员
    private String payeeBankName;           // 收款银行
    private String payeeBranchName;         // 收款支行
    private String bsb;                     // BSB
    private String payeeAccount;            // 收款账号
    private String writeoffStatus;          // 核销状态（Y-已核销 N-未核销 E-不明确）
    private String submitResult;            // 提交结果状态（Y-成功 N-失败）
    /**
     * 核销前-入账结果：
     * E（ENTRY）-入库
     * F（FIRST ERROR）-接口1失败（可能没调用到接口，也可能调用到了但因为网络超时之类的原因导致WCS没接收到返回结果）
     * N（NO）-失败（3种清空：1、WCS提交失败；2、接口1返回校验不通过（MessageCode为2~9）；3、接口2返回入账失败（ResultCode=0））
     * P（PENDING）-待入账（调用接口1校验通过）
     * R（RUNNING）-入账中（接口2返回ResultCode=1）
     * Y（YES）-入账成功（接口2返回ResultCode=10）
     */
    private String entryResult;
    private String remark;                  // 备注
    private Date entryDate;                 // 入账日期
    private String createUser;              // 创建用户
    private Timestamp createTime;           // 创建时间
    private String updateUser;              // 更新用户
    private Timestamp updateTime;           // 更新时间

    // Getters and Setters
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

    public Timestamp getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Timestamp createTime) {
        this.createTime = createTime;
    }

    public String getUpdateUser() {
        return updateUser;
    }

    public void setUpdateUser(String updateUser) {
        this.updateUser = updateUser;
    }

    public Timestamp getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Timestamp updateTime) {
        this.updateTime = updateTime;
    }
}