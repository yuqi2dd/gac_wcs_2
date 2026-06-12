package net.atos.wcs.entity.outAutoAssign;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 自动派案记录实体类
 */
public class OutAutoAssignLog implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String caseId;
    private String contractNo;
    private String ruleId;
    private String taskCategoryId;
    private String placType;
    private BigDecimal placAmount;
    private String positionId;
    private String agentId;
    private String agentName;
    private String hand;
    private String isSuccess;
    private String failReason;
    private Date dueDate;
    private String assignPerson;
    private Date assignDate;
    private Integer overdueDD;
    private String proposalNbr;
    private String stateNme;
    private Integer hitLevel;
    private String remark;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;

    public OutAutoAssignLog() {
    }

    public OutAutoAssignLog(String id, String caseId, String contractNo, String ruleId, 
                           String taskCategoryId, String positionId, String agentId, 
                           Date assignDate, String createBy, Date createTime, 
                           String updateBy, Date updateTime) {
        this.id = id;
        this.caseId = caseId;
        this.contractNo = contractNo;
        this.ruleId = ruleId;
        this.taskCategoryId = taskCategoryId;
        this.positionId = positionId;
        this.agentId = agentId;
        this.assignDate = assignDate;
        this.createBy = createBy;
        this.createTime = createTime;
        this.updateBy = updateBy;
        this.updateTime = updateTime;
    }

    public OutAutoAssignLog(String id, String caseId, String contractNo, String ruleId, 
                           String taskCategoryId, String placType, BigDecimal placAmount, 
                           String positionId, String agentId, String agentName, String hand, String isSuccess, 
                           String failReason, Date dueDate, String assignPerson, Date assignDate, 
                           Integer overdueDD, String createBy, Date createTime, String updateBy, 
                           Date updateTime) {
        this.id = id;
        this.caseId = caseId;
        this.contractNo = contractNo;
        this.ruleId = ruleId;
        this.taskCategoryId = taskCategoryId;
        this.placType = placType;
        this.placAmount = placAmount;
        this.positionId = positionId;
        this.agentId = agentId;
        this.agentName = agentName;
        this.hand = hand;
        this.isSuccess = isSuccess;
        this.failReason = failReason;
        this.dueDate = dueDate;
        this.assignPerson = assignPerson;
        this.assignDate = assignDate;
        this.overdueDD = overdueDD;
        this.createBy = createBy;
        this.createTime = createTime;
        this.updateBy = updateBy;
        this.updateTime = updateTime;
    }

    public String getId() {
        return this.id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCaseId() {
        return this.caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getContractNo() {
        return this.contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }

    public String getRuleId() {
        return this.ruleId;
    }

    public void setRuleId(String ruleId) {
        this.ruleId = ruleId;
    }

    public String getTaskCategoryId() {
        return this.taskCategoryId;
    }

    public void setTaskCategoryId(String taskCategoryId) {
        this.taskCategoryId = taskCategoryId;
    }

    public String getPlacType() {
        return this.placType;
    }

    public void setPlacType(String placType) {
        this.placType = placType;
    }

    public BigDecimal getPlacAmount() {
        return this.placAmount;
    }

    public void setPlacAmount(BigDecimal placAmount) {
        this.placAmount = placAmount;
    }

    public String getPositionId() {
        return this.positionId;
    }

    public void setPositionId(String positionId) {
        this.positionId = positionId;
    }

    public String getAgentId() {
        return this.agentId;
    }

    public void setAgentId(String agentId) {
        this.agentId = agentId;
    }

    public String getAgentName() {
        return this.agentName;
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
        return this.isSuccess;
    }

    public void setIsSuccess(String isSuccess) {
        this.isSuccess = isSuccess;
    }

    public String getFailReason() {
        return this.failReason;
    }

    public void setFailReason(String failReason) {
        this.failReason = failReason;
    }

    public Date getDueDate() {
        return this.dueDate;
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
    }

    public String getAssignPerson() {
        return this.assignPerson;
    }

    public void setAssignPerson(String assignPerson) {
        this.assignPerson = assignPerson;
    }

    public Date getAssignDate() {
        return this.assignDate;
    }

    public void setAssignDate(Date assignDate) {
        this.assignDate = assignDate;
    }

    public Integer getOverdueDD() {
        return this.overdueDD;
    }

    public void setOverdueDD(Integer overdueDD) {
        this.overdueDD = overdueDD;
    }

    public String getProposalNbr() {
        return this.proposalNbr;
    }

    public void setProposalNbr(String proposalNbr) {
        this.proposalNbr = proposalNbr;
    }

    public String getStateNme() {
        return this.stateNme;
    }

    public void setStateNme(String stateNme) {
        this.stateNme = stateNme;
    }

    public Integer getHitLevel() {
        return this.hitLevel;
    }

    public void setHitLevel(Integer hitLevel) {
        this.hitLevel = hitLevel;
    }

    public String getRemark() {
        return this.remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getCreateBy() {
        return this.createBy;
    }

    public void setCreateBy(String createBy) {
        this.createBy = createBy;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getUpdateBy() {
        return this.updateBy;
    }

    public void setUpdateBy(String updateBy) {
        this.updateBy = updateBy;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

}
