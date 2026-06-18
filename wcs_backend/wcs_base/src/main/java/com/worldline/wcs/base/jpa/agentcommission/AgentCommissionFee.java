package com.worldline.wcs.base.jpa.agentcommission;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "PM_AGENT_COMMISSION_FEE")
public class AgentCommissionFee {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Column(name = "agent_Commission_Id")
    private String agentCommissionId;

    @Column(name = "rel_Id")
    private String relId;

    @Column(name = "settle_Type")
    private String settleType;

@Column(name = "payment_Amt")
    private Double paymentAmt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "payment_Date")
    private Date paymentDate;

@Column(name = "commission")
    private Double commission;

@Column(name = "commission_Rate")
    private Double commissionRate;

    @Column(name = "settle_State")
    private String settleState;

    @Column(name = "State")
    private String state;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "settle_Date")
    private Date settleDate;

    @Column(name = "agent_Code")
    private String agentCode;

@Column(name = "settle_Days")
    private Double settleDays;

    @Column(name = "adjust_state")
    private String adjustState;

    @Column(name = "curr_User")
    private String currUser;

    @Column(name = "CHECK_MAN")
    private String checkMan;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CHECK_DATE")
    private Date checkDate;

    @Column(name = "plac_Type")
    private String placType;

    @Column(name = "APPLY_ID")
    private String applyId;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAgentCommissionId() {
        return agentCommissionId;
    }

    public void setAgentCommissionId(String agentCommissionId) {
        this.agentCommissionId = agentCommissionId;
    }

    public String getRelId() {
        return relId;
    }

    public void setRelId(String relId) {
        this.relId = relId;
    }

    public String getSettleType() {
        return settleType;
    }

    public void setSettleType(String settleType) {
        this.settleType = settleType;
    }

    public Double getPaymentAmt() {
        return paymentAmt;
    }

    public void setPaymentAmt(Double paymentAmt) {
        this.paymentAmt = paymentAmt;
    }

    public Date getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(Date paymentDate) {
        this.paymentDate = paymentDate;
    }

    public Double getCommission() {
        return commission;
    }

    public void setCommission(Double commission) {
        this.commission = commission;
    }

    public Double getCommissionRate() {
        return commissionRate;
    }

    public void setCommissionRate(Double commissionRate) {
        this.commissionRate = commissionRate;
    }

    public String getSettleState() {
        return settleState;
    }

    public void setSettleState(String settleState) {
        this.settleState = settleState;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public Date getSettleDate() {
        return settleDate;
    }

    public void setSettleDate(Date settleDate) {
        this.settleDate = settleDate;
    }

    public String getAgentCode() {
        return agentCode;
    }

    public void setAgentCode(String agentCode) {
        this.agentCode = agentCode;
    }

    public Double getSettleDays() {
        return settleDays;
    }

    public void setSettleDays(Double settleDays) {
        this.settleDays = settleDays;
    }

    public String getAdjustState() {
        return adjustState;
    }

    public void setAdjustState(String adjustState) {
        this.adjustState = adjustState;
    }

    public String getCurrUser() {
        return currUser;
    }

    public void setCurrUser(String currUser) {
        this.currUser = currUser;
    }

    public String getCheckMan() {
        return checkMan;
    }

    public void setCheckMan(String checkMan) {
        this.checkMan = checkMan;
    }

    public Date getCheckDate() {
        return checkDate;
    }

    public void setCheckDate(Date checkDate) {
        this.checkDate = checkDate;
    }

    public String getPlacType() {
        return placType;
    }

    public void setPlacType(String placType) {
        this.placType = placType;
    }

    public String getApplyId() {
        return applyId;
    }

    public void setApplyId(String applyId) {
        this.applyId = applyId;
    }
}
