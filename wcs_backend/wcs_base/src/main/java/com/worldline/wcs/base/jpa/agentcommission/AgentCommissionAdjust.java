package com.worldline.wcs.base.jpa.agentcommission;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "PM_AGENT_COMMISSION_ADJUST")
public class AgentCommissionAdjust {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Column(name = "apply_Id")
    private String applyId;

    @Column(name = "adjust_Id")
    private String adjustId;

    @Column(name = "adjust_Agent_Code")
    private String adjustAgentCode;

    @Column(name = "adjust_Type")
    private String adjustType;

@Column(name = "adjust_Amt")
    private Double adjustAmt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "adjust_Payment_Date")
    private Date adjustPaymentDate;

@Column(name = "adjust_Commission")
    private Double adjustCommission;

@Column(name = "adjust_Rate")
    private Double adjustRate;

    @Column(name = "adjust_State")
    private String adjustState;

    @Column(name = "adjust_Memo")
    private String adjustMemo;

    @Column(name = "adjuster")
    private String adjuster;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "adjust_Date")
    private Date adjustDate;

    @Column(name = "approver")
    private String approver;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "approve_Date")
    private Date approveDate;

    @Column(name = "fee_apply_Id")
    private String feeApplyId;

    @Column(name = "contract_No")
    private String contractNo;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getApplyId() {
        return applyId;
    }

    public void setApplyId(String applyId) {
        this.applyId = applyId;
    }

    public String getAdjustId() {
        return adjustId;
    }

    public void setAdjustId(String adjustId) {
        this.adjustId = adjustId;
    }

    public String getAdjustAgentCode() {
        return adjustAgentCode;
    }

    public void setAdjustAgentCode(String adjustAgentCode) {
        this.adjustAgentCode = adjustAgentCode;
    }

    public String getAdjustType() {
        return adjustType;
    }

    public void setAdjustType(String adjustType) {
        this.adjustType = adjustType;
    }

    public Double getAdjustAmt() {
        return adjustAmt;
    }

    public void setAdjustAmt(Double adjustAmt) {
        this.adjustAmt = adjustAmt;
    }

    public Date getAdjustPaymentDate() {
        return adjustPaymentDate;
    }

    public void setAdjustPaymentDate(Date adjustPaymentDate) {
        this.adjustPaymentDate = adjustPaymentDate;
    }

    public Double getAdjustCommission() {
        return adjustCommission;
    }

    public void setAdjustCommission(Double adjustCommission) {
        this.adjustCommission = adjustCommission;
    }

    public Double getAdjustRate() {
        return adjustRate;
    }

    public void setAdjustRate(Double adjustRate) {
        this.adjustRate = adjustRate;
    }

    public String getAdjustState() {
        return adjustState;
    }

    public void setAdjustState(String adjustState) {
        this.adjustState = adjustState;
    }

    public String getAdjustMemo() {
        return adjustMemo;
    }

    public void setAdjustMemo(String adjustMemo) {
        this.adjustMemo = adjustMemo;
    }

    public String getAdjuster() {
        return adjuster;
    }

    public void setAdjuster(String adjuster) {
        this.adjuster = adjuster;
    }

    public Date getAdjustDate() {
        return adjustDate;
    }

    public void setAdjustDate(Date adjustDate) {
        this.adjustDate = adjustDate;
    }

    public String getApprover() {
        return approver;
    }

    public void setApprover(String approver) {
        this.approver = approver;
    }

    public Date getApproveDate() {
        return approveDate;
    }

    public void setApproveDate(Date approveDate) {
        this.approveDate = approveDate;
    }

    public String getFeeApplyId() {
        return feeApplyId;
    }

    public void setFeeApplyId(String feeApplyId) {
        this.feeApplyId = feeApplyId;
    }

    public String getContractNo() {
        return contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }
}
