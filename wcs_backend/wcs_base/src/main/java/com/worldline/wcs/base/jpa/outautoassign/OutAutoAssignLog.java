package com.worldline.wcs.base.jpa.outautoassign;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 外包自动派案记录实体，对应表 PM_OUT_AUTOASSIGN_LOG。
 */
@Entity
@Table(name = "PM_OUT_AUTOASSIGN_LOG")
public class OutAutoAssignLog {

    @Id
    @Column(name = "ID", length = 20)
    private String id;

    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String caseId;

    @Column(name = "CONTRACT_NO", nullable = false, length = 20)
    private String contractNo;

    @Column(name = "RULE_ID", length = 10)
    private String ruleId;

    @Column(name = "TASK_CATEGORY_ID", length = 20)
    private String taskCategoryId;

    @Column(name = "PLAC_TYPE", length = 20)
    private String placType;

    @Column(name = "PLAC_AMOUNT", precision = 15, scale = 2)
    private BigDecimal placAmount;

    @Column(name = "POSITION_ID", length = 20)
    private String positionId;

    @Column(name = "AGENT_ID", length = 20)
    private String agentId;

    @Column(name = "AGENT_NAME", length = 100)
    private String agentName;

    @Column(name = "HAND", length = 20)
    private String hand;

    @Column(name = "IS_SUCCESS", length = 1)
    private String isSuccess;

    @Column(name = "FAIL_REASON", length = 500)
    private String failReason;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "DUE_DATE")
    private Date dueDate;

    @Column(name = "ASSIGN_PERSON", length = 20)
    private String assignPerson;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ASSIGN_DATE")
    private Date assignDate;

    @Column(name = "OVERDUE_DD")
    private Integer overdueDD;

    @Column(name = "PROPOSAL_NBR", length = 30)
    private String proposalNbr;

    @Column(name = "STATE_NME", length = 255)
    private String stateNme;

    @Column(name = "HIT_LEVEL")
    private Integer hitLevel;

    @Column(name = "REMARK", length = 500)
    private String remark;

    @Column(name = "CREATE_BY", nullable = false, length = 20)
    private String createBy;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATE_TIME", nullable = false)
    private Date createTime;

    @Column(name = "UPDATE_BY", nullable = false, length = 20)
    private String updateBy;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPDATE_TIME", nullable = false)
    private Date updateTime;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public String getRuleId() {
        return ruleId;
    }

    public void setRuleId(String ruleId) {
        this.ruleId = ruleId;
    }

    public String getTaskCategoryId() {
        return taskCategoryId;
    }

    public void setTaskCategoryId(String taskCategoryId) {
        this.taskCategoryId = taskCategoryId;
    }

    public String getPlacType() {
        return placType;
    }

    public void setPlacType(String placType) {
        this.placType = placType;
    }

    public BigDecimal getPlacAmount() {
        return placAmount;
    }

    public void setPlacAmount(BigDecimal placAmount) {
        this.placAmount = placAmount;
    }

    public String getPositionId() {
        return positionId;
    }

    public void setPositionId(String positionId) {
        this.positionId = positionId;
    }

    public String getAgentId() {
        return agentId;
    }

    public void setAgentId(String agentId) {
        this.agentId = agentId;
    }

    public String getAgentName() {
        return agentName;
    }

    public void setAgentName(String agentName) {
        this.agentName = agentName;
    }

    public String getHand() {
        return hand;
    }

    public void setHand(String hand) {
        this.hand = hand;
    }

    public String getIsSuccess() {
        return isSuccess;
    }

    public void setIsSuccess(String isSuccess) {
        this.isSuccess = isSuccess;
    }

    public String getFailReason() {
        return failReason;
    }

    public void setFailReason(String failReason) {
        this.failReason = failReason;
    }

    public Date getDueDate() {
        return dueDate;
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
    }

    public String getAssignPerson() {
        return assignPerson;
    }

    public void setAssignPerson(String assignPerson) {
        this.assignPerson = assignPerson;
    }

    public Date getAssignDate() {
        return assignDate;
    }

    public void setAssignDate(Date assignDate) {
        this.assignDate = assignDate;
    }

    public Integer getOverdueDD() {
        return overdueDD;
    }

    public void setOverdueDD(Integer overdueDD) {
        this.overdueDD = overdueDD;
    }

    public String getProposalNbr() {
        return proposalNbr;
    }

    public void setProposalNbr(String proposalNbr) {
        this.proposalNbr = proposalNbr;
    }

    public String getStateNme() {
        return stateNme;
    }

    public void setStateNme(String stateNme) {
        this.stateNme = stateNme;
    }

    public Integer getHitLevel() {
        return hitLevel;
    }

    public void setHitLevel(Integer hitLevel) {
        this.hitLevel = hitLevel;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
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
