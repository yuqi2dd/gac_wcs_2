package com.worldline.wcs.base.jpa.repayentrywriteoff;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_REPAY_ENTRY")
public class RepayEntryWriteOff {

    @Id
    @Column(name = "ENTRY_ID", length = 32)
    private String entryId;

    @Column(name = "CASE_ID", length = 20)
    private String caseId;

    @Column(name = "CONTRACT_NO")
    private String contractNo;

@Column(name = "REPAYMENT_AMT")
    private Double repaymentAmt;

    @Column(name = "REPAYMENT_PNME")
    private String repaymentPnme;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ENTRY_TIME")
    private Date entryTime;

    @Column(name = "USER_ID")
    private String userId;

    @Column(name = "CHECK_USER")
    private String checkUser;

    @Column(name = "ENTRY_FLAG", length = 1)
    private String entryFlag;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CHECK_TIME")
    private Date checkTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "REPAY_ENTRY_TIME")
    private Date repayEntryTime;

    @Column(name = "REMARK")
    private String remark;

    @Column(name = "REPAYMENTTYPE", length = 5)
    private String repaymenttype;

    @Column(name = "REPAYMENTACCOUNT", length = 50)
    private String repaymentaccount;

    @Column(name = "POSITION_ID", length = 10)
    private String positionId;

    @Column(name = "IS_SYN", length = 1)
    private String isSyn;

    @Column(name = "syn_msg", length = 512)
    private String synMsg;

    public String getEntryId() {
        return entryId;
    }

    public void setEntryId(String entryId) {
        this.entryId = entryId;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getContractNo() {
        return contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }

    public Double getRepaymentAmt() {
        return repaymentAmt;
    }

    public void setRepaymentAmt(Double repaymentAmt) {
        this.repaymentAmt = repaymentAmt;
    }

    public String getRepaymentPnme() {
        return repaymentPnme;
    }

    public void setRepaymentPnme(String repaymentPnme) {
        this.repaymentPnme = repaymentPnme;
    }

    public Date getEntryTime() {
        return entryTime;
    }

    public void setEntryTime(Date entryTime) {
        this.entryTime = entryTime;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getCheckUser() {
        return checkUser;
    }

    public void setCheckUser(String checkUser) {
        this.checkUser = checkUser;
    }

    public String getEntryFlag() {
        return entryFlag;
    }

    public void setEntryFlag(String entryFlag) {
        this.entryFlag = entryFlag;
    }

    public Date getCheckTime() {
        return checkTime;
    }

    public void setCheckTime(Date checkTime) {
        this.checkTime = checkTime;
    }

    public Date getRepayEntryTime() {
        return repayEntryTime;
    }

    public void setRepayEntryTime(Date repayEntryTime) {
        this.repayEntryTime = repayEntryTime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getRepaymenttype() {
        return repaymenttype;
    }

    public void setRepaymenttype(String repaymenttype) {
        this.repaymenttype = repaymenttype;
    }

    public String getRepaymentaccount() {
        return repaymentaccount;
    }

    public void setRepaymentaccount(String repaymentaccount) {
        this.repaymentaccount = repaymentaccount;
    }

    public String getPositionId() {
        return positionId;
    }

    public void setPositionId(String positionId) {
        this.positionId = positionId;
    }

    public String getIsSyn() {
        return isSyn;
    }

    public void setIsSyn(String isSyn) {
        this.isSyn = isSyn;
    }

    public String getSynMsg() {
        return synMsg;
    }

    public void setSynMsg(String synMsg) {
        this.synMsg = synMsg;
    }
}
