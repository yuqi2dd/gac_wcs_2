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
@Table(name = "CM_USER_KPIHELPER")
public class UserKpiHelper {

    @Id
    @Column(name = "USER_KPIHELPER_ID")
    private Integer userKpihelpId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "KPIHELPER_CREATE_TIME", nullable = false)
    private Date kpihelperCreateTime;

    @Column(name = "USER_ID", nullable = false)
    private String userId;

    @Column(name = "POSITION_ID", nullable = false, length = 10)
    private String positionId;

    @Column(name = "CASE_COUNT")
    private Integer caseCount;

    @Column(name = "CASE_AMOUNT", precision = 15)
    private BigDecimal caseAmount;

    @Column(name = "DEAL_COUNT")
    private Integer dealCount;

    @Column(name = "DEAL_AMOUNT", precision = 15)
    private BigDecimal dealAmount;

    @Column(name = "UNDEAL_COUNT")
    private Integer unDealCount;

    @Column(name = "UNDEAL_AMOUNT", precision = 15)
    private BigDecimal unDealAmount;

    @Column(name = "DEAL_COUNT_OF_MONTH")
    private Integer dealCountOfMonth;

    @Column(name = "DEAL_AMOUNT_OF_MONTH", precision = 15)
    private BigDecimal dealAmountOfMonth;

    @Column(name = "PAY_AMOUNT_OF_MONTH", precision = 15)
    private BigDecimal payAmountOfMonth;

    @Column(name = "PAY_COUNT_OF_MONTH")
    private Integer payCountOfMonth;

    @Column(name = "EFFECTABLE_COUNT")
    private Integer effectableCount;

    @Column(name = "NONEFFECTIVE_COUNT")
    private Integer noneffectiveCount;

    @Column(name = "DEAL_EFFECTABLE_AMOUNT", precision = 15)
    private BigDecimal dealEffectableAmount;

    @Column(name = "DEAL_NONEFFECTIVE_AMOUNT", precision = 15)
    private BigDecimal dealNoneffectiveAmount;

    @Column(name = "ACCOUNT_COUNT")
    private Integer accountCount;

    @Column(name = "DEAL_ACCT_COUNT")
    private Integer dealAcctCount;

    @Column(name = "DEAL_ACCT_AMOUNT", precision = 15)
    private BigDecimal dealAcctAmount;

    @Column(name = "NODEAL_ACCT_COUNT")
    private Integer noDealAcctCount;

    @Column(name = "NODEAL_ACCT_AMOUNT", precision = 15)
    private BigDecimal noDealAcctAmount;

    @Column(name = "DEAL_ACCT_COUNT_OF_MONTH")
    private Integer dealAcctCountOfMonth;

    @Column(name = "DEAL_ACCT_AMOUNT_OF_MONTH", precision = 15)
    private BigDecimal dealAcctAmountOfMonth;

    @Column(name = "EFFECTABLE_CASE_COUNT_OF_MONTH")
    private Integer effectableCaseCountOfMonth;

    @Column(name = "EFFECTABLE_ACCT_COUNT_OF_MONTH")
    private Integer effectableAcctCountOfMonth;

    @Column(name = "PAY_ACCT_COUNT_OF_MONTH")
    private Integer payAcctCountOfMonth;

    @Column(name = "PAY_ACCT_AMOUNT_OF_MONTH", precision = 15)
    private BigDecimal payAcctAmountOfMonth;

    public Integer getUserKpihelpId() {
        return userKpihelpId;
    }

    public void setUserKpihelpId(Integer userKpihelpId) {
        this.userKpihelpId = userKpihelpId;
    }

    public Date getKpihelperCreateTime() {
        return kpihelperCreateTime;
    }

    public void setKpihelperCreateTime(Date kpihelperCreateTime) {
        this.kpihelperCreateTime = kpihelperCreateTime;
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

    public Integer getCaseCount() {
        return caseCount;
    }

    public void setCaseCount(Integer caseCount) {
        this.caseCount = caseCount;
    }

    public BigDecimal getCaseAmount() {
        return caseAmount;
    }

    public void setCaseAmount(BigDecimal caseAmount) {
        this.caseAmount = caseAmount;
    }

    public Integer getDealCount() {
        return dealCount;
    }

    public void setDealCount(Integer dealCount) {
        this.dealCount = dealCount;
    }

    public BigDecimal getDealAmount() {
        return dealAmount;
    }

    public void setDealAmount(BigDecimal dealAmount) {
        this.dealAmount = dealAmount;
    }

    public Integer getUnDealCount() {
        return unDealCount;
    }

    public void setUnDealCount(Integer unDealCount) {
        this.unDealCount = unDealCount;
    }

    public BigDecimal getUnDealAmount() {
        return unDealAmount;
    }

    public void setUnDealAmount(BigDecimal unDealAmount) {
        this.unDealAmount = unDealAmount;
    }

    public Integer getDealCountOfMonth() {
        return dealCountOfMonth;
    }

    public void setDealCountOfMonth(Integer dealCountOfMonth) {
        this.dealCountOfMonth = dealCountOfMonth;
    }

    public BigDecimal getDealAmountOfMonth() {
        return dealAmountOfMonth;
    }

    public void setDealAmountOfMonth(BigDecimal dealAmountOfMonth) {
        this.dealAmountOfMonth = dealAmountOfMonth;
    }

    public BigDecimal getPayAmountOfMonth() {
        return payAmountOfMonth;
    }

    public void setPayAmountOfMonth(BigDecimal payAmountOfMonth) {
        this.payAmountOfMonth = payAmountOfMonth;
    }

    public Integer getPayCountOfMonth() {
        return payCountOfMonth;
    }

    public void setPayCountOfMonth(Integer payCountOfMonth) {
        this.payCountOfMonth = payCountOfMonth;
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

    public Integer getAccountCount() {
        return accountCount;
    }

    public void setAccountCount(Integer accountCount) {
        this.accountCount = accountCount;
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

    public Integer getNoDealAcctCount() {
        return noDealAcctCount;
    }

    public void setNoDealAcctCount(Integer noDealAcctCount) {
        this.noDealAcctCount = noDealAcctCount;
    }

    public BigDecimal getNoDealAcctAmount() {
        return noDealAcctAmount;
    }

    public void setNoDealAcctAmount(BigDecimal noDealAcctAmount) {
        this.noDealAcctAmount = noDealAcctAmount;
    }

    public Integer getDealAcctCountOfMonth() {
        return dealAcctCountOfMonth;
    }

    public void setDealAcctCountOfMonth(Integer dealAcctCountOfMonth) {
        this.dealAcctCountOfMonth = dealAcctCountOfMonth;
    }

    public BigDecimal getDealAcctAmountOfMonth() {
        return dealAcctAmountOfMonth;
    }

    public void setDealAcctAmountOfMonth(BigDecimal dealAcctAmountOfMonth) {
        this.dealAcctAmountOfMonth = dealAcctAmountOfMonth;
    }

    public Integer getEffectableCaseCountOfMonth() {
        return effectableCaseCountOfMonth;
    }

    public void setEffectableCaseCountOfMonth(Integer effectableCaseCountOfMonth) {
        this.effectableCaseCountOfMonth = effectableCaseCountOfMonth;
    }

    public Integer getEffectableAcctCountOfMonth() {
        return effectableAcctCountOfMonth;
    }

    public void setEffectableAcctCountOfMonth(Integer effectableAcctCountOfMonth) {
        this.effectableAcctCountOfMonth = effectableAcctCountOfMonth;
    }

    public Integer getPayAcctCountOfMonth() {
        return payAcctCountOfMonth;
    }

    public void setPayAcctCountOfMonth(Integer payAcctCountOfMonth) {
        this.payAcctCountOfMonth = payAcctCountOfMonth;
    }

    public BigDecimal getPayAcctAmountOfMonth() {
        return payAcctAmountOfMonth;
    }

    public void setPayAcctAmountOfMonth(BigDecimal payAcctAmountOfMonth) {
        this.payAcctAmountOfMonth = payAcctAmountOfMonth;
    }
}
