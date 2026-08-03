package com.worldline.wcs.base.jpa.agentcommission;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

/**
 * 佣金计算基数实体，映射表 {@code PM_COMMISSION_RATE}。
 * <p>
 * 按外包公司、外包类型与天数区间维护外包费率。
 */
@Entity
@Table(name = "PM_COMMISSION_RATE")
public class CommissionRate {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Column(name = "plac_type", length = 1)
    private String placType;

@Column(name = "commission_rate")
    private Double commissionRate;

    @Column(name = "overdue_min")
    private Integer overdueMin;

    @Column(name = "overdue_max")
    private Integer overdueMax;

    @Column(name = "reposs_min")
    private Integer repossMin;

    @Column(name = "reposs_max")
    private Integer repossMax;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "INSERT_DT")
    private Date insertDt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPDATE_DT")
    private Date updateDt;

    @Column(name = "agent_id", length = 10)
    private String agentId;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPlacType() {
        return placType;
    }

    public void setPlacType(String placType) {
        this.placType = placType;
    }

    public Double getCommissionRate() {
        return commissionRate;
    }

    public void setCommissionRate(Double commissionRate) {
        this.commissionRate = commissionRate;
    }

    public Integer getOverdueMin() {
        return overdueMin;
    }

    public void setOverdueMin(Integer overdueMin) {
        this.overdueMin = overdueMin;
    }

    public Integer getOverdueMax() {
        return overdueMax;
    }

    public void setOverdueMax(Integer overdueMax) {
        this.overdueMax = overdueMax;
    }

    public Integer getRepossMin() {
        return repossMin;
    }

    public void setRepossMin(Integer repossMin) {
        this.repossMin = repossMin;
    }

    public Integer getRepossMax() {
        return repossMax;
    }

    public void setRepossMax(Integer repossMax) {
        this.repossMax = repossMax;
    }

    public Date getInsertDt() {
        return insertDt;
    }

    public void setInsertDt(Date insertDt) {
        this.insertDt = insertDt;
    }

    public Date getUpdateDt() {
        return updateDt;
    }

    public void setUpdateDt(Date updateDt) {
        this.updateDt = updateDt;
    }

    public String getAgentId() {
        return agentId;
    }

    public void setAgentId(String agentId) {
        this.agentId = agentId;
    }
}
