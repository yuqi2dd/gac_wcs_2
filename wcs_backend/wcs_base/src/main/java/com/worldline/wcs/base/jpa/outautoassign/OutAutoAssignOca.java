package com.worldline.wcs.base.jpa.outautoassign;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

/**
 * 外包自动派案规则 OCA 权重明细实体，对应 {@code PM_OUT_AUTOASSIGN_OCA}。
 */
@Entity
@IdClass(OutAutoAssignOcaId.class)
@Table(name = "PM_OUT_AUTOASSIGN_OCA")
public class OutAutoAssignOca {

    @Id
    @Column(name = "RULE_ID", length = 10)
    private String ruleId;

    @Id
    @Column(name = "AGENT_ID", length = 20)
    private String agentId;

    @Id
    @Column(name = "POSITION_ID", length = 20)
    private String positionId;

    @Column(name = "WEIGHT", nullable = false)
    private Integer weight;

    @Column(name = "CREATE_BY", nullable = false, length = 20)
    private String createBy;

    @Temporal(TemporalType.DATE)
    @Column(name = "CREATE_TIME", nullable = false)
    private Date createTime;

    @Column(name = "UPDATE_BY", nullable = false, length = 20)
    private String updateBy;

    @Temporal(TemporalType.DATE)
    @Column(name = "UPDATE_TIME", nullable = false)
    private Date updateTime;

    public String getRuleId() {
        return ruleId;
    }

    public void setRuleId(String ruleId) {
        this.ruleId = ruleId;
    }

    public String getAgentId() {
        return agentId;
    }

    public void setAgentId(String agentId) {
        this.agentId = agentId;
    }

    public String getPositionId() {
        return positionId;
    }

    public void setPositionId(String positionId) {
        this.positionId = positionId;
    }

    public Integer getWeight() {
        return weight;
    }

    public void setWeight(Integer weight) {
        this.weight = weight;
    }

    public String getCreateBy() {
        return createBy;
    }

    public void setCreateBy(String createBy) {
        this.createBy = createBy;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(String updateBy) {
        this.updateBy = updateBy;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}
