package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "CM_EFFICIENCY_TOTAL")
public class EfficiencyTotal {

    @Id
    @Column(name = "EFFICIENCY_ID")
    private Integer efficiencyId;

    @Column(name = "USER_ID")
    private String userId;

    @Column(name = "POSITION_ID", nullable = false, length = 10)
    private String positionId;

    @Column(name = "TASK_TYPE_ID", length = 10)
    private String taskTypeId;

    @Column(name = "PERIOD_SIGN", nullable = false, length = 6)
    private String periodSign;

    @Temporal(TemporalType.DATE)
    @Column(name = "STAT_DATE", nullable = false)
    private Date statDate;

    @Column(name = "DEAL_COUNT")
    private Integer dealCount;

    @Column(name = "EFFECTABLE_COUNT")
    private Integer effectableCount;

    @Column(name = "NONEFFECTIVE_COUNT")
    private Integer noneffectiveCount;

    @Column(name = "DEAL_AMOUNT", precision = 15)
    private BigDecimal dealAmount;

    @Column(name = "DEAL_EFFECTABLE_AMOUNT", precision = 15)
    private BigDecimal dealEffectableAmount;

    @Column(name = "DEAL_NONEFFECTIVE_AMOUNT", precision = 15)
    private BigDecimal dealNoneffectiveAmount;

    @Column(name = "PAY_COUNT")
    private Integer payCount;

    @Column(name = "PAY_AMOUNT", precision = 15)
    private BigDecimal payAmount;

    @Column(name = "DEAL_ACCT_COUNT")
    private Integer dealAcctCount;

    @Column(name = "DEAL_ACCT_AMOUNT", precision = 15)
    private BigDecimal dealAcctAmount;

    @Column(name = "EFFECTABLE_ACCT_COUNT")
    private Integer effectableAcctCount;

    @Column(name = "EFFECTABLE_ACCT_AMOUNT", precision = 15)
    private BigDecimal effectableAcctAmount;

    @Column(name = "NOEFFECTABLE_ACCT_COUNT")
    private Integer noeffectableAcctCount;

    @Column(name = "NOEFFECTABLE_ACCT_AMOUNT", precision = 15)
    private BigDecimal noeffectableAcctAmount;

    @Column(name = "PAY_ACCT_COUNT")
    private Integer payAcctCount;

    @Column(name = "PAY_ACCT_AMOUNT", precision = 15)
    private BigDecimal payAcctAmount;

    public Integer getEfficiencyId() {
        return efficiencyId;
    }

    public void setEfficiencyId(Integer efficiencyId) {
        this.efficiencyId = efficiencyId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getPositionId() {
        return positionId;
    }

    public void setPositionId(String positionId) {
        this.positionId = positionId;
    }

    public String getTaskTypeId() {
        return taskTypeId;
    }

    public void setTaskTypeId(String taskTypeId) {
        this.taskTypeId = taskTypeId;
    }

    public String getPeriodSign() {
        return periodSign;
    }

    public void setPeriodSign(String periodSign) {
        this.periodSign = periodSign;
    }

    public Date getStatDate() {
        return statDate;
    }

    public void setStatDate(Date statDate) {
        this.statDate = statDate;
    }

    public Integer getDealCount() {
        return dealCount;
    }

    public void setDealCount(Integer dealCount) {
        this.dealCount = dealCount;
    }

    public Integer getEffectableCount() {
        return effectableCount;
    }

    public void setEffectableCount(Integer effectableCount) {
        this.effectableCount = effectableCount;
    }

    public Integer getNoneffectiveCount() {
        return noneffectiveCount;
    }

    public void setNoneffectiveCount(Integer noneffectiveCount) {
        this.noneffectiveCount = noneffectiveCount;
    }

    public BigDecimal getDealAmount() {
        return dealAmount;
    }

    public void setDealAmount(BigDecimal dealAmount) {
        this.dealAmount = dealAmount;
    }

    public BigDecimal getDealEffectableAmount() {
        return dealEffectableAmount;
    }

    public void setDealEffectableAmount(BigDecimal dealEffectableAmount) {
        this.dealEffectableAmount = dealEffectableAmount;
    }

    public BigDecimal getDealNoneffectiveAmount() {
        return dealNoneffectiveAmount;
    }

    public void setDealNoneffectiveAmount(BigDecimal dealNoneffectiveAmount) {
        this.dealNoneffectiveAmount = dealNoneffectiveAmount;
    }

    public Integer getPayCount() {
        return payCount;
    }

    public void setPayCount(Integer payCount) {
        this.payCount = payCount;
    }

    public BigDecimal getPayAmount() {
        return payAmount;
    }

    public void setPayAmount(BigDecimal payAmount) {
        this.payAmount = payAmount;
    }

    public Integer getDealAcctCount() {
        return dealAcctCount;
    }

    public void setDealAcctCount(Integer dealAcctCount) {
        this.dealAcctCount = dealAcctCount;
    }

    public BigDecimal getDealAcctAmount() {
        return dealAcctAmount;
    }

    public void setDealAcctAmount(BigDecimal dealAcctAmount) {
        this.dealAcctAmount = dealAcctAmount;
    }

    public Integer getEffectableAcctCount() {
        return effectableAcctCount;
    }

    public void setEffectableAcctCount(Integer effectableAcctCount) {
        this.effectableAcctCount = effectableAcctCount;
    }

    public BigDecimal getEffectableAcctAmount() {
        return effectableAcctAmount;
    }

    public void setEffectableAcctAmount(BigDecimal effectableAcctAmount) {
        this.effectableAcctAmount = effectableAcctAmount;
    }

    public Integer getNoeffectableAcctCount() {
        return noeffectableAcctCount;
    }

    public void setNoeffectableAcctCount(Integer noeffectableAcctCount) {
        this.noeffectableAcctCount = noeffectableAcctCount;
    }

    public BigDecimal getNoeffectableAcctAmount() {
        return noeffectableAcctAmount;
    }

    public void setNoeffectableAcctAmount(BigDecimal noeffectableAcctAmount) {
        this.noeffectableAcctAmount = noeffectableAcctAmount;
    }

    public Integer getPayAcctCount() {
        return payAcctCount;
    }

    public void setPayAcctCount(Integer payAcctCount) {
        this.payAcctCount = payAcctCount;
    }

    public BigDecimal getPayAcctAmount() {
        return payAcctAmount;
    }

    public void setPayAcctAmount(BigDecimal payAcctAmount) {
        this.payAcctAmount = payAcctAmount;
    }
}
